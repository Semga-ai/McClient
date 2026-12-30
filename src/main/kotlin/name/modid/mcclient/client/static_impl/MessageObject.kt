package name.modid.mcclient.client.static_impl

import icyllis.modernui.ModernUI
import icyllis.modernui.animation.LayoutTransition
import icyllis.modernui.animation.TimeInterpolator
import icyllis.modernui.graphics.drawable.ShapeDrawable
import icyllis.modernui.mc.UIManager
import icyllis.modernui.view.Gravity
import icyllis.modernui.view.View
import icyllis.modernui.view.ViewGroup
import icyllis.modernui.view.WindowManager
import icyllis.modernui.widget.LinearLayout
import name.modid.mcclient.client.McClient
import name.modid.mcclient.client.network.ShowMessagePayload
import name.modid.mcclient.client.static_impl.StartUIObject.messageInterLayoutId
import name.modid.mcclient.client.static_impl.StartUIObject.messageScreenLayoutId
import name.modid.mcclient.client.static_impl.StartUIObject.primaryMessageLayoutId
import name.modid.mcclient.client.visual_primitives.MessageScreen
import net.minecraft.client.Minecraft

object MessageObject {
    fun init(context: ModernUI) {
        //
        //  Primary layout for all MessageScreen primitives
        //
        var params = WindowManager.LayoutParams(
        ).apply {
            width = ViewGroup.LayoutParams.WRAP_CONTENT
            height = ViewGroup.LayoutParams.WRAP_CONTENT
            gravity = Gravity.CENTER_VERTICAL or Gravity.CENTER_HORIZONTAL or Gravity.RIGHT or Gravity.BOTTOM
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        }

        val primaryLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.RIGHT or Gravity.BOTTOM
            id = View.generateViewId()
            dividerDrawable = ShapeDrawable().apply {
                setSize(0, dp(8f))
            }
            showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
        }

        primaryLayout.layoutTransition = LayoutTransition().apply {
            setDuration(600L)
            enableTransitionType(LayoutTransition.CHANGE_DISAPPEARING)
            enableTransitionType(LayoutTransition.CHANGE_APPEARING)
            setInterpolator(LayoutTransition.CHANGE_DISAPPEARING, TimeInterpolator.LINEAR)
        }


        UIManager.getInstance().decorView.addView(primaryLayout, params)

        primaryMessageLayoutId = primaryLayout.id








        //
        //  Interaction message screen layout
        //
        val messageInterLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            id = View.generateViewId()
            dividerDrawable = ShapeDrawable().apply {
                setSize(0, dp(8f))
            }
            showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
            setPadding(0,0,dp(10f),dp(10f))
        }

        messageInterLayout.layoutTransition = LayoutTransition().apply {
            setDuration(600L)
            enableTransitionType(LayoutTransition.CHANGE_DISAPPEARING)
            enableTransitionType(LayoutTransition.CHANGE_APPEARING)
            setInterpolator(LayoutTransition.CHANGE_DISAPPEARING, TimeInterpolator.LINEAR)
        }


        primaryLayout.addView(messageInterLayout)
        messageInterLayoutId = messageInterLayout.id






        //
        //  Message screen layout
        //
        val messageLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            id = View.generateViewId()
            dividerDrawable = ShapeDrawable().apply {
                setSize(0, dp(8f))
            }
            showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
            setPadding(0,0,dp(10f),dp(10f))
        }

        messageLayout.layoutTransition = LayoutTransition().apply {
            setDuration(600L)
            enableTransitionType(LayoutTransition.CHANGE_DISAPPEARING)
            enableTransitionType(LayoutTransition.CHANGE_APPEARING)
            setInterpolator(LayoutTransition.CHANGE_DISAPPEARING, TimeInterpolator.LINEAR)
        }


        primaryLayout.addView(messageLayout)



        messageScreenLayoutId = messageLayout.id

    }





    fun onReceivedMessage(payload: ShowMessagePayload, plugin: McClient, context: ModernUI) {
        primaryMessageLayoutId?.run {
            if (payload.is_has_response) {
                messageInterLayoutId?.run {
                    val message = MessageScreen(
                        payload.maxWidth,
                        payload.minHeight,
                        context,
                        payload.name,
                        payload.description,
                        payload.name_size,
                        payload.description_size,
                        payload.is_has_response,
                        payload.id,
                        plugin.interactiveMessageList
                    )

                    UIManager.getInstance().decorView.findViewById<LinearLayout>(primaryMessageLayoutId!!)
                        ?.findViewById<LinearLayout>(messageInterLayoutId!!)?.addView(
                            message
                        )



                    Minecraft.getInstance().execute {
                        plugin.interactiveMessageList.add(message)
                    }
                }
            }
            messageScreenLayoutId?.run {
                val screen = MessageScreen(
                    payload.maxWidth,
                    payload.minHeight,
                    context,
                    payload.name,
                    payload.description,
                    payload.name_size,
                    payload.description_size,
                    payload.is_has_response,
                    payload.id,
                    plugin.interactiveMessageList
                )

                UIManager.getInstance().decorView.findViewById<LinearLayout>(primaryMessageLayoutId!!)?.findViewById<LinearLayout>(messageScreenLayoutId!!)?.addView(
                    screen
                )
            }
        }
    }
}