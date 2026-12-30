package name.modid.mcclient.client.visual_primitives

import icyllis.arc3d.core.Color
import icyllis.modernui.R.attr.progressBarStyleHorizontal
import icyllis.modernui.animation.ValueAnimator
import icyllis.modernui.core.Context
import icyllis.modernui.graphics.drawable.ClipDrawable
import icyllis.modernui.graphics.drawable.ShapeDrawable
import icyllis.modernui.text.TextUtils
import icyllis.modernui.util.ColorStateList
import icyllis.modernui.view.Gravity
import icyllis.modernui.view.ViewGroup
import icyllis.modernui.widget.LinearLayout
import icyllis.modernui.widget.TextView
import icyllis.modernui.widget.ProgressBar
import name.modid.mcclient.client.network.ClientResponsePayload
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.Minecraft

class MessageScreen(minWidth: Float,
                    minHeight: Float,
                    context: Context,
                    name: String,
                    desc: String,
                    nameSize: Float,
                    descSize: Float,
                    is_has_response: Boolean,
                    val serverId: Int,
                    interactiveMessageList: MutableList<MessageScreen>
) : LinearLayout(context) {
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





        var params = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.START or Gravity.TOP
            setMargins(dp(15f), dp(5f), dp(15f), dp(10f))
        }

        if (name.isNotEmpty()) {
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
            }

            this.addView(foo, params)
        }


        if (desc.isNotEmpty()) {
            val bar = TextView(context)

            bar.apply {
                text = desc
                textSize = sp(descSize).toFloat()
                ellipsize = TextUtils.TruncateAt.END
                gravity = Gravity.START
                setTextColor(Color.GRAY)
                maxWidth = dp(minWidth)
            }

            this.addView(bar, params)
        }


        if (is_has_response) {
            val shape = ClipDrawable(
                ShapeDrawable().apply {
                    alpha = 0.8f
                    shape = ShapeDrawable.RECTANGLE
                    color = ColorStateList.valueOf(Color.GREEN)
                    cornerRadius = dp(30f).toFloat()
                },
                Gravity.START, ClipDrawable.HORIZONTAL)
            val quux = ProgressBar(context, null, progressBarStyleHorizontal)
            quux.apply {
                progressDrawable = shape
                max = 9990
                progress = 5000
            }


            ValueAnimator.ofArgb(0xCC00FF10.toInt(), 0xCCFF0000.toInt()).apply {
                duration = 9990
                addUpdateListener {
                    quux.progressTintList = ColorStateList.valueOf(it.animatedValue as Int)
                }
            }.start()

            ValueAnimator.ofInt(9990, 0).apply {
                duration = 9990
                addUpdateListener {
                    quux.setProgress(it.animatedValue as Int)
                }
            }.start()


            this.addView(quux, LayoutParams((minWidth / 1.2f).toInt(), dp(5f)).apply {
                gravity = Gravity.CENTER_HORIZONTAL or Gravity.CENTER_VERTICAL
                setMargins(dp(0f), dp(10f), dp(0f), dp(10f))
            })
        }

        postDelayed({
            if (is_has_response) {
                ClientPlayNetworking.send(ClientResponsePayload(this.serverId, 0, 1, 0, 0))
                Minecraft.getInstance().execute {
                    interactiveMessageList.remove(this)
                }
            }
            removeAllViews()
            (parent as? ViewGroup)?.removeView(this)
        }, 10000)
    }
}