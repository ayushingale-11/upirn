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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.ui.auth.GoogleSignInButton
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.components.MidnightGlowCard
import com.example.ui.components.neonBackglow
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.NeonVioletGlow
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft
import com.example.ui.theme.UpirnError
import com.example.ui.theme.UpirnErrorBg

@Composable
fun AuthScreen(
  onAuthSuccess: () -> Unit
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  var authError by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    attemptAutoSignIn(
      context = context,
      credentialManager = credentialManager,
      onAuthSuccess = onAuthSuccess,
      onUnauthenticated = {},
      scope = scope
    )
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.radialGradient(
          colors = listOf(
            NeonVioletGlow.copy(alpha = 0.24f),
            MidnightBlack,
            MidnightBlack
          ),
          radius = 1100f
        )
      )
      .safeDrawingPadding()
      .padding(24.dp)
      .testTag("auth_screen"),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 460.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Glowing Neon Purple Shield Logo
      Box(
        modifier = Modifier
          .size(86.dp)
          .neonBackglow(glowColor = NeonPurple, cornerRadius = 28.dp, alpha = 0.72f, spread = 24.dp)
          .clip(RoundedCornerShape(28.dp))
          .background(Brush.linearGradient(listOf(NeonVioletGlow, NeonPurple)))
          .border(1.5.dp, NeonPurpleBright, RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Shield,
          contentDescription = "UPIRN Shield",
          tint = Color.White,
          modifier = Modifier.size(44.dp)
        )
      }

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = "UPIRN",
        fontSize = 32.sp,
        fontWeight = FontWeight.Black,
        color = TextWhite,
        letterSpacing = 2.sp
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Universal Product Identity & Recovery Network",
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = NeonPurpleBright,
        textAlign = TextAlign.Center
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "Sign in to create your personal vault, register physical assets, track warranties, and manage your cloud profile across devices.",
        fontSize = 13.sp,
        color = TextWhiteSoft,
        textAlign = TextAlign.Center,
        lineHeight = 19.sp
      )

      Spacer(modifier = Modifier.height(26.dp))

      MidnightGlowCard(
        hasStrongGlow = true,
        cornerRadius = 24.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          AuthFeatureRow(
            icon = Icons.Default.CloudSync,
            title = "Multi-User Cloud Sync",
            subtitle = "Each account gets an isolated Firestore vault & profile."
          )
          AuthFeatureRow(
            icon = Icons.Default.VerifiedUser,
            title = "Authoritative Asset IDs",
            subtitle = "Track warranty timelines, receipts & maintenance logs."
          )
          AuthFeatureRow(
            icon = Icons.Default.Lock,
            title = "Zero-Trust PII Isolation",
            subtitle = "Your profile and documents are strictly private to you."
          )

          if (authError != null) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, UpirnError.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .background(UpirnErrorBg, RoundedCornerShape(12.dp))
                .padding(10.dp)
            ) {
              Text(
                text = authError ?: "",
                color = TextWhite,
                fontSize = 12.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          GoogleSignInButton(
            onAuthSuccess = {
              authError = null
              onAuthSuccess()
            },
            onAuthError = { msg ->
              authError = msg
            }
          )
        }
      }
    }
  }
}

@Composable
private fun AuthFeatureRow(
  icon: ImageVector,
  title: String,
  subtitle: String
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(MidnightSurfaceElevated)
        .border(1.dp, MidnightBorder, CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = NeonPurpleBright,
        modifier = Modifier.size(18.dp)
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column {
      Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
      Text(subtitle, fontSize = 11.sp, color = TextLavenderMuted, lineHeight = 15.sp)
    }
  }
}
