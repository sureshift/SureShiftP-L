package com.sureshift.expenses.data

import android.content.Context
import com.sureshift.expenses.util.MonthKey
import com.sureshift.expenses.util.asDate
import com.sureshift.expenses.util.formatDay
import com.sureshift.expenses.util.toAmountInput
import kotlinx.coroutines.flow.first
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class Repository(private val context: Context, val db: AppDatabase) {

    val masters: MasterDao get() = db.masterDao()
    val bookings: BookingDao get() = db.bookingDao()
    val expenses: ExpenseDao get() = db.expenseDao()
    val reports: ReportDao get() = db.reportDao()

    /** Puts the starting sources and categories in place the first time the app runs. */
    suspend fun ensureSeed() {
        if (masters.sourceCount() == 0) Seed.sources.forEach { masters.save(it) }
        if (masters.categoryCount() == 0) Seed.categories.forEach { masters.save(it) }
    }

    /** Booking numbers look like SS-2612-004: prefix, year and month, then a count. */
    suspend fun nextBookingNo(date: LocalDate): String {
        val month = MonthKey(date.year, date.monthValue)
        val taken = bookings.pnlBetween(month.firstDay, month.lastDay).first().size
        val stamp = date.format(DateTimeFormatter.ofPattern("yyMM"))
        return "SS-$stamp-${(taken + 1).toString().padStart(3, '0')}"
    }

    /** A fresh file in the app's own storage for a bill photo. */
    fun newReceiptFile(): File {
        val dir = File(context.filesDir, "receipts").apply { mkdirs() }
        return File(dir, "receipt_${System.currentTimeMillis()}.jpg")
    }

    fun databaseFile(): File = context.getDatabasePath(AppDatabase.FILE_NAME)

    private fun exportDir(): File = File(context.cacheDir, "exports").apply { mkdirs() }

    private fun csvCell(value: Any?): String {
        val text = value?.toString().orEmpty()
        return if (text.any { it == ',' || it == '"' || it == '\n' }) {
            "\"" + text.replace("\"", "\"\"") + "\""
        } else {
            text
        }
    }

    private fun row(vararg cells: Any?): String = cells.joinToString(",") { csvCell(it) }

    /** One CSV of every job in the month with its margin worked out. */
    suspend fun exportBookingsCsv(month: MonthKey): File {
        val rows = bookings.pnlBetween(month.firstDay, month.lastDay).first()
        val file = File(exportDir(), "bookings_${month.year}_${month.month}.csv")
        file.bufferedWriter().use { out ->
            out.appendLine(
                row(
                    "Booking No", "Shift Date", "Customer", "Source", "Source Type", "Status",
                    "Job Value", "Commission", "Direct Cost", "Margin", "Margin %",
                    "Received", "Still To Come",
                )
            )
            rows.forEach { b ->
                out.appendLine(
                    row(
                        b.bookingNo, formatDay(b.shiftDateEpochDay), b.customerName,
                        b.sourceName, b.sourceKind.name, b.status.name,
                        b.amountPaise.toAmountInput(), b.commissionPaise.toAmountInput(),
                        b.directCostPaise.toAmountInput(), b.marginPaise.toAmountInput(),
                        String.format("%.1f", b.marginPercent),
                        b.receivedPaise.toAmountInput(), b.receivablePaise.toAmountInput(),
                    )
                )
            }
        }
        return file
    }

    /** One CSV of every expense in the month. */
    suspend fun exportExpensesCsv(month: MonthKey): File {
        val rows = expenses.rowsBetween(month.firstDay, month.lastDay).first()
        val file = File(exportDir(), "expenses_${month.year}_${month.month}.csv")
        file.bufferedWriter().use { out ->
            out.appendLine(
                row(
                    "Date", "Amount", "Category", "Group", "Booking No", "Vehicle",
                    "Staff", "Paid By", "Vendor", "Notes", "Has Bill Photo",
                )
            )
            rows.forEach { e ->
                out.appendLine(
                    row(
                        formatDay(e.dateEpochDay), e.amountPaise.toAmountInput(),
                        e.categoryName, e.costGroup.name, e.bookingNo.orEmpty(),
                        e.vehicleRegNo.orEmpty(), e.staffName.orEmpty(), e.paidBy.name,
                        e.vendor, e.notes, if (e.receiptPath != null) "yes" else "no",
                    )
                )
            }
        }
        return file
    }

    /** A copy of the whole database, for keeping somewhere other than this phone. */
    fun exportDatabaseCopy(): File {
        val source = databaseFile()
        val stamp = LocalDate.now().toEpochDay().asDate().toString()
        val target = File(exportDir(), "kharcha_backup_$stamp.db")
        // Checkpoint anything still in the write-ahead log before copying.
        db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { it.moveToFirst() }
        source.copyTo(target, overwrite = true)
        return target
    }
}
