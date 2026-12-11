package com.example.data

import com.example.model.ChatMessage
import com.example.model.DealRecommendation
import com.example.model.DocumentReference
import com.example.model.DocumentType
import com.example.model.IdentifierType
import com.example.model.MaintenanceRecord
import com.example.model.PrivacyPreferences
import com.example.model.PrivacyRequest
import com.example.model.PrivacyRequestStatus
import com.example.model.PrivacyRequestType
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductDetails
import com.example.model.ProductIdentity
import com.example.model.PurchaseInfo
import com.example.model.RecommendationCategory
import com.example.model.RecommendationType
import com.example.model.RecoveryInfo
import com.example.model.UserProfile
import com.example.model.VerificationStatus
import com.example.model.WarrantyInfo
import com.example.model.WarrantyStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

object ProductRepository {

  private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  private const val REFERENCE_DATE = "2026-12-08"

  private val _userProfile = MutableStateFlow(
    UserProfile(
      id = "user_alex_01",
      name = "Alex Chen",
      username = "alex_chen",
      email = "alex.chen@example.com",
      joinedDate = "December 2026",
      accountStatus = "Active (Verified Owner)"
    )
  )
  val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

  private val _products = MutableStateFlow<List<Product>>(emptyList())
  val products: StateFlow<List<Product>> = _products.asStateFlow()

  private val _deals = MutableStateFlow<List<DealRecommendation>>(emptyList())
  val deals: StateFlow<List<DealRecommendation>> = _deals.asStateFlow()

  private val _privacyPreferences = MutableStateFlow(PrivacyPreferences())
  val privacyPreferences: StateFlow<PrivacyPreferences> = _privacyPreferences.asStateFlow()

  private val _privacyRequests = MutableStateFlow<List<PrivacyRequest>>(emptyList())
  val privacyRequests: StateFlow<List<PrivacyRequest>> = _privacyRequests.asStateFlow()

