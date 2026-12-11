package com.techvehicle.app.data.repository

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.techvehicle.app.data.firebase.OperationType
import com.techvehicle.app.data.firebase.handleFirestoreError
import com.techvehicle.app.data.local.ExpenseBudgetEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.ExpenseReportEntity
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.ManagedFuelType
import com.techvehicle.app.data.model.ManagedVehicleType
import com.techvehicle.app.data.model.VaultVehicleType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.math.roundToLong

class VehicleExpenseRepository(
    private val db: FirebaseFirestore
) {
    private fun requireUserId(): String {
        return Firebase.auth.currentUser?.uid
            ?: error("User must be signed in with Google before accessing Firestore.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeVehicles(userId: String): Flow<List<VehicleEntity>> {
        val path = "users/$userId/vehicles"
        return userDoc(userId).collection("vehicles")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    VehicleEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeFuelEntries(userId: String): Flow<List<FuelEntryEntity>> {
        val path = "users/$userId/fuel_entries"
        return userDoc(userId).collection("fuel_entries")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FuelEntryEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.dateTimeIso.ifBlank { it.date } }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeExpenseReports(userId: String): Flow<List<ExpenseReportEntity>> {
        val path = "users/$userId/expense_reports"
        return userDoc(userId).collection("expense_reports")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ExpenseReportEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun saveVehicle(vehicle: VehicleEntity): String {
        val uid = requireUserId()
        val isNew = vehicle.id.isBlank()
        val docId = vehicle.id.ifBlank { "veh_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("vehicles").document(docId)
        val safeType = VaultVehicleType.fromId(vehicle.vehicleType).id
        val safeFuel = ManagedFuelType.fromId(vehicle.fuelType).id

        try {
            if (isNew) {
                val createMap = mapOf(
                    "userId" to uid,
                    "vehicleType" to safeType,
                    "name" to vehicle.name.trim().ifBlank { "My Vehicle" }.take(100),
                    "brand" to vehicle.brand.trim().take(80),
                    "model" to vehicle.model.trim().take(80),
                    "registrationNumber" to vehicle.registrationNumber.trim().uppercase().take(40),
                    "fuelType" to safeFuel,
                    "photoUri" to vehicle.photoUri.take(1000),
                    "purchaseDate" to vehicle.purchaseDate.trim().take(20),
                    "registrationYear" to vehicle.registrationYear.trim().take(12),
                    "currentOdometerKm" to vehicle.currentOdometerKm.coerceIn(0.0, 10_000_000.0),
                    "currentEngineHours" to vehicle.currentEngineHours.coerceIn(0.0, 1_000_000.0),
                    "notes" to vehicle.notes.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createMap).await()
            } else {
                val updateMap = mapOf(
                    "vehicleType" to safeType,
                    "name" to vehicle.name.trim().ifBlank { "My Vehicle" }.take(100),
                    "brand" to vehicle.brand.trim().take(80),
                    "model" to vehicle.model.trim().take(80),
                    "registrationNumber" to vehicle.registrationNumber.trim().uppercase().take(40),
                    "fuelType" to safeFuel,
                    "photoUri" to vehicle.photoUri.take(1000),
                    "purchaseDate" to vehicle.purchaseDate.trim().take(20),
                    "registrationYear" to vehicle.registrationYear.trim().take(12),
                    "currentOdometerKm" to vehicle.currentOdometerKm.coerceIn(0.0, 10_000_000.0),
                    "currentEngineHours" to vehicle.currentEngineHours.coerceIn(0.0, 1_000_000.0),
                    "notes" to vehicle.notes.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            }
            return docId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteVehicle(vehicleId: String) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("vehicles").document(vehicleId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    suspend fun saveFuelEntry(entry: FuelEntryEntity): String {
        val uid = requireUserId()
        val isNew = entry.id.isBlank()
        val docId = entry.id.ifBlank { "fuel_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("fuel_entries").document(docId)
        val safeQty = entry.quantity.coerceIn(0.01, 100_000.0)
        val safeTotal = entry.totalCostInr.coerceIn(0.0, 10_000_000.0)
        val safePrice = (if (safeQty > 0.0) safeTotal / safeQty else entry.pricePerUnit).coerceIn(0.0, 100_000.0)
        val safeUnit = if (entry.unit in listOf("L", "KG", "kWh")) entry.unit else ManagedFuelType.fromId(entry.fuelType).defaultUnit

        try {
            if (isNew) {
                val createMap = linkedMapOf<String, Any?>(
                    "userId" to uid,
                    "vehicleId" to entry.vehicleId.take(128),
                    "vehicleName" to entry.vehicleName.ifBlank { "Vehicle" }.take(120),
                    "vehicleType" to VaultVehicleType.fromId(entry.vehicleType).id,
                    "fuelType" to ManagedFuelType.fromId(entry.fuelType).id,
                    "dateTimeIso" to entry.dateTimeIso.ifBlank { entry.date }.take(30),
                    "date" to entry.date.take(20),
                    "quantity" to safeQty,
                    "unit" to safeUnit,
                    "totalCostInr" to safeTotal,
                    "pricePerUnit" to safePrice,
                    "odometerKm" to entry.odometerKm?.coerceIn(0.0, 10_000_000.0),
                    "engineHours" to entry.engineHours?.coerceIn(0.0, 1_000_000.0),
                    "stationName" to entry.stationName.trim().take(120),
                    "paymentMethod" to entry.paymentMethod.ifBlank { "UPI" }.take(60),
                    "isFullTank" to entry.isFullTank,
                    "receiptUri" to entry.receiptUri.take(1000),
                    "notes" to entry.notes.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            } else {
                val updateMap = linkedMapOf<String, Any?>(
                    "vehicleId" to entry.vehicleId.take(128),
                    "vehicleName" to entry.vehicleName.ifBlank { "Vehicle" }.take(120),
                    "vehicleType" to VaultVehicleType.fromId(entry.vehicleType).id,
                    "fuelType" to ManagedFuelType.fromId(entry.fuelType).id,
                    "dateTimeIso" to entry.dateTimeIso.ifBlank { entry.date }.take(30),
                    "date" to entry.date.take(20),
                    "quantity" to safeQty,
                    "unit" to safeUnit,
                    "totalCostInr" to safeTotal,
                    "pricePerUnit" to safePrice,
                    "odometerKm" to (entry.odometerKm?.coerceIn(0.0, 10_000_000.0) ?: FieldValue.delete()),
                    "engineHours" to (entry.engineHours?.coerceIn(0.0, 1_000_000.0) ?: FieldValue.delete()),
                    "stationName" to entry.stationName.trim().take(120),
                    "paymentMethod" to entry.paymentMethod.ifBlank { "UPI" }.take(60),
                    "isFullTank" to entry.isFullTank,
                    "receiptUri" to entry.receiptUri.take(1000),
                    "notes" to entry.notes.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            }
            return docId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteFuelEntry(entryId: String) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("fuel_entries").document(entryId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    suspend fun updateExpense(expense: ExpenseEntity) {
        val uid = requireUserId()
        require(expense.id.isNotBlank()) { "Expense ID required for update." }
        val docRef = userDoc(uid).collection("fleet_expenses").document(expense.id)
        val exact = expense.effectiveAmountInr.coerceIn(0.0, 10_000_000.0)
        val rounded = exact.roundToLong().coerceIn(0L, 10_000_000L)
        val safeType = when (expense.transactionType.trim().uppercase()) {
            "INCOME" -> "INCOME"
            "TRANSFER" -> "TRANSFER"
            else -> "EXPENSE"
        }
        val safeCurrency = expense.currencyCode.trim().uppercase().ifBlank { "INR" }.take(10)
        val safeTags = expense.tags.map { it.trim().take(32) }.filter { it.isNotBlank() }.distinct().take(12)
        val safeAccount = expense.accountName.trim().ifBlank { expense.paymentMethod.ifBlank { "UPI" } }.take(60)
        val safeToAccount = expense.toAccountName.trim().take(60)
        val updateMap = mapOf(
            "vehicleId" to expense.vehicleId.take(128),
            "title" to expense.title.ifBlank { "Workshop Expense" }.take(160),
            "category" to expense.category.ifBlank { "Other Expenses" }.take(80),
            "amountInr" to rounded,
            "exactAmountInr" to exact,
            "date" to expense.date.take(40),
            "vehicleName" to expense.vehicleName.ifBlank { "Fleet Vehicle" }.take(120),
            "vendor" to expense.vendor.ifBlank { "Workshop Vendor" }.take(120),
            "invoiceNumber" to expense.invoiceNumber.take(80),
            "receiptUri" to expense.receiptUri.take(1000),
            "paymentMethod" to expense.paymentMethod.ifBlank { safeAccount }.take(60),
            "transactionType" to safeType,
            "currencyCode" to safeCurrency,
            "tags" to safeTags,
            "accountName" to safeAccount,
            "toAccountName" to safeToAccount,
            "notes" to expense.notes.take(500),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.update(updateMap).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    fun observeExpenseBudgets(userId: String): Flow<List<ExpenseBudgetEntity>> {
        val path = "users/$userId/expense_budgets"
        return userDoc(userId).collection("expense_budgets")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ExpenseBudgetEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun saveExpenseBudget(budget: ExpenseBudgetEntity): String {
        val uid = requireUserId()
        val isNew = budget.id.isBlank()
        val docId = budget.id.ifBlank { "bdg_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("expense_budgets").document(docId)
        val safeCategory = budget.category.trim().ifBlank { "ALL" }.take(80)
        val safeLimit = budget.monthlyLimitInr.coerceIn(1.0, 100_000_000.0)
        val safeMonth = budget.monthKey.trim().ifBlank { "ALL" }.take(20)
        try {
            if (isNew) {
                val createMap = mapOf(
                    "userId" to uid,
                    "category" to safeCategory,
                    "monthlyLimitInr" to safeLimit,
                    "monthKey" to safeMonth,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createMap).await()
            } else {
                val updateMap = mapOf(
                    "category" to safeCategory,
                    "monthlyLimitInr" to safeLimit,
                    "monthKey" to safeMonth,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            }
            return docId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteExpenseBudget(budgetId: String) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("expense_budgets").document(budgetId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    suspend fun saveExpenseReport(report: ExpenseReportEntity): String {
        val uid = requireUserId()
        val docId = report.id.ifBlank { "rpt_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("expense_reports").document(docId)
        val createMap = mapOf(
            "userId" to uid,
            "vehicleId" to report.vehicleId.ifBlank { "ALL_VEHICLES" }.take(128),
            "vehicleLabel" to report.vehicleLabel.ifBlank { "All Vehicles" }.take(120),
            "periodType" to report.periodType.ifBlank { "MONTHLY" }.take(40),
            "startDate" to report.startDate.take(20),
            "endDate" to report.endDate.take(20),
            "totalAmountInr" to report.totalAmountInr.coerceIn(0.0, 100_000_000.0),
            "fuelCount" to report.fuelCount.coerceIn(0, 100_000),
            "expenseCount" to report.expenseCount.coerceIn(0, 100_000),
            "fileName" to report.fileName.ifBlank { "expense_report.pdf" }.take(160),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.set(createMap).await()
            return docId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    fun observeAutomobileExpenses(userId: String): Flow<List<ExpenseEntity>> {
        val path = "users/$userId/expenses"
        return userDoc(userId).collection("expenses")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ExpenseEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.date.ifBlank { it.createdAt?.toString() ?: "" } }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun saveAutomobileExpense(expense: ExpenseEntity, odometerKm: Double? = null, vehicleType: String = ""): String {
        val uid = requireUserId()
        val docId = expense.id.ifBlank { "exp_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("expenses").document(docId)
        val exact = expense.effectiveAmountInr.coerceIn(0.0, 10_000_000.0)
        val createMap = linkedMapOf<String, Any?>(
            "userId" to uid,
            "id" to docId,
            "category" to expense.category.ifBlank { "Fuel" }.take(80),
            "amount" to exact,
            "amountInr" to exact.roundToLong(),
            "odometerKm" to odometerKm?.coerceIn(0.0, 10_000_000.0),
            "vehicleType" to vehicleType.take(40),
            "vehicleId" to expense.vehicleId.take(128),
            "vehicleName" to expense.vehicleName.take(120),
            "title" to expense.title.ifBlank { expense.category }.take(160),
            "notes" to expense.notes.take(500),
            "date" to expense.date.take(40),
            "timestamp" to FieldValue.serverTimestamp(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }

        try {
            docRef.set(createMap).await()
            return docId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }
}
