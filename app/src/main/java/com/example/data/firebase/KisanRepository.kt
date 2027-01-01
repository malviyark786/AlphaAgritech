package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.CropCategory
import com.example.data.model.CropGuide
import com.example.data.model.CropListing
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
import com.example.data.model.Suggestion
import com.example.data.model.SuggestionCategory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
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

class KisanRepository(
    val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        createConfiguredFirestore(context.applicationContext)
    )

    companion object {
        private const val LOCAL_CACHE_SIZE_BYTES = 40L * 1024L * 1024L

        fun createConfiguredFirestore(context: Context): FirebaseFirestore {
            val databaseId = context.getString(R.string.firestore_database_id)
            val instance = FirebaseFirestore.getInstance(databaseId)
            try {
                instance.firestoreSettings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(
                        PersistentCacheSettings.newBuilder()
                            .setSizeBytes(LOCAL_CACHE_SIZE_BYTES)
                            .build()
                    )
                    .build()
            } catch (_: IllegalStateException) {
                // Settings already configured for this Firestore instance
            }
            return instance
        }

        private fun Map<String, Any?>.filterNonNull(): Map<String, Any> = buildMap {
            for ((k, v) in this@filterNonNull) {
                if (v != null) put(k, v)
            }
        }
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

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

    // --- 1. Farmer Profile ---
    fun observeFarmerProfile(userId: String): Flow<FarmerProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "farmer_profiles/$uid"
        emitAll(
            db.collection("farmer_profiles").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(FarmerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    suspend fun saveFarmerProfile(profile: FarmerProfile, isNew: Boolean): Result<Unit> {
        var docPath = "farmer_profiles/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("farmer_profiles").document(uid)
            docPath = ref.path
            val baseMap = mutableMapOf<String, Any?>(
                "farmerName" to profile.farmerName.trim().take(80),
                "mobileNumber" to profile.mobileNumber.trim().take(15),
                "email" to profile.email?.trim()?.takeIf { it.isNotBlank() }?.take(160),
                "state" to profile.state.trim().take(60),
                "district" to profile.district.trim().take(60),
                "village" to profile.village.trim().take(80),
                "pinCode" to profile.pinCode.trim().take(6),
                "preferredLanguage" to profile.preferredLanguage.lowercase(),
                "landArea" to profile.landArea?.takeIf { it.isFinite() }?.coerceIn(0.0, 100000.0),
                "landUnit" to profile.landUnit,
                "cropPreferences" to profile.cropPreferences.take(10),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                baseMap["userId"] = uid
                baseMap["createdAt"] = FieldValue.serverTimestamp()
                ref.set(baseMap.filterNonNull()).await()
            } else {
                // Keep nullable optional fields (email, landArea, landUnit) so users can clear them
                ref.update(baseMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFarmerAccountData(): Result<Unit> {
        var path = "farmer_profiles/unknown"
        return try {
            val uid = requireUserId()
            val subCollections = listOf(
                "farm_plots", "farm_expenses", "farm_activities", "saved_calculations", "saved_articles"
            )
            val refsToDelete = mutableListOf<com.google.firebase.firestore.DocumentReference>()
            for (sub in subCollections) {
                path = "users/$uid/$sub"
                val docs = db.collection("users").document(uid).collection(sub).get().await()
                docs.documents.forEach { refsToDelete.add(it.reference) }
            }
            path = "farmer_profiles/$uid"
            refsToDelete.add(db.collection("farmer_profiles").document(uid))

            // Commit deletions in Firestore WriteBatch chunks (max 500 ops per batch)
            for (chunk in refsToDelete.chunked(450)) {
                val batch = db.batch()
                chunk.forEach { batch.delete(it) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- 2. Shared Agricultural Content (Farmer Live Sync) ---
    fun observeCropCategories(userId: String): Flow<List<CropCategory>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("crop_categories")
                .whereEqualTo("active", true)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CropCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, "crop_categories", uid)
        )
    }

    fun observePublishedCropGuides(userId: String): Flow<List<CropGuide>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("crop_guides")
                .whereEqualTo("published", true)
                .limit(150)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CropGuide::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.cropNameEn }
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, "crop_guides", uid)
        )
    }

    fun observeGovernmentSchemes(userId: String): Flow<List<GovernmentScheme>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("government_schemes")
                .whereEqualTo("active", true)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GovernmentScheme::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, "government_schemes", uid)
        )
    }

    fun observeMandiPrices(userId: String): Flow<List<MandiPrice>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("mandi_prices")
                .whereEqualTo("active", true)
                .limit(200)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MandiPrice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, "mandi_prices", uid)
        )
    }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("notifications")
                .whereEqualTo("active", true)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, "notifications", uid)
        )
    }

    // --- 3. Private Farmer Farm Records (Strict Owner Isolation) ---
    fun observeFarmPlots(userId: String): Flow<List<FarmPlot>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/farm_plots"
        emitAll(
            db.collection("users").document(uid).collection("farm_plots")
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FarmPlot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun saveFarmPlot(plot: FarmPlot): Result<Unit> {
        var path = "users/unknown/farm_plots"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("farm_plots")
            val isNew = plot.id.isBlank()
            val ref = if (isNew) col.document() else col.document(plot.id)
            path = ref.path
            val safeQty = plot.harvestQuantityQtl.takeIf { it.isFinite() }?.coerceIn(0.0, 1000000.0) ?: 0.0
            val safePrice = plot.sellingPricePerQtl.takeIf { it.isFinite() }?.coerceIn(0.0, 1000000.0) ?: 0.0
            val safeExpenses = plot.totalExpenses.takeIf { it.isFinite() }?.coerceIn(0.0, 100000000.0) ?: 0.0
            val estimated = if (safeQty > 0 && safePrice > 0) {
                (safeQty * safePrice).coerceIn(0.0, 100000000.0)
            } else {
                plot.estimatedIncome.takeIf { it.isFinite() }?.coerceIn(0.0, 100000000.0) ?: 0.0
            }
            val safeSowing = plot.sowingDate.trim().let { if (it.length >= 4) it else "2026-01-01" }.take(30)
            val safeHarvest = plot.expectedHarvestDate.trim().let { if (it.length >= 4) it else "2026-06-01" }.take(30)
            val map = mutableMapOf<String, Any?>(
                "plotName" to plot.plotName.trim().ifBlank { "My Plot" }.take(80),
                "landArea" to (plot.landArea.takeIf { it.isFinite() } ?: 1.0).coerceIn(0.01, 100000.0),
                "landUnit" to plot.landUnit,
                "cropName" to plot.cropName.trim().ifBlank { "Crop" }.take(80),
                "sowingDate" to safeSowing,
                "expectedHarvestDate" to safeHarvest,
                "harvestQuantityQtl" to safeQty,
                "sellingPricePerQtl" to safePrice,
                "totalExpenses" to safeExpenses,
                "estimatedIncome" to estimated,
                "notes" to plot.notes?.trim()?.takeIf { it.isNotBlank() }?.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                map["createdAt"] = FieldValue.serverTimestamp()
                ref.set(map.filterNonNull()).await()
            } else {
                // Keep nullable notes key so clearing notes persists in Firestore
                ref.update(map).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFarmPlot(plotId: String): Result<Unit> {
        var path = "users/unknown/farm_plots/$plotId"
        return try {
            val uid = requireUserId()
            require(plotId.isNotBlank())
            val ref = db.collection("users").document(uid).collection("farm_plots").document(plotId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeFarmExpenses(userId: String): Flow<List<FarmExpense>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/farm_expenses"
        emitAll(
            db.collection("users").document(uid).collection("farm_expenses")
                .limit(200)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FarmExpense::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun addFarmExpense(expense: FarmExpense): Result<Unit> {
        var path = "users/unknown/farm_expenses"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("farm_expenses").document()
            path = ref.path
            val safePlotId = expense.plotId.trim().ifBlank { "general" }.take(128)
            val safePlotName = expense.plotName.trim().ifBlank { "General Farm" }.take(80)
            val safeAmount = expense.amountInr.takeIf { it.isFinite() }?.coerceIn(0.0, 50000000.0) ?: 0.0
            val safeDate = expense.dateText.trim().let { if (it.length >= 4) it else "2026-01-01" }.take(30)
            val payload = mapOf(
                "plotId" to safePlotId,
                "plotName" to safePlotName,
                "category" to expense.category,
                "amountInr" to safeAmount,
                "dateText" to safeDate,
                "note" to expense.note?.trim()?.takeIf { it.isNotBlank() }?.take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterNonNull()
            if (safePlotId != "general") {
                val plotRef = db.collection("users").document(uid).collection("farm_plots").document(safePlotId)
                val plotSnap = plotRef.get().await()
                if (plotSnap.exists()) {
                    val currentTotal = (plotSnap.get("totalExpenses") as? Number)?.toDouble() ?: 0.0
                    val updatedTotal = (currentTotal + safeAmount).coerceIn(0.0, 100000000.0)
                    val batch = db.batch()
                    batch.set(ref, payload)
                    batch.update(
                        plotRef,
                        mapOf(
                            "totalExpenses" to updatedTotal,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.commit().await()
                } else {
                    ref.set(payload).await()
                }
            } else {
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFarmExpense(expense: FarmExpense): Result<Unit> {
        var path = "users/unknown/farm_expenses/${expense.id}"
        return try {
            val uid = requireUserId()
            require(expense.id.isNotBlank())
            val ref = db.collection("users").document(uid).collection("farm_expenses").document(expense.id)
            path = ref.path

            // Atomically delete expense and decrement linked plot's totalExpenses clamped to >= 0.0
            if (expense.plotId.isNotBlank() && expense.plotId != "general" && expense.amountInr > 0.0) {
                val plotRef = db.collection("users").document(uid).collection("farm_plots").document(expense.plotId)
                val snap = plotRef.get().await()
                if (snap.exists()) {
                    val currentTotal = (snap.get("totalExpenses") as? Number)?.toDouble() ?: 0.0
                    val updatedTotal = (currentTotal - expense.amountInr).coerceIn(0.0, 100000000.0)
                    val batch = db.batch()
                    batch.delete(ref)
                    batch.update(
                        plotRef,
                        mapOf(
                            "totalExpenses" to updatedTotal,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.commit().await()
                } else {
                    ref.delete().await()
                }
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeFarmActivities(userId: String): Flow<List<FarmActivity>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/farm_activities"
        emitAll(
            db.collection("users").document(uid).collection("farm_activities")
                .limit(200)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FarmActivity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun addFarmActivity(activity: FarmActivity): Result<Unit> {
        var path = "users/unknown/farm_activities"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("farm_activities").document()
            path = ref.path
            val safePlotId = activity.plotId.trim().ifBlank { "general" }.take(128)
            val safePlotName = activity.plotName.trim().ifBlank { "My Farm" }.take(80)
            val safeDate = activity.dateText.trim().let { if (it.length >= 4) it else "2026-01-01" }.take(30)
            val payload = mapOf(
                "plotId" to safePlotId,
                "plotName" to safePlotName,
                "activityType" to activity.activityType,
                "title" to activity.title.trim().ifBlank { "Activity" }.take(120),
                "dateText" to safeDate,
                "quantityOrDetail" to activity.quantityOrDetail?.trim()?.takeIf { it.isNotBlank() }?.take(160),
                "notes" to activity.notes?.trim()?.takeIf { it.isNotBlank() }?.take(400),
                "completed" to activity.completed,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterNonNull()
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addFarmActivitiesBatch(activities: List<FarmActivity>): Result<Int> {
        var path = "users/unknown/farm_activities"
        if (activities.isEmpty()) return Result.success(0)
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("farm_activities")
            path = col.path
            val batch = db.batch()
            activities.take(20).forEach { activity ->
                val ref = col.document()
                val safePlotId = activity.plotId.trim().ifBlank { "general" }.take(128)
                val safePlotName = activity.plotName.trim().ifBlank { "My Farm" }.take(80)
                val safeDate = activity.dateText.trim().let { if (it.length >= 4) it else "2026-01-01" }.take(30)
                val payload = mapOf(
                    "plotId" to safePlotId,
                    "plotName" to safePlotName,
                    "activityType" to activity.activityType,
                    "title" to activity.title.trim().ifBlank { "Activity" }.take(120),
                    "dateText" to safeDate,
                    "quantityOrDetail" to activity.quantityOrDetail?.trim()?.takeIf { it.isNotBlank() }?.take(160),
                    "notes" to activity.notes?.trim()?.takeIf { it.isNotBlank() }?.take(400),
                    "completed" to activity.completed,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterNonNull()
                batch.set(ref, payload)
            }
            batch.commit().await()
            Result.success(activities.take(20).size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFarmActivity(activityId: String, completed: Boolean): Result<Unit> {
        var path = "users/unknown/farm_activities/$activityId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("farm_activities").document(activityId)
            path = ref.path
            ref.update(mapOf("completed" to completed, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFarmActivity(activityId: String): Result<Unit> {
        var path = "users/unknown/farm_activities/$activityId"
        return try {
            val uid = requireUserId()
            require(activityId.isNotBlank())
            val ref = db.collection("users").document(uid).collection("farm_activities").document(activityId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- 4. Saved Calculator Results & Saved Offline Articles ---
    fun observeSavedCalculations(userId: String): Flow<List<SavedCalculation>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/saved_calculations"
        emitAll(
            db.collection("users").document(uid).collection("saved_calculations")
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedCalculation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun saveCalculation(calc: SavedCalculation): Result<Unit> {
        var path = "users/unknown/saved_calculations"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("saved_calculations").document()
            path = ref.path
            ref.set(
                mapOf(
                    "calculatorType" to calc.calculatorType.take(60),
                    "title" to calc.title.take(120),
                    "inputsSummary" to calc.inputsSummary.take(400),
                    "resultSummary" to calc.resultSummary.take(500),
                    "createdAt" to FieldValue.serverTimestamp()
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

    suspend fun deleteSavedCalculation(calcId: String): Result<Unit> {
        var path = "users/unknown/saved_calculations/$calcId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("saved_calculations").document(calcId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeSavedArticles(userId: String): Flow<List<SavedArticle>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/saved_articles"
        emitAll(
            db.collection("users").document(uid).collection("saved_articles")
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedArticle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun toggleSaveArticle(guide: CropGuide, currentlySaved: Boolean): Result<Unit> {
        var path = "users/unknown/saved_articles/${guide.id}"
        return try {
            val uid = requireUserId()
            val safeId = guide.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val ref = db.collection("users").document(uid).collection("saved_articles").document(safeId)
            path = ref.path
            if (currentlySaved) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "guideId" to guide.id,
                        "cropNameEn" to guide.cropNameEn.take(100),
                        "cropNameHi" to guide.cropNameHi.take(100),
                        "categoryId" to guide.categoryId.take(60),
                        "savedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- 5. Phase 2 Ready Marketplace, Equipment & Farmer Support ---
    fun observeCropListings(userId: String): Flow<List<CropListing>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("crop_listings")
                .whereEqualTo("active", true)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CropListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, "crop_listings", uid)
        )
    }

    suspend fun addCropListing(listing: CropListing): Result<Unit> {
        var path = "crop_listings"
        return try {
            val uid = requireUserId()
            val ref = db.collection("crop_listings").document()
            path = ref.path
            val safeFarmer = listing.farmerName.trim().let { if (it.length >= 2) it else "Farmer" }.take(80)
            val safeState = listing.state.trim().let { if (it.length >= 2) it else "India" }.take(60)
            val safeDistrict = listing.district.trim().let { if (it.length >= 2) it else "District" }.take(60)
            val safeVillage = listing.village.trim().ifBlank { safeDistrict }.take(80)
            ref.set(
                mapOf(
                    "ownerId" to uid,
                    "farmerName" to safeFarmer,
                    "cropName" to listing.cropName.trim().take(80),
                    "quantityQtl" to (listing.quantityQtl.takeIf { it.isFinite() } ?: 1.0).coerceIn(0.5, 100000.0),
                    "expectedPricePerQtl" to (listing.expectedPricePerQtl.takeIf { it.isFinite() } ?: 1.0).coerceIn(1.0, 500000.0),
                    "state" to safeState,
                    "district" to safeDistrict,
                    "village" to safeVillage,
                    "status" to "ACTIVE",
                    "active" to true,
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

    suspend fun deleteCropListing(listingId: String): Result<Unit> {
        var path = "crop_listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank())
            val ref = db.collection("crop_listings").document(listingId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeEquipmentListings(userId: String): Flow<List<EquipmentListing>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("equipment_listings")
                .whereEqualTo("active", true)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(EquipmentListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, "equipment_listings", uid)
        )
    }

    suspend fun addEquipmentListing(listing: EquipmentListing): Result<Unit> {
        var path = "equipment_listings"
        return try {
            val uid = requireUserId()
            val ref = db.collection("equipment_listings").document()
            path = ref.path
            val safeOwner = listing.ownerName.trim().let { if (it.length >= 2) it else "Farmer" }.take(80)
            val safeState = listing.state.trim().let { if (it.length >= 2) it else "India" }.take(60)
            val safeDistrict = listing.district.trim().let { if (it.length >= 2) it else "District" }.take(60)
            ref.set(
                mapOf(
                    "ownerId" to uid,
                    "ownerName" to safeOwner,
                    "equipmentType" to listing.equipmentType,
                    "title" to listing.title.trim().take(120),
                    "hourlyRateInr" to (listing.hourlyRateInr.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, 100000.0),
                    "dailyRateInr" to (listing.dailyRateInr.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, 500000.0),
                    "state" to safeState,
                    "district" to safeDistrict,
                    "availabilityStatus" to "AVAILABLE",
                    "active" to true,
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

    suspend fun deleteEquipmentListing(listingId: String): Result<Unit> {
        var path = "equipment_listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank())
            val ref = db.collection("equipment_listings").document(listingId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- 5b. Marketplace In-App Deal Chat ---
    fun observeMarketplaceChats(userId: String): Flow<List<MarketplaceChat>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("marketplace_chats")
                .whereArrayContains("participantIds", uid)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MarketplaceChat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, "marketplace_chats", uid)
        )
    }

    fun observeChatMessages(chatId: String, userId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        require(chatId.isNotBlank())
        val path = "marketplace_chats/$chatId/messages"
        emitAll(
            db.collection("marketplace_chats")
                .document(chatId)
                .collection("messages")
                .whereArrayContains("participantIds", uid)
                .limit(250)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<ChatMessage> { it.createdAt?.seconds ?: Long.MAX_VALUE }
                                .thenBy { it.createdAt?.nanoseconds ?: 0 }
                        )
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun openOrCreateMarketplaceChat(
        listingId: String,
        listingType: String,
        listingTitle: String,
        listingSummary: String,
        sellerId: String,
        sellerName: String,
        buyerName: String
    ): Result<MarketplaceChat> {
        var path = "marketplace_chats"
        return try {
            val uid = requireUserId()
            require(listingId.isNotBlank() && sellerId.isNotBlank()) { "Invalid listing information" }
            require(sellerId != uid) { "You cannot start a buyer chat on your own listing" }

            val safeType = if (listingType == "EQUIPMENT") "EQUIPMENT" else "CROP"
            val safeUid = uid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(55)
            val safeSeller = sellerId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(55)
            // Strict 1-to-1 private chat: single deterministic thread per unique pair of users
            val sortedPair = listOf(safeUid, safeSeller).sorted()
            val chatId = "dm_${sortedPair[0]}_${sortedPair[1]}".take(128)
            val ref = db.collection("marketplace_chats").document(chatId)
            path = ref.path

            val cleanTitle = listingTitle.trim().ifBlank { "Listing" }.take(120)
            val cleanSummary = listingSummary.trim().take(200)
            val cleanSeller = sellerName.trim().ifBlank { "Seller" }.take(80)
            val cleanBuyer = buyerName.trim().ifBlank { "Farmer" }.take(80)

            val existingSnap = ref.get().await()
            if (existingSnap.exists()) {
                val existingChat = existingSnap.toObject(
                    MarketplaceChat::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existingChat != null) {
                    // Keep the same 1-to-1 chat thread; if inquiring about a different listing, log a 1-to-1 context marker
                    if (existingChat.listingId != listingId && existingChat.participantIds.size == 2 && uid in existingChat.participantIds) {
                        val contextText = "Listing inquiry: $cleanTitle" +
                            if (cleanSummary.isNotBlank()) " ($cleanSummary)" else ""
                        val msgRef = ref.collection("messages").document()
                        val batch = db.batch()
                        batch.set(
                            msgRef,
                            mapOf(
                                "senderId" to uid,
                                "senderName" to cleanBuyer,
                                "text" to contextText.take(1000),
                                "messageType" to "DEAL_UPDATE",
                                "participantIds" to existingChat.participantIds,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                        batch.update(
                            ref,
                            mapOf(
                                "dealStatus" to "NEGOTIATING",
                                "lastMessage" to contextText.take(500),
                                "lastSenderId" to uid,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        runCatching { batch.commit().await() }
                        return Result.success(
                            existingChat.copy(
                                dealStatus = "NEGOTIATING",
                                lastMessage = contextText.take(500),
                                lastSenderId = uid
                            )
                        )
                    }
                    return Result.success(existingChat)
                }
            }

            val participants = listOf(uid, sellerId)

            ref.set(
                mapOf(
                    "listingId" to listingId.take(128),
                    "listingType" to safeType,
                    "listingTitle" to cleanTitle,
                    "listingSummary" to cleanSummary,
                    "sellerId" to sellerId.take(128),
                    "sellerName" to cleanSeller,
                    "buyerId" to uid,
                    "buyerName" to cleanBuyer,
                    "participantIds" to participants,
                    "lastMessage" to "",
                    "lastSenderId" to "",
                    "dealStatus" to "NEGOTIATING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                MarketplaceChat(
                    id = chatId,
                    listingId = listingId,
                    listingType = safeType,
                    listingTitle = cleanTitle,
                    listingSummary = cleanSummary,
                    sellerId = sellerId,
                    sellerName = cleanSeller,
                    buyerId = uid,
                    buyerName = cleanBuyer,
                    participantIds = participants,
                    lastMessage = "",
                    lastSenderId = "",
                    dealStatus = "NEGOTIATING"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun sendChatMessage(
        chat: MarketplaceChat,
        senderName: String,
        text: String,
        messageType: String = "TEXT"
    ): Result<Unit> {
        var path = "marketplace_chats/${chat.id}/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(1000)
            require(chat.id.isNotBlank() && cleanText.isNotEmpty())
            require(chat.participantIds.size == 2 && uid in chat.participantIds)

            val safeMsgType = if (messageType == "DEAL_UPDATE") "DEAL_UPDATE" else "TEXT"
            val cleanSender = senderName.trim().ifBlank { "Farmer" }.take(80)
            val chatRef = db.collection("marketplace_chats").document(chat.id)
            val msgRef = chatRef.collection("messages").document()
            path = msgRef.path

            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "senderId" to uid,
                    "senderName" to cleanSender,
                    "text" to cleanText,
                    "messageType" to safeMsgType,
                    "participantIds" to chat.participantIds,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                chatRef,
                mapOf(
                    "lastMessage" to cleanText.take(500),
                    "lastSenderId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateChatDealStatus(
        chat: MarketplaceChat,
        senderName: String,
        dealStatus: String,
        statusNote: String
    ): Result<Unit> {
        var path = "marketplace_chats/${chat.id}"
        return try {
            val uid = requireUserId()
            require(chat.id.isNotBlank())
            require(dealStatus in listOf("NEGOTIATING", "DEAL_FINALIZED"))
            require(chat.participantIds.size == 2 && uid in chat.participantIds)

            val cleanNote = statusNote.trim().ifBlank { "Deal status updated" }.take(1000)
            val cleanSender = senderName.trim().ifBlank { "Farmer" }.take(80)
            val chatRef = db.collection("marketplace_chats").document(chat.id)
            val msgRef = chatRef.collection("messages").document()

            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "senderId" to uid,
                    "senderName" to cleanSender,
                    "text" to cleanNote,
                    "messageType" to "DEAL_UPDATE",
                    "participantIds" to chat.participantIds,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                chatRef,
                mapOf(
                    "dealStatus" to dealStatus,
                    "lastMessage" to cleanNote.take(500),
                    "lastSenderId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitComplaint(farmerName: String, subject: String, message: String): Result<Unit> {
        var path = "complaints"
        return try {
            val uid = requireUserId()
            val ref = db.collection("complaints").document()
            path = ref.path
            val safeFarmerName = farmerName.trim().let { if (it.length >= 2) it else "Farmer" }.take(80)
            ref.set(
                mapOf(
                    "userId" to uid,
                    "farmerName" to safeFarmerName,
                    "subject" to subject.trim().take(120),
                    "message" to message.trim().take(1500),
                    "status" to "OPEN",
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

    // --- 7. Suggestion Box (Farmer Feedback & Feature Requests) ---
    fun observeMySuggestions(userId: String): Flow<List<Suggestion>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "suggestions"
        emitAll(
            db.collection("suggestions")
                .whereEqualTo("userId", uid)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Suggestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun submitSuggestion(
        farmerName: String,
        farmerLocation: String,
        category: String,
        title: String,
        description: String
    ): Result<Unit> {
        var path = "suggestions"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanDescription = description.trim().take(2000)
            require(cleanTitle.length >= 3) { "Title must be at least 3 characters." }
            require(cleanDescription.length >= 6) { "Description must be at least 6 characters." }
            val safeCategory = SuggestionCategory.fromRaw(category).name
            val safeFarmerName = farmerName.trim().let { if (it.length >= 2) it else "Farmer" }.take(80)
            val safeLocation = farmerLocation.trim().takeIf { it.isNotBlank() }?.take(120)
            val ref = db.collection("suggestions").document()
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "farmerName" to safeFarmerName,
                "farmerLocation" to safeLocation,
                "category" to safeCategory,
                "title" to cleanTitle,
                "description" to cleanDescription,
                "status" to "NEW",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterNonNull()
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSuggestion(suggestionId: String): Result<Unit> {
        val path = "suggestions/$suggestionId"
        return try {
            requireUserId()
            require(suggestionId.isNotBlank())
            db.collection("suggestions").document(suggestionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
