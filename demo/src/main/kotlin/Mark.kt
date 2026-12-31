package io.github.ilyasyuskaev.repeat.demo

import android.graphics.*
import android.graphics.drawable.Drawable

/** Small, resolution-independent line drawings on a 24-unit grid. */
internal class Mark(val key: String, tint: Int, size: Int) : Drawable() {
    init { setBounds(0, 0, size, size) }
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = tint
        style = Paint.Style.STROKE
        strokeWidth = 2f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    override fun draw(canvas: Canvas) = with(canvas) {
        save()
        translate(bounds.left.toFloat(), bounds.top.toFloat())
        scale(bounds.width() / 24f, bounds.height() / 24f)
        fun segment(a: Int, b: Int, c: Int, d: Int) = drawLine(a.toFloat(), b.toFloat(), c.toFloat(), d.toFloat(), pen)
        fun path(vararg pts: Int) {
            for (i in 0 until pts.size - 2 step 2) segment(pts[i], pts[i+1], pts[i+2], pts[i+3])
        }
        when (key) {
            "Search" -> { drawCircle(10f, 10f, 8f, pen); segment(16,16,22,22) }
            "Filter" -> { segment(3,6,21,6); segment(6,12,18,12); segment(10,18,14,18) }
            "Settings" -> {
                for (i in 0..2) {
                    val y = 5 + 7 * i
                    val x = if (i == 1) 8 else 15
                    segment(2,y,x-4,y); segment(x,y,22,y); segment(x,y-2,x,y+2)
                }
            }
            "Home" -> { path(2,11,12,3,22,11); path(5,10,5,21,10,21,10,15,14,15,14,21,19,21,19,10) }
            "Shopping" -> { drawRect(4f,8f,20f,21f,pen); path(8,10,8,5,10,3,14,3,16,5,16,10) }
            "Work" -> { drawRoundRect(2f,7f,22f,21f,2f,2f,pen); path(8,7,8,3,16,3,16,7); segment(2,13,22,13); segment(12,12,12,15) }
            "Health" -> { segment(12,4,12,20); segment(4,12,20,12) }
            "Date" -> {
                drawRoundRect(3f,5f,21f,21f,2f,2f,pen)
                segment(7,3,7,7); segment(17,3,17,7); segment(3,10,21,10)
            }
            "Category" -> { path(3,6,16,6,21,12,16,18,3,18,3,6) }
            "Repeat" -> {
                path(4,10,4,6,20,6); path(17,3,20,6,17,9)
                path(20,14,20,18,4,18); path(7,15,4,18,7,21)
            }
            "Voice" -> {
                drawRoundRect(9f,2f,15f,15f,3f,3f,pen)
                drawArc(5f,5f,19f,19f,0f,180f,false,pen)
                segment(12,19,12,22)
            }
            "Image" -> { drawRect(6f,3f,21f,18f,pen); path(2,7,2,22,17,22); path(8,15,11,12,13,14,16,10,19,15) }
            "Active", "Completed", "Check", "Ring" -> {
                drawCircle(12f,12f,10f,pen)
                if (key == "Active") path(12,6,12,12,16,14)
                if (key == "Completed" || key == "Check") path(8,12,11,15,16,10)
            }
        }
        restore()
    }
    override fun setAlpha(alpha: Int) { pen.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { pen.colorFilter = colorFilter }
    @Deprecated("Required by Drawable")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
