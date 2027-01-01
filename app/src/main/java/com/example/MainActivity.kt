package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.AdminRole
import com.example.data.firebase.FarmServicesRepository
import com.example.data.firebase.KisanAdminRepository
import com.example.data.firebase.KisanRepository
import com.example.data.model.UiState
import com.example.i18n.AppLanguage
import com.example.i18n.LanguagePreferences
import com.example.i18n.tr
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.FarmerRegistrationScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.KisanAdMobBanner
import com.example.ui.screens.AdminFarmServicesTab
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.CropInfoScreen
import com.example.ui.screens.FarmServicesHubScreen
import com.example.ui.screens.GovernmentSchemesScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LabourConnectScreen
import com.example.ui.screens.MachineryRentalScreen
import com.example.ui.screens.MandiPriceScreen
import com.example.ui.screens.MarketplaceChatScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.MyFarmScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StorageFinderScreen
import com.example.ui.screens.SuggestionBoxScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.theme.KisanMitraTheme
import com.example.viewmodel.FarmServicesViewModel
import com.example.viewmodel.KisanViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KisanMitraTheme {
                KisanMitraRoot()
            }
        }
    }
}

private enum class BottomTab(
    val labelHi: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("होम", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    MANDI("मंडी", "Mandi", Icons.Filled.CurrencyRupee, Icons.Outlined.CurrencyRupee),
    MY_FARM("खेत", "My Farm", Icons.Filled.Agriculture, Icons.Outlined.Agriculture),
    MARKETPLACE("बाज़ार", "Market", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    SUGGESTIONS("सुझाव", "Suggest", Icons.Filled.Lightbulb, Icons.Outlined.Lightbulb),
    PROFILE("प्रोफ़ाइल", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

private enum class SubScreen {
    NONE, CROP_INFO, WEATHER, CALCULATORS, SCHEMES, EDIT_PROFILE, ADMIN_PANEL, MARKETPLACE_CHAT,
    FARM_SERVICES_HUB, LABOUR_CONNECT, STORAGE_FINDER, MACHINERY_RENTAL
}

@Composable
fun KisanMitraRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val langPrefs = remember(context) { LanguagePreferences(context.applicationContext) }
    val appLanguage by langPrefs.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.HI)

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            language = appLanguage,
            onLanguageChange = { lang -> scope.launch { langPrefs.setLanguage(lang) } },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedKisanApp(
                currentUserId = user.uid,
                userEmail = user.email,
                userDisplayName = user.displayName ?: ""
            )
        }
    }
}

