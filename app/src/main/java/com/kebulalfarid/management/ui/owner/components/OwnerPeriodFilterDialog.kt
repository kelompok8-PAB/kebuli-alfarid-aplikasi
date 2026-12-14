package com.kebulalfarid.management.ui.owner.components

import android.app.DatePickerDialog
import android.content.Context
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kebulalfarid.management.data.owner.OwnerPeriodFilter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object OwnerPeriodFilterDialog {

    fun show(
        context: Context,
        current: OwnerPeriodFilter,
        onSelected: (OwnerPeriodFilter) -> Unit
    ) {
        val options = arrayOf(
            "Filter Tanggal Tertentu",
            "Filter Bulan & Tahun",
            "Filter Tahun",
            "Filter Rentang Tanggal",
            "Semua Periode",
            "Reset ke Default (Bulan Ini)"
        )

        MaterialAlertDialogBuilder(context)
            .setTitle("Filter Periode Laporan")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> pickSingleDate(context, onSelected)
                    1 -> pickMonthYear(context, onSelected)
                    2 -> pickYear(context, onSelected)
                    3 -> pickDateRange(context, onSelected)
                    4 -> onSelected(
                        OwnerPeriodFilter(
                            filterType = "all",
                            month = null,
                            displayLabel = "Semua Periode"
                        )
                    )
                    5 -> onSelected(OwnerPeriodFilter.defaultMonth())
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun pickSingleDate(context: Context, onSelected: (OwnerPeriodFilter) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply { set(year, month, day) }
                val apiDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(picked.time)
                val label = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(picked.time)
                onSelected(
                    OwnerPeriodFilter(
                        filterType = "date",
                        date = apiDate,
                        month = null,
                        displayLabel = label
                    )
                )
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun pickMonthYear(context: Context, onSelected: (OwnerPeriodFilter) -> Unit) {
        val cal = Calendar.getInstance()
        val months = arrayOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        val currentYear = cal.get(Calendar.YEAR)
        val years = (currentYear - 3..currentYear + 1).map { it.toString() }.toTypedArray()

        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val tvMonth = TextView(context).apply { text = "Pilih Bulan" }
        val spMonth = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, months)
            setSelection(cal.get(Calendar.MONTH))
        }
        val tvYear = TextView(context).apply {
            text = "Pilih Tahun"
            setPadding(0, 20, 0, 0)
        }
        val spYear = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, years)
            setSelection(years.indexOf(currentYear.toString()).coerceAtLeast(0))
        }

        layout.addView(tvMonth)
        layout.addView(spMonth)
        layout.addView(tvYear)
        layout.addView(spYear)

        MaterialAlertDialogBuilder(context)
            .setTitle("Filter Bulan & Tahun")
            .setView(layout)
            .setPositiveButton("Terapkan") { _, _ ->
                val mIdx = spMonth.selectedItemPosition + 1
                val yVal = years[spYear.selectedItemPosition].toInt()
                val apiMonth = "%04d-%02d".format(yVal, mIdx)
                onSelected(
                    OwnerPeriodFilter(
                        filterType = "month",
                        month = apiMonth,
                        displayLabel = "${months[mIdx - 1]} $yVal"
                    )
                )
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun pickYear(context: Context, onSelected: (OwnerPeriodFilter) -> Unit) {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (currentYear - 4..currentYear + 1).map { it.toString() }.toTypedArray()
        MaterialAlertDialogBuilder(context)
            .setTitle("Pilih Tahun")
            .setItems(years) { _, idx ->
                val y = years[idx].toInt()
                onSelected(
                    OwnerPeriodFilter(
                        filterType = "year",
                        month = null,
                        year = y,
                        displayLabel = "Tahun $y"
                    )
                )
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun pickDateRange(context: Context, onSelected: (OwnerPeriodFilter) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, sYear, sMonth, sDay ->
                val startCal = Calendar.getInstance().apply { set(sYear, sMonth, sDay) }
                val startApi = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(startCal.time)
                val startLabel = SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(startCal.time)

                DatePickerDialog(
                    context,
                    { _, eYear, eMonth, eDay ->
                        val endCal = Calendar.getInstance().apply { set(eYear, eMonth, eDay) }
                        val endApi = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(endCal.time)
                        val endLabel = SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(endCal.time)
                        onSelected(
                            OwnerPeriodFilter(
                                filterType = "range",
                                month = null,
                                startDate = startApi,
                                endDate = endApi,
                                displayLabel = "$startLabel - $endLabel"
                            )
                        )
                    },
                    sYear,
                    sMonth,
                    sDay
                ).apply { setTitle("Pilih Tanggal Akhir") }.show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            1
        ).apply { setTitle("Pilih Tanggal Awal") }.show()
    }
}
