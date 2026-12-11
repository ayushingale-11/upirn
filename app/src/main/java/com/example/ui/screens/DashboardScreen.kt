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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProductRepository
import com.example.model.Product
import com.example.model.UserProfile
import com.example.model.WarrantyStatus
import com.example.ui.components.MidnightGlowCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.VerificationBadge
import com.example.ui.components.WarrantyBadge
import com.example.ui.components.neonBackglow
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.NeonPurpleTint
import com.example.ui.theme.NeonVioletGlow
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft
import com.example.ui.theme.UpirnError
import com.example.ui.theme.UpirnErrorBg
import com.example.ui.theme.UpirnSuccess
import com.example.ui.theme.UpirnSuccessBg
import com.example.ui.theme.UpirnWarning
import com.example.ui.theme.UpirnWarningBg
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
  userProfile: UserProfile,
  products: List<Product>,
  onNavigateToAddProduct: () -> Unit,
  onNavigateToMyProducts: () -> Unit,
  onNavigateToAiCopilot: (productId: String?) -> Unit,
  onNavigateToDeals: () -> Unit,
  onSelectProduct: (String) -> Unit,
  onImportSampleProducts: suspend () -> Result<Int>
) {
  val scope = rememberCoroutineScope()
  var isImporting by remember { mutableStateOf(false) }

  val totalProducts = products.size
  val activeWarranties = products.count { it.warranty.status == WarrantyStatus.ACTIVE }
  val expiringSoon = products.count { it.warranty.status == WarrantyStatus.EXPIRING_SOON }
  val recoveryReady = products.count { !it.recovery.isLost }

  val expiryReminders = products
    .filter { it.warranty.expiryDate != null && it.warranty.status != WarrantyStatus.NOT_PROVIDED }
    .sortedBy { ProductRepository.calculateDaysRemaining(it.warranty.expiryDate) ?: Long.MAX_VALUE }

  val recentProducts = products.take(4)

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MidnightBlack)
      .padding(horizontal = 16.dp)
      .testTag("dashboard_screen"),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // 1. Welcome Hero Card with Midnight & Neon Purple Backglow
    item {
      Spacer(modifier = Modifier.height(10.dp))
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .neonBackglow(glowColor = NeonPurple, secondaryGlow = NeonVioletGlow, cornerRadius = 24.dp, alpha = 0.5f, spread = 16.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(
            Brush.linearGradient(
              listOf(Color(0xFF140B29), MidnightSurface, Color(0xFF0A0A14))
            )
          )
          .border(
            width = 1.dp,
            brush = Brush.linearGradient(listOf(NeonPurpleBright.copy(alpha = 0.8f), MidnightBorder)),
            shape = RoundedCornerShape(24.dp)
          )
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .border(1.dp, NeonPurpleBright.copy(alpha = 0.45f), RoundedCornerShape(50))
                .background(NeonPurpleTint, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
              Text(
                text = "CLOUD VAULT ACTIVE",
                color = NeonPurpleBright,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
              )
            }

            Box(
              modifier = Modifier
                .border(1.dp, UpirnSuccess.copy(alpha = 0.4f), RoundedCornerShape(50))
                .background(UpirnSuccessBg, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
              Text(
                text = "@${userProfile.username.ifBlank { "owner" }}",
                color = UpirnSuccess,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "Welcome back, ${userProfile.name}.",
            fontSize = 23.sp,
            fontWeight = FontWeight.Black,
            color = TextWhite
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Your physical assets, warranty countdowns, and recovery network status are synced in real time.",
            fontSize = 13.sp,
            color = TextWhiteSoft,
            lineHeight = 19.sp
          )

          Spacer(modifier = Modifier.height(18.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            NeonGlowButton(
              onClick = onNavigateToAddProduct,
              modifier = Modifier
                .weight(1f)
                .testTag("welcome_add_product_button")
            ) {
              Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Add Asset", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            NeonOutlinedButton(
              onClick = onNavigateToMyProducts,
              modifier = Modifier.weight(1f)
            ) {
              Text("Inventory", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
            }
          }
        }
      }
    }

    // 2. Summary Statistics (4 Cards)
    item {
      Text(
        text = "Portfolio Telemetry",
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = TextWhite
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        StatCard(
          title = "Registered",
          value = totalProducts.toString(),
          subtitle = "Cloud asset IDs",
          icon = Icons.Default.Devices,
          iconTint = NeonPurpleBright,
          modifier = Modifier.weight(1f)
        )
        StatCard(
          title = "Warranties",
          value = activeWarranties.toString(),
          subtitle = "Active coverage",
          icon = Icons.Default.VerifiedUser,
          iconTint = UpirnSuccess,
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        StatCard(
          title = "Expiring Soon",
          value = expiringSoon.toString(),
          subtitle = "Within 30 days",
          icon = Icons.Default.Warning,
          iconTint = UpirnWarning,
          modifier = Modifier.weight(1f)
        )
        StatCard(
          title = "Protected",
          value = recoveryReady.toString(),
          subtitle = "Recovery ready",
          icon = Icons.Default.Security,
          iconTint = NeonMagenta,
          modifier = Modifier.weight(1f)
        )
      }
    }

    // 3. Quick Actions
    item {
      Text(
        text = "Quick Actions",
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = TextWhite
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        QuickActionItem(
          label = "Register",
          icon = Icons.Default.Add,
          color = NeonPurpleBright,
          onClick = onNavigateToAddProduct,
          modifier = Modifier.weight(1f)
        )
        QuickActionItem(
          label = "Products",
          icon = Icons.Default.Inventory2,
          color = Color(0xFF38BDF8),
          onClick = onNavigateToMyProducts,
          modifier = Modifier.weight(1f)
        )
        QuickActionItem(
          label = "Co-pilot",
          icon = Icons.Default.Psychology,
          color = NeonMagenta,
          onClick = { onNavigateToAiCopilot(null) },
          modifier = Modifier.weight(1f)
        )
        QuickActionItem(
          label = "Deals",
          icon = Icons.Default.Bolt,
          color = UpirnWarning,
          onClick = onNavigateToDeals,
          modifier = Modifier.weight(1f)
        )
      }
    }

    // 4. Upcoming Warranty Expiry Reminders
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.NotificationsActive,
            contentDescription = null,
            tint = UpirnWarning,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Warranty & Expiry Reminders",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextWhite
          )
        }
        Text(
          text = "30d window",
          fontSize = 11.sp,
          color = TextLavenderMuted
        )
      }
    }

    if (expiryReminders.isEmpty()) {
      item {
        MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = "No upcoming warranty expiries found.",
            fontSize = 13.sp,
            color = TextWhiteSoft,
            modifier = Modifier.padding(16.dp)
          )
        }
      }
    } else {
      items(expiryReminders.take(3)) { product ->
        val daysLeft = ProductRepository.calculateDaysRemaining(product.warranty.expiryDate)
        MidnightGlowCard(
          onClick = { onSelectProduct(product.id) },
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = product.details.name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = TextWhite
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "${product.warranty.provider} • Expires ${product.warranty.expiryDate ?: "N/A"}",
                fontSize = 12.sp,
                color = TextLavenderMuted
              )
            }

            Box(
              modifier = Modifier
                .border(
                  1.dp,
                  when {
                    daysLeft != null && daysLeft < 0 -> UpirnError.copy(alpha = 0.5f)
                    daysLeft != null && daysLeft <= 30 -> UpirnWarning.copy(alpha = 0.5f)
                    else -> UpirnSuccess.copy(alpha = 0.5f)
                  },
                  RoundedCornerShape(50)
                )
                .background(
                  when {
                    daysLeft != null && daysLeft < 0 -> UpirnErrorBg
                    daysLeft != null && daysLeft <= 30 -> UpirnWarningBg
                    else -> UpirnSuccessBg
                  },
                  RoundedCornerShape(50)
                )
                .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
              Text(
                text = when {
                  daysLeft == null -> "Unknown"
                  daysLeft < 0 -> "Expired"
                  daysLeft == 0L -> "Expires Today"
                  else -> "${daysLeft}d left"
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
              )
            }
          }
        }
      }
    }

    // 5. Recent Products Section
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Recently Registered Assets",
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          color = TextWhite
        )

        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable { onNavigateToMyProducts() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "View All (${products.size})",
            fontSize = 12.sp,
            color = NeonPurpleBright,
            fontWeight = FontWeight.SemiBold
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = NeonPurpleBright,
            modifier = Modifier.size(14.dp)
          )
        }
      }
    }

    if (products.isEmpty()) {
      item {
        MidnightGlowCard(
          hasStrongGlow = true,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              imageVector = Icons.Default.Inventory2,
              contentDescription = null,
              tint = NeonPurpleBright,
              modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "Your Cloud Vault is Empty",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              color = TextWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Register your first physical product or load sample demo assets into your Firestore account.",
              fontSize = 12.sp,
              color = TextWhiteSoft,
              textAlign = TextAlign.Center,
              lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            NeonGlowButton(
              onClick = onNavigateToAddProduct,
              modifier = Modifier.fillMaxWidth()
            ) {
              Text("Register First Product", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            NeonOutlinedButton(
              onClick = {
                if (!isImporting) {
                  scope.launch {
                    isImporting = true
                    onImportSampleProducts()
                    isImporting = false
                  }
                }
              },
              enabled = !isImporting,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("import_sample_assets_button")
            ) {
              if (isImporting) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = NeonPurpleBright, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Importing Demo Assets...", color = TextWhite, fontSize = 12.sp)
              } else {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Load Sample Demo Assets", color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
              }
            }
          }
        }
      }
    } else {
      items(recentProducts) { product ->
        MidnightGlowCard(
          onClick = { onSelectProduct(product.id) },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = product.details.name,
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = TextWhite
                )
                Text(
                  text = "${product.details.brand} • ${product.details.category.displayName}",
                  fontSize = 12.sp,
                  color = TextLavenderMuted
                )
              }
              WarrantyBadge(status = product.warranty.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = product.identity.productUid,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NeonPurpleBright
              )
              VerificationBadge(status = product.verificationStatus)
            }
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}

@Composable
private fun StatCard(
  title: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  iconTint: Color,
  modifier: Modifier = Modifier
) {
  MidnightGlowCard(
    cornerRadius = 18.dp,
    modifier = modifier
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = title,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = TextWhiteSoft
        )
        Box(
          modifier = Modifier
            .size(28.dp)
            .background(iconTint.copy(alpha = 0.18f), CircleShape)
            .border(1.dp, iconTint.copy(alpha = 0.45f), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(14.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = value,
        fontSize = 24.sp,
        fontWeight = FontWeight.Black,
        color = TextWhite
      )

      Text(
        text = subtitle,
        fontSize = 11.sp,
        color = TextLavenderMuted
      )
    }
  }
}

@Composable
private fun QuickActionItem(
  label: String,
  icon: ImageVector,
  color: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  MidnightGlowCard(
    cornerRadius = 18.dp,
    onClick = onClick,
    modifier = modifier
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .background(color.copy(alpha = 0.16f), CircleShape)
          .border(1.dp, color.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = color,
          modifier = Modifier.size(18.dp)
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = label,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextWhite
      )
    }
  }
}
