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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MidnightGlowCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.midnightTextFieldColors
import com.example.ui.components.neonBackglow
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.NeonVioletGlow
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft
import com.example.ui.theme.UpirnError
import kotlinx.coroutines.launch

@Composable
fun CreateProfileScreen(
  initialName: String,
  initialEmail: String,
  onCreateProfile: suspend (
    displayName: String,
    username: String,
    email: String,
    phone: String?,
    bio: String?,
    locationCity: String?
  ) -> Result<Unit>,
  onSignOut: () -> Unit
) {
  val scope = rememberCoroutineScope()
  val defaultHandle = remember(initialEmail, initialName) {
    val base = initialEmail.substringBefore("@")
      .ifBlank { initialName.lowercase().replace(" ", "_") }
      .replace(Regex("[^a-zA-Z0-9_]"), "")
    if (base.length >= 3) base.take(24) else "${base}_owner"
  }

  var displayName by remember { mutableStateOf(initialName.ifBlank { "UPIRN Owner" }) }
  var username by remember { mutableStateOf(defaultHandle) }
  var phone by remember { mutableStateOf("") }
  var locationCity by remember { mutableStateOf("") }
  var bio by remember { mutableStateOf("") }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var isSaving by remember { mutableStateOf(false) }

  val tfColors = midnightTextFieldColors()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.radialGradient(
          colors = listOf(NeonVioletGlow.copy(alpha = 0.2f), MidnightBlack, MidnightBlack),
          radius = 1000f
        )
      )
      .safeDrawingPadding()
      .padding(20.dp)
      .testTag("create_profile_screen"),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 520.dp)
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .neonBackglow(glowColor = NeonPurple, cornerRadius = 50.dp, alpha = 0.6f, spread = 16.dp)
          .clip(CircleShape)
          .background(Brush.linearGradient(listOf(NeonVioletGlow, NeonPurple)))
          .border(1.5.dp, NeonPurpleBright, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "Create Your UPIRN Profile",
        fontSize = 24.sp,
        fontWeight = FontWeight.Black,
        color = TextWhite
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Signed in as $initialEmail",
        fontSize = 12.sp,
        color = NeonPurpleBright,
        fontWeight = FontWeight.Medium
      )
      Spacer(modifier = Modifier.height(18.dp))

      MidnightGlowCard(
        hasStrongGlow = true,
        cornerRadius = 24.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Full Name *") },
            shape = RoundedCornerShape(14.dp),
            colors = tfColors,
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("create_profile_name_input")
          )

          OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username / Handle *") },
            placeholder = { Text("e.g., alex_chen") },
            shape = RoundedCornerShape(14.dp),
            colors = tfColors,
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("create_profile_username_input")
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            OutlinedTextField(
              value = phone,
              onValueChange = { phone = it },
              label = { Text("Recovery Phone") },
              placeholder = { Text("+1 555...") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
              value = locationCity,
              onValueChange = { locationCity = it },
              label = { Text("City / Region") },
              placeholder = { Text("San Francisco") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
          }

          OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            label = { Text("Owner Bio / Recovery Note") },
            placeholder = { Text("Optional details for your verified vault...") },
            shape = RoundedCornerShape(14.dp),
            colors = tfColors,
            minLines = 2,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
          )

          Text(
            text = "Your profile is stored securely in Cloud Firestore and visible only to your authenticated account.",
            fontSize = 11.sp,
            color = TextLavenderMuted,
            lineHeight = 15.sp
          )

          if (errorMessage != null) {
            Text(errorMessage ?: "", color = UpirnError, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
          }

          Spacer(modifier = Modifier.height(4.dp))

          NeonGlowButton(
            onClick = {
              if (displayName.trim().length < 2) {
                errorMessage = "Please enter a name (at least 2 characters)."
                return@NeonGlowButton
              }
              if (username.trim().length < 3) {
                errorMessage = "Username must be at least 3 characters."
                return@NeonGlowButton
              }
              errorMessage = null
              scope.launch {
                isSaving = true
                val res = onCreateProfile(
                  displayName,
                  username,
                  initialEmail,
                  phone.takeIf { it.isNotBlank() },
                  bio.takeIf { it.isNotBlank() },
                  locationCity.takeIf { it.isNotBlank() }
                )
                isSaving = false
                res.onFailure { err ->
                  errorMessage = err.localizedMessage ?: "Failed to create profile."
                }
              }
            },
            enabled = !isSaving,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("create_profile_submit_button")
          ) {
            if (isSaving) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Creating Cloud Profile...", color = Color.White, fontWeight = FontWeight.Bold)
            } else {
              Text("Create Profile & Enter Vault", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
          }

          NeonOutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Default.Logout, contentDescription = null, tint = TextWhiteSoft, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Switch Google Account", color = TextWhiteSoft, fontSize = 12.sp, fontWeight = FontWeight.Medium)
          }
        }
      }
    }
  }
}
