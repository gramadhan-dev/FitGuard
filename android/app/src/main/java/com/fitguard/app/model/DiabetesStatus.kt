package com.fitguard.app.model

/**
 * Values stored in `users/{uid}/profile.diabetesStatus` (DATABASE.md §1).
 *
 * PRD.md §6.5 only shows the diabetes risk screening entry to users who
 * indicate they are *not diagnosed* (`none`). Users who are diagnosed or who
 * prefer not to say (`unknown`) never see the entry.
 */
enum class DiabetesStatus(val storedValue: String) {
    TYPE_1("type1"),
    TYPE_2("type2"),
    NONE("none"),
    UNKNOWN("unknown"),
    ;

    val showsPredictionEntry: Boolean
        get() = this == NONE

    companion object {
        fun fromStoredValue(value: String?): DiabetesStatus =
            entries.firstOrNull { it.storedValue == value } ?: UNKNOWN
    }
}
