package ma.shaur.gsscs.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.entity.projectile.LargeFireball;

@Mixin(LargeFireball.class)
public interface LargeFireballAccessor 
{
	@Accessor("explosionPower")
	public void explosionPower(int explosionPower);
	
	@Accessor("explosionPower")
	public int explosionPower();
}
