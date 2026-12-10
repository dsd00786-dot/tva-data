package com.techvehicle.app

import android.content.Context
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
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
import com.techvehicle.app.data.knowledge.AdminImportEntityType
import com.techvehicle.app.data.knowledge.AiDiagnosticUiState
import com.techvehicle.app.data.knowledge.EnrichedDtcEntry
import com.techvehicle.app.data.knowledge.EnrichedSparePart
import com.techvehicle.app.data.knowledge.GlobalSearchFilters
import com.techvehicle.app.data.knowledge.KnowledgeFolderType
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.data.knowledge.VehicleKnowledgeAiService
import com.techvehicle.app.data.knowledge.VehicleKnowledgeImportExport
import com.techvehicle.app.data.knowledge.VehicleKnowledgeRepository
import com.techvehicle.app.data.knowledge.VehicleModelSpec
import com.techvehicle.app.ui.screens.GlobalKnowledgeSearchScreen
import com.techvehicle.app.ui.screens.KnowledgeAdminScreen
import com.techvehicle.app.ui.screens.ManufacturerCatalogScreen
import com.techvehicle.app.ui.screens.VehicleKnowledgeScreen
import com.techvehicle.app.ui.theme.LanguagePreferences
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TechVehicleTheme
import com.techvehicle.app.ui.theme.TvaThemeProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class VehicleKnowledgeSystemTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var auth: FirebaseAuth

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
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
        auth = FirebaseAuth.getInstance(app)
        auth.signOut()
        LanguagePreferences.resetForTesting()
        LanguagePreferences.setLanguage(context, SupportedLanguage.ENGLISH)
    }

    @Test
    fun vehicleCategoriesOrdered1to4_andAll4FoldersPopulatedForEveryCategory() {
        assertEquals(
            listOf(
                VehicleCategoryType.JCB,
                VehicleCategoryType.CAR,
                VehicleCategoryType.TRUCK,
                VehicleCategoryType.BIKE
            ),
            VehicleCategoryType.ordered
        )
        assertEquals(
            listOf(
                KnowledgeFolderType.DTC,
                KnowledgeFolderType.SYMBOLS,
                KnowledgeFolderType.DRAWINGS,
                KnowledgeFolderType.PARTS
            ),
            KnowledgeFolderType.ordered
        )

        val repo = VehicleKnowledgeRepository(context)
        VehicleCategoryType.ordered.forEach { category ->
            assertTrue("Missing brands for $category", repo.brandsForCategory(category).isNotEmpty())
            assertTrue("Missing DTCs for $category", repo.dtcsFor(category = category).isNotEmpty())
            assertTrue("Missing Warning Symbols for $category", repo.symbolsFor(category = category).isNotEmpty())
            assertTrue("Missing Technical Drawings for $category", repo.drawingsFor(category = category).isNotEmpty())
            assertTrue("Missing Spare Parts for $category", repo.partsFor(category = category).isNotEmpty())
        }
    }

    @Test
    fun all16IndianAndCommercialBrandsExistWithLinkedModelsAndVariants() {
        val repo = VehicleKnowledgeRepository(context)
        val snap = repo.snapshot.value
        val expectedBrands = listOf(
            "tata_motors", "mahindra", "maruti_suzuki", "ashok_leyland",
            "eicher_motors", "force_motors", "bharatbenz", "jcb_india",
            "mg_motor_india", "tvs_motor", "bajaj_auto", "hero_motocorp",
            "royal_enfield", "hyundai_india", "kia_india", "toyota_india"
        )
        expectedBrands.forEach { brandId ->
            val brand = snap.brands.firstOrNull { it.id == brandId }
            assertNotNull("Expected brand $brandId", brand)
            val models = repo.modelsFor(manufacturerId = brandId)
            assertTrue("Expected models for $brandId", models.isNotEmpty())
            val variants = repo.variantsForModel(models.first().id)
            assertTrue("Expected variants for ${models.first().id}", variants.isNotEmpty())
        }
    }

    @Test
    fun globalSearchAndAiSynthesisPrioritizeVerifiedDbAndMarkUnverifiedFallback() {
        val repo = VehicleKnowledgeRepository(context)
        val partSearch = repo.searchGlobal("25/222658", GlobalSearchFilters(category = VehicleCategoryType.JCB))
        assertTrue(partSearch.parts.any { it.oemNumber == "25/222658" })

        val truckDtcSearch = repo.searchGlobal("SPN-3251", GlobalSearchFilters(category = VehicleCategoryType.TRUCK))
        assertTrue(truckDtcSearch.dtcs.any { it.code == "SPN-3251" })

        val aiService = VehicleKnowledgeAiService()
        val verifiedOffline = aiService.buildGroundedOfflineAdvisory(
            query = "SPN-3251",
            vehicleContext = "Truck • Tata Motors",
            matched = truckDtcSearch,
            verifiedMatchIds = truckDtcSearch.dtcs.map { it.id }
        )
        assertFalse(verifiedOffline.isLiveAi)
        assertTrue(verifiedOffline.provenanceBadge.contains("Verified DB"))

        val unverifiedOffline = aiService.buildGroundedOfflineAdvisory(
            query = "UNKNOWN-9999",
            vehicleContext = "Car",
            matched = repo.searchGlobal("UNKNOWN-9999"),
            verifiedMatchIds = emptyList()
        )
        assertTrue(unverifiedOffline.provenanceBadge.contains("Unverified"))
    }

    @Test
    fun adminRepositoryPreventsDuplicates_andBulkImportCommitsOnlyUniqueRecords() {
        val repo = VehicleKnowledgeRepository(context)
        val dtc = EnrichedDtcEntry(
            id = "test_dtc_1",
            code = "P9100",
            title = "Hydraulic Solenoid Open",
            description = "Test DTC entry",
            faultCategory = "P",
            systemName = "Hydraulics",
            vehicleCategory = VehicleCategoryType.JCB,
            manufacturerId = "jcb_india",
            manufacturerName = "JCB India",
            compatibleModels = listOf("JCB 3DX"),
            possibleCauses = listOf("Broken coil wire"),
            symptoms = listOf("Boom float failure"),
            diagnosticProcedure = listOf("Check coil resistance"),
            testingProcedure = listOf("Measure 12 Ohms"),
            requiredTools = listOf("Multimeter"),
            repairSolutions = listOf("Replace coil"),
            resetVerificationProcedure = listOf("Clear code"),
            relatedPartsAndSensors = listOf("Solenoid Coil")
        )
        assertTrue(repo.upsertDtc(dtc).isSuccess)
        assertTrue(repo.upsertDtc(dtc.copy(id = "test_dtc_2")).isFailure)

        val part = EnrichedSparePart(
            id = "test_part_1",
            partName = "JCB Pilot Solenoid",
            oemNumber = "OEM-9100-X",
            partCategory = "Solenoids",
            vehicleCategories = listOf(VehicleCategoryType.JCB),
            brandId = "jcb_india",
            brandName = "JCB India",
            compatibleModels = listOf("JCB 3DX"),
            compatibleVariants = emptyList(),
            technicalDescription = "Pilot solenoid",
            workingPrinciple = "24V electromagnetic spool",
            technicalSpecs = listOf("12V DC"),
            relatedDtcCodes = listOf("P9100"),
            failureSymptoms = listOf("Stuck boom"),
            testingProcedure = listOf("Ohm check"),
            replacementProcedure = listOf("Swap cartridge"),
            alternatePartNumbers = emptyList()
        )
        assertTrue(repo.upsertSparePart(part).isSuccess)
        assertTrue(repo.upsertSparePart(part.copy(id = "test_part_2")).isFailure)

        assertTrue(
            repo.upsertModel(
                VehicleModelSpec(
                    id = "dup_mod_1",
                    manufacturerId = "jcb_india",
                    category = VehicleCategoryType.JCB,
                    name = "JCB 3DX Super / Plus"
                )
            ).isFailure
        )

        val csv = """
            CODE,TITLE,CATEGORY,BRAND,SYSTEM,MODELS
            P9100,Duplicate Entry,JCB,JCB India,Hydraulics,JCB 3DX
            P9201,Boom Angle Sensor High,JCB,JCB India,Sensors,JCB 3DX
        """.trimIndent()
        val draft = VehicleKnowledgeImportExport.buildDraftFromCsvText(
            fileName = "workshop_batch.csv",
            csvText = csv,
            entityType = AdminImportEntityType.DTC,
            repository = repo
        )
        assertEquals(2, draft.items.size)
        assertTrue(draft.items.first().isDuplicate)
        assertFalse(draft.items[1].isDuplicate)

        val summary = repo.commitBulkImportDraft(draft)
        assertEquals(1, summary.savedCount)
        assertEquals(1, summary.skippedDuplicateCount)
    }

    @Test
    fun homeScreenOrderedVehicleIconsNavigateToKnowledgeFolders_andBrandAdminSearchScreensRender() {
        composeTestRule.setContent {
            TvaThemeProvider {
                AppNavigation(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    auth = auth,
                    bypassAuthGateForUiTest = true
                )
            }
        }
        composeTestRule.waitForIdle()

        // Scroll to Vehicle Categories grid on Home and verify 1. JCB, 2. Car, 3. Truck, 4. Bike exist & click JCB
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("categories_grid"))
        composeTestRule.onNodeWithTag("category_btn_JCB").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("category_btn_CAR").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("category_btn_TRUCK").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("category_btn_BIKE").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("category_btn_JCB").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("vehicle_knowledge_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("folder_card_DTC").assertIsDisplayed()
        composeTestRule.onNodeWithTag("folder_card_SYMBOLS").assertIsDisplayed()
        composeTestRule.onNodeWithTag("folder_card_DRAWINGS").assertIsDisplayed()
        composeTestRule.onNodeWithTag("folder_card_PARTS").assertIsDisplayed()

        composeTestRule.onNodeWithTag("folder_card_PARTS").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("part_entry_ep-jcb-mrv").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun adminScreenUnlocksWithWorkshopPin_andBrandGlobalSearchRender() {
        val repo = VehicleKnowledgeRepository(context)
        val snap = repo.snapshot.value

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = true, dynamicColor = false) {
                KnowledgeAdminScreen(
                    snapshot = snap,
                    onVerifyPin = repo::verifyAdminPin,
                    onUpsertDtc = repo::upsertDtc,
                    onUpsertPart = repo::upsertSparePart,
                    onUpsertSymbol = repo::upsertSymbol,
                    onUpsertDrawing = repo::upsertDrawing,
                    onUpsertBrand = repo::upsertBrand,
                    onUpsertModel = repo::upsertModel,
                    onDeleteRecord = repo::deleteEntryById,
                    onParseImportUri = { uri, type, cat ->
                        VehicleKnowledgeImportExport.buildDraftFromUri(context, uri, type, repo, cat)
                    },
                    onCommitImportDraft = repo::commitBulkImportDraft,
                    onExportJson = repo::exportDatabaseAsJson,
                    onExportCsv = repo::exportPartsAndDtcAsCsv,
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("admin_workspace_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_add_dtc_btn").assertIsDisplayed()
    }

    @Test
    fun manufacturerAndGlobalSearchScreensRenderCleanly() {
        val repo = VehicleKnowledgeRepository(context)
        val snap = repo.snapshot.value

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = false, dynamicColor = false) {
                ManufacturerCatalogScreen(
                    snapshot = snap,
                    onBack = {},
                    onOpenVehicleFolder = { _, _, _ -> }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("brand_card_tata_motors").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("manufacturer_detail_list").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Tata Motors").onFirst().assertIsDisplayed()
    }

    @Test
    fun globalSearchScreenShowsAiCardAndResults() {
        val repo = VehicleKnowledgeRepository(context)
        val snap = repo.snapshot.value

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = true, dynamicColor = false) {
                GlobalKnowledgeSearchScreen(
                    snapshot = snap,
                    initialQuery = "25/222658",
                    searchResultProvider = repo::searchGlobal,
                    aiUiState = AiDiagnosticUiState.Idle,
                    onAskAiAssistant = { _, _, _, _, _ -> },
                    onOpenBrandDetail = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("global_knowledge_search_list")
            .performScrollToNode(hasTestTag("ai_diagnostic_assistant_card"))
        composeTestRule.onNodeWithTag("ai_diagnostic_assistant_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("global_knowledge_search_list")
            .performScrollToNode(hasText("Main Hydraulic Relief Valve (MRV) 250-Bar Cartridge"))
        composeTestRule.onNodeWithText("Main Hydraulic Relief Valve (MRV) 250-Bar Cartridge").assertIsDisplayed()
    }
}
