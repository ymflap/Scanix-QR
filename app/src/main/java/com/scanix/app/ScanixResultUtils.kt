package com.scanix.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Utilities for parsing, copying, sharing, and opening scan results.
 */
object ScanixResultUtils {

    data class StructuredField(
        val label: String,
        val value: String
    )

    /**
     * Parses multiline text when every non-empty line follows:
     * Label: Value
     *
     * Returns null if the text is not clearly structured.
     */
    fun parseStructuredFields(
        content: String
    ): List<StructuredField>? {
        val lines = content
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (lines.size < 2) return null

        val fields = mutableListOf<StructuredField>()

        for (line in lines) {
            if (
                line.startsWith("http://", ignoreCase = true) ||
                line.startsWith("https://", ignoreCase = true)
            ) {
                return null
            }

            val separatorIndex = findFieldSeparator(line)

            if (separatorIndex <= 0 || separatorIndex >= line.lastIndex) {
                return null
            }

            val label = line.substring(0, separatorIndex).trim()
            val value = line.substring(separatorIndex + 1).trim()

            if (label.isEmpty() || value.isEmpty()) {
                return null
            }

            if (
                label.length > 50 ||
                label.any { it == '/' || it == '\\' }
            ) {
                return null
            }

            fields.add(
                StructuredField(
                    label = label,
                    value = value
                )
            )
        }

        return fields.takeIf { it.size >= 2 }
    }

    /**
     * Returns only field values, preserving their original order.
     * If parsing fails, returns the original text unchanged.
     */
    fun valuesOnly(
        content: String
    ): String {
        val fields = parseStructuredFields(content)
            ?: return content

        return fields.joinToString("\n") { it.value }
    }

    private fun findFieldSeparator(
        line: String
    ): Int {
        val colonIndex = line.indexOf(':')
        val arabicColonIndex = line.indexOf('：')

        return when {
            colonIndex < 0 -> arabicColonIndex
            arabicColonIndex < 0 -> colonIndex
            else -> minOf(colonIndex, arabicColonIndex)
        }
    }

    fun copyText(
        context: Context,
        text: String
    ) {
        if (text.isBlank()) {
            showMessage(
                context,
                context.getString(R.string.error_generic)
            )
            return
        }

        val clipboard = context.getSystemService(
            Context.CLIPBOARD_SERVICE
        ) as ClipboardManager

        clipboard.setPrimaryClip(
            ClipData.newPlainText("Scanix result", text)
        )

        showMessage(
            context,
            context.getString(R.string.result_copied)
        )
    }

    fun shareText(
        context: Context,
        text: String
    ) {
        if (text.isBlank()) {
            showMessage(
                context,
                context.getString(R.string.error_generic)
            )
            return
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }

        val chooser = Intent.createChooser(
            sendIntent,
            context.getString(R.string.result_share)
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        try {
            context.startActivity(chooser)
        } catch (_: Exception) {
            showMessage(
                context,
                context.getString(R.string.error_generic)
            )
        }
    }

    fun openWebUrl(
        context: Context,
        value: String
    ) {
        val uri = try {
            Uri.parse(value.trim())
        } catch (_: Exception) {
            showMessage(
                context,
                context.getString(R.string.result_no_app_to_open_link)
            )
            return
        }

        if (
            uri.scheme !in listOf("http", "https") ||
            uri.host.isNullOrBlank()
        ) {
            showMessage(
                context,
                context.getString(R.string.result_no_app_to_open_link)
            )
            return
        }

        val intent = Intent(
            Intent.ACTION_VIEW,
            uri
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            showMessage(
                context,
                context.getString(R.string.result_no_app_to_open_link)
            )
        }
    }

    private fun showMessage(
        context: Context,
        message: String
    ) {
        Toast.makeText(
            context,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}
