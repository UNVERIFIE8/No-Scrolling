package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalAppStrings
import kotlin.random.Random

@Composable
fun StrictLockDialog(
    actionLabel: String,
    onConfirmed: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val challenge = remember {
        val a = Random.nextInt(14, 48)
        val b = Random.nextInt(12, 39)
        Triple(a, b, a + b)
    }

    var input by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        icon = {
            ColorfulIconBadge(
                icon = Icons.Default.Lock,
                tone = TactileTone.CORAL,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = {
            Text(
                text = s.strictLockTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = s.fmt(s.strictLockPrompt, actionLabel),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${s.digits(challenge.first)} + ${s.digits(challenge.second)} = ?",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it.filter { ch -> ch.isDigit() }.take(4)
                        errorText = null
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    label = { Text(s.strictLockAnswerLabel) },
                    isError = errorText != null,
                    supportingText = errorText?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("strict_lock_answer_input")
                )
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TactileOutlinedButton(
                    text = s.strictLockGoBack,
                    onClick = onDismiss,
                    tone = TactileTone.COBALT,
                    modifier = Modifier.weight(1f)
                )
                Tactile3DButton(
                    text = s.strictLockConfirm,
                    onClick = {
                        val parsed = input.toIntOrNull()
                        if (parsed == challenge.third) {
                            onConfirmed()
                        } else {
                            errorText = s.strictLockWrongAnswer
                        }
                    },
                    tone = TactileTone.CORAL,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("strict_lock_confirm_button")
                )
            }
        }
    )
}