@Composable
private fun AuthenticatedKisanApp(
    currentUserId: String,
    userEmail: String?,
    userDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: KisanViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = KisanRepository.createConfiguredFirestore(app)
                KisanViewModel(
                    repository = KisanRepository(db),
                    adminRepository = KisanAdminRepository(db),
                    languagePreferences = LanguagePreferences(app),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val farmServicesViewModel: FarmServicesViewModel = viewModel(
        key = "farm_services_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = KisanRepository.createConfiguredFirestore(app)
                FarmServicesViewModel(
                    repository = FarmServicesRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    // Only collect lightweight global state at the root so inactive screens do NOT open
    // background Firestore listeners or trigger cross-tab recompositions.
    val language by viewModel.language.collectAsStateWithLifecycle()
    val profileState by viewModel.farmerProfile.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val farmServicesStatusMessage by farmServicesViewModel.statusMessage.collectAsStateWithLifecycle()
    val activeMarketLocation by viewModel.activeMarketLocation.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshDeviceLocation(context)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }
    LaunchedEffect(farmServicesStatusMessage) {
        farmServicesStatusMessage?.let {
            snackbarHostState.showSnackbar(it)
            farmServicesViewModel.clearStatusMessage()
        }
    }

    var selectedTab by remember { mutableStateOf(BottomTab.HOME) }
    var activeSubScreen by remember { mutableStateOf(SubScreen.NONE) }
    var marketplaceInitialTab by remember { mutableIntStateOf(0) }

    val isOnboarding = profileState is UiState.Success && (profileState as UiState.Success).data == null

    // Loading / Error / Onboarding / Sub-Screens wrapped in a Box with a persistent SnackbarHost so feedback is never dropped
    if (profileState is UiState.Loading || profileState is UiState.Error || isOnboarding || activeSubScreen != SubScreen.NONE) {
        val profile = (profileState as? UiState.Success)?.data
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                profileState is UiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                profileState is UiState.Error -> {
                    val errMsg = (profileState as UiState.Error).message
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = tr(language, "प्रोफ़ाइल लोड करने में समस्या", "Unable to load profile"),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errMsg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { signOutUser(credentialManager, scope) }) {
                                Text(tr(language, "साइन आउट करें", "Sign Out"))
                            }
                        }
                    }
                }
                isOnboarding -> {
                    FarmerRegistrationScreen(
                        language = language,
                        onLanguageChange = viewModel::setLanguage,
                        userId = currentUserId,
                        userEmail = userEmail,
                        defaultName = userDisplayName,
                        existingProfile = null,
                        onSave = { newProfile, isNew -> viewModel.saveProfile(newProfile, isNew) }
                    )
                }
                else -> when (activeSubScreen) {
                    SubScreen.CROP_INFO -> {
                        val categories by viewModel.cropCategories.collectAsStateWithLifecycle()
                        val cropGuidesState by viewModel.cropGuides.collectAsStateWithLifecycle()
                        val savedArticles by viewModel.savedArticles.collectAsStateWithLifecycle()
                        CropInfoScreen(
                            language = language,
                            categories = categories,
                            guidesState = cropGuidesState,
                            savedArticles = savedArticles,
                            onToggleSave = viewModel::toggleSaveArticle,
                            onBack = { activeSubScreen = SubScreen.NONE }
                        )
                    }
                    SubScreen.WEATHER -> {
                        val selectedDistrict by viewModel.selectedDistrict.collectAsStateWithLifecycle()
                        val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
                        WeatherScreen(
                            language = language,
                            profile = profile,
                            selectedDistrict = selectedDistrict,
                            weatherState = weatherState,
                            onSelectDistrict = viewModel::selectWeatherDistrict,
                            onRefresh = viewModel::refreshWeather,
                            onBack = { activeSubScreen = SubScreen.NONE }
                        )
                    }
                    SubScreen.CALCULATORS -> {
                        val savedCalcsState by viewModel.savedCalculations.collectAsStateWithLifecycle()
                        val plotsState by viewModel.farmPlots.collectAsStateWithLifecycle()
                        val mandiPricesState by viewModel.mandiPrices.collectAsStateWithLifecycle()
                        val farmPlots = (plotsState as? UiState.Success)?.data.orEmpty()
                        val mandiPrices = (mandiPricesState as? UiState.Success)?.data.orEmpty()
                        CalculatorsScreen(
                            language = language,
                            savedCalcsState = savedCalcsState,
                            farmPlots = farmPlots,
                            mandiPrices = mandiPrices,
                            activeLocation = activeMarketLocation,
                            onSaveCalculation = viewModel::saveCalculation,
                            onDeleteCalculation = viewModel::deleteSavedCalculation,
                            onLogExpenseToFarm = viewModel::addFarmExpense,
                            onAddActivityToFarm = viewModel::addFarmActivity,
                            onSavePlotToFarm = viewModel::saveFarmPlot,
                            onBack = { activeSubScreen = SubScreen.NONE }
                        )
                    }
                    SubScreen.SCHEMES -> {
                        val schemesState by viewModel.governmentSchemes.collectAsStateWithLifecycle()
                        val savedSchemeIds by viewModel.savedSchemeIds.collectAsStateWithLifecycle()
                        GovernmentSchemesScreen(
                            language = language,
                            profile = profile,
                            schemesState = schemesState,
                            savedSchemeIds = savedSchemeIds,
                            onToggleSaveScheme = viewModel::toggleSavedScheme,
                            onAddReminderToFarm = viewModel::addFarmActivity,
                            onBack = { activeSubScreen = SubScreen.NONE }
                        )
                    }
                    SubScreen.EDIT_PROFILE -> FarmerRegistrationScreen(
                        language = language,
                        onLanguageChange = viewModel::setLanguage,
                        userId = currentUserId,
                        userEmail = userEmail,
                        defaultName = userDisplayName,
                        existingProfile = profile,
                        onBack = { activeSubScreen = SubScreen.NONE },
                        onSave = { updated, isNew ->
                            viewModel.saveProfile(updated, isNew) { ok ->
                                if (ok) activeSubScreen = SubScreen.NONE
                            }
                        }
                    )
                    SubScreen.ADMIN_PANEL -> {
                        val adminRole by viewModel.adminRole.collectAsStateWithLifecycle()
                        val categories by viewModel.cropCategories.collectAsStateWithLifecycle()
                        val adminGuidesState by viewModel.adminCropGuides.collectAsStateWithLifecycle()
                        val adminMandiState by viewModel.adminMandiPrices.collectAsStateWithLifecycle()
                        val adminSchemesState by viewModel.adminSchemes.collectAsStateWithLifecycle()
                        val adminNotificationsState by viewModel.adminNotifications.collectAsStateWithLifecycle()
                        val adminFarmersState by viewModel.adminFarmers.collectAsStateWithLifecycle()
                        val adminComplaintsState by viewModel.adminComplaints.collectAsStateWithLifecycle()
                        val adminSuggestionsState by viewModel.adminSuggestions.collectAsStateWithLifecycle()
                        val adminWeatherDistrict by viewModel.adminWeatherDistrict.collectAsStateWithLifecycle()
                        val adminWeatherState by viewModel.adminWeatherState.collectAsStateWithLifecycle()
                        val adminWeatherHubScanState by viewModel.adminWeatherHubScanState.collectAsStateWithLifecycle()
                        AdminPanelScreen(
                            adminRole = adminRole,
                            categories = categories,
                            guidesState = adminGuidesState,
                            mandiState = adminMandiState,
                            schemesState = adminSchemesState,
                            notificationsState = adminNotificationsState,
                            farmersState = adminFarmersState,
                            complaintsState = adminComplaintsState,
                            suggestionsState = adminSuggestionsState,
                            adminWeatherDistrict = adminWeatherDistrict,
                            adminWeatherState = adminWeatherState,
                            adminWeatherHubScanState = adminWeatherHubScanState,
                            onEnsureAdminWeatherLoaded = viewModel::loadAdminWeatherIfNeeded,
                            onSelectAdminWeatherDistrict = viewModel::selectAdminWeatherDistrict,
                            onRefreshAdminWeather = viewModel::refreshAdminWeather,
                            onScanAdminWeatherHubs = viewModel::scanAdminWeatherHubs,
                            onSaveGuide = viewModel::adminSaveCropGuide,
                            onTogglePublish = viewModel::adminToggleGuidePublished,
                            onDeleteGuide = viewModel::adminDeleteCropGuide,
                            onSaveMandiPrice = viewModel::adminSaveMandiPrice,
                            onDeleteMandiPrice = viewModel::adminDeleteMandiPrice,
                            onSaveScheme = viewModel::adminSaveScheme,
                            onDeleteScheme = viewModel::adminDeleteScheme,
                            onPublishNotification = viewModel::adminPublishNotification,
                            onToggleNotification = viewModel::adminToggleNotification,
                            onDeleteNotification = viewModel::adminDeleteNotification,
                            onResolveComplaint = viewModel::adminResolveComplaint,
                            onDeleteComplaint = viewModel::adminDeleteComplaint,
                            onUpdateSuggestion = viewModel::adminUpdateSuggestion,
                            onDeleteSuggestion = viewModel::adminDeleteSuggestion,
                            onSeedCatalog = viewModel::adminSeedCatalog,
                            farmServicesTabContent = {
                                val admLabour by farmServicesViewModel.adminLabourListings.collectAsStateWithLifecycle()
                                val admStorage by farmServicesViewModel.adminStorageFacilities.collectAsStateWithLifecycle()
                                val admMachinery by farmServicesViewModel.adminMachineryListings.collectAsStateWithLifecycle()
                                val admProviders by farmServicesViewModel.adminProviders.collectAsStateWithLifecycle()
                                val admEnquiries by farmServicesViewModel.adminEnquiries.collectAsStateWithLifecycle()
                                val admReports by farmServicesViewModel.adminReports.collectAsStateWithLifecycle()
                                val admCategories by farmServicesViewModel.adminCategories.collectAsStateWithLifecycle()
                                AdminFarmServicesTab(
                                    labourListings = admLabour,
                                    storageFacilities = admStorage,
                                    machineryListings = admMachinery,
                                    providers = admProviders,
                                    enquiries = admEnquiries,
                                    reports = admReports,
                                    categories = admCategories,
                                    onModerateListing = farmServicesViewModel::adminModerateListing,
                                    onModerateProvider = farmServicesViewModel::adminModerateProvider,
                                    onSaveCategoryConfig = farmServicesViewModel::adminSaveCategoryConfig,
                                    onResolveReport = farmServicesViewModel::adminResolveReport,
                                    onSeedStarterServices = farmServicesViewModel::adminSeedStarterServices
                                )
                            },
                            onBack = { activeSubScreen = SubScreen.NONE }
                        )
                    }
                    SubScreen.MARKETPLACE_CHAT -> {
                        val activeChat by viewModel.activeChat.collectAsStateWithLifecycle()
                        val currentChat = activeChat
                        if (currentChat == null) {
                            LaunchedEffect(Unit) { activeSubScreen = SubScreen.NONE }
                        } else {
                            val marketplaceChatsState by viewModel.marketplaceChats.collectAsStateWithLifecycle()
                            val messagesState by viewModel.activeChatMessages.collectAsStateWithLifecycle()
                            val liveChat = (marketplaceChatsState as? UiState.Success)?.data
                                ?.firstOrNull { it.id == currentChat.id } ?: currentChat
                            val listingStillActive = if (liveChat.listingType == "EQUIPMENT") {
                                val equipmentListingsState by viewModel.equipmentListings.collectAsStateWithLifecycle()
                                when (val st = equipmentListingsState) {
                                    is UiState.Success -> st.data.any { it.id == liveChat.listingId }
                                    else -> true
                                }
                            } else {
                                val cropListingsState by viewModel.cropListings.collectAsStateWithLifecycle()
                                when (val st = cropListingsState) {
                                    is UiState.Success -> st.data.any { it.id == liveChat.listingId }
                                    else -> true
                                }
                            }
                            val senderDisplayName = profile?.farmerName?.ifBlank { userDisplayName }
                                ?: userDisplayName.ifBlank { "Farmer" }
                            MarketplaceChatScreen(
                                language = language,
                                currentUserId = currentUserId,
                                chat = liveChat,
                                messagesState = messagesState,
                                listingStillActive = listingStillActive,
                                onSendMessage = { text -> viewModel.sendChatMessage(senderDisplayName, text) },
                                onFinalizeDeal = { viewModel.finalizeDealInChat(senderDisplayName) },
                                onDeleteListing = {
                                    if (liveChat.listingType == "EQUIPMENT") {
                                        viewModel.deleteEquipmentListing(liveChat.listingId) {
                                            viewModel.closeActiveChat()
                                            activeSubScreen = SubScreen.NONE
                                        }
                                    } else {
                                        viewModel.deleteCropListing(liveChat.listingId) {
                                            viewModel.closeActiveChat()
                                            activeSubScreen = SubScreen.NONE
                                        }
                                    }
                                },
                                onBack = {
                                    viewModel.closeActiveChat()
                                    activeSubScreen = SubScreen.NONE
                                }
                            )
                        }
                    }
                    SubScreen.FARM_SERVICES_HUB -> {
                        val adminRole by viewModel.adminRole.collectAsStateWithLifecycle()
                        val categories by farmServicesViewModel.serviceCategories.collectAsStateWithLifecycle()
                        val providerProfile by farmServicesViewModel.myProviderProfile.collectAsStateWithLifecycle()
                        val myLabour by farmServicesViewModel.myLabourListings.collectAsStateWithLifecycle()
                        val myStorage by farmServicesViewModel.myStorageFacilities.collectAsStateWithLifecycle()
                        val myMachinery by farmServicesViewModel.myMachineryListings.collectAsStateWithLifecycle()
                        val farmerEnquiries by farmServicesViewModel.farmerEnquiries.collectAsStateWithLifecycle()
                        val providerEnquiries by farmServicesViewModel.providerEnquiries.collectAsStateWithLifecycle()
                        val savedServices by farmServicesViewModel.savedServices.collectAsStateWithLifecycle()
                        FarmServicesHubScreen(
                            language = language,
                            isAdmin = adminRole != AdminRole.NONE,
                            profile = profile,
                            categories = categories,
                            providerProfile = providerProfile,
                            myLabourListings = myLabour,
                            myStorageFacilities = myStorage,
                            myMachineryListings = myMachinery,
                            farmerEnquiries = farmerEnquiries,
                            providerEnquiries = providerEnquiries,
                            savedServices = savedServices,
                            onOpenLabour = { activeSubScreen = SubScreen.LABOUR_CONNECT },
                            onOpenStorage = { activeSubScreen = SubScreen.STORAGE_FINDER },
                            onOpenMachinery = { activeSubScreen = SubScreen.MACHINERY_RENTAL },
                            onOpenEquipment = {
                                activeSubScreen = SubScreen.NONE
                                marketplaceInitialTab = 1
                                selectedTab = BottomTab.MARKETPLACE
                            },
                            onOpenBuySell = {
                                activeSubScreen = SubScreen.NONE
                                marketplaceInitialTab = 0
                                selectedTab = BottomTab.MARKETPLACE
                            },
                            onSaveProviderProfile = farmServicesViewModel::saveProviderProfile,
                            onSaveLabourListing = farmServicesViewModel::saveLabourListing,
                            onSaveStorageFacility = farmServicesViewModel::saveStorageFacility,
                            onSaveMachineryListing = farmServicesViewModel::saveMachineryListing,
                            onCompressPhoto = { uri, cb -> farmServicesViewModel.compressPhoto(context, uri, cb) },
                            onUpdateAvailability = farmServicesViewModel::updateListingAvailability,
                            onDeleteListing = farmServicesViewModel::deleteListing,
                            onCancelEnquiry = farmServicesViewModel::cancelEnquiry,
                            onRespondEnquiry = farmServicesViewModel::respondToEnquiry,
                            onRemoveSaved = farmServicesViewModel::toggleSavedService,
                            onBack = { activeSubScreen = SubScreen.NONE }
                        )
                    }
                    SubScreen.LABOUR_CONNECT -> {
                        val adminRole by viewModel.adminRole.collectAsStateWithLifecycle()
                        val locationFilter by farmServicesViewModel.locationFilter.collectAsStateWithLifecycle()
                        val pagedState by farmServicesViewModel.labourState.collectAsStateWithLifecycle()
                        val savedServices by farmServicesViewModel.savedServices.collectAsStateWithLifecycle()
                        LabourConnectScreen(
                            language = language,
                            currentUserId = currentUserId,
                            isAdmin = adminRole != AdminRole.NONE,
                            profile = profile,
                            activeLocation = activeMarketLocation,
                            locationFilter = locationFilter,
                            pagedState = pagedState,
                            savedIds = savedServices.map { it.listingId }.toSet(),
                            onLoadInitial = { farmServicesViewModel.ensureLabourLoaded(false) },
                            onRefresh = { farmServicesViewModel.ensureLabourLoaded(true) },
                            onLoadMore = farmServicesViewModel::loadMoreLabour,
                            onLocationFilterChange = farmServicesViewModel::updateLocationFilter,
                            onUseDeviceLocation = { viewModel.refreshDeviceLocation(context) },
                            onSaveListing = farmServicesViewModel::saveLabourListing,
                            onCompressPhoto = { uri, cb -> farmServicesViewModel.compressPhoto(context, uri, cb) },
                            onSubmitEnquiry = farmServicesViewModel::submitEnquiry,
                            onToggleSave = farmServicesViewModel::toggleSavedService,
                            onReportListing = farmServicesViewModel::submitListingReport,
                            onBack = { activeSubScreen = SubScreen.NONE }
                        )
                    }
                    SubScreen.STORAGE_FINDER -> {
                        val adminRole by viewModel.adminRole.collectAsStateWithLifecycle()
                        val locationFilter by farmServicesViewModel.locationFilter.collectAsStateWithLifecycle()
                        val pagedState by farmServicesViewModel.storageState.collectAsStateWithLifecycle()
                        val savedServices by farmServicesViewModel.savedServices.collectAsStateWithLifecycle()
                        StorageFinderScreen(
                            language = language,
                            currentUserId = currentUserId,
                            isAdmin = adminRole != AdminRole.NONE,
                            profile = profile,
                            activeLocation = activeMarketLocation,
                            locationFilter = locationFilter,
                            pagedState = pagedState,
                            savedIds = savedServices.map { it.listingId }.toSet(),
                            onLoadInitial = { farmServicesViewModel.ensureStorageLoaded(false) },
                            onRefresh = { farmServicesViewModel.ensureStorageLoaded(true) },
                            onLoadMore = farmServicesViewModel::loadMoreStorage,
                            onLocationFilterChange = farmServicesViewModel::updateLocationFilter,
                            onUseDeviceLocation = { viewModel.refreshDeviceLocation(context) },
                            onSaveFacility = farmServicesViewModel::saveStorageFacility,
                            onCompressPhoto = { uri, cb -> farmServicesViewModel.compressPhoto(context, uri, cb) },
                            onSubmitEnquiry = farmServicesViewModel::submitEnquiry,
                            onToggleSave = farmServicesViewModel::toggleSavedService,
                            onReportListing = farmServicesViewModel::submitListingReport,
                            onBack = { activeSubScreen = SubScreen.NONE }
                        )
                    }
                    SubScreen.MACHINERY_RENTAL -> {
                        val adminRole by viewModel.adminRole.collectAsStateWithLifecycle()
                        val locationFilter by farmServicesViewModel.locationFilter.collectAsStateWithLifecycle()
                        val pagedState by farmServicesViewModel.machineryState.collectAsStateWithLifecycle()
                        val savedServices by farmServicesViewModel.savedServices.collectAsStateWithLifecycle()
                        MachineryRentalScreen(
                            language = language,
                            currentUserId = currentUserId,
                            isAdmin = adminRole != AdminRole.NONE,
                            profile = profile,
                            activeLocation = activeMarketLocation,
                            locationFilter = locationFilter,
                            pagedState = pagedState,
                            savedIds = savedServices.map { it.listingId }.toSet(),
                            onLoadInitial = { farmServicesViewModel.ensureMachineryLoaded(false) },
                            onRefresh = { farmServicesViewModel.ensureMachineryLoaded(true) },
                            onLoadMore = farmServicesViewModel::loadMoreMachinery,
                            onLocationFilterChange = farmServicesViewModel::updateLocationFilter,
                            onUseDeviceLocation = { viewModel.refreshDeviceLocation(context) },
                            onSaveMachinery = farmServicesViewModel::saveMachineryListing,
                            onCompressPhoto = { uri, cb -> farmServicesViewModel.compressPhoto(context, uri, cb) },
                            onSubmitEnquiry = farmServicesViewModel::submitEnquiry,
                            onToggleSave = farmServicesViewModel::toggleSavedService,
                            onReportListing = farmServicesViewModel::submitListingReport,
                            onBack = { activeSubScreen = SubScreen.NONE }
                        )
                    }
                    SubScreen.NONE -> Unit
                }
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding()
            )
        }
        return
    }

    val profile = (profileState as? UiState.Success)?.data

    // Return to Home tab on system back press from secondary bottom tabs
    BackHandler(enabled = selectedTab != BottomTab.HOME) {
        selectedTab = BottomTab.HOME
    }

    val showBannerAd = selectedTab == BottomTab.HOME ||
        selectedTab == BottomTab.MANDI ||
        selectedTab == BottomTab.MARKETPLACE

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Column {
                if (showBannerAd) {
                    KisanAdMobBanner()
                }
                NavigationBar(
                    windowInsets = WindowInsets.navigationBars,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    BottomTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (tab == BottomTab.MARKETPLACE && selectedTab != BottomTab.MARKETPLACE) {
                                    marketplaceInitialTab = 0
                                }
                                selectedTab = tab
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.labelEn
                                )
                            },
                            label = {
                                Text(
                                    text = tr(language, tab.labelHi, tab.labelEn),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                BottomTab.HOME -> {
                    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
                    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
                    val plotsState by viewModel.farmPlots.collectAsStateWithLifecycle()
                    val activitiesState by viewModel.farmActivities.collectAsStateWithLifecycle()
                    val mandiPricesState by viewModel.mandiPrices.collectAsStateWithLifecycle()
                    HomeDashboardScreen(
                        language = language,
                        onLanguageChange = viewModel::setLanguage,
                        profile = profile,
                        weatherState = weatherState,
                        notifications = notifications,
                        farmPlots = (plotsState as? UiState.Success)?.data.orEmpty(),
                        farmActivities = (activitiesState as? UiState.Success)?.data.orEmpty(),
                        mandiPrices = (mandiPricesState as? UiState.Success)?.data.orEmpty(),
                        activeLocation = activeMarketLocation,
                        onToggleActivity = viewModel::toggleFarmActivity,
                        onOpenMandi = { selectedTab = BottomTab.MANDI },
                        onOpenWeather = { activeSubScreen = SubScreen.WEATHER },
                        onOpenCrops = { activeSubScreen = SubScreen.CROP_INFO },
                        onOpenMyFarm = { selectedTab = BottomTab.MY_FARM },
                        onOpenCalculators = { activeSubScreen = SubScreen.CALCULATORS },
                        onOpenSchemes = { activeSubScreen = SubScreen.SCHEMES },
                        onOpenBuySell = {
                            marketplaceInitialTab = 0
                            selectedTab = BottomTab.MARKETPLACE
                        },
                        onOpenEquipment = {
                            marketplaceInitialTab = 1
                            selectedTab = BottomTab.MARKETPLACE
                        },
                        onOpenShops = {
                            marketplaceInitialTab = 3
                            selectedTab = BottomTab.MARKETPLACE
                        },
                        onOpenEducation = {
                            marketplaceInitialTab = 4
                            selectedTab = BottomTab.MARKETPLACE
                        },
                        onOpenFarmServicesHub = { activeSubScreen = SubScreen.FARM_SERVICES_HUB },
                        onOpenLabourConnect = { activeSubScreen = SubScreen.LABOUR_CONNECT },
                        onOpenStorageFinder = { activeSubScreen = SubScreen.STORAGE_FINDER },
                        onOpenMachineryRental = { activeSubScreen = SubScreen.MACHINERY_RENTAL }
                    )
                }
                BottomTab.MANDI -> {
                    val mandiPricesState by viewModel.mandiPrices.collectAsStateWithLifecycle()
                    MandiPriceScreen(
                        language = language,
                        pricesState = mandiPricesState,
                        activeLocation = activeMarketLocation
                    )
                }
                BottomTab.MY_FARM -> {
                    val plotsState by viewModel.farmPlots.collectAsStateWithLifecycle()
                    val expensesState by viewModel.farmExpenses.collectAsStateWithLifecycle()
                    val activitiesState by viewModel.farmActivities.collectAsStateWithLifecycle()
                    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
                    MyFarmScreen(
                        language = language,
                        plotsState = plotsState,
                        expensesState = expensesState,
                        activitiesState = activitiesState,
                        weatherState = weatherState,
                        onSavePlot = viewModel::saveFarmPlot,
                        onDeletePlot = viewModel::deleteFarmPlot,
                        onAddExpense = viewModel::addFarmExpense,
                        onDeleteExpense = viewModel::deleteFarmExpense,
                        onAddActivity = viewModel::addFarmActivity,
                        onGenerateStageReminders = viewModel::addFarmActivitiesBatch,
                        onToggleActivity = viewModel::toggleFarmActivity,
                        onDeleteActivity = viewModel::deleteFarmActivity
                    )
                }
                BottomTab.MARKETPLACE -> {
                    val cropListingsState by viewModel.cropListings.collectAsStateWithLifecycle()
                    val equipmentListingsState by viewModel.equipmentListings.collectAsStateWithLifecycle()
                    val marketplaceChatsState by viewModel.marketplaceChats.collectAsStateWithLifecycle()
                    val isResolvingLocation by viewModel.isResolvingLocation.collectAsStateWithLifecycle()
                    MarketplaceScreen(
                        language = language,
                        initialTab = marketplaceInitialTab,
                        currentUserId = currentUserId,
                        profile = profile,
                        activeLocation = activeMarketLocation,
                        isResolvingLocation = isResolvingLocation,
                        hasPromptedLocationInSession = viewModel.hasPromptedLocationInSession,
                        onMarkLocationPrompted = viewModel::markLocationPromptedInSession,
                        onRefreshDeviceLocation = { viewModel.refreshDeviceLocation(context) },
                        cropListingsState = cropListingsState,
                        equipmentListingsState = equipmentListingsState,
                        chatsState = marketplaceChatsState,
                        onAddCropListing = viewModel::addCropListing,
                        onDeleteCropListing = { id -> viewModel.deleteCropListing(id) },
                        onAddEquipmentListing = viewModel::addEquipmentListing,
                        onDeleteEquipmentListing = { id -> viewModel.deleteEquipmentListing(id) },
                        onStartListingChat = { listingId, listingType, listingTitle, listingSummary, sellerId, sellerName ->
                            val buyerName = profile?.farmerName?.ifBlank { userDisplayName }
                                ?: userDisplayName.ifBlank { "Farmer" }
                            viewModel.openListingChat(
                                listingId = listingId,
                                listingType = listingType,
                                listingTitle = listingTitle,
                                listingSummary = listingSummary,
                                sellerId = sellerId,
                                sellerName = sellerName,
                                buyerName = buyerName
                            ) {
                                activeSubScreen = SubScreen.MARKETPLACE_CHAT
                            }
                        },
                        onOpenChat = { chat ->
                            viewModel.openExistingChat(chat) {
                                activeSubScreen = SubScreen.MARKETPLACE_CHAT
                            }
                        },
                        onAddActivityToFarm = viewModel::addFarmActivity
                    )
                }
                BottomTab.SUGGESTIONS -> {
                    val mySuggestionsState by viewModel.mySuggestions.collectAsStateWithLifecycle()
                    SuggestionBoxScreen(
                        language = language,
                        profile = profile,
                        suggestionsState = mySuggestionsState,
                        onSubmitSuggestion = { category, title, description, onDone ->
                            val farmerName = profile?.farmerName?.ifBlank { userDisplayName }
                                ?: userDisplayName.ifBlank { "Farmer" }
                            val farmerLocation = listOfNotNull(
                                profile?.village?.takeIf { it.isNotBlank() },
                                profile?.district?.takeIf { it.isNotBlank() },
                                profile?.state?.takeIf { it.isNotBlank() }
                            ).joinToString(", ")
                            viewModel.submitSuggestion(
                                farmerName = farmerName,
                                farmerLocation = farmerLocation,
                                category = category,
                                title = title,
                                description = description,
                                onDone = onDone
                            )
                        },
                        onDeleteSuggestion = viewModel::deleteMySuggestion
                    )
                }
                BottomTab.PROFILE -> {
                    val adminRole by viewModel.adminRole.collectAsStateWithLifecycle()
                    ProfileScreen(
                        language = language,
                        onLanguageChange = viewModel::setLanguage,
                        profile = profile,
                        userEmail = userEmail,
                        adminRole = adminRole,
                        onEditProfile = { activeSubScreen = SubScreen.EDIT_PROFILE },
                        onOpenAdminPanel = { activeSubScreen = SubScreen.ADMIN_PANEL },
                        onSubmitComplaint = { subj, msg, done ->
                            viewModel.submitComplaint(profile?.farmerName ?: "Farmer", subj, msg, done)
                        },
                        onSignOut = {
                            signOutUser(credentialManager, scope)
                        },
                        onDeleteAccount = {
                            viewModel.deleteAccountData { deleted ->
                                if (deleted) {
                                    signOutUser(credentialManager, scope)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
