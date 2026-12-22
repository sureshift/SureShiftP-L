package com.sureshift.expenses.data

/** One job with its money worked out. Margin = value - commission - direct costs. */
data class BookingPnl(
    val bookingId: Long,
    val bookingNo: String,
    val customerName: String,
    val shiftDateEpochDay: Long,
    val status: BookingStatus,
    val sourceName: String,
    val sourceKind: SourceKind,
    val amountPaise: Long,
    val commissionPaise: Long,
    val directCostPaise: Long,
    val receivedPaise: Long,
    val payoutReceived: Boolean,
) {
    val marginPaise: Long get() = amountPaise - commissionPaise - directCostPaise
    val marginPercent: Double
        get() = if (amountPaise == 0L) 0.0 else marginPaise * 100.0 / amountPaise
    /** Money still to come in on this job. */
    val receivablePaise: Long get() = amountPaise - commissionPaise - receivedPaise
}

/** Company-level totals for one month. */
data class MonthSummary(
    val revenuePaise: Long,
    val commissionPaise: Long,
    val jobCostPaise: Long,
    val standingCostPaise: Long,
    val jobs: Int,
) {
    /** What the jobs themselves earned, before monthly fixed costs. */
    val grossMarginPaise: Long get() = revenuePaise - commissionPaise - jobCostPaise
    val netProfitPaise: Long get() = grossMarginPaise - standingCostPaise
    val grossMarginPercent: Double
        get() = if (revenuePaise == 0L) 0.0 else grossMarginPaise * 100.0 / revenuePaise
    val netProfitPercent: Double
        get() = if (revenuePaise == 0L) 0.0 else netProfitPaise * 100.0 / revenuePaise
}

data class SourcePnl(
    val sourceId: Long,
    val sourceName: String,
    val sourceKind: SourceKind,
    val jobs: Int,
    val revenuePaise: Long,
    val commissionPaise: Long,
    val directCostPaise: Long,
) {
    val marginPaise: Long get() = revenuePaise - commissionPaise - directCostPaise
    val marginPercent: Double
        get() = if (revenuePaise == 0L) 0.0 else marginPaise * 100.0 / revenuePaise
    val avgJobValuePaise: Long get() = if (jobs == 0) 0 else revenuePaise / jobs
}

data class VehiclePnl(
    val vehicleId: Long,
    val regNo: String,
    val jobs: Int,
    val revenuePaise: Long,
    val jobCostPaise: Long,
    val standingCostPaise: Long,
) {
    val totalCostPaise: Long get() = jobCostPaise + standingCostPaise
    val contributionPaise: Long get() = revenuePaise - totalCostPaise
}

data class GroupTotal(
    val costGroup: CostGroup,
    val totalPaise: Long,
)

/** An expense joined to the names it refers to, for list screens. */
data class ExpenseRow(
    val id: Long,
    val dateEpochDay: Long,
    val amountPaise: Long,
    val categoryName: String,
    val costGroup: CostGroup,
    val bookingId: Long?,
    val bookingNo: String?,
    val vehicleRegNo: String?,
    val staffName: String?,
    val paidBy: PaidBy,
    val vendor: String,
    val notes: String,
    val receiptPath: String?,
)

/** Wages paid to one person over a period. */
data class StaffTotal(
    val staffId: Long,
    val staffName: String,
    val role: StaffRole,
    val totalPaise: Long,
)
