package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

enum class FarmServiceType(val titleHi: String, val titleEn: String) {
    LABOUR_CONNECT("कृषि श्रमिक सेवा", "Labour Connect"),
    STORAGE_FINDER("भंडारण व कोल्ड स्टोरेज", "Storage Finder"),
    MACHINERY_RENTAL("कृषि मशीनरी किराया", "Machinery Rental");

    companion object {
        fun fromRaw(raw: String): FarmServiceType =
            entries.firstOrNull { it.name == raw } ?: LABOUR_CONNECT
    }
}

enum class LabourListingMode(val labelHi: String, val labelEn: String) {
    WORKER_AVAILABLE("श्रमिक उपलब्ध", "Workers Available"),
    LABOUR_REQUIREMENT("श्रमिक आवश्यकता", "Labour Needed");

    companion object {
        fun fromRaw(raw: String): LabourListingMode =
            entries.firstOrNull { it.name == raw } ?: WORKER_AVAILABLE
    }
}

enum class StorageCategory(val labelHi: String, val labelEn: String) {
    COLD_STORAGE("कोल्ड स्टोरेज", "Cold Storage"),
    WAREHOUSE("गोदाम / वेयरहाउस", "Warehouse"),
    GRAIN_SILO("अनाज साइलो", "Grain Silo"),
    PACKHOUSE("पैकहाउस", "Packhouse");

    companion object {
        fun fromRaw(raw: String): StorageCategory =
            entries.firstOrNull { it.name == raw } ?: WAREHOUSE
    }
}

enum class MachineryCategory(val labelHi: String, val labelEn: String) {
    TRACTOR("ट्रैक्टर", "Tractor"),
    HARVESTER("हार्वेस्टर", "Harvester"),
    ROTAVATOR("रोटावेटर", "Rotavator"),
    SEED_DRILL("सीड ड्रिल", "Seed Drill"),
    CULTIVATOR("कल्टीवेटर", "Cultivator"),
    SPRAYER("स्प्रेयर", "Sprayer"),
    THRESHER("थ्रेशर", "Thresher"),
    OTHER("अन्य उपकरण", "Other Equipment");

