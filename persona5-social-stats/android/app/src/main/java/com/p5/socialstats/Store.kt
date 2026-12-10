package com.p5.socialstats

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

data class Mission(
    val id: String,
    val text: String,
    val icon: String,
    val pts: Int,
    val stat: String,
    val done: Boolean
)

/**
 * Guarda o estado do app (mesmo JSON que a página usa) e contém as regras de rank,
 * que são as mesmas do JavaScript.
 */
object Store {
    private const val PREFS = "p5_social_native"
    private const val KEY = "state"

    val ORDER = listOf("knowledge", "guts", "proficiency", "kindness", "charm")
    val LABEL = mapOf(
        "knowledge" to "Knowledge", "guts" to "Guts", "proficiency" to "Proficiency",
        "kindness" to "Kindness", "charm" to "Charm"
    )
    val SHORT = mapOf(
        "knowledge" to "KNOW", "guts" to "GUTS", "proficiency" to "PROF",
        "kindness" to "KIND", "charm" to "CHARM"
    )

    // [mínimo, máximo] de pontos de cada rank (1 a 5)
    private val RANKS: Map<String, Array<IntArray>> = mapOf(
        "knowledge" to arrayOf(intArrayOf(0, 34), intArrayOf(34, 82), intArrayOf(82, 126), intArrayOf(126, 192), intArrayOf(192, 260)),
        "guts" to arrayOf(intArrayOf(0, 11), intArrayOf(11, 29), intArrayOf(29, 57), intArrayOf(57, 113), intArrayOf(113, 160)),
        "proficiency" to arrayOf(intArrayOf(0, 12), intArrayOf(12, 34), intArrayOf(34, 60), intArrayOf(60, 87), intArrayOf(87, 130)),
        "kindness" to arrayOf(intArrayOf(0, 14), intArrayOf(14, 44), intArrayOf(44, 91), intArrayOf(91, 136), intArrayOf(136, 190)),
        "charm" to arrayOf(intArrayOf(0, 6), intArrayOf(6, 52), intArrayOf(52, 92), intArrayOf(92, 132), intArrayOf(132, 180))
    )

    private val TITLES: Map<String, List<String>> = mapOf(
        "knowledge" to listOf("Oblivious", "Learned", "Scholarly", "Encyclopedic", "Erudite"),
        "guts" to listOf("Milquetoast", "Bold", "Staunch", "Dauntless", "Lionhearted"),
        "proficiency" to listOf("Bumbling", "Decent", "Skilled", "Masterful", "Transcendent"),
        "kindness" to listOf("Inoffensive", "Considerate", "Empathetic", "Selfless", "Angelic"),
        "charm" to listOf("Existent", "Head-turning", "Suave", "Charismatic", "Debonair")
    )

    /** Texto pequeno da etiqueta, igual ao app: "Oblivious 0/34" (ou "Erudite 300 MAX"). */
    fun subtitle(k: String, pts: Int): String {
        val r = rank(k, pts)
        val title = TITLES.getValue(k)[r - 1]
        val mx = RANKS.getValue(k)[r - 1][1]
        return if (r == 5) "$title $pts MAX" else "$title $pts/$mx"
    }

    fun raw(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "") ?: ""

