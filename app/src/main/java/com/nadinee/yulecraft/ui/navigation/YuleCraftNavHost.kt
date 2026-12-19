package com.nadinee.yulecraft.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nadinee.yulecraft.ui.components.YuleCraftRoute
import com.nadinee.yulecraft.ui.screens.CardEditorScreen
import com.nadinee.yulecraft.ui.screens.CardPreviewScreen
import com.nadinee.yulecraft.ui.screens.HomeScreen
import com.nadinee.yulecraft.ui.screens.MyCardsScreen
import com.nadinee.yulecraft.ui.screens.TemplateGalleryScreen
import com.nadinee.yulecraft.ui.viewmodel.YuleCraftViewModel

@Composable
fun YuleCraftNavHost(
    viewModel: YuleCraftViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val navigateTab: (YuleCraftRoute) -> Unit = { target ->
        navController.navigate(target.route) {
            popUpTo(YuleCraftRoute.HOME.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = YuleCraftRoute.HOME.route,
        enterTransition = { fadeIn(animationSpec = tween(220)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
    ) {
        composable(YuleCraftRoute.HOME.route) {
            HomeScreen(
                savedCount = state.savedCards.size,
                onNavigate = navigateTab,
                onSelectTemplate = { tpl ->
                    viewModel.selectTemplate(tpl)
                    navController.navigate(YuleCraftRoute.EDITOR.route)
                },
                onCustomizePreset = { presetDraft ->
                    viewModel.customizePreset(presetDraft)
                    navController.navigate(YuleCraftRoute.EDITOR.route)
                },
            )
        }

        composable(YuleCraftRoute.TEMPLATES.route) {
            TemplateGalleryScreen(
                savedCount = state.savedCards.size,
                onNavigate = navigateTab,
                onSelectTemplate = { tpl ->
                    viewModel.selectTemplate(tpl)
                    navController.navigate(YuleCraftRoute.EDITOR.route)
                },
            )
        }

        composable(YuleCraftRoute.EDITOR.route) {
            CardEditorScreen(
                draft = state.draft,
                onBack = { navController.popBackStack() },
                onOpenPreview = {
                    viewModel.clearStatus()
                    navController.navigate(YuleCraftRoute.PREVIEW.route)
                },
                onGreetingChange = viewModel::updateGreeting,
                onSubtitleChange = viewModel::updateSubtitle,
                onRecipientChange = viewModel::updateRecipient,
                onSenderChange = viewModel::updateSender,
                onPositionChange = viewModel::updatePosition,
                onColorChange = viewModel::updateColor,
                onFontChange = viewModel::updateFont,
                onSizeChange = viewModel::updateSize,
                onAlignChange = viewModel::updateAlign,
                onDecorChange = viewModel::updateDecor,
                onBlankBgColorChange = viewModel::updateBlankBgColor,
                onBlankCenterModeChange = viewModel::updateBlankCenterMode,
                onCenterCaptionChange = viewModel::updateCenterCaption,
                onPhotoPicked = viewModel::importCustomPhoto,
                onRemovePhoto = viewModel::removeCustomPhoto,
                onAddStroke = viewModel::addDrawingStroke,
                onUndoStroke = viewModel::undoDrawingStroke,
                onClearDrawing = viewModel::clearDrawing,
            )
        }

        composable(YuleCraftRoute.PREVIEW.route) {
            CardPreviewScreen(
                draft = state.draft,
                isExporting = state.isExporting,
                statusMessage = state.statusMessage,
                statusIsError = state.statusIsError,
                onBackToEditor = { navController.popBackStack() },
                onOpenMyCards = { navigateTab(YuleCraftRoute.MY_CARDS) },
                onSaveAndExport = viewModel::saveAndExportCurrentCard,
                onShare = { viewModel.shareCard(state.draft) },
            )
        }

        composable(YuleCraftRoute.MY_CARDS.route) {
            MyCardsScreen(
                cards = state.savedCards,
                onNavigate = navigateTab,
                onSelectTemplate = { tpl ->
                    viewModel.selectTemplate(tpl)
                    navController.navigate(YuleCraftRoute.EDITOR.route)
                },
                onPreviewCard = { card ->
                    viewModel.openSavedCard(card)
                    navController.navigate(YuleCraftRoute.PREVIEW.route)
                },
                onEditCard = { card ->
                    viewModel.openSavedCard(card)
                    navController.navigate(YuleCraftRoute.EDITOR.route)
                },
                onShareCard = { card -> viewModel.shareCard(card.draft) },
                onDeleteCard = viewModel::deleteCard,
            )
        }
    }
}
