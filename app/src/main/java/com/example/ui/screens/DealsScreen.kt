package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DealRecommendation
import com.example.model.RecommendationCategory
import com.example.ui.components.DemoBadge
import com.example.ui.components.MidnightGlowCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.RecommendationTypeBadge
import com.example.ui.components.midnightTextFieldColors
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.NeonPurpleTint
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextSlateMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft
import com.example.ui.theme.UpirnSuccess
import com.example.ui.theme.UpirnSuccessBg

@Composable
fun DealsScreen(
  deals: List<DealRecommendation>,
  registeredProductsCount: Int,
  onToggleSaveDeal: (String) -> Unit
) {
  val context = LocalContext.current
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(RecommendationCategory.ALL) }
  var showSavedOnly by remember { mutableStateOf(false) }

  val filteredDeals = deals.filter { deal ->
    val matchesSearch = if (searchQuery.isBlank()) true else {
      deal.title.contains(searchQuery, ignoreCase = true) ||
          deal.description.contains(searchQuery, ignoreCase = true) ||
          deal.merchantName.contains(searchQuery, ignoreCase = true) ||
          (deal.relatedProductName?.contains(searchQuery, ignoreCase = true) ?: false)
    }

    val matchesCat = selectedCategory == RecommendationCategory.ALL || deal.category == selectedCategory
    val matchesSaved = !showSavedOnly || deal.isSaved

    matchesSearch && matchesCat && matchesSaved
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MidnightBlack)
      .padding(16.dp)
      .testTag("deals_screen"),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = "Deals & Recommendations",
          fontSize = 21.sp,
          fontWeight = FontWeight.Black,
          color = TextWhite
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Verified accessories, upgrades, and certified service offers tailored to your $registeredProductsCount registered assets.",
          fontSize = 12.sp,
          color = TextLavenderMuted,
          lineHeight = 17.sp
        )
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search deals by product, merchant...", fontSize = 13.sp) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextLavenderMuted) },
          shape = RoundedCornerShape(50),
          colors = midnightTextFieldColors(),
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("deals_search_input")
        )

        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(50))
            .border(
              1.dp,
              if (showSavedOnly) NeonPurpleBright else MidnightBorder,
              RoundedCornerShape(50)
            )
            .background(
              if (showSavedOnly) NeonPurpleTint else MidnightSurfaceElevated,
              RoundedCornerShape(50)
            )
            .clickable { showSavedOnly = !showSavedOnly }
            .testTag("saved_deals_filter_button"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (showSavedOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            contentDescription = "Saved Deals",
            tint = if (showSavedOnly) NeonPurpleBright else TextWhiteSoft
          )
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(RecommendationCategory.values()) { cat ->
          val isSelected = selectedCategory == cat
          FilterChip(
            selected = isSelected,
            onClick = { selectedCategory = cat },
            shape = RoundedCornerShape(50),
            label = { Text(cat.displayName, fontSize = 11.sp, color = TextWhite) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NeonPurple,
              containerColor = MidnightSurfaceElevated
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = isSelected,
              borderColor = MidnightBorder,
              selectedBorderColor = NeonPurpleBright
            )
          )
        }
      }
    }

    if (filteredDeals.isEmpty()) {
      item {
        MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = TextSlateMuted, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = if (showSavedOnly) "No saved recommendations yet." else "No recommendations found.",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = TextWhite
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = if (registeredProductsCount == 0) {
                "Add products to unlock personalized accessory and repair offers."
              } else {
                "Try clearing search keywords or selecting another category."
              },
              fontSize = 12.sp,
              color = TextWhiteSoft
            )
          }
        }
      }
    } else {
      items(filteredDeals) { deal ->
        MidnightGlowCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("deal_card_${deal.id}")
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              RecommendationTypeBadge(type = deal.recommendationType)
              if (deal.isDemo) {
                DemoBadge(text = "SAMPLE OFFER")
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                  text = deal.title,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  color = TextWhite
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = deal.description,
                  fontSize = 12.sp,
                  color = TextWhiteSoft,
                  lineHeight = 17.sp
                )
              }

              if (deal.price != null) {
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = "$${deal.price}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = NeonPurpleBright
                  )
                  if (deal.discountPercent != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                      modifier = Modifier
                        .border(1.dp, UpirnSuccess.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .background(UpirnSuccessBg, RoundedCornerShape(50))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                      Text(
                        text = "${deal.discountPercent}% OFF",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = UpirnSuccess
                      )
                    }
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MidnightBorder, RoundedCornerShape(12.dp))
                .background(MidnightSurfaceElevated, RoundedCornerShape(12.dp))
                .padding(10.dp)
            ) {
              Text(
                text = "Reason: ${deal.recommendationReason}",
                fontSize = 11.sp,
                color = TextLavenderMuted,
                fontWeight = FontWeight.Medium
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Storefront, contentDescription = null, tint = NeonPurpleBright, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = deal.merchantName,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = TextWhite
                )
              }

              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { onToggleSaveDeal(deal.id) },
                  modifier = Modifier.testTag("save_deal_${deal.id}")
                ) {
                  Icon(
                    imageVector = if (deal.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Save",
                    tint = if (deal.isSaved) NeonPurpleBright else TextWhiteSoft
                  )
                }

                NeonGlowButton(
                  onClick = {
                    try {
                      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(deal.merchantUrl))
                      context.startActivity(intent)
                    } catch (_: Exception) {}
                  },
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                  modifier = Modifier.testTag("visit_merchant_${deal.id}")
                ) {
                  Text("Visit Offer", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                  Spacer(modifier = Modifier.width(4.dp))
                  Icon(Icons.Default.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                }
              }
            }
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}
