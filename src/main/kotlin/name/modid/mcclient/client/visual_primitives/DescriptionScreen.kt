package name.modid.mcclient.client.visual_primitives

import icyllis.arc3d.core.Color
import icyllis.modernui.core.Context
import icyllis.modernui.graphics.drawable.ShapeDrawable
import icyllis.modernui.markflow.Markflow
import icyllis.modernui.text.TextUtils
import icyllis.modernui.util.ColorStateList
import icyllis.modernui.view.Gravity
import icyllis.modernui.widget.LinearLayout
import icyllis.modernui.widget.ScrollView
import icyllis.modernui.widget.TextView

class DescriptionScreen(
    context: Context,
    name: String,
    desc: String,
) : LinearLayout(context) {
    init {
        this.apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(dp(17f), 0, 0, 0)
            }
        }


        var params = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.START or Gravity.TOP
            setMargins(dp(10f), dp(10f), dp(10f), dp(10f))
        }


        val foo = TextView(context)

        foo.apply {
            textSize = sp(30f).toFloat()
            setTextColor(Color.WHITE)
            ellipsize = TextUtils.TruncateAt.END
            setSingleLine(true)
            gravity = Gravity.CENTER
            minWidth = dp(1100f)
            minHeight = dp(70f)
        }

        Markflow.builder(context).build().setMarkdown(foo, name)

        val bar = LinearLayout(context)

        this.addView(bar.apply {
            orientation = VERTICAL
            background = ShapeDrawable().apply {
                alpha = 0.8f
                shape = ShapeDrawable.RECTANGLE
                color = ColorStateList.valueOf(Color.BLACK)
                cornerRadius = dp(9f).toFloat()
            }
            minimumHeight = dp(70f)
            minimumWidth = dp(1200f)
        }, params)


        bar.addView(foo, params)

        this.addView(ScrollView(context).apply {
            orientation = VERTICAL
            background = ShapeDrawable().apply {
                alpha = 0.8f
                shape = ShapeDrawable.RECTANGLE
                color = ColorStateList.valueOf(Color.BLACK)
                cornerRadius = dp(9f).toFloat()
            }
            minimumHeight = dp(700f)
            minimumWidth = dp(1200f)

            val qq = TextView(context).apply {
                maxWidth = dp(1100f)
                textSize = sp(20f).toFloat()
                setTextColor(Color.WHITE)
                alpha = 0.7f
                ellipsize = TextUtils.TruncateAt.END
                gravity = Gravity.START
            }

            Markflow.builder(context).build().setMarkdown(qq, desc)

            addView(qq, params)
        }, params)
    }
}