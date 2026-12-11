package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.FirestoreRepository
import com.example.model.DealRecommendation
import com.example.model.PrivacyPreferences
import com.example.model.PrivacyRequest
import com.example.model.Product
import com.example.model.UserProfile
import com.example.model.WarrantyStatus
import com.example.ui.auth.signOut
import com.example.ui.components.MidnightGlowCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.UpirnTopAppBar
import com.example.ui.components.midnightTextFieldColors
import com.example.ui.components.neonBackglow
import com.example.ui.screens.AddProductScreen
import com.example.ui.screens.AiCopilotScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateProfileScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DealsScreen
import com.example.ui.screens.MyProductsScreen
import com.example.ui.screens.PrivacySettingsScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightNavBg
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.NeonPurpleTint
import com.example.ui.theme.NeonVioletGlow
import com.example.ui.theme.TextLavenderMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextWhiteSoft
import com.example.ui.theme.UpirnError
import com.example.ui.theme.UpirnWarning
import com.example.ui.theme.UpirnWarningBg
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class Screen(
  val title: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String
) {
  DASHBOARD("Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
  ADD_PRODUCT("Add Asset", Icons.Filled.AddCircle, Icons.Filled.AddCircleOutline, "nav_add_product"),
  MY_PRODUCTS("Inventory", Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_my_products"),
  AI_COPILOT("Co-pilot", Icons.Filled.Psychology, Icons.Outlined.Psychology, "nav_ai_copilot"),
  DEALS("Deals", Icons.Filled.Bolt, Icons.Outlined.Bolt, "nav_deals"),
  SETTINGS("Profile", Icons.Filled.Security, Icons.Outlined.Security, "nav_settings")
}

@Composable
fun UpirnApp() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
  var retryTrigger by remember { mutableIntStateOf(0) }

  DisposableEffect(Unit) {
    val auth = Firebase.auth
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
      currentUser = firebaseAuth.currentUser
    }
    auth.addAuthStateListener(listener)
    onDispose {
      auth.removeAuthStateListener(listener)
    }
  }

  val activeUser = currentUser
  if (activeUser == null) {
    AuthScreen(
      onAuthSuccess = {
        currentUser = Firebase.auth.currentUser
      }
    )
    return
  }

  key(activeUser.uid, retryTrigger) {
    val viewModel: UpirnViewModel = viewModel(
      key = "${activeUser.uid}_$retryTrigger",
      factory = viewModelFactory {
        initializer {
          val app = checkNotNull(this[APPLICATION_KEY])
          val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
          UpirnViewModel(FirestoreRepository(db), activeUser.uid)
        }
      }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()

    when (val state = profileState) {
      ProfileUiState.Loading -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(MidnightBlack),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = NeonPurpleBright, strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = "Connecting to Cloud Vault...",
              color = TextWhite,
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }

      ProfileUiState.NeedsCreation -> {
        CreateProfileScreen(
          initialName = activeUser.displayName ?: "",
          initialEmail = activeUser.email ?: "",
          onCreateProfile = { displayName, username, email, phone, bio, city ->
            viewModel.createProfile(displayName, username, email, phone, bio, city)
          },
          onSignOut = {
            signOut(credentialManager, scope) {
              currentUser = null
            }
          }
        )
      }

      is ProfileUiState.Error -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(MidnightBlack)
            .padding(24.dp),
          contentAlignment = Alignment.Center
        ) {
          MidnightGlowCard(
            hasStrongGlow = true,
            modifier = Modifier
              .fillMaxWidth()
              .widthIn(max = 460.dp)
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = UpirnError, modifier = Modifier.size(40.dp))
              Spacer(modifier = Modifier.height(12.dp))
              Text("Unable to Load Profile", color = TextWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold)
              Spacer(modifier = Modifier.height(6.dp))
              Text(state.message, color = TextWhiteSoft, fontSize = 12.sp, textAlign = TextAlign.Center)
              Spacer(modifier = Modifier.height(16.dp))
              NeonGlowButton(
                onClick = { retryTrigger++ },
                modifier = Modifier.fillMaxWidth()
              ) {
                Text("Retry Connection", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
              }
              Spacer(modifier = Modifier.height(10.dp))
              NeonOutlinedButton(
                onClick = {
                  signOut(credentialManager, scope) {
                    currentUser = null
                  }
                },
                modifier = Modifier.fillMaxWidth()
              ) {
                Text("Sign Out", color = TextWhiteSoft, fontSize = 12.sp)
              }
            }
          }
        }
      }

      is ProfileUiState.Ready -> {
        val productsState by viewModel.productsState.collectAsStateWithLifecycle()
        val privacyRequests by viewModel.privacyRequestsState.collectAsStateWithLifecycle()
        val deals by viewModel.dealsState.collectAsStateWithLifecycle()
        val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()

        val products = (productsState as? ProductsUiState.Success)?.products ?: emptyList()

        AuthenticatedUpirnScaffold(
          userProfile = state.profile,
          preferences = state.preferences,
          products = products,
          productsLoading = productsState is ProductsUiState.Loading,
          deals = deals,
          privacyRequests = privacyRequests,
          chatMessages = chatMessages,
          viewModel = viewModel,
          onSignOut = {
            signOut(credentialManager, scope) {
              currentUser = null
            }
          }
        )
      }
    }
  }
}

