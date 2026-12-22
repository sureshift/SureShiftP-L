package com.sureshift.expenses.data

/**
 * First-run data. Platform sources assume the partner app shows the amount you
 * actually receive. If a platform instead lets you bill the full job value and
 * takes a percentage, switch it to "takes a percentage" in Masters.
 */
object Seed {

    val sources = listOf(
        Source(name = "Direct", kind = SourceKind.DIRECT, commissionMode = CommissionMode.NONE),
        // The partner app already shows money after their cut, so nothing is subtracted again.
        Source(name = "NoBroker", kind = SourceKind.PLATFORM, commissionMode = CommissionMode.ALREADY_DEDUCTED),
        Source(name = "Porter", kind = SourceKind.PLATFORM, commissionMode = CommissionMode.ALREADY_DEDUCTED),
    )

    val categories = listOf(
        // Manpower
        Category(name = "Labour wages", costGroup = CostGroup.MANPOWER, scope = CostScope.BOOKING),
        Category(name = "Packer wages", costGroup = CostGroup.MANPOWER, scope = CostScope.BOOKING),
        Category(name = "Driver bhatta", costGroup = CostGroup.MANPOWER, scope = CostScope.BOOKING),
        Category(name = "Monthly salary", costGroup = CostGroup.MANPOWER, scope = CostScope.STANDING),
        // Fuel
        Category(name = "Diesel / Petrol", costGroup = CostGroup.FUEL, scope = CostScope.BOTH),
        Category(name = "CNG", costGroup = CostGroup.FUEL, scope = CostScope.BOTH),
        // Maintenance
        Category(name = "Repair & servicing", costGroup = CostGroup.MAINTENANCE, scope = CostScope.BOTH),
        Category(name = "Tyres", costGroup = CostGroup.MAINTENANCE, scope = CostScope.STANDING),
        Category(name = "Battery", costGroup = CostGroup.MAINTENANCE, scope = CostScope.STANDING),
        Category(name = "Vehicle insurance", costGroup = CostGroup.MAINTENANCE, scope = CostScope.STANDING),
        Category(name = "Vehicle EMI", costGroup = CostGroup.MAINTENANCE, scope = CostScope.STANDING),
        // Permit and road
        Category(name = "Toll / FASTag", costGroup = CostGroup.PERMIT_TOLL, scope = CostScope.BOOKING),
        Category(name = "Parking", costGroup = CostGroup.PERMIT_TOLL, scope = CostScope.BOOKING),
        Category(name = "Permit & fitness", costGroup = CostGroup.PERMIT_TOLL, scope = CostScope.STANDING),
        Category(name = "PUC", costGroup = CostGroup.PERMIT_TOLL, scope = CostScope.STANDING),
        Category(name = "RTO / challan", costGroup = CostGroup.PERMIT_TOLL, scope = CostScope.BOTH),
        // Packing material
        Category(name = "Cartons", costGroup = CostGroup.PACKING_MATERIAL, scope = CostScope.BOOKING),
        Category(name = "Bubble wrap", costGroup = CostGroup.PACKING_MATERIAL, scope = CostScope.BOOKING),
        Category(name = "Stretch film", costGroup = CostGroup.PACKING_MATERIAL, scope = CostScope.BOOKING),
        Category(name = "Tape & wrap", costGroup = CostGroup.PACKING_MATERIAL, scope = CostScope.BOOKING),
        Category(name = "Wooden crate", costGroup = CostGroup.PACKING_MATERIAL, scope = CostScope.BOOKING),
        // Platform
        Category(name = "Platform commission", costGroup = CostGroup.PLATFORM_CHARGES, scope = CostScope.BOOKING),
        Category(name = "Platform penalty", costGroup = CostGroup.PLATFORM_CHARGES, scope = CostScope.BOOKING),
        // Office
        Category(name = "Office rent", costGroup = CostGroup.OFFICE, scope = CostScope.STANDING),
        Category(name = "Electricity", costGroup = CostGroup.OFFICE, scope = CostScope.STANDING),
        Category(name = "Mobile / internet", costGroup = CostGroup.OFFICE, scope = CostScope.STANDING),
        Category(name = "Marketing & ads", costGroup = CostGroup.OFFICE, scope = CostScope.STANDING),
        Category(name = "Accounting / GST", costGroup = CostGroup.OFFICE, scope = CostScope.STANDING),
        // Other
        Category(name = "Lorry hire (market vehicle)", costGroup = CostGroup.OTHER, scope = CostScope.BOOKING),
        Category(name = "Loading / unloading charges", costGroup = CostGroup.OTHER, scope = CostScope.BOOKING),
        Category(name = "Food & refreshment", costGroup = CostGroup.OTHER, scope = CostScope.BOTH),
        Category(name = "Miscellaneous", costGroup = CostGroup.OTHER, scope = CostScope.BOTH),
    )
}
