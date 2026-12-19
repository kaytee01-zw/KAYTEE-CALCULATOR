package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AngleMode
import com.example.ui.theme.AppearanceMode
import com.example.ui.theme.CalculatorPalette
import com.example.ui.theme.KeyShapeStyle
import com.example.ui.theme.PrecisionMode
import com.example.ui.theme.ThemePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.kayTeeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kaytee_calculator_prefs"
)

data class HistoryEntry(
    val id: String,
    val expression: String,
    val result: String,
    val rawResult: Double,
    val angleMode: AngleMode,
    val timestampMillis: Long
)

class CalculatorPreferencesRepository(private val context: Context) {

    private object Keys {
        val PALETTE = stringPreferencesKey("palette")
        val APPEARANCE = stringPreferencesKey("appearance_mode")
        val KEY_SHAPE = stringPreferencesKey("key_shape")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val SHOW_MEMORY = booleanPreferencesKey("show_memory_bar")
        val PRECISION = stringPreferencesKey("precision_mode")
        val ANGLE_MODE = stringPreferencesKey("angle_mode")
        val SCIENTIFIC_MODE = booleanPreferencesKey("scientific_mode")
        val MEMORY_VALUE = doublePreferencesKey("memory_value")
        val HISTORY_JSON = stringPreferencesKey("history_json")
    }

    val themePreferencesFlow: Flow<ThemePreferences> = context.kayTeeDataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs ->
            ThemePreferences(
                palette = CalculatorPalette.fromId(prefs[Keys.PALETTE]),
                appearanceMode = AppearanceMode.fromId(prefs[Keys.APPEARANCE]),
                keyShapeStyle = KeyShapeStyle.fromId(prefs[Keys.KEY_SHAPE]),
                useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
                hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
                showMemoryBar = prefs[Keys.SHOW_MEMORY] ?: false,
                precisionMode = PrecisionMode.fromId(prefs[Keys.PRECISION]),
                angleMode = AngleMode.fromId(prefs[Keys.ANGLE_MODE]),
                isScientificMode = prefs[Keys.SCIENTIFIC_MODE] ?: false
            )
        }

    val memoryValueFlow: Flow<Double> = context.kayTeeDataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs -> prefs[Keys.MEMORY_VALUE] ?: 0.0 }

    val historyFlow: Flow<List<HistoryEntry>> = context.kayTeeDataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs -> decodeHistory(prefs[Keys.HISTORY_JSON]) }

    suspend fun updatePreferences(transform: (ThemePreferences) -> ThemePreferences) {
        context.kayTeeDataStore.edit { prefs ->
            val current = ThemePreferences(
                palette = CalculatorPalette.fromId(prefs[Keys.PALETTE]),
                appearanceMode = AppearanceMode.fromId(prefs[Keys.APPEARANCE]),
                keyShapeStyle = KeyShapeStyle.fromId(prefs[Keys.KEY_SHAPE]),
                useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
                hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
                showMemoryBar = prefs[Keys.SHOW_MEMORY] ?: false,
                precisionMode = PrecisionMode.fromId(prefs[Keys.PRECISION]),
                angleMode = AngleMode.fromId(prefs[Keys.ANGLE_MODE]),
                isScientificMode = prefs[Keys.SCIENTIFIC_MODE] ?: false
            )
            val updated = transform(current)
            prefs[Keys.PALETTE] = updated.palette.id
            prefs[Keys.APPEARANCE] = updated.appearanceMode.id
            prefs[Keys.KEY_SHAPE] = updated.keyShapeStyle.id
            prefs[Keys.DYNAMIC_COLOR] = updated.useDynamicColor
            prefs[Keys.HAPTICS] = updated.hapticsEnabled
            prefs[Keys.SHOW_MEMORY] = updated.showMemoryBar
            prefs[Keys.PRECISION] = updated.precisionMode.id
            prefs[Keys.ANGLE_MODE] = updated.angleMode.id
            prefs[Keys.SCIENTIFIC_MODE] = updated.isScientificMode
        }
    }

    suspend fun saveMemoryValue(value: Double) {
        context.kayTeeDataStore.edit { prefs ->
            prefs[Keys.MEMORY_VALUE] = value
        }
    }

    suspend fun saveHistory(entries: List<HistoryEntry>) {
        val capped = entries.take(MAX_HISTORY_ITEMS)
        context.kayTeeDataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = encodeHistory(capped)
        }
    }

    private fun encodeHistory(entries: List<HistoryEntry>): String {
        val array = JSONArray()
        for (entry in entries) {
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("expression", entry.expression)
                put("result", entry.result)
                put("rawResult", if (entry.rawResult.isFinite()) entry.rawResult else 0.0)
                put("angleMode", entry.angleMode.id)
                put("timestampMillis", entry.timestampMillis)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeHistory(json: String?): List<HistoryEntry> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            val result = mutableListOf<HistoryEntry>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val expression = obj.optString("expression")
                val res = obj.optString("result")
                if (id.isNotBlank() && expression.isNotBlank()) {
                    result.add(
                        HistoryEntry(
                            id = id,
                            expression = expression,
                            result = res,
                            rawResult = obj.optDouble("rawResult", 0.0),
                            angleMode = AngleMode.fromId(obj.optString("angleMode")),
                            timestampMillis = obj.optLong("timestampMillis", 0L)
                        )
                    )
                }
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val MAX_HISTORY_ITEMS = 100
    }
}
