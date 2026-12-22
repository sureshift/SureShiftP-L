package com.sureshift.expenses.util

import com.sureshift.expenses.data.BookingStatus
import com.sureshift.expenses.data.CommissionMode
import com.sureshift.expenses.data.CostGroup
import com.sureshift.expenses.data.CostScope
import com.sureshift.expenses.data.Ownership
import com.sureshift.expenses.data.PaidBy
import com.sureshift.expenses.data.SourceKind
import com.sureshift.expenses.data.StaffRole
import com.sureshift.expenses.data.WageType

fun prettyGroup(group: CostGroup): String = when (group) {
    CostGroup.MANPOWER -> "Manpower & wages"
    CostGroup.FUEL -> "Fuel"
    CostGroup.MAINTENANCE -> "Maintenance"
    CostGroup.PERMIT_TOLL -> "Permit & toll"
    CostGroup.PACKING_MATERIAL -> "Packing material"
    CostGroup.PLATFORM_CHARGES -> "Platform charges"
    CostGroup.OFFICE -> "Office & overheads"
    CostGroup.OTHER -> "Other"
}

fun prettyScope(scope: CostScope): String = when (scope) {
    CostScope.BOOKING -> "Job cost"
    CostScope.STANDING -> "Fixed / monthly"
    CostScope.BOTH -> "Either"
}

fun prettyStatus(status: BookingStatus): String = when (status) {
    BookingStatus.ENQUIRY -> "Enquiry"
    BookingStatus.CONFIRMED -> "Confirmed"
    BookingStatus.COMPLETED -> "Completed"
    BookingStatus.CANCELLED -> "Cancelled"
}

fun prettyPaidBy(paidBy: PaidBy): String = when (paidBy) {
    PaidBy.CASH -> "Cash"
    PaidBy.UPI -> "UPI"
    PaidBy.BANK -> "Bank transfer"
    PaidBy.CREDIT -> "On credit (udhaar)"
}

fun prettyRole(role: StaffRole): String = when (role) {
    StaffRole.DRIVER -> "Driver"
    StaffRole.LABOUR -> "Labour"
    StaffRole.PACKER -> "Packer"
    StaffRole.OFFICE -> "Office"
}

fun prettyWageType(wageType: WageType): String = when (wageType) {
    WageType.MONTHLY -> "Monthly salary"
    WageType.DAILY -> "Daily rate"
    WageType.PER_JOB -> "Per job"
}

fun prettyOwnership(ownership: Ownership): String = when (ownership) {
    Ownership.OWN -> "Own vehicle"
    Ownership.MARKET -> "Market / hired"
}

fun prettyCommissionMode(mode: CommissionMode): String = when (mode) {
    CommissionMode.NONE -> "No cut taken"
    CommissionMode.ALREADY_DEDUCTED -> "App shows what I get"
    CommissionMode.PERCENT_OF_VALUE -> "Takes a percentage"
}

fun prettySourceKind(kind: SourceKind): String = when (kind) {
    SourceKind.DIRECT -> "Direct"
    SourceKind.PLATFORM -> "Platform"
}
