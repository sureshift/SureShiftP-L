package com.sureshift.expenses.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MasterDao {
    @Upsert suspend fun save(source: Source): Long
    @Upsert suspend fun save(vehicle: Vehicle): Long
    @Upsert suspend fun save(staff: Staff): Long
    @Upsert suspend fun save(category: Category): Long

    @Delete suspend fun delete(source: Source)
    @Delete suspend fun delete(vehicle: Vehicle)
    @Delete suspend fun delete(staff: Staff)
    @Delete suspend fun delete(category: Category)

    @Query("SELECT * FROM sources ORDER BY kind, name") fun sources(): Flow<List<Source>>
    @Query("SELECT * FROM sources WHERE active = 1 ORDER BY kind, name") fun activeSources(): Flow<List<Source>>
    @Query("SELECT * FROM sources WHERE id = :id") suspend fun source(id: Long): Source?
    @Query("SELECT COUNT(*) FROM sources") suspend fun sourceCount(): Int

    @Query("SELECT * FROM vehicles ORDER BY active DESC, regNo") fun vehicles(): Flow<List<Vehicle>>
    @Query("SELECT * FROM vehicles WHERE active = 1 ORDER BY regNo") fun activeVehicles(): Flow<List<Vehicle>>

    @Query("SELECT * FROM staff ORDER BY active DESC, role, name") fun staff(): Flow<List<Staff>>
    @Query("SELECT * FROM staff WHERE active = 1 ORDER BY role, name") fun activeStaff(): Flow<List<Staff>>

    @Query("SELECT * FROM categories ORDER BY costGroup, name") fun categories(): Flow<List<Category>>
    @Query("SELECT * FROM categories WHERE active = 1 ORDER BY costGroup, name") fun activeCategories(): Flow<List<Category>>
    @Query("SELECT COUNT(*) FROM categories") suspend fun categoryCount(): Int
}

@Dao
interface BookingDao {
    @Upsert suspend fun save(booking: Booking): Long
    @Delete suspend fun delete(booking: Booking)

    @Query("SELECT * FROM bookings WHERE id = :id") suspend fun byId(id: Long): Booking?
    @Query("SELECT * FROM bookings WHERE id = :id") fun byIdFlow(id: Long): Flow<Booking?>
    @Query("SELECT COUNT(*) FROM bookings") suspend fun count(): Int

    @Query(
        """
        SELECT b.id AS bookingId, b.bookingNo AS bookingNo, b.customerName AS customerName,
               b.shiftDateEpochDay AS shiftDateEpochDay, b.status AS status,
               s.name AS sourceName, s.kind AS sourceKind,
               b.amountPaise AS amountPaise,
               CASE WHEN s.commissionMode = 'ALREADY_DEDUCTED' THEN 0
                    WHEN b.commissionOverridePaise IS NOT NULL THEN b.commissionOverridePaise
                    WHEN s.commissionMode = 'PERCENT_OF_VALUE'
                         THEN CAST(ROUND(b.amountPaise * s.commissionPercent / 100.0) AS INTEGER)
                    ELSE 0 END AS commissionPaise,
               IFNULL((SELECT SUM(e.amountPaise) FROM expenses e WHERE e.bookingId = b.id), 0) AS directCostPaise,
               b.receivedPaise AS receivedPaise, b.payoutReceived AS payoutReceived
        FROM bookings b JOIN sources s ON s.id = b.sourceId
        WHERE b.shiftDateEpochDay BETWEEN :fromDay AND :toDay
        ORDER BY b.shiftDateEpochDay DESC, b.id DESC
        """
    )
    fun pnlBetween(fromDay: Long, toDay: Long): Flow<List<BookingPnl>>

    @Query(
        """
        SELECT b.id AS bookingId, b.bookingNo AS bookingNo, b.customerName AS customerName,
               b.shiftDateEpochDay AS shiftDateEpochDay, b.status AS status,
               s.name AS sourceName, s.kind AS sourceKind,
               b.amountPaise AS amountPaise,
               CASE WHEN s.commissionMode = 'ALREADY_DEDUCTED' THEN 0
                    WHEN b.commissionOverridePaise IS NOT NULL THEN b.commissionOverridePaise
                    WHEN s.commissionMode = 'PERCENT_OF_VALUE'
                         THEN CAST(ROUND(b.amountPaise * s.commissionPercent / 100.0) AS INTEGER)
                    ELSE 0 END AS commissionPaise,
               IFNULL((SELECT SUM(e.amountPaise) FROM expenses e WHERE e.bookingId = b.id), 0) AS directCostPaise,
               b.receivedPaise AS receivedPaise, b.payoutReceived AS payoutReceived
        FROM bookings b JOIN sources s ON s.id = b.sourceId
        WHERE b.id = :id
        """
    )
    fun pnlFor(id: Long): Flow<BookingPnl?>

