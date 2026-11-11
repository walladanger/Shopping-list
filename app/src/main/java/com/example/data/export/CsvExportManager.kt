package com.example.data.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.model.ShoppingItem
import java.io.File
import java.io.FileWriter

object CsvExportManager {

    fun generateCsvContent(items: List<ShoppingItem>): String {
        val sb = StringBuilder()
        // Header
        sb.append("Item Name,Category,Quantity,Unit,Weight (oz),Price ($),Price/Oz ($),Price/Lb ($),Store,Status,Favorite,Notes\n")

        for (item in items) {
            val name = escapeCsv(item.name)
            val category = escapeCsv(item.category)
            val qty = item.quantity
            val unit = escapeCsv(item.unit)
            val weightOz = String.format("%.1f", item.totalWeightInOz)
            val price = String.format("%.2f", item.estimatedPrice)
            val pOz = String.format("%.3f", item.pricePerOz)
            val pLb = String.format("%.2f", item.pricePerLb)
            val store = escapeCsv(item.targetStore)
            val status = if (item.isChecked) "CHECKED" else "PENDING"
            val favorite = if (item.isFavorite) "YES" else "NO"
            val notes = escapeCsv(item.notes)

            sb.append("$name,$category,$qty,$unit,$weightOz,$price,$pOz,$pLb,$store,$status,$favorite,$notes\n")
        }

        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }

    fun shareCsv(context: Context, items: List<ShoppingItem>, listCode: String) {
        val csvText = generateCsvContent(items)
        try {
            val exportDir = File(context.cacheDir, "exports")
            if (!exportDir.exists()) exportDir.mkdirs()
            val file = File(exportDir, "SmartList_${listCode}_${System.currentTimeMillis()}.csv")
            val writer = FileWriter(file)
            writer.write(csvText)
            writer.flush()
            writer.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "Grocery Shopping List ($listCode)")
                putExtra(Intent.EXTRA_TEXT, "Here is our family shopping list exported from SmartList:\n\n$csvText")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Shopping List CSV"))
        } catch (e: Exception) {
            // Fallback to text intent if file provider fails
            val textIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Grocery Shopping List CSV ($listCode)")
                putExtra(Intent.EXTRA_TEXT, csvText)
            }
            context.startActivity(Intent.createChooser(textIntent, "Share Shopping List"))
        }
    }
}
