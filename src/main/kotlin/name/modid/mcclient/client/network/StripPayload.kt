package name.modid.mcclient.client.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.codec.StreamCodec.composite
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

data class StripPayload(
    val id: Int,
    val color: Int,
    val isReverse: Boolean,
    val isRemove: Boolean
): CustomPacketPayload {
    companion object {
        @JvmField
        val TYPE: CustomPacketPayload.Type<StripPayload> = CustomPacketPayload.Type(Identifier.fromNamespaceAndPath("reliquary", "strip_payload"))
        @JvmField
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, StripPayload> = composite(
            ByteBufCodecs.INT, StripPayload::id,
            ByteBufCodecs.INT, StripPayload::color,
            ByteBufCodecs.BOOL, StripPayload::isReverse,
            ByteBufCodecs.BOOL, StripPayload::isRemove,
            ::StripPayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}
