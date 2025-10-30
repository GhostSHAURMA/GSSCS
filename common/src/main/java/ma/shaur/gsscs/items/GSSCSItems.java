package ma.shaur.gsscs.items;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import ma.shaur.gsscs.GSSCS;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class GSSCSItems 
{
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(GSSCS.MOD_ID, Registries.ITEM);
	
	public static final RegistrySupplier<Item> GUIDE_BOOK = ITEMS.register("guide_book", () -> new GuideBookItem(new Item.Properties().setId(ResourceKey.create(ITEMS.getRegistrar().key(), ResourceLocation.fromNamespaceAndPath(GSSCS.MOD_ID, "guide_book"))).stacksTo(1)));
}
