package name.modid.mcclient.client

import com.mojang.blaze3d.platform.InputConstants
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
import name.modid.mcclient.client.network.ClientResponsePayload
import name.modid.mcclient.client.network.InteractPayload
import name.modid.mcclient.client.network.ShowMessagePayload
import name.modid.mcclient.client.visual_primitives.InteractionScreen
import name.modid.mcclient.client.visual_primitives.MessageScreen
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier
import org.apache.logging.log4j.Level
import org.apache.logging.log4j.LogManager
import kotlin.time.TimeSource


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
//  Client response
//      Path: client_response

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



    private var interactiveCategory = KeyMapping.Category.register(
        Identifier.fromNamespaceAndPath("mcclient", "categoryofinteractive")
    )


    private var acceptInteractiveMessage = KeyMappingHelper.registerKeyMapping(
        KeyMapping(
        "key.accept_interactive_message",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_Z,
        this.interactiveCategory
        )
    )

    private var lastAcceptInteractiveMessageTime: TimeSource.Monotonic.ValueTimeMark = TimeSource.Monotonic.markNow()

    private var rejectInteractiveMessage = KeyMappingHelper.registerKeyMapping(
        KeyMapping(
        "key.reject_interactive_message",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_X,
        this.interactiveCategory
        )
    )

    private var lastRejectInteractiveMessageTime: TimeSource.Monotonic.ValueTimeMark = TimeSource.Monotonic.markNow()

    private var CallInteraction = KeyMappingHelper.registerKeyMapping(
        KeyMapping(
            "key.call_interaction",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_C,
            this.interactiveCategory
        )
    )

    private var lastCallInteractionTime: TimeSource.Monotonic.ValueTimeMark = TimeSource.Monotonic.markNow()










    private var interactiveMessageList: MutableList<MessageScreen> = mutableListOf()
    private var currentInteraction: InteractionScreen? = null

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
                setDuration(600L)
                enableTransitionType(LayoutTransition.CHANGE_DISAPPEARING)
                enableTransitionType(LayoutTransition.CHANGE_APPEARING)
                setInterpolator(LayoutTransition.CHANGE_DISAPPEARING, TimeInterpolator.LINEAR)
            }


            primaryLayout.addView(messageLayout)



            messageScreenLayoutId = messageLayout.id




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



            isInit = true

        }
    }







    override fun onInitializeClient() {
        PayloadTypeRegistry.clientboundPlay().register(ShowMessagePayload.TYPE, ShowMessagePayload.CODEC)
        PayloadTypeRegistry.clientboundPlay().register(InteractPayload.TYPE, InteractPayload.CODEC)

        PayloadTypeRegistry.serverboundPlay().register(ClientHelloPayload.TYPE, ClientHelloPayload.CODEC)
        PayloadTypeRegistry.serverboundPlay().register(ClientResponsePayload.TYPE, ClientResponsePayload.CODEC)


        //
        //  Client hello packet sent
        //
        ClientPlayConnectionEvents.JOIN.register { _, _, _ ->
            init()
            ClientPlayNetworking.send(ClientHelloPayload(version))
        }

        ClientPlayConnectionEvents.DISCONNECT.register { _, _ ->
            Core.executeOnUiThread {
                interactionScreenLayoutId?.run {
                    val foo = UIManager.getInstance().decorView.findViewById<LinearLayout>(interactionScreenLayoutId!!)
                    foo.removeAllViews()

                    Minecraft.getInstance().execute {
                        currentInteraction = null
                    }
                }
            }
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
                                interactiveMessageList
                            )

                            UIManager.getInstance().decorView.findViewById<LinearLayout>(primaryMessageLayoutId!!)
                                ?.findViewById<LinearLayout>(messageInterLayoutId!!)?.addView(
                                    message
                            )



                            Minecraft.getInstance().execute {
                                interactiveMessageList.add(message)
                            }
                            return@executeOnUiThread
                        }
                        LogManager.getLogger("McClient").log(Level.ERROR, "Message payload has been received, but interactive message screen layout does not initial!")
                        return@executeOnUiThread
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
                            interactiveMessageList
                        )

                        UIManager.getInstance().decorView.findViewById<LinearLayout>(primaryMessageLayoutId!!)?.findViewById<LinearLayout>(messageScreenLayoutId!!)?.addView(
                            screen
                        )

                        return@executeOnUiThread
                    }
                    LogManager.getLogger("McClient").log(Level.ERROR, "Message payload has been received, but message screen layout does not initial!")
                    return@executeOnUiThread
                }
                LogManager.getLogger("McClient").log(Level.ERROR, "Message payload has been received, but primary screen layout does not initial!")
            }
        }


        //
        //  Interaction payload logic
        //
        ClientPlayNetworking.registerGlobalReceiver(InteractPayload.TYPE) { payload, _ ->
            val context = ModernUI.getInstance() ?: return@registerGlobalReceiver

            if (!isInit) {
                init()
            }

            if (currentInteraction?.serverId == payload.id && !payload.isRemove) {
                return@registerGlobalReceiver
            }

            Core.executeOnUiThread {
                interactionScreenLayoutId?.run {
                    val foo = UIManager.getInstance().decorView.findViewById<LinearLayout>(interactionScreenLayoutId!!)
                    if (!payload.isRemove) {
                        foo.removeAllViews()

                        Minecraft.getInstance().execute {
                            currentInteraction = null
                        }

                        val screen = InteractionScreen(
                            context,
                            payload.nameSpace,
                            payload.id,
                            KeyMappingHelper.getBoundKeyOf(this@McClient.CallInteraction).displayName.string
                        )

                        Minecraft.getInstance().execute {
                            currentInteraction = screen
                        }

                        foo.addView(
                            screen
                        )
                    } else {
                        if (payload.id == 0) {
                            foo.removeAllViews()

                            Minecraft.getInstance().execute {
                                currentInteraction = null
                            }
                        } else {
                            if (currentInteraction?.serverId == payload.id) {
                                foo.removeAllViews()

                                Minecraft.getInstance().execute {
                                    currentInteraction = null
                                }
                            }
                        }
                    }
                }
            }
        }





        ClientTickEvents.END_CLIENT_TICK.register {
            while (this.acceptInteractiveMessage.consumeClick() && lastAcceptInteractiveMessageTime.elapsedNow().inWholeMilliseconds > 300 && interactiveMessageList.count() > 0) {
                val last = interactiveMessageList.removeLast()

                Core.executeOnUiThread {
                    primaryMessageLayoutId?.run {
                        messageInterLayoutId?.run {
                            UIManager.getInstance().decorView.findViewById<LinearLayout>(primaryMessageLayoutId!!)
                                ?.findViewById<LinearLayout>(messageInterLayoutId!!)?.removeView(last)
                        }
                    }
                }

                ClientPlayNetworking.send(ClientResponsePayload(last.serverId, 1, 0, 0, 0))
                lastAcceptInteractiveMessageTime = TimeSource.Monotonic.markNow()
            }

            while (this.rejectInteractiveMessage.consumeClick() && lastRejectInteractiveMessageTime.elapsedNow().inWholeMilliseconds > 300 && interactiveMessageList.count() > 0) {
                val last = interactiveMessageList.removeLast()

                Core.executeOnUiThread {
                    primaryMessageLayoutId?.run {
                        messageInterLayoutId?.run {
                            UIManager.getInstance().decorView.findViewById<LinearLayout>(primaryMessageLayoutId!!)
                                ?.findViewById<LinearLayout>(messageInterLayoutId!!)?.removeView(last)
                        }
                    }
                }

                ClientPlayNetworking.send(ClientResponsePayload(last.serverId, 0, 0, 0, 0))
                lastRejectInteractiveMessageTime = TimeSource.Monotonic.markNow()
            }


            while (this.CallInteraction.consumeClick() && lastCallInteractionTime.elapsedNow().inWholeMilliseconds > 300 && currentInteraction != null) {
                ClientPlayNetworking.send(ClientResponsePayload(currentInteraction!!.serverId, 2, 0, 0, 0))
                lastCallInteractionTime = TimeSource.Monotonic.markNow()
                this.CallInteraction
            }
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
