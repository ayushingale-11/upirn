package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatMessage
import com.example.model.Product
import com.example.ui.components.DemoBadge
import com.example.ui.components.MidnightGlowCard
import com.example.ui.components.NeonGlowButton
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
import com.example.ui.theme.TextSlateMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft
import com.example.ui.theme.UpirnError
import com.example.ui.theme.UpirnErrorBg
import kotlinx.coroutines.launch

@Composable
fun AiCopilotScreen(
  products: List<Product>,
  chatMessagesMap: Map<String, List<ChatMessage>>,
  initialProductId: String? = null,
  onSendMessage: suspend (Product?, String) -> Unit,
  onNavigateToAddProduct: () -> Unit
) {
  val scope = rememberCoroutineScope()
  var selectedProduct by remember(products, initialProductId) {
    mutableStateOf(
      products.find { it.id == initialProductId } ?: products.firstOrNull()
    )
  }
  var productDropdownOpen by remember { mutableStateOf(false) }

  val currentMessages = selectedProduct?.let { chatMessagesMap[it.id] } ?: emptyList()

  var messageInput by remember { mutableStateOf("") }
  var isSending by remember { mutableStateOf(false) }

  val listState = rememberLazyListState()

  LaunchedEffect(currentMessages.size) {
    if (currentMessages.isNotEmpty()) {
      listState.animateScrollToItem(currentMessages.size - 1)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MidnightBlack)
      .padding(16.dp)
      .testTag("ai_copilot_screen")
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .neonBackglow(glowColor = NeonPurple, cornerRadius = 50.dp, alpha = 0.55f, spread = 8.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(NeonVioletGlow, NeonPurple)))
            .border(1.dp, NeonPurpleBright, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = "Product AI Co-pilot",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = TextWhite
          )
          Text(
            text = "Grounded support for your registered physical assets",
            fontSize = 11.sp,
            color = TextLavenderMuted
          )
        }
      }

      DemoBadge(text = "GUIDED")
    }

    Spacer(modifier = Modifier.height(14.dp))

    if (products.isEmpty()) {
      MidnightGlowCard(hasStrongGlow = true, modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Icon(Icons.Default.Devices, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(40.dp))
          Spacer(modifier = Modifier.height(10.dp))
          Text("No registered products available.", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextWhite)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Register a product first to enable grounded troubleshooting.",
            fontSize = 12.sp,
            color = TextWhiteSoft,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(14.dp))
          NeonGlowButton(onClick = onNavigateToAddProduct) {
            Text("Register Product", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
          }
        }
      }
      return
    }

    Box(modifier = Modifier.fillMaxWidth()) {
      MidnightGlowCard(
        cornerRadius = 16.dp,
        onClick = { productDropdownOpen = true },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("product_selector_card")
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "CURRENT ASSET CONTEXT",
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              color = NeonPurpleBright,
              letterSpacing = 0.6.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "${selectedProduct?.details?.brand} ${selectedProduct?.details?.name} (${selectedProduct?.identity?.productUid})",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = TextWhite
            )
          }
          Box(
            modifier = Modifier
              .border(1.dp, NeonPurpleBright.copy(alpha = 0.6f), RoundedCornerShape(50))
              .background(NeonPurpleTint, RoundedCornerShape(50))
              .padding(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Text("Switch", fontSize = 11.sp, color = TextWhite, fontWeight = FontWeight.Bold)
          }
        }
      }

      DropdownMenu(
        expanded = productDropdownOpen,
        onDismissRequest = { productDropdownOpen = false },
        modifier = Modifier.background(MidnightSurfaceElevated)
      ) {
        products.forEach { prod ->
          DropdownMenuItem(
            text = {
              Column {
                Text("${prod.details.brand} ${prod.details.name}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextWhite)
                Text(prod.identity.productUid, fontSize = 11.sp, color = TextLavenderMuted)
              }
            },
            trailingIcon = {
              if (prod.id == selectedProduct?.id) {
                Icon(Icons.Default.Check, contentDescription = null, tint = NeonPurpleBright)
              }
            },
            onClick = {
              selectedProduct = prod
              productDropdownOpen = false
            }
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      val prompts = listOf(
        "Routine care & cleaning",
        "Check warranty coverage",
        "Battery diagnostics",
        "Overheating safety check"
      )
      items(prompts) { p ->
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, NeonPurple.copy(alpha = 0.5f), RoundedCornerShape(50))
            .background(NeonPurpleTint, RoundedCornerShape(50))
            .clickable {
              val prod = selectedProduct ?: return@clickable
              if (!isSending) {
                scope.launch {
                  isSending = true
                  onSendMessage(prod, p)
                  isSending = false
                }
              }
            }
            .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Text(p, fontSize = 11.sp, color = TextWhite, fontWeight = FontWeight.SemiBold)
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(MidnightSurface)
        .border(1.dp, MidnightBorder, RoundedCornerShape(20.dp))
        .padding(12.dp)
    ) {
      if (currentMessages.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .neonBackglow(glowColor = NeonPurple, cornerRadius = 50.dp, alpha = 0.45f, spread = 14.dp)
              .clip(CircleShape)
              .background(MidnightSurfaceElevated)
              .border(1.dp, NeonPurpleBright.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.Psychology, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(34.dp))
          }
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = "Ask anything about your ${selectedProduct?.details?.name}",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextWhite,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Guidance is cautious, step-by-step, and grounded in your registered specifications and warranty terms.",
            fontSize = 12.sp,
            color = TextWhiteSoft,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
          )
        }
      } else {
        LazyColumn(
          state = listState,
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(currentMessages) { msg ->
            ChatBubble(msg)
          }

          if (isSending) {
            item {
              Row(
                modifier = Modifier
                  .border(1.dp, MidnightBorder, RoundedCornerShape(12.dp))
                  .background(MidnightSurfaceElevated, RoundedCornerShape(12.dp))
                  .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = NeonPurpleBright)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Retrieving authorized context & drafting guidance...", fontSize = 11.sp, color = TextWhiteSoft)
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      OutlinedTextField(
        value = messageInput,
        onValueChange = { messageInput = it },
        placeholder = { Text("Ask a product question...", fontSize = 13.sp) },
        shape = RoundedCornerShape(50),
        colors = midnightTextFieldColors(),
        modifier = Modifier
          .weight(1f)
          .testTag("copilot_input"),
        singleLine = true
      )

      NeonGlowButton(
        onClick = {
          if (messageInput.isNotBlank() && selectedProduct != null && !isSending) {
            val q = messageInput.trim()
            messageInput = ""
            val prod = selectedProduct!!
            scope.launch {
              isSending = true
              onSendMessage(prod, q)
              isSending = false
            }
          }
        },
        enabled = messageInput.isNotBlank() && !isSending,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        modifier = Modifier.testTag("send_question_button")
      ) {
        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
      }
    }
  }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
  val isUser = message.isUser
  val bubbleShape = RoundedCornerShape(
    topStart = 16.dp,
    topEnd = 16.dp,
    bottomStart = if (isUser) 16.dp else 4.dp,
    bottomEnd = if (isUser) 4.dp else 16.dp
  )
  val bubbleBg = when {
    isUser -> NeonVioletGlow
    message.isSafetyNotice -> UpirnErrorBg
    else -> MidnightSurfaceElevated
  }
  val borderColor = when {
    isUser -> NeonPurpleBright.copy(alpha = 0.7f)
    message.isSafetyNotice -> UpirnError.copy(alpha = 0.7f)
    else -> MidnightBorder
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
  ) {
    Box(
      modifier = Modifier
        .widthIn(max = 310.dp)
        .clip(bubbleShape)
        .background(bubbleBg, bubbleShape)
        .border(1.dp, borderColor, bubbleShape)
        .padding(12.dp)
    ) {
      Column {
        if (message.isSafetyNotice) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = UpirnError, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("SAFETY ESCALATION", fontSize = 10.sp, fontWeight = FontWeight.Black, color = UpirnError)
          }
          Spacer(modifier = Modifier.height(6.dp))
        }

        Text(
          text = message.message,
          fontSize = 13.sp,
          color = TextWhite,
          lineHeight = 19.sp
        )

        if (message.sources.isNotEmpty()) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Sources: ${message.sources.joinToString()}",
            fontSize = 10.sp,
            color = TextLavenderMuted
          )
        }

        if (message.isDemoResponse) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Simulated guidance — verify with manufacturer documentation.",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (message.isSafetyNotice) UpirnError else TextSlateMuted
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(3.dp))
    Text(
      text = message.timestamp,
      fontSize = 9.sp,
      color = TextSlateMuted,
      modifier = Modifier.padding(horizontal = 4.dp)
    )
  }
}
