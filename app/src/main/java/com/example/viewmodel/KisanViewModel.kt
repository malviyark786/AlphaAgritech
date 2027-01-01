package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AdminRole
import com.example.data.firebase.KisanAdminRepository
import com.example.data.firebase.KisanRepository
import com.example.data.location.DeviceLocationResolver
import com.example.data.location.ResolvedDeviceLocation
import com.example.data.model.ChatMessage
import com.example.data.model.Complaint
import com.example.data.model.CropCategory
import com.example.data.model.CropGuide
import com.example.data.model.CropListing
import com.example.data.model.DistrictLocation
import com.example.data.model.EquipmentListing
import com.example.data.model.FarmActivity
import com.example.data.model.FarmExpense
import com.example.data.model.FarmPlot
import com.example.data.model.FarmerProfile
import com.example.data.model.GovernmentScheme
import com.example.data.model.MandiPrice
import com.example.data.model.MarketplaceChat
import com.example.data.model.NotificationItem
import com.example.data.model.SavedArticle
import com.example.data.model.SavedCalculation
import com.example.data.model.SeedData
import com.example.data.model.Suggestion
import com.example.data.model.UiState
import com.example.data.weather.DistrictWeatherReport
import com.example.data.weather.WeatherClient
import com.example.domain.ActiveMarketLocation
import com.example.domain.MarketLocationMatcher
import com.example.i18n.AppLanguage
import com.example.i18n.LanguagePreferences
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class KisanViewModel(
    private val repository: KisanRepository,
    private val adminRepository: KisanAdminRepository,
    private val languagePreferences: LanguagePreferences,
    val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "KisanVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private fun <T> Flow<T>.toSafeUiState(
        label: String,
        fallback: T? = null
    ): StateFlow<UiState<T>> = map<T, UiState<T>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing $label", rootError)
            if (fallback != null) {
                emit(UiState.Success(fallback))
            } else {
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    // Language Preference (Hindi-first default)
    val language: StateFlow<AppLanguage> = languagePreferences.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), AppLanguage.HI)

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            languagePreferences.setLanguage(lang)
        }
    }

    // Farmer Profile
    val farmerProfile: StateFlow<UiState<FarmerProfile?>> =
        repository.observeFarmerProfile(currentUserId).toSafeUiState("farmer_profile")

    // Admin Role Status
    private val _adminRole = MutableStateFlow(AdminRole.NONE)
    val adminRole: StateFlow<AdminRole> = _adminRole.asStateFlow()

    // Shared Agricultural Content (Firestore live + offline fallback to seed when cloud collection empty)
    val cropCategories: StateFlow<List<CropCategory>> =
        repository.observeCropCategories(currentUserId)
            .map { list -> if (list.isEmpty()) SeedData.defaultCategories else list }
            .catch { err ->
                val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && err is CancellationException) throw err
                emit(SeedData.defaultCategories)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SeedData.defaultCategories)

    val cropGuides: StateFlow<UiState<List<CropGuide>>> =
        repository.observePublishedCropGuides(currentUserId)
            .map { list -> com.example.data.model.CertifiedCropCatalog.mergeWithRemoteGuides(list) }
            .toSafeUiState("crop_guides", fallback = SeedData.defaultCropGuides)

    val governmentSchemes: StateFlow<UiState<List<GovernmentScheme>>> =
        repository.observeGovernmentSchemes(currentUserId)
            .map { list -> com.example.data.model.AgriDirectoryData.mergeSchemesWithRemote(list) }
            .toSafeUiState("government_schemes", fallback = com.example.data.model.AgriDirectoryData.expandedGovernmentSchemes)

    val savedSchemeIds: StateFlow<Set<String>> = languagePreferences.savedSchemeIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptySet())

    fun toggleSavedScheme(schemeId: String) {
        viewModelScope.launch {
            val saved = languagePreferences.toggleSavedScheme(schemeId)
            _statusMessage.value = if (saved) {
                if (language.value == AppLanguage.EN) "Scheme bookmarked!" else "योजना सहेजी गई!"
            } else {
                if (language.value == AppLanguage.EN) "Removed from saved schemes" else "सहेजी योजनाओं से हटाया गया"
            }
        }
    }

    val mandiPrices: StateFlow<UiState<List<MandiPrice>>> =
        repository.observeMandiPrices(currentUserId)
            .map { list -> if (list.isEmpty()) SeedData.defaultMandiPrices else list }
            .toSafeUiState("mandi_prices", fallback = SeedData.defaultMandiPrices)

    val notifications: StateFlow<List<NotificationItem>> =
        repository.observeNotifications(currentUserId)
            .map { list -> if (list.isEmpty()) SeedData.defaultNotifications else list }
            .catch { err ->
                val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && err is CancellationException) throw err
                emit(SeedData.defaultNotifications)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SeedData.defaultNotifications)

    // Private Farmer Records
    val farmPlots: StateFlow<UiState<List<FarmPlot>>> =
        repository.observeFarmPlots(currentUserId).toSafeUiState("farm_plots")

    val farmExpenses: StateFlow<UiState<List<FarmExpense>>> =
        repository.observeFarmExpenses(currentUserId).toSafeUiState("farm_expenses")

    val farmActivities: StateFlow<UiState<List<FarmActivity>>> =
        repository.observeFarmActivities(currentUserId).toSafeUiState("farm_activities")

    val savedCalculations: StateFlow<UiState<List<SavedCalculation>>> =
        repository.observeSavedCalculations(currentUserId).toSafeUiState("saved_calculations")

    val savedArticles: StateFlow<List<SavedArticle>> =
        repository.observeSavedArticles(currentUserId)
            .catch { err ->
                val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && err is CancellationException) throw err
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    // Phase 2 Ready Marketplace, Equipment & In-App Deal Chat
    val cropListings: StateFlow<UiState<List<CropListing>>> =
        repository.observeCropListings(currentUserId).toSafeUiState("crop_listings")

    val equipmentListings: StateFlow<UiState<List<EquipmentListing>>> =
        repository.observeEquipmentListings(currentUserId).toSafeUiState("equipment_listings")

    val marketplaceChats: StateFlow<UiState<List<MarketplaceChat>>> =
        repository.observeMarketplaceChats(currentUserId).toSafeUiState("marketplace_chats")

    private val _activeChat = MutableStateFlow<MarketplaceChat?>(null)
    val activeChat: StateFlow<MarketplaceChat?> = _activeChat.asStateFlow()

    val activeChatMessages: StateFlow<UiState<List<ChatMessage>>> = _activeChat
        .flatMapLatest { chat ->
            if (chat == null || chat.id.isBlank()) flowOf(emptyList())
            else repository.observeChatMessages(chat.id, currentUserId)
        }
        .toSafeUiState("chat_messages")

    // Farmer Suggestion Box
    val mySuggestions: StateFlow<UiState<List<Suggestion>>> =
        repository.observeMySuggestions(currentUserId).toSafeUiState("my_suggestions")

    // Admin Streams (Only activated when adminRole != NONE)
    val adminCropGuides: StateFlow<UiState<List<CropGuide>>> = _adminRole
        .flatMapLatest { role ->
            if (role == AdminRole.NONE) flowOf(emptyList())
            else adminRepository.observeAllCropGuidesAdmin(currentUserId)
        }
        .toSafeUiState("admin_crop_guides")

    val adminFarmers: StateFlow<UiState<List<FarmerProfile>>> = _adminRole
        .flatMapLatest { role ->
            if (role == AdminRole.NONE) flowOf(emptyList())
            else adminRepository.observeAllFarmersAdmin(currentUserId)
        }
        .toSafeUiState("admin_farmers")

    val adminComplaints: StateFlow<UiState<List<Complaint>>> = _adminRole
        .flatMapLatest { role ->
            if (role == AdminRole.NONE) flowOf(emptyList())
            else adminRepository.observeAllComplaintsAdmin(currentUserId)
        }
        .toSafeUiState("admin_complaints")

    val adminSuggestions: StateFlow<UiState<List<Suggestion>>> = _adminRole
        .flatMapLatest { role ->
            if (role == AdminRole.NONE) flowOf(emptyList())
            else adminRepository.observeAllSuggestionsAdmin(currentUserId)
        }
        .toSafeUiState("admin_suggestions")

    val adminSchemes: StateFlow<UiState<List<GovernmentScheme>>> = _adminRole
        .flatMapLatest { role ->
            if (role == AdminRole.NONE) flowOf(emptyList())
            else adminRepository.observeAllSchemesAdmin(currentUserId)
        }
        .toSafeUiState("admin_schemes")

    val adminMandiPrices: StateFlow<UiState<List<MandiPrice>>> = _adminRole
        .flatMapLatest { role ->
            if (role == AdminRole.NONE) flowOf(emptyList())
            else adminRepository.observeAllMandiPricesAdmin(currentUserId)
        }
        .toSafeUiState("admin_mandi_prices")

    val adminNotifications: StateFlow<UiState<List<NotificationItem>>> = _adminRole
        .flatMapLatest { role ->
            if (role == AdminRole.NONE) flowOf(emptyList())
            else adminRepository.observeAllNotificationsAdmin(currentUserId)
        }
        .toSafeUiState("admin_notifications")

    // Live District Weather
    private val _selectedDistrict = MutableStateFlow(SeedData.districts.first())
    val selectedDistrict: StateFlow<DistrictLocation> = _selectedDistrict.asStateFlow()

    private val _weatherState = MutableStateFlow<UiState<DistrictWeatherReport>>(UiState.Loading)
    val weatherState: StateFlow<UiState<DistrictWeatherReport>> = _weatherState.asStateFlow()

    // Admin Weather & Spray Suitability Console
    private val _adminWeatherDistrict = MutableStateFlow(SeedData.districts.first())
    val adminWeatherDistrict: StateFlow<DistrictLocation> = _adminWeatherDistrict.asStateFlow()

    private val _adminWeatherState = MutableStateFlow<UiState<DistrictWeatherReport>>(UiState.Loading)
    val adminWeatherState: StateFlow<UiState<DistrictWeatherReport>> = _adminWeatherState.asStateFlow()

    private val _adminWeatherHubScanState = MutableStateFlow<UiState<List<DistrictWeatherReport>>>(UiState.Success(emptyList()))
    val adminWeatherHubScanState: StateFlow<UiState<List<DistrictWeatherReport>>> = _adminWeatherHubScanState.asStateFlow()

    // Live Device Location & 3-Tier Active Market Location (Device GPS -> Profile Location -> All India)
    private val _deviceLocation = MutableStateFlow<ResolvedDeviceLocation?>(null)
    val deviceLocation: StateFlow<ResolvedDeviceLocation?> = _deviceLocation.asStateFlow()

    private val _locationPermissionGranted = MutableStateFlow(false)
    val locationPermissionGranted: StateFlow<Boolean> = _locationPermissionGranted.asStateFlow()

    private val _isResolvingLocation = MutableStateFlow(false)
    val isResolvingLocation: StateFlow<Boolean> = _isResolvingLocation.asStateFlow()

    private var _hasPromptedLocationInSession = false
    val hasPromptedLocationInSession: Boolean
        get() = _hasPromptedLocationInSession

    fun markLocationPromptedInSession() {
        _hasPromptedLocationInSession = true
    }

    val activeMarketLocation: StateFlow<ActiveMarketLocation> = combine(
        _deviceLocation,
        farmerProfile
    ) { devLoc, profileUi ->
        val profile = (profileUi as? UiState.Success)?.data
        MarketLocationMatcher.resolveActiveLocation(devLoc, profile)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ActiveMarketLocation(source = com.example.domain.MarketLocationSource.ALL_INDIA)
    )

    // Global User Feedback Banner / Snackbar Message
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var weatherJob: Job? = null
    private var adminWeatherJob: Job? = null
    private var adminHubScanJob: Job? = null
    private var locationJob: Job? = null
    private var userManuallySelectedDistrict = false

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun refreshDeviceLocation(context: Context) {
        val granted = DeviceLocationResolver.hasCoarseLocationPermission(context)
        _locationPermissionGranted.value = granted
        if (!granted) {
            _deviceLocation.value = null
            _isResolvingLocation.value = false
            return
        }
        locationJob?.cancel()
        locationJob = viewModelScope.launch {
            _isResolvingLocation.value = true
            val resolved = runCatching { DeviceLocationResolver.resolveCurrentLocation(context) }.getOrNull()
            _deviceLocation.value = resolved
            _isResolvingLocation.value = false
            if (resolved != null && !userManuallySelectedDistrict) {
                val matched = MarketLocationMatcher.findMatchingHub(resolved.state, resolved.district)
                    ?: MarketLocationMatcher.findNearestDistrict(resolved.latitude, resolved.longitude)
                if (matched != null && matched.district != _selectedDistrict.value.district) {
                    _selectedDistrict.value = matched
                    loadWeather(matched, forceRefresh = false)
                }
            }
        }
    }

    init {
        viewModelScope.launch {
            _adminRole.value = adminRepository.resolveAdminRole()
        }
        loadWeather(_selectedDistrict.value, forceRefresh = false)
        // Auto-match farmer's registered district/state to personalize local weather
        viewModelScope.launch {
            farmerProfile.collect { state ->
                if (!userManuallySelectedDistrict && state is UiState.Success) {
                    val prof = state.data ?: return@collect
                    val matched = SeedData.districts.firstOrNull {
                        it.district.equals(prof.district.trim(), ignoreCase = true)
                    } ?: SeedData.districts.firstOrNull {
                        it.state.equals(prof.state.trim(), ignoreCase = true)
                    }
                    if (matched != null && matched.district != _selectedDistrict.value.district) {
                        _selectedDistrict.value = matched
                        loadWeather(matched, forceRefresh = false)
                    }
                }
            }
        }
    }

    fun selectWeatherDistrict(district: DistrictLocation) {
        userManuallySelectedDistrict = true
        _selectedDistrict.value = district
        loadWeather(district, forceRefresh = false)
    }

    fun refreshWeather() {
        loadWeather(_selectedDistrict.value, forceRefresh = true)
    }

    private fun loadWeather(district: DistrictLocation, forceRefresh: Boolean) {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            _weatherState.value = UiState.Loading
            val res = WeatherClient.fetchDistrictWeather(
                state = district.state,
                district = district.district,
                lat = district.lat,
                lon = district.lon,
                forceRefresh = forceRefresh
            )
            _weatherState.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Unable to fetch live weather") }
            )
        }
    }

    fun selectAdminWeatherDistrict(district: DistrictLocation) {
        _adminWeatherDistrict.value = district
        loadAdminWeather(district, forceRefresh = false)
    }

    fun refreshAdminWeather() {
        loadAdminWeather(_adminWeatherDistrict.value, forceRefresh = true)
    }

    fun loadAdminWeatherIfNeeded() {
        if (_adminWeatherState.value is UiState.Loading || _adminWeatherState.value is UiState.Error) {
            loadAdminWeather(_adminWeatherDistrict.value, forceRefresh = false)
        }
    }

    private fun loadAdminWeather(district: DistrictLocation, forceRefresh: Boolean) {
        adminWeatherJob?.cancel()
        adminWeatherJob = viewModelScope.launch {
            _adminWeatherState.value = UiState.Loading
            val res = WeatherClient.fetchDistrictWeather(
                state = district.state,
                district = district.district,
                lat = district.lat,
                lon = district.lon,
                forceRefresh = forceRefresh
            )
            _adminWeatherState.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Unable to fetch admin district weather") }
            )
        }
    }

    fun scanAdminWeatherHubs(forceRefresh: Boolean = false) {
        adminHubScanJob?.cancel()
        adminHubScanJob = viewModelScope.launch {
            _adminWeatherHubScanState.value = UiState.Loading
            val priorityHubNames = listOf("Lucknow", "Indore", "Nashik", "Ludhiana", "Jaipur", "Rajkot", "Patna", "Guntur")
            val selectedHubs = priorityHubNames.mapNotNull { name ->
                SeedData.districts.firstOrNull { it.district.equals(name, ignoreCase = true) }
            }.ifEmpty { SeedData.districts.take(8) }
            val reports = runCatching {
                WeatherClient.fetchMultiDistrictSnapshots(selectedHubs, forceRefresh = forceRefresh)
            }.getOrElse { err ->
                if (err is CancellationException) throw err
                _adminWeatherHubScanState.value = UiState.Error(err.localizedMessage ?: "Hub weather scan failed")
                return@launch
            }
            if (reports.isEmpty()) {
                _adminWeatherHubScanState.value = UiState.Error("No live hub weather snapshots could be fetched.")
            } else {
                _adminWeatherHubScanState.value = UiState.Success(reports)
            }
        }
    }

    // --- Farmer Mutations ---
    fun saveProfile(profile: FarmerProfile, isNew: Boolean, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.saveFarmerProfile(profile, isNew)
            if (res.isSuccess) {
                languagePreferences.setLanguage(AppLanguage.fromCode(profile.preferredLanguage))
                _statusMessage.value = if (language.value == AppLanguage.EN) "Profile saved!" else "प्रोफ़ाइल सहेजी गई!"
                onDone(true)
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save profile"
                onDone(false)
            }
        }
    }

    fun deleteAccountData(onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteFarmerAccountData()
            if (res.isSuccess) {
                onDone(true)
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Could not delete data"
                onDone(false)
            }
        }
    }

    fun saveFarmPlot(plot: FarmPlot, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.saveFarmPlot(plot)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                if (language.value == AppLanguage.EN) "Farm plot saved" else "खेत का रिकॉर्ड सहेजा गया"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error saving farm plot"
            }
        }
    }

    fun deleteFarmPlot(plotId: String) {
        viewModelScope.launch {
            val res = repository.deleteFarmPlot(plotId)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Error deleting plot"
            }
        }
    }

    fun addFarmExpense(expense: FarmExpense, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.addFarmExpense(expense)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                if (language.value == AppLanguage.EN) "Expense added" else "खर्च जोड़ा गया"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error adding expense"
            }
        }
    }

    fun deleteFarmExpense(expense: FarmExpense) {
        viewModelScope.launch {
            val res = repository.deleteFarmExpense(expense)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Error deleting expense"
            }
        }
    }

    fun addFarmActivity(activity: FarmActivity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.addFarmActivity(activity)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                if (language.value == AppLanguage.EN) "Activity added" else "गतिविधि जोड़ी गई"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error adding activity"
            }
        }
    }

    fun addFarmActivitiesBatch(activities: List<FarmActivity>, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.addFarmActivitiesBatch(activities)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                val count = res.getOrNull() ?: activities.size
                if (language.value == AppLanguage.EN) {
                    "Added $count crop stage reminders to My Farm calendar!"
                } else {
                    "मेरे खेत कैलेंडर में $count फसल चरण रिमाइंडर जोड़े गए!"
                }
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error scheduling reminders"
            }
        }
    }

    fun toggleFarmActivity(activityId: String, completed: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleFarmActivity(activityId, completed)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Error updating activity"
            }
        }
    }

    fun deleteFarmActivity(activityId: String) {
        viewModelScope.launch {
            val res = repository.deleteFarmActivity(activityId)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Error deleting activity"
            }
        }
    }

    fun saveCalculation(calc: SavedCalculation) {
        viewModelScope.launch {
            val res = repository.saveCalculation(calc)
            _statusMessage.value = if (res.isSuccess) {
                if (language.value == AppLanguage.EN) "Calculation saved!" else "गणना सहेजी गई!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Could not save calculation"
            }
        }
    }

    fun deleteSavedCalculation(calcId: String) {
        viewModelScope.launch {
            val res = repository.deleteSavedCalculation(calcId)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Error deleting calculation"
            }
        }
    }

    fun toggleSaveArticle(guide: CropGuide, currentlySaved: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleSaveArticle(guide, currentlySaved)
            if (res.isSuccess) {
                _statusMessage.value = if (!currentlySaved) {
                    if (language.value == AppLanguage.EN) "Saved for offline reading" else "ऑफ़लाइन पढ़ने हेतु सहेजा गया"
                } else {
                    if (language.value == AppLanguage.EN) "Removed from saved" else "सहेजे गए से हटाया गया"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update saved article"
            }
        }
    }

    fun addCropListing(listing: CropListing, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.addCropListing(listing)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                if (language.value == AppLanguage.EN) "Crop listing published for free!" else "फसल बिक्री हेतु निःशुल्क सूचीबद्ध!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error creating listing"
            }
        }
    }

    fun deleteCropListing(listingId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.deleteCropListing(listingId)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                if (language.value == AppLanguage.EN) "Deal completed — crop listing deleted!" else "सौदा पूरा — फसल लिस्टिंग हटा दी गई!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error deleting listing"
            }
        }
    }

    fun addEquipmentListing(listing: EquipmentListing, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.addEquipmentListing(listing)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                if (language.value == AppLanguage.EN) "Equipment listed!" else "कृषि यंत्र सूचीबद्ध!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error creating equipment listing"
            }
        }
    }

    fun deleteEquipmentListing(listingId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.deleteEquipmentListing(listingId)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                if (language.value == AppLanguage.EN) "Deal completed — equipment listing deleted!" else "सौदा पूरा — कृषि यंत्र लिस्टिंग हटा दी गई!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error deleting equipment listing"
            }
        }
    }

    fun openListingChat(
        listingId: String,
        listingType: String,
        listingTitle: String,
        listingSummary: String,
        sellerId: String,
        sellerName: String,
        buyerName: String,
        onOpened: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.openOrCreateMarketplaceChat(
                listingId = listingId,
                listingType = listingType,
                listingTitle = listingTitle,
                listingSummary = listingSummary,
                sellerId = sellerId,
                sellerName = sellerName,
                buyerName = buyerName
            )
            res.fold(
                onSuccess = { chat ->
                    _activeChat.value = chat
                    onOpened()
                },
                onFailure = { err ->
                    _statusMessage.value = err.localizedMessage ?: "Unable to open chat"
                }
            )
        }
    }

    fun openExistingChat(chat: MarketplaceChat, onOpened: () -> Unit = {}) {
        _activeChat.value = chat
        onOpened()
    }

    fun closeActiveChat() {
        _activeChat.value = null
    }

    fun sendChatMessage(senderName: String, text: String, onSent: () -> Unit = {}) {
        val chat = _activeChat.value ?: return
        viewModelScope.launch {
            val res = repository.sendChatMessage(chat = chat, senderName = senderName, text = text)
            if (res.isSuccess) {
                onSent()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to send message"
            }
        }
    }

    fun finalizeDealInChat(senderName: String) {
        val current = _activeChat.value ?: return
        val live = (marketplaceChats.value as? UiState.Success)?.data?.firstOrNull { it.id == current.id } ?: current
        if (live.dealStatus == "DEAL_FINALIZED") {
            _activeChat.value = live
            return
        }
        val note = if (language.value == AppLanguage.EN) {
            "$senderName marked this deal as finalized in chat."
        } else {
            "$senderName ने इस सौदे को चैट में पक्का (फाइनल) किया है।"
        }
        viewModelScope.launch {
            val res = repository.updateChatDealStatus(
                chat = live,
                senderName = senderName,
                dealStatus = "DEAL_FINALIZED",
                statusNote = note
            )
            if (res.isSuccess) {
                _activeChat.value = live.copy(dealStatus = "DEAL_FINALIZED", lastMessage = note)
                _statusMessage.value = if (language.value == AppLanguage.EN) {
                    "Deal marked as finalized!"
                } else {
                    "सौदा पक्का किया गया!"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Could not finalize deal"
            }
        }
    }

    fun submitComplaint(farmerName: String, subject: String, message: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.submitComplaint(farmerName, subject, message)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                if (language.value == AppLanguage.EN) "Support request sent" else "शिकायत/सहायता अनुरोध भेजा गया"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to submit"
            }
        }
    }

    fun submitSuggestion(
        farmerName: String,
        farmerLocation: String,
        category: String,
        title: String,
        description: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.submitSuggestion(
                farmerName = farmerName,
                farmerLocation = farmerLocation,
                category = category,
                title = title,
                description = description
            )
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                if (language.value == AppLanguage.EN) {
                    "Thank you! Your suggestion has been submitted."
                } else {
                    "धन्यवाद! आपका सुझाव सफलतापूर्वक भेज दिया गया है।"
                }
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to submit suggestion"
            }
        }
    }

    fun deleteMySuggestion(suggestionId: String) {
        viewModelScope.launch {
            val res = repository.deleteSuggestion(suggestionId)
            _statusMessage.value = if (res.isSuccess) {
                if (language.value == AppLanguage.EN) "Suggestion removed" else "सुझाव हटाया गया"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to remove suggestion"
            }
        }
    }

    // --- Admin Mutations ---
    fun adminSaveCropGuide(guide: CropGuide, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = adminRepository.saveCropGuide(guide)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                "Crop guide synced live to Firestore!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save guide"
            }
        }
    }

    fun adminToggleGuidePublished(guideId: String, published: Boolean) {
        viewModelScope.launch {
            val res = adminRepository.toggleGuidePublished(guideId, published)
            _statusMessage.value = if (res.isSuccess) {
                if (published) "Article published to Farmer App" else "Article unpublished (Draft)"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to update status"
            }
        }
    }

    fun adminDeleteCropGuide(guideId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteCropGuide(guideId)
            _statusMessage.value = if (res.isSuccess) "Article deleted" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminPublishNotification(item: NotificationItem, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = adminRepository.publishNotification(item)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                "Notification broadcast live!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error broadcasting notification"
            }
        }
    }

    fun adminToggleNotification(notificationId: String, active: Boolean) {
        viewModelScope.launch {
            val res = adminRepository.toggleNotificationActive(notificationId, active)
            _statusMessage.value = if (res.isSuccess) {
                if (active) "Notification active" else "Notification paused"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error updating notification"
            }
        }
    }

    fun adminDeleteNotification(notificationId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteNotification(notificationId)
            _statusMessage.value = if (res.isSuccess) "Notification deleted" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminSaveScheme(scheme: GovernmentScheme, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = adminRepository.saveGovernmentScheme(scheme)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                "Government scheme saved!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error saving scheme"
            }
        }
    }

    fun adminDeleteScheme(schemeId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteGovernmentScheme(schemeId)
            _statusMessage.value = if (res.isSuccess) "Scheme deleted" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminSaveMandiPrice(price: MandiPrice, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = adminRepository.saveMandiPrice(price)
            _statusMessage.value = if (res.isSuccess) {
                onDone()
                "Mandi price synced live!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Error saving mandi price"
            }
        }
    }

    fun adminDeleteMandiPrice(priceId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteMandiPrice(priceId)
            _statusMessage.value = if (res.isSuccess) "Mandi price deleted" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminResolveComplaint(complaintId: String, status: String, note: String) {
        viewModelScope.launch {
            val res = adminRepository.updateComplaintStatus(complaintId, status, note)
            _statusMessage.value = if (res.isSuccess) "Complaint updated" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminDeleteComplaint(complaintId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteComplaint(complaintId)
            _statusMessage.value = if (res.isSuccess) "Complaint deleted" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminUpdateSuggestion(suggestionId: String, status: String, adminResponse: String) {
        viewModelScope.launch {
            val res = adminRepository.updateSuggestionReview(suggestionId, status, adminResponse)
            _statusMessage.value = if (res.isSuccess) "Suggestion updated & synced!" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminDeleteSuggestion(suggestionId: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteSuggestion(suggestionId)
            _statusMessage.value = if (res.isSuccess) "Suggestion deleted" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminSeedCatalog() {
        viewModelScope.launch {
            val res = adminRepository.seedInitialCatalog()
            _statusMessage.value = if (res.isSuccess) {
                "Seeded ${res.getOrNull()} documents into shared Firestore database!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to seed catalog"
            }
        }
    }
}
