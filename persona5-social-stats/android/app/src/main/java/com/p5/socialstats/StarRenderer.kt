package com.p5.socialstats

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import org.json.JSONObject
import java.util.Locale

/** Desenha, numa única imagem transparente, a estrela de stats e as etiquetas em volta (igual ao app). */
object StarRenderer {
    private val ANGLES = doubleArrayOf(-90.0, -18.0, 54.0, 126.0, 198.0)
    private const val VALLEY = 0.43

    // Centro e largura máxima de cada etiqueta (ordem: knowledge, guts, proficiency, kindness, charm),
    // como fração do tamanho do widget.
    // ATENÇÃO: precisam bater com os pesos do layout res/layout/p5_widget_stats.xml (áreas de toque).
    private val CELL_X = doubleArrayOf(0.50, 0.82, 0.81, 0.21, 0.18)
    private val CELL_Y = doubleArrayOf(0.075, 0.35, 0.92, 0.92, 0.35)
    private val CELL_W = doubleArrayOf(0.50, 0.36, 0.38, 0.38, 0.36)

    private fun starPath(cx: Float, cy: Float, radii: DoubleArray): Path {
        val path = Path()
        for (i in 0 until 5) {
            val a = Math.toRadians(ANGLES[i])
            val v = Math.toRadians(ANGLES[i] + 36.0)
            val rt = radii[i]
            val rv = (radii[i] + radii[(i + 1) % 5]) * 0.5 * VALLEY
            val tx = cx + (Math.cos(a) * rt).toFloat()
            val ty = cy + (Math.sin(a) * rt).toFloat()
            val vx = cx + (Math.cos(v) * rv).toFloat()
            val vy = cy + (Math.sin(v) * rv).toFloat()
            if (i == 0) path.moveTo(tx, ty) else path.lineTo(tx, ty)
            path.lineTo(vx, vy)
        }
        path.close()
        return path
    }

    /** Estrela dourada facetada (lado claro/escuro), mini-estrela no centro e pontos de rank. */
    private fun drawUserStar(canvas: Canvas, cx: Float, cy: Float, radii: DoubleArray, maxR: Double, dotR: Float) {
        val n = 5
        val pi5 = Math.PI / 5.0

        fun pt(a: Double, r: Double): FloatArray =
            floatArrayOf(cx + (Math.cos(a) * r).toFloat(), cy + (Math.sin(a) * r).toFloat())

        val tip = Array(n) { i -> pt(Math.toRadians(ANGLES[i]), radii[i]) }
        val valley = Array(n) { i ->
            val j = (i + 1) % n
            val r = minOf(VALLEY * (radii[i] + radii[j]) / 2.0, 0.85 * minOf(radii[i], radii[j]))
            pt(Math.toRadians(ANGLES[i]) + pi5, r)
        }
        val center = floatArrayOf(cx, cy)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.style = Paint.Style.FILL_AND_STROKE
        paint.strokeWidth = 1.2f
        paint.strokeJoin = Paint.Join.ROUND

        fun tri(a: FloatArray, b: FloatArray, c: FloatArray, color: Int) {
            val p = Path()
            p.moveTo(a[0], a[1])
            p.lineTo(b[0], b[1])
            p.lineTo(c[0], c[1])
            p.close()
            paint.color = color
            canvas.drawPath(p, paint)
        }

        val outline = Path()
        for (i in 0 until n) {
            if (i == 0) outline.moveTo(tip[i][0], tip[i][1]) else outline.lineTo(tip[i][0], tip[i][1])
            outline.lineTo(valley[i][0], valley[i][1])
        }
        outline.close()
        paint.color = 0xFFD48F06.toInt()
        canvas.drawPath(outline, paint)

        for (i in 0 until n) {
            tri(center, valley[(i + n - 1) % n], tip[i], 0xFFFFCB2E.toInt())
            tri(center, tip[i], valley[i], 0xFFE8A00F.toInt())
        }

        var minR = radii[0]
        for (r in radii) {
            if (r < minR) minR = r
        }
        val rc = minOf(maxR * 0.28, minR * 0.5)
        for (i in 0 until n) {
            val a = Math.toRadians(ANGLES[i])
            val t = pt(a, rc)
            val v1 = pt(a - pi5, VALLEY * rc)
            val v2 = pt(a + pi5, VALLEY * rc)
            tri(center, v1, t, 0xFFFFE88A.toInt())
            tri(center, t, v2, 0xFFF7C948.toInt())
        }

        val line = Paint(Paint.ANTI_ALIAS_FLAG)
        line.style = Paint.Style.STROKE
        line.strokeWidth = dotR * 1.1f
        line.strokeJoin = Paint.Join.ROUND
        line.color = 0xBF8A5A00.toInt()
        canvas.drawPath(outline, line)

        val dot = Paint(Paint.ANTI_ALIAS_FLAG)
        dot.style = Paint.Style.FILL
        dot.color = 0xD96B5A2B.toInt()
        for (i in 0 until n) {
            for (l in 1..5) {
                val r = l / 5.0 * maxR
                if (r > rc * 1.3 && r < radii[i] - 3.0 * dotR) {
                    val p = pt(Math.toRadians(ANGLES[i]), r)
                    canvas.drawCircle(p[0], p[1], dotR, dot)
                }
            }
        }
    }

