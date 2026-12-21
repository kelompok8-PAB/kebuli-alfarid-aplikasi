package com.kebulalfarid.management.ui.owner.components

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kebulalfarid.management.data.owner.OwnerExportResult
import java.io.File

object OwnerExportHelper {

    fun showExportFormatDialog(
        context: Context,
        reportTitle: String,
        onFormatSelected: (String) -> Unit
    ) {
        val items = arrayOf("Export Excel (.xlsx)", "Export CSV (.csv)")
        MaterialAlertDialogBuilder(context)
            .setTitle("Export $reportTitle")
            .setItems(items) { _, which ->
                onFormatSelected(if (which == 0) "xlsx" else "csv")
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    fun showExportSuccessDialog(context: Context, result: OwnerExportResult) {
        MaterialAlertDialogBuilder(context)
            .setTitle("Export Berhasil")
            .setMessage("File berhasil dibuat:\n${result.filename}\n\nTersimpan di folder Download/KebuliAlfarid.")
            .setPositiveButton("Buka File") { _, _ ->
                openExportedFile(context, result)
            }
            .setNeutralButton("Bagikan") { _, _ ->
                shareExportedFile(context, result)
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun getFileUri(context: Context, result: OwnerExportResult): Uri {
        val file = File(result.filePath)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun openExportedFile(context: Context, result: OwnerExportResult) {
        try {
            val uri = getFileUri(context, result)
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, result.mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(viewIntent, "Buka Laporan"))
        } catch (_: Exception) {
            // Jika tidak ada aplikasi pembuka Excel/CSV, langsung tawarkan Bagikan
            shareExportedFile(context, result)
        }
    }

    private fun shareExportedFile(context: Context, result: OwnerExportResult) {
        try {
            val uri = getFileUri(context, result)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = result.mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, result.filename)
                clipData = ClipData.newRawUri(result.filename, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan"))
        } catch (_: Exception) {
            Toast.makeText(context, "File tersimpan di: ${result.filePath}", Toast.LENGTH_LONG).show()
        }
    }
}