  private val _chatMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())
  val chatMessages: StateFlow<Map<String, List<ChatMessage>>> = _chatMessages.asStateFlow()

  init {
    _products.value = buildDemoSeedProducts("user_alex_01")
    _deals.value = buildDealsForProducts(_products.value)
  }

  fun calculateDaysRemaining(expiryDateStr: String?): Long? {
    if (expiryDateStr.isNullOrBlank()) return null
    return try {
      val expiry = dateFormat.parse(expiryDateStr) ?: return null
      val current = dateFormat.parse(REFERENCE_DATE) ?: return null
      val diffMillis = expiry.time - current.time
      diffMillis / (1000 * 60 * 60 * 24)
    } catch (_: Exception) {
      null
    }
  }

  fun calculateWarrantyStatus(expiryDateStr: String?, isVerified: Boolean = false): WarrantyStatus {
    if (expiryDateStr.isNullOrBlank()) return WarrantyStatus.NOT_PROVIDED
    val days = calculateDaysRemaining(expiryDateStr) ?: return WarrantyStatus.NOT_PROVIDED
    return when {
      days < 0 -> WarrantyStatus.EXPIRED
      days in 0..30 -> WarrantyStatus.EXPIRING_SOON
      !isVerified -> WarrantyStatus.UNVERIFIED
      else -> WarrantyStatus.ACTIVE
    }
  }

  fun checkForDuplicateIdentifier(
    productsList: List<Product>,
    type: IdentifierType,
    value: String,
    excludeId: String? = null
  ): Product? {
    if (value.isBlank()) return null
    return productsList.find {
      it.id != excludeId &&
          it.identity.identifierType == type &&
          it.identity.identifierValue.trim().equals(value.trim(), ignoreCase = true)
    }
  }

  suspend fun registerProduct(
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
    delay(200)
    val trimmedName = name.trim()
    val trimmedBrand = brand.trim()
    if (trimmedName.isEmpty() || trimmedBrand.isEmpty() || purchaseDate.isEmpty()) {
      return Result.failure(IllegalArgumentException("Please fill in all required fields."))
    }
    val randomHex = UUID.randomUUID().toString().substring(0, 8).uppercase()
    val serverUpirnUid = "UPIRN-2026-$randomHex"
    val newId = UUID.randomUUID().toString()
    val computedStatus = calculateWarrantyStatus(warrantyExpiry, isVerified = false)
    val newProduct = Product(
      id = newId,
      ownerId = _userProfile.value.id,
      identity = ProductIdentity(
        productUid = serverUpirnUid,
        identifierType = identifierType,
        identifierValue = identifierValue.trim(),
        registrationNumber = "REG-$randomHex"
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
        purchaseDate = purchaseDate,
        retailer = "User Registered Retailer",
        invoiceName = documents.firstOrNull { it.type == DocumentType.INVOICE }?.name
      ),
      warranty = WarrantyInfo(
        provider = warrantyProvider.ifBlank { trimmedBrand },
        startDate = purchaseDate,
        expiryDate = warrantyExpiry,
        status = computedStatus,
        isVerified = false,
        certificateName = documents.firstOrNull { it.type == DocumentType.WARRANTY_CERTIFICATE }?.name
      ),
      recovery = RecoveryInfo(isLost = false, recoveryStatus = "Protected"),
      documents = documents,
      maintenanceHistory = emptyList(),
      verificationStatus = VerificationStatus.USER_PROVIDED,
      createdAt = REFERENCE_DATE,
      updatedAt = REFERENCE_DATE
    )
    _products.value = listOf(newProduct) + _products.value
    _deals.value = buildDealsForProducts(_products.value)
    return Result.success(newProduct)
  }

  suspend fun sendChatMessage(product: Product?, userQuestion: String): ChatMessage {
    val productId = product?.id ?: "general"
    val currentMap = _chatMessages.value.toMutableMap()
    val history = currentMap[productId]?.toMutableList() ?: mutableListOf()

    val userMsg = ChatMessage(
      id = UUID.randomUUID().toString(),
      isUser = true,
      message = userQuestion,
      timestamp = "Just now"
    )
    history.add(userMsg)
    currentMap[productId] = history
    _chatMessages.value = currentMap

    delay(550)

    val qLower = userQuestion.lowercase()
    val isHazard = listOf("smoke", "fire", "burning", "spark", "swollen", "battery leak", "shock", "electric shock")
      .any { qLower.contains(it) }

    val assistantMsg = if (isHazard) {
      ChatMessage(
        id = UUID.randomUUID().toString(),
        isUser = false,
        message = "SAFETY ALERT: Hazardous condition detected.\n\n" +
            "1. Disconnect the device from electrical power immediately IF safe to do so.\n" +
            "2. Stop using the device and move it away from flammable objects.\n" +
            "3. Do NOT open the casing or puncture the battery.\n" +
            "4. Contact authorized ${product?.details?.brand ?: "manufacturer"} service or local emergency personnel immediately.",
        timestamp = "Just now",
        isSafetyNotice = true,
        isDemoResponse = true,
        sources = listOf("Safety & Regulatory Manual Section 1.4: Hazardous Conditions")
      )
    } else {
      generateCautiousAssistantAnswer(product, userQuestion)
    }

    val updatedHistory = (_chatMessages.value[productId] ?: emptyList()).toMutableList()
    updatedHistory.add(assistantMsg)
    currentMap[productId] = updatedHistory
    _chatMessages.value = currentMap

    return assistantMsg
  }

  private fun generateCautiousAssistantAnswer(product: Product?, question: String): ChatMessage {
    val q = question.lowercase()
    val brand = product?.details?.brand ?: "Manufacturer"
    val model = product?.details?.model.takeIf { !it.isNullOrBlank() } ?: product?.details?.name ?: "Product"
    val daysRemaining = calculateDaysRemaining(product?.warranty?.expiryDate)

    return when {
      q.contains("warranty") || q.contains("expire") || q.contains("coverage") -> {
        val expiry = product?.warranty?.expiryDate ?: "Not specified"
        val statusText = product?.warranty?.status?.label ?: "Unknown"
        val verifiedText = if (product?.warranty?.isVerified == true) "Independently verified" else "User-entered (Not verified by manufacturer)"
        ChatMessage(
          id = UUID.randomUUID().toString(),
          isUser = false,
          message = "Regarding your $brand $model:\n\n" +
              "• Current Status: $statusText\n" +
              "• Expiry Date: $expiry (${if (daysRemaining != null && daysRemaining >= 0) "$daysRemaining days remaining" else "Period concluded"})\n" +
              "• Verification: $verifiedText\n\n" +
              "Guidance: For claims, ensure you have your Purchase Invoice ready from the Documents tab.",
          timestamp = "Just now",
          isDemoResponse = true,
          sources = listOf("UPIRN Record: ${product?.identity?.productUid ?: "ID"}")
        )
      }
      q.contains("clean") || q.contains("maintenance") || q.contains("care") -> {
        ChatMessage(
          id = UUID.randomUUID().toString(),
          isUser = false,
          message = "Routine Care Steps for $brand $model:\n\n" +
              "1. Power off the device and disconnect all cables.\n" +
              "2. Use a dry, lint-free microfiber cloth to gently wipe external surfaces.\n" +
              "3. For stubborn grime, lightly dampen the cloth with 70% isopropyl alcohol (never spray liquid directly).\n" +
              "4. Ensure ports and vents remain dry.\n\n" +
              "Stop Condition: Stop wiping if you notice coating peeling or moisture entering seams.",
          timestamp = "Just now",
          isDemoResponse = true,
          sources = listOf("$brand $model User Guide – Cleaning & Storage Chapter")
        )
      }
      q.contains("battery") || q.contains("charge") || q.contains("power") -> {
        ChatMessage(
          id = UUID.randomUUID().toString(),
          isUser = false,
          message = "Battery Troubleshooting for $brand $model:\n\n" +
              "1. Verify that the power adapter and charging cable are undamaged.\n" +
              "2. Connect directly to a verified wall outlet for at least 15 minutes.\n" +
              "3. Inspect the charging port for lint or foreign debris.\n" +
              "4. Perform a soft restart.\n\n" +
              "Stop Condition: If the charger or device feels excessively hot to the touch, disconnect immediately.",
          timestamp = "Just now",
          isDemoResponse = true,
          sources = listOf("$brand Hardware Diagnostics Reference v2.1")
        )
      }
      else -> {
        ChatMessage(
          id = UUID.randomUUID().toString(),
          isUser = false,
          message = "I am grounded in your registered $brand $model record (${product?.identity?.productUid ?: "UPIRN"}):\n\n" +
              "1. Initial Check: Confirm device is updated to latest firmware.\n" +
              "2. Verification: Check connection settings and diagnostic indicator lights.\n" +
              "3. Support Note: Note down any specific error code displayed on screen.\n\n" +
              "Stop Condition: If the symptom persists after rebooting, consult the official $brand support portal.",
          timestamp = "Just now",
          isDemoResponse = true,
          sources = listOf("Authorized Product Identity Context: ${product?.identity?.productUid ?: "UPIRN"}")
        )
      }
    }
  }

  fun buildDealsForProducts(currentProducts: List<Product>, savedIds: Set<String> = emptySet()): List<DealRecommendation> {
    val demoList = mutableListOf<DealRecommendation>()
    for (p in currentProducts) {
      when (p.details.category) {
        ProductCategory.ELECTRONICS -> {
          val id1 = "deal_${p.id}_1"
          demoList.add(
            DealRecommendation(
              id = id1,
              title = "Shockproof Armor Case & 9H Glass Shield",
              description = "Military-grade protection case engineered for ${p.details.brand} ${p.details.name}.",
              category = RecommendationCategory.ACCESSORIES,
              relatedProductId = p.id,
              relatedProductName = p.details.name,
              price = 29.99,
              discountPercent = 20,
              merchantName = "Anker Direct",
              merchantUrl = "https://example.com/deals/case",
              recommendationType = RecommendationType.INDEPENDENT,
              recommendationReason = "Recommended because you own ${p.details.name}. High drop-protection rating.",
              isSaved = savedIds.contains(id1),
              isDemo = true,
              validUntil = "2027-01-15"
            )
          )
          val id2 = "deal_${p.id}_2"
          demoList.add(
            DealRecommendation(
              id = id2,
              title = "Certified Battery Health & Thermal Service",
              description = "Comprehensive battery diagnostics and genuine OEM renewal service.",
              category = RecommendationCategory.REPAIR_SERVICES,
              relatedProductId = p.id,
              relatedProductName = p.details.name,
              price = 69.00,
              discountPercent = 15,
              merchantName = "U-BreakiFix Authorized",
              merchantUrl = "https://example.com/repair/battery",
              recommendationType = RecommendationType.SPONSORED,
              recommendationReason = "Recommended for your ${p.details.brand} device approaching maintenance cycle.",
              isSaved = savedIds.contains(id2),
              isDemo = true,
              validUntil = "2027-01-30"
            )
          )
        }
        ProductCategory.HOME_APPLIANCES -> {
          val id1 = "deal_${p.id}_1"
          demoList.add(
            DealRecommendation(
              id = id1,
              title = "Replacement HEPA / Filter Multi-Pack",
              description = "OEM certified filtration cartridge pack matching ${p.details.brand} ${p.details.model}.",
              category = RecommendationCategory.ACCESSORIES,
              relatedProductId = p.id,
              relatedProductName = p.details.name,
              price = 39.50,
              discountPercent = 10,
              merchantName = "FilterDirect Corp",
              merchantUrl = "https://example.com/filters",
              recommendationType = RecommendationType.INDEPENDENT,
              recommendationReason = "Direct fit for registered ${p.details.name}.",
              isSaved = savedIds.contains(id1),
              isDemo = true,
              validUntil = "2027-02-01"
            )
          )
        }
        else -> {
          val id1 = "deal_${p.id}_1"
          demoList.add(
            DealRecommendation(
              id = id1,
              title = "Extended Care & Accidental Damage Protection",
              description = "Adds 12 months additional repair coverage for your ${p.details.name}.",
              category = RecommendationCategory.UPGRADES,
              relatedProductId = p.id,
              relatedProductName = p.details.name,
              price = 45.00,
              discountPercent = null,
              merchantName = "SquareTrade Protection",
              merchantUrl = "https://example.com/warranty/extend",
              recommendationType = RecommendationType.INDEPENDENT,
              recommendationReason = "Extend your warranty coverage before expiration.",
              isSaved = savedIds.contains(id1),
              isDemo = true,
              validUntil = "2027-02-28"
            )
          )
        }
      }
    }
    return demoList
  }

  fun buildDemoSeedProducts(ownerId: String): List<Product> {
    val p1 = Product(
      id = "prod_01",
      ownerId = ownerId,
      identity = ProductIdentity(
        productUid = "UPIRN-2026-A89X4",
        identifierType = IdentifierType.SERIAL_NUMBER,
        identifierValue = "G6TX98L04K",
        registrationNumber = "REG-99120"
      ),
      details = ProductDetails(
        name = "Apple iPhone 15 Pro",
        brand = "Apple",
        category = ProductCategory.ELECTRONICS,
        model = "A2848 (256GB Titanium)",
        description = "Personal daily phone with AppleCare+ active. Titanium finish.",
        purchasePrice = 1099.0,
        currency = "USD"
      ),
      purchase = PurchaseInfo(
        purchaseDate = "2025-09-24",
        retailer = "Apple Store Fifth Ave",
        invoiceName = "apple_invoice_99120.pdf"
      ),
      warranty = WarrantyInfo(
        provider = "AppleCare+ Extended",
        startDate = "2025-09-24",
        expiryDate = "2027-09-24",
        status = WarrantyStatus.ACTIVE,
        isVerified = true,
        certificateName = "applecare_cert_01.pdf"
      ),
      recovery = RecoveryInfo(isLost = false, recoveryStatus = "Protected"),
      documents = listOf(
        DocumentReference("doc_1", "Purchase_Invoice_iPhone15.pdf", DocumentType.INVOICE, "2025-09-24", 420000L),
        DocumentReference("doc_2", "AppleCare_Certificate.pdf", DocumentType.WARRANTY_CERTIFICATE, "2025-09-24", 185000L)
      ),
      maintenanceHistory = listOf(
        MaintenanceRecord(
          id = "maint_1",
          productId = "prod_01",
          title = "Display Oleophobic Inspection",
          description = "Official Genius Bar diagnostic check for display coating integrity. Passed.",
          date = "2026-03-15",
          serviceProvider = "Apple Store Genius Bar",
          cost = 0.0,
          isUserEntered = true
        )
      ),
      verificationStatus = VerificationStatus.INDEPENDENTLY_VERIFIED,
      verificationSource = "Apple GSX Integration",
      createdAt = "2025-09-24",
      updatedAt = "2026-03-15"
    )

    val p2 = Product(
      id = "prod_02",
      ownerId = ownerId,
      identity = ProductIdentity(
        productUid = "UPIRN-2026-B33Q1",
        identifierType = IdentifierType.SERIAL_NUMBER,
        identifierValue = "DL-INSP-5520",
        registrationNumber = "REG-44021"
      ),
      details = ProductDetails(
        name = "Dell Inspiron 15 Laptop",
        brand = "Dell",
        category = ProductCategory.ELECTRONICS,
        model = "Inspiron 3520 (Intel Core i7)",
        description = "Work laptop with dual display output.",
        purchasePrice = 849.0,
        currency = "USD"
      ),
      purchase = PurchaseInfo(
        purchaseDate = "2025-12-26",
        retailer = "Best Buy Store #481",
        invoiceName = "bestbuy_receipt_44021.pdf"
      ),
      warranty = WarrantyInfo(
        provider = "Dell ProSupport",
        startDate = "2025-12-26",
        expiryDate = "2026-12-26", // Expiring in 18 days!
        status = WarrantyStatus.EXPIRING_SOON,
        isVerified = true,
        certificateName = "dell_prosupport_terms.pdf"
      ),
      recovery = RecoveryInfo(isLost = false, recoveryStatus = "Protected"),
      documents = listOf(
        DocumentReference("doc_3", "BestBuy_Invoice_Inspiron.pdf", DocumentType.INVOICE, "2025-12-26", 310000L),
        DocumentReference("doc_4", "Dell_Warranty_Card.pdf", DocumentType.WARRANTY_CERTIFICATE, "2025-12-26", 145000L)
      ),
      maintenanceHistory = listOf(
        MaintenanceRecord(
          id = "maint_2",
          productId = "prod_02",
          title = "RAM Upgrade to 32GB",
          description = "Installed Crucial DDR4 3200MHz SODIMM memory kit.",
          date = "2026-02-10",
          serviceProvider = "Self / User",
          cost = 65.0,
          isUserEntered = true
        )
      ),
      verificationStatus = VerificationStatus.INDEPENDENTLY_VERIFIED,
      verificationSource = "Best Buy Retailer Verification API",
      createdAt = "2025-12-26",
      updatedAt = "2026-02-10"
    )

    val p3 = Product(
      id = "prod_03",
      ownerId = ownerId,
      identity = ProductIdentity(
        productUid = "UPIRN-2026-S77H9",
        identifierType = IdentifierType.SERIAL_NUMBER,
        identifierValue = "SNY-WH1000-8819",
        registrationNumber = "REG-18302"
      ),
      details = ProductDetails(
        name = "Sony WH-1000XM5",
        brand = "Sony",
        category = ProductCategory.ACCESSORIES,
        model = "WH1000XM5/S (Silver)",
        description = "Noise cancelling wireless headphones.",
        purchasePrice = 398.0,
        currency = "USD"
      ),
      purchase = PurchaseInfo(
        purchaseDate = "2024-05-10",
        retailer = "Amazon Electronics",
        invoiceName = "amazon_inv_8819.pdf"
      ),
      warranty = WarrantyInfo(
        provider = "Sony Limited 1-Year",
        startDate = "2024-05-10",
        expiryDate = "2025-05-10",
        status = WarrantyStatus.EXPIRED,
        isVerified = true,
        certificateName = "sony_warranty_card.pdf"
      ),
      recovery = RecoveryInfo(isLost = false, recoveryStatus = "Protected"),
      documents = listOf(
        DocumentReference("doc_5", "Amazon_Invoice_SonyXM5.pdf", DocumentType.INVOICE, "2024-05-10", 250000L)
      ),
      maintenanceHistory = emptyList(),
      verificationStatus = VerificationStatus.INDEPENDENTLY_VERIFIED,
      verificationSource = "Sony Product Registry",
      createdAt = "2024-05-10",
      updatedAt = "2026-01-20"
    )

    return listOf(p1, p2, p3)
  }
}
