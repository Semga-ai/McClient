package name.modid.mcclient.client.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.codec.StreamCodec.composite
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

data class SetStripPayload(
    val id: Int,
    val value: Int
): CustomPacketPayload {
    companion object {
        @JvmField
        val TYPE: CustomPacketPayload.Type<SetStripPayload> = CustomPacketPayload.Type(Identifier.fromNamespaceAndPath("reliquary", "strip_set_payload"))
        @JvmField
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, SetStripPayload> = composite(
            ByteBufCodecs.INT, SetStripPayload::id,
            ByteBufCodecs.INT, SetStripPayload::value,
            ::SetStripPayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}
