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

            val messageLayout = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.RIGHT or Gravity.BOTTOM
                id = View.generateViewId()
                dividerDrawable = ShapeDrawable().apply {
                    setSize(0, dp(8f))
                }
                showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
            }

            messageLayout.layoutTransition = LayoutTransition().apply {
                setDuration(400L)
                enableTransitionType(LayoutTransition.CHANGE_DISAPPEARING)
                enableTransitionType(LayoutTransition.CHANGE_APPEARING)
                setInterpolator(LayoutTransition.CHANGE_DISAPPEARING, TimeInterpolator.BOUNCE)
            }



            messageScreenLayoutId = messageLayout.id
            isInit = true



            UIManager.getInstance().decorView.addView(messageLayout, params)
        }
    }







    override fun onInitializeClient() {

        //
        //  Packet payload registry
        //
        PayloadTypeRegistry.clientboundPlay().register(ShowMessagePayload.TYPE, ShowMessagePayload.CODEC)
        PayloadTypeRegistry.clientboundPlay().register(InteractPayload.TYPE, InteractPayload.CODEC)

        PayloadTypeRegistry.serverboundPlay().register(ClientHelloPayload.TYPE, ClientHelloPayload.CODEC)



        //
        //  Client hello packet send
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

                //
                //  Add message primitive to layout
                //
                messageScreenLayoutId?.run {
                    UIManager.getInstance().decorView.findViewById<LinearLayout>(messageScreenLayoutId!!)?.addView(
                        MessageScreen(
                            payload.maxWidth,
                            payload.minHeight,
                            context,
                            payload.name,
                            payload.description,
                            payload.name_size,
                            payload.description_size
                        )
                    )
                    return@executeOnUiThread
                }

                LogManager.getLogger().log(Level.ERROR, "Show message payload has been received, but primary screen layout does not initial!")

            }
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
