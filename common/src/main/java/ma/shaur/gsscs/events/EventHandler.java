package ma.shaur.gsscs.events;

import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.networking.NetworkManager;
import ma.shaur.gsscs.GSSCS;
import ma.shaur.gsscs.items.GSSCSItems;
import ma.shaur.gsscs.network.packets.clientbound.SpellListPaketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class EventHandler 
{
	private static String TAG_GSSCS_GUIDE_GOT = "GSSCS_GUIDE_GOT";
	
	public static void init()
	{
		PlayerEvent.PLAYER_JOIN.register(EventHandler::playerJoinedEvent);
	}
	
	public static void playerJoinedEvent(ServerPlayer player)
	{
		NetworkManager.sendToPlayer(player, new SpellListPaketPayload(GSSCS.getIdentifier().getStorage()));
		
		if(!player.getTags().contains(TAG_GSSCS_GUIDE_GOT))
		{
			player.addItem(new ItemStack(GSSCSItems.GUIDE_BOOK));
			player.addTag(TAG_GSSCS_GUIDE_GOT);
		}
	}
}
