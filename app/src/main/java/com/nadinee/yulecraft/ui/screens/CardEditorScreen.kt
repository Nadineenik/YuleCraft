package com.nadinee.yulecraft.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.nadinee.yulecraft.data.model.CardDraft
import com.nadinee.yulecraft.data.model.CardTextAlign
import com.nadinee.yulecraft.data.model.Templates
import com.nadinee.yulecraft.data.model.TextColorOption
import com.nadinee.yulecraft.data.model.TextFontOption
import com.nadinee.yulecraft.data.model.TextPosition
import com.nadinee.yulecraft.data.model.TextSizeOption
import com.nadinee.yulecraft.ui.components.CardCanvas
import com.nadinee.yulecraft.ui.theme.BodyFontFamily
import com.nadinee.yulecraft.ui.theme.DisplayFontFamily
import com.nadinee.yulecraft.ui.theme.LightOnPrimary
import com.nadinee.yulecraft.ui.theme.LightOnSurface
import com.nadinee.yulecraft.ui.theme.LightOnSurfaceVariant
import com.nadinee.yulecraft.ui.theme.LightOutlineVariant
import com.nadinee.yulecraft.ui.theme.LightPrimary
import com.nadinee.yulecraft.ui.theme.LightSurface
import com.nadinee.yulecraft.ui.theme.LightSurfaceContainerLow
import com.nadinee.yulecraft.ui.theme.LightSurfaceContainerLowest
import com.nadinee.yulecraft.ui.theme.MonoFontFamily
import com.nadinee.yulecraft.ui.theme.SoftGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardEditorScreen(
    draft: CardDraft,
    onBack: () -> Unit,
    onOpenPreview: () -> Unit,
    onGreetingChange: (String) -> Unit,
    onSubtitleChange: (String) -> Unit,
    onRecipientChange: (String) -> Unit,
    onSenderChange: (String) -> Unit,
    onPositionChange: (TextPosition) -> Unit,
    onColorChange: (TextColorOption) -> Unit,
    onFontChange: (TextFontOption) -> Unit,
    onSizeChange: (TextSizeOption) -> Unit,
    onAlignChange: (CardTextAlign) -> Unit,
    onDecorChange: (Boolean) -> Unit,
) {
    val tpl = Templates.get(draft.template)

    Scaffold(
        containerColor = LightSurface,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LightSurface.copy(alpha = 0.96f))
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(LightSurfaceContainerLow),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to templates",
                            tint = LightOnSurface,
                        )
                    }
                    Text(
                        text = "Card Editor",
                        style = MaterialTheme.typography.headlineSmall,
                        color = LightOnSurface,
                    )
                    Text(
                        text = "Preview",
                        style = MaterialTheme.typography.labelLarge,
                        color = LightPrimary,
                        modifier = Modifier.clickable(onClick = onOpenPreview),
                    )
                }
                HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.4f))
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LightSurfaceContainerLowest)
                    .navigationBarsPadding(),
            ) {
                HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.5f))
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Button(
                        onClick = onOpenPreview,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LightPrimary,
                            contentColor = LightOnPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Preview Card", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Live Card Preview Canvas
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CardCanvas(
                    draft = draft,
                    modifier = Modifier.width(256.dp),
                )
                Text(
                    text = "Template: ${tpl.name}",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = LightOnSurfaceVariant,
                )
            }

            // Quick Greetings
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick Greetings",
                    style = MaterialTheme.typography.titleMedium,
                    color = LightOnSurface,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Templates.greetingPresets.forEach { preset ->
                        val active = draft.greeting == preset
                        Surface(
                            onClick = { onGreetingChange(preset) },
                            shape = CircleShape,
                            color = if (active) LightPrimary else LightSurfaceContainerLowest,
                            border = if (active) null else BorderStroke(1.dp, LightOutlineVariant),
                        ) {
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) LightOnPrimary else LightOnSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            // Message Text Section
            EditorCardSection(title = "Message Text") {
                EditorTextField(
                    label = "Main greeting",
                    value = draft.greeting,
                    placeholder = "Enter main greeting",
                    onValueChange = onGreetingChange,
                )
                EditorTextField(
                    label = "Subtitle",
                    value = draft.subtitle,
                    placeholder = "Add a short holiday note",
                    onValueChange = onSubtitleChange,
                )
            }

            // To & From Section
            EditorCardSection(title = "To & From") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Recipient",
                        style = MaterialTheme.typography.labelMedium,
                        color = LightOnSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Templates.recipientPresets.forEach { preset ->
                            val active = draft.recipient == preset.value
                            Surface(
                                onClick = { onRecipientChange(preset.value) },
                                shape = CircleShape,
                                color = if (active) LightPrimary else LightSurface,
                                border = if (active) null else BorderStroke(1.dp, LightOutlineVariant),
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) LightOnPrimary else LightOnSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                    EditorInput(
                        value = draft.recipient,
                        placeholder = "Recipient name or salutation",
                        onValueChange = onRecipientChange,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Sender sign-off",
                        style = MaterialTheme.typography.labelMedium,
                        color = LightOnSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Templates.senderPresets.forEach { preset ->
                            val active = draft.sender == preset.value
                            Surface(
                                onClick = { onSenderChange(preset.value) },
                                shape = CircleShape,
                                color = if (active) LightPrimary else LightSurface,
                                border = if (active) null else BorderStroke(1.dp, LightOutlineVariant),
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) LightOnPrimary else LightOnSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                    EditorInput(
                        value = draft.sender,
                        placeholder = "Your name or sign-off",
                        onValueChange = onSenderChange,
                    )
                }
            }

            // Style & Layout Section
            EditorCardSection(title = "Style & Layout") {
                // Text Position
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Text position on card",
                        style = MaterialTheme.typography.labelMedium,
                        color = LightOnSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TextPosition.entries.forEach { pos ->
                            val active = draft.position == pos
                            Surface(
                                onClick = { onPositionChange(pos) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) LightPrimary else LightSurface,
                                border = if (active) null else BorderStroke(1.dp, LightOutlineVariant),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = pos.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) LightOnPrimary else LightOnSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                // Text Color Swatches
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Text color",
                        style = MaterialTheme.typography.labelMedium,
                        color = LightOnSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextColorOption.entries.forEach { option ->
                            val active = draft.color == option
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(option.composeColor)
                                    .border(
                                        width = if (active) 2.dp else 1.dp,
                                        color = if (active) LightPrimary else LightOutlineVariant,
                                        shape = CircleShape,
                                    )
                                    .clickable { onColorChange(option) }
                                    .then(
                                        if (active) {
                                            Modifier.padding(2.dp).border(2.dp, SoftGold, CircleShape)
                                        } else {
                                            Modifier
                                        },
                                    ),
                            )
                        }
                    }
                }

                // Font Choice
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Typography",
                        style = MaterialTheme.typography.labelMedium,
                        color = LightOnSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TextFontOption.entries.forEach { font ->
                            val active = draft.font == font
                            Surface(
                                onClick = { onFontChange(font) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) LightPrimary else LightSurface,
                                border = if (active) null else BorderStroke(1.dp, LightOutlineVariant),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = font.label,
                                        fontFamily = if (font.isSerif) DisplayFontFamily else BodyFontFamily,
                                        fontStyle = if (font.isItalic) FontStyle.Italic else FontStyle.Normal,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (active) LightOnPrimary else LightOnSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                // Size & Alignment
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Text size",
                            style = MaterialTheme.typography.labelMedium,
                            color = LightOnSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextSizeOption.entries.forEach { size ->
                                val active = draft.size == size
                                Surface(
                                    onClick = { onSizeChange(size) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) LightPrimary else LightSurface,
                                    border = if (active) null else BorderStroke(1.dp, LightOutlineVariant),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = size.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) LightOnPrimary else LightOnSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Alignment",
                            style = MaterialTheme.typography.labelMedium,
                            color = LightOnSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                CardTextAlign.LEFT to Icons.AutoMirrored.Rounded.FormatAlignLeft,
                                CardTextAlign.CENTER to Icons.Rounded.FormatAlignCenter,
                                CardTextAlign.RIGHT to Icons.AutoMirrored.Rounded.FormatAlignRight,
                            ).forEach { (align, icon) ->
                                val active = draft.align == align
                                Surface(
                                    onClick = { onAlignChange(align) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) LightPrimary else LightSurface,
                                    border = if (active) null else BorderStroke(1.dp, LightOutlineVariant),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = align.name,
                                            tint = if (active) LightOnPrimary else LightOnSurface,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDecorChange(!draft.decor) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Golden snowflakes & frame",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LightOnSurface,
                    )
                    Checkbox(
                        checked = draft.decor,
                        onCheckedChange = onDecorChange,
                        colors = CheckboxDefaults.colors(checkedColor = LightPrimary),
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorCardSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = LightSurfaceContainerLowest,
        border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = LightOnSurface,
            )
            content()
        }
    }
}

@Composable
private fun EditorTextField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = LightOnSurfaceVariant,
        )
        EditorInput(value = value, placeholder = placeholder, onValueChange = onValueChange)
    }
}

@Composable
private fun EditorInput(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = LightOnSurfaceVariant.copy(alpha = 0.7f)) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LightPrimary,
            unfocusedBorderColor = LightOutlineVariant,
            focusedContainerColor = LightSurface,
            unfocusedContainerColor = LightSurface,
            focusedTextColor = LightOnSurface,
            unfocusedTextColor = LightOnSurface,
        ),
        textStyle = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth(),
    )
}
