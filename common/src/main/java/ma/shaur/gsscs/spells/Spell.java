package ma.shaur.gsscs.spells;

import java.util.function.Function;

import org.jetbrains.annotations.Nullable;

import ma.shaur.gsscs.spells.symbols.ElementSymbol;
import ma.shaur.gsscs.spells.symbols.FormSymbol;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Welcome! Welcome to "nested lambda expression call stack: the game"!
 */
public record Spell(LivingEntity caster, FormSymbol formSymbol, Function<Spell, Spell> affects, int mutations, @Nullable Entity... spell)
{	
	public Spell object(FormSymbol formSymbol)
	{
		return new Spell(caster, formSymbol, affects, 1 + mutations, spell);
	}
	
	public Spell affect(Function<Spell, Spell> affect)
	{
		return new Spell(caster, formSymbol, affects.andThen(affect), 1 + mutations, spell);
	}
	
	public Spell withSpell(@Nullable Entity... spell)
	{
		return new Spell(caster, formSymbol, affects, mutations, spell);
	}
	
	public void cast(ElementSymbol element)
	{
		Spell affected = affects.compose(element).compose(formSymbol).apply(this);
		
		if(affected.objectType() != ObjectType.CASTER) for(Entity entity : affected.spell) caster.level().addFreshEntity(entity);
		else ;
	}
	
	public ObjectType objectType()
	{
		return formSymbol == null ? ObjectType.INVALID : formSymbol.objectType();
	}
	
	public enum ObjectType
	{
		INVALID(null),
		CASTER(caster -> caster),
		SMALL_PROJ(caster -> initVelocity(caster, new Arrow(caster.level(), caster, ItemStack.EMPTY, null))),
		LARGE_PROJ(caster -> initVelocity(caster, new ThrownTrident(caster.level(), caster, ItemStack.EMPTY))),
		BLOCK(null);
		
		private final EntityFactory<? extends Entity> defaultMaker;
		
		private ObjectType(EntityFactory<? extends Entity> defaultMaker) 
		{
			this.defaultMaker = defaultMaker;
		}
		
		public Entity createEntity(LivingEntity caster)
		{
			return defaultMaker == null ? null :  defaultMaker.create(caster);
		}
		
		private static Entity initVelocity(LivingEntity caster, Projectile projectile)
		{
			Vec3 look = Vec3.directionFromRotation(caster.getXRot(), caster.getYRot());
			projectile.setXRot(caster.getXRot());
			projectile.setYRot(caster.getYRot());
			projectile.setDeltaMovement(look.multiply(3, 3, 3));
			return projectile;
		}
	}
	
	private static interface EntityFactory<T extends Entity>
	{
		T create(LivingEntity caster);
	}
}
