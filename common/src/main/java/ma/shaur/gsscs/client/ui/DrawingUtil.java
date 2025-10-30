package ma.shaur.gsscs.client.ui;

import com.mojang.blaze3d.platform.NativeImage;

public class DrawingUtil 
{
	public static boolean line(NativeImage pixels, int x0, int y0, int x1, int y1, int color) 
	{
		return line(pixels, x0, y0, x1, y1, color, false);
	}
	
	public static boolean line(NativeImage pixels, int x0, int y0, int x1, int y1, int color, boolean force) 
	{
	    boolean steep = Math.abs(y1 - y0) > Math.abs(x1 - x0);

	    if (steep) 
	    {
	    	x0 = x0 ^ y0;
	    	y0 = x0 ^ y0;
	    	x0 = x0 ^ y0;
	        
	    	x1 = x1 ^ y1;
	    	y1 = x1 ^ y1;
	    	x1 = x1 ^ y1;
	    }

	    if (x0 > x1) 
	    {
	    	x0 = x0 ^ x1;
	    	x1 = x0 ^ x1;
	    	x0 = x0 ^ x1;
	        
	    	y0 = y0 ^ y1;
	    	y1 = y0 ^ y1;
	    	y0 = y0 ^ y1;
	    }

	    int height = steep ? pixels.getWidth() : pixels.getHeight();
	    int width = steep ? pixels.getHeight() : pixels.getWidth();
	    int dx = x1 - x0;
	    int dy = Math.abs(y1 - y0);
	    int error = dx / 2;
	    int ystep = (y0 < y1) ? 1 : -1;
	    int y = y0;

	    for (int x = x0; x <= x1; ++x) 
	    {
        	if(x >= 0 && x < width && y >= 0 && y < height)
        	{
		        if (steep) 
		        {
		        	if(!force && pixels.getPixel(y, x) == 0xFF000000) return false;
		        	pixels.setPixelABGR(y, x, color);
		        } 
		        else 
		        {
		        	if(!force && pixels.getPixel(x, y) == 0xFF000000) return false;
		        	pixels.setPixelABGR(x, y, color);
		        }
        	}

	        error -= dy;

	        if (error < 0) 
	        {
	            y += ystep;
	            error += dx;
	        }
	    }
	    
	    return true;
	}

}
