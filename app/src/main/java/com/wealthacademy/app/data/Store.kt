package com.wealthacademy.app.data
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*

object Store {
    private lateinit var sp: SharedPreferences
    var name by mutableStateOf("")
    var dark by mutableStateOf(true)
    var cur by mutableStateOf("$")
    var xp by mutableStateOf(0)
    var streak by mutableStateOf(0)
    var lastDay by mutableStateOf(0L)
    var done by mutableStateOf(setOf<String>())
    var attempts by mutableStateOf(0)
    var correct by mutableStateOf(0)
    var habits by mutableStateOf(setOf<String>())
    var goals by mutableStateOf(listOf<String>())
    var notifOn by mutableStateOf(false)
    var notifHour by mutableStateOf(20)

    fun init(c: Context) {
        sp = c.getSharedPreferences("wa", Context.MODE_PRIVATE)
        name = sp.getString("name", "") ?: ""; dark = sp.getBoolean("dark", true); cur = sp.getString("cur", "$") ?: "$"
        xp = sp.getInt("xp", 0); streak = sp.getInt("streak", 0); lastDay = sp.getLong("lastDay", 0L)
        done = (sp.getString("done", "") ?: "").split(",").filter { it.isNotBlank() }.toSet()
        attempts = sp.getInt("attempts", 0); correct = sp.getInt("correct", 0)
        habits = (sp.getString("habits", "") ?: "").split(",").filter { it.isNotBlank() }.toSet()
        goals = (sp.getString("goals", "") ?: "").split("|").filter { it.isNotBlank() }
        notifOn = sp.getBoolean("notifOn", false); notifHour = sp.getInt("notifHour", 20)
    }
    fun save() {
        sp.edit().putString("name", name).putBoolean("dark", dark).putString("cur", cur).putInt("xp", xp).putInt("streak", streak)
            .putLong("lastDay", lastDay).putString("done", done.joinToString(",")).putInt("attempts", attempts).putInt("correct", correct)
            .putString("habits", habits.filter { it.startsWith("${today()}:") }.joinToString(",")).putString("goals", goals.joinToString("|"))
            .putBoolean("notifOn", notifOn).putInt("notifHour", notifHour).apply()
    }

    fun today(): Long = System.currentTimeMillis() / 86400000L
    fun fmt(d: Double) = "%,.2f".format(d)
    fun money(d: Double) = "${fmt(d)} $cur"
    fun level() = xp / 100 + 1
    fun liveStreak() = if (lastDay >= today() - 1) streak else 0
    fun accuracy() = if (attempts == 0) 0 else correct * 100 / attempts
    fun unlocked(level: Int) = level == 1 || Content.levels[level - 2].lessons.all { it.id in done }

    fun touchStreak() {
        val t = today(); if (lastDay == t) return
        streak = if (lastDay == t - 1) streak + 1 else 1; lastDay = t
    }
    fun addXp(n: Int) { xp += n; touchStreak(); save() }
    fun complete(id: String) { if (id !in done) { done = done + id; addXp(15) } else { touchStreak(); save() } }
    fun answered(ok: Boolean) { attempts++; if (ok) correct++; save() }
    fun habitDone(k: String) = "${today()}:$k" in habits
    fun toggleHabit(k: String) {
        val key = "${today()}:$k"
        if (key in habits) habits = habits - key else { habits = habits + key; addXp(5) }
        save()
    }
}
