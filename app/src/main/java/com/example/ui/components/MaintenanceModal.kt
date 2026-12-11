package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.MaintenanceRecord
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft
import com.example.ui.theme.UpirnError
import com.example.ui.theme.UpirnWarning
import com.example.ui.theme.UpirnWarningBg
import java.util.UUID

@Composable
fun MaintenanceModal(
  productId: String,
  existingRecord: MaintenanceRecord? = null,
  onDismiss: () -> Unit,
  onSave: (MaintenanceRecord) -> Unit
) {
  var title by remember { mutableStateOf(existingRecord?.title ?: "") }
  var description by remember { mutableStateOf(existingRecord?.description ?: "") }
  var date by remember { mutableStateOf(existingRecord?.date ?: "2026-12-08") }
  var provider by remember { mutableStateOf(existingRecord?.serviceProvider ?: "") }
  var costText by remember { mutableStateOf(existingRecord?.cost?.toString() ?: "") }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  val tfColors = midnightTextFieldColors()

  Dialog(onDismissRequest = onDismiss) {
    MidnightGlowCard(
      hasStrongGlow = true,
      cornerRadius = 24.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
        .testTag("maintenance_record_dialog")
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
            Icon(Icons.Default.Build, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (existingRecord == null) "Log Maintenance / Repair" else "Edit Maintenance Record",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = TextWhite
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextWhiteSoft)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, UpirnWarning.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .background(UpirnWarningBg, RoundedCornerShape(12.dp))
            .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Default.Info, contentDescription = null, tint = UpirnWarning, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "User-entered record. Saved to your cloud product timeline.",
            fontSize = 11.sp,
            color = TextWhite
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Service Title *") },
          placeholder = { Text("e.g., Battery Replacement") },
          shape = RoundedCornerShape(14.dp),
          colors = tfColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("maintenance_title_input"),
          singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = provider,
          onValueChange = { provider = it },
          label = { Text("Service Provider / Technician") },
          placeholder = { Text("e.g., Official Service Center") },
          shape = RoundedCornerShape(14.dp),
          colors = tfColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("maintenance_provider_input"),
          singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Date *") },
            shape = RoundedCornerShape(14.dp),
            colors = tfColors,
            modifier = Modifier
              .weight(1f)
              .testTag("maintenance_date_input"),
            singleLine = true
          )

          OutlinedTextField(
            value = costText,
            onValueChange = { costText = it },
            label = { Text("Cost ($)") },
            placeholder = { Text("0.00") },
            shape = RoundedCornerShape(14.dp),
            colors = tfColors,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
              .weight(1f)
              .testTag("maintenance_cost_input"),
            singleLine = true
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Description & Notes") },
          placeholder = { Text("Details of parts replaced...") },
          shape = RoundedCornerShape(14.dp),
          colors = tfColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("maintenance_desc_input"),
          minLines = 2,
          maxLines = 4
        )

        if (errorMessage != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(errorMessage ?: "", color = UpirnError, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        NeonGlowButton(
          onClick = {
            if (title.isBlank() || date.isBlank()) {
              errorMessage = "Please specify a service title and date."
              return@NeonGlowButton
            }
            val costVal = costText.toDoubleOrNull()
            val record = MaintenanceRecord(
              id = existingRecord?.id ?: UUID.randomUUID().toString(),
              productId = productId,
              title = title.trim(),
              description = description.trim(),
              date = date.trim(),
              serviceProvider = provider.trim(),
              cost = costVal,
              isUserEntered = true
            )
            onSave(record)
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("save_maintenance_button")
        ) {
          Text("Save Record to Timeline", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
      }
    }
  }
}
