package com.scanix.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ResultScreen(
    content: String,
    type: String,
    onSave: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current

    val safeUri = validateWebUrl(content)

    val structuredFields = remember(content) {
        parseStructuredFields(content)
    }

    val textToCopy = if (structuredFields != null) {
        structuredFields.joinToString("\n") { it.value }
    } else {
        content
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.result_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.result_type),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = type,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(R.string.result_content),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (structuredFields != null) {
                    structuredFields.forEach { field ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = field.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = field.value,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    copyResultText(context, field.value)
                                },
                                modifier = Modifier.padding(top = 2.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(stringResource(R.string.result_copy))
                            }
                        }
                    }
                } else {
                    Text(
                        text = content,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        if (safeUri != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.result_web_link),
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(R.string.result_link_safety_note),
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = stringResource(
                            R.string.result_domain,
                            safeUri.host.orEmpty()
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Button(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                safeUri
                            )

                            if (
                                intent.resolveActivity(
                                    context.packageManager
                                ) != null
                            ) {
                                context.startActivity(intent)
                            } else {
                                Toast.makeText(
                                    context,
                                    context.getString(
                                        R.string.result_no_app_to_open_link
                                    ),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                MaterialTheme.colorScheme.onSurface,
                            contentColor =
                                MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text(stringResource(R.string.result_open_link))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    copyResultText(context, textToCopy)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.result_copy))
            }

            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, content)
                    }

                    context.startActivity(
                        Intent.createChooser(
                            intent,
                            context.getString(R.string.result_share)
                        )
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.result_share))
            }
        }

        Button(
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onSurface,
                contentColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Text(stringResource(R.string.result_save_history))
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(stringResource(R.string.result_back))
        }
    }
}

private data class StructuredField(
    val label: String,
    val value: String
)

/**
 * Recognizes clearly structured multiline text in the form:
 * Label: Value
 *
 * Returns null when the entire content does not match this format,
 * preserving the existing display and copy behavior.
 */
private fun parseStructuredFields(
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

        val separatorIndex = line.indexOf(':')

        if (separatorIndex <= 0 || separatorIndex == line.lastIndex) {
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

private fun copyResultText(
    context: Context,
    text: String
) {
    if (text.isBlank()) {
        Toast.makeText(
            context,
            context.getString(R.string.error_generic),
            Toast.LENGTH_SHORT
        ).show()
        return
    }

    val clipboard = context.getSystemService(
        Context.CLIPBOARD_SERVICE
    ) as ClipboardManager

    clipboard.setPrimaryClip(
        ClipData.newPlainText("Scanix result", text)
    )

    Toast.makeText(
        context,
        context.getString(R.string.result_copied),
        Toast.LENGTH_SHORT
    ).show()
}

private fun validateWebUrl(value: String): Uri? {
    val candidate = value.trim()
    if (candidate.isEmpty()) return null

    val uri = Uri.parse(candidate)
    val scheme = uri.scheme?.lowercase()
    val host = uri.host

    if (scheme !in setOf("http", "https")) return null
    if (host.isNullOrBlank()) return null
    if (host.any { it.isWhitespace() }) return null

    return uri
}
