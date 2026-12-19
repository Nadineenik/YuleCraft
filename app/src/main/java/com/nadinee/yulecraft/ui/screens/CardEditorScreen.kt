package com.nadinee.yulecraft.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.nadinee.yulecraft.data.model.BlankBgColor
import com.nadinee.yulecraft.data.model.BlankCenterMode
import com.nadinee.yulecraft.data.model.CardDraft
import com.nadinee.yulecraft.data.model.CardTextAlign
import com.nadinee.yulecraft.data.model.DrawStroke
import com.nadinee.yulecraft.data.model.TemplateId
import com.nadinee.yulecraft.data.model.Templates
import com.nadinee.yulecraft.data.model.TextColorOption
import com.nadinee.yulecraft.data.model.TextFontOption
import com.nadinee.yulecraft.data.model.TextPosition
import com.nadinee.yulecraft.data.model.TextSizeOption
import com.nadinee.yulecraft.ui.components.CardCanvas
import com.nadinee.yulecraft.ui.theme.BodyFontFamily
import com.nadinee.yulecraft.ui.theme.DisplayFontFamily
import com.nadinee.yulecraft.ui.theme.LightError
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
    onBlankBgColorChange: (BlankBgColor) -> Unit,
    onBlankCenterModeChange: (BlankCenterMode) -> Unit,
    onCenterCaptionChange: (String) -> Unit,
    onPhotoPicked: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onAddStroke: (DrawStroke) -> Unit,
    onUndoStroke: () -> Unit,
    onClearDrawing: () -> Unit,
) {
    val tpl = Templates.get(draft.template)
    val isBlank = tpl.id == TemplateId.BLANK

    var drawColorLong by remember { mutableLongStateOf(0xFF99443A) }
    var drawWidthRatio by remember { mutableFloatStateOf(0.015f) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPhotoPicked(uri)
        }
    }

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
            // Live Card Preview Canvas (supports finger drawing when Blank + Draw mode)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CardCanvas(
                    draft = draft,
                    interactiveDraw = isBlank && draft.blankCenterMode == BlankCenterMode.DRAW,
                    drawColorLong = drawColorLong,
                    drawWidthRatio = drawWidthRatio,
                    onAddStroke = onAddStroke,
                    modifier = Modifier.width(256.dp),
                )
                Text(
                    text = "Template: ${tpl.name}",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = LightOnSurfaceVariant,
                )
            }

            // Blank Card Studio (background color + center caption / photo / finger drawing)
            if (isBlank) {
                EditorCardSection(title = "Blank Card Studio") {
                    // Background color swatches
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Background color",
                            style = MaterialTheme.typography.labelMedium,
                            color = LightOnSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BlankBgColor.entries.forEach { bg ->
                                val active = draft.blankBgColor == bg
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(bg.composeColor)
                                        .border(
                                            width = if (active) 2.dp else 1.dp,
                                            color = if (active) LightPrimary else LightOutlineVariant,
                                            shape = CircleShape,
                                        )
                                        .clickable { onBlankBgColorChange(bg) }
                                        .then(
                                            if (active) {
                                                Modifier
                                                    .padding(2.dp)
                                                    .border(2.dp, SoftGold, CircleShape)
                                            } else {
                                                Modifier
                                            },
                                        ),
                                )
                            }
                        }
                    }

                    // Center element mode selector (Caption / Photo / Draw)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Center of card",
                                style = MaterialTheme.typography.labelMedium,
                                color = LightOnSurfaceVariant,
                            )
                            if (draft.blankCenterMode != BlankCenterMode.NONE) {
                                Text(
                                    text = "Clear mode",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightOnSurfaceVariant,
                                    modifier = Modifier.clickable { onBlankCenterModeChange(BlankCenterMode.NONE) },
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                Triple(BlankCenterMode.CAPTION, "Caption", Icons.Rounded.TextFields),
                                Triple(BlankCenterMode.PHOTO, "Photo", Icons.Rounded.AddPhotoAlternate),
                                Triple(BlankCenterMode.DRAW, "Draw", Icons.Rounded.Brush),
                            ).forEach { (mode, label, icon) ->
                                val active = draft.blankCenterMode == mode
                                Surface(
                                    onClick = { onBlankCenterModeChange(mode) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) LightPrimary else LightSurface,
                                    border = if (active) null else BorderStroke(1.dp, LightOutlineVariant),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (active) LightOnPrimary else LightOnSurface,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) LightOnPrimary else LightOnSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when (draft.blankCenterMode) {
                        BlankCenterMode.CAPTION -> {
                            HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.4f))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Center caption",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LightOnSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Templates.centerCaptionPresets.forEach { preset ->
                                        val active = draft.centerCaption == preset
                                        Surface(
                                            onClick = { onCenterCaptionChange(preset) },
                                            shape = CircleShape,
                                            color = if (active) LightPrimary else LightSurface,
                                            border = if (active) null else BorderStroke(1.dp, LightOutlineVariant),
                                        ) {
                                            Text(
                                                text = preset,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (active) LightOnPrimary else LightOnSurface,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            )
                                        }
                                    }
                                }
                                EditorInput(
                                    value = draft.centerCaption,
                                    placeholder = "Write a short middle inscription",
                                    onValueChange = onCenterCaptionChange,
                                )
                            }
                        }

                        BlankCenterMode.PHOTO -> {
                            HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.4f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                        )
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LightPrimary,
                                        contentColor = LightOnPrimary,
                                    ),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (draft.customImagePath.isNullOrBlank()) "Choose Photo" else "Change Photo",
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                                if (!draft.customImagePath.isNullOrBlank()) {
                                    IconButton(
                                        onClick = onRemovePhoto,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, LightOutlineVariant, CircleShape),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Remove photo",
                                            tint = LightError,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }

                        BlankCenterMode.DRAW -> {
                            HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.4f))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Sketch hearts, stars, or doodles right on the card above.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightOnSurfaceVariant,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Templates.drawColorOptions.forEach { (_, colorLong) ->
                                            val active = drawColorLong == colorLong
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(colorLong))
                                                    .border(
                                                        width = if (active) 2.dp else 1.dp,
                                                        color = if (active) LightPrimary else LightOutlineVariant,
                                                        shape = CircleShape,
                                                    )
                                                    .clickable { drawColorLong = colorLong }
                                                    .then(
                                                        if (active) {
                                                            Modifier
                                                                .padding(2.dp)
                                                                .border(2.dp, SoftGold, CircleShape)
                                                        } else {
                                                            Modifier
                                                        },
                                                    ),
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(0.008f to 6.dp, 0.015f to 10.dp, 0.026f to 14.dp).forEach { (ratio, dotSize) ->
                                            val active = drawWidthRatio == ratio
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(if (active) LightPrimary else LightSurface)
                                                    .border(
                                                        1.dp,
                                                        if (active) LightPrimary else LightOutlineVariant,
                                                        CircleShape,
                                                    )
                                                    .clickable { drawWidthRatio = ratio },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(dotSize)
                                                        .clip(CircleShape)
                                                        .background(if (active) LightOnPrimary else LightOnSurface),
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = onUndoStroke,
                                        enabled = draft.drawingStrokes.isNotEmpty(),
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, LightOutlineVariant),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Undo", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = onClearDrawing,
                                        enabled = draft.drawingStrokes.isNotEmpty(),
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, LightOutlineVariant),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = LightError),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Clear Drawing", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        BlankCenterMode.NONE -> Unit
                    }
                }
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
                                            Modifier
                                                .padding(2.dp)
                                                .border(2.dp, SoftGold, CircleShape)
                                        } else {
                                            Modifier
                                        },
                                    ),
                            )
                        }
                    }
                }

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
