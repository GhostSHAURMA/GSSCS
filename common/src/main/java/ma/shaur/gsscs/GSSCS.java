package ma.shaur.gsscs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.architectury.registry.ReloadListenerRegistry;
import ma.shaur.gsscs.events.EventHandler;
import ma.shaur.gsscs.items.GSSCSItems;
import ma.shaur.gsscs.network.NetworkRegistry;
import ma.shaur.gsscs.spells.symbols.Identifier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;

public final class GSSCS 
{
    public static final String MOD_ID = "gsscs";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    
    private static Identifier identifier = new Identifier();

    public static void init() 
    {
    	NetworkRegistry.init();
    	EventHandler.init();
    	
    	ReloadListenerRegistry.register(PackType.SERVER_DATA, identifier, ResourceLocation.fromNamespaceAndPath(MOD_ID, "gestures"));
    
    	GSSCSItems.ITEMS.register();
    }
    
    public static Identifier getIdentifier() 
    {
		return identifier;
	}
}
