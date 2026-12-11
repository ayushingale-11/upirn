package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ProductCategory(val displayName: String) {
  ELECTRONICS("Electronics"),
  HOME_APPLIANCES("Home Appliances"),
  CLOTHING("Clothing"),
  FOOTWEAR("Footwear"),
  ACCESSORIES("Accessories"),
  OTHER("Other")
}

enum class ProductStatus(val label: String) {
  REGISTERED("Registered"),
  LOST("Lost"),
  RECOVERY_IN_PROGRESS("Recovery In Progress"),
  RECOVERED("Recovered")
}

enum class WarrantyStatus(val label: String) {
  ACTIVE("Active"),
  EXPIRING_SOON("Expiring Soon"),
  EXPIRED("Expired"),
  NOT_PROVIDED("Not Provided"),
  UNVERIFIED("Unverified")
}

enum class IdentifierType(val displayName: String) {
  SERIAL_NUMBER("Serial Number"),
  IMEI("IMEI"),
  GTIN_BARCODE("GTIN / Barcode"),
  QR_CODE("QR Code"),
  SKU("SKU"),
  OTHER("Other")
}

enum class VerificationStatus(val label: String, val description: String) {
  USER_PROVIDED(
    "User-Provided",
    "User-provided information – Not independently verified"
  ),
  INDEPENDENTLY_VERIFIED(
    "Independently Verified",
    "Manufacturer or retailer verified identity & purchase"
  )
}

data class ProductIdentity(
  val productUid: String,
  val identifierType: IdentifierType = IdentifierType.SERIAL_NUMBER,
  val identifierValue: String = "",
  val registrationNumber: String? = null
)

data class ProductDetails(
  val name: String,
  val brand: String,
  val category: ProductCategory,
  val model: String = "",
  val description: String = "",
  val imageUrl: String? = null,
  val purchasePrice: Double? = null,
  val currency: String = "USD"
)

data class PurchaseInfo(
  val purchaseDate: String,
  val retailer: String = "",
  val invoiceName: String? = null
)

data class WarrantyInfo(
  val provider: String = "",
  val startDate: String? = null,
  val expiryDate: String? = null,
  val status: WarrantyStatus = WarrantyStatus.NOT_PROVIDED,
  val isVerified: Boolean = false,
  val certificateName: String? = null
)

data class RecoveryInfo(
  val isLost: Boolean = false,
  val recoveryStatus: String = "Protected",
  val lastReportedLocation: String? = null,
  val reportedAt: String? = null,
  val recoveryNotes: String? = null
)

enum class DocumentType(val displayName: String) {
  INVOICE("Purchase Invoice"),
  RECEIPT("Payment Receipt"),
  WARRANTY_CERTIFICATE("Warranty Certificate"),
  USER_MANUAL("User Manual")
}

data class DocumentReference(
  val id: String,
  val name: String,
  val type: DocumentType,
  val uploadDate: String,
  val sizeBytes: Long,
  val isPrivate: Boolean = true
)

data class MaintenanceRecord(
  val id: String,
  val productId: String,
  val title: String,
  val description: String,
  val date: String,
  val serviceProvider: String = "",
  val cost: Double? = null,
  val notes: String = "",
  val isUserEntered: Boolean = true
)

data class Product(
  val id: String,
  val ownerId: String = "",
  val identity: ProductIdentity,
  val details: ProductDetails,
  val purchase: PurchaseInfo,
  val warranty: WarrantyInfo,
  val recovery: RecoveryInfo = RecoveryInfo(),
  val documents: List<DocumentReference> = emptyList(),
  val maintenanceHistory: List<MaintenanceRecord> = emptyList(),
  val verificationStatus: VerificationStatus = VerificationStatus.USER_PROVIDED,
  val verificationSource: String? = null,
  val verificationTimestamp: String? = null,
  val createdAt: String,
  val updatedAt: String
)

enum class RecommendationType(val label: String) {
  SPONSORED("Sponsored"),
  INDEPENDENT("Independent Recommendation")
}

enum class RecommendationCategory(val displayName: String) {
  ALL("All Recommendations"),
  ACCESSORIES("Accessories"),
  UPGRADES("Upgrades"),
  REPAIR_SERVICES("Repair & Services"),
  REPLACEMENT("Replacement Products")
}

