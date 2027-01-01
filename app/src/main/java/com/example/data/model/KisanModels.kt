package com.example.data.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Immutable
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Immutable
@Keep
@IgnoreExtraProperties
data class FarmerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val farmerName: String = "",
    val mobileNumber: String = "",
    val email: String? = null,
    val state: String = "",
    val district: String = "",
    val village: String = "",
    val pinCode: String = "",
    val preferredLanguage: String = "hi",
    val landArea: Double? = null,
    val landUnit: String? = "ACRE",
    val cropPreferences: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class FarmPlot(
    @DocumentId val id: String = "",
    val plotName: String = "",
    val landArea: Double = 0.0,
    val landUnit: String = "ACRE",
    val cropName: String = "",
    val sowingDate: String = "",
    val expectedHarvestDate: String = "",
    val harvestQuantityQtl: Double = 0.0,
    val sellingPricePerQtl: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val estimatedIncome: Double = 0.0,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val computedIncome: Double
        get() = if (harvestQuantityQtl > 0 && sellingPricePerQtl > 0) {
            harvestQuantityQtl * sellingPricePerQtl
        } else {
            estimatedIncome
        }

    val netProfit: Double
        get() = computedIncome - totalExpenses
}

@Immutable
@Keep
@IgnoreExtraProperties
data class FarmExpense(
    @DocumentId val id: String = "",
    val plotId: String = "",
    val plotName: String = "",
    val category: String = "SEEDS",
    val amountInr: Double = 0.0,
    val dateText: String = "",
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class FarmActivity(
    @DocumentId val id: String = "",
    val plotId: String = "",
    val plotName: String = "",
    val activityType: String = "IRRIGATION",
    val title: String = "",
    val dateText: String = "",
    val quantityOrDetail: String? = null,
    val notes: String? = null,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class SavedCalculation(
    @DocumentId val id: String = "",
    val calculatorType: String = "",
    val title: String = "",
    val inputsSummary: String = "",
    val resultSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class SavedArticle(
    @DocumentId val id: String = "",
    val guideId: String = "",
    val cropNameEn: String = "",
    val cropNameHi: String = "",
    val categoryId: String = "",
    @ServerTimestamp val savedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class CropCategory(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameHi: String = "",
    val iconKey: String = "grain",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class CropGuide(
    @DocumentId val id: String = "",
    val categoryId: String = "",
    val cropNameEn: String = "",
    val cropNameHi: String = "",
    val introductionEn: String = "",
    val introductionHi: String = "",
    val climateEn: String = "",
    val climateHi: String = "",
    val soilEn: String = "",
    val soilHi: String = "",
    val sowingSeasonEn: String = "",
    val sowingSeasonHi: String = "",
    val seedRequirementEn: String = "",
    val seedRequirementHi: String = "",
    val cultivationEn: String = "",
    val cultivationHi: String = "",
    val fertilizerEn: String = "",
    val fertilizerHi: String = "",
    val irrigationEn: String = "",
    val irrigationHi: String = "",
    val pestDiseaseEn: String = "",
    val pestDiseaseHi: String = "",
    val harvestingEn: String = "",
    val harvestingHi: String = "",
    val storageEn: String = "",
    val storageHi: String = "",
    val estimatedExpenseEn: String = "",
    val estimatedExpenseHi: String = "",
    val imageUrl: String? = null,
    val published: Boolean = true,
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class GovernmentScheme(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameHi: String = "",
    val descriptionEn: String = "",
    val descriptionHi: String = "",
    val eligibilityEn: String = "",
    val eligibilityHi: String = "",
    val benefitsEn: String = "",
    val benefitsHi: String = "",
    val documentsEn: String = "",
    val documentsHi: String = "",
    val applicationProcessEn: String = "",
    val applicationProcessHi: String = "",
    val officialUrl: String = "",
    val stateApplicability: String = "All India",
    val lastVerifiedDate: String = "2026-12-05",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class MandiPrice(
    @DocumentId val id: String = "",
    val state: String = "",
    val district: String = "",
    val mandiName: String = "",
    val cropNameEn: String = "",
    val cropNameHi: String = "",
    val minPrice: Double = 0.0,
    val maxPrice: Double = 0.0,
    val modalPrice: Double = 0.0,
    val arrivalQtyQtl: Double = 0.0,
    val marketDate: String = "",
    val dataSource: String = "Agmarknet / eNAM Reference (Demo)",
    val demoData: Boolean = true,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val bodyEn: String = "",
    val bodyHi: String = "",
    val category: String = "ADVISORY",
    val targetState: String = "All India",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class CropListing(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val farmerName: String = "",
    val cropName: String = "",
    val quantityQtl: Double = 0.0,
    val expectedPricePerQtl: Double = 0.0,
    val state: String = "",
    val district: String = "",
    val village: String = "",
    val contactPhone: String = "",
    val status: String = "ACTIVE",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class EquipmentListing(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val equipmentType: String = "TRACTOR",
    val title: String = "",
    val hourlyRateInr: Double = 0.0,
    val dailyRateInr: Double = 0.0,
    val state: String = "",
    val district: String = "",
    val availabilityStatus: String = "AVAILABLE",
    val contactPhone: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class MarketplaceChat(
    @DocumentId val id: String = "",
    val listingId: String = "",
    val listingType: String = "CROP",
    val listingTitle: String = "",
    val listingSummary: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val participantIds: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val dealStatus: String = "NEGOTIATING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val messageType: String = "TEXT",
    val participantIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class Complaint(
    @DocumentId val id: String = "",
    val userId: String = "",
    val farmerName: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class SuggestionCategory(val labelHi: String, val labelEn: String) {
    FEATURE_REQUEST("नई सुविधा अनुरोध", "Feature Request"),
    APP_FEEDBACK("ऐप प्रतिक्रिया", "App Feedback"),
    NEW_CROP_OR_MANDI("नई फसल / मंडी", "New Crop / Mandi"),
    FARM_SERVICES("कृषि सेवाएं", "Farm Services"),
    BUG_OR_ISSUE("त्रुटि / समस्या", "Bug / Issue"),
    OTHER("अन्य सुझाव", "Other");

    companion object {
        fun fromRaw(raw: String): SuggestionCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class SuggestionStatus(val labelHi: String, val labelEn: String) {
    NEW("नया सुझाव", "New"),
    UNDER_REVIEW("समीक्षाधीन", "Under Review"),
    PLANNED("योजना में", "Planned"),
    IMPLEMENTED("लागू किया गया", "Implemented"),
    DECLINED("अस्वीकृत", "Declined");

    companion object {
        fun fromRaw(raw: String): SuggestionStatus =
            entries.firstOrNull { it.name == raw } ?: NEW
    }
}

@Immutable
@Keep
@IgnoreExtraProperties
data class Suggestion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val farmerName: String = "",
    val farmerLocation: String? = null,
    val category: String = SuggestionCategory.FEATURE_REQUEST.name,
    val title: String = "",
    val description: String = "",
    val status: String = SuggestionStatus.NEW.name,
    val adminResponse: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class AdminUser(
    @DocumentId val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "content_manager",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
data class DistrictLocation(
    val state: String,
    val district: String,
    val districtHi: String,
    val lat: Double,
    val lon: Double
)

@Immutable
data class AgriShopInfo(
    val nameEn: String,
    val nameHi: String,
    val categoryEn: String,
    val categoryHi: String,
    val location: String,
    val servicesEn: String,
    val servicesHi: String
)

@Immutable
data class EducationTip(
    val titleEn: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val tag: String
)
