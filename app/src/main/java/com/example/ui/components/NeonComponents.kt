package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightInputBg
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonDeepViolet
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.NeonVioletGlow
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextSlateMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft

/**
 * Adds a smooth neon purple backglow behind any composable.
 */
fun Modifier.neonBackglow(
  glowColor: Color = NeonPurple,
  secondaryGlow: Color = NeonVioletGlow,
  cornerRadius: Dp = 28.dp,
  alpha: Float = 0.42f,
  spread: Dp = 10.dp
): Modifier = this.drawBehind {
  val spreadPx = spread.toPx()
  val radiusPx = cornerRadius.toPx()
  drawRoundRect(
    brush = Brush.radialGradient(
      colors = listOf(
        glowColor.copy(alpha = alpha),
        secondaryGlow.copy(alpha = alpha * 0.45f),
        Color.Transparent
      ),
      center = Offset(size.width / 2f, size.height / 2f),
      radius = maxOf(size.width, size.height) * 0.72f + spreadPx
    ),
    topLeft = Offset(-spreadPx / 2f, -spreadPx / 2f),
    size = size.copy(width = size.width + spreadPx, height = size.height + spreadPx),
    cornerRadius = CornerRadius(radiusPx, radiusPx)
  )
}

/**
 * Sleek pill-shaped button with Midnight/Neon Purple gradient fill, luminous border, and ambient purple backglow.
 */
@Composable
fun NeonGlowButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  glowColor: Color = NeonPurple,
  contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
  content: @Composable RowScope.() -> Unit
) {
  val shape = RoundedCornerShape(50)
  val bgBrush = if (enabled) {
    Brush.horizontalGradient(listOf(NeonVioletGlow, NeonPurple, Color(0xFF9333EA)))
  } else {
    Brush.horizontalGradient(listOf(MidnightSurfaceElevated, MidnightSurfaceElevated))
  }

  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .then(
        if (enabled) Modifier.neonBackglow(glowColor = glowColor, cornerRadius = 50.dp, alpha = 0.48f, spread = 12.dp)
        else Modifier
      )
      .clip(shape)
      .background(bgBrush, shape)
      .border(
        width = 1.dp,
        brush = Brush.horizontalGradient(
          if (enabled) listOf(NeonPurpleBright.copy(alpha = 0.85f), NeonMagenta.copy(alpha = 0.55f))
          else listOf(MidnightBorder, MidnightBorder)
        ),
        shape = shape
      )
      .clickable(
        enabled = enabled,
        onClick = onClick
      )
      .padding(contentPadding),
    contentAlignment = Alignment.Center
  ) {
    Row(
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
      content = content
    )
  }
}

/**
 * Sleek rounded-edge Midnight Black button with neon purple outline and subtle glow.
 */
@Composable
fun NeonOutlinedButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  borderColor: Color = NeonPurpleBright,
  contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 11.dp),
  content: @Composable RowScope.() -> Unit
) {
  val shape = RoundedCornerShape(50)
  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .then(
        if (enabled) Modifier.neonBackglow(glowColor = borderColor, cornerRadius = 50.dp, alpha = 0.22f, spread = 8.dp)
        else Modifier
      )
      .clip(shape)
      .background(MidnightSurfaceElevated.copy(alpha = 0.9f), shape)
      .border(1.dp, if (enabled) borderColor.copy(alpha = 0.7f) else MidnightBorder, shape)
      .clickable(enabled = enabled, onClick = onClick)
      .padding(contentPadding),
    contentAlignment = Alignment.Center
  ) {
    Row(
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
      content = content
    )
  }
}

/**
 * Midnight Black container card with luminous purple gradient border and optional ambient backglow.
 */
@Composable
fun MidnightGlowCard(
  modifier: Modifier = Modifier,
  hasStrongGlow: Boolean = false,
  cornerRadius: Dp = 20.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  val shape = RoundedCornerShape(cornerRadius)
  val borderBrush = Brush.linearGradient(
    colors = if (hasStrongGlow) {
      listOf(NeonPurpleBright.copy(alpha = 0.75f), NeonVioletGlow.copy(alpha = 0.45f), MidnightBorder)
    } else {
      listOf(NeonPurple.copy(alpha = 0.38f), MidnightBorder, MidnightBorderSubtleColor)
    }
  )

  Card(
    shape = shape,
    colors = CardDefaults.cardColors(containerColor = MidnightSurface),
    border = BorderStroke(1.dp, borderBrush),
    modifier = modifier
      .then(
        if (hasStrongGlow) {
          Modifier.neonBackglow(glowColor = NeonVioletGlow, cornerRadius = cornerRadius, alpha = 0.34f, spread = 14.dp)
        } else {
          Modifier.neonBackglow(glowColor = NeonVioletGlow, cornerRadius = cornerRadius, alpha = 0.14f, spread = 6.dp)
        }
      )
      .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
    content = content
  )
}

private val MidnightBorderSubtleColor = Color(0xFF1A1636)

@Composable
fun midnightTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
  focusedTextColor = TextWhite,
  unfocusedTextColor = TextWhite,
  disabledTextColor = TextWhiteSoft,
  focusedContainerColor = MidnightInputBg,
  unfocusedContainerColor = MidnightInputBg,
  disabledContainerColor = MidnightSurface,
  focusedBorderColor = NeonPurple,
  unfocusedBorderColor = MidnightBorder,
  focusedLabelColor = NeonPurpleBright,
  unfocusedLabelColor = TextLavenderMuted,
  focusedPlaceholderColor = TextSlateMuted,
  unfocusedPlaceholderColor = TextSlateMuted,
  cursorColor = NeonPurpleBright
)
