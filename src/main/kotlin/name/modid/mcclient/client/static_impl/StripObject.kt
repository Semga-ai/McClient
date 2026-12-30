package name.modid.mcclient.client.static_impl

import icyllis.modernui.ModernUI
import icyllis.modernui.animation.LayoutTransition
import icyllis.modernui.animation.TimeInterpolator
import icyllis.modernui.core.Core
import icyllis.modernui.mc.UIManager
import icyllis.modernui.view.Gravity
import icyllis.modernui.view.View
import icyllis.modernui.view.ViewGroup
import icyllis.modernui.view.WindowManager
import icyllis.modernui.widget.LinearLayout
import name.modid.mcclient.client.McClient
import name.modid.mcclient.client.network.SetStripPayload
import name.modid.mcclient.client.network.StripPayload
import name.modid.mcclient.client.static_impl.StartUIObject.stripScreenLayoutId
import name.modid.mcclient.client.visual_primitives.StripScreen

object StripObject {
    fun init(context: ModernUI) {
        //
        //  Strip screen layout
        //
        val stripLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            id = View.generateViewId()
        }

        stripLayout.layoutTransition = LayoutTransition().apply {
            setDuration(300L)
            enableTransitionType(LayoutTransition.CHANGE_DISAPPEARING)
            enableTransitionType(LayoutTransition.CHANGE_APPEARING)
            setInterpolator(LayoutTransition.CHANGE_DISAPPEARING, TimeInterpolator.LINEAR)
        }


        UIManager.getInstance().decorView.addView(stripLayout, WindowManager.LayoutParams(
        ).apply {
            width = ViewGroup.LayoutParams.WRAP_CONTENT
            height = ViewGroup.LayoutParams.WRAP_CONTENT
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
            verticalMargin = 0.1f
            horizontalMargin = 0.12f
        })



        stripScreenLayoutId = stripLayout.id
    }








    fun onReceivedStrip(payload: StripPayload, plugin: McClient, context: ModernUI) {
        if (plugin.stripList.containsKey(payload.id) && payload.isRemove && payload.id != 0) {
            val q = plugin.stripList[payload.id]

            Core.executeOnUiThread {
                stripScreenLayoutId?.run {
                    UIManager.getInstance().decorView.findViewById<LinearLayout>(stripScreenLayoutId ?: return@run)
                        ?.removeView(q ?: return@executeOnUiThread)
                }
            }


            plugin.stripList.remove(payload.id)
            return
        }


        if (!plugin.stripList.containsKey(payload.id)) {
            val q = StripScreen(context, payload.color, payload.isReverse)
            stripScreenLayoutId?.run {
                UIManager.getInstance().decorView.findViewById<LinearLayout>(stripScreenLayoutId ?: return@run)
                    ?.addView(q)
            }

            plugin.stripList[payload.id] = q
            return
        }

        if (payload.isRemove && payload.id == 0) {
            plugin.stripList.forEach {
                Core.executeOnUiThread {
                    stripScreenLayoutId?.run {
                        UIManager.getInstance().decorView.findViewById<LinearLayout>(stripScreenLayoutId ?: return@run)
                            ?.removeView(it.value)
                    }
                }
            }

            plugin.stripList.clear()
        }
    }



    fun onSetStrip(payload: SetStripPayload, plugin: McClient, context: ModernUI) {
        if (plugin.stripList.containsKey(payload.id)) {
            val q = plugin.stripList[payload.id]

            Core.executeOnUiThread {
                q?.setProgress(payload.value, true)
            }
        }
    }
}