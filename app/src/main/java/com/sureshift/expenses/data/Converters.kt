package com.sureshift.expenses.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter fun sourceKindFrom(v: String?) = v?.let { SourceKind.valueOf(it) }
    @TypeConverter fun sourceKindTo(v: SourceKind?) = v?.name

    @TypeConverter fun commissionModeFrom(v: String?) = v?.let { CommissionMode.valueOf(it) }
    @TypeConverter fun commissionModeTo(v: CommissionMode?) = v?.name

    @TypeConverter fun bookingStatusFrom(v: String?) = v?.let { BookingStatus.valueOf(it) }
    @TypeConverter fun bookingStatusTo(v: BookingStatus?) = v?.name

    @TypeConverter fun costGroupFrom(v: String?) = v?.let { CostGroup.valueOf(it) }
    @TypeConverter fun costGroupTo(v: CostGroup?) = v?.name

    @TypeConverter fun costScopeFrom(v: String?) = v?.let { CostScope.valueOf(it) }
    @TypeConverter fun costScopeTo(v: CostScope?) = v?.name

    @TypeConverter fun paidByFrom(v: String?) = v?.let { PaidBy.valueOf(it) }
    @TypeConverter fun paidByTo(v: PaidBy?) = v?.name

    @TypeConverter fun staffRoleFrom(v: String?) = v?.let { StaffRole.valueOf(it) }
    @TypeConverter fun staffRoleTo(v: StaffRole?) = v?.name

    @TypeConverter fun wageTypeFrom(v: String?) = v?.let { WageType.valueOf(it) }
    @TypeConverter fun wageTypeTo(v: WageType?) = v?.name

    @TypeConverter fun ownershipFrom(v: String?) = v?.let { Ownership.valueOf(it) }
    @TypeConverter fun ownershipTo(v: Ownership?) = v?.name
}
