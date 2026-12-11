package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PrivacyPreferences
import com.example.model.PrivacyRequest
import com.example.model.PrivacyRequestType
import com.example.model.UserProfile
import com.example.ui.components.MidnightGlowCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.midnightTextFieldColors
import com.example.ui.components.neonBackglow
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.NeonPurpleTint
import com.example.ui.theme.NeonVioletGlow
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft
import com.example.ui.theme.UpirnError
import com.example.ui.theme.UpirnSuccess
import com.example.ui.theme.UpirnSuccessBg
import com.example.ui.theme.UpirnWarning
import com.example.ui.theme.UpirnWarningBg
import kotlinx.coroutines.launch

@Composable
fun PrivacySettingsScreen(
  userProfile: UserProfile,
  preferences: PrivacyPreferences,
  privacyRequests: List<PrivacyRequest>,
  onUpdateProfile: suspend (
    displayName: String,
    username: String,
    phone: String?,
    bio: String?,
    locationCity: String?
  ) -> Result<Unit>,
  onUpdatePreferences: suspend (PrivacyPreferences) -> Result<Unit>,
  onSubmitPrivacyRequest: suspend (PrivacyRequestType, String) -> Result<Unit>,
  onSignOut: () -> Unit
) {
  val scope = rememberCoroutineScope()
  val tfColors = midnightTextFieldColors()

  var showEditProfileModal by remember { mutableStateOf(false) }
  var showDataRequestModal by remember { mutableStateOf<PrivacyRequestType?>(null) }
  var dataRequestDetails by remember { mutableStateOf("") }
  var isSubmittingRequest by remember { mutableStateOf(false) }
  var showToastMessage by remember { mutableStateOf<String?>(null) }
  var errorToastMessage by remember { mutableStateOf<String?>(null) }

  // Edit Profile Modal
  if (showEditProfileModal) {
    var editName by remember(userProfile) { mutableStateOf(userProfile.name) }
    var editUsername by remember(userProfile) { mutableStateOf(userProfile.username) }
    var editPhone by remember(userProfile) { mutableStateOf(userProfile.phone) }
    var editCity by remember(userProfile) { mutableStateOf(userProfile.locationCity) }
    var editBio by remember(userProfile) { mutableStateOf(userProfile.bio) }
    var editError by remember { mutableStateOf<String?>(null) }
    var isSavingProfile by remember { mutableStateOf(false) }

    AlertDialog(
      containerColor = MidnightSurface,
      titleContentColor = TextWhite,
      textContentColor = TextWhiteSoft,
      onDismissRequest = { if (!isSavingProfile) showEditProfileModal = false },
      icon = { Icon(Icons.Default.Edit, contentDescription = null, tint = NeonPurpleBright) },
      title = { Text("Manage Profile", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextWhite) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = editName,
            onValueChange = { editName = it },
            label = { Text("Full Name *") },
            shape = RoundedCornerShape(14.dp),
            colors = tfColors,
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("edit_profile_name_input")
          )
          OutlinedTextField(
            value = editUsername,
            onValueChange = { editUsername = it },
            label = { Text("Username *") },
            shape = RoundedCornerShape(14.dp),
            colors = tfColors,
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("edit_profile_username_input")
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = editPhone,
              onValueChange = { editPhone = it },
              label = { Text("Phone") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
              value = editCity,
              onValueChange = { editCity = it },
              label = { Text("City") },
              shape = RoundedCornerShape(14.dp),
              colors = tfColors,
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
          }
          OutlinedTextField(
            value = editBio,
            onValueChange = { editBio = it },
            label = { Text("Owner Bio / Recovery Note") },
            shape = RoundedCornerShape(14.dp),
            colors = tfColors,
            minLines = 2,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
          )
          if (editError != null) {
            Text(editError ?: "", color = UpirnError, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
          }
        }
      },
      confirmButton = {
        NeonGlowButton(
          onClick = {
            if (editName.trim().length < 2) {
              editError = "Name must be at least 2 characters."
              return@NeonGlowButton
            }
            if (editUsername.trim().length < 3) {
              editError = "Username must be at least 3 characters."
              return@NeonGlowButton
            }
            editError = null
            scope.launch {
              isSavingProfile = true
              val res = onUpdateProfile(
                editName,
                editUsername,
                editPhone.takeIf { it.isNotBlank() },
                editBio.takeIf { it.isNotBlank() },
                editCity.takeIf { it.isNotBlank() }
              )
              isSavingProfile = false
              res.onSuccess {
                showEditProfileModal = false
                showToastMessage = "Cloud profile updated."
                errorToastMessage = null
              }.onFailure { err ->
                editError = err.localizedMessage ?: "Failed to save profile"
              }
            }
          },
          enabled = !isSavingProfile,
          modifier = Modifier.testTag("save_profile_button")
        ) {
          if (isSavingProfile) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(6.dp))
          }
          Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { if (!isSavingProfile) showEditProfileModal = false }
        ) {
          Text("Cancel", color = TextLavenderMuted)
        }
      }
    )
  }

  // Privacy Request Modal
  if (showDataRequestModal != null) {
    val reqType = showDataRequestModal!!
    AlertDialog(
      containerColor = MidnightSurface,
      titleContentColor = TextWhite,
      textContentColor = TextWhiteSoft,
      onDismissRequest = { if (!isSubmittingRequest) showDataRequestModal = null },
      icon = { Icon(Icons.Default.Security, contentDescription = null, tint = NeonPurpleBright) },
      title = { Text(reqType.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextWhite) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(reqType.description, fontSize = 12.sp, color = TextWhiteSoft)
          OutlinedTextField(
            value = dataRequestDetails,
            onValueChange = { dataRequestDetails = it },
            label = { Text("Details / Reason") },
            placeholder = { Text("Specify products or scope...") },
            shape = RoundedCornerShape(14.dp),
            colors = tfColors,
            minLines = 2,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("privacy_request_input")
          )
        }
      },
      confirmButton = {
        NeonGlowButton(
          onClick = {
            if (!isSubmittingRequest) {
              scope.launch {
                isSubmittingRequest = true
                val res = onSubmitPrivacyRequest(reqType, dataRequestDetails)
                isSubmittingRequest = false
                res.onSuccess {
                  showDataRequestModal = null
                  dataRequestDetails = ""
                  showToastMessage = "Request saved to Firestore for review."
                  errorToastMessage = null
                }.onFailure { err ->
                  errorToastMessage = err.localizedMessage ?: "Failed to submit request."
                }
              }
            }
          },
          enabled = !isSubmittingRequest,
          modifier = Modifier.testTag("submit_privacy_request_button")
        ) {
          if (isSubmittingRequest) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(6.dp))
          }
          Text("Submit Request", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
      },
      dismissButton = {
        TextButton(onClick = { if (!isSubmittingRequest) showDataRequestModal = null }) {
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
      .testTag("privacy_settings_screen"),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Column {
        Text(
          text = "Profile & Privacy Vault",
          fontSize = 21.sp,
          fontWeight = FontWeight.Black,
          color = TextWhite
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Manage your cloud profile, multi-user Google session, and data ownership.",
          fontSize = 12.sp,
          color = TextLavenderMuted
        )
      }
    }

    if (showToastMessage != null) {
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, UpirnSuccess.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .background(UpirnSuccessBg, RoundedCornerShape(14.dp))
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Default.CheckCircle, contentDescription = null, tint = UpirnSuccess, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(showToastMessage ?: "", color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }

    if (errorToastMessage != null) {
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, UpirnError.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .background(UpirnError.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
            .padding(12.dp)
        ) {
          Text(errorToastMessage ?: "", color = UpirnError, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }

    // SECTION 1: PROFILE MANAGEMENT
    item {
      MidnightGlowCard(hasStrongGlow = true, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "OWNER PROFILE",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = NeonPurpleBright,
              letterSpacing = 0.6.sp
            )

            NeonOutlinedButton(
              onClick = { showEditProfileModal = true },
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
              modifier = Modifier.testTag("edit_profile_button")
            ) {
              Icon(Icons.Default.Edit, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text("Edit Profile", fontSize = 11.sp, color = TextWhite, fontWeight = FontWeight.Bold)
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          val initials = userProfile.name
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "UP" }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(54.dp)
                .neonBackglow(glowColor = NeonPurple, cornerRadius = 50.dp, alpha = 0.5f, spread = 10.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(NeonVioletGlow, NeonPurple)))
                .border(1.5.dp, NeonPurpleBright, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = initials,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black
              )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(userProfile.name, fontSize = 17.sp, fontWeight = FontWeight.Black, color = TextWhite)
              Text("@${userProfile.username.ifBlank { "owner" }}", fontSize = 12.sp, color = NeonPurpleBright, fontWeight = FontWeight.Bold)
              Text(userProfile.email, fontSize = 12.sp, color = TextWhiteSoft)
            }
          }

          if (userProfile.bio.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MidnightBorder, RoundedCornerShape(12.dp))
                .background(MidnightSurfaceElevated, RoundedCornerShape(12.dp))
                .padding(10.dp)
            ) {
              Text(userProfile.bio, fontSize = 12.sp, color = TextWhiteSoft, lineHeight = 17.sp)
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          if (userProfile.phone.isNotBlank() || userProfile.locationCity.isNotBlank()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              if (userProfile.phone.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Phone, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(userProfile.phone, fontSize = 12.sp, color = TextWhiteSoft)
                }
              }
              if (userProfile.locationCity.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.LocationOn, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(userProfile.locationCity, fontSize = 12.sp, color = TextWhiteSoft)
                }
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Member Since", fontSize = 12.sp, color = TextLavenderMuted)
            Text(userProfile.joinedDate, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
          }

          Spacer(modifier = Modifier.height(4.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Account Status", fontSize = 12.sp, color = TextLavenderMuted)
            Text(userProfile.accountStatus, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UpirnSuccess)
          }
        }
      }
    }

    // SECTION 2: MULTI-USER SESSION & AUTHENTICATION
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "AUTHENTICATION & ACCOUNT SWITCHING",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NeonPurpleBright,
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = UpirnSuccess, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Google Sign-In Active", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Your products and profile are isolated to UID ${userProfile.id.take(8)}…",
                fontSize = 11.sp,
                color = TextWhiteSoft
              )
            }
            Box(
              modifier = Modifier
                .border(1.dp, UpirnSuccess.copy(alpha = 0.45f), RoundedCornerShape(50))
                .background(UpirnSuccessBg, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
              Text("Secured", color = UpirnSuccess, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          NeonOutlinedButton(
            onClick = onSignOut,
            borderColor = NeonPurpleBright,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("sign_out_button")
          ) {
            Icon(Icons.Default.Logout, contentDescription = null, tint = TextWhite, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out / Switch Account", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
          }
        }
      }
    }

    // SECTION 3: PRIVACY & DATA SHARING PREFERENCES
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "DATA SHARING & PRIVACY PREFERENCES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NeonPurpleBright,
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(12.dp))

          PrivacyToggleRow(
            title = "Personalized Recommendations",
            description = "Use registered product brand and model to suggest compatible accessories.",
            checked = preferences.personalizedRecommendations,
            onCheckedChange = { checked ->
              scope.launch {
                onUpdatePreferences(preferences.copy(personalizedRecommendations = checked))
                  .onFailure { errorToastMessage = it.localizedMessage }
              }
            }
          )

          Spacer(modifier = Modifier.height(10.dp))

          PrivacyToggleRow(
            title = "Anonymous Telemetry & Analytics",
            description = "Share anonymized usage data to improve UPIRN discovery performance.",
            checked = preferences.analyticsConsent,
            onCheckedChange = { checked ->
              scope.launch {
                onUpdatePreferences(preferences.copy(analyticsConsent = checked))
                  .onFailure { errorToastMessage = it.localizedMessage }
              }
            }
          )

          Spacer(modifier = Modifier.height(10.dp))

          PrivacyToggleRow(
            title = "Warranty & Maintenance Alerts",
            description = "Receive in-app alerts when warranty expiration or maintenance is due.",
            checked = preferences.marketingConsent,
            onCheckedChange = { checked ->
              scope.launch {
                onUpdatePreferences(preferences.copy(marketingConsent = checked))
                  .onFailure { errorToastMessage = it.localizedMessage }
              }
            }
          )

          Spacer(modifier = Modifier.height(10.dp))

          PrivacyToggleRow(
            title = "Third-Party Recovery Network",
            description = "Allow authorized recovery partners to verify product UID if marked as Lost.",
            checked = preferences.thirdPartySharingConsent,
            onCheckedChange = { checked ->
              scope.launch {
                onUpdatePreferences(preferences.copy(thirdPartySharingConsent = checked))
                  .onFailure { errorToastMessage = it.localizedMessage }
              }
            }
          )
        }
      }
    }

    // SECTION 4: MANAGE YOUR PERSONAL DATA (GDPR / CCPA REQUESTS)
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "MANAGE YOUR PERSONAL DATA",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NeonPurpleBright,
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Submit verified requests regarding your stored cloud data rights.",
            fontSize = 11.sp,
            color = TextWhiteSoft
          )
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            NeonOutlinedButton(
              onClick = { showDataRequestModal = PrivacyRequestType.ACCESS },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier.weight(1f)
            ) {
              Text("Access Data", fontSize = 11.sp, color = TextWhite, fontWeight = FontWeight.SemiBold)
            }
            NeonOutlinedButton(
              onClick = { showDataRequestModal = PrivacyRequestType.EXPORT },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier.weight(1f)
            ) {
              Text("Export Data", fontSize = 11.sp, color = TextWhite, fontWeight = FontWeight.SemiBold)
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            NeonOutlinedButton(
              onClick = { showDataRequestModal = PrivacyRequestType.CORRECTION },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier.weight(1f)
            ) {
              Text("Correction", fontSize = 11.sp, color = TextWhite, fontWeight = FontWeight.SemiBold)
            }
            NeonOutlinedButton(
              onClick = { showDataRequestModal = PrivacyRequestType.DELETION },
              borderColor = UpirnError,
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier.weight(1f)
            ) {
              Text("Delete Data", fontSize = 11.sp, color = UpirnError, fontWeight = FontWeight.Bold)
            }
          }

          if (privacyRequests.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text("Submitted Requests:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            Spacer(modifier = Modifier.height(6.dp))
            privacyRequests.forEach { req ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp)
                  .border(1.dp, MidnightBorder, RoundedCornerShape(12.dp))
                  .background(MidnightSurfaceElevated, RoundedCornerShape(12.dp))
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(req.type.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                  Text("Ref: ${req.id.take(12)} • ${req.submittedAt}", fontSize = 10.sp, color = TextLavenderMuted)
                }
                Box(
                  modifier = Modifier
                    .border(1.dp, UpirnWarning.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .background(UpirnWarningBg, RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                  Text(req.status.label, color = UpirnWarning, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }
    }

    // SECTION 5: PRIVACY CHARTER
    item {
      MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Shield, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "UPIRN Privacy Charter",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = TextWhite
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "• Owner profiles, email addresses, and phone numbers are isolated per user UID in Cloud Firestore.\n" +
                "• All uploaded invoices and warranty certificates are encrypted in transit and gated by strict security rules.\n" +
                "• Records are never sold or exposed to unauthenticated callers.",
            fontSize = 11.sp,
            color = TextWhiteSoft,
            lineHeight = 17.sp
          )
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
private fun PrivacyToggleRow(
  title: String,
  description: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
      Text(description, fontSize = 11.sp, color = TextLavenderMuted, lineHeight = 15.sp)
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = NeonPurple,
        uncheckedThumbColor = TextLavenderMuted,
        uncheckedTrackColor = MidnightSurfaceElevated
      )
    )
  }
}
