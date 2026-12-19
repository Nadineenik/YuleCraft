package com.nadinee.yulecraft.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.nadinee.yulecraft.data.model.TemplateId
import com.nadinee.yulecraft.data.model.TemplateStyle
import com.nadinee.yulecraft.data.model.Templates
import com.nadinee.yulecraft.ui.components.YuleCraftBottomBar
import com.nadinee.yulecraft.ui.components.YuleCraftRoute
import com.nadinee.yulecraft.ui.components.YuleCraftTopBar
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

@Composable
fun TemplateGalleryScreen(
    savedCount: Int,
    onNavigate: (YuleCraftRoute) -> Unit,
    onSelectTemplate: (TemplateId) -> Unit,
) {
    var selectedFilter by remember { mutableStateOf<TemplateStyle?>(null) }

    val filteredIds = remember(selectedFilter) {
        Templates.galleryIds.filter { id ->
            selectedFilter == null || Templates.get(id).style == selectedFilter
        }
    }

    Scaffold(
        containerColor = LightSurface,
        topBar = {
            YuleCraftTopBar(
                savedCount = savedCount,
                onHomeClick = { onNavigate(YuleCraftRoute.HOME) },
                onMyCardsClick = { onNavigate(YuleCraftRoute.MY_CARDS) },
            )
        },
        bottomBar = {
            YuleCraftBottomBar(
                currentRoute = YuleCraftRoute.TEMPLATES,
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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Choose a Template",
                        style = MaterialTheme.typography.headlineMedium,
                        color = LightOnSurface,
                    )
                    Text(
                        text = "Six distinct holiday compositions ready for your personal message.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LightOnSurfaceVariant,
                    )
                }
            }

            // Style Filter Chips
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    FilterChipButton(
                        label = "All (6)",
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                    )
                    TemplateStyle.entries.forEach { style ->
                        FilterChipButton(
                            label = style.label,
                            selected = selectedFilter == style,
                            onClick = { selectedFilter = style },
                        )
                    }
                }
            }

            // 2-column Template Grid
            val rows = filteredIds.chunked(2)
            items(rows.size) { rowIndex ->
                val pair = rows[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    pair.forEach { id ->
                        val tpl = Templates.get(id)
                        Card(
                            onClick = { onSelectTemplate(tpl.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = LightSurfaceContainerLowest),
                            border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.6f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(3f / 4f)
                                    .background(tpl.bgColor),
                            ) {
                                tpl.imageRes?.let { res ->
                                    Image(
                                        painter = painterResource(id = res),
                                        contentDescription = tpl.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.TopCenter)
                                        .background(tpl.bannerBgColor)
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = tpl.previewHeadline,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = tpl.previewHeadlineColor,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = tpl.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LightOnSurface,
                                )
                                Text(
                                    text = tpl.galleryDescription,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightOnSurfaceVariant,
                                )
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Blank Warm Cream Card Row
            item {
                val dashColor = LightOutline
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(LightSurfaceContainerLow)
                        .drawBehind {
                            drawRoundRect(
                                color = dashColor,
                                cornerRadius = CornerRadius(16.dp.toPx()),
                                style = Stroke(
                                    width = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                                ),
                            )
                        }
                        .clickable { onSelectTemplate(TemplateId.BLANK) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(LightTertiaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = LightOnTertiaryContainer,
                            )
                        }
                        Column {
                            Text(
                                text = "Blank Warm Cream Card",
                                style = MaterialTheme.typography.titleMedium,
                                color = LightOnSurface,
                            )
                            Text(
                                text = "Design your own from scratch",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LightOnSurfaceVariant,
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = LightOnSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterChipButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) LightPrimary else LightSurfaceContainerLowest,
        border = if (selected) null else BorderStroke(1.dp, LightOutlineVariant),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) LightOnPrimary else LightOnSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}
