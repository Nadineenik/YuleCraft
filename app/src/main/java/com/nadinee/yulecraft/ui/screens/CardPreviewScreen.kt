package com.nadinee.yulecraft.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nadinee.yulecraft.data.model.CardDraft
import com.nadinee.yulecraft.ui.components.CardCanvas
import com.nadinee.yulecraft.ui.theme.Burgundy
import com.nadinee.yulecraft.ui.theme.LightOnPrimary
import com.nadinee.yulecraft.ui.theme.LightOnPrimaryContainer
import com.nadinee.yulecraft.ui.theme.LightOnSecondary
import com.nadinee.yulecraft.ui.theme.LightOnSecondaryContainer
import com.nadinee.yulecraft.ui.theme.LightOnSurface
import com.nadinee.yulecraft.ui.theme.LightOnSurfaceVariant
import com.nadinee.yulecraft.ui.theme.LightOutlineVariant
import com.nadinee.yulecraft.ui.theme.LightPrimary
import com.nadinee.yulecraft.ui.theme.LightPrimaryContainer
import com.nadinee.yulecraft.ui.theme.LightSecondary
import com.nadinee.yulecraft.ui.theme.LightSecondaryContainer
import com.nadinee.yulecraft.ui.theme.LightSurface
import com.nadinee.yulecraft.ui.theme.LightSurfaceContainerLow
import com.nadinee.yulecraft.ui.theme.LightSurfaceContainerLowest
import com.nadinee.yulecraft.ui.theme.MonoFontFamily

@Composable
fun CardPreviewScreen(
    draft: CardDraft,
    isExporting: Boolean,
    statusMessage: String?,
    statusIsError: Boolean,
    onBackToEditor: () -> Unit,
    onOpenMyCards: () -> Unit,
    onSaveAndExport: () -> Unit,
    onShare: () -> Unit,
) {
    var showSafeGuides by remember { mutableStateOf(false) }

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
                        onClick = onBackToEditor,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(LightSurfaceContainerLow),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to editor",
                            tint = LightOnSurface,
                        )
                    }
                    Text(
                        text = "Card Preview",
                        style = MaterialTheme.typography.headlineSmall,
                        color = LightOnSurface,
                    )
                    Text(
                        text = "My Cards",
                        style = MaterialTheme.typography.labelMedium,
                        color = LightPrimary,
                        modifier = Modifier.clickable(onClick = onOpenMyCards),
                    )
                }
                HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.4f))
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onSaveAndExport,
                        enabled = !isExporting,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LightPrimary,
                            contentColor = LightOnPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isExporting) "Saving…" else "Save Card",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Button(
                        onClick = onShare,
                        enabled = !isExporting,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LightSecondary,
                            contentColor = LightOnSecondary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share", style = MaterialTheme.typography.labelLarge)
                    }
                }

                OutlinedButton(
                    onClick = onBackToEditor,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, LightOutlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = LightSurfaceContainerLowest,
                        contentColor = LightOnSurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Card", style = MaterialTheme.typography.labelLarge)
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CardCanvas(
                draft = draft,
                showSafeGuides = showSafeGuides,
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Export Parity Bar
            Surface(
                color = LightSurfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "1080 × 1440 px · 3:4 PNG",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = LightOnSurfaceVariant,
                    )
                    Text(
                        text = if (showSafeGuides) "Hide Guides" else "Safe Guides",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (showSafeGuides) Burgundy else LightPrimary,
                        modifier = Modifier.clickable { showSafeGuides = !showSafeGuides },
                    )
                }
            }

            if (statusMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = if (statusIsError) LightSecondaryContainer else LightPrimaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (statusIsError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (statusIsError) LightOnSecondaryContainer else LightOnPrimaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (statusIsError) LightOnSecondaryContainer else LightOnPrimaryContainer,
                        )
                    }
                }
            }
        }
    }
}
