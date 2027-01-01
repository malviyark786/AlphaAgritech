package com.example.data.firebase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID

data class PagedListingsResult<T>(
    val items: List<T>,
    val lastSnapshot: DocumentSnapshot?,
    val hasMore: Boolean
)

class FarmServicesRepository(
    val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    companion object {
        const val PAGE_SIZE: Long = 15L
        private const val MAX_IMAGE_DIM_PX = 420
        private const val MAX_COMPRESSED_BYTES = 75 * 1024

        private fun Map<String, Any?>.filterNonNull(): Map<String, Any> = buildMap {
            for ((k, v) in this@filterNonNull) {
                if (v != null) put(k, v)
            }
        }

        private fun buildLocationSummary(
            village: String,
            tehsil: String,
            district: String,
            state: String
        ): String = listOf(village, tehsil, district, state)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .joinToString(", ")
            .take(160)

        /**
         * Compresses a user-selected image Uri from the zero-permission Android Photo Picker
         * into a compact JPEG data URI (<= 75 KB) for reliable listing thumbnails.
         */
        suspend fun compressImageUriToDataUri(context: Context, uri: Uri): Result<String> =
            withContext(Dispatchers.IO) {
                try {
                    val resolver = context.contentResolver
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                        return@withContext Result.failure(IllegalArgumentException("Unable to decode image"))
                    }
                    var sample = 1
                    while (bounds.outWidth / sample > MAX_IMAGE_DIM_PX * 2 ||
                        bounds.outHeight / sample > MAX_IMAGE_DIM_PX * 2
                    ) {
                        sample *= 2
                    }
                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                    val decoded = resolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, decodeOpts)
                    } ?: return@withContext Result.failure(IllegalArgumentException("Unable to read image"))

                    val scale = minOf(
                        1f,
                        MAX_IMAGE_DIM_PX.toFloat() / maxOf(decoded.width, decoded.height).toFloat()
                    )
                    val resized = if (scale < 1f) {
                        Bitmap.createScaledBitmap(
                            decoded,
                            (decoded.width * scale).toInt().coerceAtLeast(1),
                            (decoded.height * scale).toInt().coerceAtLeast(1),
                            true
                        ).also { if (it !== decoded) decoded.recycle() }
                    } else decoded

                    var quality = 72
                    var bytes: ByteArray
                    do {
                        val out = ByteArrayOutputStream()
                        resized.compress(Bitmap.CompressFormat.JPEG, quality, out)
                        bytes = out.toByteArray()
                        quality -= 12
                    } while (bytes.size > MAX_COMPRESSED_BYTES && quality >= 28)
                    resized.recycle()

                    val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    Result.success("data:image/jpeg;base64,$b64")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Sign in with Google to use Farm Services.")

    private fun <T> Flow<T>.logFirestoreErrors(
        op: OperationType,
        path: String,
        expectedUid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    // --- 1. Paginated Public Approved Listings ---
    suspend fun fetchApprovedLabourPage(
        lastSnapshot: DocumentSnapshot? = null,
        pageSize: Long = PAGE_SIZE
    ): Result<PagedListingsResult<LabourListing>> = try {
        requireUserId()
        var query = db.collection("labour_listings")
            .whereEqualTo("verificationStatus", VerificationStatus.APPROVED.name)
            .whereEqualTo("active", true)
            .limit(pageSize)
        if (lastSnapshot != null) query = query.startAfter(lastSnapshot)
        val snap = query.get().await()
        val items = snap.documents.mapNotNull {
            it.toObject(LabourListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        Result.success(
            PagedListingsResult(
                items = items,
                lastSnapshot = snap.documents.lastOrNull(),
                hasMore = snap.documents.size >= pageSize
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "labour_listings")
        Result.failure(e)
    }

    suspend fun fetchApprovedStoragePage(
        lastSnapshot: DocumentSnapshot? = null,
        pageSize: Long = PAGE_SIZE
    ): Result<PagedListingsResult<StorageFacility>> = try {
        requireUserId()
        var query = db.collection("storage_facilities")
            .whereEqualTo("verificationStatus", VerificationStatus.APPROVED.name)
            .whereEqualTo("active", true)
            .limit(pageSize)
        if (lastSnapshot != null) query = query.startAfter(lastSnapshot)
        val snap = query.get().await()
        val items = snap.documents.mapNotNull {
            it.toObject(StorageFacility::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        Result.success(
            PagedListingsResult(
                items = items,
                lastSnapshot = snap.documents.lastOrNull(),
                hasMore = snap.documents.size >= pageSize
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "storage_facilities")
        Result.failure(e)
    }

    suspend fun fetchApprovedMachineryPage(
        lastSnapshot: DocumentSnapshot? = null,
        pageSize: Long = PAGE_SIZE
    ): Result<PagedListingsResult<MachineryListing>> = try {
        requireUserId()
        var query = db.collection("machinery_listings")
            .whereEqualTo("verificationStatus", VerificationStatus.APPROVED.name)
            .whereEqualTo("active", true)
            .limit(pageSize)
        if (lastSnapshot != null) query = query.startAfter(lastSnapshot)
        val snap = query.get().await()
        val items = snap.documents.mapNotNull {
            it.toObject(MachineryListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        Result.success(
            PagedListingsResult(
                items = items,
                lastSnapshot = snap.documents.lastOrNull(),
                hasMore = snap.documents.size >= pageSize
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "machinery_listings")
        Result.failure(e)
    }

    // --- 2. Provider's Own Listings & Profile ---
    fun observeMyLabourListings(userId: String): Flow<List<LabourListing>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("labour_listings")
                .whereEqualTo("providerUserId", uid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(LabourListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "labour_listings", uid)
        )
    }

    fun observeMyStorageFacilities(userId: String): Flow<List<StorageFacility>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("storage_facilities")
                .whereEqualTo("providerUserId", uid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(StorageFacility::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "storage_facilities", uid)
        )
    }

    fun observeMyMachineryListings(userId: String): Flow<List<MachineryListing>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("machinery_listings")
                .whereEqualTo("providerUserId", uid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(MachineryListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "machinery_listings", uid)
        )
    }

    fun observeMyProviderProfile(userId: String): Flow<ServiceProviderProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("service_providers").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(ServiceProviderProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(OperationType.GET, "service_providers/$uid", uid)
        )
    }

    suspend fun saveProviderProfile(profile: ServiceProviderProfile, isNew: Boolean): Result<Unit> {
        var path = "service_providers/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("service_providers").document(uid)
            path = ref.path
            val categories = profile.serviceCategories
                .filter { it in FarmServiceType.entries.map { t -> t.name } }
                .distinct()
                .ifEmpty { listOf(FarmServiceType.LABOUR_CONNECT.name) }

            val base = mutableMapOf<String, Any?>(
                "businessName" to profile.businessName.trim().take(100),
                "ownerName" to profile.ownerName.trim().take(80),
                "serviceCategories" to categories,
                "description" to profile.description.trim().take(1000),
                "state" to profile.state.trim().take(60),
                "district" to profile.district.trim().take(60),
                "tehsil" to profile.tehsil.trim().take(60),
                "village" to profile.village.trim().take(80),
                "serviceRadiusKm" to profile.serviceRadiusKm.coerceIn(0.0, 500.0),
                "businessHours" to profile.businessHours.trim().take(60),
                "contactPhone" to profile.contactPhone.trim().take(20),
                "active" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                base["userId"] = uid
                base["verificationStatus"] = VerificationStatus.PENDING.name
                base["subscriptionPlan"] = "FREE"
                base["adminNote"] = ""
                base["createdAt"] = FieldValue.serverTimestamp()
                ref.set(base.filterNonNull()).await()
            } else {
                ref.update(base.filterNonNull()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 3. Create & Update Farm Service Listings ---
    suspend fun saveLabourListing(listing: LabourListing, isAdminUser: Boolean = false): Result<String> {
        var path = "labour_listings/new"
        return try {
            val uid = requireUserId()
            val isNew = listing.id.isBlank()
            val docId = if (isNew) "lab_${UUID.randomUUID().toString().take(10)}" else listing.id
            val ref = db.collection("labour_listings").document(docId)
            path = ref.path
            val locSummary = listing.locationSummary.ifBlank {
                buildLocationSummary(listing.village, listing.tehsil, listing.district, listing.state)
            }
            val mutableFields = mutableMapOf<String, Any?>(
                "providerName" to listing.providerName.trim().take(80),
                "listingMode" to listing.listingMode,
                "title" to listing.title.trim().take(120),
                "description" to listing.description.trim().take(1200),
                "workCategory" to listing.workCategory.trim().take(60),
                "skills" to listing.skills.map { it.trim().take(50) }.filter { it.isNotEmpty() }.take(10),
                "workersCount" to listing.workersCount.coerceIn(1, 500),
                "workDate" to listing.workDate.trim().take(40),
                "pricingType" to listing.pricingType,
                "priceAmountInr" to listing.priceAmountInr.coerceIn(0.0, 1000000.0),
                "pricingUnit" to listing.pricingUnit.trim().take(30),
                "state" to listing.state.trim().take(60),
                "district" to listing.district.trim().take(60),
                "tehsil" to listing.tehsil.trim().take(60),
                "village" to listing.village.trim().take(80),
                "locationSummary" to locSummary,
                "serviceRadiusKm" to listing.serviceRadiusKm.coerceIn(0.0, 500.0),
                "contactVisibleOnApproved" to listing.contactVisibleOnApproved,
                "contactHint" to listing.contactHint.trim().take(80),
                "availabilityStatus" to listing.availabilityStatus,
                "images" to listing.images.take(3),
                "active" to listing.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                mutableFields["providerUserId"] = uid
                mutableFields["serviceCategory"] = FarmServiceType.LABOUR_CONNECT.name
                mutableFields["verificationStatus"] = if (isAdminUser) VerificationStatus.APPROVED.name else VerificationStatus.PENDING.name
                mutableFields["featured"] = false
                mutableFields["sponsored"] = false
                mutableFields["sponsoredLabel"] = ""
                mutableFields["createdAt"] = FieldValue.serverTimestamp()
                ref.set(mutableFields.filterNonNull()).await()
            } else {
                ref.update(mutableFields.filterNonNull()).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStorageFacility(facility: StorageFacility, isAdminUser: Boolean = false): Result<String> {
        var path = "storage_facilities/new"
        return try {
            val uid = requireUserId()
            val isNew = facility.id.isBlank()
            val docId = if (isNew) "sto_${UUID.randomUUID().toString().take(10)}" else facility.id
            val ref = db.collection("storage_facilities").document(docId)
            path = ref.path
            val locSummary = facility.locationSummary.ifBlank {
                buildLocationSummary(facility.village, facility.tehsil, facility.district, facility.state)
            }
            val mutableFields = mutableMapOf<String, Any?>(
                "providerName" to facility.providerName.trim().take(80),
                "title" to facility.title.trim().take(120),
                "description" to facility.description.trim().take(1200),
                "storageCategory" to facility.storageCategory,
                "supportedCrops" to facility.supportedCrops.map { it.trim().take(50) }.filter { it.isNotEmpty() }.take(15),
                "totalCapacityMt" to facility.totalCapacityMt.coerceIn(0.0, 1000000.0),
                "availableCapacityMt" to facility.availableCapacityMt.coerceIn(0.0, 1000000.0),
                "priceAmountInr" to facility.priceAmountInr.coerceIn(0.0, 1000000.0),
                "pricingUnit" to facility.pricingUnit,
                "address" to facility.address.trim().take(200),
                "state" to facility.state.trim().take(60),
                "district" to facility.district.trim().take(60),
                "tehsil" to facility.tehsil.trim().take(60),
                "village" to facility.village.trim().take(80),
                "locationSummary" to locSummary,
                "serviceRadiusKm" to facility.serviceRadiusKm.coerceIn(0.0, 500.0),
                "contactVisibleOnApproved" to facility.contactVisibleOnApproved,
                "contactHint" to facility.contactHint.trim().take(80),
                "availabilityStatus" to facility.availabilityStatus,
                "images" to facility.images.take(3),
                "active" to facility.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                mutableFields["providerUserId"] = uid
                mutableFields["serviceCategory"] = FarmServiceType.STORAGE_FINDER.name
                mutableFields["capacityVerified"] = isAdminUser
                mutableFields["verificationStatus"] = if (isAdminUser) VerificationStatus.APPROVED.name else VerificationStatus.PENDING.name
                mutableFields["featured"] = false
                mutableFields["sponsored"] = false
                mutableFields["sponsoredLabel"] = ""
                mutableFields["createdAt"] = FieldValue.serverTimestamp()
                ref.set(mutableFields.filterNonNull()).await()
            } else {
                ref.update(mutableFields.filterNonNull()).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveMachineryListing(listing: MachineryListing, isAdminUser: Boolean = false): Result<String> {
        var path = "machinery_listings/new"
        return try {
            val uid = requireUserId()
            val isNew = listing.id.isBlank()
            val docId = if (isNew) "mac_${UUID.randomUUID().toString().take(10)}" else listing.id
            val ref = db.collection("machinery_listings").document(docId)
            path = ref.path
            val locSummary = listing.locationSummary.ifBlank {
                buildLocationSummary(listing.village, listing.tehsil, listing.district, listing.state)
            }
            val mutableFields = mutableMapOf<String, Any?>(
                "providerName" to listing.providerName.trim().take(80),
                "title" to listing.title.trim().take(120),
                "description" to listing.description.trim().take(1200),
                "machineryCategory" to listing.machineryCategory,
                "brandModel" to listing.brandModel.trim().take(80),
                "horsepowerOrSpec" to listing.horsepowerOrSpec.trim().take(60),
                "ratePerHourInr" to listing.ratePerHourInr.coerceIn(0.0, 500000.0),
                "ratePerDayInr" to listing.ratePerDayInr.coerceIn(0.0, 500000.0),
                "ratePerAcreInr" to listing.ratePerAcreInr.coerceIn(0.0, 500000.0),
                "primaryPricingUnit" to listing.primaryPricingUnit,
                "includesOperator" to listing.includesOperator,
                "includesFuel" to listing.includesFuel,
                "state" to listing.state.trim().take(60),
                "district" to listing.district.trim().take(60),
                "tehsil" to listing.tehsil.trim().take(60),
                "village" to listing.village.trim().take(80),
                "locationSummary" to locSummary,
                "serviceRadiusKm" to listing.serviceRadiusKm.coerceIn(0.0, 500.0),
                "contactVisibleOnApproved" to listing.contactVisibleOnApproved,
                "contactHint" to listing.contactHint.trim().take(80),
                "availabilityStatus" to listing.availabilityStatus,
                "images" to listing.images.take(3),
                "active" to listing.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                mutableFields["providerUserId"] = uid
                mutableFields["serviceCategory"] = FarmServiceType.MACHINERY_RENTAL.name
                mutableFields["verificationStatus"] = if (isAdminUser) VerificationStatus.APPROVED.name else VerificationStatus.PENDING.name
                mutableFields["featured"] = false
                mutableFields["sponsored"] = false
                mutableFields["sponsoredLabel"] = ""
                mutableFields["createdAt"] = FieldValue.serverTimestamp()
                ref.set(mutableFields.filterNonNull()).await()
            } else {
                ref.update(mutableFields.filterNonNull()).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateListingAvailability(
        serviceType: FarmServiceType,
        listingId: String,
        newStatus: String
    ): Result<Unit> {
        val collection = collectionFor(serviceType)
        val path = "$collection/$listingId"
        return try {
            requireUserId()
            db.collection(collection).document(listingId).update(
                mapOf(
                    "availabilityStatus" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteListing(serviceType: FarmServiceType, listingId: String): Result<Unit> {
        val collection = collectionFor(serviceType)
        val path = "$collection/$listingId"
        return try {
            requireUserId()
            db.collection(collection).document(listingId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- 4. Enquiries (Farmer & Provider) ---
    fun observeFarmerEnquiries(userId: String): Flow<List<ServiceEnquiry>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("service_enquiries")
                .whereEqualTo("farmerUserId", uid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(ServiceEnquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "service_enquiries", uid)
        )
    }

    fun observeProviderEnquiries(userId: String): Flow<List<ServiceEnquiry>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("service_enquiries")
                .whereEqualTo("providerUserId", uid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(ServiceEnquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "service_enquiries", uid)
        )
    }

    suspend fun submitEnquiry(enquiry: ServiceEnquiry): Result<String> {
        var path = "service_enquiries/new"
        return try {
            val uid = requireUserId()
            if (uid == enquiry.providerUserId) {
                return Result.failure(IllegalArgumentException("You cannot submit an enquiry on your own listing."))
            }
            // Server-verified duplicate active enquiry check
            val existing = db.collection("service_enquiries")
                .whereEqualTo("farmerUserId", uid)
                .whereEqualTo("listingId", enquiry.listingId)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(ServiceEnquiry::class.java) }

            val hasActive = existing.any { !EnquiryStatus.fromRaw(it.status).isTerminal }
            if (hasActive) {
                return Result.failure(IllegalStateException("DUPLICATE_ENQUIRY"))
            }

            val enquiryId = "enq_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val ref = db.collection("service_enquiries").document(enquiryId)
            path = ref.path
            val payload = mapOf(
                "listingId" to enquiry.listingId.take(128),
                "serviceCategory" to enquiry.serviceCategory,
                "listingTitle" to enquiry.listingTitle.trim().take(120),
                "farmerUserId" to uid,
                "farmerName" to enquiry.farmerName.trim().ifBlank { "Farmer" }.take(80),
                "farmerPhone" to enquiry.farmerPhone.trim().take(20),
                "providerUserId" to enquiry.providerUserId.take(128),
                "providerName" to enquiry.providerName.trim().ifBlank { "Provider" }.take(80),
                "providerContactShared" to "",
                "farmerLocation" to enquiry.farmerLocation.trim().take(160),
                "preferredDate" to enquiry.preferredDate.trim().take(40),
                "quantityOrDuration" to enquiry.quantityOrDuration.trim().take(80),
                "message" to enquiry.message.trim().take(800),
                "status" to EnquiryStatus.PENDING.name,
                "providerResponse" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(enquiryId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelEnquiryByFarmer(enquiryId: String): Result<Unit> {
        val path = "service_enquiries/$enquiryId"
        return try {
            requireUserId()
            db.collection("service_enquiries").document(enquiryId).update(
                mapOf(
                    "status" to EnquiryStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun respondToEnquiryAsProvider(
        enquiryId: String,
        newStatus: EnquiryStatus,
        responseMessage: String,
        sharedContact: String
    ): Result<Unit> {
        val path = "service_enquiries/$enquiryId"
        return try {
            requireUserId()
            db.collection("service_enquiries").document(enquiryId).update(
                mapOf(
                    "status" to newStatus.name,
                    "providerResponse" to responseMessage.trim().take(500),
                    "providerContactShared" to sharedContact.trim().take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 5. Saved Favourites & Reports ---
    fun observeSavedServices(userId: String): Flow<List<SavedServiceItem>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("saved_services")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(SavedServiceItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "saved_services", uid)
        )
    }

    suspend fun toggleSavedService(
        item: SavedServiceItem,
        currentlySaved: Boolean
    ): Result<Boolean> {
        var path = "saved_services/unknown"
        return try {
            val uid = requireUserId()
            val safeListing = item.listingId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
            val docId = "${uid.take(40)}_$safeListing"
            val ref = db.collection("saved_services").document(docId)
            path = ref.path
            if (currentlySaved) {
                ref.delete().await()
                Result.success(false)
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "listingId" to item.listingId.take(128),
                        "serviceCategory" to item.serviceCategory,
                        "listingTitle" to item.listingTitle.trim().take(120),
                        "providerName" to item.providerName.trim().take(80),
                        "locationSummary" to item.locationSummary.trim().take(160),
                        "priceSummary" to item.priceSummary.trim().take(80),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitListingReport(report: ServiceListingReport): Result<Unit> {
        var path = "service_reports/new"
        return try {
            val uid = requireUserId()
            val docId = "rep_${UUID.randomUUID().toString().replace("-", "").take(10)}"
            val ref = db.collection("service_reports").document(docId)
            path = ref.path
            ref.set(
                mapOf(
                    "reporterUserId" to uid,
                    "reporterName" to report.reporterName.trim().ifBlank { "Farmer" }.take(80),
                    "listingId" to report.listingId.take(128),
                    "serviceCategory" to report.serviceCategory,
                    "listingTitle" to report.listingTitle.trim().take(120),
                    "reason" to report.reason.trim().take(120),
                    "details" to report.details.trim().take(600),
                    "status" to "OPEN",
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- 6. Active Categories & Monetization Config ---
    fun observeActiveServiceCategories(): Flow<List<ServiceCategoryConfig>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("service_categories")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(ServiceCategoryConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedBy { it.sortOrder }
                }
                .logFirestoreErrors(OperationType.LIST, "service_categories", uid)
        )
    }

    // --- 7. Admin Operations ---
    fun observeAdminLabourListings(): Flow<List<LabourListing>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("labour_listings").snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(LabourListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "labour_listings", uid)
        )
    }

    fun observeAdminStorageFacilities(): Flow<List<StorageFacility>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("storage_facilities").snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(StorageFacility::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "storage_facilities", uid)
        )
    }

    fun observeAdminMachineryListings(): Flow<List<MachineryListing>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("machinery_listings").snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(MachineryListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "machinery_listings", uid)
        )
    }

    fun observeAdminProviders(): Flow<List<ServiceProviderProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("service_providers").snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(ServiceProviderProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "service_providers", uid)
        )
    }

    fun observeAdminEnquiries(): Flow<List<ServiceEnquiry>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("service_enquiries").snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(ServiceEnquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "service_enquiries", uid)
        )
    }

    fun observeAdminReports(): Flow<List<ServiceListingReport>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("service_reports").snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(ServiceListingReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "service_reports", uid)
        )
    }

    fun observeAdminCategories(): Flow<List<ServiceCategoryConfig>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("service_categories").snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(ServiceCategoryConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedBy { it.sortOrder }
                }
                .logFirestoreErrors(OperationType.LIST, "service_categories", uid)
        )
    }

    suspend fun adminModerateListing(
        serviceType: FarmServiceType,
        listingId: String,
        verificationStatus: VerificationStatus,
        featured: Boolean? = null,
        sponsored: Boolean? = null,
        sponsoredLabel: String? = null,
        capacityVerified: Boolean? = null
    ): Result<Unit> {
        val col = collectionFor(serviceType)
        val path = "$col/$listingId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "verificationStatus" to verificationStatus.name,
                "active" to (verificationStatus != VerificationStatus.SUSPENDED),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            featured?.let { updates["featured"] = it }
            sponsored?.let {
                updates["sponsored"] = it
                updates["sponsoredLabel"] = sponsoredLabel ?: if (it) "Sponsored" else ""
            }
            if (serviceType == FarmServiceType.STORAGE_FINDER && capacityVerified != null) {
                updates["capacityVerified"] = capacityVerified
            }
            db.collection(col).document(listingId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminModerateProvider(
        providerId: String,
        verificationStatus: VerificationStatus,
        subscriptionPlan: String,
        adminNote: String
    ): Result<Unit> {
        val path = "service_providers/$providerId"
        return try {
            requireUserId()
            db.collection("service_providers").document(providerId).update(
                mapOf(
                    "verificationStatus" to verificationStatus.name,
                    "subscriptionPlan" to subscriptionPlan,
                    "adminNote" to adminNote.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveCategoryConfig(config: ServiceCategoryConfig): Result<Unit> {
        val docId = config.id.ifBlank { "cat_${UUID.randomUUID().toString().take(8)}" }
        val path = "service_categories/$docId"
        return try {
            requireUserId()
            val ref = db.collection("service_categories").document(docId)
            val exists = ref.get().await().exists()
            val fields = mutableMapOf<String, Any>(
                "serviceType" to config.serviceType,
                "nameEn" to config.nameEn.trim().take(80),
                "nameHi" to config.nameHi.trim().take(80),
                "descriptionEn" to config.descriptionEn.trim().take(240),
                "descriptionHi" to config.descriptionHi.trim().take(240),
                "freeListingEnabled" to config.freeListingEnabled,
                "featuredListingFeeInr" to config.featuredListingFeeInr.coerceIn(0.0, 100000.0),
                "sponsoredCampaignFeeInr" to config.sponsoredCampaignFeeInr.coerceIn(0.0, 200000.0),
                "partnershipPlanFeeInr" to config.partnershipPlanFeeInr.coerceIn(0.0, 500000.0),
                "promoBannerText" to config.promoBannerText.trim().take(160),
                "sortOrder" to config.sortOrder.coerceIn(0, 1000),
                "active" to config.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                ref.update(fields).await()
            } else {
                fields["createdAt"] = FieldValue.serverTimestamp()
                ref.set(fields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveReport(
        reportId: String,
        status: String,
        adminNote: String
    ): Result<Unit> {
        val path = "service_reports/$reportId"
        return try {
            requireUserId()
            db.collection("service_reports").document(reportId).update(
                mapOf(
                    "status" to status,
                    "adminNote" to adminNote.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSeedStarterFarmServices(): Result<Int> {
        return try {
            val uid = requireUserId()
            var count = 0
            val batch = db.batch()
            FarmServicesCatalog.defaultCategories.forEach { cat ->
                val ref = db.collection("service_categories").document(cat.id)
                batch.set(
                    ref,
                    mapOf(
                        "serviceType" to cat.serviceType,
                        "nameEn" to cat.nameEn,
                        "nameHi" to cat.nameHi,
                        "descriptionEn" to cat.descriptionEn,
                        "descriptionHi" to cat.descriptionHi,
                        "freeListingEnabled" to cat.freeListingEnabled,
                        "featuredListingFeeInr" to cat.featuredListingFeeInr,
                        "sponsoredCampaignFeeInr" to cat.sponsoredCampaignFeeInr,
                        "partnershipPlanFeeInr" to cat.partnershipPlanFeeInr,
                        "promoBannerText" to cat.promoBannerText,
                        "sortOrder" to cat.sortOrder,
                        "active" to cat.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            FarmServicesCatalog.starterLabourListings(uid).forEach { l ->
                val ref = db.collection("labour_listings").document(l.id)
                batch.set(
                    ref,
                    mapOf(
                        "providerUserId" to l.providerUserId,
                        "providerName" to l.providerName,
                        "serviceCategory" to l.serviceCategory,
                        "listingMode" to l.listingMode,
                        "title" to l.title,
                        "description" to l.description,
                        "workCategory" to l.workCategory,
                        "skills" to l.skills,
                        "workersCount" to l.workersCount,
                        "workDate" to l.workDate,
                        "pricingType" to l.pricingType,
                        "priceAmountInr" to l.priceAmountInr,
                        "pricingUnit" to l.pricingUnit,
                        "state" to l.state,
                        "district" to l.district,
                        "tehsil" to l.tehsil,
                        "village" to l.village,
                        "locationSummary" to l.locationSummary,
                        "serviceRadiusKm" to l.serviceRadiusKm,
                        "contactVisibleOnApproved" to l.contactVisibleOnApproved,
                        "contactHint" to l.contactHint,
                        "availabilityStatus" to l.availabilityStatus,
                        "images" to l.images,
                        "verificationStatus" to l.verificationStatus,
                        "featured" to l.featured,
                        "sponsored" to l.sponsored,
                        "sponsoredLabel" to l.sponsoredLabel,
                        "active" to l.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            FarmServicesCatalog.starterStorageFacilities(uid).forEach { s ->
                val ref = db.collection("storage_facilities").document(s.id)
                batch.set(
                    ref,
                    mapOf(
                        "providerUserId" to s.providerUserId,
                        "providerName" to s.providerName,
                        "serviceCategory" to s.serviceCategory,
                        "title" to s.title,
                        "description" to s.description,
                        "storageCategory" to s.storageCategory,
                        "supportedCrops" to s.supportedCrops,
                        "totalCapacityMt" to s.totalCapacityMt,
                        "availableCapacityMt" to s.availableCapacityMt,
                        "capacityVerified" to s.capacityVerified,
                        "priceAmountInr" to s.priceAmountInr,
                        "pricingUnit" to s.pricingUnit,
                        "address" to s.address,
                        "state" to s.state,
                        "district" to s.district,
                        "tehsil" to s.tehsil,
                        "village" to s.village,
                        "locationSummary" to s.locationSummary,
                        "serviceRadiusKm" to s.serviceRadiusKm,
                        "contactVisibleOnApproved" to s.contactVisibleOnApproved,
                        "contactHint" to s.contactHint,
                        "availabilityStatus" to s.availabilityStatus,
                        "images" to s.images,
                        "verificationStatus" to s.verificationStatus,
                        "featured" to s.featured,
                        "sponsored" to s.sponsored,
                        "sponsoredLabel" to s.sponsoredLabel,
                        "active" to s.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            FarmServicesCatalog.starterMachineryListings(uid).forEach { m ->
                val ref = db.collection("machinery_listings").document(m.id)
                batch.set(
                    ref,
                    mapOf(
                        "providerUserId" to m.providerUserId,
                        "providerName" to m.providerName,
                        "serviceCategory" to m.serviceCategory,
                        "title" to m.title,
                        "description" to m.description,
                        "machineryCategory" to m.machineryCategory,
                        "brandModel" to m.brandModel,
                        "horsepowerOrSpec" to m.horsepowerOrSpec,
                        "ratePerHourInr" to m.ratePerHourInr,
                        "ratePerDayInr" to m.ratePerDayInr,
                        "ratePerAcreInr" to m.ratePerAcreInr,
                        "primaryPricingUnit" to m.primaryPricingUnit,
                        "includesOperator" to m.includesOperator,
                        "includesFuel" to m.includesFuel,
                        "state" to m.state,
                        "district" to m.district,
                        "tehsil" to m.tehsil,
                        "village" to m.village,
                        "locationSummary" to m.locationSummary,
                        "serviceRadiusKm" to m.serviceRadiusKm,
                        "contactVisibleOnApproved" to m.contactVisibleOnApproved,
                        "contactHint" to m.contactHint,
                        "availabilityStatus" to m.availabilityStatus,
                        "images" to m.images,
                        "verificationStatus" to m.verificationStatus,
                        "featured" to m.featured,
                        "sponsored" to m.sponsored,
                        "sponsoredLabel" to m.sponsoredLabel,
                        "active" to m.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            batch.commit().await()
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "farm_services_seed")
            Result.failure(e)
        }
    }

    private fun collectionFor(type: FarmServiceType): String = when (type) {
        FarmServiceType.LABOUR_CONNECT -> "labour_listings"
        FarmServiceType.STORAGE_FINDER -> "storage_facilities"
        FarmServiceType.MACHINERY_RENTAL -> "machinery_listings"
    }
}
