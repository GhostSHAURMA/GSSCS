package ma.shaur.gsscs.items;

import dev.architectury.networking.NetworkManager;
import ma.shaur.gsscs.network.packets.clientbound.OpenGuideBookScreenPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class GuideBookItem extends Item
{
	public GuideBookItem(Properties properties) 
	{
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) 
	{
		if(!level.isClientSide()) NetworkManager.sendToPlayer((ServerPlayer) player, new OpenGuideBookScreenPacketPayload());
		
		return super.use(level, player, hand);
	}
}
