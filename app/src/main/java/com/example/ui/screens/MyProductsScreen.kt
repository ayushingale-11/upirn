package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.ProductRepository
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.WarrantyStatus
import com.example.ui.components.MidnightGlowCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.VerificationBadge
import com.example.ui.components.WarrantyBadge
import com.example.ui.components.midnightTextFieldColors
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextSlateMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft
import com.example.ui.theme.UpirnError
import com.example.ui.theme.UpirnSuccess
import com.example.ui.theme.UpirnWarning

enum class ProductSortOption(val displayName: String) {
  RECENTLY_ADDED("Recently Added"),
  NAME_A_Z("Product Name (A–Z)"),
  PURCHASE_NEWEST("Purchase Date (Newest First)"),
  PURCHASE_OLDEST("Purchase Date (Oldest First)"),
  WARRANTY_EXPIRY("Warranty Expiry (Soonest First)")
}

@Composable
fun MyProductsScreen(
  products: List<Product>,
  onSelectProduct: (String) -> Unit,
  onAddProduct: () -> Unit,
  onDeleteProduct: (String) -> Unit
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategoryFilter by remember { mutableStateOf<ProductCategory?>(null) }
  var selectedWarrantyFilter by remember { mutableStateOf<WarrantyStatus?>(null) }
  var currentSort by remember { mutableStateOf(ProductSortOption.RECENTLY_ADDED) }
  var sortMenuExpanded by remember { mutableStateOf(false) }

  var productToDelete by remember { mutableStateOf<Product?>(null) }

  val totalCount = products.size
  val activeWarrantyCount = products.count { it.warranty.status == WarrantyStatus.ACTIVE }
  val expiredWarrantyCount = products.count { it.warranty.status == WarrantyStatus.EXPIRED }
  val unverifiedCount = products.count { it.warranty.status == WarrantyStatus.NOT_PROVIDED || it.warranty.status == WarrantyStatus.UNVERIFIED }

  val filteredProducts = products.filter { product ->
    val matchesSearch = if (searchQuery.isBlank()) true else {
      product.details.name.contains(searchQuery, ignoreCase = true) ||
          product.details.brand.contains(searchQuery, ignoreCase = true) ||
          product.details.model.contains(searchQuery, ignoreCase = true) ||
          product.identity.identifierValue.contains(searchQuery, ignoreCase = true) ||
          product.identity.productUid.contains(searchQuery, ignoreCase = true)
    }

    val matchesCategory = selectedCategoryFilter == null || product.details.category == selectedCategoryFilter
    val matchesWarranty = selectedWarrantyFilter == null || product.warranty.status == selectedWarrantyFilter

    matchesSearch && matchesCategory && matchesWarranty
  }.let { list ->
    when (currentSort) {
      ProductSortOption.RECENTLY_ADDED -> list.sortedByDescending { it.createdAt }
      ProductSortOption.NAME_A_Z -> list.sortedBy { it.details.name.lowercase() }
      ProductSortOption.PURCHASE_NEWEST -> list.sortedByDescending { it.purchase.purchaseDate }
      ProductSortOption.PURCHASE_OLDEST -> list.sortedBy { it.purchase.purchaseDate }
      ProductSortOption.WARRANTY_EXPIRY -> list.sortedBy {
        ProductRepository.calculateDaysRemaining(it.warranty.expiryDate) ?: Long.MAX_VALUE
      }
    }
  }

  if (productToDelete != null) {
    AlertDialog(
      containerColor = MidnightSurface,
      titleContentColor = TextWhite,
      textContentColor = TextWhiteSoft,
      onDismissRequest = { productToDelete = null },
      icon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = UpirnError) },
      title = { Text("Delete Registered Asset", fontWeight = FontWeight.Bold) },
      text = {
        Text("Remove '${productToDelete?.details?.name}' (${productToDelete?.identity?.productUid}) from your cloud vault?")
      },
      confirmButton = {
        NeonGlowButton(
          glowColor = UpirnError,
          onClick = {
            val id = productToDelete!!.id
            productToDelete = null
            onDeleteProduct(id)
          },
          modifier = Modifier.testTag("confirm_delete_button")
        ) {
          Text("Delete Product", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
      },
      dismissButton = {
        TextButton(onClick = { productToDelete = null }) {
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
      .testTag("my_products_screen"),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "My Registered Products",
            fontSize = 21.sp,
            fontWeight = FontWeight.Black,
            color = TextWhite
          )
          Text(
            text = "Manage the physical assets synced to your account.",
            fontSize = 12.sp,
            color = TextLavenderMuted
          )
        }

        NeonGlowButton(
          onClick = onAddProduct,
          modifier = Modifier.testTag("add_product_cta")
        ) {
          Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Add", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        InventoryMetricChip("Total", totalCount.toString(), NeonPurpleBright, Modifier.weight(1f))
        InventoryMetricChip("Active", activeWarrantyCount.toString(), UpirnSuccess, Modifier.weight(1f))
        InventoryMetricChip("Expired", expiredWarrantyCount.toString(), UpirnError, Modifier.weight(1f))
        InventoryMetricChip("Unverified", unverifiedCount.toString(), UpirnWarning, Modifier.weight(1f))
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
          placeholder = { Text("Search name, brand, serial, UID...") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextLavenderMuted) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextLavenderMuted)
              }
            }
          },
          shape = RoundedCornerShape(50),
          colors = midnightTextFieldColors(),
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("inventory_search_input")
        )

        Box {
          NeonOutlinedButton(
            onClick = { sortMenuExpanded = true }
          ) {
            Icon(Icons.Default.Sort, contentDescription = "Sort", tint = NeonPurpleBright, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Sort", fontSize = 12.sp, color = TextWhite)
          }

          DropdownMenu(
            expanded = sortMenuExpanded,
            onDismissRequest = { sortMenuExpanded = false },
            modifier = Modifier.background(MidnightSurfaceElevated)
          ) {
            ProductSortOption.values().forEach { option ->
              DropdownMenuItem(
                text = { Text(option.displayName, fontSize = 13.sp, color = TextWhite) },
                onClick = {
                  currentSort = option
                  sortMenuExpanded = false
                }
              )
            }
          }
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = selectedCategoryFilter == null,
            onClick = { selectedCategoryFilter = null },
            shape = RoundedCornerShape(50),
            label = { Text("All Categories", fontSize = 11.sp, color = TextWhite) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NeonPurple,
              containerColor = MidnightSurfaceElevated
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selectedCategoryFilter == null,
              borderColor = MidnightBorder,
              selectedBorderColor = NeonPurpleBright
            )
          )
        }
        items(ProductCategory.values()) { category ->
          val isSelected = selectedCategoryFilter == category
          FilterChip(
            selected = isSelected,
            onClick = {
              selectedCategoryFilter = if (isSelected) null else category
            },
            shape = RoundedCornerShape(50),
            label = { Text(category.displayName, fontSize = 11.sp, color = TextWhite) },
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

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Warranty:", fontSize = 11.sp, color = TextLavenderMuted, fontWeight = FontWeight.Bold)

        WarrantyFilterPill("All", selectedWarrantyFilter == null) { selectedWarrantyFilter = null }
        WarrantyFilterPill("Active", selectedWarrantyFilter == WarrantyStatus.ACTIVE) {
          selectedWarrantyFilter = if (selectedWarrantyFilter == WarrantyStatus.ACTIVE) null else WarrantyStatus.ACTIVE
        }
        WarrantyFilterPill("Expiring", selectedWarrantyFilter == WarrantyStatus.EXPIRING_SOON) {
          selectedWarrantyFilter = if (selectedWarrantyFilter == WarrantyStatus.EXPIRING_SOON) null else WarrantyStatus.EXPIRING_SOON
        }
        WarrantyFilterPill("Expired", selectedWarrantyFilter == WarrantyStatus.EXPIRED) {
          selectedWarrantyFilter = if (selectedWarrantyFilter == WarrantyStatus.EXPIRED) null else WarrantyStatus.EXPIRED
        }

        if (selectedCategoryFilter != null || selectedWarrantyFilter != null || searchQuery.isNotEmpty()) {
          TextButton(
            onClick = {
              selectedCategoryFilter = null
              selectedWarrantyFilter = null
              searchQuery = ""
            }
          ) {
            Text("Clear", fontSize = 11.sp, color = NeonPurpleBright)
          }
        }
      }
    }

    if (filteredProducts.isEmpty()) {
      item {
        MidnightGlowCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(Icons.Default.Inventory2, contentDescription = null, tint = TextSlateMuted, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = if (searchQuery.isNotEmpty() || selectedCategoryFilter != null) "No matching products found." else "No products registered.",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = TextWhite
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Tap + Add to register a physical product in your cloud vault.",
              fontSize = 12.sp,
              color = TextWhiteSoft
            )
          }
        }
      }
    } else {
      items(filteredProducts) { product ->
        val maskedIdentifier = if (product.identity.identifierValue.length > 4) {
          "••••" + product.identity.identifierValue.takeLast(4)
        } else {
          product.identity.identifierValue.ifBlank { "Not Assigned" }
        }

        MidnightGlowCard(
          onClick = { onSelectProduct(product.id) },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("inventory_item_${product.id}")
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = product.details.name,
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = TextWhite
                )
                Text(
                  text = "${product.details.brand} • ${product.details.model.ifBlank { product.details.category.displayName }}",
                  fontSize = 12.sp,
                  color = TextLavenderMuted
                )
              }
              WarrantyBadge(status = product.warranty.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "${product.identity.identifierType.displayName}: $maskedIdentifier",
                fontSize = 11.sp,
                color = TextWhiteSoft
              )
              Text(
                text = "Purchased: ${product.purchase.purchaseDate}",
                fontSize = 11.sp,
                color = TextWhiteSoft
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = product.identity.productUid,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NeonPurpleBright
              )
              VerificationBadge(status = product.verificationStatus)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              NeonGlowButton(
                onClick = { onSelectProduct(product.id) },
                modifier = Modifier.testTag("view_details_${product.id}")
              ) {
                Text("View Details", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
              }

              Row {
                IconButton(
                  onClick = { onSelectProduct(product.id) },
                  modifier = Modifier.size(36.dp)
                ) {
                  Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextWhiteSoft, modifier = Modifier.size(18.dp))
                }
                IconButton(
                  onClick = { productToDelete = product },
                  modifier = Modifier
                    .size(36.dp)
                    .testTag("delete_button_${product.id}")
                ) {
                  Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = UpirnError, modifier = Modifier.size(18.dp))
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

@Composable
private fun InventoryMetricChip(
  label: String,
  count: String,
  accentColor: Color,
  modifier: Modifier = Modifier
) {
  MidnightGlowCard(cornerRadius = 16.dp, modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 10.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(count, fontSize = 17.sp, fontWeight = FontWeight.Black, color = accentColor)
      Text(label, fontSize = 10.sp, color = TextWhiteSoft)
    }
  }
}

@Composable
private fun WarrantyFilterPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .border(
        1.dp,
        if (selected) NeonPurpleBright else MidnightBorder,
        RoundedCornerShape(50)
      )
      .background(
        if (selected) NeonPurple else MidnightSurfaceElevated,
        RoundedCornerShape(50)
      )
      .clickable { onClick() }
      .padding(horizontal = 10.dp, vertical = 5.dp)
  ) {
    Text(
      text = label,
      fontSize = 11.sp,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color = TextWhite
    )
  }
}
