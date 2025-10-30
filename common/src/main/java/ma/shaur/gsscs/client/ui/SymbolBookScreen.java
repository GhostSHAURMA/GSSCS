package ma.shaur.gsscs.client.ui;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;

import ma.shaur.gsscs.GSSCS;
import ma.shaur.gsscs.mixin.client.GuiGraphicsInvoker;
import ma.shaur.gsscs.spells.symbols.AbstractSymbol;
import ma.shaur.gsscs.spells.symbols.AffectSymbol;
import ma.shaur.gsscs.spells.symbols.ElementSymbol;
import ma.shaur.gsscs.spells.symbols.FormSymbol;
import ma.shaur.gsscs.spells.symbols.Recognizer.Gesture;
import ma.shaur.gsscs.spells.symbols.Recognizer.Point;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

public class SymbolBookScreen extends Screen 
{
	private static final int BACKGROUND_TEXTURE_WIDTH = 256;
	private static final int BACKGROUND_TEXTURE_HEIGHT = 256;
	private static final int IMAGE_WIDTH = 192;
	private static final int IMAGE_HEIGHT = 192;
	private static final int CONTENT_WIDTH = 108;
	private static final int CONTENT_HEIGHT = 108;
	public static final ResourceLocation BACKGROUND_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/book.png");

	private PageButton forwardButton;
	private PageButton backButton;
	private int currentPage;
	private Map<String, AbstractSymbol> symbols = GSSCS.getIdentifier().symbols();
	private List<AbstractWidget> pageWidgets = new ArrayList<>();
	private String currentSymbol;
	private Float distance = Float.POSITIVE_INFINITY;
	private Component title = Component.translatable("gsscs.guide_book.view.title");
	private Component text = Component.translatable("gsscs.guide_book.view.text");
	
	public SymbolBookScreen() 
	{
		super(Component.translatable("gsscs.guide_book.view.title"));
	}
	
	@Override
	protected void init() 
	{
		int start = (this.width - IMAGE_WIDTH) / 2;
		forwardButton = (PageButton) addRenderableWidget(new PageButton(start + 116, 174, true, this::nextPage, true));
		backButton = (PageButton) addRenderableWidget(new PageButton(start + 43, 174, false, this::previousPage, true));

		setPage(0);
	}

	private void previousPage(@Nullable Button button) 
	{
		setPage(currentPage - 1);
	}

	private void nextPage(@Nullable Button button) 
	{
		setPage(currentPage + 1);
	}
	
	private void setPage(int page)
	{
		if(page < 0 || page > symbols.size()) return;
		
		currentPage = page;
		blankPage();
		
		int start = (width - IMAGE_WIDTH) / 2 + (IMAGE_WIDTH - CONTENT_WIDTH) / 2;
		if(page != 0)
		{
			Iterator<String> symbolSet = symbols.keySet().iterator();
			currentSymbol = symbolSet.next();
			for(int i = 0; i < page - 1; i++) currentSymbol = symbolSet.next();
			
			addPageVidget(new SymbolDrawboard(start, 47, CONTENT_WIDTH, CONTENT_HEIGHT, symbols.get(currentSymbol)));
			
			String key = switch(symbols.get(currentSymbol))
			{
			case FormSymbol symbol:
				yield "gsscs.guide_book.view.form_symbol";
			case AffectSymbol symbol:
				yield "gsscs.guide_book.view.affect_symbol";
			case ElementSymbol symbol:
				yield "gsscs.guide_book.view.elment_symbol";
			default:
				yield "gsscs.guide_book.view.symbol";
			};
			addPageVidget(new MultiLineTextWidget(start, 17, Component.translatable(key, currentSymbol).append(Component.literal("\n")).append(Component.translatable("gsscs.guide_book.view.distance", Float.toString(distance))), font).setMaxWidth(CONTENT_WIDTH).setMaxRows(3));
		}
		else currentSymbol = "";
		
		updatePageButtons();
	}

	private void updatePageButtons() 
	{
		backButton.visible = currentPage > 0;
		forwardButton.visible = currentPage < symbols.size();
	}
	
