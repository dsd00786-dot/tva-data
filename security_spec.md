# Tech Vehicle Firestore Security Specification & Red Team Audit

## 1. Data Invariants
1. **Authentication Gate**: Zero unauthenticated reads or writes across all paths (`request.auth != null`).
2. **Strict Tenant Isolation**: Every user document `/users/{userId}` and subcollection document `/users/{userId}/<col>/{docId}` requires `request.auth.uid == userId` AND `data.userId == request.auth.uid`.
3. **No User Scraping**: Listing `/users` is unconditionally forbidden (`allow list: if false;`).
4. **Query Enforcer Alignment**: Every `allow list` on subcollections asserts `resource.data.userId == request.auth.uid`, forcing client queries to include `.whereEqualTo("userId", uid)`.
5. **Path & Payload Bounds**: Every path parameter satisfies `isValidId(id)` (`^[a-zA-Z0-9_\-]+$`, max 128 chars) on single-document ops, and every string/int field has strict bounds.
6. **Terminal State Locking**: `RepairOrder` transitions strictly from `'OPEN'` to `'RESOLVED'`; once `'RESOLVED'`, updates are blocked.
7. **Temporal Integrity**: `createdAt` and `updatedAt` are validated with `is timestamp && <= request.time`, and `createdAt` + `userId` are immutable on all updates.

## 2. The "Dirty Dozen" Adversarial Payloads
1. **Unauthenticated List Scrape**: `unauth.collection("users/alice_123/repair_orders").get()` -> Rejected.
2. **Cross-Tenant Read**: `bob.doc("users/alice_123/fleet_expenses/exp1").get()` -> Rejected.
3. **Unfiltered Subcollection Query**: `alice.collection("users/alice_123/repair_orders").get()` without `.where("userId", "==", "alice_123")` -> Rejected when cross-user or missing filter proof.
4. **Identity Spoofing on Create**: `alice` writes `{"userId": "bob_456", ...}` under `users/alice_123/fleet_expenses/exp1` -> Rejected (`data.userId == request.auth.uid`).
5. **Shadow / Ghost Field Injection**: `alice` adds `"isAdmin": true` to `users/alice_123` -> Rejected by `keys().hasOnly(...)`.
6. **Terminal State Re-Open**: `alice` updates a `'RESOLVED'` `RepairOrder` back to `'OPEN'` -> Rejected by `existing().status == 'OPEN'`.
7. **Immutable Timestamp Tampering**: `alice` mutates `createdAt` during `MaintenanceLog` toggle -> Rejected (`incoming().createdAt == existing().createdAt`).
8. **Future Timestamp Spoofing**: Client sends timestamp in year 2099 -> Rejected (`<= request.time`).
9. **Value Poisoning on Update**: `alice` updates `MaintenanceLog.isCompleted` with `"yes"` (string instead of bool) -> Rejected by `isValidMaintenanceLog(incoming())`.
10. **Negative / Overflow Expense**: `alice` creates `FleetExpense` with `amountInr: -500` or `999999999` -> Rejected (`amountInr >= 0 && amountInr <= 10000000`).
11. **ID Poisoning**: Document ID with spaces/colons or > 128 chars -> Rejected by `isValidId()`.
12. **Directory Enumeration on `/users`**: `alice.collection("users").get()` -> Rejected (`allow list: if false`).

## 3. Red Team Conflict Report
- `UserProfile` (`/users/{userId}`): `isValidUserProfile` wraps update, `hasOnly` blocks ghost fields, `list` disabled. **PASS**.
- `RepairOrder` (`/users/{userId}/repair_orders/{orderId}`): `isValidRepairOrder` wraps update, terminal lock `existing().status == 'OPEN'` enforced, `affectedKeys().hasOnly(['status', 'updatedAt'])`. **PASS**.
- `FleetExpense`, `VehicleDocument`, `ServiceBooking`, `BookmarkItem`: Append/delete only (`allow update: if false`), strict `hasAll` + `hasOnly` + `isValid[Entity]`. **PASS**.
- `MaintenanceLog`: `isValidMaintenanceLog` wraps update, `affectedKeys().hasOnly(['isCompleted', 'updatedAt'])`. **PASS**.
