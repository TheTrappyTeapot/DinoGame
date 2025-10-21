package component;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import main.GamePanel;
import main.Node;

public class Sprite extends Node {
	
	String filePath = "";
	BufferedImage image;
	private int originalWidth;
	private int originalHeight;
	private int width;
	private int height;
	private int scale = 1;
	private Boolean hidden = false;
	private AlphaComposite alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f);
	
	public Sprite(GamePanel gp, Object image) {
		super(gp);
		
		scale = gp.scale;
		
		setImage(image);
	}
	
	public Sprite(Sprite other) {
		super(other.gp);
		
		setName(other.name);
		
		scale = gp.scale;
		
		setImage(other.image);
	}

	public void setImage(Object image) {
		
		BufferedImage loadedImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		
		try {
			loadedImage = ImageIO.read(getClass().getResourceAsStream((String) image));
			this.filePath = (String) image;
		} catch (ClassCastException e) {
			loadedImage = (BufferedImage) image;
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		if (loadedImage.getType() != BufferedImage.TYPE_INT_ARGB) {
			BufferedImage convertedImage = new BufferedImage(
					loadedImage.getWidth(),
	                loadedImage.getHeight(),
	                BufferedImage.TYPE_INT_ARGB);
	        Graphics2D g2d = convertedImage.createGraphics();
	        g2d.drawImage(loadedImage, 0, 0, null);
	        g2d.dispose();
	        this.image = convertedImage;
	    } else {
	        this.image = loadedImage;
	    }
		
		originalWidth = this.image.getWidth();
		originalHeight = this.image.getHeight();
		width = originalWidth;
		height = originalHeight;
	}
	
	public void flipHorizontally() {
		if (image == null) return;

		BufferedImage flipped = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2d = flipped.createGraphics();

		// Flip the image horizontally
		g2d.drawImage(image, image.getWidth(), 0, -image.getWidth(), image.getHeight(), null);
		g2d.dispose();

		this.image = flipped;
	}
	
	public void setScale(int scale) {this.scale = scale;}
	public int getScale() {return scale;}
	
	public void setWidth(int width) {this.width = width;}
	public int getWidth() {return width;}
	public int getScaledWidth() {return getWidth() * scale;}
	
	public void setHeight(int height) {this.height = height;}
	public int getHeight() {return height;}
	public int getScaledHeight() {return getHeight() * scale;}
	
	public void hide() {hidden = true;}
	public void show() {hidden = false;}
	public boolean isHidden() {return hidden;}
	
	public void setTransparency(float alpha) {
		alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha);
	}
	
	public Sprite getSubSprite(int x, int y, int width, int height) {
		return new Sprite(gp, image.getSubimage(x, y, width, height));
	}
	public BufferedImage getSubImage(int x, int y, int width, int height) {
		return image.getSubimage(x, y, width, height);
	}
	public BufferedImage getSubImage(Rectangle area) {
		//System.out.println(area.x+" "+area.y+" "+area.width+" "+area.height);
		return image.getSubimage(area.x, area.y, area.width, area.height);
	}
	
	public BufferedImage getImage() {return image;}
	
	public void draw(Graphics2D g2) {
		
		if (!hidden) {
			g2.setComposite(alphaComposite);
			g2.drawImage(image, 0, 0, originalWidth * scale, originalHeight * scale, null);
		}
	}
	
	public void drawAt(Graphics2D g2, float screenX, float screenY) {
		
		if (!hidden) {
			g2.setComposite(alphaComposite);
			g2.drawImage(image, (int) screenX, (int) screenY, originalWidth * scale, originalHeight * scale, null);
		}
	}
}
