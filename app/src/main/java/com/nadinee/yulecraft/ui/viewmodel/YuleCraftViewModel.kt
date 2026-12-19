package com.nadinee.yulecraft.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nadinee.yulecraft.data.model.BlankBgColor
import com.nadinee.yulecraft.data.model.BlankCenterMode
import com.nadinee.yulecraft.data.model.CardDraft
import com.nadinee.yulecraft.data.model.CardTextAlign
import com.nadinee.yulecraft.data.model.DrawStroke
import com.nadinee.yulecraft.data.model.SavedCard
import com.nadinee.yulecraft.data.model.TemplateId
import com.nadinee.yulecraft.data.model.Templates
import com.nadinee.yulecraft.data.model.TextColorOption
import com.nadinee.yulecraft.data.model.TextFontOption
import com.nadinee.yulecraft.data.model.TextPosition
import com.nadinee.yulecraft.data.model.TextSizeOption
import com.nadinee.yulecraft.data.storage.CardRepository
import com.nadinee.yulecraft.ui.export.CardExportRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class YuleCraftUiState(
    val draft: CardDraft = Templates.createDraftFor(TemplateId.CLASSIC),
    val savedCards: List<SavedCard> = Templates.initialSavedCards,
    val isExporting: Boolean = false,
    val statusMessage: String? = null,
    val statusIsError: Boolean = false,
)

class YuleCraftViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CardRepository(application)

    private val _uiState = MutableStateFlow(YuleCraftUiState())
    val uiState: StateFlow<YuleCraftUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = repository.savedCardsFlow.first()
            val draft = repository.draftFlow.first()
            _uiState.update { it.copy(savedCards = saved, draft = draft) }
        }
    }

    fun selectTemplate(templateId: TemplateId) {
        updateDraft(Templates.createDraftFor(templateId))
    }

    fun customizePreset(draft: CardDraft) {
        updateDraft(draft.copy(editingCardId = null))
    }

    fun openSavedCard(card: SavedCard) {
        updateDraft(card.draft.copy(editingCardId = card.id))
    }

    fun updateGreeting(greeting: String) = editDraft { it.copy(greeting = greeting) }
    fun updateSubtitle(subtitle: String) = editDraft { it.copy(subtitle = subtitle) }
    fun updateRecipient(recipient: String) = editDraft { it.copy(recipient = recipient) }
    fun updateSender(sender: String) = editDraft { it.copy(sender = sender) }
    fun updatePosition(position: TextPosition) = editDraft { it.copy(position = position) }
    fun updateColor(color: TextColorOption) = editDraft { it.copy(color = color) }
    fun updateFont(font: TextFontOption) = editDraft { it.copy(font = font) }
    fun updateSize(size: TextSizeOption) = editDraft { it.copy(size = size) }
    fun updateAlign(align: CardTextAlign) = editDraft { it.copy(align = align) }
    fun updateDecor(decor: Boolean) = editDraft { it.copy(decor = decor) }

    // Blank Card Studio actions
    fun updateBlankBgColor(bg: BlankBgColor) = editDraft { current ->
        val nextTextColor = when {
            bg.isDark && current.color.isDark -> TextColorOption.WARM_CREAM
            !bg.isDark && !current.color.isDark -> TextColorOption.FOREST_GREEN
            else -> current.color
        }
        current.copy(blankBgColor = bg, color = nextTextColor)
    }

    fun updateBlankCenterMode(mode: BlankCenterMode) = editDraft { it.copy(blankCenterMode = mode) }
    fun updateCenterCaption(caption: String) = editDraft { it.copy(centerCaption = caption) }

    fun importCustomPhoto(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val app = getApplication<Application>()
                    val dir = File(app.filesDir, "custom_images").apply { mkdirs() }
                    val target = File(dir, "card_photo_${System.currentTimeMillis()}.jpg")
                    app.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(target).use { output -> input.copyTo(output) }
                    } ?: return@runCatching null
                    target.absolutePath
                }.getOrNull()
            }
            if (savedPath != null) {
                editDraft {
                    it.copy(
                        blankCenterMode = BlankCenterMode.PHOTO,
                        customImagePath = savedPath,
                    )
                }
            }
        }
    }

    fun removeCustomPhoto() = editDraft { it.copy(customImagePath = null) }

    fun addDrawingStroke(stroke: DrawStroke) {
        if (stroke.points.isEmpty()) return
        editDraft { it.copy(drawingStrokes = it.drawingStrokes + stroke) }
    }

    fun undoDrawingStroke() = editDraft {
        if (it.drawingStrokes.isEmpty()) it else it.copy(drawingStrokes = it.drawingStrokes.dropLast(1))
    }

    fun clearDrawing() = editDraft { it.copy(drawingStrokes = emptyList()) }

    private fun editDraft(transform: (CardDraft) -> CardDraft) {
        val next = transform(_uiState.value.draft)
        updateDraft(next)
    }

    private fun updateDraft(next: CardDraft) {
        _uiState.update { it.copy(draft = next, statusMessage = null) }
        viewModelScope.launch { repository.saveDraft(next) }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null, statusIsError = false) }
    }

    fun saveAndExportCurrentCard() {
        val currentDraft = _uiState.value.draft
        val now = System.currentTimeMillis()
        val savedAt = Templates.formatShortDate(now)

        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, statusMessage = null, statusIsError = false) }

            val currentCards = _uiState.value.savedCards
            val existing = currentDraft.editingCardId?.let { id -> currentCards.find { it.id == id } }
            val updatedCards: List<SavedCard>
            val updatedDraft: CardDraft

            if (existing != null) {
                updatedDraft = currentDraft
                updatedCards = currentCards.map { card ->
                    if (card.id == existing.id) {
                        card.copy(draft = updatedDraft, savedAt = savedAt, timestamp = now)
                    } else {
                        card
                    }
                }
            } else {
                val newId = "card-$now"
                updatedDraft = currentDraft.copy(editingCardId = newId)
                val newCard = SavedCard(
                    id = newId,
                    draft = updatedDraft,
                    savedAt = savedAt,
                    timestamp = now,
                )
                updatedCards = listOf(newCard) + currentCards
            }

            repository.saveDraft(updatedDraft)
            repository.saveCards(updatedCards)
            _uiState.update { it.copy(draft = updatedDraft, savedCards = updatedCards) }

            val exportResult = CardExportRenderer.saveCardToGallery(getApplication(), updatedDraft)
            exportResult.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            statusMessage = "Exported 1080×1440 PNG & saved to My Cards",
                            statusIsError = false,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            statusMessage = "Saved to My Cards, but gallery export failed: ${error.localizedMessage ?: "error"}",
                            statusIsError = true,
                        )
                    }
                },
            )
        }
    }

    fun shareCard(draft: CardDraft = _uiState.value.draft) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, statusMessage = null, statusIsError = false) }
            val result = CardExportRenderer.shareCard(getApplication(), draft)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isExporting = false) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            statusMessage = "Could not share card: ${error.localizedMessage ?: "error"}",
                            statusIsError = true,
                        )
                    }
                },
            )
        }
    }

    fun deleteCard(cardId: String) {
        viewModelScope.launch {
            val nextCards = _uiState.value.savedCards.filterNot { it.id == cardId }
            val nextDraft = if (_uiState.value.draft.editingCardId == cardId) {
                _uiState.value.draft.copy(editingCardId = null)
            } else {
                _uiState.value.draft
            }
            repository.saveCards(nextCards)
            repository.saveDraft(nextDraft)
            _uiState.update { it.copy(savedCards = nextCards, draft = nextDraft) }
        }
    }
}
