package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProductRepository
import com.example.model.DocumentReference
import com.example.model.MaintenanceRecord
import com.example.model.Product
import com.example.ui.components.DocumentViewerModal
import com.example.ui.components.MaintenanceModal
import com.example.ui.components.MidnightGlowCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.VerificationBadge
import com.example.ui.components.WarrantyBadge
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
import com.example.ui.theme.UpirnErrorBg
import com.example.ui.theme.UpirnSuccess
import com.example.ui.theme.UpirnWarning
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(
  product: Product,
  onBack: () -> Unit,
  onNavigateToAiCopilot: (productId: String) -> Unit,
  onToggleRecovery: suspend (productId: String, isLost: Boolean) -> Result<Unit>,
  onAddMaintenance: suspend (product: Product, record: MaintenanceRecord) -> Result<Unit>,
  onDeleteMaintenance: suspend (product: Product, recordId: String) -> Result<Unit>,
  onDeleteProduct: (String) -> Unit
) {
  val scope = rememberCoroutineScope()

  var activeDocumentModal by remember { mutableStateOf<DocumentReference?>(null) }
  var showMaintenanceModal by remember { mutableStateOf(false) }
  var editingMaintenanceRecord by remember { mutableStateOf<MaintenanceRecord?>(null) }
  var showDeleteConfirmDialog by remember { mutableStateOf(false) }

  val daysRemaining = ProductRepository.calculateDaysRemaining(product.warranty.expiryDate)

  if (activeDocumentModal != null) {
    DocumentViewerModal(
      document = activeDocumentModal!!,
      onDismiss = { activeDocumentModal = null }
    )
  }

  if (showMaintenanceModal) {
    MaintenanceModal(
      productId = product.id,
      existingRecord = editingMaintenanceRecord,
      onDismiss = {
        showMaintenanceModal = false
        editingMaintenanceRecord = null
      },
      onSave = { record ->
        scope.launch {
          onAddMaintenance(product, record)
          showMaintenanceModal = false
          editingMaintenanceRecord = null
        }
      }
    )
  }

  if (showDeleteConfirmDialog) {
    AlertDialog(
      containerColor = MidnightSurface,
      titleContentColor = TextWhite,
      textContentColor = TextWhiteSoft,
      onDismissRequest = { showDeleteConfirmDialog = false },
      icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = UpirnError) },
      title = { Text("Delete Asset Record", fontWeight = FontWeight.Bold) },
      text = {
        Text("Are you sure you want to delete '${product.details.name}' from your cloud vault?")
      },
      confirmButton = {
        NeonGlowButton(
          glowColor = UpirnError,
          onClick = {
            showDeleteConfirmDialog = false
            onDeleteProduct(product.id)
          }
        ) {
          Text("Confirm Delete", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirmDialog = false }) {
          Text("Cancel", color = TextLavenderMuted)
        }
      }
    )
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MidnightBlack)
      .padding(16.dp)
      .testTag("product_detail_screen"),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("back_button")
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
          }
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Product Details",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = TextWhite
          )
        }

        NeonGlowButton(
          onClick = { onNavigateToAiCopilot(product.id) },
          modifier = Modifier.testTag("ask_copilot_button")
        ) {
          Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("AI Co-pilot", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
      }
    }

    // SECTION A: PRODUCT INFORMATION & IDENTITY
    item {
      MidnightGlowCard(hasStrongGlow = true, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = product.details.name,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                color = TextWhite
              )
              Text(
                text = "${product.details.brand} • ${product.details.model.ifBlank { product.details.category.displayName }}",
                fontSize = 13.sp,
                color = TextLavenderMuted
              )
            }
            WarrantyBadge(status = product.warranty.status)
          }

          Spacer(modifier = Modifier.height(14.dp))

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(NeonPurpleTint, RoundedCornerShape(16.dp))
              .border(1.dp, NeonPurpleBright.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
              .padding(14.dp)
          ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "UPIRN RECORD ID",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Black,
                  color = NeonPurpleBright,
                  letterSpacing = 0.6.sp
                )
                VerificationBadge(status = product.verificationStatus)
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = product.identity.productUid,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = TextWhite
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Internal UPIRN registration reference (not a manufacturer-issued serial).",
                fontSize = 11.sp,
                color = TextWhiteSoft,
                lineHeight = 15.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "${product.identity.identifierType.displayName}:",
              fontSize = 12.sp,
              color = TextLavenderMuted
            )
            Text(
              text = product.identity.identifierValue.ifBlank { "Not provided" },
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = TextWhite
            )
          }

          if (product.details.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = product.details.description,
              fontSize = 12.sp,
              color = TextWhiteSoft,
              lineHeight = 17.sp
            )
          }
        }
      }
    }

    // SECTION B: PURCHASE & WARRANTY BREAKDOWN
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "WARRANTY & PURCHASE DETAILS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NeonPurpleBright,
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text("Purchase Date", fontSize = 11.sp, color = TextLavenderMuted)
              Text(product.purchase.purchaseDate, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            }
            Column(horizontalAlignment = Alignment.End) {
              Text("Retailer / Source", fontSize = 11.sp, color = TextLavenderMuted)
              Text(product.purchase.retailer.ifBlank { "User Registered" }, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text("Warranty Expiry Date", fontSize = 11.sp, color = TextLavenderMuted)
              Text(product.warranty.expiryDate ?: "Not Provided", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            }
            Column(horizontalAlignment = Alignment.End) {
              Text("Coverage Duration", fontSize = 11.sp, color = TextLavenderMuted)
              Text(
                text = when {
                  daysRemaining == null -> "Not Specified"
                  daysRemaining < 0 -> "Expired (${-daysRemaining}d ago)"
                  else -> "$daysRemaining days remaining"
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = when {
                  daysRemaining == null -> TextWhiteSoft
                  daysRemaining < 0 -> UpirnError
                  daysRemaining <= 30 -> UpirnWarning
                  else -> UpirnSuccess
                }
              )
            }
          }

          if (product.details.purchasePrice != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Declared Value", fontSize = 11.sp, color = TextLavenderMuted)
              Text("$${product.details.purchasePrice} ${product.details.currency}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            }
          }
        }
      }
    }

    // SECTION C: DOCUMENTS VAULT
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "DOCUMENTS & PROOF OF PURCHASE",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = NeonPurpleBright,
              letterSpacing = 0.6.sp
            )
            Icon(Icons.Default.Lock, contentDescription = "Private", tint = TextLavenderMuted, modifier = Modifier.size(14.dp))
          }
          Spacer(modifier = Modifier.height(10.dp))

          if (product.documents.isEmpty()) {
            Text(
              text = "No invoices or warranty certificates attached.",
              fontSize = 12.sp,
              color = TextWhiteSoft
            )
          } else {
            product.documents.forEach { doc ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp)
                  .border(1.dp, MidnightBorder, RoundedCornerShape(14.dp))
                  .background(MidnightSurfaceElevated, RoundedCornerShape(14.dp))
                  .clickable { activeDocumentModal = doc }
                  .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Description, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(doc.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    Text("${doc.type.displayName} • ${doc.sizeBytes / 1024} KB", fontSize = 10.sp, color = TextLavenderMuted)
                  }
                }
                Icon(Icons.Default.Visibility, contentDescription = "Preview", tint = NeonPurpleBright, modifier = Modifier.size(16.dp))
              }
            }
          }
        }
      }
    }

    // SECTION D: REPAIR & MAINTENANCE TIMELINE
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "REPAIR & MAINTENANCE TIMELINE",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = NeonPurpleBright,
              letterSpacing = 0.6.sp
            )
            NeonGlowButton(
              onClick = {
                editingMaintenanceRecord = null
                showMaintenanceModal = true
              },
              modifier = Modifier.testTag("add_maintenance_record_button")
            ) {
              Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Log", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          if (product.maintenanceHistory.isEmpty()) {
            Text(
              text = "No repair or service history logged yet.",
              fontSize = 12.sp,
              color = TextWhiteSoft
            )
          } else {
            product.maintenanceHistory.forEach { record ->
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 6.dp)
                  .border(1.dp, MidnightBorder, RoundedCornerShape(14.dp))
                  .background(MidnightSurfaceElevated, RoundedCornerShape(14.dp))
                  .padding(12.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(record.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                  IconButton(
                    onClick = {
                      scope.launch {
                        onDeleteMaintenance(product, record.id)
                      }
                    },
                    modifier = Modifier.size(28.dp)
                  ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = UpirnError, modifier = Modifier.size(15.dp))
                  }
                }

                Text(
                  text = "${record.date} • By: ${record.serviceProvider.ifBlank { "User Log" }}",
                  fontSize = 11.sp,
                  color = TextLavenderMuted
                )

                if (record.description.isNotBlank()) {
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(record.description, fontSize = 12.sp, color = TextWhiteSoft)
                }

                if (record.cost != null && record.cost > 0) {
                  Spacer(modifier = Modifier.height(4.dp))
                  Text("Cost: $${record.cost}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = NeonPurpleBright)
                }
              }
            }
          }
        }
      }
    }

    // SECTION E: RECOVERY & PROTECTION STATUS
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "RECOVERY & ASSET PROTECTION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NeonPurpleBright,
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (product.recovery.isLost) "Active Search / Lost Mode" else "Protected Status",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (product.recovery.isLost) UpirnError else UpirnSuccess
              )
              Text(
                text = if (product.recovery.isLost) "Alert active in UPIRN recovery network." else "Asset identity ready for recovery assistance.",
                fontSize = 11.sp,
                color = TextWhiteSoft
              )
            }
            Switch(
              checked = product.recovery.isLost,
              onCheckedChange = { isLost ->
                scope.launch {
                  onToggleRecovery(product.id, isLost)
                }
              },
              colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = UpirnError,
                uncheckedThumbColor = TextLavenderMuted,
                uncheckedTrackColor = MidnightSurfaceElevated
              ),
              modifier = Modifier.testTag("recovery_lost_switch")
            )
          }
        }
      }
    }

    item {
      NeonOutlinedButton(
        onClick = { showDeleteConfirmDialog = true },
        borderColor = UpirnError,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("delete_product_button")
      ) {
        Icon(Icons.Default.Delete, contentDescription = null, tint = UpirnError, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Delete This Product Record", color = UpirnError, fontWeight = FontWeight.Bold, fontSize = 13.sp)
      }
    }

    item {
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
