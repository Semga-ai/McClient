package name.modid.mcclient.client

import com.mojang.blaze3d.platform.InputConstants
import icyllis.modernui.ModernUI
import icyllis.modernui.core.Core
import icyllis.modernui.mc.UIManager
import icyllis.modernui.widget.LinearLayout
import name.modid.mcclient.client.network.ClientHelloPayload
import name.modid.mcclient.client.network.ClientResponsePayload
import name.modid.mcclient.client.network.DescPayload
import name.modid.mcclient.client.network.InteractPayload
import name.modid.mcclient.client.network.ShowMessagePayload
import name.modid.mcclient.client.static_impl.DescObject
import name.modid.mcclient.client.static_impl.DialogObject
import name.modid.mcclient.client.static_impl.InteractionObject
import name.modid.mcclient.client.static_impl.MessageObject
import name.modid.mcclient.client.static_impl.StartUIObject
import name.modid.mcclient.client.static_impl.StartUIObject.messageInterLayoutId
import name.modid.mcclient.client.static_impl.StartUIObject.primaryMessageLayoutId
import name.modid.mcclient.client.visual_primitives.DescriptionScreen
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
import kotlin.time.TimeSource


//
//  Namespace: reliquary
//
//  Interact payload
//      Path: interact_payload
//
//  Desc payload
//      Path: desc_payload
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

    var CallInteraction = KeyMappingHelper.registerKeyMapping(
        KeyMapping(
            "key.call_interaction",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_C,
            this.interactiveCategory
        )
    )

    private var lastCallInteractionTime: TimeSource.Monotonic.ValueTimeMark = TimeSource.Monotonic.markNow()










    var interactiveMessageList: MutableList<MessageScreen> = mutableListOf()
    var currentInteraction: Int? = null
    var currentDesc: Int? = null







    override fun onInitializeClient() {
        PayloadTypeRegistry.clientboundPlay().register(ShowMessagePayload.TYPE, ShowMessagePayload.CODEC)
        PayloadTypeRegistry.clientboundPlay().register(InteractPayload.TYPE, InteractPayload.CODEC)
        PayloadTypeRegistry.clientboundPlay().register(DescPayload.TYPE, DescPayload.CODEC)

        PayloadTypeRegistry.serverboundPlay().register(ClientHelloPayload.TYPE, ClientHelloPayload.CODEC)
        PayloadTypeRegistry.serverboundPlay().register(ClientResponsePayload.TYPE, ClientResponsePayload.CODEC)


        //
        //  Client hello packet sent
        //
        ClientPlayConnectionEvents.JOIN.register { _, _, _ ->
            StartUIObject.friendlyInit()
            ClientPlayNetworking.send(ClientHelloPayload(version))
        }

        ClientPlayConnectionEvents.DISCONNECT.register { _, _ ->
            Core.executeOnUiThread {
                InteractionObject.onDisconnect(this)

                DescObject.onDisconnect(this)
            }
        }








        //
        //  Show message payload init
        //
        ClientPlayNetworking.registerGlobalReceiver(ShowMessagePayload.TYPE) { payload, _ ->
            val context = ModernUI.getInstance() ?: return@registerGlobalReceiver

            StartUIObject.friendlyInit()

            Core.executeOnUiThread {
                MessageObject.onReceivedMessage(payload, this, context)
            }
        }









        //
        //  Interaction payload init
        //
        ClientPlayNetworking.registerGlobalReceiver(InteractPayload.TYPE) { payload, _ ->
            val context = ModernUI.getInstance() ?: return@registerGlobalReceiver

            StartUIObject.friendlyInit()

            if (currentInteraction == payload.id && !payload.isRemove) {
                return@registerGlobalReceiver
            }

            Core.executeOnUiThread {
                InteractionObject.onInteractionReceived(payload, this, context)
            }
        }










        //
        //  Desc payload logic
        //
        ClientPlayNetworking.registerGlobalReceiver(DescPayload.TYPE) { payload, _ ->
            val context = ModernUI.getInstance() ?: return@registerGlobalReceiver

            StartUIObject.friendlyInit()

            if (currentDesc == payload.id && !payload.isRemove) {
                return@registerGlobalReceiver
            }

            Core.executeOnUiThread {
                DescObject.onReceivedDesc(payload, this, context)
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
                ClientPlayNetworking.send(ClientResponsePayload(currentInteraction!!, 2, 0, 0, 0))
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
