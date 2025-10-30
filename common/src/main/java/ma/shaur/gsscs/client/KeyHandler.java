package ma.shaur.gsscs.client;

import com.mojang.blaze3d.platform.InputConstants;

import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import ma.shaur.gsscs.client.ui.CastScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public class KeyHandler 
{
	private static final Category KEY_CATEGORY = Category.register(ResourceLocation.parse("gsscs:category"));
	public static final KeyMapping CAST_KEY = new KeyMapping("key.gsscs.cast", InputConstants.Type.KEYSYM, InputConstants.KEY_C, KEY_CATEGORY);
	
	public static void init()
	{
		KeyMappingRegistry.register(CAST_KEY);

		ClientTickEvent.CLIENT_POST.register(KeyHandler::keyPress);
	}
	
	public static void keyPress(Minecraft minecraft)
	{
		while (CAST_KEY.consumeClick())
		{
			if(minecraft.screen == null && System.currentTimeMillis() - CastScreen.getLastClosed() > 1000) minecraft.setScreen(new CastScreen());
		}
	}
}
