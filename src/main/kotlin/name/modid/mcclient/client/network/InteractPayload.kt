package name.modid.mcclient.client.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.codec.StreamCodec.composite
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

data class InteractPayload(
    val nameSpace: String,
    val id: Int,
    val isRemove: Boolean
): CustomPacketPayload {
    companion object {
        @JvmField
        val TYPE: CustomPacketPayload.Type<InteractPayload> = CustomPacketPayload.Type(Identifier.fromNamespaceAndPath("reliquary", "interact_payload"))
        @JvmField
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, InteractPayload> = composite(
            ByteBufCodecs.STRING_UTF8, InteractPayload::nameSpace,
            ByteBufCodecs.INT, InteractPayload::id,
            ByteBufCodecs.BOOL, InteractPayload::isRemove,
            ::InteractPayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}
