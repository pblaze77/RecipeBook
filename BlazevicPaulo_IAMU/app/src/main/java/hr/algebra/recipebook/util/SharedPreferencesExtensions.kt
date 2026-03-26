package hr.algebra.recipebook.util

import android.content.SharedPreferences

private const val SORT_ORDER_KEY = "SortOrder"
private const val SORT_ZA = "Z_A"
private const val SORT_AZ = "A_Z"

var SharedPreferences.sortOrder: String
    get() = getString(SORT_ORDER_KEY, SORT_ZA) ?: SORT_ZA
    set(value) {
        edit().putString(SORT_ORDER_KEY, value).apply()
    }
