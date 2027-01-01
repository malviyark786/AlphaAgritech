package com.example.data.firebase

import com.example.data.model.Complaint
import com.example.data.model.CropGuide
import com.example.data.model.FarmerProfile
import com.example.data.model.GovernmentScheme
import com.example.data.model.MandiPrice
import com.example.data.model.NotificationItem
import com.example.data.model.SeedData
import com.example.data.model.Suggestion
import com.example.data.model.SuggestionStatus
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
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

enum class AdminRole { NONE, CONTENT_MANAGER, SUPER_ADMIN }

class KisanAdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val bootstrappedAdminEmail = "funinlife786@gmail.com"

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Admin must be signed in with Google.")

    private fun Map<String, Any?>.filterNonNull(): Map<String, Any> = buildMap {
        for ((k, v) in this@filterNonNull) {
            if (v != null) put(k, v)
        }
    }

    suspend fun resolveAdminRole(): AdminRole {
        val user = auth.currentUser ?: return AdminRole.NONE
        if (user.email.equals(bootstrappedAdminEmail, ignoreCase = true) && user.isEmailVerified) {
            return AdminRole.SUPER_ADMIN
        }
        return try {
            val doc = db.collection("admin_users").document(user.uid).get().await()
            if (doc.exists() && doc.getBoolean("active") == true) {
                when (doc.getString("role")) {
                    "super_admin" -> AdminRole.SUPER_ADMIN
                    "content_manager" -> AdminRole.CONTENT_MANAGER
                    else -> AdminRole.NONE
                }
            } else {
                AdminRole.NONE
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            AdminRole.NONE
        }
    }

    fun observeAllCropGuidesAdmin(userId: String): Flow<List<CropGuide>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("crop_guides")
                .limit(200)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CropGuide::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "crop_guides")
                    }
                    throw error
                }
        )
    }

    fun observeAllFarmersAdmin(userId: String): Flow<List<FarmerProfile>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("farmer_profiles")
                .limit(200)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FarmerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "farmer_profiles")
                    }
                    throw error
                }
        )
    }

    fun observeAllComplaintsAdmin(userId: String): Flow<List<Complaint>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("complaints")
                .limit(200)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Complaint::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "complaints")
                    }
                    throw error
                }
        )
    }

    fun observeAllSuggestionsAdmin(userId: String): Flow<List<Suggestion>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("suggestions")
                .limit(250)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Suggestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "suggestions")
                    }
                    throw error
                }
        )
    }

    fun observeAllSchemesAdmin(userId: String): Flow<List<GovernmentScheme>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("government_schemes")
                .limit(200)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GovernmentScheme::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "government_schemes")
                    }
                    throw error
                }
        )
    }

    fun observeAllMandiPricesAdmin(userId: String): Flow<List<MandiPrice>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("mandi_prices")
                .limit(250)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MandiPrice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "mandi_prices")
                    }
                    throw error
                }
        )
    }

    fun observeAllNotificationsAdmin(userId: String): Flow<List<NotificationItem>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("notifications")
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "notifications")
                    }
                    throw error
                }
        )
    }

    suspend fun saveCropGuide(guide: CropGuide): Result<Unit> {
        var path = "crop_guides"
        return try {
            val uid = requireUserId()
            val col = db.collection("crop_guides")
            val isNew = guide.id.isBlank()
            val ref = if (isNew) col.document() else col.document(guide.id)
            path = ref.path
            val map = mutableMapOf<String, Any?>(
                "categoryId" to guide.categoryId.ifBlank { "cereals" }.take(60),
                "cropNameEn" to guide.cropNameEn.trim().take(100),
                "cropNameHi" to guide.cropNameHi.trim().ifBlank { guide.cropNameEn.trim() }.take(100),
                "introductionEn" to guide.introductionEn.trim().ifBlank { guide.cropNameEn.trim() }.take(2000),
                "introductionHi" to guide.introductionHi.trim().ifBlank { guide.introductionEn.trim().ifBlank { guide.cropNameHi.trim() } }.take(2000),
                "climateEn" to guide.climateEn.trim().take(1000),
                "climateHi" to guide.climateHi.trim().take(1000),
                "soilEn" to guide.soilEn.trim().take(1000),
                "soilHi" to guide.soilHi.trim().take(1000),
                "sowingSeasonEn" to guide.sowingSeasonEn.trim().take(500),
                "sowingSeasonHi" to guide.sowingSeasonHi.trim().take(500),
                "seedRequirementEn" to guide.seedRequirementEn.trim().take(600),
                "seedRequirementHi" to guide.seedRequirementHi.trim().take(600),
                "cultivationEn" to guide.cultivationEn.trim().take(2500),
                "cultivationHi" to guide.cultivationHi.trim().take(2500),
                "fertilizerEn" to guide.fertilizerEn.trim().take(1500),
                "fertilizerHi" to guide.fertilizerHi.trim().take(1500),
                "irrigationEn" to guide.irrigationEn.trim().take(1200),
                "irrigationHi" to guide.irrigationHi.trim().take(1200),
                "pestDiseaseEn" to guide.pestDiseaseEn.trim().take(1500),
                "pestDiseaseHi" to guide.pestDiseaseHi.trim().take(1500),
                "harvestingEn" to guide.harvestingEn.trim().take(1200),
                "harvestingHi" to guide.harvestingHi.trim().take(1200),
                "storageEn" to guide.storageEn.trim().take(1200),
                "storageHi" to guide.storageHi.trim().take(1200),
                "estimatedExpenseEn" to guide.estimatedExpenseEn.trim().take(600),
                "estimatedExpenseHi" to guide.estimatedExpenseHi.trim().take(600),
                "imageUrl" to guide.imageUrl?.trim()?.takeIf { it.isNotBlank() }?.take(500),
                "published" to guide.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                map["authorId"] = uid
                map["createdAt"] = FieldValue.serverTimestamp()
                ref.set(map.filterNonNull()).await()
                writeAuditLog("CREATE_CROP_GUIDE", "crop_guides", ref.id, "Created ${guide.cropNameEn}")
            } else {
                // Keep nullable imageUrl so admins can remove cover images
                ref.update(map).await()
                writeAuditLog("UPDATE_CROP_GUIDE", "crop_guides", ref.id, "Updated ${guide.cropNameEn}")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleGuidePublished(guideId: String, published: Boolean): Result<Unit> {
        val path = "crop_guides/$guideId"
        return try {
            requireUserId()
            require(guideId.isNotBlank())
            db.collection("crop_guides").document(guideId).update(
                mapOf(
                    "published" to published,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(
                if (published) "PUBLISH_CROP_GUIDE" else "UNPUBLISH_CROP_GUIDE",
                "crop_guides",
                guideId,
                "Set published=$published"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCropGuide(guideId: String): Result<Unit> {
        val path = "crop_guides/$guideId"
        return try {
            requireUserId()
            require(guideId.isNotBlank())
            db.collection("crop_guides").document(guideId).delete().await()
            writeAuditLog("DELETE_CROP_GUIDE", "crop_guides", guideId, "Deleted crop guide $guideId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun publishNotification(item: NotificationItem): Result<Unit> {
        var path = "notifications"
        return try {
            requireUserId()
            val ref = db.collection("notifications").document()
            path = ref.path
            val safeTitleEn = item.titleEn.trim().take(140)
            val safeTitleHi = item.titleHi.trim().let { if (it.length >= 2) it else safeTitleEn }.take(140)
            val safeBodyEn = item.bodyEn.trim().take(1000)
            val safeBodyHi = item.bodyHi.trim().let { if (it.length >= 2) it else safeBodyEn }.take(1000)
            val safeCategory = item.category.trim().let { if (it.length >= 2) it else "ADVISORY" }.take(40)
            val safeTarget = item.targetState.trim().let { if (it.length >= 2) it else "All India" }.take(60)
            ref.set(
                mapOf(
                    "titleEn" to safeTitleEn,
                    "titleHi" to safeTitleHi,
                    "bodyEn" to safeBodyEn,
                    "bodyHi" to safeBodyHi,
                    "category" to safeCategory,
                    "targetState" to safeTarget,
                    "active" to item.active,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("PUBLISH_NOTIFICATION", "notifications", ref.id, "Broadcast ${item.titleEn}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleNotificationActive(notificationId: String, active: Boolean): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            requireUserId()
            require(notificationId.isNotBlank())
            // notifications update rule allows only ['titleEn', 'titleHi', 'bodyEn', 'bodyHi', 'category', 'targetState', 'active']
            db.collection("notifications").document(notificationId).update("active", active).await()
            writeAuditLog("TOGGLE_NOTIFICATION", "notifications", notificationId, "Set active=$active")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            requireUserId()
            require(notificationId.isNotBlank())
            db.collection("notifications").document(notificationId).delete().await()
            writeAuditLog("DELETE_NOTIFICATION", "notifications", notificationId, "Deleted notification $notificationId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveGovernmentScheme(scheme: GovernmentScheme): Result<Unit> {
        var path = "government_schemes"
        return try {
            requireUserId()
            val col = db.collection("government_schemes")
            val isNew = scheme.id.isBlank()
            val ref = if (isNew) col.document() else col.document(scheme.id)
            path = ref.path
            val safeNameEn = scheme.nameEn.trim().take(160)
            val safeNameHi = scheme.nameHi.trim().let { if (it.length >= 2) it else safeNameEn }.take(160)
            val safeStateApp = scheme.stateApplicability.trim().let { if (it.length >= 2) it else "All India" }.take(100)
            val safeVerifiedDate = scheme.lastVerifiedDate.trim().let { if (it.length >= 4) it else "2026-12-05" }.take(30)
            val map = mutableMapOf<String, Any>(
                "nameEn" to safeNameEn,
                "nameHi" to safeNameHi,
                "descriptionEn" to scheme.descriptionEn.trim().take(2000),
                "descriptionHi" to scheme.descriptionHi.trim().ifBlank { scheme.descriptionEn.trim() }.take(2000),
                "eligibilityEn" to scheme.eligibilityEn.trim().take(1500),
                "eligibilityHi" to scheme.eligibilityHi.trim().ifBlank { scheme.eligibilityEn.trim() }.take(1500),
                "benefitsEn" to scheme.benefitsEn.trim().take(1500),
                "benefitsHi" to scheme.benefitsHi.trim().ifBlank { scheme.benefitsEn.trim() }.take(1500),
                "documentsEn" to scheme.documentsEn.trim().take(1000),
                "documentsHi" to scheme.documentsHi.trim().ifBlank { scheme.documentsEn.trim() }.take(1000),
                "applicationProcessEn" to scheme.applicationProcessEn.trim().take(1500),
                "applicationProcessHi" to scheme.applicationProcessHi.trim().ifBlank { scheme.applicationProcessEn.trim() }.take(1500),
                "officialUrl" to scheme.officialUrl.trim().take(300),
                "stateApplicability" to safeStateApp,
                "lastVerifiedDate" to safeVerifiedDate,
                "active" to scheme.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                map["createdAt"] = FieldValue.serverTimestamp()
                ref.set(map).await()
            } else {
                ref.update(map).await()
            }
            writeAuditLog("SAVE_SCHEME", "government_schemes", ref.id, "Saved scheme ${scheme.nameEn}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGovernmentScheme(schemeId: String): Result<Unit> {
        val path = "government_schemes/$schemeId"
        return try {
            requireUserId()
            require(schemeId.isNotBlank())
            db.collection("government_schemes").document(schemeId).delete().await()
            writeAuditLog("DELETE_SCHEME", "government_schemes", schemeId, "Deleted scheme $schemeId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveMandiPrice(price: MandiPrice): Result<Unit> {
        var path = "mandi_prices"
        return try {
            requireUserId()
            val col = db.collection("mandi_prices")
            val isNew = price.id.isBlank()
            val ref = if (isNew) col.document() else col.document(price.id)
            path = ref.path
            val safeMin = (price.minPrice.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, 500000.0)
            val safeMax = (price.maxPrice.takeIf { it.isFinite() } ?: safeMin).coerceIn(safeMin, 500000.0)
            val safeModal = (price.modalPrice.takeIf { it.isFinite() } ?: safeMin).coerceIn(0.0, 500000.0)
            val safeState = price.state.trim().let { if (it.length >= 2) it else "Uttar Pradesh" }.take(60)
            val safeDistrict = price.district.trim().let { if (it.length >= 2) it else "Lucknow" }.take(60)
            val safeMandi = price.mandiName.trim().let { if (it.length >= 2) it else "Krishi Mandi" }.take(100)
            val safeDate = price.marketDate.trim().let { if (it.length >= 4) it else "2026-12-05" }.take(30)
            val safeSource = price.dataSource.trim().let { if (it.length >= 2) it else "Agmarknet / eNAM Reference" }.take(100)
            val payload = mapOf<String, Any>(
                "state" to safeState,
                "district" to safeDistrict,
                "mandiName" to safeMandi,
                "cropNameEn" to price.cropNameEn.trim().take(80),
                "cropNameHi" to price.cropNameHi.trim().ifBlank { price.cropNameEn.trim() }.take(80),
                "minPrice" to safeMin,
                "maxPrice" to safeMax,
                "modalPrice" to safeModal,
                "arrivalQtyQtl" to (price.arrivalQtyQtl.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, 10000000.0),
                "marketDate" to safeDate,
                "dataSource" to safeSource,
                "demoData" to price.demoData,
                "active" to price.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            writeAuditLog("SAVE_MANDI_PRICE", "mandi_prices", ref.id, "Saved ${price.cropNameEn} @ ${price.mandiName}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMandiPrice(priceId: String): Result<Unit> {
        val path = "mandi_prices/$priceId"
        return try {
            requireUserId()
            require(priceId.isNotBlank())
            db.collection("mandi_prices").document(priceId).delete().await()
            writeAuditLog("DELETE_MANDI_PRICE", "mandi_prices", priceId, "Deleted mandi price $priceId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateComplaintStatus(complaintId: String, status: String, adminNote: String): Result<Unit> {
        val path = "complaints/$complaintId"
        return try {
            requireUserId()
            require(complaintId.isNotBlank())
            val safeStatus = if (status in listOf("OPEN", "IN_PROGRESS", "RESOLVED")) status else "RESOLVED"
            val payload = mapOf<String, Any?>(
                "status" to safeStatus,
                "adminNote" to adminNote.trim().takeIf { it.isNotBlank() }?.take(1000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("complaints").document(complaintId).update(payload).await()
            writeAuditLog("UPDATE_COMPLAINT", "complaints", complaintId, "Marked complaint $safeStatus")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComplaint(complaintId: String): Result<Unit> {
        val path = "complaints/$complaintId"
        return try {
            requireUserId()
            require(complaintId.isNotBlank())
            db.collection("complaints").document(complaintId).delete().await()
            writeAuditLog("DELETE_COMPLAINT", "complaints", complaintId, "Deleted complaint $complaintId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSuggestionReview(
        suggestionId: String,
        status: String,
        adminResponse: String
    ): Result<Unit> {
        val path = "suggestions/$suggestionId"
        return try {
            requireUserId()
            require(suggestionId.isNotBlank())
            val safeStatus = SuggestionStatus.fromRaw(status).name
            val payload = mapOf<String, Any?>(
                "status" to safeStatus,
                "adminResponse" to adminResponse.trim().takeIf { it.isNotBlank() }?.take(1000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("suggestions").document(suggestionId).update(payload).await()
            writeAuditLog("REVIEW_SUGGESTION", "suggestions", suggestionId, "Marked suggestion $safeStatus")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSuggestion(suggestionId: String): Result<Unit> {
        val path = "suggestions/$suggestionId"
        return try {
            requireUserId()
            require(suggestionId.isNotBlank())
            db.collection("suggestions").document(suggestionId).delete().await()
            writeAuditLog("DELETE_SUGGESTION", "suggestions", suggestionId, "Deleted suggestion $suggestionId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun seedInitialCatalog(): Result<Int> {
        var path = "crop_categories"
        return try {
            val uid = requireUserId()
            // Inspect existing IDs so re-seeding updates mutable fields without violating createdAt/authorId immutability rules
            val existingCategoryIds = db.collection("crop_categories").get().await().documents.map { it.id }.toSet()
            val existingGuideIds = db.collection("crop_guides").get().await().documents.map { it.id }.toSet()
            val existingSchemeIds = db.collection("government_schemes").get().await().documents.map { it.id }.toSet()
            val existingMandiIds = db.collection("mandi_prices").get().await().documents.map { it.id }.toSet()
            val existingNotifIds = db.collection("notifications").get().await().documents.map { it.id }.toSet()

            val batch = db.batch()
            var count = 0

            SeedData.defaultCategories.forEach { cat ->
                val ref = db.collection("crop_categories").document(cat.id)
                path = ref.path
                val mutableFields = mutableMapOf<String, Any>(
                    "nameEn" to cat.nameEn,
                    "nameHi" to cat.nameHi,
                    "iconKey" to cat.iconKey,
                    "sortOrder" to cat.sortOrder,
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cat.id in existingCategoryIds) {
                    batch.update(ref, mutableFields)
                } else {
                    mutableFields["createdAt"] = FieldValue.serverTimestamp()
                    batch.set(ref, mutableFields)
                }
                count++
            }

            SeedData.defaultCropGuides.forEach { g ->
                val ref = db.collection("crop_guides").document(g.id)
                path = ref.path
                val mutableFields = mutableMapOf<String, Any>(
                    "categoryId" to g.categoryId,
                    "cropNameEn" to g.cropNameEn,
                    "cropNameHi" to g.cropNameHi,
                    "introductionEn" to g.introductionEn,
                    "introductionHi" to g.introductionHi,
                    "climateEn" to g.climateEn,
                    "climateHi" to g.climateHi,
                    "soilEn" to g.soilEn,
                    "soilHi" to g.soilHi,
                    "sowingSeasonEn" to g.sowingSeasonEn,
                    "sowingSeasonHi" to g.sowingSeasonHi,
                    "seedRequirementEn" to g.seedRequirementEn,
                    "seedRequirementHi" to g.seedRequirementHi,
                    "cultivationEn" to g.cultivationEn,
                    "cultivationHi" to g.cultivationHi,
                    "fertilizerEn" to g.fertilizerEn,
                    "fertilizerHi" to g.fertilizerHi,
                    "irrigationEn" to g.irrigationEn,
                    "irrigationHi" to g.irrigationHi,
                    "pestDiseaseEn" to g.pestDiseaseEn,
                    "pestDiseaseHi" to g.pestDiseaseHi,
                    "harvestingEn" to g.harvestingEn,
                    "harvestingHi" to g.harvestingHi,
                    "storageEn" to g.storageEn,
                    "storageHi" to g.storageHi,
                    "estimatedExpenseEn" to g.estimatedExpenseEn,
                    "estimatedExpenseHi" to g.estimatedExpenseHi,
                    "published" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (g.id in existingGuideIds) {
                    batch.update(ref, mutableFields)
                } else {
                    mutableFields["authorId"] = uid
                    mutableFields["createdAt"] = FieldValue.serverTimestamp()
                    batch.set(ref, mutableFields)
                }
                count++
            }

            SeedData.defaultSchemes.forEach { s ->
                val ref = db.collection("government_schemes").document(s.id)
                path = ref.path
                val mutableFields = mutableMapOf<String, Any>(
                    "nameEn" to s.nameEn,
                    "nameHi" to s.nameHi,
                    "descriptionEn" to s.descriptionEn,
                    "descriptionHi" to s.descriptionHi,
                    "eligibilityEn" to s.eligibilityEn,
                    "eligibilityHi" to s.eligibilityHi,
                    "benefitsEn" to s.benefitsEn,
                    "benefitsHi" to s.benefitsHi,
                    "documentsEn" to s.documentsEn,
                    "documentsHi" to s.documentsHi,
                    "applicationProcessEn" to s.applicationProcessEn,
                    "applicationProcessHi" to s.applicationProcessHi,
                    "officialUrl" to s.officialUrl,
                    "stateApplicability" to s.stateApplicability,
                    "lastVerifiedDate" to s.lastVerifiedDate,
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (s.id in existingSchemeIds) {
                    batch.update(ref, mutableFields)
                } else {
                    mutableFields["createdAt"] = FieldValue.serverTimestamp()
                    batch.set(ref, mutableFields)
                }
                count++
            }

            SeedData.defaultMandiPrices.forEach { m ->
                val ref = db.collection("mandi_prices").document(m.id)
                path = ref.path
                val fields = mapOf<String, Any>(
                    "state" to m.state,
                    "district" to m.district,
                    "mandiName" to m.mandiName,
                    "cropNameEn" to m.cropNameEn,
                    "cropNameHi" to m.cropNameHi,
                    "minPrice" to m.minPrice,
                    "maxPrice" to m.maxPrice,
                    "modalPrice" to m.modalPrice,
                    "arrivalQtyQtl" to m.arrivalQtyQtl,
                    "marketDate" to m.marketDate,
                    "dataSource" to m.dataSource,
                    "demoData" to m.demoData,
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (m.id in existingMandiIds) {
                    batch.update(ref, fields)
                } else {
                    batch.set(ref, fields)
                }
                count++
            }

            SeedData.defaultNotifications.forEach { n ->
                val ref = db.collection("notifications").document(n.id)
                path = ref.path
                val mutableFields = mutableMapOf<String, Any>(
                    "titleEn" to n.titleEn,
                    "titleHi" to n.titleHi,
                    "bodyEn" to n.bodyEn,
                    "bodyHi" to n.bodyHi,
                    "category" to n.category,
                    "targetState" to n.targetState,
                    "active" to true
                )
                if (n.id in existingNotifIds) {
                    batch.update(ref, mutableFields)
                } else {
                    mutableFields["createdAt"] = FieldValue.serverTimestamp()
                    batch.set(ref, mutableFields)
                }
                count++
            }

            batch.commit().await()
            writeAuditLog("SEED_CATALOG", "system", "initial_seed", "Synced $count documents")
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun writeAuditLog(action: String, targetCollection: String, targetId: String, summary: String) {
        try {
            val user = auth.currentUser ?: return
            db.collection("audit_logs").document().set(
                mapOf(
                    "actorUid" to user.uid,
                    "actorEmail" to (user.email ?: "admin@alphaagritech.in").take(160),
                    "action" to action.take(80),
                    "targetCollection" to targetCollection.take(60),
                    "targetId" to targetId.ifBlank { "none" }.take(128),
                    "summary" to summary.take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Best-effort audit log; never fail the primary admin mutation
        }
    }
}