@Composable
private fun AuthenticatedUpirnScaffold(
  userProfile: UserProfile,
  preferences: PrivacyPreferences,
  products: List<Product>,
  productsLoading: Boolean,
  deals: List<DealRecommendation>,
  privacyRequests: List<PrivacyRequest>,
  chatMessages: Map<String, List<com.example.model.ChatMessage>>,
  viewModel: UpirnViewModel,
  onSignOut: () -> Unit
) {
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var currentScreen by remember { mutableStateOf(Screen.DASHBOARD) }
  var selectedProductId by remember { mutableStateOf<String?>(null) }
  var copilotTargetProductId by remember { mutableStateOf<String?>(null) }

  var showSearchModal by remember { mutableStateOf(false) }
  var globalSearchQuery by remember { mutableStateOf("") }
  var showNotificationsModal by remember { mutableStateOf(false) }

  val expiringSoonCount = products.count { it.warranty.status == WarrantyStatus.EXPIRING_SOON }

  BackHandler(enabled = selectedProductId != null || currentScreen != Screen.DASHBOARD) {
    if (selectedProductId != null) {
      selectedProductId = null
    } else {
      currentScreen = Screen.DASHBOARD
    }
  }

  // Global Search Dialog
  if (showSearchModal) {
    Dialog(onDismissRequest = { showSearchModal = false }) {
      MidnightGlowCard(
        hasStrongGlow = true,
        cornerRadius = 22.dp,
        modifier = Modifier
          .fillMaxWidth()
          .padding(8.dp)
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("Global Asset Search", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextWhite)
            IconButton(onClick = { showSearchModal = false }) {
              Icon(Icons.Default.Close, contentDescription = "Close", tint = TextWhiteSoft)
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = globalSearchQuery,
            onValueChange = { globalSearchQuery = it },
            placeholder = { Text("Search by name, serial, brand, or UID...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextLavenderMuted) },
            shape = RoundedCornerShape(50),
            colors = midnightTextFieldColors(),
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("global_search_input")
          )
          Spacer(modifier = Modifier.height(12.dp))

          val results = products.filter {
            globalSearchQuery.isNotBlank() && (
                it.details.name.contains(globalSearchQuery, ignoreCase = true) ||
                    it.details.brand.contains(globalSearchQuery, ignoreCase = true) ||
                    it.identity.productUid.contains(globalSearchQuery, ignoreCase = true) ||
                    it.identity.identifierValue.contains(globalSearchQuery, ignoreCase = true)
                )
          }

          if (results.isNotEmpty()) {
            LazyColumn(
              modifier = Modifier.height(210.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              items(results) { prod ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MidnightBorder, RoundedCornerShape(14.dp))
                    .background(MidnightSurfaceElevated, RoundedCornerShape(14.dp))
                    .clickable {
                      selectedProductId = prod.id
                      showSearchModal = false
                      globalSearchQuery = ""
                    }
                    .padding(12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(prod.details.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextWhite)
                    Text(prod.identity.productUid, fontSize = 11.sp, color = NeonPurpleBright)
                  }
                  Text(prod.details.brand, fontSize = 11.sp, color = TextWhiteSoft)
                }
              }
            }
          } else if (globalSearchQuery.isNotBlank()) {
            Text("No assets matching '$globalSearchQuery'", fontSize = 12.sp, color = TextWhiteSoft)
          }
        }
      }
    }
  }

  // Notifications Modal
  if (showNotificationsModal) {
    val expiries = products.filter { it.warranty.status == WarrantyStatus.EXPIRING_SOON }
    Dialog(onDismissRequest = { showNotificationsModal = false }) {
      MidnightGlowCard(
        hasStrongGlow = true,
        cornerRadius = 22.dp,
        modifier = Modifier
          .fillMaxWidth()
          .padding(8.dp)
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Notifications, contentDescription = null, tint = NeonPurpleBright)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Telemetry Notifications", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextWhite)
            }
            IconButton(onClick = { showNotificationsModal = false }) {
              Icon(Icons.Default.Close, contentDescription = "Close", tint = TextWhiteSoft)
            }
          }
          Spacer(modifier = Modifier.height(10.dp))

          if (expiries.isEmpty()) {
            Text("No critical alerts. All warranties in normal status.", fontSize = 12.sp, color = TextWhiteSoft)
          } else {
            expiries.forEach { p ->
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.dp, UpirnWarning.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                  .background(UpirnWarningBg, RoundedCornerShape(14.dp))
                  .clickable {
                    showNotificationsModal = false
                    selectedProductId = p.id
                  }
                  .padding(12.dp)
              ) {
                Column {
                  Text("Warranty Expiring Soon: ${p.details.name}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = UpirnWarning)
                  Text("Coverage ends on ${p.warranty.expiryDate}. Tap to review details.", fontSize = 11.sp, color = TextWhiteSoft)
                }
              }
              Spacer(modifier = Modifier.height(8.dp))
            }
          }
        }
      }
    }
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(MidnightBlack)
  ) {
    val isTablet = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (isTablet) {
        NavigationRail(
          containerColor = MidnightNavBg,
          contentColor = TextWhite,
          modifier = Modifier.fillMaxHeight()
        ) {
          Spacer(modifier = Modifier.height(16.dp))
          Box(
            modifier = Modifier
              .size(42.dp)
              .neonBackglow(glowColor = NeonPurple, cornerRadius = 14.dp, alpha = 0.55f, spread = 10.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Brush.linearGradient(listOf(NeonVioletGlow, NeonPurple)))
              .border(1.dp, NeonPurpleBright, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.Shield, contentDescription = "Logo", tint = Color.White, modifier = Modifier.size(22.dp))
          }
          Spacer(modifier = Modifier.height(24.dp))

          Screen.values().forEach { screen ->
            val isSelected = currentScreen == screen && selectedProductId == null
            NavigationRailItem(
              selected = isSelected,
              onClick = {
                currentScreen = screen
                selectedProductId = null
              },
              icon = {
                Icon(
                  imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                  contentDescription = screen.title
                )
              },
              label = { Text(screen.title, fontSize = 10.sp) },
              colors = NavigationRailItemDefaults.colors(
                selectedIconColor = NeonPurpleBright,
                selectedTextColor = TextWhite,
                unselectedIconColor = TextLavenderMuted,
                unselectedTextColor = TextLavenderMuted,
                indicatorColor = NeonPurpleTint
              ),
              modifier = Modifier.testTag(screen.testTag)
            )
          }
        }
      }

      Scaffold(
        containerColor = MidnightBlack,
        topBar = {
          UpirnTopAppBar(
            userProfile = userProfile,
            notificationCount = expiringSoonCount,
            onSearchClick = { showSearchModal = true },
            onNotificationClick = { showNotificationsModal = true },
            onProfileClick = {
              currentScreen = Screen.SETTINGS
              selectedProductId = null
            }
          )
        },
        bottomBar = {
          if (!isTablet) {
            Column(modifier = Modifier.background(MidnightNavBg)) {
              HorizontalDivider(color = MidnightBorder.copy(alpha = 0.7f), thickness = 1.dp)
              NavigationBar(
                containerColor = MidnightNavBg,
                tonalElevation = 0.dp,
                modifier = Modifier.navigationBarsPadding()
              ) {
                Screen.values().forEach { screen ->
                  val isSelected = currentScreen == screen && selectedProductId == null
                  NavigationBarItem(
                    selected = isSelected,
                    onClick = {
                      currentScreen = screen
                      selectedProductId = null
                    },
                    icon = {
                      Icon(
                        imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                        contentDescription = screen.title
                      )
                    },
                    label = {
                      Text(
                        text = screen.title,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                      )
                    },
                    colors = NavigationBarItemDefaults.colors(
                      selectedIconColor = NeonPurpleBright,
                      selectedTextColor = TextWhite,
                      unselectedIconColor = TextLavenderMuted,
                      unselectedTextColor = TextLavenderMuted,
                      indicatorColor = NeonPurpleTint
                    ),
                    modifier = Modifier.testTag(screen.testTag)
                  )
                }
              }
            }
          }
        },
        snackbarHost = {
          SnackbarHost(snackbarHostState) { data ->
            Snackbar(
              snackbarData = data,
              containerColor = MidnightSurfaceElevated,
              contentColor = TextWhite,
              actionColor = NeonPurpleBright,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .padding(12.dp)
                .border(1.dp, NeonPurple.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            )
          }
        },
        modifier = Modifier.weight(1f)
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(MidnightBlack)
            .padding(innerPadding)
        ) {
          if (selectedProductId != null) {
            val product = products.find { it.id == selectedProductId }
            if (product != null) {
              ProductDetailScreen(
                product = product,
                onBack = { selectedProductId = null },
                onNavigateToAiCopilot = { prodId ->
                  copilotTargetProductId = prodId
                  selectedProductId = null
                  currentScreen = Screen.AI_COPILOT
                },
                onToggleRecovery = { prodId, isLost ->
                  viewModel.toggleRecoveryStatus(prodId, isLost).also { res ->
                    res.onFailure {
                      snackbarHostState.showSnackbar("Failed to update recovery status")
                    }
                  }
                },
                onAddMaintenance = { prod, record ->
                  viewModel.addMaintenanceRecord(prod, record).also { res ->
                    res.onSuccess {
                      snackbarHostState.showSnackbar("Maintenance record saved")
                    }.onFailure {
                      snackbarHostState.showSnackbar("Failed to save maintenance record")
                    }
                  }
                },
                onDeleteMaintenance = { prod, recId ->
                  viewModel.deleteMaintenanceRecord(prod, recId).also { res ->
                    res.onFailure {
                      snackbarHostState.showSnackbar("Failed to remove maintenance record")
                    }
                  }
                },
                onDeleteProduct = { id ->
                  scope.launch {
                    val res = viewModel.deleteProduct(id)
                    res.onSuccess {
                      selectedProductId = null
                      snackbarHostState.showSnackbar("Product removed from cloud vault")
                    }.onFailure {
                      snackbarHostState.showSnackbar("Failed to delete product")
                    }
                  }
                }
              )
            } else {
              selectedProductId = null
            }
          } else if (productsLoading && products.isEmpty() && currentScreen == Screen.DASHBOARD) {
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = NeonPurpleBright, strokeWidth = 3.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Loading your assets...", color = TextWhiteSoft, fontSize = 13.sp)
              }
            }
          } else {
            when (currentScreen) {
              Screen.DASHBOARD -> DashboardScreen(
                userProfile = userProfile,
                products = products,
                onNavigateToAddProduct = { currentScreen = Screen.ADD_PRODUCT },
                onNavigateToMyProducts = { currentScreen = Screen.MY_PRODUCTS },
                onNavigateToAiCopilot = { pId ->
                  copilotTargetProductId = pId
                  currentScreen = Screen.AI_COPILOT
                },
                onNavigateToDeals = { currentScreen = Screen.DEALS },
                onSelectProduct = { prodId -> selectedProductId = prodId },
                onImportSampleProducts = {
                  viewModel.importSampleProducts().also { res ->
                    res.onSuccess { count ->
                      snackbarHostState.showSnackbar("Loaded $count sample products to your vault")
                    }.onFailure {
                      snackbarHostState.showSnackbar("Could not import sample assets")
                    }
                  }
                }
              )

              Screen.ADD_PRODUCT -> AddProductScreen(
                existingProducts = products,
                onRegisterProduct = { name, cat, brand, model, desc, idType, idVal, date, price, expiry, provider, docs ->
                  viewModel.registerProduct(
                    name = name,
                    category = cat,
                    brand = brand,
                    model = model,
                    description = desc,
                    identifierType = idType,
                    identifierValue = idVal,
                    purchaseDate = date,
                    purchasePrice = price,
                    warrantyExpiry = expiry,
                    warrantyProvider = provider,
                    documents = docs
                  )
                },
                onProductRegistered = { newProd ->
                  selectedProductId = newProd.id
                  scope.launch {
                    snackbarHostState.showSnackbar("Asset ${newProd.details.name} registered!")
                  }
                },
                onCancel = { currentScreen = Screen.DASHBOARD }
              )

              Screen.MY_PRODUCTS -> MyProductsScreen(
                products = products,
                onSelectProduct = { prodId -> selectedProductId = prodId },
                onAddProduct = { currentScreen = Screen.ADD_PRODUCT },
                onDeleteProduct = { id ->
                  scope.launch {
                    viewModel.deleteProduct(id).onSuccess {
                      snackbarHostState.showSnackbar("Product removed from inventory")
                    }.onFailure {
                      snackbarHostState.showSnackbar("Failed to delete product")
                    }
                  }
                }
              )

              Screen.AI_COPILOT -> AiCopilotScreen(
                products = products,
                chatMessagesMap = chatMessages,
                initialProductId = copilotTargetProductId,
                onSendMessage = { prod, question ->
                  viewModel.sendChatMessage(prod, question)
                },
                onNavigateToAddProduct = { currentScreen = Screen.ADD_PRODUCT }
              )

              Screen.DEALS -> DealsScreen(
                deals = deals,
                registeredProductsCount = products.size,
                onToggleSaveDeal = { dealId ->
                  viewModel.toggleSaveDeal(dealId)
                }
              )

              Screen.SETTINGS -> PrivacySettingsScreen(
                userProfile = userProfile,
                preferences = preferences,
                privacyRequests = privacyRequests,
                onUpdateProfile = { displayName, username, phone, bio, city ->
                  viewModel.updateProfile(displayName, username, phone, bio, city).also { res ->
                    res.onSuccess {
                      snackbarHostState.showSnackbar("Profile saved to Cloud Firestore")
                    }
                  }
                },
                onUpdatePreferences = { newPrefs ->
                  viewModel.updatePrivacyPreferences(newPrefs).also { res ->
                    res.onSuccess {
                      snackbarHostState.showSnackbar("Privacy preferences updated")
                    }
                  }
                },
                onSubmitPrivacyRequest = { type, desc ->
                  viewModel.submitPrivacyRequest(type, desc)
                },
                onSignOut = onSignOut
              )
            }
          }
        }
      }
    }
  }
}