    fun write(ctx: Context, json: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, json).apply()
    }

    fun state(ctx: Context): JSONObject {
        val r = raw(ctx)
        val o = try {
            if (r.isEmpty()) JSONObject() else JSONObject(r)
        } catch (e: Exception) {
            JSONObject()
        }
        if (!o.has("points")) o.put("points", JSONObject())
        val p = o.getJSONObject("points")
        for (k in ORDER) {
            if (!p.has(k)) p.put(k, 0)
        }
        if (!o.has("logs")) o.put("logs", JSONArray())
        return o
    }

    fun points(o: JSONObject, k: String): Int = o.getJSONObject("points").optInt(k, 0)

    fun rank(k: String, pts: Int): Int {
        val rs = RANKS.getValue(k)
        var r = 1
        for (i in rs.indices) {
            if (pts >= rs[i][0]) r = i + 1
        }
        return r
    }

    /** Nível "visual" de 0,55 a 5,0 (define o tamanho de cada ponta da estrela). */
    fun visualLevel(k: String, pts: Int): Double {
        val rs = RANKS.getValue(k)
        val r = rank(k, pts)
        val mn = rs[r - 1][0]
        val mx = rs[r - 1][1]
        val frac = (pts - mn).toDouble() / (mx - mn).toDouble()
        val v = if (r == 5) {
            4.6 + minOf(1.0, frac) * 0.4
        } else {
            (r - 0.15) + maxOf(0.0, minOf(1.0, frac))
        }
        return maxOf(0.55, minOf(5.0, v))
    }

    /** Soma pontos dentro do JSON (sem gravar) e devolve uma mensagem curta para o aviso do widget. */
    private fun addInto(o: JSONObject, k: String, pts: Int, desc: String, mid: String): String {
        val p = o.getJSONObject("points")
        val oldRank = rank(k, p.optInt(k, 0))
        p.put(k, p.optInt(k, 0) + pts)
        val newRank = rank(k, p.optInt(k, 0))

        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        val time = String.format(Locale.US, "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
        val entry = JSONObject()
        entry.put("id", java.lang.Long.toString(now, 36) + "w")
        entry.put("stat", k)
        entry.put("pts", pts)
        entry.put("desc", desc)
        entry.put("ts", now)
        entry.put("mid", mid)
        entry.put("time", time)

        val old = o.getJSONArray("logs")
        val logs = JSONArray()
        logs.put(entry)
        for (i in 0 until minOf(old.length(), 199)) {
            logs.put(old.get(i))
        }
        o.put("logs", logs)

        var msg = "+" + pts + " " + LABEL.getValue(k)
        if (newRank > oldRank) msg += "  •  RANK UP! " + newRank
        return msg
    }

    fun add(ctx: Context, k: String, pts: Int, desc: String): String {
        val o = state(ctx)
        val msg = addInto(o, k, pts, desc, "")
        write(ctx, o.toString())
        return msg
    }

    // Mesmo formato do JavaScript: ano-mês-dia sem zeros à esquerda
    fun dayKey(c: Calendar = Calendar.getInstance()): String =
        "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH) + 1}-${c.get(Calendar.DAY_OF_MONTH)}"

    fun missionsList(ctx: Context): List<Mission> {
        val ms = state(ctx).optJSONArray("missions") ?: return emptyList()
        val today = dayKey()
        val out = ArrayList<Mission>()
        for (i in 0 until ms.length()) {
            val m = ms.getJSONObject(i)
            out.add(
                Mission(
                    m.optString("id"), m.optString("text"), m.optString("icon"),
                    m.optInt("pts", 1), m.optString("stat"), m.optString("done") == today
                )
            )
        }
        return out
    }

    /** Completa uma missão (uma vez por dia). Devolve a mensagem de sucesso ou null se já foi feita hoje. */
    fun completeMission(ctx: Context, id: String): String? {
        val o = state(ctx)
        val ms = o.optJSONArray("missions") ?: return null
        val today = dayKey()
        for (i in 0 until ms.length()) {
            val m = ms.getJSONObject(i)
            if (m.optString("id") == id) {
                if (m.optString("done") == today) return null
                val k = m.optString("stat")
                if (!ORDER.contains(k)) return null
                m.put("done", today)
                val msg = addInto(o, k, m.optInt("pts", 1), m.optString("text"), id)
                write(ctx, o.toString())
                return "✅ " + msg
            }
        }
        return null
    }

    fun missionsToday(o: JSONObject): Pair<Int, Int> {
        val ms = o.optJSONArray("missions") ?: return Pair(0, 0)
        val today = dayKey()
        var done = 0
        for (i in 0 until ms.length()) {
            if (ms.getJSONObject(i).optString("done") == today) done++
        }
        return Pair(done, ms.length())
    }

    fun todayPoints(o: JSONObject): Int {
        val logs = o.optJSONArray("logs") ?: return 0
        val today = dayKey()
        var sum = 0
        for (i in 0 until logs.length()) {
            val e = logs.getJSONObject(i)
            val ts = e.optLong("ts", 0L)
            if (ts > 0L) {
                val c = Calendar.getInstance()
                c.timeInMillis = ts
                if (dayKey(c) == today) sum += e.optInt("pts", 0)
            }
        }
        return sum
    }
}
