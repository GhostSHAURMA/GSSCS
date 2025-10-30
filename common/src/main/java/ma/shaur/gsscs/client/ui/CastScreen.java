package ma.shaur.gsscs.client.ui;

import java.util.ArrayList;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;

import dev.architectury.networking.NetworkManager;
import ma.shaur.gsscs.client.KeyHandler;
import ma.shaur.gsscs.mixin.client.KeyMappingAccessor;
import ma.shaur.gsscs.mixin.client.GuiGraphicsInvoker;
import ma.shaur.gsscs.network.packets.clientbound.ClientNetworkHandler;
import ma.shaur.gsscs.network.packets.serverbound.SpellCastEndPacketPayload;
import ma.shaur.gsscs.network.packets.serverbound.SpellPacketPayload;
import ma.shaur.gsscs.spells.symbols.Recognizer.Point;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;

public class CastScreen extends Screen 
{
	private final static int SPELL_HEIGHT = 120;
	private static long LAST_CLOSED = 0;
	
	private final int backgroundColor = 0x2F1A1A1A;
	private final int outlineColor = 0x300A0A0A;
	private int y = 0;
	private int x = 0;
	private int yMax = 0;
	private int xMax = 0;
	private DynamicTexture spell;
	private ArrayList<Point> points = new ArrayList<>();
	private int lastStoke = -1;
	
	public CastScreen() 
	{
		super(GameNarrator.NO_TITLE);
	}
	
	public static long getLastClosed() 
	{
		return LAST_CLOSED;
	}
	
	@Override
	protected void init() 
	{
		y = height / 20;
		x = width / 20;
		yMax = y * 19;
		xMax = x * 19;
		spell = new DynamicTexture("spell_input_texture", (int) (SPELL_HEIGHT * ((float) ((xMax - x)) / (yMax - y))), SPELL_HEIGHT, true);
		
		spell.upload();
	}
	
	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) 
	{
		if(InputConstants.isKeyDown(minecraft.getWindow(), ((KeyMappingAccessor) KeyHandler.CAST_KEY).key().getValue()))
		{
			((GuiGraphicsInvoker) guiGraphics).invokeSubmitBlit(RenderPipelines.GUI_TEXTURED, spell.getTextureView(), x + 1, y + 1, xMax - 1, yMax - 1, 0, 1.0f, 0, 1.0f, -1);
		}
		else
		{
			minecraft.setScreen(null);
		}
	}
	
	@Override
	public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) 
	{
		guiGraphics.fill(x, y, xMax, yMax, backgroundColor);
		guiGraphics.submitOutline(x, y, xMax - x, yMax - y, outlineColor);
	}
	
	@Override
	public boolean mouseDragged(MouseButtonEvent event, double mouseX, double mouseY) 
	{
		if(event.button() == InputConstants.MOUSE_BUTTON_LEFT && event.x() - mouseX >= x && event.x() - mouseX < xMax && event.y() - mouseY >= y && event.y() - mouseY < yMax)
		{
			float width = xMax - x - 2, height = yMax - y - 2;
			float xRel = (float) (event.x() - x - 1) / width, yRel = (float) (event.y() - y - 1) / height;
			float xPrevRel = (float) (event.x() - mouseX - x - 1) / width, yPrevRel = (float) (event.y() - mouseY - y - 1) / height;
			int tWidth = spell.getPixels().getWidth(), tHeight = spell.getPixels().getHeight();
			
			int x0 = (int) (xPrevRel * tWidth), x1 = (int) (xRel * tWidth), y0 = (int) (yPrevRel * tHeight), y1 = (int) (yRel * tHeight);

			points.add(new Point(x0, y0, ++lastStoke));
			points.add(new Point(x1, y1, lastStoke));
			
			if(!DrawingUtil.line(spell.getPixels(), x0, y0, x1, y1, 0xFF0000FF))
			{
				NetworkManager.sendToServer(new SpellCastEndPacketPayload(false));
				
				return true;
			}
			
			spell.upload();
			
			return true;
		}
		return super.mouseDragged(event, mouseX, mouseY);
	}
	
	@Override
	public boolean mouseReleased(MouseButtonEvent event) 
	{
		if(event.button() == InputConstants.MOUSE_BUTTON_LEFT)
		{
			ClientNetworkHandler.sendPoints(new SpellPacketPayload(points.toArray(Point[]::new)));
		}
		else if(event.button() == InputConstants.MOUSE_BUTTON_RIGHT)
		{
			clearUnrecongised();
		}
		
		return super.mouseReleased(event);
	}

	@Override
	public boolean isPauseScreen() 
	{
		return false;
	}
	
	@Override
	public boolean isMouseOver(double mouseX, double mouseY) 
	{
		return true;
	}
	
	@Override
	public boolean keyPressed(KeyEvent event) 
	{
		return false;
	}
	
	@Override
	public boolean shouldCloseOnEsc() 
	{
		return false;
	}

	@Override
	public void removed() 
	{
		super.removed();
		
		if(spell != null) spell.close();
		
		ClientNetworkHandler.clearQueue();
		NetworkManager.sendToServer(new SpellCastEndPacketPayload(true));
		
		LAST_CLOSED = System.currentTimeMillis();
	}
	
	public void recongised(Point[] points) 
	{
		this.points = new ArrayList<>();
		
		NativeImage pixels = spell.getPixels();
		
		for(int i = 0; i < points.length; i += 2)
		{
			DrawingUtil.line(pixels, (int) points[i].getX(), (int) points[i].getY(), (int) points[i + 1].getX(), (int) points[i + 1].getY(), 0xFF000000, true);
		}

		spell.upload();
	}
	
	private void clearUnrecongised()
	{
		ClientNetworkHandler.clearQueue();
		points = new ArrayList<>();
		NativeImage pixels = spell.getPixels();
		
		for(int x = 0; x < pixels.getWidth(); x++)
		{
			for(int y = 0; y < pixels.getHeight(); y++)
			{
				if(pixels.getPixel(x, y) == 0xFFFF0000) 
				{
					pixels.setPixelABGR(x, y, 0);
				}
			}
		}

		spell.upload();
	}
}
