package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ProductRepository
import com.example.model.DocumentReference
import com.example.model.DocumentType
import com.example.model.IdentifierType
import com.example.model.MaintenanceRecord
import com.example.model.ProductCategory
import com.example.model.WarrantyStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read app_name string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("UPIRN", appName)
  }

  @Test
  fun `warranty calculation correctly detects expired active and expiring soon`() {
    // Reference date is 2026-12-08
    val expiredStatus = ProductRepository.calculateWarrantyStatus("2026-10-01", isVerified = true)
    assertEquals(WarrantyStatus.EXPIRED, expiredStatus)

    val expiringSoonStatus = ProductRepository.calculateWarrantyStatus("2026-12-20", isVerified = true)
    assertEquals(WarrantyStatus.EXPIRING_SOON, expiringSoonStatus)

    val activeStatus = ProductRepository.calculateWarrantyStatus("2027-05-15", isVerified = true)
    assertEquals(WarrantyStatus.ACTIVE, activeStatus)

    val notProvidedStatus = ProductRepository.calculateWarrantyStatus(null, isVerified = false)
    assertEquals(WarrantyStatus.NOT_PROVIDED, notProvidedStatus)
  }

  @Test
  fun `registerProduct generates collision resistant UPIRN ID`() = runBlocking {
    val result = ProductRepository.registerProduct(
      name = "Test Audio System",
      category = ProductCategory.ELECTRONICS,
      brand = "Bose",
      model = "QC45",
      description = "Test device",
      identifierType = IdentifierType.SERIAL_NUMBER,
      identifierValue = "TEST-SN-99812",
      purchaseDate = "2026-05-01",
      purchasePrice = 299.0,
      warrantyExpiry = "2027-05-01",
      warrantyProvider = "Bose USA",
      documents = listOf(
        DocumentReference("doc_test", "Invoice.pdf", DocumentType.INVOICE, "2026-05-01", 120000L)
      )
    )

    assertTrue(result.isSuccess)
    val registered = result.getOrNull()
    assertNotNull(registered)
    assertTrue(registered!!.identity.productUid.startsWith("UPIRN-2026-"))
    assertEquals("Bose", registered.details.brand)
    assertEquals(1, registered.documents.size)
  }

  @Test
  fun `ai copilot triggers safety alert for hazardous conditions`() = runBlocking {
    val testProduct = ProductRepository.products.value.first()
    val response = ProductRepository.sendChatMessage(
      testProduct,
      "I see smoke and a burning smell coming from the charger port"
    )

    assertTrue(response.isSafetyNotice)
    assertTrue(response.message.contains("SAFETY ALERT: Hazardous condition detected"))
    assertTrue(response.message.contains("Disconnect"))
  }
}
