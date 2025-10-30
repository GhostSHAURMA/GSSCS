package ma.shaur.gsscs.spells.symbols;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import ma.shaur.gsscs.mixin.LargeFireballAccessor;
import ma.shaur.gsscs.spells.Spell;
import ma.shaur.gsscs.spells.Spell.ObjectType;
import ma.shaur.gsscs.spells.symbols.Recognizer.Gesture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter.Collector;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.ThrownSplashPotion;
import net.minecraft.world.entity.projectile.windcharge.BreezeWindCharge;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;

public class SymbolStorage 
{
	private static Predicate<AbstractSymbol> FORM_SYMBOLS = symbol -> symbol instanceof FormSymbol;
	private static Predicate<AbstractSymbol> AFFECT_SYMBOLS = symbol -> symbol instanceof AffectSymbol;
	private static Predicate<AbstractSymbol> ELEMENT_SYMBOLS = symbol -> symbol instanceof ElementSymbol;
	private Map<String, AbstractSymbol> symbols = new LinkedHashMap<>();
	
	// Welcome to insanity :)
	public SymbolStorage(Map<String, Gesture> gestures) 
	{
		symbols.put("self", new FormSymbol(null, ObjectType.CASTER));
		symbols.put("smallProj", new FormSymbol(null, ObjectType.SMALL_PROJ));
		symbols.put("largeProj", new FormSymbol(null, ObjectType.LARGE_PROJ));
		
		symbols.put("fast", new AffectSymbol(null, 
		spell ->
		{
			LivingEntity caster = spell.caster();
			caster.getActiveEffects().forEach(effect -> effect.update(effect.withScaledDuration(0.75f)));
			if(caster.isOnFire()) caster.setRemainingFireTicks((int) (caster.getRemainingFireTicks() * 0.75f));
			
			return spell;
		},
		spell ->
		{
			for(Entity entity : spell.spell()) entity.setDeltaMovement(entity.getDeltaMovement().multiply(2, 2, 2));
			
			return spell;
		},
		spell ->
		{
			int length = spell.spell().length;
			if(spell.caster().isAutoSpinAttack()) spell.caster().addDeltaMovement(Vec3.directionFromRotation(spell.caster().getRotationVector()));

			System.out.println(spell.caster().isAutoSpinAttack());
			System.out.println(spell.caster().getDeltaMovement());
			
			if(length == 0) return spell;
			
			Entity center = spell.spell()[length / 2];
			if(center instanceof ThrownSplashPotion centerPotion) 
			{
				List<MobEffectInstance> amplified = new ArrayList<>();
				centerPotion.getItem().get(DataComponents.POTION_CONTENTS).forEachEffect(effect -> amplified.add(effect), 0.75f);
				for(Entity e : spell.spell()) if(e instanceof ThrownSplashPotion potion)
				{
					potion.getItem().set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.empty(), amplified, Optional.empty()));
				}
				return spell;
			}
			
			for(Entity entity : spell.spell()) entity.setDeltaMovement(entity.getDeltaMovement().multiply(2, 2, 2));
			
			return spell;
		}));
		symbols.put("slow", new AffectSymbol(null, 
		spell ->
		{
			LivingEntity caster = spell.caster();
			caster.getActiveEffects().forEach(effect -> caster.addEffect(effect.withScaledDuration(1.5f)));
			if(caster.isOnFire()) caster.setRemainingFireTicks((int) (caster.getRemainingFireTicks() * 1.5f));
			if(caster.isAutoSpinAttack()) caster.setDeltaMovement(caster.getDeltaMovement().multiply(0.75, 0.75, 0.75));
			
			return spell;
		},
		spell ->
		{
			for(Entity entity : spell.spell()) entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.5, 0.5, 0.5));
			
			return spell;
		},
		spell ->
		{
			int length = spell.spell().length;
			if(spell.caster().isAutoSpinAttack()) spell.caster().addDeltaMovement(Vec3.directionFromRotation(spell.caster().getRotationVector()));

			System.out.println(spell.caster().isAutoSpinAttack());
			System.out.println(spell.caster().getDeltaMovement());
			
			if(length == 0) return spell;
			
			Entity center = spell.spell()[length / 2];
			if(center instanceof ThrownSplashPotion centerPotion) 
			{
				List<MobEffectInstance> amplified = new ArrayList<>();
				centerPotion.getItem().get(DataComponents.POTION_CONTENTS).forEachEffect(effect -> amplified.add(effect), 1.5f);
				for(Entity e : spell.spell()) if(e instanceof ThrownSplashPotion potion)
				{
					potion.getItem().set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.empty(), amplified, Optional.empty()));
				}
				return spell;
			}
			
			for(Entity entity : spell.spell()) entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.5, 0.5, 0.5));
			
			return spell;
		}));
		symbols.put("multiply", new AffectSymbol(null, 
		spell ->
		{
			for(MobEffectInstance effect : spell.caster().getActiveEffects())
			{
				effect.update(new MobEffectInstance(effect.getEffect(), effect.getDuration(), effect.getAmplifier() + 1, effect.isAmbient(), effect.isVisible(), effect.showIcon()));
			}
			
			return spell;
		},
		spell ->
		{
			return multiplyGeneric(spell);
		},
		spell ->
		{
			int length = spell.spell().length;
			Entity entity = spell.spell()[length / 2];
			if(entity instanceof ThrownSplashPotion centerPotion) 
			{
				List<MobEffectInstance> amplified = new ArrayList<>();
				centerPotion.getItem().get(DataComponents.POTION_CONTENTS).forEachEffect(effect -> amplified.add(new MobEffectInstance(effect.getEffect(), effect.getDuration(), effect.getAmplifier() + 1, effect.isAmbient(), effect.isVisible(), effect.showIcon())), 1);
				for(Entity e : spell.spell()) if(e instanceof ThrownSplashPotion potion)
				{
					potion.getItem().set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.empty(), amplified, Optional.empty()));
				}
				return spell;
			}
			if(entity instanceof LargeFireball) 
			{
				for(Entity e : spell.spell()) if(e instanceof LargeFireballAccessor fireball) fireball.explosionPower(fireball.explosionPower() + 1);

				return spell;
			}
			if(entity instanceof BreezeWindCharge) 
			{
				Entity[] entities = spell.spell();
				Entity[] newEntities = new Entity[(int) Math.ceil(entities.length * 1.5d)];
				System.arraycopy(entities, 0, newEntities, 0, entities.length);
				for(int i = entities.length; i < newEntities.length; i++)
				{
					newEntities[i] = new BreezeWindCharge(EntityType.BREEZE_WIND_CHARGE, spell.caster().level());
					((Projectile) newEntities[i]).setOwner(spell.caster());
					newEntities[i].teleportTo(entity.getX(), entity.getY(), entity.getZ());
					newEntities[i].setDeltaMovement(entity.getDeltaMovement());
				}

				return spell.withSpell(newEntities);
			}
			
			return multiplyGeneric(spell);
		}));
		
		symbols.put("fire", new ElementSymbol(null, 
		spell ->
		{
			switch (spell.objectType())
			{
			case CASTER:
			{
				spell.caster().igniteForTicks(200);
				
				break;
			}
			case SMALL_PROJ:
			{
				for(int i = 0; i < spell.spell().length; i++) 
				{
					spell.spell()[i] = new SmallFireball(spell.spell()[i].level(), spell.caster(), Vec3.directionFromRotation(spell.caster().getRotationVector()));
					spell.spell()[i].teleportRelative(0, spell.caster().getEyeHeight(), 0);
				}
				
				break;
			}
			case LARGE_PROJ:
			{
				for(int i = 0; i < spell.spell().length; i++) 
				{
					spell.spell()[i] = new LargeFireball(spell.spell()[i].level(), spell.caster(), Vec3.directionFromRotation(spell.caster().getRotationVector()), 3);
					spell.spell()[i].teleportRelative(0, spell.caster().getEyeHeight(), 0);
				}
				
				break;
			}
			default:
			}
			return spell;
		}));
		symbols.put("water", new ElementSymbol(null, 
		spell ->
		{
			switch (spell.objectType())
			{
			case CASTER:
			{
				Vec3 vec = spell.caster().getEyePosition();
				spell.caster().level().setBlockAndUpdate(new BlockPos((int) vec.x, (int) vec.y, (int) vec.z), Blocks.WATER.defaultBlockState());
				
				break;
			}
			case SMALL_PROJ:
			{
				for(int i = 0; i < spell.spell().length; i++) 
				{
					Vec3 momentum = spell.spell()[i].getDeltaMovement();
					Vec3 vec3 = spell.spell()[i].position();
					spell.spell()[i] = new LlamaSpit(EntityType.LLAMA_SPIT, spell.caster().level());
					((Projectile) spell.spell()[i]).setOwner(spell.caster());
					spell.spell()[i].teleportTo(vec3.x, vec3.y, vec3.z);
					spell.spell()[i].setDeltaMovement(momentum);
				}
				
				break;
			}
			case LARGE_PROJ:
			{
				if (spell.caster().isInWaterOrRain() && spell.caster() instanceof Player player) 
				{
					player.push(Vec3.directionFromRotation(player.getRotationVector()).multiply(10, 10, 10));
					player.startAutoSpinAttack(20, 8.0F, player.getMainHandItem());
					if (player.onGround()) player.move(MoverType.SELF, new Vec3(0.0, 1.1999999f, 0.0));

					player.level().playSound(null, player, SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.PLAYERS, 1.0F, 1.0F);

					System.out.println(spell.caster().isAutoSpinAttack());
					System.out.println(spell.caster().getDeltaMovement());
					System.out.println(spell.caster().hasImpulse);
					
					return spell.withSpell(new Entity[0]);
				}

				ItemStack itemStack = new ItemStack(Items.SPLASH_POTION);
				itemStack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.empty(), new ArrayList<>(spell.caster().getActiveEffects()), Optional.empty()));
				
				for(int i = 0; i < spell.spell().length; i++)
				{
					spell.spell()[i] = new ThrownSplashPotion(spell.spell()[i].level(), spell.caster(), itemStack);
					spell.spell()[i].setDeltaMovement(Vec3.directionFromRotation(spell.caster().getRotationVector()));
				}
				
				break;
			}
			default:
			}
			return spell;
		}));
		symbols.put("wind", new ElementSymbol(null, 
		spell ->
		{
			switch (spell.objectType())
			{
			case CASTER:
			{
				spell.caster().addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600, 0));
				spell.caster().addEffect(new MobEffectInstance(MobEffects.SPEED, 600, 0));
				spell.caster().addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 600, 0));
				
				break;
			}
			case SMALL_PROJ:
			{
				for(int i = 0; i < spell.spell().length; i++) 
				{ 
					Vec3 momentum = spell.spell()[i].getDeltaMovement();
					Vec3 vec3 = spell.spell()[i].position();
					spell.spell()[i] = new WindCharge(spell.spell()[i].level(), vec3.x, vec3.y, vec3.z, Vec3.directionFromRotation(spell.caster().getRotationVector()));
					((Projectile) spell.spell()[i]).setOwner(spell.caster());
					spell.spell()[i].setDeltaMovement(momentum);
				}
				
				break;
			}
			case LARGE_PROJ:
			{
				for(int i = 0; i < spell.spell().length; i++)
				{ 
					Vec3 vec3 = spell.spell()[i].position();
					Vec3 momentum = spell.spell()[i].getDeltaMovement();
					spell.spell()[i] = new BreezeWindCharge(EntityType.BREEZE_WIND_CHARGE, spell.caster().level());
					((Projectile) spell.spell()[i]).setOwner(spell.caster());
					spell.spell()[i].teleportTo(vec3.x, vec3.y, vec3.z);
					spell.spell()[i].setDeltaMovement(momentum);
				}
				
				break;
			}
			default:
			}
			return spell;
		}));
		symbols.put("end", new ElementSymbol(null, 
		spell ->
		{
			switch (spell.objectType())
			{
			case CASTER:
			{
				LivingEntity caster = spell.caster();
				
				for(int i = 0; i < 16; ++i) 
				{
					double x = caster.getX() + (caster.getRandom().nextDouble() - 0.5) * 16.0;
					double y = Mth.clamp(caster.getY() + (caster.getRandom().nextDouble() - 0.5) * 16.0F, caster.level().getMinY(), caster.level().getMinY() + ((ServerLevel) caster.level()).getLogicalHeight() - 1);
					double z = caster.getZ() + (caster.getRandom().nextDouble() - 0.5) * 16.0;
					
					if (caster.isPassenger())  caster.stopRiding();
					
					Vec3 vec3 = caster.position();
					if (caster.randomTeleport(x, y, z, true)) 
					{
						caster.level().gameEvent(GameEvent.TELEPORT, vec3, Context.of(caster));
			            SoundSource soundSource;
			            SoundEvent soundEvent;
			            if (caster instanceof Fox) 
			            {
			            	soundEvent = SoundEvents.FOX_TELEPORT;
			            	soundSource = SoundSource.NEUTRAL;
			            } 
			            else 
			            {
			            	soundEvent = SoundEvents.CHORUS_FRUIT_TELEPORT;
			            	soundSource = SoundSource.PLAYERS;
			            }

			            caster.level().playSound(null, caster.getX(), caster.getY(), caster.getZ(), soundEvent, soundSource);
			            caster.resetFallDistance();
			            break;
					}
				}
				
				break;
			}
			case SMALL_PROJ:
			{
				Entity target = null;
				double minDist = Double.MAX_VALUE;
				for(Entity entity : spell.caster().level().getEntitiesOfClass(LivingEntity.class, spell.caster().getBoundingBox().expandTowards(Vec3.directionFromRotation(spell.caster().getRotationVector()).multiply(64, 64, 64)))) if(spell.caster() != entity && spell.caster().hasLineOfSight(entity))
				{
					double dist = spell.caster().position().distanceToSqr(entity.position());
					if(dist < minDist)
					{
						target = entity;
						minDist = dist;
					}
				}
				
				for(int i = 0; i < spell.spell().length; i++) spell.spell()[i] = new ShulkerBullet(spell.spell()[i].level(), spell.caster(), target, spell.caster().getDirection().getAxis());
				
				break;
			}
			case LARGE_PROJ:
			{
				for(int i = 0; i < spell.spell().length; i++) spell.spell()[i] = new DragonFireball(spell.spell()[i].level(), spell.caster(), Vec3.directionFromRotation(spell.caster().getRotationVector()));
				
				break;
			}
			default:
			}
			return spell;
		}));
		
		if(gestures != null) gestures(gestures);
	}
	
	private static Spell multiplyGeneric(Spell spell) 
	{
		int length = spell.spell().length;
		Entity entity = spell.spell()[length / 2];
		
		Collector collector = new Collector();
		TagValueOutput output = TagValueOutput.createWithoutContext(collector);
		entity.save(output);
		
		output.store("pickup", AbstractArrow.Pickup.LEGACY_CODEC, AbstractArrow.Pickup.DISALLOWED);
		
		ValueInput input = TagValueInput.create(collector, entity.level().registryAccess(), output.buildResult());
		
		if(length == 1)
		{
			Entity copy1 = EntityType.create(input, entity.level(), EntitySpawnReason.EVENT).get();
			Entity copy2 = EntityType.create(input, entity.level(), EntitySpawnReason.EVENT).get();

			// They set movement to 0 if it's more than 10 blocks >:C
			copy1.setDeltaMovement(entity.getDeltaMovement());
			copy2.setDeltaMovement(entity.getDeltaMovement());

			copy1.setUUID(Mth.createInsecureUUID(copy1.getRandom()));
			copy2.setUUID(Mth.createInsecureUUID(copy2.getRandom()));
			
			Vec3 horizontal = Vec3.directionFromRotation(0, entity.getYRot() + 90);

			copy1.teleportRelative(horizontal.x, horizontal.y, horizontal.z);
			copy2.teleportRelative(-horizontal.x, -horizontal.y, -horizontal.z);
			
			return spell.withSpell(new Entity[] { copy1, entity, copy2 });
		}
		else if(length == 3)
		{
			Entity[] entities = new Entity[9];
			
			for(int i = 0; i < 3; i++)
			{
				entities[i] = EntityType.create(input, entity.level(), EntitySpawnReason.EVENT).get();
				entities[i + 3] = spell.spell()[i];
				entities[i + 6] = EntityType.create(input, entity.level(), EntitySpawnReason.EVENT).get();
				
				entities[i].setDeltaMovement(entity.getDeltaMovement());
				entities[i + 6].setDeltaMovement(entity.getDeltaMovement());

				entities[i].setUUID(Mth.createInsecureUUID(entities[i].getRandom()));
				entities[i + 6].setUUID(Mth.createInsecureUUID(entities[i + 6].getRandom()));

				Vec3 horizontal = Vec3.directionFromRotation(0, entity.getYRot() + 90);
				horizontal = horizontal.multiply(i - 1, i - 1, i - 1);
				Vec3 vertical = Vec3.directionFromRotation(entity.getXRot() + 90, entity.getYRot());

				entities[i].teleportRelative(vertical.x + horizontal.x, vertical.y + horizontal.y, vertical.z + horizontal.z);
				entities[i + 6].teleportRelative(-vertical.x + horizontal.x, -vertical.y + horizontal.y, -vertical.z + horizontal.z);
			}
			
			return spell.withSpell(entities);
		}
		
		int sqrt = (int) Math.sqrt(length);
		int newSide = sqrt + 2;
		int halfSide = newSide / 2;
		Entity[] entities = new Entity[newSide * newSide];
		int padding =  (entities.length - length) / 2;
		int halfPadding =  padding / 2;
		System.arraycopy(spell.spell(), 0, entities, padding, length); //ensure that center arrow is still in the middle of the array

		Vec3 horizontal = Vec3.directionFromRotation(0, entity.getYRot() + 90);
		Vec3 vertical = Vec3.directionFromRotation(entity.getXRot() + 90, entity.getYRot());
		Vec3 shift = Vec3.ZERO.add(horizontal.multiply(halfSide, halfSide, halfSide)).add(vertical.multiply(halfSide, halfSide, halfSide));

		horizontal = horizontal.multiply(-1, -1, -1);
		vertical = vertical.multiply(-1, -1, -1);
		
		for(int i = 0; i < halfPadding; i++)
		{
			entities[i] = EntityType.create(input, entity.level(), EntitySpawnReason.EVENT).get();
			entities[i].setDeltaMovement(entity.getDeltaMovement());
			entities[i].setUUID(Mth.createInsecureUUID(entities[0].getRandom()));
			entities[i].teleportRelative(shift.x, shift.y, shift.z);
			shift = shift.add(horizontal);
		}
		
		for(int i = halfPadding; i < padding; i++)
		{
			entities[i] = EntityType.create(input, entity.level(), EntitySpawnReason.EVENT).get();
			entities[i].setDeltaMovement(entity.getDeltaMovement());
			entities[i].setUUID(Mth.createInsecureUUID(entities[0].getRandom()));
			entities[i].teleportRelative(shift.x, shift.y, shift.z);
			shift = shift.add(vertical);
		}

		horizontal = horizontal.multiply(-1, -1, -1);
		vertical = vertical.multiply(-1, -1, -1);
		
		for(int i = length + padding; i < entities.length - halfPadding; i++)
		{
			entities[i] = EntityType.create(input, entity.level(), EntitySpawnReason.EVENT).get();
			entities[i].setDeltaMovement(entity.getDeltaMovement());
			entities[i].setUUID(Mth.createInsecureUUID(entities[0].getRandom()));
			entities[i].teleportRelative(shift.x, shift.y, shift.z);
			shift = shift.add(horizontal);
		}
		
		for(int i = entities.length - halfPadding; i < entities.length; i++)
		{
			entities[i] = EntityType.create(input, entity.level(), EntitySpawnReason.EVENT).get();
			entities[i].setDeltaMovement(entity.getDeltaMovement());
			entities[i].setUUID(Mth.createInsecureUUID(entities[0].getRandom()));
			entities[i].teleportRelative(shift.x, shift.y, shift.z);
			shift = shift.add(vertical);
		}
		
		return spell.withSpell(entities);
	}

	public void gestures(Map<String, Gesture> gestures)
	{
		for(String name : gestures.keySet())
		{
			if(symbols.containsKey(name)) symbols.get(name).setGesture(gestures.get(name));
		}
	}
	
	public Map<String, Gesture> gestures()
	{
		return symbols.keySet().stream().collect(Collectors.toMap(name -> name, name -> symbols.get(name).getGesture()));
	}
	
	public AbstractSymbol symbol(String name)
	{
		return symbols.get(name);
	}
	
	// Someone will mess something up if this returns the original I FEEL IT IN MY BONES
	public Map<String, AbstractSymbol> symbols()
	{
		return new LinkedHashMap<>(symbols);
	}
	
	public List<Entry<String, AbstractSymbol>> formSymbols()
	{
		return symbols.entrySet().stream().filter(entry -> FORM_SYMBOLS.test(entry.getValue())).collect(Collectors.toList());
	}
	
	public List<Entry<String, AbstractSymbol>> affectAndElementSymbols()
	{
		return symbols.entrySet().stream().filter(entry -> AFFECT_SYMBOLS.or(ELEMENT_SYMBOLS).test(entry.getValue())).collect(Collectors.toList());
	}
}