    /** Etiqueta amarela de um atributo: ícone, nome, número do rank e "Título pontos/próximo". */
    private fun drawBadge(
        ctx: Context, canvas: Canvas, k: String, rank: Int, sub: String,
        cx0: Float, cy0: Float, u: Float, maxW: Float, w: Int, h: Int
    ) {
        val name = Store.LABEL.getValue(k).uppercase(Locale.ROOT)
        val face = Typeface.create("sans-serif-condensed", Typeface.BOLD)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        namePaint.typeface = face
        namePaint.color = 0xFF0D0D0D.toInt()
        val rankPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        rankPaint.typeface = face
        rankPaint.color = 0xFFFFC800.toInt()
        rankPaint.textAlign = Paint.Align.CENTER
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        subPaint.typeface = face
        subPaint.color = 0xE60D0D0D.toInt()
        subPaint.textAlign = Paint.Align.CENTER

        // Encolhe a etiqueta se não couber na área dela
        var scale = 1f
        var bw = 0f
        var rowW = 0f
        var rankW = 0f
        var iconW = 0f
        while (true) {
            val s = u * scale
            namePaint.textSize = 17f * s
            rankPaint.textSize = 15f * s
            subPaint.textSize = 12f * s
            iconW = 28f * s
            rankW = rankPaint.measureText(rank.toString()) + 10f * s
            rowW = iconW + 6f * s + namePaint.measureText(name) + 6f * s + rankW
            bw = maxOf(rowW, subPaint.measureText(sub)) + 22f * s
            if (bw <= maxW || scale <= 0.55f) break
            scale -= 0.05f
        }
        val s = u * scale
        val padT = 6f * s
        val rowH = 20f * s
        val subH = 12f * s
        val bh = padT + rowH + 3f * s + subH + padT

        val cx = maxOf(bw / 2f + 2f, minOf(w - bw / 2f - 8f * u, cx0))
        val cy = maxOf(bh / 2f + 2f, minOf(h - bh / 2f - 8f * u, cy0))
        val left = cx - bw / 2f
        val top = cy - bh / 2f
        val right = left + bw
        val bottom = top + bh

        fun quad(dx: Float, dy: Float): Path {
            val p = Path()
            p.moveTo(left + 0.04f * bw + dx, top + dy)
            p.lineTo(right + dx, top + 0.03f * bh + dy)
            p.lineTo(left + 0.96f * bw + dx, top + 0.97f * bh + dy)
            p.lineTo(left + dx, bottom + dy)
            p.close()
            return p
        }

        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        fill.style = Paint.Style.FILL
        fill.color = 0xFFD91616.toInt()
        canvas.drawPath(quad(6f * s, 6f * s), fill)
        fill.color = 0xFF0D0D0D.toInt()
        canvas.drawPath(quad(4f * s, 4f * s), fill)
        fill.color = 0xFFFFC800.toInt()
        canvas.drawPath(quad(0f, 0f), fill)

        // Linha de cima: ícone + nome + caixinha do rank
        val rowCy = top + padT + rowH / 2f
        var x = cx - rowW / 2f

        val iconRect = RectF(x, rowCy - rowH / 2f, x + iconW, rowCy + rowH / 2f)
        fill.color = 0xFF0D0D0D.toInt()
        canvas.drawRoundRect(iconRect, 3f * s, 3f * s, fill)
        val resId = Res.drawable(ctx, "p5_icon_" + k)
        val bm = if (resId != 0) BitmapFactory.decodeResource(ctx.resources, resId) else null
        if (bm != null) {
            val ratio = bm.width.toFloat() / bm.height.toFloat()
            var dw = iconW - 2f * s
            var dh = dw / ratio
            if (dh > rowH - 2f * s) {
                dh = rowH - 2f * s
                dw = dh * ratio
            }
            val l = x + (iconW - dw) / 2f
            val t = rowCy - dh / 2f
            canvas.drawBitmap(bm, null, RectF(l, t, l + dw, t + dh), null)
        }
        x += iconW + 6f * s

        val nfm = namePaint.fontMetrics
        canvas.drawText(name, x, rowCy - (nfm.ascent + nfm.descent) / 2f, namePaint)
        x += namePaint.measureText(name) + 6f * s

        val rankRect = RectF(x, rowCy - 9f * s, x + rankW, rowCy + 9f * s)
        fill.color = 0xFF0D0D0D.toInt()
        canvas.drawRect(rankRect, fill)
        val rfm = rankPaint.fontMetrics
        canvas.drawText(rank.toString(), x + rankW / 2f, rowCy - (rfm.ascent + rfm.descent) / 2f, rankPaint)

        // Linha de baixo: "Oblivious 0/34"
        val subCy = top + padT + rowH + 3f * s + subH / 2f
        val sfm = subPaint.fontMetrics
        canvas.drawText(sub.uppercase(Locale.ROOT), cx, subCy - (sfm.ascent + sfm.descent) / 2f, subPaint)
    }

