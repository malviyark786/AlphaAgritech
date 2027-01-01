package com.example.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FarmServicesRepository
import com.example.data.model.EnquiryStatus
import com.example.data.model.FarmServiceType
import com.example.data.model.FarmServicesCatalog
import com.example.data.model.LabourListing
import com.example.data.model.MachineryListing
import com.example.data.model.SavedServiceItem
import com.example.data.model.ServiceCategoryConfig
import com.example.data.model.ServiceEnquiry
import com.example.data.model.ServiceListingReport
import com.example.data.model.ServiceProviderProfile
import com.example.data.model.StorageFacility
import com.example.data.model.VerificationStatus
import com.example.domain.FarmServiceLocationFilter
import com.example.domain.FarmServicesFilterEngine
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PagedListUiState<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val hasLoadedOnce: Boolean = false,
    val errorMessage: String? = null
)

class FarmServicesViewModel(
    private val repository: FarmServicesRepository,
    val currentUserId: String
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private val _locationFilter = MutableStateFlow(FarmServiceLocationFilter())
    val locationFilter: StateFlow<FarmServiceLocationFilter> = _locationFilter.asStateFlow()

    fun updateLocationFilter(filter: FarmServiceLocationFilter) {
        _locationFilter.value = filter
    }

    fun resetLocationFilter() {
        _locationFilter.value = FarmServiceLocationFilter()
    }

    // --- Paginated Approved Listings ---
    private val _labourState = MutableStateFlow(PagedListUiState<LabourListing>())
    val labourState: StateFlow<PagedListUiState<LabourListing>> = _labourState.asStateFlow()
    private var lastLabourSnap: DocumentSnapshot? = null

    private val _storageState = MutableStateFlow(PagedListUiState<StorageFacility>())
    val storageState: StateFlow<PagedListUiState<StorageFacility>> = _storageState.asStateFlow()
    private var lastStorageSnap: DocumentSnapshot? = null

    private val _machineryState = MutableStateFlow(PagedListUiState<MachineryListing>())
    val machineryState: StateFlow<PagedListUiState<MachineryListing>> = _machineryState.asStateFlow()
    private var lastMachinerySnap: DocumentSnapshot? = null

    private val inFlightEnquiryKeys = mutableSetOf<String>()

    fun ensureLabourLoaded(forceRefresh: Boolean = false) {
        val current = _labourState.value
        if (!forceRefresh && (current.hasLoadedOnce || current.isLoading)) return
        viewModelScope.launch {
            _labourState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.fetchApprovedLabourPage(lastSnapshot = null)
            result.fold(
                onSuccess = { page ->
                    lastLabourSnap = page.lastSnapshot
                    _labourState.value = PagedListUiState(
                        items = page.items,
                        isLoading = false,
                        hasMore = page.hasMore,
                        hasLoadedOnce = true
                    )
                },
                onFailure = { err ->
                    _labourState.update {
                        it.copy(
                            isLoading = false,
                            hasLoadedOnce = true,
                            errorMessage = friendlyError(err)
                        )
                    }
                }
            )
        }
    }

    fun loadMoreLabour() {
        val current = _labourState.value
        if (current.isLoading || current.isLoadingMore || !current.hasMore || lastLabourSnap == null) return
        viewModelScope.launch {
            _labourState.update { it.copy(isLoadingMore = true) }
            val result = repository.fetchApprovedLabourPage(lastSnapshot = lastLabourSnap)
            result.fold(
                onSuccess = { page ->
                    lastLabourSnap = page.lastSnapshot ?: lastLabourSnap
                    val merged = (current.items + page.items).distinctBy { it.id }
                    _labourState.update {
                        it.copy(items = merged, isLoadingMore = false, hasMore = page.hasMore)
                    }
                },
                onFailure = { err ->
                    _labourState.update { it.copy(isLoadingMore = false) }
                    _statusMessage.value = friendlyError(err)
                }
            )
        }
    }

    fun ensureStorageLoaded(forceRefresh: Boolean = false) {
        val current = _storageState.value
        if (!forceRefresh && (current.hasLoadedOnce || current.isLoading)) return
        viewModelScope.launch {
            _storageState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.fetchApprovedStoragePage(lastSnapshot = null)
            result.fold(
                onSuccess = { page ->
                    lastStorageSnap = page.lastSnapshot
                    _storageState.value = PagedListUiState(
                        items = page.items,
                        isLoading = false,
                        hasMore = page.hasMore,
                        hasLoadedOnce = true
                    )
                },
                onFailure = { err ->
                    _storageState.update {
                        it.copy(
                            isLoading = false,
                            hasLoadedOnce = true,
                            errorMessage = friendlyError(err)
                        )
                    }
                }
            )
        }
    }

    fun loadMoreStorage() {
        val current = _storageState.value
        if (current.isLoading || current.isLoadingMore || !current.hasMore || lastStorageSnap == null) return
        viewModelScope.launch {
            _storageState.update { it.copy(isLoadingMore = true) }
            val result = repository.fetchApprovedStoragePage(lastSnapshot = lastStorageSnap)
            result.fold(
                onSuccess = { page ->
                    lastStorageSnap = page.lastSnapshot ?: lastStorageSnap
                    val merged = (current.items + page.items).distinctBy { it.id }
                    _storageState.update {
                        it.copy(items = merged, isLoadingMore = false, hasMore = page.hasMore)
                    }
                },
                onFailure = { err ->
                    _storageState.update { it.copy(isLoadingMore = false) }
                    _statusMessage.value = friendlyError(err)
                }
            )
        }
    }

    fun ensureMachineryLoaded(forceRefresh: Boolean = false) {
        val current = _machineryState.value
        if (!forceRefresh && (current.hasLoadedOnce || current.isLoading)) return
        viewModelScope.launch {
            _machineryState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.fetchApprovedMachineryPage(lastSnapshot = null)
            result.fold(
                onSuccess = { page ->
                    lastMachinerySnap = page.lastSnapshot
                    _machineryState.value = PagedListUiState(
                        items = page.items,
                        isLoading = false,
                        hasMore = page.hasMore,
                        hasLoadedOnce = true
                    )
                },
                onFailure = { err ->
                    _machineryState.update {
                        it.copy(
                            isLoading = false,
                            hasLoadedOnce = true,
                            errorMessage = friendlyError(err)
                        )
                    }
                }
            )
        }
    }

    fun loadMoreMachinery() {
        val current = _machineryState.value
        if (current.isLoading || current.isLoadingMore || !current.hasMore || lastMachinerySnap == null) return
        viewModelScope.launch {
            _machineryState.update { it.copy(isLoadingMore = true) }
            val result = repository.fetchApprovedMachineryPage(lastSnapshot = lastMachinerySnap)
            result.fold(
                onSuccess = { page ->
                    lastMachinerySnap = page.lastSnapshot ?: lastMachinerySnap
                    val merged = (current.items + page.items).distinctBy { it.id }
                    _machineryState.update {
                        it.copy(items = merged, isLoadingMore = false, hasMore = page.hasMore)
                    }
                },
                onFailure = { err ->
                    _machineryState.update { it.copy(isLoadingMore = false) }
                    _statusMessage.value = friendlyError(err)
                }
            )
        }
    }

    // --- Real-time User-Scoped Streams ---
    val myProviderProfile: StateFlow<ServiceProviderProfile?> =
        repository.observeMyProviderProfile(currentUserId)
            .safeCatch(null)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val myLabourListings: StateFlow<List<LabourListing>> =
        repository.observeMyLabourListings(currentUserId)
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myStorageFacilities: StateFlow<List<StorageFacility>> =
        repository.observeMyStorageFacilities(currentUserId)
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myMachineryListings: StateFlow<List<MachineryListing>> =
        repository.observeMyMachineryListings(currentUserId)
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val farmerEnquiries: StateFlow<List<ServiceEnquiry>> =
        repository.observeFarmerEnquiries(currentUserId)
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val providerEnquiries: StateFlow<List<ServiceEnquiry>> =
        repository.observeProviderEnquiries(currentUserId)
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedServices: StateFlow<List<SavedServiceItem>> =
        repository.observeSavedServices(currentUserId)
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val serviceCategories: StateFlow<List<ServiceCategoryConfig>> =
        repository.observeActiveServiceCategories()
            .safeCatch(FarmServicesCatalog.defaultCategories)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FarmServicesCatalog.defaultCategories)

    // --- Admin Streams (subscribed only while Admin Services tab is open) ---
    val adminLabourListings: StateFlow<List<LabourListing>> =
        repository.observeAdminLabourListings()
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminStorageFacilities: StateFlow<List<StorageFacility>> =
        repository.observeAdminStorageFacilities()
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminMachineryListings: StateFlow<List<MachineryListing>> =
        repository.observeAdminMachineryListings()
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminProviders: StateFlow<List<ServiceProviderProfile>> =
        repository.observeAdminProviders()
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminEnquiries: StateFlow<List<ServiceEnquiry>> =
        repository.observeAdminEnquiries()
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminReports: StateFlow<List<ServiceListingReport>> =
        repository.observeAdminReports()
            .safeCatch(emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminCategories: StateFlow<List<ServiceCategoryConfig>> =
        repository.observeAdminCategories()
            .safeCatch(FarmServicesCatalog.defaultCategories)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FarmServicesCatalog.defaultCategories)

    // --- Actions ---
    fun compressPhoto(context: Context, uri: Uri, onReady: (String) -> Unit) {
        viewModelScope.launch {
            FarmServicesRepository.compressImageUriToDataUri(context, uri).fold(
                onSuccess = { dataUri -> onReady(dataUri) },
                onFailure = { _statusMessage.value = "Could not compress selected image." }
            )
        }
    }

    fun saveProviderProfile(profile: ServiceProviderProfile, isNew: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveProviderProfile(profile, isNew).fold(
                onSuccess = {
                    _statusMessage.value = if (isNew) {
                        "Provider profile submitted for admin verification."
                    } else {
                        "Provider profile updated."
                    }
                    onDone()
                },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun saveLabourListing(listing: LabourListing, isAdminUser: Boolean = false, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveLabourListing(listing, isAdminUser).fold(
                onSuccess = {
                    _statusMessage.value = if (listing.id.isBlank()) {
                        if (isAdminUser) "Labour listing published & verified."
                        else "Listing submitted! Visible publicly once approved by Admin."
                    } else {
                        "Labour listing updated."
                    }
                    if (isAdminUser) ensureLabourLoaded(forceRefresh = true)
                    onDone()
                },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun saveStorageFacility(facility: StorageFacility, isAdminUser: Boolean = false, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveStorageFacility(facility, isAdminUser).fold(
                onSuccess = {
                    _statusMessage.value = if (facility.id.isBlank()) {
                        if (isAdminUser) "Storage facility published & verified."
                        else "Facility submitted for verification! Track it under My Listings."
                    } else {
                        "Storage facility updated."
                    }
                    if (isAdminUser) ensureStorageLoaded(forceRefresh = true)
                    onDone()
                },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun saveMachineryListing(listing: MachineryListing, isAdminUser: Boolean = false, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveMachineryListing(listing, isAdminUser).fold(
                onSuccess = {
                    _statusMessage.value = if (listing.id.isBlank()) {
                        if (isAdminUser) "Machinery listing published & verified."
                        else "Machinery submitted for verification! Track it under My Listings."
                    } else {
                        "Machinery listing updated."
                    }
                    if (isAdminUser) ensureMachineryLoaded(forceRefresh = true)
                    onDone()
                },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun updateListingAvailability(type: FarmServiceType, listingId: String, status: String) {
        viewModelScope.launch {
            repository.updateListingAvailability(type, listingId, status).fold(
                onSuccess = { _statusMessage.value = "Availability updated to $status." },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun deleteListing(type: FarmServiceType, listingId: String) {
        viewModelScope.launch {
            repository.deleteListing(type, listingId).fold(
                onSuccess = {
                    _statusMessage.value = "Listing removed."
                    when (type) {
                        FarmServiceType.LABOUR_CONNECT -> ensureLabourLoaded(forceRefresh = true)
                        FarmServiceType.STORAGE_FINDER -> ensureStorageLoaded(forceRefresh = true)
                        FarmServiceType.MACHINERY_RENTAL -> ensureMachineryLoaded(forceRefresh = true)
                    }
                },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun submitEnquiry(enquiry: ServiceEnquiry, onDone: () -> Unit = {}) {
        val key = "${currentUserId}_${enquiry.listingId}"
        if (FarmServicesFilterEngine.hasActiveDuplicateEnquiry(farmerEnquiries.value, enquiry.listingId, currentUserId)) {
            _statusMessage.value = "You already have an active enquiry for this listing. Track it in My Enquiries."
            return
        }
        if (!inFlightEnquiryKeys.add(key)) return
        viewModelScope.launch {
            try {
                repository.submitEnquiry(enquiry).fold(
                    onSuccess = { id ->
                        _statusMessage.value = "Enquiry #$id submitted (Status: Pending). Provider will respond shortly."
                        onDone()
                    },
                    onFailure = { err ->
                        _statusMessage.value = if (err.message == "DUPLICATE_ENQUIRY") {
                            "An active enquiry already exists for this listing."
                        } else {
                            friendlyError(err)
                        }
                    }
                )
            } finally {
                inFlightEnquiryKeys.remove(key)
            }
        }
    }

    fun cancelEnquiry(enquiryId: String) {
        viewModelScope.launch {
            repository.cancelEnquiryByFarmer(enquiryId).fold(
                onSuccess = { _statusMessage.value = "Enquiry cancelled." },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun respondToEnquiry(
        enquiryId: String,
        newStatus: EnquiryStatus,
        responseMessage: String,
        sharedContact: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.respondToEnquiryAsProvider(enquiryId, newStatus, responseMessage, sharedContact).fold(
                onSuccess = {
                    _statusMessage.value = "Enquiry marked as ${newStatus.labelEn}."
                    onDone()
                },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun toggleSavedService(item: SavedServiceItem) {
        val alreadySaved = savedServices.value.any { it.listingId == item.listingId }
        viewModelScope.launch {
            repository.toggleSavedService(item, alreadySaved).fold(
                onSuccess = { savedNow ->
                    _statusMessage.value = if (savedNow) "Saved to favourites." else "Removed from saved services."
                },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun submitListingReport(report: ServiceListingReport, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.submitListingReport(report).fold(
                onSuccess = {
                    _statusMessage.value = "Report submitted for admin review. Thank you."
                    onDone()
                },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    // --- Admin Actions ---
    fun adminModerateListing(
        type: FarmServiceType,
        listingId: String,
        status: VerificationStatus,
        featured: Boolean? = null,
        sponsored: Boolean? = null,
        sponsoredLabel: String? = null,
        capacityVerified: Boolean? = null
    ) {
        viewModelScope.launch {
            repository.adminModerateListing(
                serviceType = type,
                listingId = listingId,
                verificationStatus = status,
                featured = featured,
                sponsored = sponsored,
                sponsoredLabel = sponsoredLabel,
                capacityVerified = capacityVerified
            ).fold(
                onSuccess = {
                    _statusMessage.value = "Listing updated (${status.labelEn})."
                    when (type) {
                        FarmServiceType.LABOUR_CONNECT -> ensureLabourLoaded(forceRefresh = true)
                        FarmServiceType.STORAGE_FINDER -> ensureStorageLoaded(forceRefresh = true)
                        FarmServiceType.MACHINERY_RENTAL -> ensureMachineryLoaded(forceRefresh = true)
                    }
                },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun adminModerateProvider(
        providerId: String,
        status: VerificationStatus,
        subscriptionPlan: String,
        adminNote: String
    ) {
        viewModelScope.launch {
            repository.adminModerateProvider(providerId, status, subscriptionPlan, adminNote).fold(
                onSuccess = { _statusMessage.value = "Provider updated (${status.labelEn} • $subscriptionPlan)." },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun adminSaveCategoryConfig(config: ServiceCategoryConfig, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.adminSaveCategoryConfig(config).fold(
                onSuccess = {
                    _statusMessage.value = "Category & promotional pricing saved."
                    onDone()
                },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun adminResolveReport(reportId: String, status: String, adminNote: String) {
        viewModelScope.launch {
            repository.adminResolveReport(reportId, status, adminNote).fold(
                onSuccess = { _statusMessage.value = "Report updated ($status)." },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    fun adminSeedStarterServices() {
        viewModelScope.launch {
            repository.adminSeedStarterFarmServices().fold(
                onSuccess = { count ->
                    _statusMessage.value = "Seeded $count verified Farm Services & category settings."
                    ensureLabourLoaded(forceRefresh = true)
                    ensureStorageLoaded(forceRefresh = true)
                    ensureMachineryLoaded(forceRefresh = true)
                },
                onFailure = { _statusMessage.value = friendlyError(it) }
            )
        }
    }

    private fun <T> Flow<T>.safeCatch(fallback: T): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        emit(fallback)
    }

    private fun friendlyError(error: Throwable): String {
        val msg = error.message.orEmpty()
        return when {
            msg.contains("PERMISSION_DENIED", ignoreCase = true) ->
                "Permission denied. Please verify your account role or listing fields."
            msg.contains("UNAVAILABLE", ignoreCase = true) ->
                "Network unavailable. Showing cached data when possible."
            msg.isNotBlank() -> msg
            else -> "Something went wrong. Please try again."
        }
    }
}