    companion object {
        fun fromRaw(raw: String): MachineryCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class VerificationStatus(val labelHi: String, val labelEn: String) {
    PENDING("सत्यापन लंबित", "Pending Review"),
    APPROVED("सत्यापित", "Verified"),
    REJECTED("अस्वीकृत", "Rejected"),
    SUSPENDED("निलंबित", "Suspended");

    companion object {
        fun fromRaw(raw: String): VerificationStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class EnquiryStatus(val labelHi: String, val labelEn: String) {
    PENDING("लंबित", "Pending"),
    ACCEPTED("स्वीकृत", "Accepted"),
    REJECTED("अस्वीकृत", "Rejected"),
    CONTACTED("संपर्क किया गया", "Contacted"),
    COMPLETED("पूर्ण", "Completed"),
    CANCELLED("रद्द", "Cancelled");

    val isTerminal: Boolean
        get() = this == REJECTED || this == COMPLETED || this == CANCELLED

    companion object {
        fun fromRaw(raw: String): EnquiryStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class LabourListing(
    @DocumentId val id: String = "",
    val providerUserId: String = "",
    val providerName: String = "",
    val serviceCategory: String = FarmServiceType.LABOUR_CONNECT.name,
    val listingMode: String = LabourListingMode.WORKER_AVAILABLE.name,
    val title: String = "",
    val description: String = "",
    val workCategory: String = "Harvesting",
    val skills: List<String> = emptyList(),
    val workersCount: Int = 1,
    val workDate: String = "",
    val pricingType: String = "DAILY_WAGE",
    val priceAmountInr: Double = 0.0,
    val pricingUnit: String = "per_day",
    val state: String = "",
    val district: String = "",
    val tehsil: String = "",
    val village: String = "",
    val locationSummary: String = "",
    val serviceRadiusKm: Double = 25.0,
    val contactVisibleOnApproved: Boolean = false,
    val contactHint: String = "",
    val availabilityStatus: String = "AVAILABLE",
    val images: List<String> = emptyList(),
    val verificationStatus: String = VerificationStatus.PENDING.name,
    val featured: Boolean = false,
    val sponsored: Boolean = false,
    val sponsoredLabel: String = "",
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StorageFacility(
    @DocumentId val id: String = "",
    val providerUserId: String = "",
    val providerName: String = "",
    val serviceCategory: String = FarmServiceType.STORAGE_FINDER.name,
    val title: String = "",
    val description: String = "",
    val storageCategory: String = StorageCategory.WAREHOUSE.name,
    val supportedCrops: List<String> = emptyList(),
    val totalCapacityMt: Double = 0.0,
    val availableCapacityMt: Double = 0.0,
    val capacityVerified: Boolean = false,
    val priceAmountInr: Double = 0.0,
    val pricingUnit: String = "PER_QUINTAL_MONTH",
    val address: String = "",
    val state: String = "",
    val district: String = "",
    val tehsil: String = "",
    val village: String = "",
    val locationSummary: String = "",
    val serviceRadiusKm: Double = 40.0,
    val contactVisibleOnApproved: Boolean = false,
    val contactHint: String = "",
    val availabilityStatus: String = "AVAILABLE",
    val images: List<String> = emptyList(),
    val verificationStatus: String = VerificationStatus.PENDING.name,
    val featured: Boolean = false,
    val sponsored: Boolean = false,
    val sponsoredLabel: String = "",
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MachineryListing(
    @DocumentId val id: String = "",
    val providerUserId: String = "",
    val providerName: String = "",
    val serviceCategory: String = FarmServiceType.MACHINERY_RENTAL.name,
    val title: String = "",
    val description: String = "",
    val machineryCategory: String = MachineryCategory.TRACTOR.name,
    val brandModel: String = "",
    val horsepowerOrSpec: String = "",
    val ratePerHourInr: Double = 0.0,
    val ratePerDayInr: Double = 0.0,
    val ratePerAcreInr: Double = 0.0,
    val primaryPricingUnit: String = "PER_HOUR",
    val includesOperator: Boolean = true,
    val includesFuel: Boolean = false,
    val state: String = "",
    val district: String = "",
    val tehsil: String = "",
    val village: String = "",
    val locationSummary: String = "",
    val serviceRadiusKm: Double = 30.0,
    val contactVisibleOnApproved: Boolean = false,
    val contactHint: String = "",
    val availabilityStatus: String = "AVAILABLE",
    val images: List<String> = emptyList(),
    val verificationStatus: String = VerificationStatus.PENDING.name,
    val featured: Boolean = false,
    val sponsored: Boolean = false,
    val sponsoredLabel: String = "",
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceProviderProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessName: String = "",
    val ownerName: String = "",
    val serviceCategories: List<String> = listOf(FarmServiceType.LABOUR_CONNECT.name),
    val description: String = "",
    val state: String = "",
    val district: String = "",
    val tehsil: String = "",
    val village: String = "",
    val serviceRadiusKm: Double = 30.0,
    val businessHours: String = "7:00 AM - 7:00 PM",
    val contactPhone: String = "",
    val verificationStatus: String = VerificationStatus.PENDING.name,
    val subscriptionPlan: String = "FREE",
    val adminNote: String = "",
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceEnquiry(
    @DocumentId val id: String = "",
    val listingId: String = "",
    val serviceCategory: String = FarmServiceType.LABOUR_CONNECT.name,
    val listingTitle: String = "",
    val farmerUserId: String = "",
    val farmerName: String = "",
    val farmerPhone: String = "",
    val providerUserId: String = "",
    val providerName: String = "",
    val providerContactShared: String = "",
    val farmerLocation: String = "",
    val preferredDate: String = "",
    val quantityOrDuration: String = "",
    val message: String = "",
    val status: String = EnquiryStatus.PENDING.name,
    val providerResponse: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedServiceItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val listingId: String = "",
    val serviceCategory: String = FarmServiceType.LABOUR_CONNECT.name,
    val listingTitle: String = "",
    val providerName: String = "",
    val locationSummary: String = "",
    val priceSummary: String = "",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceCategoryConfig(
    @DocumentId val id: String = "",
    val serviceType: String = FarmServiceType.LABOUR_CONNECT.name,
    val nameEn: String = "",
    val nameHi: String = "",
    val descriptionEn: String = "",
    val descriptionHi: String = "",
    val freeListingEnabled: Boolean = true,
    val featuredListingFeeInr: Double = 0.0,
    val sponsoredCampaignFeeInr: Double = 0.0,
    val partnershipPlanFeeInr: Double = 0.0,
    val promoBannerText: String = "",
    val sortOrder: Int = 0,
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceListingReport(
    @DocumentId val id: String = "",
    val reporterUserId: String = "",
    val reporterName: String = "",
    val listingId: String = "",
    val serviceCategory: String = FarmServiceType.LABOUR_CONNECT.name,
    val listingTitle: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "OPEN",
    val adminNote: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

object FarmServicesCatalog {
    val labourWorkCategories = listOf(
        "Harvesting",
        "Sowing & Transplanting",
        "Weeding & Interculture",
        "Spraying",
        "Irrigation",
        "Loading & Grading",
        "Orchard Care",
        "General Farm Work"
    )

    val storageCropTypes = listOf(
        "Wheat",
        "Rice",
        "Potato",
        "Onion",
        "Vegetables",
        "Fruits",
        "Pulses",
        "Soybean",
        "Cotton",
        "Spices",
        "Other Crops"
    )

    val storagePricingUnits = listOf(
        "PER_QUINTAL_MONTH" to "₹ / Quintal / Month",
        "PER_BAG_MONTH" to "₹ / Bag / Month",
        "PER_MT_MONTH" to "₹ / MT / Month",
        "PER_CRATE_DAY" to "₹ / Crate / Day",
        "NEGOTIABLE" to "Negotiable"
    )

    val defaultCategories: List<ServiceCategoryConfig> = listOf(
        ServiceCategoryConfig(
            id = "cat_labour_connect",
            serviceType = FarmServiceType.LABOUR_CONNECT.name,
            nameEn = "Labour Connect",
            nameHi = "कृषि श्रमिक सेवा",
            descriptionEn = "Find agricultural workers or post seasonal farm labour requirements.",
            descriptionHi = "कृषि श्रमिक खोजें या अपने खेत के लिए श्रमिक आवश्यकता पोस्ट करें।",
            freeListingEnabled = true,
            featuredListingFeeInr = 149.0,
            sponsoredCampaignFeeInr = 699.0,
            partnershipPlanFeeInr = 1999.0,
            promoBannerText = "Free browsing & enquiries for farmers",
            sortOrder = 1,
            active = true
        ),
        ServiceCategoryConfig(
            id = "cat_storage_finder",
            serviceType = FarmServiceType.STORAGE_FINDER.name,
            nameEn = "Storage Finder",
            nameHi = "भंडारण व कोल्ड स्टोरेज",
            descriptionEn = "Discover verified warehouses, grain silos & cold storage facilities.",
            descriptionHi = "सत्यापित गोदाम, अनाज साइलो और कोल्ड स्टोरेज सुविधाएं खोजें।",
            freeListingEnabled = true,
            featuredListingFeeInr = 299.0,
            sponsoredCampaignFeeInr = 1499.0,
            partnershipPlanFeeInr = 3999.0,
            promoBannerText = "Free storage discovery for farmers • Verified capacity badges",
            sortOrder = 2,
            active = true
        ),
        ServiceCategoryConfig(
            id = "cat_machinery_rental",
            serviceType = FarmServiceType.MACHINERY_RENTAL.name,
            nameEn = "Machinery Rental",
            nameHi = "कृषि मशीनरी किराया",
            descriptionEn = "Rent tractors, harvesters, rotavators, seed drills & sprayers nearby.",
            descriptionHi = "नज़दीकी ट्रैक्टर, हार्वेस्टर, रोटावेटर, सीड ड्रिल व स्प्रेयर किराए पर लें।",
            freeListingEnabled = true,
            featuredListingFeeInr = 199.0,
            sponsoredCampaignFeeInr = 999.0,
            partnershipPlanFeeInr = 2499.0,
            promoBannerText = "Compare hourly, daily & per-acre rates directly with owners",
            sortOrder = 3,
            active = true
        )
    )

    fun starterLabourListings(adminUid: String): List<LabourListing> = listOf(
        LabourListing(
            id = "seed_labour_lko_1",
            providerUserId = adminUid,
            providerName = "Awadh Kisan Shramik Samuh",
            listingMode = LabourListingMode.WORKER_AVAILABLE.name,
            title = "10 Skilled Wheat & Paddy Harvesting Workers",
            description = "Experienced local farm labour group available for harvesting, bundling, and threshing across Lucknow & Barabanki.",
            workCategory = "Harvesting",
            skills = listOf("Harvesting", "Threshing", "Bundling"),
            workersCount = 10,
            workDate = "Immediate",
            pricingType = "DAILY_WAGE",
            priceAmountInr = 450.0,
            pricingUnit = "per_day",
            state = "Uttar Pradesh",
            district = "Lucknow",
            tehsil = "Mohanlalganj",
            village = "Nigoha",
            locationSummary = "Nigoha, Mohanlalganj, Lucknow",
            serviceRadiusKm = 30.0,
            contactHint = "Enquiry response within 2 hrs • 7 AM - 7 PM",
            availabilityStatus = "AVAILABLE",
            verificationStatus = VerificationStatus.APPROVED.name,
            featured = true,
            sponsored = false,
            active = true
        ),
        LabourListing(
            id = "seed_labour_ind_2",
            providerUserId = adminUid,
            providerName = "Malwa Krishi Labour Team",
            listingMode = LabourListingMode.WORKER_AVAILABLE.name,
            title = "6 Experienced Weeding & Spraying Workers",
            description = "Trained workers for soybean & wheat weeding, fertilizer top-dressing, and knapsack spraying.",
            workCategory = "Weeding & Interculture",
            skills = listOf("Weeding", "Spraying", "Sowing"),
            workersCount = 6,
            workDate = "Flexible",
            pricingType = "PER_ACRE",
            priceAmountInr = 1200.0,
            pricingUnit = "per_acre",
            state = "Madhya Pradesh",
            district = "Indore",
            tehsil = "Depalpur",
            village = "Betma",
            locationSummary = "Betma, Depalpur, Indore",
            serviceRadiusKm = 35.0,
            contactHint = "Contact via Enquiry • 8 AM - 6 PM",
            availabilityStatus = "AVAILABLE",
            verificationStatus = VerificationStatus.APPROVED.name,
            featured = false,
            sponsored = false,
            active = true
        ),
        LabourListing(
            id = "seed_labour_ldh_3",
            providerUserId = adminUid,
            providerName = "Doaba Paddy Transplanters",
            listingMode = LabourListingMode.WORKER_AVAILABLE.name,
            title = "12 Paddy Transplanting & Nursery Specialists",
            description = "Fast line-transplanting group with own tools. Negotiable per-acre group rate.",
            workCategory = "Sowing & Transplanting",
            skills = listOf("Transplanting", "Nursery Prep", "Irrigation"),
            workersCount = 12,
            workDate = "Seasonal Booking Open",
            pricingType = "NEGOTIABLE",
            priceAmountInr = 0.0,
            pricingUnit = "negotiable",
            state = "Punjab",
            district = "Ludhiana",
            tehsil = "Jagraon",
            village = "Mullanpur",
            locationSummary = "Mullanpur, Jagraon, Ludhiana",
            serviceRadiusKm = 40.0,
            contactHint = "Enquiry desk active daily",
            availabilityStatus = "AVAILABLE",
            verificationStatus = VerificationStatus.APPROVED.name,
            featured = false,
            sponsored = true,
            sponsoredLabel = "Sponsored",
            active = true
        )
    )

    fun starterStorageFacilities(adminUid: String): List<StorageFacility> = listOf(
        StorageFacility(
            id = "seed_storage_lko_1",
            providerUserId = adminUid,
            providerName = "Gomti Multi-Chamber Cold Storage",
            title = "Gomti Agro Cold Storage & Potato Chambers",
            description = "Temperature and humidity monitored cold storage with 24x7 DG backup, weighbridge, and grading shed.",
            storageCategory = StorageCategory.COLD_STORAGE.name,
            supportedCrops = listOf("Potato", "Vegetables", "Fruits", "Onion"),
            totalCapacityMt = 6000.0,
            availableCapacityMt = 1450.0,
            capacityVerified = true,
            priceAmountInr = 135.0,
            pricingUnit = "PER_QUINTAL_MONTH",
            address = "Sitapur Road, Near Itaunja Mandi, Lucknow",
            state = "Uttar Pradesh",
            district = "Lucknow",
            tehsil = "Bakshi Ka Talab",
            village = "Itaunja",
            locationSummary = "Itaunja, Lucknow, Uttar Pradesh",
            serviceRadiusKm = 50.0,
            contactHint = "Office hours 9 AM - 6 PM • Submit enquiry for slot",
            availabilityStatus = "AVAILABLE",
            verificationStatus = VerificationStatus.APPROVED.name,
            featured = true,
            sponsored = true,
            sponsoredLabel = "Sponsored",
            active = true
        ),
        StorageFacility(
            id = "seed_storage_mp_2",
            providerUserId = adminUid,
            providerName = "Narmada WDRA Grain Warehouse",
            title = "Narmada Scientific Wheat & Soybean Warehouse",
            description = "Moisture-checked fumigated grain storage with WDRA receipt support for wheat, rice, soybean, and pulses.",
            storageCategory = StorageCategory.WAREHOUSE.name,
            supportedCrops = listOf("Wheat", "Rice", "Soybean", "Pulses"),
            totalCapacityMt = 8500.0,
            availableCapacityMt = 2200.0,
            capacityVerified = true,
            priceAmountInr = 85.0,
            pricingUnit = "PER_QUINTAL_MONTH",
            address = "AB Road Industrial Area, Dewas Naka, Indore",
            state = "Madhya Pradesh",
            district = "Indore",
            tehsil = "Sanwer",
            village = "Manglia",
            locationSummary = "Manglia, Indore, Madhya Pradesh",
            serviceRadiusKm = 60.0,
            contactHint = "Submit enquiry for current stock availability",
            availabilityStatus = "AVAILABLE",
            verificationStatus = VerificationStatus.APPROVED.name,
            featured = true,
            sponsored = false,
            active = true
        ),
        StorageFacility(
            id = "seed_storage_mh_3",
            providerUserId = adminUid,
            providerName = "Sahyadri Fresh Packhouse & Cold Chain",
            title = "Sahyadri Pre-Cooling & Fruit Cold Storage",
            description = "Forced-air pre-cooling and chamber storage ideal for grapes, pomegranate, onion, and fresh vegetables.",
            storageCategory = StorageCategory.PACKHOUSE.name,
            supportedCrops = listOf("Fruits", "Onion", "Vegetables"),
            totalCapacityMt = 3200.0,
            availableCapacityMt = 640.0,
            capacityVerified = true,
            priceAmountInr = 25.0,
            pricingUnit = "PER_CRATE_DAY",
            address = "Pimpalgaon Baswant Highway, Nashik",
            state = "Maharashtra",
            district = "Nashik",
            tehsil = "Niphad",
            village = "Pimpalgaon",
            locationSummary = "Pimpalgaon, Niphad, Nashik",
            serviceRadiusKm = 45.0,
            contactHint = "24x7 intake during harvest season",
            availabilityStatus = "LIMITED",
            verificationStatus = VerificationStatus.APPROVED.name,
            featured = false,
            sponsored = false,
            active = true
        )
    )

    fun starterMachineryListings(adminUid: String): List<MachineryListing> = listOf(
        MachineryListing(
            id = "seed_machinery_lko_1",
            providerUserId = adminUid,
            providerName = "Shakti Custom Hiring Centre",
            title = "John Deere 5310 (55 HP) + 7ft Rotavator",
            description = "Well-maintained 4WD tractor with heavy-duty 7ft rotavator and experienced operator for quick seedbed preparation.",
            machineryCategory = MachineryCategory.ROTAVATOR.name,
            brandModel = "John Deere 5310 + Shaktiman 7ft",
            horsepowerOrSpec = "55 HP • 4WD",
            ratePerHourInr = 850.0,
            ratePerDayInr = 6200.0,
            ratePerAcreInr = 1350.0,
            primaryPricingUnit = "PER_HOUR",
            includesOperator = true,
            includesFuel = true,
            state = "Uttar Pradesh",
            district = "Lucknow",
            tehsil = "Mohanlalganj",
            village = "Gosainganj",
            locationSummary = "Gosainganj, Lucknow, Uttar Pradesh",
            serviceRadiusKm = 30.0,
            contactHint = "Same-day slot confirmation via enquiry",
            availabilityStatus = "AVAILABLE",
            verificationStatus = VerificationStatus.APPROVED.name,
            featured = true,
            sponsored = true,
            sponsoredLabel = "Sponsored",
            active = true
        ),
        MachineryListing(
            id = "seed_machinery_pb_2",
            providerUserId = adminUid,
            providerName = "Satluj Harvester Rentals",
            title = "Kartar 4000 Combine Harvester",
            description = "High-output combine harvester for wheat & paddy with straw management attachment and trained crew.",
            machineryCategory = MachineryCategory.HARVESTER.name,
            brandModel = "Kartar 4000 Deluxe",
            horsepowerOrSpec = "101 HP • 14ft Cutter Bar",
            ratePerHourInr = 1900.0,
            ratePerDayInr = 14500.0,
            ratePerAcreInr = 2200.0,
            primaryPricingUnit = "PER_ACRE",
            includesOperator = true,
            includesFuel = true,
            state = "Punjab",
            district = "Ludhiana",
            tehsil = "Khanna",
            village = "Samrala",
            locationSummary = "Samrala, Ludhiana, Punjab",
            serviceRadiusKm = 60.0,
            contactHint = "Advance booking open via enquiry",
            availabilityStatus = "AVAILABLE",
            verificationStatus = VerificationStatus.APPROVED.name,
            featured = true,
            sponsored = false,
            active = true
        ),
        MachineryListing(
            id = "seed_machinery_mp_3",
            providerUserId = adminUid,
            providerName = "Kisan Seva Machinery Bank",
            title = "Mahindra 575 DI + Zero-Till Seed Drill",
            description = "Precision 11-tyne seed-cum-fertilizer drill with tractor for timely wheat and gram sowing.",
            machineryCategory = MachineryCategory.SEED_DRILL.name,
            brandModel = "Mahindra 575 DI XP Plus",
            horsepowerOrSpec = "47 HP • 11-Tyne Drill",
            ratePerHourInr = 700.0,
            ratePerDayInr = 5000.0,
            ratePerAcreInr = 950.0,
            primaryPricingUnit = "PER_ACRE",
            includesOperator = true,
            includesFuel = false,
            state = "Madhya Pradesh",
            district = "Indore",
            tehsil = "Mhow",
            village = "Rau",
            locationSummary = "Rau, Indore, Madhya Pradesh",
            serviceRadiusKm = 25.0,
            contactHint = "Submit enquiry with acreage & sowing date",
            availabilityStatus = "AVAILABLE",
            verificationStatus = VerificationStatus.APPROVED.name,
            featured = false,
            sponsored = false,
            active = true
        ),
        MachineryListing(
            id = "seed_machinery_hr_4",
            providerUserId = adminUid,
            providerName = "Harit Kranti Agro Tools",
            title = "Tractor-Mounted Boom Sprayer (400L Tank)",
            description = "Uniform mist boom sprayer covering 12m width for fast pesticide and foliar nutrition spraying.",
            machineryCategory = MachineryCategory.SPRAYER.name,
            brandModel = "Aspee 400L Boom Sprayer",
            horsepowerOrSpec = "400L Tank • 24 Nozzles",
            ratePerHourInr = 550.0,
            ratePerDayInr = 3800.0,
            ratePerAcreInr = 350.0,
            primaryPricingUnit = "PER_ACRE",
            includesOperator = true,
            includesFuel = true,
            state = "Haryana",
            district = "Karnal",
            tehsil = "Gharaunda",
            village = "Taraori",
            locationSummary = "Taraori, Karnal, Haryana",
            serviceRadiusKm = 35.0,
            contactHint = "Morning & evening spray slots available",
            availabilityStatus = "AVAILABLE",
            verificationStatus = VerificationStatus.APPROVED.name,
            featured = false,
            sponsored = false,
            active = true
        )
    )
}
