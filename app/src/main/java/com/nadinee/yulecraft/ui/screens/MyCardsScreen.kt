package com.nadinee.yulecraft.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nadinee.yulecraft.data.model.BlankCenterMode
import com.nadinee.yulecraft.data.model.SavedCard
import com.nadinee.yulecraft.data.model.TemplateId
import com.nadinee.yulecraft.data.model.Templates
import com.nadinee.yulecraft.ui.components.YuleCraftBottomBar
import com.nadinee.yulecraft.ui.components.YuleCraftRoute
import com.nadinee.yulecraft.ui.components.YuleCraftTopBar
import com.nadinee.yulecraft.ui.theme.ForestGreen
import com.nadinee.yulecraft.ui.theme.LightError
import com.nadinee.yulecraft.ui.theme.LightOnPrimary
import com.nadinee.yulecraft.ui.theme.LightOnSurface
import com.nadinee.yulecraft.ui.theme.LightOnSurfaceVariant
import com.nadinee.yulecraft.ui.theme.LightOnTertiaryContainer
import com.nadinee.yulecraft.ui.theme.LightOutline
import com.nadinee.yulecraft.ui.theme.LightOutlineVariant
import com.nadinee.yulecraft.ui.theme.LightPrimary
import com.nadinee.yulecraft.ui.theme.LightSurface
import com.nadinee.yulecraft.ui.theme.LightSurfaceContainerLow
import com.nadinee.yulecraft.ui.theme.LightSurfaceContainerLowest
import com.nadinee.yulecraft.ui.theme.LightTertiaryContainer
import com.nadinee.yulecraft.ui.theme.MonoFontFamily
import com.nadinee.yulecraft.ui.theme.WarmCream
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

@Composable
fun MyCardsScreen(
    cards: List<SavedCard>,
    onNavigate: (YuleCraftRoute) -> Unit,
    onSelectTemplate: (TemplateId) -> Unit,
    onPreviewCard: (SavedCard) -> Unit,
    onEditCard: (SavedCard) -> Unit,
    onShareCard: (SavedCard) -> Unit,
    onDeleteCard: (String) -> Unit,
) {
    var showingEmptyPreview by remember { mutableStateOf(false) }
    val showEmptyState = showingEmptyPreview || cards.isEmpty()

    Scaffold(
        containerColor = LightSurface,
        topBar = {
            YuleCraftTopBar(
                savedCount = cards.size,
                onHomeClick = { onNavigate(YuleCraftRoute.HOME) },
                onMyCardsClick = { onNavigate(YuleCraftRoute.MY_CARDS) },
            )
        },
        bottomBar = {
            YuleCraftBottomBar(
                currentRoute = YuleCraftRoute.MY_CARDS,
                onNavigate = onNavigate,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "My Cards",
                            style = MaterialTheme.typography.headlineMedium,
                            color = LightOnSurface,
                        )
                        Text(
                            text = "Your saved holiday keepsakes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightOnSurfaceVariant,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (cards.isNotEmpty()) {
                            Surface(
                                onClick = { showingEmptyPreview = !showingEmptyPreview },
                                shape = CircleShape,
                                color = LightSurfaceContainerLowest,
                                border = BorderStroke(1.dp, LightOutlineVariant),
                            ) {
                                Text(
                                    text = if (showingEmptyPreview) "Show Cards" else "Empty View",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightOnSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }

                        Surface(
                            onClick = { onNavigate(YuleCraftRoute.TEMPLATES) },
                            shape = CircleShape,
                            color = LightPrimary,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = LightOnPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "New Card",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LightOnPrimary,
                                )
                            }
                        }
                    }
                }
            }

            if (showEmptyState) {
                item {
                    val dashColor = LightOutline
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(LightSurfaceContainerLow)
                            .drawBehind {
                                drawRoundRect(
                                    color = dashColor,
                                    cornerRadius = CornerRadius(20.dp.toPx()),
                                    style = Stroke(
                                        width = 1.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                                    ),
                                )
                            }
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(LightTertiaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MarkEmailUnread,
                                contentDescription = null,
                                tint = LightOnTertiaryContainer,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Your card gallery is waiting",
                                style = MaterialTheme.typography.headlineSmall,
                                color = LightOnSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Cards you create and save appear here so you can re-edit, export PNGs, or share them anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LightOnSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { onNavigate(YuleCraftRoute.TEMPLATES) },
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
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Create a Card", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = { onSelectTemplate(TemplateId.BLANK) },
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
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Start with Blank Card", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            } else {
                items(cards, key = { it.id }) { card ->
                    val tpl = Templates.get(card.draft.template)
                    val title = Templates.formatCardTitle(card.draft.recipient)
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = LightSurfaceContainerLowest),
                        border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.6f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp)
                                    .clickable { onPreviewCard(card) },
                            ) {
                                val isBlankCard = tpl.id == TemplateId.BLANK
                                val thumbBg = if (isBlankCard) card.draft.blankBgColor.composeColor else tpl.bgColor
                                val photoBitmap = remember(card.draft.customImagePath) {
                                    val path = card.draft.customImagePath
                                    if (path.isNullOrBlank()) null
                                    else {
                                        val file = File(path)
                                        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .width(100.dp)
                                        .fillMaxHeight()
                                        .background(thumbBg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val res = tpl.imageRes
                                    if (res != null && !isBlankCard) {
                                        Image(
                                            painter = painterResource(id = res),
                                            contentDescription = "$title card thumbnail",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else if (card.draft.blankCenterMode == BlankCenterMode.PHOTO && photoBitmap != null) {
                                        Image(
                                            bitmap = photoBitmap,
                                            contentDescription = "Custom photo thumbnail",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Text(
                                            text = when (card.draft.blankCenterMode) {
                                                BlankCenterMode.DRAW -> "Hand\nDrawn"
                                                BlankCenterMode.CAPTION -> card.draft.centerCaption.ifBlank { "Custom\nCard" }
                                                else -> "Custom\nCard"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (card.draft.blankBgColor.isDark) WarmCream else ForestGreen,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(6.dp),
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LightOnSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = card.draft.greeting.ifBlank { "Merry Christmas!" },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = LightPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${tpl.name} · ${card.savedAt}",
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LightOnSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.4f))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(LightSurfaceContainerLow.copy(alpha = 0.6f))
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        onClick = { onEditCard(card) },
                                        shape = CircleShape,
                                        color = LightSurfaceContainerLowest,
                                        border = BorderStroke(1.dp, LightOutlineVariant),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = null,
                                                tint = LightOnSurface,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = "Edit",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = LightOnSurface,
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = { onShareCard(card) },
                                        shape = CircleShape,
                                        color = LightPrimary,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Share,
                                                contentDescription = null,
                                                tint = LightOnPrimary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = "Share",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = LightOnPrimary,
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = { onDeleteCard(card.id) },
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete card $title",
                                        tint = LightError,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
