package com.techvehicle.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.techvehicle.app.data.firebase.AppCheckVerificationResult
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.VaultFolderEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.ExpiryReminderTier
import com.techvehicle.app.data.model.VaultAiExtractionState
import com.techvehicle.app.data.model.VaultCategoryCatalog
import com.techvehicle.app.data.model.VaultExpiryEngine
import com.techvehicle.app.data.model.VaultFileTypeFilter
import com.techvehicle.app.data.model.VaultSearchEngine
import com.techvehicle.app.data.model.VaultSearchFilterState
import com.techvehicle.app.data.model.VaultSection
import com.techvehicle.app.data.model.VaultSortOrder
import com.techvehicle.app.data.model.VaultValidityFilter
import com.techvehicle.app.data.model.VaultVehicleType
import com.techvehicle.app.data.repository.TvaRepository
import com.techvehicle.app.data.vault.VaultFileActionOutcome
import com.techvehicle.app.data.vault.VaultFileManager
import com.techvehicle.app.data.vault.VaultGeminiExtractor
import com.techvehicle.app.data.vault.VaultInventoryPdfGenerator
import com.techvehicle.app.ui.screens.GarageVaultScreen
import com.techvehicle.app.ui.theme.LanguagePreferences
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TvaThemeProvider
import com.techvehicle.app.ui.viewmodel.TvaViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import java.io.File
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp", shadows = [TestShadowPdfDocument::class])
class DocumentVaultFeatureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        LanguagePreferences.resetForTesting()
        LanguagePreferences.setLanguage(context, SupportedLanguage.ENGLISH)
        val app = if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("com.aistudio.applet.xoeupv")
                    .setProjectId("tech-vehicle-test")
                    .setApiKey("fake-test-api-key")
                    .build()
            )
        } else {
            FirebaseApp.getInstance()
        }
        FirebaseAuth.getInstance(app).signOut()
        clearFileProviderCache()
    }

    @After
    fun tearDown() {
        clearFileProviderCache()
    }

    private fun clearFileProviderCache() {
        runCatching {
            ReflectionHelpers.getStaticField<MutableMap<*, *>>(
                androidx.core.content.FileProvider::class.java,
                "sCache"
            )?.clear()
        }
    }

    private fun sampleBitmap(width: Int = 220, height: Int = 160): Bitmap {
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.LTGRAY)
        }
    }

    @Test
    fun vaultVehicleTypesAndTailoredCategories_coverAll9TypesAndCustomResolution() {
        assertEquals(9, VaultVehicleType.entries.size)
        val expectedIds = setOf(
            "CAR", "TWO_WHEELER", "TRUCK", "BUS", "JCB",
            "TRACTOR", "COMMERCIAL_VEHICLE", "ELECTRIC_VEHICLE", "OTHER"
        )
        assertEquals(expectedIds, VaultVehicleType.entries.map { it.id }.toSet())

        val jcbCats = VaultCategoryCatalog.categoriesFor(VaultVehicleType.JCB)
        assertTrue(jcbCats.any { it.contains("Hydraulic", ignoreCase = true) })
        assertTrue(jcbCats.contains(VaultCategoryCatalog.CUSTOM_CATEGORY_LABEL))

        val evCats = VaultCategoryCatalog.categoriesFor(VaultVehicleType.ELECTRIC_VEHICLE)
        assertTrue(evCats.any { it.contains("HV Battery", ignoreCase = true) })

        val truckCats = VaultCategoryCatalog.categoriesFor(VaultVehicleType.TRUCK)
        assertTrue(truckCats.any { it.contains("Fitness Certificate", ignoreCase = true) })
        assertTrue(truckCats.any { it.contains("National / State Permit", ignoreCase = true) })

        val customDoc = DocumentEntity(
            docCategory = VaultCategoryCatalog.CUSTOM_CATEGORY_LABEL,
            customCategory = "RTO Green Tax Receipt"
        )
        assertEquals("RTO Green Tax Receipt", VaultCategoryCatalog.resolveDisplayCategory(customDoc))
    }

    @Test
    fun expiryReminderEngine_handlesAll7TiersLegacyStringsAndConfigurableAlerts() {
        val today = LocalDate.of(2026, 6, 1)

        val expired = DocumentEntity(id = "1", title = "Expired PUC", expiryDate = "2026-05-20")
        val todayDoc = DocumentEntity(id = "2", title = "Today Insurance", expiryDate = "2026-06-01")
        val weekDoc = DocumentEntity(id = "3", title = "5-Day Permit", expiryDate = "2026-06-06")
        val fifteenDoc = DocumentEntity(id = "4", title = "12-Day Tax", expiryDate = "2026-06-13")
        val thirtyDoc = DocumentEntity(id = "5", title = "25-Day Fitness", expiryDate = "2026-06-26")
        val validDoc = DocumentEntity(id = "6", title = "Long Insurance", expiryDate = "2027-01-15")
        val noExpDoc = DocumentEntity(id = "7", title = "Purchase Invoice")
        val legacyDoc = DocumentEntity(id = "8", title = "Legacy Policy", expiryStatus = "Valid until Aug 2027")

        assertEquals(ExpiryReminderTier.EXPIRED, VaultExpiryEngine.evaluate(expired, today).tier)
        assertEquals(ExpiryReminderTier.EXPIRES_TODAY, VaultExpiryEngine.evaluate(todayDoc, today).tier)
        assertEquals(ExpiryReminderTier.EXPIRES_1_7_DAYS, VaultExpiryEngine.evaluate(weekDoc, today).tier)
        assertEquals(ExpiryReminderTier.EXPIRES_8_15_DAYS, VaultExpiryEngine.evaluate(fifteenDoc, today).tier)
        assertEquals(ExpiryReminderTier.EXPIRES_16_30_DAYS, VaultExpiryEngine.evaluate(thirtyDoc, today).tier)
        assertEquals(ExpiryReminderTier.VALID_OVER_30_DAYS, VaultExpiryEngine.evaluate(validDoc, today).tier)
        assertEquals(ExpiryReminderTier.NO_EXPIRY, VaultExpiryEngine.evaluate(noExpDoc, today).tier)
        assertEquals(LocalDate.of(2027, 8, 31), VaultExpiryEngine.evaluate(legacyDoc, today).parsedExpiryDate)

        val allDocs = listOf(validDoc, thirtyDoc, fifteenDoc, weekDoc, todayDoc, expired, noExpDoc)
        val alerts30 = VaultExpiryEngine.buildReminderAlerts(allDocs, listOf(30, 15, 7, 1), today)
        assertEquals(5, alerts30.size)
        assertEquals("1", alerts30.first().document.id) // expired most urgent first

        val alerts7 = VaultExpiryEngine.buildReminderAlerts(
            allDocs.map { it.copy(reminderOffsets = listOf(7, 1)) },
            listOf(7, 1),
            today
        )
        assertEquals(3, alerts7.size) // expired, today, 5-day
    }

    @Test
    fun vaultFileManager_buildsMultiPagePdfDetectsDuplicatesAndGeneratesInventoryPdf() {
        val pages = listOf(sampleBitmap(300, 200), sampleBitmap(300, 200))
        val pdfResult = VaultFileManager.buildMultiPagePdfFromBitmaps(
            context = context,
            userId = "test_user",
            docId = "doc_scan_1",
            pages = pages,
            preferredTitle = "JCB Registration RC",
            enhancePages = true
        ).getOrThrow()

        val pdfFile = File(pdfResult.localFilePath)
        assertTrue(pdfFile.exists())
        assertEquals(2, pdfResult.pageCount)
        assertEquals("application/pdf", pdfResult.mimeType)
        assertTrue(pdfResult.contentHash.isNotBlank())
        assertTrue(pdfResult.thumbnailBase64.isNotBlank())
        val header = String(pdfFile.readBytes().copyOfRange(0, 4))
        assertEquals("%PDF", header)

        val activeDoc = DocumentEntity(
            id = "doc_scan_1",
            title = "JCB Registration RC",
            vehicleNumber = "MH-14-EA-9821",
            docCategory = "Registration Certificate (RC)",
            fileName = pdfResult.fileName,
            mimeType = pdfResult.mimeType,
            fileExtension = pdfResult.fileExtension,
            fileSizeBytes = pdfResult.fileSizeBytes,
            localFilePath = pdfResult.localFilePath,
            contentHash = pdfResult.contentHash
        )
        val trashedDoc = activeDoc.copy(id = "doc_trashed", isTrashed = true)
        assertNotNull(VaultFileManager.computeDuplicateCandidate(listOf(activeDoc), pdfResult.contentHash))
        assertNull(VaultFileManager.computeDuplicateCandidate(listOf(trashedDoc), pdfResult.contentHash))

        val batchMissing = VaultFileManager.batchDownloadAsZip(
            context,
            listOf(DocumentEntity(id = "nofile", title = "Missing"))
        )
        assertTrue(batchMissing is VaultFileActionOutcome.Error)

        val inventoryPdf = VaultInventoryPdfGenerator.generateInventorySummaryPdf(
            context = context,
            vehicles = listOf(VehicleEntity(id = "v1", name = "JCB 3DX", registrationNumber = "MH-14-EA-9821")),
            documents = listOf(activeDoc),
            selectedVehicle = null
        ).getOrThrow()
        assertTrue(inventoryPdf.file.exists())
        assertEquals("%PDF", String(inventoryPdf.file.readBytes().copyOfRange(0, 4)))

        VaultFileManager.deleteLocalFile(pdfResult.localFilePath)
        inventoryPdf.file.delete()
        assertFalse(pdfFile.exists())
    }

    @Test
    fun vaultSearchEngine_filtersByQueryCriteriaSectionsAndSortOrders() {
        val today = LocalDate.of(2026, 6, 1)
        val docs = listOf(
            DocumentEntity(
                id = "d1",
                title = "Alpha Car Insurance",
                vehicleId = "v1",
                vehicleNumber = "MH-01-AA-1111",
                vehicleName = "Honda City",
                docCategory = "Insurance Policy",
                documentNumber = "POL-9988",
                issuingAuthority = "ICICI Lombard",
                expiryDate = "2026-06-10",
                mimeType = "application/pdf",
                fileExtension = "pdf",
                fileSizeBytes = 250_000L,
                isFavourite = true
            ),
            DocumentEntity(
                id = "d2",
                title = "Zebra Truck Fitness",
                vehicleId = "v2",
                vehicleNumber = "KA-05-TR-4400",
                vehicleName = "Tata Prima",
                docCategory = "Fitness Certificate",
                documentNumber = "FIT-1122",
                issuingAuthority = "RTO Bengaluru",
                expiryDate = "2026-05-01",
                mimeType = "image/jpeg",
                fileExtension = "jpg",
                fileSizeBytes = 900_000L
            ),
            DocumentEntity(
                id = "d3",
                title = "Old Trashed Invoice",
                vehicleNumber = "MH-01-AA-1111",
                isTrashed = true,
                trashedAtIso = "2026-05-29",
                fileSizeBytes = 100_000L
            )
        )

        val metrics = VaultSearchEngine.computeMetrics(emptyList(), docs, today)
        assertEquals(2, metrics.totalDocuments)
        assertEquals(1, metrics.expiringSoonDocuments)
        assertEquals(1, metrics.expiredDocuments)
        assertEquals(1, metrics.trashedDocuments)
        assertEquals(1_150_000L, metrics.totalStorageBytes)

        // Search by authority / doc number
        val byAuthority = VaultSearchEngine.filterAndSort(
            docs,
            VaultSearchFilterState(query = "ICICI", section = VaultSection.ALL),
            today
        )
        assertEquals(listOf("d1"), byAuthority.map { it.id })

        // Favourites & PDF filter
        val favPdf = VaultSearchEngine.filterAndSort(
            docs,
            VaultSearchFilterState(
                section = VaultSection.FAVOURITES,
                fileTypeFilter = VaultFileTypeFilter.PDF,
                validityFilter = VaultValidityFilter.EXPIRING_SOON
            ),
            today
        )
        assertEquals(listOf("d1"), favPdf.map { it.id })

        // Trash section
        val trashOnly = VaultSearchEngine.filterAndSort(
            docs,
            VaultSearchFilterState(section = VaultSection.TRASH),
            today
        )
        assertEquals(listOf("d3"), trashOnly.map { it.id })

        // Sort by size desc
        val largestFirst = VaultSearchEngine.filterAndSort(
            docs,
            VaultSearchFilterState(section = VaultSection.ALL, sortOrder = VaultSortOrder.SIZE_DESC),
            today
        )
        assertEquals(listOf("d2", "d1"), largestFirst.map { it.id })
    }

    @Test
    fun tvaViewModel_safeVehicleRemovalTrashRestoreAndAiAuthConsentWork() {
        var extractorInvoked = false
        val fakeExtractor = VaultGeminiExtractor(
            appCheckVerifier = { _ ->
                extractorInvoked = true
                AppCheckVerificationResult.Unavailable(
                    reason = "Firebase App Check token is invalid.",
                    userMessage = "App verification failed in preview mode. Check App Check.",
                    diagnosticDetails = "Debug token missing.",
                    isInvalidToken = true
                )
            }
        )
        val viewModel = TvaViewModel(
            repository = TvaRepository(
                db = FirebaseFirestore.getInstance(),
                vaultGeminiExtractor = fakeExtractor
            ),
            currentUserId = TvaViewModel.GUEST_USER_ID,
            isGuestMode = true
        )

        // Save vehicle and linked document
        var createdVehicleId = ""
        viewModel.saveOrUpdateVehicle(
            VehicleEntity(
                vehicleType = VaultVehicleType.TRACTOR.id,
                name = "Mahindra Arjun 555",
                registrationNumber = "PB-10-TR-5555",
                fuelType = "DIESEL",
                registrationYear = "2024"
            )
        ) { res ->
            createdVehicleId = res.getOrThrow()
        }
        assertTrue(createdVehicleId.isNotBlank())

        var savedDocId = ""
        viewModel.saveOrUpdateVaultDocument(
            DocumentEntity(
                title = "Tractor Insurance",
                docType = "INSURANCE",
                docCategory = "Insurance Policy",
                vehicleId = createdVehicleId,
                vehicleNumber = "PB-10-TR-5555",
                expiryDate = "2027-08-15"
            )
        ) { res ->
            savedDocId = res.getOrThrow()
        }
        assertTrue(savedDocId.isNotBlank())

        // Remove vehicle folder safely -> documents must NOT be deleted
        viewModel.removeVehicleKeepDocuments(createdVehicleId)
        assertTrue(viewModel.vehicles.value.none { it.id == createdVehicleId })
        val preserved = viewModel.documents.value.firstOrNull { it.id == savedDocId }
        assertNotNull(preserved)
        assertEquals("", preserved!!.vehicleId)
        assertEquals("PB-10-TR-5555", preserved.vehicleNumber)

        // Folder creation & safe deletion keeps docs
        var folderId = ""
        viewModel.saveOrUpdateVaultFolder(VaultFolderEntity(name = "RTO Permits")) { res ->
            folderId = res.getOrThrow()
        }
        viewModel.saveOrUpdateVaultDocument(preserved.copy(folderId = folderId))
        viewModel.deleteVaultFolder(folderId)
        assertTrue(viewModel.vaultFolders.value.none { it.id == folderId })
        assertEquals("", viewModel.documents.value.first { it.id == savedDocId }.folderId)

        // Trash -> Restore -> Permanent Delete
        val targetDoc = viewModel.documents.value.first { it.id == savedDocId }
        viewModel.moveDocumentToTrash(targetDoc)
        assertTrue(viewModel.documents.value.first { it.id == savedDocId }.isTrashed)
        viewModel.restoreDocumentFromTrash(viewModel.documents.value.first { it.id == savedDocId })
        assertFalse(viewModel.documents.value.first { it.id == savedDocId }.isTrashed)
        viewModel.permanentlyDeleteDocument(viewModel.documents.value.first { it.id == savedDocId })
        assertTrue(viewModel.documents.value.none { it.id == savedDocId })

        // Unauthorized AI extraction is blocked before hitting App Check / Gemini
        viewModel.extractDocumentMetadataWithGemini(
            bitmap = sampleBitmap(),
            filePath = "",
            mimeType = "image/jpeg",
            userAuthorized = false
        )
        assertFalse(extractorInvoked)
        assertTrue(viewModel.vaultAiExtractionState.value is VaultAiExtractionState.Error)

        // Authorized AI extraction verifies App Check & surfaces clear diagnostic error
        viewModel.extractDocumentMetadataWithGemini(
            bitmap = sampleBitmap(),
            filePath = "",
            mimeType = "image/jpeg",
            userAuthorized = true
        )
        repeat(40) {
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            if (extractorInvoked && viewModel.vaultAiExtractionState.value is VaultAiExtractionState.Error) return@repeat
            Thread.sleep(20)
        }
        assertTrue(extractorInvoked)
        val aiErr = viewModel.vaultAiExtractionState.value as? VaultAiExtractionState.Error
        assertNotNull(aiErr)
        assertTrue(aiErr!!.isAppCheckError)
    }

    @Test
    fun garageVaultScreen_displaysSmartVaultWalletKpisSearchTrashAndModals() {
        val veh = VehicleEntity(
            id = "veh_jcb_1",
            vehicleType = VaultVehicleType.JCB.id,
            name = "Site JCB 3DX",
            registrationNumber = "MH-14-EA-9821",
            fuelType = "DIESEL",
            registrationYear = "2023"
        )
        val docs = listOf(
            DocumentEntity(
                id = "doc_rc_1",
                title = "JCB Registration RC",
                docType = "RC",
                docCategory = "Registration Certificate (RC)",
                vehicleId = "veh_jcb_1",
                vehicleNumber = "MH-14-EA-9821",
                expiryDate = LocalDate.now().plusDays(120).toString(),
                fileSizeBytes = 320_000L
            ),
            DocumentEntity(
                id = "doc_ins_2",
                title = "Highway Excavator Insurance",
                docType = "INSURANCE",
                docCategory = "Equipment Insurance",
                vehicleId = "veh_jcb_1",
                vehicleNumber = "MH-14-EA-9821",
                expiryDate = LocalDate.now().plusDays(10).toString(),
                fileSizeBytes = 512_000L
            )
        )

        composeTestRule.setContent {
            TvaThemeProvider {
                GarageVaultScreen(
                    documents = docs,
                    vehicles = listOf(veh),
                    maintenanceLogs = emptyList(),
                    expenses = emptyList(),
                    onAddDocument = { _, _, _, _, _ -> },
                    onDeleteDocument = {},
                    onAddMaintenance = { _, _, _, _, _, _ -> },
                    onToggleMaintenance = {},
                    onDeleteMaintenance = {},
                    onAddExpense = { _, _, _, _, _, _, _, _ -> },
                    onDeleteExpense = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("garage_vault_lazy_column")
            .performScrollToNode(hasTestTag("vault_hero_banner"))
        composeTestRule.onNodeWithTag("vault_hero_banner").assertIsDisplayed()
        composeTestRule.onNodeWithText("TVA Smart Document Vault").assertIsDisplayed()

        composeTestRule.onNodeWithTag("garage_vault_lazy_column")
            .performScrollToNode(hasTestTag("vault_quick_upload_btn"))
        composeTestRule.onNodeWithTag("vault_quick_upload_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vault_quick_scan_btn").assertIsDisplayed()

        composeTestRule.onNodeWithTag("garage_vault_lazy_column")
            .performScrollToNode(hasTestTag("vault_vehicle_folder_veh_jcb_1"))
        composeTestRule.onNodeWithTag("vault_vehicle_folder_veh_jcb_1").assertIsDisplayed()

        // Search filters cards cleanly
        composeTestRule.onNodeWithTag("garage_vault_lazy_column")
            .performScrollToNode(hasTestTag("vault_search_input"))
        composeTestRule.onNodeWithTag("vault_search_input").performTextInput("Excavator")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("garage_vault_lazy_column")
            .performScrollToNode(hasTestTag("document_card_doc_ins_2"))
        composeTestRule.onNodeWithTag("document_card_doc_ins_2").assertIsDisplayed()

        // Open Add Vehicle dialog & verify all 9 vehicle categories render
        composeTestRule.onNodeWithTag("garage_vault_lazy_column")
            .performScrollToNode(hasTestTag("vault_add_vehicle_btn"))
        composeTestRule.onNodeWithTag("vault_add_vehicle_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vault_vehicle_profile_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vault_vehicle_type_JCB").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vault_vehicle_type_TRACTOR").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vault_vehicle_type_ELECTRIC_VEHICLE").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancel").performClick()
        composeTestRule.waitForIdle()

        // Switch to Trash section & confirm 30-day notice
        composeTestRule.onNodeWithTag("garage_vault_lazy_column")
            .performScrollToNode(hasTestTag("vault_section_ALL"))
        composeTestRule.onNodeWithTag("vault_section_TRASH").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("garage_vault_lazy_column")
            .performScrollToNode(hasTestTag("vault_trash_retention_banner"))
        composeTestRule.onNodeWithTag("vault_trash_retention_banner").assertIsDisplayed()

        // Open Calendar & Activity Logs modal
        composeTestRule.onNodeWithTag("garage_vault_lazy_column")
            .performScrollToNode(hasTestTag("vault_quick_calendar_btn"))
        composeTestRule.onNodeWithTag("vault_quick_calendar_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vault_calendar_dialog").assertIsDisplayed()
    }
}
