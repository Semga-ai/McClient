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
import name.modid.mcclient.client.network.InteractPayload
import name.modid.mcclient.client.static_impl.StartUIObject.interactionScreenLayoutId
import name.modid.mcclient.client.visual_primitives.InteractionScreen
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.minecraft.client.Minecraft

object InteractionObject {
    fun init(context: ModernUI) {
        //
        //  Interaction screen layout
        //
        val interactionLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            id = View.generateViewId()
            setPadding(0,ViewGroup.LayoutParams.WRAP_CONTENT / 5,0,0)
        }

        interactionLayout.layoutTransition = LayoutTransition().apply {
            setDuration(600L)
            enableTransitionType(LayoutTransition.CHANGE_DISAPPEARING)
            enableTransitionType(LayoutTransition.CHANGE_APPEARING)
            setInterpolator(LayoutTransition.CHANGE_DISAPPEARING, TimeInterpolator.LINEAR)
        }


        UIManager.getInstance().decorView.addView(interactionLayout, WindowManager.LayoutParams(
        ).apply {
            width = ViewGroup.LayoutParams.WRAP_CONTENT
            height = ViewGroup.LayoutParams.WRAP_CONTENT
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
            verticalMargin = 0.25f
        })



        interactionScreenLayoutId = interactionLayout.id
    }









    fun onDisconnect(plugin: McClient) {
        interactionScreenLayoutId?.run {
            val foo = UIManager.getInstance().decorView.findViewById<LinearLayout>(interactionScreenLayoutId!!)
            foo.removeAllViews()

            Minecraft.getInstance().execute {
                plugin.currentInteraction = null
            }
        }
    }




    fun onInteractionReceived(payload: InteractPayload, plugin: McClient, context: ModernUI) {
        interactionScreenLayoutId?.run {
            val foo = UIManager.getInstance().decorView.findViewById<LinearLayout>(interactionScreenLayoutId!!) ?: return

            if (!payload.isRemove) {
                foo.removeAllViews()

                val screen = InteractionScreen(
                    context,
                    payload.nameSpace,
                    KeyMappingHelper.getBoundKeyOf(plugin.CallInteraction).displayName.string
                )

                Minecraft.getInstance().execute {
                    plugin.currentInteraction = payload.id
                }


                foo.addView(
                    screen
                )
            } else {
                if (payload.id == 0) {
                    foo.removeAllViews()

                    Minecraft.getInstance().execute {
                        plugin.currentInteraction = null
                    }
                } else {
                    Minecraft.getInstance().execute {
                        if (plugin.currentInteraction == payload.id) {
                            Core.executeOnUiThread {
                                foo.removeAllViews()
                            }

                            plugin.currentInteraction = null
                        }
                    }
                }
            }
        }
    }
}