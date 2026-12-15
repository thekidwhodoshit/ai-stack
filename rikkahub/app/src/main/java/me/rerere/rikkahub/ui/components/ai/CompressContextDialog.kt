package me.rerere.rikkahub.ui.components.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.Add01
import me.rerere.hugeicons.stroke.Remove01
import me.rerere.rikkahub.R

@Composable
fun CompressContextDialog(
    onDismiss: () -> Unit,
    onConfirm: (additionalPrompt: String, keepRecentMessages: Int) -> Unit
) {
    var additionalPrompt by remember { mutableStateOf("") }
    // 默认全部压缩，请求前缀与对话一致，缓存命中最好
    // The field owns its text now (the state-based BasicTextField): the digits-only
    // filter moved into an InputTransformation, and the +/- buttons write into the
    // state directly - a programmatic write skips the transformation.
    val keepRecentState = rememberTextFieldState(initialText = "0")
    val keepRecentTransformation = remember {
        object : InputTransformation {
            override fun TextFieldBuffer.transformInput() {
                // The buffer holds the PROPOSED text (the current text with the edit
                // applied). Only rewrite it when the filter actually changed
                // something: replacing the text unconditionally would move the caret,
                // because the change tracker adjusts the selection.
                val current = asCharSequence().toString()
                val digits = current.filter { it.isDigit() }.take(4)
                val normalized = digits.trimStart('0').ifEmpty { digits.take(1) }
                if (normalized != current) {
                    replace(0, length, normalized)
                    placeCursorBeforeCharAt(length)
                }
            }
        }
    }
    val keepRecentMessages = keepRecentState.text.toString().toIntOrNull() ?: 0

    // 确认后压缩在对话里后台进行，弹窗直接关掉：聊天页显示压缩中，停止生成可以取消
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.chat_page_compress_context_title))
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(stringResource(R.string.chat_page_compress_context_desc))

                // Additional context input
                OutlinedTextField(
                    value = additionalPrompt,
                    onValueChange = { additionalPrompt = it },
                    label = {
                        Text(stringResource(R.string.chat_page_compress_additional_prompt))
                    },
                    placeholder = {
                        Text(stringResource(R.string.chat_page_compress_additional_prompt_hint))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4,
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.chat_page_compress_keep_recent),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        FilledTonalIconButton(
                            onClick = {
                                keepRecentState.setTextAndPlaceCursorAtEnd(
                                    (keepRecentMessages - 1).toString()
                                )
                            },
                            enabled = keepRecentMessages > 0,
                        ) {
                            Icon(HugeIcons.Remove01, contentDescription = stringResource(R.string.compress_context_decrease))
                        }
                        BasicTextField(
                            state = keepRecentState,
                            lineLimits = TextFieldLineLimits.SingleLine,
                            inputTransformation = keepRecentTransformation,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = MaterialTheme.typography.titleMediumEmphasized.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .width(56.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .padding(vertical = 8.dp),
                        )
                        FilledTonalIconButton(
                            onClick = {
                                keepRecentState.setTextAndPlaceCursorAtEnd(
                                    (keepRecentMessages + 1).toString()
                                )
                            }
                        ) {
                            Icon(HugeIcons.Add01, contentDescription = stringResource(R.string.compress_context_increase))
                        }
                    }
                    Text(
                        text = stringResource(R.string.chat_page_compress_keep_recent_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(additionalPrompt, keepRecentMessages)
                onDismiss()
            }) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
