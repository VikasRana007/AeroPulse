package com.vikas.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object PreferencesKeys {
        val RECENT_SEARCH_QUERY = stringPreferencesKey("recent_search_query")
        val PREFERRED_NEWS_SITE = stringPreferencesKey("preferred_news_site")
    }

    val recentSearchQueryStream: Flow<String> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.RECENT_SEARCH_QUERY] ?: ""
    }

    val preferredNewsSiteStream: Flow<String?> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.PREFERRED_NEWS_SITE]
    }

    suspend fun saveRecentSearchQuery(query: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.RECENT_SEARCH_QUERY] = query
        }
    }

    suspend fun savePreferredNewsSite(newsSite: String?) {
        dataStore.edit { preferences ->
            if (newsSite == null) {
                preferences.remove(PreferencesKeys.PREFERRED_NEWS_SITE)
            } else {
                preferences[PreferencesKeys.PREFERRED_NEWS_SITE] = newsSite
            }
        }
    }
}
