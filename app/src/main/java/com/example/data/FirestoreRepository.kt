package com.example.data

import com.example.model.DocumentReference
import com.example.model.DocumentType
import com.example.model.IdentifierType
import com.example.model.MaintenanceRecord
import com.example.model.PrivacyPreferences
import com.example.model.PrivacyRequest
import com.example.model.PrivacyRequestDoc
import com.example.model.PrivacyRequestStatus
import com.example.model.PrivacyRequestType
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductDetails
import com.example.model.ProductDoc
import com.example.model.ProductIdentity
import com.example.model.PurchaseInfo
import com.example.model.RecoveryInfo
import com.example.model.UserProfile
import com.example.model.UserProfileDoc
import com.example.model.VerificationStatus
import com.example.model.WarrantyInfo
import com.example.model.WarrantyStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

sealed interface ProfileSnapshot {
  data object Missing : ProfileSnapshot
  data class Loaded(val profile: UserProfile, val preferences: PrivacyPreferences) : ProfileSnapshot
}

class FirestoreRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth
) {

  private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  private val displayMonthFormatter = SimpleDateFormat("MMMM yyyy", Locale.US)

  private fun todayString(): String = dateFormatter.format(Date())

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  // --- PROFILE & PRIVACY PREFERENCES ---

  fun observeUserProfile(userId: String): Flow<ProfileSnapshot> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val docPath = "users/$userId"
    emitAll(
      db.collection("users").document(userId)
        .snapshots()
        .map { snapshot ->
          if (!snapshot.exists()) {
            ProfileSnapshot.Missing
          } else {
            val doc = snapshot.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (doc == null) {
              ProfileSnapshot.Missing
            } else {
              val joinedStr = doc.createdAt?.toDate()?.let { displayMonthFormatter.format(it) } ?: "December 2026"
              val updatedStr = doc.updatedAt?.toDate()?.let { dateFormatter.format(it) } ?: todayString()
              ProfileSnapshot.Loaded(
                profile = UserProfile(
                  id = doc.id.ifBlank { userId },
                  name = doc.displayName,
                  username = doc.username,
                  email = doc.email,
                  phone = doc.phone ?: "",
                  bio = doc.bio ?: "",
                  locationCity = doc.locationCity ?: "",
                  joinedDate = joinedStr,
                  accountStatus = doc.accountStatus
                ),
                preferences = PrivacyPreferences(
                  personalizedRecommendations = doc.personalizedRecommendations,
                  analyticsConsent = doc.analyticsConsent,
                  marketingConsent = doc.marketingConsent,
                  thirdPartySharingConsent = doc.thirdPartySharingConsent,
                  updatedAt = updatedStr
                )
              )
            }
          }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docPath)
          }
          throw error
        }
    )
  }

  suspend fun createUserProfile(
    userId: String,
    displayName: String,
    username: String,
    email: String,
    phone: String?,
    bio: String?,
    locationCity: String?
  ): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val cleanName = displayName.trim().take(60)
      val cleanUsername = username.trim().lowercase().replace(" ", "_").take(30)
      require(cleanName.length >= 2) { "Display name must be at least 2 characters." }
      require(cleanUsername.length >= 3) { "Username must be at least 3 characters." }

      val payload = mapOf(
        "userId" to uid,
        "displayName" to cleanName,
        "username" to cleanUsername,
        "email" to email.trim().take(120),
        "phone" to phone?.trim()?.takeIf { it.isNotBlank() }?.take(30),
        "bio" to bio?.trim()?.takeIf { it.isNotBlank() }?.take(200),
        "locationCity" to locationCity?.trim()?.takeIf { it.isNotBlank() }?.take(80),
        "accountStatus" to "Active (Verified Owner)",
        "personalizedRecommendations" to true,
        "analyticsConsent" to false,
        "marketingConsent" to false,
        "thirdPartySharingConsent" to false,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
      ).filterValues { it != null }

      db.collection("users").document(uid).set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateUserProfile(
    userId: String,
    displayName: String,
    username: String,
    phone: String?,
    bio: String?,
    locationCity: String?
  ): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val cleanName = displayName.trim().take(60)
      val cleanUsername = username.trim().lowercase().replace(" ", "_").take(30)
      require(cleanName.length >= 2) { "Display name must be at least 2 characters." }
      require(cleanUsername.length >= 3) { "Username must be at least 3 characters." }

      val updates = mapOf<String, Any?>(
        "displayName" to cleanName,
        "username" to cleanUsername,
        "phone" to (phone?.trim()?.take(30) ?: ""),
        "bio" to (bio?.trim()?.take(200) ?: ""),
        "locationCity" to (locationCity?.trim()?.take(80) ?: ""),
        "updatedAt" to FieldValue.serverTimestamp()
      )
      db.collection("users").document(uid).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updatePrivacyPreferences(
    userId: String,
    prefs: PrivacyPreferences
  ): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      db.collection("users").document(uid).update(
        mapOf(
          "personalizedRecommendations" to prefs.personalizedRecommendations,
          "analyticsConsent" to prefs.analyticsConsent,
          "marketingConsent" to prefs.marketingConsent,
          "thirdPartySharingConsent" to prefs.thirdPartySharingConsent,
          "updatedAt" to FieldValue.serverTimestamp()
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  // --- PRODUCTS SUBCOLLECTION ---

  fun observeProducts(userId: String): Flow<List<Product>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val path = "users/$userId/products"
    emitAll(
      db.collection("users").document(userId).collection("products")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(ProductDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .map { it.toDomainProduct() }
            .sortedByDescending { it.createdAt }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun registerProduct(
    userId: String,
    name: String,
    category: ProductCategory,
    brand: String,
    model: String,
    description: String,
    identifierType: IdentifierType,
    identifierValue: String,
    purchaseDate: String,
    purchasePrice: Double?,
    warrantyExpiry: String?,
    warrantyProvider: String,
    documents: List<DocumentReference>
  ): Result<Product> {
    val docRef = db.collection("users").document(userId).collection("products").document()
    val docPath = docRef.path
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }

      val trimmedName = name.trim().take(120)
      val trimmedBrand = brand.trim().take(80)
      require(trimmedName.isNotEmpty() && trimmedBrand.isNotEmpty() && purchaseDate.isNotBlank()) {
        "Please fill in all required fields."
      }

      val randomHex = UUID.randomUUID().toString().substring(0, 8).uppercase()
      val serverUpirnUid = "UPIRN-2026-$randomHex"
      val regNumber = "REG-$randomHex"
      val computedStatus = ProductRepository.calculateWarrantyStatus(warrantyExpiry, isVerified = false)
      val cleanPurchaseDate = purchaseDate.trim().take(20)
      val cleanExpiry = warrantyExpiry?.trim()?.takeIf { it.isNotBlank() }?.take(20)
      val cleanProvider = warrantyProvider.ifBlank { trimmedBrand }.take(100)

      val docMaps = documents.take(50).map { d ->
        mapOf(
          "id" to d.id,
          "name" to d.name,
          "type" to d.type.name,
          "uploadDate" to d.uploadDate,
          "sizeBytes" to d.sizeBytes,
          "isPrivate" to d.isPrivate
        )
      }

      val payload = mapOf(
        "userId" to uid,
        "productUid" to serverUpirnUid,
        "identifierType" to identifierType.name,
        "identifierValue" to identifierValue.trim().take(100),
        "registrationNumber" to regNumber,
        "name" to trimmedName,
        "brand" to trimmedBrand,
        "category" to category.name,
        "model" to model.trim().take(100),
        "description" to description.trim().take(500),
        "purchasePrice" to purchasePrice?.takeIf { it >= 0.0 },
        "currency" to "USD",
        "purchaseDate" to cleanPurchaseDate,
        "retailer" to "User Registered Retailer",
        "warrantyProvider" to cleanProvider,
        "warrantyStartDate" to cleanPurchaseDate,
        "warrantyExpiryDate" to cleanExpiry,
        "warrantyStatus" to computedStatus.name,
        "warrantyVerified" to false,
        "lostReported" to false,
        "recoveryStatus" to "Protected",
        "verificationStatus" to VerificationStatus.USER_PROVIDED.name,
        "documents" to docMaps,
        "maintenanceHistory" to emptyList<Map<String, Any?>>(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
      ).filterValues { it != null }

      docRef.set(payload).await()

      val createdProduct = Product(
        id = docRef.id,
        ownerId = uid,
        identity = ProductIdentity(
          productUid = serverUpirnUid,
          identifierType = identifierType,
          identifierValue = identifierValue.trim(),
          registrationNumber = regNumber
        ),
        details = ProductDetails(
          name = trimmedName,
          brand = trimmedBrand,
          category = category,
          model = model.trim(),
          description = description.trim(),
          purchasePrice = purchasePrice,
          currency = "USD"
        ),
        purchase = PurchaseInfo(
          purchaseDate = cleanPurchaseDate,
          retailer = "User Registered Retailer",
          invoiceName = documents.firstOrNull { it.type == DocumentType.INVOICE }?.name
        ),
        warranty = WarrantyInfo(
          provider = cleanProvider,
          startDate = cleanPurchaseDate,
          expiryDate = cleanExpiry,
          status = computedStatus,
          isVerified = false,
          certificateName = documents.firstOrNull { it.type == DocumentType.WARRANTY_CERTIFICATE }?.name
        ),
        recovery = RecoveryInfo(isLost = false, recoveryStatus = "Protected"),
        documents = documents,
        maintenanceHistory = emptyList(),
        verificationStatus = VerificationStatus.USER_PROVIDED,
        createdAt = todayString(),
        updatedAt = todayString()
      )
      Result.success(createdProduct)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleRecoveryStatus(
    userId: String,
    productId: String,
    isLost: Boolean,
    location: String? = null
  ): Result<Unit> {
    val docPath = "users/$userId/products/$productId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(productId.isNotBlank()) { "Product ID required." }

      val updates = mapOf<String, Any?>(
        "lostReported" to isLost,
        "recoveryStatus" to if (isLost) "Active Search / Recovery Mode" else "Protected",
        "lastReportedLocation" to location?.take(120),
        "reportedAt" to if (isLost) todayString() else null,
        "updatedAt" to FieldValue.serverTimestamp()
      )
      db.collection("users").document(uid).collection("products").document(productId)
        .update(updates)
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateMaintenanceHistory(
    userId: String,
    productId: String,
    records: List<MaintenanceRecord>
  ): Result<Unit> {
    val docPath = "users/$userId/products/$productId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(productId.isNotBlank()) { "Product ID required." }

      val mapped = records.take(100).map { r ->
        mapOf(
          "id" to r.id,
          "productId" to r.productId,
          "title" to r.title,
          "description" to r.description,
          "date" to r.date,
          "serviceProvider" to r.serviceProvider,
          "cost" to r.cost,
          "notes" to r.notes,
          "isUserEntered" to r.isUserEntered
        )
      }
      db.collection("users").document(uid).collection("products").document(productId)
        .update(
          mapOf(
            "maintenanceHistory" to mapped,
            "updatedAt" to FieldValue.serverTimestamp()
          )
        ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteProduct(userId: String, productId: String): Result<Unit> {
    val docPath = "users/$userId/products/$productId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(productId.isNotBlank()) { "Product ID required." }
      db.collection("users").document(uid).collection("products").document(productId)
        .delete()
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun importSampleProducts(userId: String): Result<Int> {
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val samples = ProductRepository.buildDemoSeedProducts(uid)
      for (p in samples) {
        val docRef = db.collection("users").document(uid).collection("products").document()
        val payload = mapOf(
          "userId" to uid,
          "productUid" to p.identity.productUid,
          "identifierType" to p.identity.identifierType.name,
          "identifierValue" to p.identity.identifierValue,
          "registrationNumber" to p.identity.registrationNumber,
          "name" to p.details.name,
          "brand" to p.details.brand,
          "category" to p.details.category.name,
          "model" to p.details.model,
          "description" to p.details.description,
          "purchasePrice" to p.details.purchasePrice,
          "currency" to p.details.currency,
          "purchaseDate" to p.purchase.purchaseDate,
          "retailer" to p.purchase.retailer,
          "warrantyProvider" to p.warranty.provider,
          "warrantyStartDate" to p.warranty.startDate,
          "warrantyExpiryDate" to p.warranty.expiryDate,
          "warrantyStatus" to p.warranty.status.name,
          "warrantyVerified" to p.warranty.isVerified,
          "lostReported" to p.recovery.isLost,
          "recoveryStatus" to p.recovery.recoveryStatus,
          "verificationStatus" to p.verificationStatus.name,
          "verificationSource" to p.verificationSource,
          "documents" to p.documents.map { d ->
            mapOf(
              "id" to d.id,
              "name" to d.name,
              "type" to d.type.name,
              "uploadDate" to d.uploadDate,
              "sizeBytes" to d.sizeBytes,
              "isPrivate" to d.isPrivate
            )
          },
          "maintenanceHistory" to p.maintenanceHistory.map { m ->
            mapOf(
              "id" to m.id,
              "productId" to docRef.id,
              "title" to m.title,
              "description" to m.description,
              "date" to m.date,
              "serviceProvider" to m.serviceProvider,
              "cost" to m.cost,
              "notes" to m.notes,
              "isUserEntered" to m.isUserEntered
            )
          },
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        docRef.set(payload).await()
      }
      Result.success(samples.size)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, "users/$userId/products")
      Result.failure(e)
    }
  }

  // --- PRIVACY REQUESTS SUBCOLLECTION ---

  fun observePrivacyRequests(userId: String): Flow<List<PrivacyRequest>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val path = "users/$userId/privacyRequests"
    emitAll(
      db.collection("users").document(userId).collection("privacyRequests")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(PrivacyRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .map { doc ->
              PrivacyRequest(
                id = doc.requestCode.ifBlank { doc.id },
                type = enumValues<PrivacyRequestType>().firstOrNull { it.name == doc.type } ?: PrivacyRequestType.ACCESS,
                description = doc.description,
                status = enumValues<PrivacyRequestStatus>().firstOrNull { it.name == doc.status } ?: PrivacyRequestStatus.SUBMITTED,
                submittedAt = doc.submittedAt
              )
            }
            .sortedByDescending { it.submittedAt }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun submitPrivacyRequest(
    userId: String,
    type: PrivacyRequestType,
    description: String
  ): Result<Unit> {
    val docRef = db.collection("users").document(userId).collection("privacyRequests").document()
    val docPath = docRef.path
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val code = "REQ-" + UUID.randomUUID().toString().substring(0, 6).uppercase()
      val payload = mapOf(
        "userId" to uid,
        "requestCode" to code,
        "type" to type.name,
        "description" to description.trim().take(500),
        "status" to PrivacyRequestStatus.SUBMITTED.name,
        "submittedAt" to todayString(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
      )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  private fun ProductDoc.toDomainProduct(): Product {
    val cat = enumValues<ProductCategory>().firstOrNull { it.name == category } ?: ProductCategory.OTHER
    val idType = enumValues<IdentifierType>().firstOrNull { it.name == identifierType } ?: IdentifierType.SERIAL_NUMBER
    val verStatus = enumValues<VerificationStatus>().firstOrNull { it.name == verificationStatus } ?: VerificationStatus.USER_PROVIDED
    val recomputedWarranty = ProductRepository.calculateWarrantyStatus(warrantyExpiryDate, warrantyVerified)

    val parsedDocs = documents.mapNotNull { m ->
      val dName = m["name"] as? String ?: return@mapNotNull null
      val dId = (m["id"] as? String) ?: UUID.randomUUID().toString()
      val dTypeRaw = m["type"] as? String ?: DocumentType.INVOICE.name
      val dType = enumValues<DocumentType>().firstOrNull { it.name == dTypeRaw } ?: DocumentType.INVOICE
      val dDate = m["uploadDate"] as? String ?: ""
      val dSize = (m["sizeBytes"] as? Number)?.toLong() ?: 0L
      val dPrivate = (m["isPrivate"] as? Boolean) ?: true
      DocumentReference(dId, dName, dType, dDate, dSize, dPrivate)
    }

    val parsedMaint = maintenanceHistory.mapNotNull { m ->
      val mTitle = m["title"] as? String ?: return@mapNotNull null
      val mId = (m["id"] as? String) ?: UUID.randomUUID().toString()
      val mProdId = (m["productId"] as? String) ?: id
      val mDesc = m["description"] as? String ?: ""
      val mDate = m["date"] as? String ?: ""
      val mProv = m["serviceProvider"] as? String ?: ""
      val mCost = (m["cost"] as? Number)?.toDouble()
      val mNotes = m["notes"] as? String ?: ""
      val mUserEntered = (m["isUserEntered"] as? Boolean) ?: true
      MaintenanceRecord(mId, mProdId, mTitle, mDesc, mDate, mProv, mCost, mNotes, mUserEntered)
    }

    val createdStr = createdAt?.toDate()?.let { dateFormatter.format(it) } ?: purchaseDate
    val updatedStr = updatedAt?.toDate()?.let { dateFormatter.format(it) } ?: createdStr

    return Product(
      id = id,
      ownerId = userId,
      identity = ProductIdentity(
        productUid = productUid,
        identifierType = idType,
        identifierValue = identifierValue,
        registrationNumber = registrationNumber
      ),
      details = ProductDetails(
        name = name,
        brand = brand,
        category = cat,
        model = model,
        description = description,
        purchasePrice = purchasePrice,
        currency = currency
      ),
      purchase = PurchaseInfo(
        purchaseDate = purchaseDate,
        retailer = retailer,
        invoiceName = parsedDocs.firstOrNull { it.type == DocumentType.INVOICE }?.name
      ),
      warranty = WarrantyInfo(
        provider = warrantyProvider,
        startDate = warrantyStartDate,
        expiryDate = warrantyExpiryDate,
        status = recomputedWarranty,
        isVerified = warrantyVerified,
        certificateName = parsedDocs.firstOrNull { it.type == DocumentType.WARRANTY_CERTIFICATE }?.name
      ),
      recovery = RecoveryInfo(
        isLost = lostReported,
        recoveryStatus = recoveryStatus,
        lastReportedLocation = lastReportedLocation,
        reportedAt = reportedAt
      ),
      documents = parsedDocs,
      maintenanceHistory = parsedMaint,
      verificationStatus = verStatus,
      verificationSource = verificationSource,
      createdAt = createdStr,
      updatedAt = updatedStr
    )
  }
}
