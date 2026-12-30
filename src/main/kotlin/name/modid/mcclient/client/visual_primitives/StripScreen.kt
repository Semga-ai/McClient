package name.modid.mcclient.client.visual_primitives

import icyllis.modernui.R.attr.progressBarStyleHorizontal
import icyllis.modernui.core.Context
import icyllis.modernui.graphics.drawable.ClipDrawable
import icyllis.modernui.graphics.drawable.ShapeDrawable
import icyllis.modernui.util.ColorStateList
import icyllis.modernui.view.Gravity
import icyllis.modernui.widget.ProgressBar

class StripScreen constructor(
    context: Context,
    clr: Int,
    isReverse: Boolean
) : ProgressBar(context, null, progressBarStyleHorizontal) {
    init {
        val shape = ClipDrawable(
            ShapeDrawable().apply {
                alpha = 1f
                shape = ShapeDrawable.RECTANGLE
                color = ColorStateList.valueOf(clr)
                cornerRadius = dp(30f).toFloat()
            },
            Gravity.START, ClipDrawable.HORIZONTAL)

        this.apply {
            progressDrawable = shape
            max = 100
            progress = if (isReverse) 0 else 100
            minimumHeight = dp(25f)
            minimumWidth = dp(150f)
        }
    }
}