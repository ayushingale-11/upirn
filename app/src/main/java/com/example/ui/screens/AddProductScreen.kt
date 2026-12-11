package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProductRepository
import com.example.model.DocumentReference
import com.example.model.DocumentType
import com.example.model.IdentifierType
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.ui.components.MidnightGlowCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.ScannerDialog
import com.example.ui.components.midnightTextFieldColors
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.NeonPurpleTint
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft
import com.example.ui.theme.UpirnError
import com.example.ui.theme.UpirnSuccess
import com.example.ui.theme.UpirnWarning
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
  existingProducts: List<Product>,
  onRegisterProduct: suspend (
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
  ) -> Result<Product>,
  onProductRegistered: (Product) -> Unit,
  onCancel: () -> Unit
) {
  val scope = rememberCoroutineScope()
  val tfColors = midnightTextFieldColors()

  var productName by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(ProductCategory.ELECTRONICS) }
  var categoryMenuExpanded by remember { mutableStateOf(false) }

  var brand by remember { mutableStateOf("") }
  var model by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }

  var selectedIdentifierType by remember { mutableStateOf(IdentifierType.SERIAL_NUMBER) }
  var identifierMenuExpanded by remember { mutableStateOf(false) }
  var identifierValue by remember { mutableStateOf("") }

  var purchaseDate by remember { mutableStateOf("2026-12-08") }
  var purchasePriceText by remember { mutableStateOf("") }
  var warrantyExpiryDate by remember { mutableStateOf("") }
  var warrantyProvider by remember { mutableStateOf("") }

  val attachedDocuments = remember { mutableStateListOf<DocumentReference>() }
  var declarationAccepted by remember { mutableStateOf(false) }

  var isSubmitting by remember { mutableStateOf(false) }
  var showScannerDialog by remember { mutableStateOf(false) }
  var formError by remember { mutableStateOf<String?>(null) }
  var duplicateWarningProduct by remember { mutableStateOf<Product?>(null) }
  var newlyCreatedProduct by remember { mutableStateOf<Product?>(null) }

  if (showScannerDialog) {
    ScannerDialog(
      onDismiss = { showScannerDialog = false },
      onScanResult = { scannedCode, type ->
        identifierValue = scannedCode
        selectedIdentifierType = type
        showScannerDialog = false
      },
      onSwitchToManual = { showScannerDialog = false }
    )
  }

  if (duplicateWarningProduct != null) {
    AlertDialog(
      containerColor = MidnightSurface,
      titleContentColor = TextWhite,
      textContentColor = TextWhiteSoft,
      onDismissRequest = { duplicateWarningProduct = null },
      icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = UpirnWarning) },
      title = { Text("Potential Duplicate Asset", fontWeight = FontWeight.Bold) },
      text = {
        Text(
          "A product with identifier '${duplicateWarningProduct?.identity?.identifierValue}' " +
              "is already registered (${duplicateWarningProduct?.details?.name}). Proceed anyway?"
        )
      },
      confirmButton = {
        NeonGlowButton(
          onClick = {
            duplicateWarningProduct = null
            scope.launch {
              isSubmitting = true
              val result = onRegisterProduct(
                productName,
                selectedCategory,
                brand,
                model,
                description,
                selectedIdentifierType,
                identifierValue,
                purchaseDate,
                purchasePriceText.toDoubleOrNull(),
                warrantyExpiryDate.takeIf { it.isNotBlank() },
                warrantyProvider,
                attachedDocuments.toList()
              )
              isSubmitting = false
              result.onSuccess { newlyCreatedProduct = it }
                .onFailure { formError = it.message ?: "Failed to register" }
            }
          }
        ) {
          Text("Proceed Anyway", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
      },
      dismissButton = {
        TextButton(onClick = { duplicateWarningProduct = null }) {
          Text("Review Record", color = TextLavenderMuted)
        }
      }
    )
  }

  if (newlyCreatedProduct != null) {
    val created = newlyCreatedProduct!!
    AlertDialog(
      containerColor = MidnightSurface,
      titleContentColor = TextWhite,
      textContentColor = TextWhiteSoft,
      onDismissRequest = {},
      icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = UpirnSuccess, modifier = Modifier.size(36.dp)) },
      title = {
        Text(
          text = "Product Registered!",
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = TextWhite
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Asset: ${created.details.name} (${created.details.brand})",
            fontSize = 13.sp,
            color = TextWhite,
            fontWeight = FontWeight.Medium
          )
          Box(
            modifier = Modifier
              .border(1.dp, NeonPurple.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
              .background(NeonPurpleTint, RoundedCornerShape(14.dp))
              .padding(12.dp)
          ) {
            Column {
              Text(
                text = "UPIRN RECORD ID",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = NeonPurpleBright
              )
              Text(
                text = created.identity.productUid,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = TextWhite
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Internal UPIRN cloud registration reference (not a manufacturer serial).",
                fontSize = 10.sp,
                color = TextWhiteSoft,
                lineHeight = 14.sp
              )
            }
          }
        }
      },
      confirmButton = {
        NeonGlowButton(
          onClick = {
            val prod = newlyCreatedProduct!!
            newlyCreatedProduct = null
            onProductRegistered(prod)
          }
        ) {
          Text("View Product", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
      },
      dismissButton = {
        NeonOutlinedButton(
          onClick = {
            newlyCreatedProduct = null
            productName = ""
            brand = ""
            model = ""
            description = ""
            identifierValue = ""
            purchasePriceText = ""
            warrantyExpiryDate = ""
            attachedDocuments.clear()
            declarationAccepted = false
          }
        ) {
          Text("Add Another", color = TextWhite, fontSize = 12.sp)
        }
      }
    )
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MidnightBlack)
      .padding(16.dp)
      .testTag("add_product_screen"),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Register Physical Product",
            fontSize = 21.sp,
            fontWeight = FontWeight.Black,
            color = TextWhite
          )
          Text(
            text = "Store your product identity and warranty securely in Firestore.",
            fontSize = 12.sp,
            color = TextLavenderMuted
          )
        }
        IconButton(onClick = onCancel) {
          Icon(Icons.Default.Close, contentDescription = "Cancel", tint = TextWhiteSoft)
        }
      }
    }

    // SECTION 1: PRODUCT INFORMATION
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "SECTION 1 • PRODUCT INFORMATION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NeonPurpleBright,
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(12.dp))

          OutlinedTextField(
            value = productName,
            onValueChange = { productName = it },
            label = { Text("Product Name *") },
            placeholder = { Text("e.g., iPhone 15 Pro, Inspiron 15") },
            shape = RoundedCornerShape(14.dp),
            colors = tfColors,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("product_name_input"),
            singleLine = true
          )

          Spacer(modifier = Modifier.height(10.dp))

          ExposedDropdownMenuBox(
            expanded = categoryMenuExpanded,
            onExpandedChange = { categoryMenuExpanded = !categoryMenuExpanded },
            modifier = Modifier.fillMaxWidth()
          ) {
            OutlinedTextField(
              value = selectedCategory.displayName,
              onValueChange = {},
              readOnly = true,
              label = { Text("Product Category *") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded) },
              modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
                .testTag("product_category_dropdown")
            )
            ExposedDropdownMenu(
              expanded = categoryMenuExpanded,
              onDismissRequest = { categoryMenuExpanded = false },
              modifier = Modifier.background(MidnightSurfaceElevated)
            ) {
              ProductCategory.values().forEach { cat ->
                DropdownMenuItem(
                  text = { Text(cat.displayName, color = TextWhite) },
                  onClick = {
                    selectedCategory = cat
                    categoryMenuExpanded = false
                  }
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = brand,
              onValueChange = { brand = it },
              label = { Text("Brand *") },
              placeholder = { Text("Apple, Dell...") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              modifier = Modifier
                .weight(1f)
                .testTag("brand_input"),
              singleLine = true
            )

            OutlinedTextField(
              value = model,
              onValueChange = { model = it },
              label = { Text("Model / Variant") },
              placeholder = { Text("256GB, A2848") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              modifier = Modifier
                .weight(1f)
                .testTag("model_input"),
              singleLine = true
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Product Description (Optional)") },
            placeholder = { Text("Hardware specs, color, condition notes...") },
            shape = RoundedCornerShape(14.dp),
            colors = tfColors,
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 3
          )
        }
      }
    }

    // SECTION 2: PRODUCT IDENTIFICATION & SCANNING
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "SECTION 2 • PRODUCT IDENTIFICATION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NeonPurpleBright,
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Enter existing serial number or scan barcode/QR code.",
            fontSize = 11.sp,
            color = TextWhiteSoft
          )
          Spacer(modifier = Modifier.height(12.dp))

          ExposedDropdownMenuBox(
            expanded = identifierMenuExpanded,
            onExpandedChange = { identifierMenuExpanded = !identifierMenuExpanded },
            modifier = Modifier.fillMaxWidth()
          ) {
            OutlinedTextField(
              value = selectedIdentifierType.displayName,
              onValueChange = {},
              readOnly = true,
              label = { Text("Identifier Type") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = identifierMenuExpanded) },
              modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
            )
            ExposedDropdownMenu(
              expanded = identifierMenuExpanded,
              onDismissRequest = { identifierMenuExpanded = false },
              modifier = Modifier.background(MidnightSurfaceElevated)
            ) {
              IdentifierType.values().forEach { idType ->
                DropdownMenuItem(
                  text = { Text(idType.displayName, color = TextWhite) },
                  onClick = {
                    selectedIdentifierType = idType
                    identifierMenuExpanded = false
                  }
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = identifierValue,
              onValueChange = { identifierValue = it },
              label = { Text("Serial # / Identifier") },
              placeholder = { Text("e.g., SN-1982-XYZ") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              modifier = Modifier
                .weight(1f)
                .testTag("serial_number_input"),
              singleLine = true
            )

            NeonGlowButton(
              onClick = { showScannerDialog = true },
              modifier = Modifier.testTag("open_scanner_button")
            ) {
              Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Scan", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MidnightBorder, RoundedCornerShape(12.dp))
              .background(MidnightSurfaceElevated, RoundedCornerShape(12.dp))
              .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Never fabricate a manufacturer serial. Optional if not applicable.",
              fontSize = 11.sp,
              color = TextWhiteSoft
            )
          }
        }
      }
    }

    // SECTION 3: PURCHASE & WARRANTY INFORMATION
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "SECTION 3 • PURCHASE & WARRANTY DATES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NeonPurpleBright,
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = purchaseDate,
              onValueChange = { purchaseDate = it },
              label = { Text("Purchase Date *") },
              placeholder = { Text("YYYY-MM-DD") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              modifier = Modifier
                .weight(1f)
                .testTag("purchase_date_input"),
              singleLine = true
            )

            OutlinedTextField(
              value = purchasePriceText,
              onValueChange = { purchasePriceText = it },
              label = { Text("Price ($)") },
              placeholder = { Text("0.00") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              modifier = Modifier
                .weight(1f)
                .testTag("purchase_price_input"),
              singleLine = true
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = warrantyExpiryDate,
              onValueChange = { warrantyExpiryDate = it },
              label = { Text("Warranty Expiry") },
              placeholder = { Text("YYYY-MM-DD") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              modifier = Modifier
                .weight(1f)
                .testTag("warranty_expiry_input"),
              singleLine = true
            )

            OutlinedTextField(
              value = warrantyProvider,
              onValueChange = { warrantyProvider = it },
              label = { Text("Provider") },
              placeholder = { Text("e.g., AppleCare") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              modifier = Modifier.weight(1f),
              singleLine = true
            )
          }
        }
      }
    }

    // SECTION 4: DOCUMENT UPLOADS
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "SECTION 4 • DOCUMENT UPLOADS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NeonPurpleBright,
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Attach Purchase Invoice, Receipt, or Warranty Certificate.",
            fontSize = 11.sp,
            color = TextWhiteSoft
          )
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            NeonOutlinedButton(
              onClick = {
                attachedDocuments.add(
                  DocumentReference(
                    id = UUID.randomUUID().toString(),
                    name = "Invoice_${productName.ifBlank { "Product" }}.pdf",
                    type = DocumentType.INVOICE,
                    uploadDate = "2026-12-08",
                    sizeBytes = 280000L
                  )
                )
              },
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Default.UploadFile, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("+ Invoice", fontSize = 11.sp, color = TextWhite, fontWeight = FontWeight.SemiBold)
            }

            NeonOutlinedButton(
              onClick = {
                attachedDocuments.add(
                  DocumentReference(
                    id = UUID.randomUUID().toString(),
                    name = "Warranty_Certificate.pdf",
                    type = DocumentType.WARRANTY_CERTIFICATE,
                    uploadDate = "2026-12-08",
                    sizeBytes = 190000L
                  )
                )
              },
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Default.Shield, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("+ Warranty", fontSize = 11.sp, color = TextWhite, fontWeight = FontWeight.SemiBold)
            }
          }

          if (attachedDocuments.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            attachedDocuments.forEach { doc ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp)
                  .border(1.dp, MidnightBorder, RoundedCornerShape(12.dp))
                  .background(MidnightSurfaceElevated, RoundedCornerShape(12.dp))
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Description, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(doc.name, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextWhite)
                    Text("${doc.type.displayName} • ${doc.sizeBytes / 1024} KB", fontSize = 10.sp, color = TextLavenderMuted)
                  }
                }
                IconButton(
                  onClick = { attachedDocuments.remove(doc) },
                  modifier = Modifier.size(28.dp)
                ) {
                  Icon(Icons.Default.Close, contentDescription = "Remove", tint = UpirnError, modifier = Modifier.size(15.dp))
                }
              }
            }
          }
        }
      }
    }

    // SECTION 5: DECLARATION & SUBMISSION
    item {
      MidnightGlowCard(hasStrongGlow = true, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "SECTION 5 • OWNER DECLARATION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NeonPurpleBright,
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Checkbox(
              checked = declarationAccepted,
              onCheckedChange = { declarationAccepted = it },
              colors = CheckboxDefaults.colors(
                checkedColor = NeonPurple,
                uncheckedColor = TextLavenderMuted,
                checkmarkColor = Color.White
              ),
              modifier = Modifier.testTag("declaration_checkbox")
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "I confirm that the information submitted above is accurate.",
              fontSize = 12.sp,
              color = TextWhite,
              lineHeight = 16.sp
            )
          }

          if (formError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = formError ?: "",
              color = UpirnError,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          NeonGlowButton(
            onClick = {
              if (productName.isBlank()) {
                formError = "Product Name is required."
                return@NeonGlowButton
              }
              if (brand.isBlank()) {
                formError = "Brand is required."
                return@NeonGlowButton
              }
              if (purchaseDate.isBlank()) {
                formError = "Purchase Date is required."
                return@NeonGlowButton
              }
              if (!declarationAccepted) {
                formError = "Please accept the owner declaration to proceed."
                return@NeonGlowButton
              }

              formError = null

              val existing = ProductRepository.checkForDuplicateIdentifier(existingProducts, selectedIdentifierType, identifierValue)
              if (existing != null) {
                duplicateWarningProduct = existing
                return@NeonGlowButton
              }

              scope.launch {
                isSubmitting = true
                val result = onRegisterProduct(
                  productName,
                  selectedCategory,
                  brand,
                  model,
                  description,
                  selectedIdentifierType,
                  identifierValue,
                  purchaseDate,
                  purchasePriceText.toDoubleOrNull(),
                  warrantyExpiryDate.takeIf { it.isNotBlank() },
                  warrantyProvider,
                  attachedDocuments.toList()
                )
                isSubmitting = false
                result.onSuccess {
                  newlyCreatedProduct = it
                }.onFailure {
                  formError = it.message ?: "Failed to register product"
                }
              }
            },
            enabled = !isSubmitting,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("submit_product_button")
          ) {
            if (isSubmitting) {
              CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Saving to Cloud Vault...", color = Color.White, fontWeight = FontWeight.Bold)
            } else {
              Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Complete Registration", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
