package com.example.shoppingapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.shoppingapp.model.BuiltInSubCategoryIds
import com.example.shoppingapp.model.MainCategory
import com.example.shoppingapp.model.Order
import com.example.shoppingapp.model.Priority
import com.example.shoppingapp.model.SubCategoryIconIds
import com.example.shoppingapp.model.UserSubCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

val Context.appStateDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_state_prefs")

class AppStateRepository(
    private val dataStore: DataStore<Preferences>
) {

    private val ordersKey = stringPreferencesKey("orders_json")
    private val categoriesKey = stringPreferencesKey("categories_json")
    private val selectedCategoryKey = intPreferencesKey("selected_main_category")
    private val subCategoriesKey = stringPreferencesKey("sub_categories_json")
    private val disabledBuiltInSubCategoriesKey = stringPreferencesKey("disabled_built_in_sub_categories_json")
    private val builtInSubCategoryColorsKey = stringPreferencesKey("built_in_sub_category_colors_json")
    private val recentColorsKey = stringPreferencesKey("recent_colors_json")

    val ordersFlow: Flow<List<Order>> = dataStore.data.map { prefs ->
        prefs[ordersKey]?.let { ordersFromJson(it) } ?: emptyList()
    }

    val categoriesFlow: Flow<List<MainCategory>> = dataStore.data.map { prefs ->
        prefs[categoriesKey]?.let { categoriesFromJson(it) } ?: emptyList()
    }

    val selectedMainCategoryFlow: Flow<Int?> = dataStore.data.map { prefs ->
        prefs[selectedCategoryKey]
    }

    val userSubCategoriesFlow: Flow<List<UserSubCategory>> = dataStore.data.map { prefs ->
        prefs[subCategoriesKey]?.let { userSubCategoriesFromJson(it) } ?: emptyList()
    }

    val disabledBuiltInSubCategoryIdsFlow: Flow<Set<String>> = dataStore.data.map { prefs ->
        prefs[disabledBuiltInSubCategoriesKey]?.let { disabledBuiltInsFromJson(it) } ?: emptySet()
    }

    val builtInSubCategoryColorsFlow: Flow<Map<String, Int>> = dataStore.data.map { prefs ->
        prefs[builtInSubCategoryColorsKey]?.let { builtInColorsFromJson(it) } ?: emptyMap()
    }

    val recentColorsFlow: Flow<List<Int>> = dataStore.data.map { prefs ->
        prefs[recentColorsKey]?.let { recentColorsFromJson(it) } ?: emptyList()
    }

    suspend fun saveOrders(orders: List<Order>) {
        dataStore.edit { prefs ->
            prefs[ordersKey] = ordersToJson(orders)
        }
    }

    suspend fun saveCategories(categories: List<MainCategory>) {
        dataStore.edit { prefs ->
            prefs[categoriesKey] = categoriesToJson(categories)
        }
    }

    suspend fun saveUserSubCategories(subCategories: List<UserSubCategory>) {
        dataStore.edit { prefs ->
            prefs[subCategoriesKey] = userSubCategoriesToJson(subCategories)
        }
    }

    suspend fun saveDisabledBuiltInSubCategoryIds(ids: Set<String>) {
        dataStore.edit { prefs ->
            prefs[disabledBuiltInSubCategoriesKey] = disabledBuiltInsToJson(ids)
        }
    }

    suspend fun saveBuiltInSubCategoryColors(colors: Map<String, Int>) {
        dataStore.edit { prefs ->
            prefs[builtInSubCategoryColorsKey] = builtInColorsToJson(colors)
        }
    }

    suspend fun saveRecentColors(colors: List<Int>) {
        dataStore.edit { prefs ->
            prefs[recentColorsKey] = recentColorsToJson(colors)
        }
    }

    suspend fun saveSelectedMainCategory(id: Int?) {
        dataStore.edit { prefs ->
            if (id == null) {
                prefs.remove(selectedCategoryKey)
            } else {
                prefs[selectedCategoryKey] = id
            }
        }
    }

    suspend fun ensureDefaults(
        defaultCategories: List<MainCategory>,
        defaultOrders: List<Order>
    ) {
        dataStore.edit { prefs ->
            if (!prefs.contains(categoriesKey)) {
                prefs[categoriesKey] = categoriesToJson(defaultCategories)
            }
            if (!prefs.contains(ordersKey)) {
                prefs[ordersKey] = ordersToJson(defaultOrders)
            }
            if (!prefs.contains(subCategoriesKey)) {
                prefs[subCategoriesKey] = userSubCategoriesToJson(emptyList())
            }
            if (!prefs.contains(disabledBuiltInSubCategoriesKey)) {
                prefs[disabledBuiltInSubCategoriesKey] = disabledBuiltInsToJson(emptySet())
            }
            if (!prefs.contains(builtInSubCategoryColorsKey)) {
                prefs[builtInSubCategoryColorsKey] = builtInColorsToJson(emptyMap())
            }
            if (!prefs.contains(recentColorsKey)) {
                prefs[recentColorsKey] = recentColorsToJson(emptyList())
            }
        }
    }

    private fun userSubCategoriesToJson(subCategories: List<UserSubCategory>): String {
        val array = JSONArray()
        subCategories.forEach { sub ->
            array.put(
                JSONObject()
                    .put("id", sub.id)
                    .put("name", sub.name)
                    .put("iconId", sub.iconId)
                    .put("colorArgb", sub.colorArgb)
            )
        }
        return array.toString()
    }

    private fun userSubCategoriesFromJson(json: String): List<UserSubCategory> {
        val array = JSONArray(json)
        val result = mutableListOf<UserSubCategory>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val id = obj.optString("id").trim()
            val name = obj.optString("name").trim()
            val iconId = obj.optString("iconId", SubCategoryIconIds.TAG).trim().ifEmpty { SubCategoryIconIds.TAG }
            val colorArgb = if (obj.has("colorArgb")) obj.optInt("colorArgb") else 0xFF4CAF50.toInt()
            if (id.isNotEmpty() && name.isNotEmpty()) {
                result.add(UserSubCategory(id = id, name = name, iconId = iconId, colorArgb = colorArgb))
            }
        }
        return result
    }

    private fun disabledBuiltInsToJson(ids: Set<String>): String {
        val array = JSONArray()
        ids.forEach { id ->
            array.put(id)
        }
        return array.toString()
    }

    private fun disabledBuiltInsFromJson(json: String): Set<String> {
        val array = JSONArray(json)
        val result = mutableSetOf<String>()
        for (i in 0 until array.length()) {
            val id = array.optString(i).trim()
            if (id.isNotEmpty()) result.add(id)
        }
        // Safety: never allow disabling OTHER at the persistence layer.
        result.remove(BuiltInSubCategoryIds.OTHER)
        return result
    }

    private fun builtInColorsToJson(colors: Map<String, Int>): String {
        val obj = JSONObject()
        colors.forEach { (id, color) ->
            obj.put(id, color)
        }
        return obj.toString()
    }

    private fun builtInColorsFromJson(json: String): Map<String, Int> {
        val obj = JSONObject(json)
        val result = mutableMapOf<String, Int>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next().trim()
            if (key.isNotEmpty()) {
                result[key] = obj.optInt(key)
            }
        }
        return result
    }

    private fun recentColorsToJson(colors: List<Int>): String {
        val arr = JSONArray()
        colors.forEach { color ->
            arr.put(color)
        }
        return arr.toString()
    }

    private fun recentColorsFromJson(json: String): List<Int> {
        val arr = JSONArray(json)
        val result = mutableListOf<Int>()
        for (i in 0 until arr.length()) {
            result.add(arr.optInt(i))
        }
        return result
    }

    private fun categoriesToJson(categories: List<MainCategory>): String {
        val array = JSONArray()
        categories.forEach { category ->
            array.put(
                JSONObject()
                    .put("id", category.id)
                    .put("name", category.name)
                    .put("detail", category.detail)
            )
        }
        return array.toString()
    }

    private fun categoriesFromJson(json: String): List<MainCategory> {
        val array = JSONArray(json)
        val result = mutableListOf<MainCategory>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                MainCategory(
                    id = obj.optInt("id"),
                    name = obj.optString("name"),
                    // Backward-compat: older versions didn't store detail.
                    detail = obj.optString("detail", "")
                )
            )
        }
        return result
    }

    private fun ordersToJson(orders: List<Order>): String {
        val array = JSONArray()
        orders.forEach { order ->
            val obj = JSONObject()
                .put("id", order.id)
                .put("title", order.title)
                .put("received", order.received)
                .put("priority", order.priority.name)
                .put("mainCategoryId", order.mainCategoryId)
                .put("subCategoryId", order.subCategoryId)
                .put("note", order.note)
                .put("link", order.link)
                .put("previewImageUrl", order.previewImageUrl)
                .put("createdAt", order.createdAt)

            if (order.budget == null) {
                obj.put("budget", JSONObject.NULL)
            } else {
                obj.put("budget", order.budget)
            }

            array.put(obj)
        }
        return array.toString()
    }

    private fun ordersFromJson(json: String): List<Order> {
        val array = JSONArray(json)
        val result = mutableListOf<Order>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)

            val link = obj.optString("link", "")
            // Migration:
            // - Newer versions may have stored previewImageUrls (JSONArray). We keep only the first.
            // - Otherwise fall back to previewImageUrl.
            val previewImageUrlFromList = if (obj.has("previewImageUrls") && !obj.isNull("previewImageUrls")) {
                obj.optJSONArray("previewImageUrls")
                    ?.optString(0)
                    ?.trim()
                    ?.ifBlank { null }
            } else {
                null
            }

            val previewImageUrl = previewImageUrlFromList
                ?: if (obj.has("previewImageUrl") && !obj.isNull("previewImageUrl")) {
                    obj.optString("previewImageUrl").trim().ifBlank { null }
                } else {
                    null
                }

            val budget = if (obj.has("budget") && !obj.isNull("budget")) obj.optDouble("budget") else null

            // Backward-compat: older versions stored enum name under "subCategory".
            val subCategoryId = when {
                obj.has("subCategoryId") -> obj.optString("subCategoryId", BuiltInSubCategoryIds.OTHER)
                obj.has("subCategory") -> obj.optString("subCategory", BuiltInSubCategoryIds.OTHER)
                else -> BuiltInSubCategoryIds.OTHER
            }.ifBlank { BuiltInSubCategoryIds.OTHER }

            result.add(
                Order(
                    id = obj.optInt("id"),
                    title = obj.optString("title"),
                    received = obj.optBoolean("received"),
                    priority = runCatching { Priority.valueOf(obj.optString("priority")) }
                        .getOrDefault(Priority.MEDIUM),
                    mainCategoryId = if (obj.isNull("mainCategoryId")) null else obj.optInt("mainCategoryId"),
                    subCategoryId = subCategoryId,
                    note = obj.optString("note"),
                    link = link,
                    previewImageUrl = previewImageUrl,
                    budget = budget,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }
        return result
    }
}
