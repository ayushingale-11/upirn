package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.model.IdentifierType
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft
import com.example.ui.theme.UpirnWarning

@Composable
fun ScannerDialog(
  onDismiss: () -> Unit,
  onScanResult: (identifier: String, type: IdentifierType) -> Unit,
  onSwitchToManual: () -> Unit
) {
  val context = LocalContext.current
  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    )
  }
  var torchEnabled by remember { mutableStateOf(false) }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    hasCameraPermission = isGranted
  }

  val infiniteTransition = rememberInfiniteTransition(label = "scanner_laser")
  val laserOffset by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 190f,
    animationSpec = infiniteRepeatable(
      animation = tween(1400, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "laser_y"
  )

  Dialog(onDismissRequest = onDismiss) {
    MidnightGlowCard(
      hasStrongGlow = true,
      cornerRadius = 24.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
        .testTag("scanner_modal")
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.QrCodeScanner,
              contentDescription = "Scanner",
              tint = NeonPurpleBright,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Scan QR / Barcode",
              color = TextWhite,
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_scanner_button")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close",
              tint = TextWhiteSoft
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!hasCameraPermission) {
          Box(
            modifier = Modifier
              .size(230.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(MidnightSurfaceElevated)
              .border(1.dp, MidnightBorder, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(16.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = UpirnWarning,
                modifier = Modifier.size(34.dp)
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Camera Permission Required",
                color = TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Allow camera access to scan barcodes on your product box.",
                color = TextWhiteSoft,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(12.dp))
              NeonGlowButton(
                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier.testTag("request_camera_perm_button")
              ) {
                Text("Grant Camera Access", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
              }
            }
          }
        } else {
          Box(
            modifier = Modifier
              .size(230.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(MidnightBlack)
              .border(2.dp, MidnightBorder, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
          ) {
            Box(
              modifier = Modifier
                .size(190.dp)
                .border(2.dp, NeonPurple, RoundedCornerShape(14.dp))
            )

            Box(
              modifier = Modifier
                .width(180.dp)
                .height(3.dp)
                .offset(y = (laserOffset - 95).dp)
                .background(NeonPurpleBright)
            )

            IconButton(
              onClick = { torchEnabled = !torchEnabled },
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .background(Color(0x66000000), CircleShape)
            ) {
              Icon(
                imageVector = if (torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                contentDescription = "Torch",
                tint = if (torchEnabled) UpirnWarning else Color.White,
                modifier = Modifier.size(18.dp)
              )
            }

            Text(
              text = "Align barcode within frame",
              color = TextLavenderMuted,
              fontSize = 11.sp,
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "Fast Test Options (Tap to Detect):",
          color = TextLavenderMuted,
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(16.dp))
              .background(MidnightSurfaceElevated)
              .border(1.dp, NeonPurple.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
              .clickable {
                onScanResult("SN-2026-X8419", IdentifierType.SERIAL_NUMBER)
              }
              .padding(10.dp)
              .testTag("scan_sample_serial"),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("Serial #", color = NeonPurpleBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              Text("SN-2026-X8419", color = TextWhite, fontSize = 10.sp)
            }
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(16.dp))
              .background(MidnightSurfaceElevated)
              .border(1.dp, NeonPurple.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
              .clickable {
                onScanResult("019594903812", IdentifierType.GTIN_BARCODE)
              }
              .padding(10.dp)
              .testTag("scan_sample_barcode"),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("GTIN Barcode", color = NeonPurpleBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              Text("019594903812", color = TextWhite, fontSize = 10.sp)
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        NeonOutlinedButton(
          onClick = {
            onSwitchToManual()
            onDismiss()
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("switch_to_manual_button")
        ) {
          Text("Switch to Manual Entry", fontSize = 13.sp, color = TextWhite, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}
