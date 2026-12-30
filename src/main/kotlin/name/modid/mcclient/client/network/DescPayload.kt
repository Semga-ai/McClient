package name.modid.mcclient.client.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.codec.StreamCodec.composite
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

class DescPayload(
    val name: String,
    val description: String,
    val id: Int,
    val isRemove: Boolean
): CustomPacketPayload {
    companion object {
        @JvmField
        val TYPE: CustomPacketPayload.Type<DescPayload> = CustomPacketPayload.Type(Identifier.fromNamespaceAndPath("reliquary", "desc_payload"))
        @JvmField
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, DescPayload> = composite(
            ByteBufCodecs.STRING_UTF8, DescPayload::name,
            ByteBufCodecs.STRING_UTF8, DescPayload::description,
            ByteBufCodecs.INT, DescPayload::id,
            ByteBufCodecs.BOOL, DescPayload::isRemove,
            ::DescPayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}