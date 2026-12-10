package com.techvehicle.app.data.repository

import com.google.firebase.firestore.FirebaseFirestoreException
import com.techvehicle.app.base.FirestoreEmulatorTestBase
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.RepairOrderEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.util.UUID

class TvaRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun saveAndObserveRepairOrder_authenticatedOwner_emitsRealtimeDocument() = runBlocking {
        val aliceUid = signInTestUser("alice_${UUID.randomUUID().toString().take(8)}@test.com")
        val repository = TvaRepository(firestore)

        val orderId = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveRepairOrder(
                RepairOrderEntity(
                    userId = aliceUid,
                    vehicleModel = "JCB 3DX Super",
                    machineType = "JCB",
                    operatingHoursOrKm = "3200 hrs",
                    symptomsSummary = "Slow boom lift under load",
                    dtcCodes = "JCB-2001",
                    confirmedFaults = "Main relief stall pressure 185 Bar",
                    repairPlanSummary = "Replace 250-bar MRV cartridge",
                    severity = "HIGH"
                )
            )
        }
        assertTrue(orderId.isNotBlank())

        val orders = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeRepairOrders(aliceUid).first { list -> list.any { it.id == orderId } }
        }
        assertTrue(orders.any { it.id == orderId && it.status == "OPEN" })

        // Verify valid transition OPEN -> RESOLVED succeeds
        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.markRepairOrderResolved(orderId)
        }
        val updated = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.getRepairOrderById(aliceUid, orderId)
        }
        assertNotNull(updated)
        assertEquals("RESOLVED", updated?.status)
    }

    @Test
    fun saveExpenseAndBookmark_authenticatedOwner_persistsInSubcollections() = runBlocking {
        val aliceUid = signInTestUser("alice_exp_${UUID.randomUUID().toString().take(8)}@test.com")
        val repository = TvaRepository(firestore)

        val expenseId = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveExpense(
                ExpenseEntity(
                    userId = aliceUid,
                    title = "Parker 250-Bar MRV Cartridge",
                    category = "Spare Parts",
                    amountInr = 15400L,
                    date = "2026-10-25",
                    vehicleName = "JCB 3DX",
                    vendor = "Boodmo OEM",
                    paymentMethod = "UPI",
                    notes = "Replaced main relief cartridge"
                )
            )
        }
        assertTrue(expenseId.isNotBlank())

        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.toggleBookmark(
                itemKey = "DOC:doc-heavy-jcb-stagev-25p",
                itemType = "MANUAL",
                title = "JCB Stage V Manual",
                subtitle = "SPN/FMI Directory"
            )
        }

        val bookmarks = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeBookmarks(aliceUid).first { it.isNotEmpty() }
        }
        assertEquals("DOC:doc-heavy-jcb-stagev-25p", bookmarks.first().itemKey)
    }

    @Test
    fun getRepairOrderById_crossUserAccess_failsWithPermissionDenied() = runBlocking {
        val aliceUid = signInTestUser("alice_iso_${UUID.randomUUID().toString().take(8)}@test.com")
        val repository = TvaRepository(firestore)
        val aliceOrderId = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveRepairOrder(
                RepairOrderEntity(
                    userId = aliceUid,
                    vehicleModel = "Tata Nexon EV Max",
                    machineType = "CAR",
                    operatingHoursOrKm = "42000 km",
                    symptomsSummary = "HV Isolation Fault",
                    dtcCodes = "P0AA6",
                    confirmedFaults = "AC compressor HV leakage",
                    repairPlanSummary = "Isolate HV compressor circuit",
                    severity = "CRITICAL"
                )
            )
        }

        signInTestUser("bob_iso_${UUID.randomUUID().toString().take(8)}@test.com")
        try {
            withTimeout(DEFAULT_TIMEOUT_MS) {
                repository.getRepairOrderById(aliceUid, aliceOrderId)
            }
            fail("Expected PERMISSION_DENIED when Bob reads Alice's repair order")
        } catch (e: FirebaseFirestoreException) {
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, e.code)
        }
    }

    @Test
    fun observeRepairOrders_unauthenticatedUser_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repository = TvaRepository(firestore)

        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeRepairOrders("unauth_target_uid").first()
            }
            fail("Expected PERMISSION_DENIED for unauthenticated listener")
        } catch (e: Exception) {
            val firestoreEx = checkNotNull(e.unwrapFirestoreException()) {
                "Expected nested FirebaseFirestoreException, got $e"
            }
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreEx.code)
        }
    }

    private companion object {
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 4000L
    }
}
