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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nadinee.yulecraft.data.model.CardDraft
import com.nadinee.yulecraft.data.model.TemplateId
import com.nadinee.yulecraft.data.model.Templates
import com.nadinee.yulecraft.ui.components.YuleCraftBottomBar
import com.nadinee.yulecraft.ui.components.YuleCraftRoute
import com.nadinee.yulecraft.ui.components.YuleCraftTopBar
import com.nadinee.yulecraft.ui.theme.ForestGreen
import com.nadinee.yulecraft.ui.theme.LightOnPrimary
import com.nadinee.yulecraft.ui.theme.LightOnSurface
import com.nadinee.yulecraft.ui.theme.LightOnSurfaceVariant
import com.nadinee.yulecraft.ui.theme.LightOnTertiary
import com.nadinee.yulecraft.ui.theme.LightOutlineVariant
import com.nadinee.yulecraft.ui.theme.LightPrimary
import com.nadinee.yulecraft.ui.theme.LightSurface
import com.nadinee.yulecraft.ui.theme.LightSurfaceContainerLowest
import com.nadinee.yulecraft.ui.theme.SoftGold
import com.nadinee.yulecraft.ui.theme.WarmCream

@Composable
fun HomeScreen(
    savedCount: Int,
    onNavigate: (YuleCraftRoute) -> Unit,
    onSelectTemplate: (TemplateId) -> Unit,
    onCustomizePreset: (CardDraft) -> Unit,
) {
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
                currentRoute = YuleCraftRoute.HOME,
                onNavigate = onNavigate,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Hero Banner
            item {
                Surface(
                    color = LightPrimary,
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "HOLIDAY CARD STUDIO",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftGold,
                            )
                            Text(
                                text = "Create Your Christmas Card",
                                style = MaterialTheme.typography.displaySmall,
                                color = LightOnPrimary,
                            )
                            Text(
                                text = "Spread a little holiday magic. Pick an illustrated template, personalize your message, and save a print-ready keepsake.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmCream.copy(alpha = 0.90f),
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(
                                onClick = { onNavigate(YuleCraftRoute.TEMPLATES) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SoftGold,
                                    contentColor = LightOnTertiary,
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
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
                                border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = ForestGreen,
                                    contentColor = WarmCream,
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Start Blank", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Featured Templates
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Featured Templates",
                            style = MaterialTheme.typography.headlineSmall,
                            color = LightOnSurface,
                        )
                        Text(
                            text = "See all 6",
                            style = MaterialTheme.typography.labelMedium,
                            color = LightPrimary,
                            modifier = Modifier.clickable { onNavigate(YuleCraftRoute.TEMPLATES) },
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Templates.featuredIds.forEach { id ->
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
                                        text = tpl.shortDescription,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LightOnSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Ready-Made Inspiration
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Ready-Made Inspiration",
                            style = MaterialTheme.typography.headlineSmall,
                            color = LightOnSurface,
                        )
                        Text(
                            text = "My Cards",
                            style = MaterialTheme.typography.labelMedium,
                            color = LightPrimary,
                            modifier = Modifier.clickable { onNavigate(YuleCraftRoute.MY_CARDS) },
                        )
                    }

                    Templates.readyMadeInspiration.forEach { preset ->
                        val tpl = Templates.get(preset.draft.template)
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = LightSurfaceContainerLowest),
                            border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.6f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(148.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(104.dp)
                                        .fillMaxHeight()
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
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Surface(
                                            color = preset.badgeBg,
                                            shape = CircleShape,
                                        ) {
                                            Text(
                                                text = preset.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = preset.badgeText,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            )
                                        }
                                        Text(
                                            text = preset.headline,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = LightOnSurface,
                                            maxLines = 2,
                                        )
                                        Text(
                                            text = preset.meta,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = LightOnSurfaceVariant,
                                            maxLines = 1,
                                        )
                                    }
                                    Text(
                                        text = "Customize this card",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = LightPrimary,
                                        modifier = Modifier.clickable { onCustomizePreset(preset.draft) },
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
