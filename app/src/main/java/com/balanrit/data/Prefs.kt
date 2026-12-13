package com.balanrit.data

import android.content.Context
import androidx.core.content.edit

class Prefs(context: Context) {

    private val sp = context.getSharedPreferences("balanrit", Context.MODE_PRIVATE)

    var name: String
        get() = sp.getString(KEY_NAME, "") ?: ""
        set(value) = sp.edit { putString(KEY_NAME, value.trim()) }

    var avatarPath: String
        get() = sp.getString(KEY_AVATAR, "") ?: ""
        set(value) = sp.edit { putString(KEY_AVATAR, value) }

    var weightKg: Int
        get() = sp.getInt(KEY_WEIGHT, 70)
        set(value) = sp.edit { putInt(KEY_WEIGHT, value.coerceIn(30, 250)) }

    var heightCm: Int
        get() = sp.getInt(KEY_HEIGHT, 175)
        set(value) = sp.edit { putInt(KEY_HEIGHT, value.coerceIn(100, 250)) }

    val waterNorm: Int
        get() = com.balanrit.logic.Health.waterNormMl(weightKg)

    var waterGoal: Int
        get() = sp.getInt(KEY_GOAL, waterNorm)
        set(value) = sp.edit { putInt(KEY_GOAL, value.coerceIn(500, 6000)) }

    /** 0 = system, 1 = light, 2 = dark. */
    var theme: Int
        get() = sp.getInt(KEY_THEME, 1)
        set(value) = sp.edit { putInt(KEY_THEME, value) }

    var notificationsEnabled: Boolean
        get() = sp.getBoolean(KEY_NOTIF, true)
        set(value) = sp.edit { putBoolean(KEY_NOTIF, value) }

    var quietHoursEnabled: Boolean
        get() = sp.getBoolean(KEY_QUIET, true)
        set(value) = sp.edit { putBoolean(KEY_QUIET, value) }

    var quietStart: Int
        get() = sp.getInt(KEY_QUIET_START, 23 * 60)
        set(value) = sp.edit { putInt(KEY_QUIET_START, value) }

    var quietEnd: Int
        get() = sp.getInt(KEY_QUIET_END, 7 * 60)
        set(value) = sp.edit { putInt(KEY_QUIET_END, value) }

    var onboardingDone: Boolean
        get() = sp.getBoolean(KEY_ONBOARDING, false)
        set(value) = sp.edit { putBoolean(KEY_ONBOARDING, value) }

    var vibration: Boolean
        get() = sp.getBoolean(KEY_VIBRATION, true)
        set(value) = sp.edit { putBoolean(KEY_VIBRATION, value) }

    fun isQuietNow(nowMinutes: Int = nowMinutes()): Boolean {
        if (!quietHoursEnabled) return false
        return if (quietStart <= quietEnd) {
            nowMinutes in quietStart until quietEnd
        } else {
            nowMinutes >= quietStart || nowMinutes < quietEnd
        }
    }

    companion object {
        private const val KEY_NAME = "name"
        private const val KEY_GOAL = "water_goal"
        private const val KEY_AVATAR = "avatar"
        private const val KEY_WEIGHT = "weight"
        private const val KEY_HEIGHT = "height"
        private const val KEY_THEME = "theme"
        private const val KEY_NOTIF = "notifications"
        private const val KEY_QUIET = "quiet"
        private const val KEY_QUIET_START = "quiet_start"
        private const val KEY_QUIET_END = "quiet_end"
        private const val KEY_ONBOARDING = "onboarding"
        private const val KEY_VIBRATION = "vibration"

        fun nowMinutes(): Int {
            val now = java.time.LocalTime.now()
            return now.hour * 60 + now.minute
        }
    }
}
