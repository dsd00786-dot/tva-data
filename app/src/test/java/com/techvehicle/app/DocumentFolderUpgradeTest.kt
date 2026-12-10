package com.techvehicle.app

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.VaultFolderEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.VaultVehicleType
import com.techvehicle.app.data.vault.VaultFileManager
import com.techvehicle.app.ui.components.vault.OpenedVaultFolder
import com.techvehicle.app.ui.components.vault.VaultBuiltInFolders
import com.techvehicle.app.ui.components.vault.filterDocumentsForFolder
import com.techvehicle.app.ui.screens.GarageVaultScreen
import com.techvehicle.app.ui.theme.LanguagePreferences
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TvaThemeProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp", shadows = [TestShadowPdfDocument::class])
class DocumentFolderUpgradeTest {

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
    }

    @Test
    fun folderScoping_andDuplicateDetection_isolateEachFolderIndependently() {
        val carFolder = VaultBuiltInFolders.categoryFolders.first { it.vehicleType == VaultVehicleType.CAR }
        val bikeFolder = VaultBuiltInFolders.categoryFolders.first { it.vehicleType == VaultVehicleType.TWO_WHEELER }
        val truckFolder = VaultBuiltInFolders.categoryFolders.first { it.vehicleType == VaultVehicleType.TRUCK }
        val customFolder = OpenedVaultFolder.CustomFolder(VaultFolderEntity(id = "fld_permits", name = "Highway Permits"))
        val vehicleFolder = OpenedVaultFolder.VehicleFolder(
            VehicleEntity(
                id = "veh_1",
                vehicleType = VaultVehicleType.CAR.id,
                name = "Honda City",
                registrationNumber = "MH-01-AA-1234"
            )
        )

        val docs = listOf(
            DocumentEntity(
                id = "doc_car_rc",
                title = "Car RC Book",
                vehicleType = VaultVehicleType.CAR.id,
                folderId = carFolder.folderKey,
                fileName = "car_rc.pdf",
                fileExtension = "pdf",
                contentHash = "hash_car_1"
            ),
            DocumentEntity(
                id = "doc_bike_puc",
                title = "Bike PUC",
                vehicleType = VaultVehicleType.TWO_WHEELER.id,
                folderId = bikeFolder.folderKey,
                fileName = "bike_puc.jpg",
                fileExtension = "jpg",
                contentHash = "hash_bike_1"
            ),
            DocumentEntity(
                id = "doc_veh_ins",
                title = "Honda City Policy",
                vehicleId = "veh_1",
                vehicleType = VaultVehicleType.CAR.id,
                vehicleNumber = "MH-01-AA-1234",
                fileName = "honda_policy.pdf",
                fileExtension = "pdf",
                contentHash = "hash_veh_1"
            ),
            DocumentEntity(
                id = "doc_custom_1",
                title = "National Permit",
                folderId = "fld_permits",
                fileName = "permit.pdf",
                fileExtension = "pdf",
                contentHash = "hash_custom_1"
            ),
            DocumentEntity(
                id = "doc_trashed",
                title = "Old Trashed RC",
                folderId = carFolder.folderKey,
                contentHash = "hash_trashed",
                isTrashed = true
            )
        )

        assertEquals(listOf("doc_car_rc"), filterDocumentsForFolder(carFolder, docs).map { it.id })
        assertEquals(listOf("doc_bike_puc"), filterDocumentsForFolder(bikeFolder, docs).map { it.id })
        assertTrue(filterDocumentsForFolder(truckFolder, docs).isEmpty())
        assertEquals(listOf("doc_veh_ins"), filterDocumentsForFolder(vehicleFolder, docs).map { it.id })
        assertEquals(listOf("doc_custom_1"), filterDocumentsForFolder(customFolder, docs).map { it.id })

        val carDocs = filterDocumentsForFolder(carFolder, docs)
        assertNotNull(VaultFileManager.computeFolderDuplicateCandidate(carDocs, "hash_car_1"))
        assertNotNull(VaultFileManager.computeFolderDuplicateCandidate(carDocs, "other_hash", fileName = "CAR_RC.PDF"))
        assertNull(VaultFileManager.computeFolderDuplicateCandidate(carDocs, "hash_bike_1"))
        assertNull(VaultFileManager.computeFolderDuplicateCandidate(carDocs, "hash_trashed"))
    }

    @Test
    fun openingFolders_showsHeaderUploadButtonIndependentDocsEmptyStateAndDeleteConfirmation() {
        val carDoc = DocumentEntity(
            id = "doc_car_1",
            title = "Car Registration RC",
            docType = "RC",
            vehicleType = VaultVehicleType.CAR.id,
            folderId = "cat_CAR",
            fileName = "car_rc.pdf",
            mimeType = "application/pdf",
            fileExtension = "pdf",
            fileSizeBytes = 420_000L,
            issueDate = "2026-11-20"
        )
        val bikeDoc = DocumentEntity(
            id = "doc_bike_1",
            title = "Bike Insurance Policy",
            docType = "INSURANCE",
            vehicleType = VaultVehicleType.TWO_WHEELER.id,
            folderId = "cat_TWO_WHEELER",
            fileName = "bike_ins.jpg",
            mimeType = "image/jpeg",
            fileExtension = "jpg",
            fileSizeBytes = 180_000L,
            issueDate = "2026-11-21"
        )

        val deletedDocs = mutableListOf<String>()

        composeTestRule.setContent {
            TvaThemeProvider {
                GarageVaultScreen(
                    documents = listOf(carDoc, bikeDoc),
                    vehicles = emptyList(),
                    maintenanceLogs = emptyList(),
                    expenses = emptyList(),
                    onAddDocument = { _, _, _, _, _ -> },
                    onDeleteDocument = { deletedDocs.add(it) },
                    onMoveDocumentToTrash = { deletedDocs.add(it.id) },
                    onAddMaintenance = { _, _, _, _, _, _ -> },
                    onToggleMaintenance = {},
                    onDeleteMaintenance = {},
                    onAddExpense = { _, _, _, _, _, _, _, _ -> },
                    onDeleteExpense = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Scroll to Document Folders grid and open Car folder
        composeTestRule.onNodeWithTag("garage_vault_lazy_column")
            .performScrollToNode(hasTestTag("vault_category_folder_CAR"))
        composeTestRule.onNodeWithTag("vault_category_folder_CAR").performClick()
        composeTestRule.waitForIdle()

        // Verify Folder Header, Upload Document button, and independent Car document only
        composeTestRule.onNodeWithTag("folder_detail_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("folder_detail_title").assertIsDisplayed()
        composeTestRule.onNodeWithText("Car").assertIsDisplayed()
        composeTestRule.onNodeWithText("1 document").assertIsDisplayed()
        composeTestRule.onNodeWithTag("folder_upload_document_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("folder_doc_card_doc_car_1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Car Registration RC").assertIsDisplayed()
        composeTestRule.onNodeWithText("PDF").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_action_open_doc_car_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_action_download_doc_car_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_action_share_doc_car_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("folder_doc_card_doc_bike_1").assertDoesNotExist()

        // Tap More -> Delete -> Cancel does NOT delete; Delete confirms deletion
        composeTestRule.onNodeWithTag("folder_doc_more_doc_car_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("folder_doc_delete_menu_doc_car_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_delete_doc_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirm_delete_cancel_btn").performClick()
        composeTestRule.waitForIdle()
        assertTrue(deletedDocs.isEmpty())

        composeTestRule.onNodeWithTag("folder_doc_more_doc_car_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("folder_doc_delete_menu_doc_car_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_delete_confirm_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals(listOf("doc_car_1"), deletedDocs)

        // Return to overview and open empty Truck folder
        composeTestRule.onNodeWithTag("folder_detail_back_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("garage_vault_lazy_column")
            .performScrollToNode(hasTestTag("vault_category_folder_TRUCK"))
        composeTestRule.onNodeWithTag("vault_category_folder_TRUCK").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Truck").assertIsDisplayed()
        composeTestRule.onNodeWithText("0 documents").assertIsDisplayed()
        composeTestRule.onNodeWithTag("folder_upload_document_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("folder_empty_state").assertIsDisplayed()
        composeTestRule.onNodeWithText("No documents uploaded yet").assertIsDisplayed()
    }
}
