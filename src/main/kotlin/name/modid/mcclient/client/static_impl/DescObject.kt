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
import name.modid.mcclient.client.network.DescPayload
import name.modid.mcclient.client.static_impl.StartUIObject.descriptionScreenLayoutId
import name.modid.mcclient.client.static_impl.StartUIObject.interactionScreenLayoutId
import name.modid.mcclient.client.visual_primitives.DescriptionScreen
import net.minecraft.client.Minecraft

object DescObject {
    fun init(context: ModernUI) {
        //
        //  Desc screen layout
        //


        val descLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            id = View.generateViewId()
        }


        descLayout.layoutTransition = LayoutTransition().apply {
            setDuration(300L)
            enableTransitionType(LayoutTransition.CHANGE_DISAPPEARING)
            enableTransitionType(LayoutTransition.CHANGE_APPEARING)
            setInterpolator(LayoutTransition.CHANGE_DISAPPEARING, TimeInterpolator.LINEAR)
        }


        UIManager.getInstance().decorView.addView(descLayout, WindowManager.LayoutParams(
        ).apply {
            width = ViewGroup.LayoutParams.WRAP_CONTENT
            height = ViewGroup.LayoutParams.WRAP_CONTENT
            gravity = Gravity.CENTER
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        })


        descriptionScreenLayoutId = descLayout.id
    }


    fun onDisconnect(plugin: McClient) {
        descriptionScreenLayoutId?.run {
            val foo = UIManager.getInstance().decorView.findViewById<LinearLayout>(descriptionScreenLayoutId!!)
            foo.removeAllViews()

            Minecraft.getInstance().execute {
                plugin.currentDesc = null
            }
        }
    }




    fun onReceivedDesc(payload: DescPayload, plugin: McClient, context: ModernUI) {
        descriptionScreenLayoutId?.run {
            val foo = UIManager.getInstance().decorView.findViewById<LinearLayout>(descriptionScreenLayoutId!!) ?: return


            if (!payload.isRemove) {
                foo.removeAllViews()

                foo.addView(
                    DescriptionScreen(
                        context,
                        payload.name,
                        payload.description
                    ),
                )

                Minecraft.getInstance().execute {
                    plugin.currentDesc = payload.id
                }
            } else {
                if (payload.id == 0) {
                    foo.removeAllViews()

                    Minecraft.getInstance().execute {
                        plugin.currentDesc = null
                    }
                } else {
                    Minecraft.getInstance().execute {
                        if (plugin.currentDesc == payload.id) {
                            Core.executeOnUiThread {
                                foo.removeAllViews()
                            }
                            plugin.currentDesc = null
                        }
                    }
                }
            }

        }
    }
}