    fun render(ctx: Context, state: JSONObject, w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val cx = w * 0.5f
        val cy = h * 0.55f
        val maxR = minOf(w * 0.38, h * 0.40)
        val u = w / 440f

        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG)
        stroke.style = Paint.Style.STROKE

        // Anéis de rank (5 = mais externo)
        for (r in 5 downTo 1) {
            val rad = r / 5.0 * maxR
            val path = starPath(cx, cy, doubleArrayOf(rad, rad, rad, rad, rad))
            fill.style = Paint.Style.FILL
            fill.color = if (r % 2 == 1) 0xFF232323.toInt() else 0xFF141414.toInt()
            canvas.drawPath(path, fill)
            stroke.strokeWidth = (if (r == 5) 2f else 1.5f) * u
            stroke.color = if (r == 5) 0xFF666666.toInt() else 0xFF3E3E3E.toInt()
            canvas.drawPath(path, stroke)
        }

        // Estrela dourada do jogador
        val radii = DoubleArray(5)
        val ranks = IntArray(5)
        for (i in 0 until 5) {
            val k = Store.ORDER[i]
            val pts = Store.points(state, k)
            radii[i] = Store.visualLevel(k, pts) / 5.0 * maxR
            ranks[i] = Store.rank(k, pts)
        }
        drawUserStar(canvas, cx, cy, radii, maxR, maxOf(1.6f * u, 1.5f))

        // Etiquetas em volta da estrela
        for (i in 0 until 5) {
            val k = Store.ORDER[i]
            val pts = Store.points(state, k)
            drawBadge(
                ctx, canvas, k, ranks[i], Store.subtitle(k, pts),
                (w * CELL_X[i]).toFloat(), (h * CELL_Y[i]).toFloat(), u,
                (w * CELL_W[i]).toFloat() - 8f * u, w, h
            )
        }
        return bmp
    }
}
