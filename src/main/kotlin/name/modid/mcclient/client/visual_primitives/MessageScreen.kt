package name.modid.mcclient.client.visual_primitives

import icyllis.arc3d.core.Color
import icyllis.modernui.core.Context
import icyllis.modernui.graphics.drawable.ShapeDrawable
import icyllis.modernui.text.TextUtils
import icyllis.modernui.util.ColorStateList
import icyllis.modernui.view.Gravity
import icyllis.modernui.view.ViewGroup
import icyllis.modernui.widget.LinearLayout
import icyllis.modernui.widget.TextView

class MessageScreen(minWidth: Float, minHeight: Float, context: Context, name: String, desc: String, nameSize: Float, descSize: Float) : LinearLayout(context) {
    init {
        this.apply {
            minimumWidth = dp(minWidth)
            minimumHeight = dp(minHeight)
            background = ShapeDrawable().apply {
                alpha = 0.63f
                shape = ShapeDrawable.RECTANGLE
                color = ColorStateList.valueOf(Color.BLACK)
                cornerRadius = dp(15f).toFloat()
            }
            orientation = VERTICAL
            layoutParams = LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            )
        }


        val foo = TextView(context)

        foo.apply {
            text = name
            textSize = sp(nameSize).toFloat()
            setTextColor(Color.WHITE)
            maxWidth = dp(minWidth)
            ellipsize = TextUtils.TruncateAt.END
            setSingleLine(true)
            gravity = Gravity.START
            generateViewId()
            setPadding(dp(15f), dp(5f), dp(15f), dp(5f))
        }

        var params = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.START or Gravity.TOP
        }

        this.addView(foo, params)


        val bar = TextView(context)

        bar.apply {
            text = desc
            textSize = sp(descSize).toFloat()
            ellipsize = TextUtils.TruncateAt.END
            gravity = Gravity.START
            setTextColor(Color.GRAY)
            maxWidth = dp(minWidth)
            setPadding(dp(15f), dp(5f), dp(15f), dp(15f))
        }

        this.addView(bar, params)

        postDelayed({
            removeAllViews()
            (parent as? ViewGroup)?.removeView(this)
        }, 10800)
    }
}