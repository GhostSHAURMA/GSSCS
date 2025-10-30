package ma.shaur.gsscs.network.packets.serverbound;

import io.netty.buffer.ByteBuf;
import ma.shaur.gsscs.GSSCS;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SpellCastEndPacketPayload(boolean cast) implements CustomPacketPayload 
{
	public static final Type<SpellCastEndPacketPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(GSSCS.MOD_ID, "spell_cast_end_packet"));
	public static final StreamCodec<ByteBuf, SpellCastEndPacketPayload> STREAM_CODEC = new StreamCodec<ByteBuf, SpellCastEndPacketPayload>()
	{
		@Override
		public SpellCastEndPacketPayload decode(ByteBuf buf) 
		{
			return new SpellCastEndPacketPayload(buf.readBoolean());
		}

		@Override
		public void encode(ByteBuf buf, SpellCastEndPacketPayload packetPayload)  
		{
			buf.writeBoolean(packetPayload.cast());
		}
	};

	@Override
	public Type<? extends CustomPacketPayload> type() 
	{
		return TYPE;
	}
}
