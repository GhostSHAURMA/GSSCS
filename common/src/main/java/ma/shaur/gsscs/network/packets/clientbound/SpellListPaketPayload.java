package ma.shaur.gsscs.network.packets.clientbound;

import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map.Entry;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import ma.shaur.gsscs.GSSCS;
import ma.shaur.gsscs.spells.symbols.AbstractSymbol;
import ma.shaur.gsscs.spells.symbols.Recognizer.Gesture;
import ma.shaur.gsscs.spells.symbols.Recognizer.Point;
import ma.shaur.gsscs.spells.symbols.SymbolStorage;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SpellListPaketPayload(SymbolStorage storage) implements CustomPacketPayload
{
	public static final Type<SpellListPaketPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(GSSCS.MOD_ID, "spell_list_packet"));
	public static final StreamCodec<ByteBuf, SpellListPaketPayload> STREAM_CODEC = new StreamCodec<ByteBuf, SpellListPaketPayload>() // FIXME
	{
		@Override
		public SpellListPaketPayload decode(ByteBuf buf) 
		{
			LinkedHashMap<String, Gesture> gestures = new LinkedHashMap<>();

			int size = VarInt.read(buf);
			for(int i = 0; i < size; i++)
			{
				byte[] bytes = new byte[VarInt.read(buf)];
				buf.readBytes(bytes);
				String name = new String(bytes, StandardCharsets.UTF_8);
				Point[] points = new Point[VarInt.read(buf)];
				for(int j = 0; j < points.length; j++) points[j] = new Point(buf.readFloat(), buf.readFloat(), j / 2);
				gestures.put(name, new Gesture(points));
			}
			
			return new SpellListPaketPayload(new SymbolStorage(gestures));
		}

		@Override
		public void encode(ByteBuf buf, SpellListPaketPayload packetPayload)  
		{
			Iterator<Entry<String, AbstractSymbol>> gestures = packetPayload.storage.symbols().entrySet().iterator();
			ByteBuf inner = Unpooled.buffer();
			
			int size = 0;
			for(; gestures.hasNext(); size++)
			{
				Entry<String, AbstractSymbol> gesture = gestures.next();
				byte[] bytes = gesture.getKey().getBytes(StandardCharsets.UTF_8);
				VarInt.write(inner, bytes.length);
				inner.writeBytes(bytes);
				Point[] points = gesture.getValue().getGesture().getPoints();
				VarInt.write(inner, points.length);
				for(int j = 0; j < points.length; j++) 
				{
					inner.writeFloat(points[j].getX());
					inner.writeFloat(points[j].getY());
				}
			}

			VarInt.write(buf, size);
			buf.writeBytes(inner);
		}
	};
	
	@Override
	public Type<? extends SpellListPaketPayload> type() 
	{
		return TYPE;
	}

}
