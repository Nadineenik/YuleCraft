package com.nadinee.yulecraft.data.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nadinee.yulecraft.data.model.CardDraft
import com.nadinee.yulecraft.data.model.SavedCard
import com.nadinee.yulecraft.data.model.TemplateId
import com.nadinee.yulecraft.data.model.Templates
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.yuleCraftDataStore by preferencesDataStore(name = "yulecraft_prefs")

class CardRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val SAVED_CARDS = stringPreferencesKey("saved_cards_json")
        val CURRENT_DRAFT = stringPreferencesKey("current_draft_json")
    }

    val savedCardsFlow: Flow<List<SavedCard>> = context.yuleCraftDataStore.data.map { prefs ->
        val raw = prefs[Keys.SAVED_CARDS]
        if (raw == null) {
            Templates.initialSavedCards
        } else {
            runCatching { json.decodeFromString<List<SavedCard>>(raw) }
                .getOrElse { Templates.initialSavedCards }
        }
    }

    val draftFlow: Flow<CardDraft> = context.yuleCraftDataStore.data.map { prefs ->
        val raw = prefs[Keys.CURRENT_DRAFT]
        if (raw == null) {
            Templates.createDraftFor(TemplateId.CLASSIC)
        } else {
            runCatching { json.decodeFromString<CardDraft>(raw) }
                .getOrElse { Templates.createDraftFor(TemplateId.CLASSIC) }
        }
    }

    suspend fun saveDraft(draft: CardDraft) {
        context.yuleCraftDataStore.edit { prefs ->
            prefs[Keys.CURRENT_DRAFT] = json.encodeToString(draft)
        }
    }

    suspend fun saveCards(cards: List<SavedCard>) {
        context.yuleCraftDataStore.edit { prefs ->
            prefs[Keys.SAVED_CARDS] = json.encodeToString(cards)
        }
    }
}
