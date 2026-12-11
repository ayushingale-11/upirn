package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.UserProfile
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightNavBg
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.NeonVioletGlow
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpirnTopAppBar(
  userProfile: UserProfile,
  notificationCount: Int = 0,
  onSearchClick: () -> Unit = {},
  onNotificationClick: () -> Unit = {},
  onProfileClick: () -> Unit = {}
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    TopAppBar(
      title = {
        Row(
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .neonBackglow(glowColor = NeonPurple, cornerRadius = 12.dp, alpha = 0.5f, spread = 8.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(
                Brush.linearGradient(listOf(NeonVioletGlow, NeonPurple))
              )
              .border(1.dp, NeonPurpleBright.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Shield,
              contentDescription = "UPIRN Logo",
              tint = Color.White,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "UPIRN",
              fontSize = 18.sp,
              fontWeight = FontWeight.Black,
              color = TextWhite,
              letterSpacing = 1.sp
            )
            Text(
              text = "Identity & Recovery Network",
              fontSize = 10.sp,
              fontWeight = FontWeight.Medium,
              color = TextLavenderMuted
            )
          }
        }
      },
      actions = {
        IconButton(
          onClick = onSearchClick,
          modifier = Modifier.testTag("global_search_button")
        ) {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search Products",
            tint = TextWhite
          )
        }

        IconButton(
          onClick = onNotificationClick,
          modifier = Modifier.testTag("notification_button")
        ) {
          BadgedBox(
            badge = {
              if (notificationCount > 0) {
                Badge(
                  containerColor = NeonPurple,
                  contentColor = Color.White
                ) {
                  Text(notificationCount.toString(), fontSize = 9.sp)
                }
              }
            }
          ) {
            Icon(
              imageVector = Icons.Default.Notifications,
              contentDescription = "Notifications",
              tint = TextWhite
            )
          }
        }

        Spacer(modifier = Modifier.width(4.dp))

        val initials = userProfile.name
          .trim()
          .split(" ")
          .filter { it.isNotBlank() }
          .take(2)
          .joinToString("") { it.first().uppercase() }
          .ifBlank { "UP" }

        Box(
          modifier = Modifier
            .padding(end = 12.dp)
            .size(34.dp)
            .neonBackglow(glowColor = NeonPurple, cornerRadius = 50.dp, alpha = 0.45f, spread = 6.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(listOf(MidnightSurfaceElevated, NeonVioletGlow))
            )
            .border(1.dp, NeonPurpleBright, CircleShape)
            .clickable { onProfileClick() }
            .testTag("user_avatar_button"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = initials,
            color = TextWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
          )
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MidnightNavBg
      ),
      modifier = Modifier.fillMaxWidth()
    )
    HorizontalDivider(color = MidnightBorder.copy(alpha = 0.7f), thickness = 1.dp)
  }
}
