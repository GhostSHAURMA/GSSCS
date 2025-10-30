package ma.shaur.gsscs.network.packets.serverbound;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import dev.architectury.event.events.common.TickEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.NetworkManager.PacketContext;
import ma.shaur.gsscs.GSSCS;
import ma.shaur.gsscs.network.packets.clientbound.CastEndPacketPayload;
import ma.shaur.gsscs.network.packets.clientbound.CastEndPacketPayload.Reason;
import ma.shaur.gsscs.network.packets.clientbound.SymbolRecognisedPacketPyload;
import ma.shaur.gsscs.spells.Spell;
import ma.shaur.gsscs.spells.Spell.ObjectType;
import ma.shaur.gsscs.spells.symbols.AbstractSymbol;
import ma.shaur.gsscs.spells.symbols.AffectSymbol;
import ma.shaur.gsscs.spells.symbols.ElementSymbol;
import ma.shaur.gsscs.spells.symbols.FormSymbol;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class ServerNetworkHandler 
{
	private static Map<Player, Spell> SPELLS = new HashMap<>();
	private static List<Tickable> TICKABLES = new ArrayList<>();
	private static List<Tickable> TO_REMOVE_TICKABLES = new ArrayList<>();
	// I am gonna guess this is wrong to do on SO many levels but it's 3 am and idgaf
	
	static
	{
		TickEvent.PLAYER_POST.register(ServerNetworkHandler::tick);
	}
	
	private static void tick(Player player)
	{
		for(Tickable tickable : TICKABLES) tickable.tick(player);
		TICKABLES.removeAll(TO_REMOVE_TICKABLES);
		TO_REMOVE_TICKABLES.clear();
	}
	
	public static void spellPacketReceived(SpellPacketPayload payload, PacketContext context)
	{
		ServerPlayer player = (ServerPlayer) context.getPlayer();
	
		if(SPELLS.get(player) == null) SPELLS.put(player, new Spell(player, null, spell -> spell, -1, (Entity) null));// I hate @SuppressWarnings
		
		Spell spell = SPELLS.get(player);
		if(spell.objectType() == ObjectType.INVALID)
		{
			FormSymbol symbol = GSSCS.getIdentifier().identifyForm(payload.points());
			boolean recognised = symbol != null;
			NetworkManager.sendToPlayer(player, new SymbolRecognisedPacketPyload(recognised));
			if(recognised) 
			{
				SPELLS.put(player, spell.object(symbol));
				player.level().playSound(null, player, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, .5f, 1);
			}
		}
		else
		{
			AbstractSymbol symbol = GSSCS.getIdentifier().identifyAffectOrElement(payload.points());
			boolean recognised = symbol != null;
			NetworkManager.sendToPlayer(player, new SymbolRecognisedPacketPyload(recognised));
			if(recognised)
			{
				if(symbol instanceof AffectSymbol)
				{
					SPELLS.put(player, spell.affect(symbol));
					player.level().playSound(null, player, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, .5f, 1);
				}
				else if (symbol instanceof ElementSymbol)
				{
					NetworkManager.sendToPlayer(player, new CastEndPacketPayload(Reason.SUCCESS));
					castSpell(player, spell, (ElementSymbol) symbol);
				}
			}
		}
	}
	
	public static void spellCastEndPacketReceived(SpellCastEndPacketPayload payload, PacketContext context)
	{
		ServerPlayer player = (ServerPlayer) context.getPlayer();
		
		if(!payload.cast()) 
		{
			NetworkManager.sendToPlayer(player, new CastEndPacketPayload(Reason.SYMBOLS_CONNECTED));
			invalidSpell(player);
		}
		
		Spell spell;
		if((spell = SPELLS.get(player)) != null) castSpell(player, spell, null);
	}

	private static void castSpell(ServerPlayer player, Spell spell, @Nullable ElementSymbol elementSymbol) 
	{
		player.level().playSound(null, player, SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.PLAYERS, .5f, 1);
		if(spell.objectType() == ObjectType.INVALID)
		{
			NetworkManager.sendToPlayer(player, new CastEndPacketPayload(Reason.NO_SPELL));
			invalidSpell(player);
			SPELLS.put(player, null);
			return;
		}
		
		int mutations = spell.mutations();
		if(mutations > 20 || (mutations > 3 && player.level().random.nextFloat() * 100 < Math.pow(mutations, 1.353984985057691)))
		{
			consume(player);
			SPELLS.put(player, null);
			return;
		}
		
		TICKABLES.add(new SpellCooldownAwaiter(spell, elementSymbol, player));
		
		SPELLS.put(player, null);		
	}

	private static void consume(ServerPlayer player) 
	{
		player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, -1, 255, false, false, false));
		player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, -1, 255, false, false, false));
		player.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(-1);
		player.getAttribute(Attributes.ATTACK_SPEED).setBaseValue(0);
		player.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(0);
		
		player.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("gsscs.message.void.loud")));
		
		TICKABLES.add(new VoidConsumeAwaiter(player));
	}

	private static void invalidSpell(ServerPlayer player) 
	{
		player.level().playSound(null, player, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.PLAYERS, .5f, 1);
		player.level().sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getEyeY(), player.getZ(), 50, 1, 2, 1, 2);
		player.level().sendParticles(new DustColorTransitionOptions(0x9A5CC6, 0xFFFFFF, 1), player.getX(), player.getEyeY(), player.getZ(), 50, 1, 2, 1, -2);		
	}
	
	private static class VoidConsumeAwaiter implements Tickable
	{
		private int tick = 0;
		private final ServerPlayer player;
		
		public VoidConsumeAwaiter(ServerPlayer player) 
		{
			this.player = player;
		}
		
		public void tick(Player p)
		{
			if(!(p instanceof ServerPlayer player) || !player.equals(this.player)) return;
			
			if(tick == 30)
			{
				player.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("gsscs.message.void.silence")));
				player.level().playSound(null, player, SoundEvents.WARDEN_ROAR, SoundSource.MASTER, .1f, .1f);
				player.teleportTo(player.getX(), Short.MIN_VALUE, player.getZ());
				player.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.1);
				player.getAttribute(Attributes.ATTACK_SPEED).setBaseValue(Attributes.ATTACK_SPEED.value().getDefaultValue());
				player.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(Attributes.JUMP_STRENGTH.value().getDefaultValue());
				
				remove();
				return;
			}
			tick++;
		}
	}
	
	private static class SpellCooldownAwaiter implements Tickable
	{
		private final Spell spell;
		private final ElementSymbol elementSymbol;
		private final ServerPlayer player;
		private int tick = 0;
		
		public SpellCooldownAwaiter(Spell spell, ElementSymbol elementSymbol, ServerPlayer player) { this.spell = spell; this.elementSymbol = elementSymbol; this.player = player; }
		
		public void tick(Player p)
		{
			if(!(p instanceof ServerPlayer player) || !player.equals(this.player)) return;
			
			if(tick == 20)
			{
				p.level().playSound(null, p, SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.PLAYERS, .5f, 1);
				
				spell.cast(elementSymbol == null ? ElementSymbol.NONE : elementSymbol);
				
				player.hasImpulse = true;

				remove();
				return;
			}
			tick++;
		}
	}
	
	private static interface Tickable 
	{
		   void tick(Player p);
		   
		   default void remove()
		   {
			   TO_REMOVE_TICKABLES.add(this);
		   }
	}
}
