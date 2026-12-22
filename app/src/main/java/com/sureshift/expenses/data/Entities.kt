package com.sureshift.expenses.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Where the job came from. Platform jobs carry a commission. */
enum class SourceKind { DIRECT, PLATFORM }

enum class BookingStatus { ENQUIRY, CONFIRMED, COMPLETED, CANCELLED }

/** Broad buckets used for grouping in reports. */
enum class CostGroup { MANPOWER, FUEL, MAINTENANCE, PERMIT_TOLL, PACKING_MATERIAL, PLATFORM_CHARGES, OFFICE, OTHER }

/**
 * BOOKING  - belongs to one job (toll, labour for that shift, packing material)
 * STANDING - belongs to the month, not a job (salary, insurance, permit, EMI, rent)
 * BOTH     - can be either (fuel, repairs)
 */
enum class CostScope { BOOKING, STANDING, BOTH }

enum class PaidBy { CASH, UPI, BANK, CREDIT }

enum class StaffRole { DRIVER, LABOUR, PACKER, OFFICE }

enum class WageType { MONTHLY, DAILY, PER_JOB }

enum class Ownership { OWN, MARKET }

@Entity(tableName = "sources", indices = [Index(value = ["name"], unique = true)])
data class Source(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kind: SourceKind = SourceKind.PLATFORM,
    /** Commission the platform keeps, as a percentage of the job value. */
    val commissionPercent: Double = 0.0,
    val active: Boolean = true,
)

@Entity(tableName = "vehicles", indices = [Index(value = ["regNo"], unique = true)])
data class Vehicle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val regNo: String,
    val model: String = "",
    val ownership: Ownership = Ownership.OWN,
    val active: Boolean = true,
)

@Entity(tableName = "staff")
data class Staff(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val role: StaffRole = StaffRole.LABOUR,
    val wageType: WageType = WageType.PER_JOB,
    /** Monthly salary, daily rate or per-job rate, in paise. */
    val wagePaise: Long = 0,
    val active: Boolean = true,
)

@Entity(tableName = "categories", indices = [Index(value = ["name"], unique = true)])
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val costGroup: CostGroup = CostGroup.OTHER,
    val scope: CostScope = CostScope.BOTH,
    val active: Boolean = true,
)

@Entity(
    tableName = "bookings",
    indices = [
        Index("sourceId"), Index("vehicleId"), Index("driverId"),
        Index("shiftDateEpochDay"), Index(value = ["bookingNo"], unique = true),
    ],
    foreignKeys = [
        ForeignKey(Source::class, ["id"], ["sourceId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(Vehicle::class, ["id"], ["vehicleId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(Staff::class, ["id"], ["driverId"], onDelete = ForeignKey.SET_NULL),
    ],
)
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookingNo: String,
    val customerName: String,
    val customerPhone: String = "",
    val fromAddress: String = "",
    val toAddress: String = "",
    val shiftDateEpochDay: Long,
    val sourceId: Long,
    val vehicleId: Long? = null,
    val driverId: Long? = null,
    /** Total job value agreed with the customer or the platform, in paise. */
    val amountPaise: Long = 0,
    /** Set only to override the commission worked out from the source percentage. */
    val commissionOverridePaise: Long? = null,
    /** Money actually collected so far, in paise. */
    val receivedPaise: Long = 0,
    /** For platform jobs: has the platform settled its payout. */
    val payoutReceived: Boolean = false,
    val status: BookingStatus = BookingStatus.CONFIRMED,
    val notes: String = "",
)

@Entity(
    tableName = "expenses",
    indices = [Index("categoryId"), Index("bookingId"), Index("vehicleId"), Index("staffId"), Index("dateEpochDay")],
    foreignKeys = [
        ForeignKey(Category::class, ["id"], ["categoryId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(Booking::class, ["id"], ["bookingId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(Vehicle::class, ["id"], ["vehicleId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(Staff::class, ["id"], ["staffId"], onDelete = ForeignKey.SET_NULL),
    ],
)
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val amountPaise: Long,
    val categoryId: Long,
    /** Null means a standing cost that is not tied to any single job. */
    val bookingId: Long? = null,
    val vehicleId: Long? = null,
    val staffId: Long? = null,
    val paidBy: PaidBy = PaidBy.CASH,
    val vendor: String = "",
    val notes: String = "",
    /** Absolute path of the bill photo inside the app's own storage. */
    val receiptPath: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
