package ma.shaur.gsscs.network.packets.clientbound;

import io.netty.buffer.ByteBuf;
import ma.shaur.gsscs.GSSCS;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SymbolRecognisedPacketPyload(boolean recgnised) implements CustomPacketPayload
{
	public static final Type<SymbolRecognisedPacketPyload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(GSSCS.MOD_ID, "symbol_recognised_packet"));
	public static final StreamCodec<ByteBuf, SymbolRecognisedPacketPyload> STREAM_CODEC = new StreamCodec<ByteBuf, SymbolRecognisedPacketPyload>()
	{
		@Override
		public SymbolRecognisedPacketPyload decode(ByteBuf buf) 
		{
			return new SymbolRecognisedPacketPyload(buf.readBoolean());
		}

		@Override
		public void encode(ByteBuf buf, SymbolRecognisedPacketPyload packetPayload)  
		{
			buf.writeBoolean(packetPayload.recgnised);
		}
	};

	@Override
	public Type<? extends SymbolRecognisedPacketPyload> type() 
	{
		return TYPE;
	}
}
