package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreRepository
import com.example.data.ProductRepository
import com.example.data.ProfileSnapshot
import com.example.model.ChatMessage
import com.example.model.DealRecommendation
import com.example.model.DocumentReference
import com.example.model.IdentifierType
import com.example.model.MaintenanceRecord
import com.example.model.PrivacyPreferences
import com.example.model.PrivacyRequest
import com.example.model.PrivacyRequestType
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

sealed interface ProfileUiState {
  data object Loading : ProfileUiState
  data object NeedsCreation : ProfileUiState
  data class Ready(val profile: UserProfile, val preferences: PrivacyPreferences) : ProfileUiState
  data class Error(val message: String) : ProfileUiState
}

sealed interface ProductsUiState {
  data object Loading : ProductsUiState
  data class Success(val products: List<Product>) : ProductsUiState
  data class Error(val message: String) : ProductsUiState
}

class UpirnViewModel(
  private val repository: FirestoreRepository,
  val currentUserId: String
) : ViewModel() {

  val profileState: StateFlow<ProfileUiState> = repository.observeUserProfile(currentUserId)
    .map<ProfileSnapshot, ProfileUiState> { snap ->
      when (snap) {
        ProfileSnapshot.Missing -> ProfileUiState.NeedsCreation
        is ProfileSnapshot.Loaded -> ProfileUiState.Ready(snap.profile, snap.preferences)
      }
    }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(TAG, "Error observing profile", rootError)
      emit(ProfileUiState.Error(rootError.localizedMessage ?: "Failed to load profile"))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = ProfileUiState.Loading
    )

  val productsState: StateFlow<ProductsUiState> = repository.observeProducts(currentUserId)
    .map<List<Product>, ProductsUiState> { ProductsUiState.Success(it) }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(TAG, "Error observing products", rootError)
      emit(ProductsUiState.Error(rootError.localizedMessage ?: "Failed to observe products"))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = ProductsUiState.Loading
    )

  val privacyRequestsState: StateFlow<List<PrivacyRequest>> = repository.observePrivacyRequests(currentUserId)
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      Log.w(TAG, "Error observing privacy requests", firestoreError ?: error)
      emit(emptyList())
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = emptyList()
    )

  private val _savedDealIds = MutableStateFlow<Set<String>>(emptySet())

  val dealsState: StateFlow<List<DealRecommendation>> = combine(
    productsState,
    _savedDealIds
  ) { pState, savedIds ->
    val products = (pState as? ProductsUiState.Success)?.products ?: emptyList()
    ProductRepository.buildDealsForProducts(products, savedIds)
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = emptyList()
  )

  private val _chatMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())
  val chatMessages: StateFlow<Map<String, List<ChatMessage>>> = _chatMessages.asStateFlow()

  fun toggleSaveDeal(dealId: String) {
    val current = _savedDealIds.value.toMutableSet()
    if (current.contains(dealId)) current.remove(dealId) else current.add(dealId)
    _savedDealIds.value = current
  }

  suspend fun createProfile(
    displayName: String,
    username: String,
    email: String,
    phone: String?,
    bio: String?,
    locationCity: String?
  ): Result<Unit> = repository.createUserProfile(
    userId = currentUserId,
    displayName = displayName,
    username = username,
    email = email,
    phone = phone,
    bio = bio,
    locationCity = locationCity
  )

  suspend fun updateProfile(
    displayName: String,
    username: String,
    phone: String?,
    bio: String?,
    locationCity: String?
  ): Result<Unit> = repository.updateUserProfile(
    userId = currentUserId,
    displayName = displayName,
    username = username,
    phone = phone,
    bio = bio,
    locationCity = locationCity
  )

  suspend fun updatePrivacyPreferences(prefs: PrivacyPreferences): Result<Unit> =
    repository.updatePrivacyPreferences(currentUserId, prefs)

  suspend fun registerProduct(
    name: String,
    category: ProductCategory,
    brand: String,
    model: String,
    description: String,
    identifierType: IdentifierType,
    identifierValue: String,
    purchaseDate: String,
    purchasePrice: Double?,
    warrantyExpiry: String?,
    warrantyProvider: String,
    documents: List<DocumentReference>
  ): Result<Product> = repository.registerProduct(
    userId = currentUserId,
    name = name,
    category = category,
    brand = brand,
    model = model,
    description = description,
    identifierType = identifierType,
    identifierValue = identifierValue,
    purchaseDate = purchaseDate,
    purchasePrice = purchasePrice,
    warrantyExpiry = warrantyExpiry,
    warrantyProvider = warrantyProvider,
    documents = documents
  )

  suspend fun toggleRecoveryStatus(
    productId: String,
    isLost: Boolean,
    location: String? = null
  ): Result<Unit> = repository.toggleRecoveryStatus(currentUserId, productId, isLost, location)

  suspend fun addMaintenanceRecord(
    product: Product,
    record: MaintenanceRecord
  ): Result<Unit> {
    val updatedRecords = listOf(record) + product.maintenanceHistory
    return repository.updateMaintenanceHistory(currentUserId, product.id, updatedRecords)
  }

  suspend fun deleteMaintenanceRecord(
    product: Product,
    recordId: String
  ): Result<Unit> {
    val updatedRecords = product.maintenanceHistory.filterNot { it.id == recordId }
    return repository.updateMaintenanceHistory(currentUserId, product.id, updatedRecords)
  }

  suspend fun deleteProduct(productId: String): Result<Unit> =
    repository.deleteProduct(currentUserId, productId)

  suspend fun importSampleProducts(): Result<Int> =
    repository.importSampleProducts(currentUserId)

  suspend fun submitPrivacyRequest(type: PrivacyRequestType, description: String): Result<Unit> =
    repository.submitPrivacyRequest(currentUserId, type, description)

  suspend fun sendChatMessage(product: Product?, userQuestion: String) {
    val productId = product?.id ?: "general"
    val response = ProductRepository.sendChatMessage(product, userQuestion)
    val history = ProductRepository.chatMessages.value[productId] ?: listOf(response)
    _chatMessages.value = _chatMessages.value + (productId to history)
  }

  fun syncChatFromRepository(productId: String) {
    val current = ProductRepository.chatMessages.value[productId]
    if (current != null) {
      _chatMessages.value = _chatMessages.value + (productId to current)
    }
  }

  private companion object {
    const val TAG = "UpirnViewModel"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
