package ma.shaur.gsscs.network.packets.clientbound;

import io.netty.buffer.ByteBuf;
import ma.shaur.gsscs.GSSCS;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CastEndPacketPayload(Reason reason) implements CustomPacketPayload
{
	public static final Type<CastEndPacketPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(GSSCS.MOD_ID, "cast_cancel_packet"));
	public static final StreamCodec<ByteBuf, CastEndPacketPayload> STREAM_CODEC = new StreamCodec<ByteBuf, CastEndPacketPayload>()
	{
		@Override
		public CastEndPacketPayload decode(ByteBuf buf) 
		{
			return new CastEndPacketPayload(Reason.values()[buf.readByte()]);
		}

		@Override
		public void encode(ByteBuf buf, CastEndPacketPayload packetPayload)  
		{
			buf.writeByte(packetPayload.reason.ordinal());
		}
	};

	@Override
	public Type<? extends CastEndPacketPayload> type() 
	{
		return TYPE;
	}
	
	public enum Reason
	{
		NONE,
		SUCCESS,
		SYMBOLS_CONNECTED,
		NO_SPELL;
	}
}
