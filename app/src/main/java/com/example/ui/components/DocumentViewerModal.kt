package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.DocumentReference
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightInputBg
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft

@Composable
fun DocumentViewerModal(
  document: DocumentReference,
  onDismiss: () -> Unit
) {
  var isDownloaded by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    MidnightGlowCard(
      hasStrongGlow = true,
      cornerRadius = 24.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
        .testTag("document_viewer_dialog")
    ) {
      Column(
        modifier = Modifier.padding(20.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Description,
              contentDescription = null,
              tint = NeonPurpleBright,
              modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = document.type.displayName,
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              color = TextWhite
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextWhiteSoft)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightInputBg)
            .border(1.dp, MidnightBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              imageVector = Icons.Default.Description,
              contentDescription = null,
              tint = NeonPurple,
              modifier = Modifier.size(46.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = document.name,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              color = TextWhite
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = TextLavenderMuted,
                modifier = Modifier.size(12.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Encrypted in UPIRN Vault",
                fontSize = 11.sp,
                color = TextLavenderMuted
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(MidnightSurfaceElevated, RoundedCornerShape(14.dp))
            .border(1.dp, MidnightBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("File Type", fontSize = 12.sp, color = TextLavenderMuted)
            Text("PDF Document", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextWhite)
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Size", fontSize = 12.sp, color = TextLavenderMuted)
            Text("${document.sizeBytes / 1024} KB", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextWhite)
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Registration Date", fontSize = 12.sp, color = TextLavenderMuted)
            Text(document.uploadDate, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextWhite)
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Access Level", fontSize = 12.sp, color = TextLavenderMuted)
            Text("Private (Owner Only)", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = NeonPurpleBright)
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        NeonGlowButton(
          onClick = { isDownloaded = true },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("download_document_button")
        ) {
          Icon(
            imageVector = if (isDownloaded) Icons.Default.VerifiedUser else Icons.Default.Download,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isDownloaded) "Document Downloaded" else "Download Secure Copy",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
          )
        }
      }
    }
  }
}
