package name.modid.mcclient.client

import icyllis.modernui.ModernUI
import icyllis.modernui.animation.LayoutTransition
import icyllis.modernui.animation.TimeInterpolator
import icyllis.modernui.core.Core
import icyllis.modernui.graphics.drawable.ShapeDrawable
import icyllis.modernui.mc.UIManager
import icyllis.modernui.view.Gravity
import icyllis.modernui.view.View
import icyllis.modernui.view.ViewGroup
import icyllis.modernui.view.WindowManager
import icyllis.modernui.widget.LinearLayout
import name.modid.mcclient.client.network.ClientHelloPayload
import name.modid.mcclient.client.network.InteractPayload
import name.modid.mcclient.client.network.ShowMessagePayload
import name.modid.mcclient.client.visual_primitives.MessageScreen
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.minecraft.resources.Identifier
import org.apache.logging.log4j.Level
import org.apache.logging.log4j.LogManager

//
//  Namespace: reliquary
//
//  Interact payload
//      Path: interact_payload
//
//  Message payload
//      Path: message_payload
//
//  Client hello payload
//      Path: client_hello_payload
//
//  Dialog payload
//      Path: dialog_payload
//

class McClient : ClientModInitializer {
    private var isInit = false



    private var messageScreenLayoutId: Int? = null
    private var messageInterLayoutId: Int? = null
    private var primaryMessageLayoutId: Int? = null

    private var interactionScreenLayoutId: Int? = null
    private var dialogsScreenLayoutId: Int? = null


    //
    //  Local version of the mod.
    //  You can change it for version control system on the server side backend
    //
    private var version = 109



    private fun init() {
        val context = ModernUI.getInstance() ?: return

        Core.executeOnUiThread {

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
                setDuration(500L)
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
//                gravity = Gravity.RIGHT or Gravity.BOTTOM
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
//                gravity = Gravity.RIGHT or Gravity.BOTTOM
                id = View.generateViewId()
                dividerDrawable = ShapeDrawable().apply {
                    setSize(0, dp(8f))
                }
                showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
                setPadding(0,0,dp(10f),dp(10f))
            }

            messageLayout.layoutTransition = LayoutTransition().apply {
                setDuration(500L)
                enableTransitionType(LayoutTransition.CHANGE_DISAPPEARING)
                enableTransitionType(LayoutTransition.CHANGE_APPEARING)
                setInterpolator(LayoutTransition.CHANGE_DISAPPEARING, TimeInterpolator.LINEAR)
            }


            primaryLayout.addView(messageLayout)



            messageScreenLayoutId = messageLayout.id


            isInit = true

        }
    }







    override fun onInitializeClient() {
        PayloadTypeRegistry.clientboundPlay().register(ShowMessagePayload.TYPE, ShowMessagePayload.CODEC)
        PayloadTypeRegistry.clientboundPlay().register(InteractPayload.TYPE, InteractPayload.CODEC)

        PayloadTypeRegistry.serverboundPlay().register(ClientHelloPayload.TYPE, ClientHelloPayload.CODEC)



        //
        //  Client hello packet sent
        //
        ClientPlayConnectionEvents.JOIN.register { _, _, _ ->
            ClientPlayNetworking.send(ClientHelloPayload(version))
        }




        //
        //  Show message payload logic
        //
        ClientPlayNetworking.registerGlobalReceiver(ShowMessagePayload.TYPE) { payload, _ ->
            val context = ModernUI.getInstance() ?: return@registerGlobalReceiver

            if (!isInit) {
                init()
            }

            Core.executeOnUiThread {
                primaryMessageLayoutId?.run {
                    if (payload.is_has_response) {
                        messageInterLayoutId?.run {
                            UIManager.getInstance().decorView.findViewById<LinearLayout>(primaryMessageLayoutId!!)
                                ?.findViewById<LinearLayout>(messageInterLayoutId!!)?.addView(
                                MessageScreen(
                                    payload.maxWidth,
                                    payload.minHeight,
                                    context,
                                    payload.name,
                                    payload.description,
                                    payload.name_size,
                                    payload.description_size,
                                    payload.is_has_response
                                )
                            )
                        }
                        LogManager.getLogger("McClient").log(Level.ERROR, "Message payload has been received, but interactive message screen layout does not initial!")
                        return@executeOnUiThread
                    }
                    messageScreenLayoutId?.run {
                        UIManager.getInstance().decorView.findViewById<LinearLayout>(primaryMessageLayoutId!!)?.findViewById<LinearLayout>(messageScreenLayoutId!!)?.addView(
                            MessageScreen(
                                payload.maxWidth,
                                payload.minHeight,
                                context,
                                payload.name,
                                payload.description,
                                payload.name_size,
                                payload.description_size,
                                payload.is_has_response
                            )
                        )
                        LogManager.getLogger("McClient").log(Level.ERROR, "Message payload has been received, but message screen layout does not initial!")
                        return@executeOnUiThread
                    }
                }
            }
            LogManager.getLogger("McClient").log(Level.ERROR, "Message payload has been received, but primary screen layout does not initial!")
        }


        //
        //  Interaction payload logic
        //
        ClientPlayNetworking.registerGlobalReceiver(InteractPayload.TYPE) { payload, _ ->
        }









        //
        //  HUD loop initial
        //
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.CROSSHAIR,
            Identifier.fromNamespaceAndPath("reliquary", "main_hud")
        ) { graphics, deltaTracker ->
            val delta = deltaTracker.getGameTimeDeltaPartialTick(true)

            UIManager.getInstance().render(graphics, -1, -1, delta)
        }
    }
}
