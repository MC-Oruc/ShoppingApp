package com.example.shoppingapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.shoppingapp.model.MainCategory
import com.example.shoppingapp.model.Order
import com.example.shoppingapp.model.Priority
import com.example.shoppingapp.model.SubCategory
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

    val ordersFlow: Flow<List<Order>> = dataStore.data.map { prefs ->
        prefs[ordersKey]?.let { ordersFromJson(it) } ?: emptyList()
    }

    val categoriesFlow: Flow<List<MainCategory>> = dataStore.data.map { prefs ->
        prefs[categoriesKey]?.let { categoriesFromJson(it) } ?: emptyList()
    }

    val selectedMainCategoryFlow: Flow<Int?> = dataStore.data.map { prefs ->
        prefs[selectedCategoryKey]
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
        }
    }

    private fun categoriesToJson(categories: List<MainCategory>): String {
        val array = JSONArray()
        categories.forEach { category ->
            array.put(
                JSONObject()
                    .put("id", category.id)
                    .put("name", category.name)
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
                    name = obj.optString("name")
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
                .put("subCategory", order.subCategory.name)
                .put("note", order.note)
                .put("link", order.link)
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
            val budget = if (obj.has("budget") && !obj.isNull("budget")) obj.optDouble("budget") else null

            result.add(
                Order(
                    id = obj.optInt("id"),
                    title = obj.optString("title"),
                    received = obj.optBoolean("received"),
                    priority = runCatching { Priority.valueOf(obj.optString("priority")) }
                        .getOrDefault(Priority.MEDIUM),
                    mainCategoryId = if (obj.isNull("mainCategoryId")) null else obj.optInt("mainCategoryId"),
                    subCategory = runCatching { SubCategory.valueOf(obj.optString("subCategory")) }
                        .getOrDefault(SubCategory.OTHER),
                    note = obj.optString("note"),
                    link = link,
                    budget = budget,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }
        return result
    }
}
