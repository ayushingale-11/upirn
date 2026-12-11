package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RecommendationType
import com.example.model.VerificationStatus
import com.example.model.WarrantyStatus
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.NeonPurpleTint
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.UpirnError
import com.example.ui.theme.UpirnErrorBg
import com.example.ui.theme.UpirnInfo
import com.example.ui.theme.UpirnInfoBg
import com.example.ui.theme.UpirnSuccess
import com.example.ui.theme.UpirnSuccessBg
import com.example.ui.theme.UpirnWarning
import com.example.ui.theme.UpirnWarningBg

@Composable
fun WarrantyBadge(
  status: WarrantyStatus,
  modifier: Modifier = Modifier
) {
  val (bgColor, textColor, label) = when (status) {
    WarrantyStatus.ACTIVE -> Triple(UpirnSuccessBg, UpirnSuccess, "Active")
    WarrantyStatus.EXPIRING_SOON -> Triple(UpirnWarningBg, UpirnWarning, "Expiring Soon")
    WarrantyStatus.EXPIRED -> Triple(UpirnErrorBg, UpirnError, "Expired")
    WarrantyStatus.NOT_PROVIDED -> Triple(MidnightSurfaceElevated, TextLavenderMuted, "Not Provided")
    WarrantyStatus.UNVERIFIED -> Triple(UpirnInfoBg, UpirnInfo, "Unverified")
  }

  Row(
    modifier = modifier
      .border(1.dp, textColor.copy(alpha = 0.35f), RoundedCornerShape(50))
      .background(bgColor, RoundedCornerShape(50))
      .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(6.dp)
        .background(textColor, CircleShape)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      color = TextWhite,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold
    )
  }
}

@Composable
fun VerificationBadge(
  status: VerificationStatus,
  modifier: Modifier = Modifier
) {
  val isVerified = status == VerificationStatus.INDEPENDENTLY_VERIFIED
  val bgColor = if (isVerified) NeonPurpleTint else MidnightSurfaceElevated
  val textColor = if (isVerified) NeonPurpleBright else TextLavenderMuted
  val borderColor = if (isVerified) NeonPurpleBright.copy(alpha = 0.45f) else MidnightBorder
  val icon = if (isVerified) Icons.Default.CheckCircle else Icons.Default.Info
  val label = if (isVerified) "Independently Verified" else "User-Provided"

  Row(
    modifier = modifier
      .border(1.dp, borderColor, RoundedCornerShape(50))
      .background(bgColor, RoundedCornerShape(50))
      .padding(horizontal = 9.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = textColor,
      modifier = Modifier.size(12.dp)
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      color = TextWhite,
      fontSize = 10.sp,
      fontWeight = FontWeight.Medium
    )
  }
}

@Composable
fun RecommendationTypeBadge(
  type: RecommendationType,
  modifier: Modifier = Modifier
) {
  val isSponsored = type == RecommendationType.SPONSORED
  val bg = if (isSponsored) UpirnWarningBg else UpirnSuccessBg
  val border = if (isSponsored) UpirnWarning.copy(alpha = 0.45f) else UpirnSuccess.copy(alpha = 0.45f)
  val fg = if (isSponsored) UpirnWarning else UpirnSuccess
  val label = if (isSponsored) "SPONSORED" else "INDEPENDENT RECOMMENDATION"

  Box(
    modifier = modifier
      .border(1.dp, border, RoundedCornerShape(50))
      .background(bg, RoundedCornerShape(50))
      .padding(horizontal = 8.dp, vertical = 3.dp)
  ) {
    Text(
      text = label,
      color = fg,
      fontSize = 9.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 0.5.sp
    )
  }
}

@Composable
fun DemoBadge(
  text: String = "DEMO DATA",
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .border(1.dp, MidnightBorder, RoundedCornerShape(50))
      .background(MidnightSurfaceElevated, RoundedCornerShape(50))
      .padding(horizontal = 8.dp, vertical = 3.dp)
  ) {
    Text(
      text = text,
      color = TextLavenderMuted,
      fontSize = 9.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 0.5.sp
    )
  }
}