    @Query(
        """
        SELECT b.id AS bookingId, b.bookingNo AS bookingNo, b.customerName AS customerName,
               b.shiftDateEpochDay AS shiftDateEpochDay, b.status AS status,
               s.name AS sourceName, s.kind AS sourceKind,
               b.amountPaise AS amountPaise,
               CASE WHEN s.commissionMode = 'ALREADY_DEDUCTED' THEN 0
                    WHEN b.commissionOverridePaise IS NOT NULL THEN b.commissionOverridePaise
                    WHEN s.commissionMode = 'PERCENT_OF_VALUE'
                         THEN CAST(ROUND(b.amountPaise * s.commissionPercent / 100.0) AS INTEGER)
                    ELSE 0 END AS commissionPaise,
               IFNULL((SELECT SUM(e.amountPaise) FROM expenses e WHERE e.bookingId = b.id), 0) AS directCostPaise,
               b.receivedPaise AS receivedPaise, b.payoutReceived AS payoutReceived
        FROM bookings b JOIN sources s ON s.id = b.sourceId
        WHERE b.status <> 'CANCELLED'
          AND (b.amountPaise
               - (CASE WHEN s.commissionMode = 'ALREADY_DEDUCTED' THEN 0
                       WHEN b.commissionOverridePaise IS NOT NULL THEN b.commissionOverridePaise
                       WHEN s.commissionMode = 'PERCENT_OF_VALUE'
                            THEN CAST(ROUND(b.amountPaise * s.commissionPercent / 100.0) AS INTEGER)
                       ELSE 0 END)
               - b.receivedPaise) > 0
        ORDER BY b.shiftDateEpochDay DESC
        """
    )
    fun outstanding(): Flow<List<BookingPnl>>

    /** Jobs a driver can log an expense against: recent and not cancelled. */
    @Query(
        """
        SELECT * FROM bookings
        WHERE status <> 'CANCELLED' AND shiftDateEpochDay >= :sinceDay
        ORDER BY shiftDateEpochDay DESC
        """
    )
    fun recent(sinceDay: Long): Flow<List<Booking>>

    @Query("SELECT MAX(id) FROM bookings") suspend fun maxId(): Long?
}

@Dao
interface ExpenseDao {
    @Upsert suspend fun save(expense: Expense): Long
    @Delete suspend fun delete(expense: Expense)

    @Query("SELECT * FROM expenses WHERE id = :id") suspend fun byId(id: Long): Expense?

    @Query(
        """
        SELECT e.id AS id, e.dateEpochDay AS dateEpochDay, e.amountPaise AS amountPaise,
               c.name AS categoryName, c.costGroup AS costGroup,
               e.bookingId AS bookingId, b.bookingNo AS bookingNo,
               v.regNo AS vehicleRegNo, st.name AS staffName,
               e.paidBy AS paidBy, e.vendor AS vendor, e.notes AS notes, e.receiptPath AS receiptPath
        FROM expenses e
        JOIN categories c ON c.id = e.categoryId
        LEFT JOIN bookings b ON b.id = e.bookingId
        LEFT JOIN vehicles v ON v.id = e.vehicleId
        LEFT JOIN staff st ON st.id = e.staffId
        WHERE e.dateEpochDay BETWEEN :fromDay AND :toDay
        ORDER BY e.dateEpochDay DESC, e.id DESC
        """
    )
    fun rowsBetween(fromDay: Long, toDay: Long): Flow<List<ExpenseRow>>

    @Query(
        """
        SELECT e.id AS id, e.dateEpochDay AS dateEpochDay, e.amountPaise AS amountPaise,
               c.name AS categoryName, c.costGroup AS costGroup,
               e.bookingId AS bookingId, b.bookingNo AS bookingNo,
               v.regNo AS vehicleRegNo, st.name AS staffName,
               e.paidBy AS paidBy, e.vendor AS vendor, e.notes AS notes, e.receiptPath AS receiptPath
        FROM expenses e
        JOIN categories c ON c.id = e.categoryId
        LEFT JOIN bookings b ON b.id = e.bookingId
        LEFT JOIN vehicles v ON v.id = e.vehicleId
        LEFT JOIN staff st ON st.id = e.staffId
        WHERE e.bookingId = :bookingId
        ORDER BY e.dateEpochDay DESC, e.id DESC
        """
    )
    fun rowsForBooking(bookingId: Long): Flow<List<ExpenseRow>>
}

