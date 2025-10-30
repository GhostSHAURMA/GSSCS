package ma.shaur.gsscs.network.packets.clientbound;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.NetworkManager.PacketContext;
import ma.shaur.gsscs.GSSCS;
import ma.shaur.gsscs.client.ui.CastScreen;
import ma.shaur.gsscs.client.ui.SymbolBookScreen;
import ma.shaur.gsscs.network.packets.serverbound.SpellPacketPayload;
import ma.shaur.gsscs.spells.symbols.Recognizer.Point;
import net.minecraft.client.Minecraft;

public class ClientNetworkHandler 
{
	private static BlockingQueue<SpellPacketPayload> SPELL_QUEUE = new LinkedBlockingQueue<>();
	private static boolean RESPONDED = true;
	
	public static void castCancelPacketReceived(CastEndPacketPayload payload, PacketContext context)
	{
		if(Minecraft.getInstance().screen instanceof CastScreen) Minecraft.getInstance().setScreen(null);
	}

	public static void symbolRecognisedPacketReceived(SymbolRecognisedPacketPyload payload, PacketContext context)
	{
		Point[] points = SPELL_QUEUE.peek() == null ? null : SPELL_QUEUE.poll().points();
		if(payload.recgnised() && Minecraft.getInstance().screen instanceof CastScreen castScreen)
		{
			Minecraft.getInstance().executeBlocking(() -> castScreen.recongised(points));
		}
		
		RESPONDED = true;
		trySendng();
	}

	public static void spellListPacketReceived(SpellListPaketPayload payload, PacketContext context)
	{
		GSSCS.getIdentifier().setStorage(payload.storage());
	}

	public static void openGuideBookScreenPacketReceived(OpenGuideBookScreenPacketPayload payload, PacketContext context)
	{
		Minecraft.getInstance().setScreen(new SymbolBookScreen());
	}
	
	
	public static void sendPoints(SpellPacketPayload packetPayload)
	{
		SPELL_QUEUE.add(packetPayload);
		trySendng();
	}

	private static void trySendng() 
	{
		if(RESPONDED && SPELL_QUEUE.peek() != null)
		{
			RESPONDED = false;
			NetworkManager.sendToServer(SPELL_QUEUE.peek());
		}
	}
	
	public static void clearQueue()
	{
		SPELL_QUEUE.clear();
		RESPONDED = true;
	}
}
