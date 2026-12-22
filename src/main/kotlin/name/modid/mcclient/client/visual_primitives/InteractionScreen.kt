package name.modid.mcclient.client.visual_primitives

import icyllis.arc3d.core.Color
import icyllis.modernui.core.Context
import icyllis.modernui.graphics.drawable.ShapeDrawable
import icyllis.modernui.text.TextUtils
import icyllis.modernui.util.ColorStateList
import icyllis.modernui.view.Gravity
import icyllis.modernui.widget.LinearLayout
import icyllis.modernui.widget.TextView
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.minecraft.client.KeyMapping

class InteractionScreen(
                        context: Context,
                        name: String,
                        val serverId: Int,
                        key: KeyMapping
) : LinearLayout(context) {
    init {
        this.apply {
            background = ShapeDrawable().apply {
                alpha = 0.63f
                shape = ShapeDrawable.RECTANGLE
                color = ColorStateList.valueOf(Color.BLACK)
                cornerRadius = dp(15f).toFloat()
            }
            setPadding(0,LayoutParams.WRAP_CONTENT / 5,0,0)
            orientation = VERTICAL
            layoutParams = LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            )
        }


        var params = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.START or Gravity.TOP
            setMargins(dp(10f), dp(5f), dp(10f), dp(5f))
        }



        val foo = TextView(context)

        foo.apply {
            text = name + "   |   " + KeyMappingHelper.getBoundKeyOf(key).displayName.string
            textSize = sp(14f).toFloat()
            setTextColor(Color.WHITE)
            ellipsize = TextUtils.TruncateAt.END
            setSingleLine(true)
            gravity = Gravity.START
            generateViewId()
        }

        this.addView(foo, params)
    }
}