data class DealRecommendation(
  val id: String,
  val title: String,
  val description: String,
  val category: RecommendationCategory,
  val relatedProductId: String? = null,
  val relatedProductName: String? = null,
  val price: Double? = null,
  val discountPercent: Int? = null,
  val merchantName: String,
  val merchantUrl: String,
  val recommendationType: RecommendationType,
  val recommendationReason: String,
  val isSaved: Boolean = false,
  val isDemo: Boolean = true,
  val validUntil: String? = null
)

data class PrivacyPreferences(
  val personalizedRecommendations: Boolean = true,
  val analyticsConsent: Boolean = false,
  val marketingConsent: Boolean = false,
  val thirdPartySharingConsent: Boolean = false,
  val updatedAt: String = "2026-12-08"
)

enum class PrivacyRequestType(val title: String, val description: String) {
  ACCESS("Access Personal Data", "Request a structured copy of your registered personal and product information."),
  CORRECTION("Correction of Data", "Submit corrections for verified records or identity attributes."),
  EXPORT("Export Personal Data", "Download your entire product library and documents archive (JSON/ZIP)."),
  DELETION("Account & Data Deletion", "Permanently remove your registered products, warranties, and account.")
}

enum class PrivacyRequestStatus(val label: String) {
  SUBMITTED("Submitted"),
  UNDER_REVIEW("Under Review"),
  PROCESSING("Processing"),
  COMPLETED("Completed"),
  REJECTED("Rejected")
}

data class PrivacyRequest(
  val id: String,
  val type: PrivacyRequestType,
  val description: String,
  val status: PrivacyRequestStatus = PrivacyRequestStatus.SUBMITTED,
  val submittedAt: String
)

data class UserProfile(
  val id: String = "",
  val name: String = "",
  val username: String = "",
  val email: String = "",
  val phone: String = "",
  val bio: String = "",
  val locationCity: String = "",
  val joinedDate: String = "December 2026",
  val accountStatus: String = "Active (Verified Owner)"
)

data class ChatMessage(
  val id: String,
  val isUser: Boolean,
  val message: String,
  val timestamp: String,
  val isSafetyNotice: Boolean = false,
  val isDemoResponse: Boolean = true,
  val sources: List<String> = emptyList()
)

// --- FIRESTORE DATA TRANSFER OBJECTS (1:1 Parity with firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val username: String = "",
  val email: String = "",
  val phone: String? = null,
  val bio: String? = null,
  val locationCity: String? = null,
  val accountStatus: String = "Active (Verified Owner)",
  val personalizedRecommendations: Boolean = true,
  val analyticsConsent: Boolean = false,
  val marketingConsent: Boolean = false,
  val thirdPartySharingConsent: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProductDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val productUid: String = "",
  val identifierType: String = IdentifierType.SERIAL_NUMBER.name,
  val identifierValue: String = "",
  val registrationNumber: String? = null,
  val name: String = "",
  val brand: String = "",
  val category: String = ProductCategory.ELECTRONICS.name,
  val model: String = "",
  val description: String = "",
  val purchasePrice: Double? = null,
  val currency: String = "USD",
  val purchaseDate: String = "",
  val retailer: String = "",
  val warrantyProvider: String = "",
  val warrantyStartDate: String? = null,
  val warrantyExpiryDate: String? = null,
  val warrantyStatus: String = WarrantyStatus.NOT_PROVIDED.name,
  val warrantyVerified: Boolean = false,
  val lostReported: Boolean = false,
  val recoveryStatus: String = "Protected",
  val lastReportedLocation: String? = null,
  val reportedAt: String? = null,
  val verificationStatus: String = VerificationStatus.USER_PROVIDED.name,
  val verificationSource: String? = null,
  val documents: List<Map<String, Any?>> = emptyList(),
  val maintenanceHistory: List<Map<String, Any?>> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrivacyRequestDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val requestCode: String = "",
  val type: String = PrivacyRequestType.ACCESS.name,
  val description: String = "",
  val status: String = PrivacyRequestStatus.SUBMITTED.name,
  val submittedAt: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)
