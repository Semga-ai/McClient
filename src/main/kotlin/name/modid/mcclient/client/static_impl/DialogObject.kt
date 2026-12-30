package name.modid.mcclient.client.static_impl

import icyllis.modernui.ModernUI
import icyllis.modernui.animation.LayoutTransition
import icyllis.modernui.animation.TimeInterpolator
import icyllis.modernui.mc.UIManager
import icyllis.modernui.view.Gravity
import icyllis.modernui.view.View
import icyllis.modernui.view.ViewGroup
import icyllis.modernui.view.WindowManager
import icyllis.modernui.widget.LinearLayout
import name.modid.mcclient.client.static_impl.StartUIObject.dialogsScreenLayoutId

object DialogObject {
    fun init(context: ModernUI) {
        //
        //  Dialog screen layout
        //

        val dialogLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            id = View.generateViewId()
        }

        dialogLayout.layoutTransition = LayoutTransition().apply {
            setDuration(600L)
            enableTransitionType(LayoutTransition.CHANGE_DISAPPEARING)
            enableTransitionType(LayoutTransition.CHANGE_APPEARING)
            setInterpolator(LayoutTransition.CHANGE_DISAPPEARING, TimeInterpolator.LINEAR)
        }


        UIManager.getInstance().decorView.addView(dialogLayout, WindowManager.LayoutParams(
        ).apply {
            width = ViewGroup.LayoutParams.WRAP_CONTENT
            height = ViewGroup.LayoutParams.WRAP_CONTENT
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
            verticalMargin = 0.08f
        })

        dialogsScreenLayoutId = dialogLayout.id
    }
}