	private void blankPage()
	{
		distance = Float.MAX_VALUE;
		pageWidgets.forEach(widget ->
		{
			if(widget instanceof SymbolDrawboard drawboard)
			{
				if(drawboard.background != null) drawboard.background.close();
				if(drawboard.drawn != null) drawboard.drawn.close();
			}
		});
		pageWidgets.forEach(this::removeWidget);
		pageWidgets.clear();
	}

	/**
	 * Adding widgets to current page. They will be erased on {@link #setPage(int)} <br>
	 * Order matters because {@link #distance} needs to update first in {@link #mouseReleased(MouseButtonEvent)} <br>
	 * This is a bug BUT it's a placeholder so I don't care.
	 * @param widget to add
	 */
	private void addPageVidget(AbstractWidget widget)
	{
		pageWidgets.add(widget);
		addRenderableWidget(widget);
	}
	
	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) 
	{
		int start = (width - IMAGE_WIDTH) / 2 + (IMAGE_WIDTH - CONTENT_WIDTH) / 2;
		if(currentPage == 0)
		{
			int top = 17;
			List<FormattedCharSequence> formated = font.split(title, CONTENT_WIDTH);
			for(int i = 0; i < formated.size(); i++)
			{
				FormattedCharSequence seq = formated.get(i);
				guiGraphics.drawString(font, seq, start + CONTENT_WIDTH / 2 - font.width(seq) / 2, top, 0xFF000000, false);
				top += 9;
			}
			top += 9;
			formated = font.split(text, CONTENT_WIDTH);
			for(int i = 0; i < formated.size(); i++)
			{
				FormattedCharSequence seq = formated.get(i);
				guiGraphics.drawString(font, seq, start, top, 0xFF000000, false);
				top += 9;
			}
			//title.render(guiGraphics, Align.CENTER, start + CONTENT_WIDTH / 2, 17, 9, false, 0xFFEEEEEE);
			//text.render(guiGraphics, Align.LEFT, start, 17 + (1 + title.getLineCount()) * 9, 9, false, 0xFFEEEEEE);
		}
		super.render(guiGraphics, mouseX, mouseY, partialTick);
	}

	public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) 
	{
		super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
	    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND_LOCATION, (this.width - IMAGE_WIDTH) / 2, 2, 0.0F, 0.0F, IMAGE_WIDTH, IMAGE_HEIGHT, BACKGROUND_TEXTURE_WIDTH, BACKGROUND_TEXTURE_HEIGHT);
	}
	
	@Override
	public boolean mouseReleased(MouseButtonEvent event) 
	{
		for(AbstractWidget widget : pageWidgets) 
		{
			// It wasn't feeding the released event to the widget I should prob look into it later FIXME
			if(event.button() == InputConstants.MOUSE_BUTTON_LEFT)
			{
				// This is unintelligible cuz I have to have fun somehow
				if(widget instanceof SymbolDrawboard drawboard) try
				{
					distance  = GSSCS.getIdentifier().distance(new Gesture(drawboard.points.toArray(Point[]::new)), drawboard.symbol.getGesture());
					if (drawboard.symbol instanceof FormSymbol)
					{
						if(distance < 8) drawboard.recongised(drawboard.points.toArray(Point[]::new));
					}
					else if(distance < 16) drawboard.recongised(drawboard.points.toArray(Point[]::new));
				} catch (NullPointerException | ArrayIndexOutOfBoundsException e) { }
				else if(widget instanceof MultiLineTextWidget stringWidget)
				{
					String key = switch(symbols.get(currentSymbol))
					{
					case FormSymbol symbol:
						yield "gsscs.guide_book.view.form_symbol";
					case AffectSymbol symbol:
						yield "gsscs.guide_book.view.affect_symbol";
					case ElementSymbol symbol:
						yield "gsscs.guide_book.view.element_symbol";
					default:
						yield "gsscs.guide_book.view.symbol";
					};
					stringWidget.setMessage(Component.translatable(key, currentSymbol).append(Component.literal("\n")).append(Component.translatable("gsscs.guide_book.view.distance", Float.toString(distance))));
				}
			}
			else if(event.button() == InputConstants.MOUSE_BUTTON_RIGHT)
			{
				if(widget instanceof SymbolDrawboard drawboard) drawboard.clearInput();
			}
		}
		
		return super.mouseReleased(event);
	}
	
	private static class SymbolDrawboard extends AbstractWidget
	{
		private final AbstractSymbol symbol;
		private DynamicTexture background;
		private DynamicTexture drawn;
		private ArrayList<Point> points = new ArrayList<>();
		private int lastStoke = -1;
		
		public SymbolDrawboard(int x, int y, int width, int height, AbstractSymbol symbol) 
		{
			super(x, y, width, height, CommonComponents.EMPTY);
			this.symbol = symbol;

			drawn = new DynamicTexture("guide_input_texture", width, height, true);
			drawn.upload();

			background = new DynamicTexture("guide_background_texture", width, height, true);

			NativeImage pixels = background.getPixels();
			pixels.fillRect(0, 0, width, height, 0x2F1A1A1A);
			Point[] points = symbol.getGesture().getPoints();
			for(int i = 0; i < points.length; i += 2) // I spent way too much time trying to make this look ok-enough
			{
				DrawingUtil.line(pixels, 1 + (int) ((points[i].getX() + 0.5f) * (width - 2)), 1 + (int) ((points[i].getY() + 0.5f) * (height - 2)), 1 + (int) ((points[i + 1].getX() + 0.5f) * (width - 2)), 1 + (int) ((points[i + 1].getY() + 0.5f) * (height - 2)), 0x900A0A0A, true);
			}
			
			background.upload();
		}
		
		@Override
		public boolean mouseDragged(MouseButtonEvent event, double mouseX, double mouseY) 
		{
			if(event.button() == InputConstants.MOUSE_BUTTON_LEFT && event.x() - mouseX >= getX() && event.x() - mouseX < getX() + width && event.y() - mouseY >= getY() && event.y() - mouseY < getY() + height)
			{
				float xRel = (float) ((event.x() - getX()) / width), yRel = (float) ((event.y() - getY()) / height);
				float xPrevRel = (float) ((event.x() - getX() - mouseX) / width), yPrevRel = (float) ((event.y() - getY() - mouseY) / height);
				int tWidth = drawn.getPixels().getWidth(), tHeight = drawn.getPixels().getHeight();
				
				int x0 = (int) (xPrevRel * tWidth), x1 = (int) (xRel * tWidth), y0 = (int) (yPrevRel * tHeight), y1 = (int) (yRel * tHeight);

				points.add(new Point(x0, y0, ++lastStoke));
				points.add(new Point(x1, y1, lastStoke));
				
				DrawingUtil.line(drawn.getPixels(), x0, y0, x1, y1, 0xFF0000FF, true);
				
				drawn.upload();
				
				return true;
			}
			return super.mouseDragged(event, mouseX, mouseY);
		}

		@Override
		protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) 
		{
			((GuiGraphicsInvoker) guiGraphics).invokeSubmitBlit(RenderPipelines.GUI_TEXTURED, background.getTextureView(), getX(), getY(), getX() + width, getY() + height, 0, 1.0f, 0, 1.0f, -1);
			((GuiGraphicsInvoker) guiGraphics).invokeSubmitBlit(RenderPipelines.GUI_TEXTURED, drawn.getTextureView(), getX(), getY(), getX() + width, getY() + height, 0, 1.0f, 0, 1.0f, -1);
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) 
		{
			
		}
		
		public void recongised(Point[] points) 
		{
			this.points = new ArrayList<>();
			
			NativeImage pixels = drawn.getPixels();
			
			for(int i = 0; i < points.length; i += 2)
			{
				DrawingUtil.line(pixels, (int) points[i].getX(), (int) points[i].getY(), (int) points[i + 1].getX(), (int) points[i + 1].getY(), 0xFF000000, true);
			}

			 drawn.upload();
		}
		
		private void clearInput()
		{
			points = new ArrayList<>();
			
			NativeImage pixels = drawn.getPixels();
			pixels.fillRect(0, 0, pixels.getWidth(), pixels.getHeight(), 0x0);
			drawn.upload();
		}
	}
}
