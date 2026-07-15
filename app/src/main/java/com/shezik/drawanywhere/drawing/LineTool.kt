package com.shezik.drawanywhere.drawing

import androidx.compose.ui.geometry.Offset
import com.shezik.drawanywhere.model.DrawAction
import com.shezik.drawanywhere.model.Stroke
import com.shezik.drawanywhere.util.distance

/**
 * Straight line — creates a 2-point stroke, replaces second point on move,
 * keeps original start/end points without normalization.
 */
class LineTool(private val ctx: ToolContext) : StrokeTool {

    override fun onStart(point: Offset) {
        ctx.strokes.add(Stroke(
            _points = mutableListOf(point, point),
            color = ctx.penConfig.color,
            width = ctx.penConfig.width,
            alpha = ctx.penConfig.alpha,
            penType = ctx.penConfig.penType,
        ))
    }

    override fun onMove(point: Offset) {
        ctx.strokes.lastOrNull()?.let { it._points[1] = point }
    }

    override fun onFinish() {
        val stroke = ctx.strokes.lastOrNull() ?: return
        val p0 = stroke._points[0]
        val p1 = stroke._points[1]
        val dist = distance(p0, p1)
        if (dist < 4f) {
            ctx.strokes.removeAt(ctx.strokes.lastIndex)
            return
        }
        ctx.pushUndo(DrawAction.AddStroke(stroke))
        ctx.notifyChanged()
    }
}