@Dao
interface ReportDao {
    @Query(
        """
        SELECT
          IFNULL((SELECT SUM(b.amountPaise) FROM bookings b
                  WHERE b.status = 'COMPLETED' AND b.shiftDateEpochDay BETWEEN :fromDay AND :toDay), 0) AS revenuePaise,
          IFNULL((SELECT SUM(CASE WHEN s.commissionMode = 'ALREADY_DEDUCTED' THEN 0
                                  WHEN b.commissionOverridePaise IS NOT NULL THEN b.commissionOverridePaise
                                  WHEN s.commissionMode = 'PERCENT_OF_VALUE'
                                       THEN CAST(ROUND(b.amountPaise * s.commissionPercent / 100.0) AS INTEGER)
                                  ELSE 0 END)
                  FROM bookings b JOIN sources s ON s.id = b.sourceId
                  WHERE b.status = 'COMPLETED' AND b.shiftDateEpochDay BETWEEN :fromDay AND :toDay), 0) AS commissionPaise,
          IFNULL((SELECT SUM(e.amountPaise) FROM expenses e JOIN bookings b ON b.id = e.bookingId
                  WHERE b.status <> 'CANCELLED' AND b.shiftDateEpochDay BETWEEN :fromDay AND :toDay), 0) AS jobCostPaise,
          IFNULL((SELECT SUM(e.amountPaise) FROM expenses e
                  WHERE e.bookingId IS NULL AND e.dateEpochDay BETWEEN :fromDay AND :toDay), 0) AS standingCostPaise,
          IFNULL((SELECT COUNT(*) FROM bookings b
                  WHERE b.status = 'COMPLETED' AND b.shiftDateEpochDay BETWEEN :fromDay AND :toDay), 0) AS jobs
        """
    )
    fun monthSummary(fromDay: Long, toDay: Long): Flow<MonthSummary>

    @Query(
        """
        SELECT s.id AS sourceId, s.name AS sourceName, s.kind AS sourceKind,
               COUNT(b.id) AS jobs,
               IFNULL(SUM(b.amountPaise), 0) AS revenuePaise,
               IFNULL(SUM(CASE WHEN s.commissionMode = 'ALREADY_DEDUCTED' THEN 0
                               WHEN b.commissionOverridePaise IS NOT NULL THEN b.commissionOverridePaise
                               WHEN s.commissionMode = 'PERCENT_OF_VALUE'
                                    THEN CAST(ROUND(b.amountPaise * s.commissionPercent / 100.0) AS INTEGER)
                               ELSE 0 END), 0) AS commissionPaise,
               IFNULL(SUM(IFNULL((SELECT SUM(e.amountPaise) FROM expenses e WHERE e.bookingId = b.id), 0)), 0) AS directCostPaise
        FROM sources s
        JOIN bookings b ON b.sourceId = s.id
             AND b.status = 'COMPLETED' AND b.shiftDateEpochDay BETWEEN :fromDay AND :toDay
        GROUP BY s.id
        ORDER BY revenuePaise DESC
        """
    )
    fun bySource(fromDay: Long, toDay: Long): Flow<List<SourcePnl>>

    @Query(
        """
        SELECT v.id AS vehicleId, v.regNo AS regNo,
          IFNULL((SELECT COUNT(*) FROM bookings b WHERE b.vehicleId = v.id
                  AND b.status = 'COMPLETED' AND b.shiftDateEpochDay BETWEEN :fromDay AND :toDay), 0) AS jobs,
          IFNULL((SELECT SUM(b.amountPaise) FROM bookings b WHERE b.vehicleId = v.id
                  AND b.status = 'COMPLETED' AND b.shiftDateEpochDay BETWEEN :fromDay AND :toDay), 0) AS revenuePaise,
          IFNULL((SELECT SUM(e.amountPaise) FROM expenses e JOIN bookings b ON b.id = e.bookingId
                  WHERE b.vehicleId = v.id AND b.status <> 'CANCELLED'
                  AND b.shiftDateEpochDay BETWEEN :fromDay AND :toDay), 0) AS jobCostPaise,
          IFNULL((SELECT SUM(e.amountPaise) FROM expenses e WHERE e.vehicleId = v.id AND e.bookingId IS NULL
                  AND e.dateEpochDay BETWEEN :fromDay AND :toDay), 0) AS standingCostPaise
        FROM vehicles v
        ORDER BY v.regNo
        """
    )
    fun byVehicle(fromDay: Long, toDay: Long): Flow<List<VehiclePnl>>

    @Query(
        """
        SELECT c.costGroup AS costGroup, IFNULL(SUM(e.amountPaise), 0) AS totalPaise
        FROM expenses e JOIN categories c ON c.id = e.categoryId
        WHERE e.dateEpochDay BETWEEN :fromDay AND :toDay
        GROUP BY c.costGroup
        ORDER BY totalPaise DESC
        """
    )
    fun byGroup(fromDay: Long, toDay: Long): Flow<List<GroupTotal>>

    @Query(
        """
        SELECT st.id AS staffId, st.name AS staffName, st.role AS role,
               IFNULL(SUM(e.amountPaise), 0) AS totalPaise
        FROM staff st JOIN expenses e ON e.staffId = st.id
        WHERE e.dateEpochDay BETWEEN :fromDay AND :toDay
        GROUP BY st.id
        ORDER BY totalPaise DESC
        """
    )
    fun wagesByStaff(fromDay: Long, toDay: Long): Flow<List<StaffTotal>>
}
