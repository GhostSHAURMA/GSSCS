package ma.shaur.gsscs.network.packets.clientbound;

import io.netty.buffer.ByteBuf;
import ma.shaur.gsscs.GSSCS;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenGuideBookScreenPacketPayload() implements CustomPacketPayload 
{
	public static final Type<OpenGuideBookScreenPacketPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(GSSCS.MOD_ID, "open_guide_book_screen_packet"));
	public static final StreamCodec<ByteBuf, OpenGuideBookScreenPacketPayload> STREAM_CODEC = new StreamCodec<ByteBuf, OpenGuideBookScreenPacketPayload>()
	{
		@Override
		public OpenGuideBookScreenPacketPayload decode(ByteBuf buf) 
		{
			return new OpenGuideBookScreenPacketPayload();
		}

		@Override
		public void encode(ByteBuf buf, OpenGuideBookScreenPacketPayload packetPayload) {}
	};
	@Override
	public Type<? extends CustomPacketPayload> type() 
	{
		return TYPE;
	}

}
