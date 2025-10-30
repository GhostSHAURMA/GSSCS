package ma.shaur.gsscs.network.packets.serverbound;

import io.netty.buffer.ByteBuf;
import ma.shaur.gsscs.GSSCS;
import ma.shaur.gsscs.spells.symbols.Recognizer.Point;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SpellPacketPayload(Point[] points) implements CustomPacketPayload 
{
	public static final Type<SpellPacketPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(GSSCS.MOD_ID, "spell_packet"));
	public static final StreamCodec<ByteBuf, SpellPacketPayload> STREAM_CODEC = new SpellPacketPayloadCodec();
	
	@Override
	public Type<? extends CustomPacketPayload> type() 
	{
		return TYPE;
	}

	public static class SpellPacketPayloadCodec implements StreamCodec<ByteBuf, SpellPacketPayload>
	{
		@Override
		public SpellPacketPayload decode(ByteBuf buf) 
		{
			Point[] points = new Point[VarInt.read(buf)];
			for(int i = 0; i < points.length; i++) 
			{
				points[i] = new Point(buf.readFloat(), buf.readFloat(), buf.readInt());
			}
			return new SpellPacketPayload(points);
		}

		@Override
		public void encode(ByteBuf buf, SpellPacketPayload packetPayload) 
		{
			VarInt.write(buf, packetPayload.points.length);
			for(Point point : packetPayload.points) 
			{
				buf.writeFloat(point.getX());
				buf.writeFloat(point.getY());
				buf.writeInt(point.getStrokeID());
			}
		}
		
	}
}
