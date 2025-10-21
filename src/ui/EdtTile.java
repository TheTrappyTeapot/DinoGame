package ui;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;

import org.json.JSONException;
import org.json.JSONObject;

import component.AnimatedSprite;
import component.Pair;
import component.Sprite;
import component.Vector;
import main.GamePanel;
import system.UserInterface;


// CLASS NOTES:
// ArrayList<Sprite> images stores Sprites where images[0] is behind images[1]

public class EdtTile extends UIPanel {
	
	private ArrayList<Sprite> images = new ArrayList<>();
	private Boolean hidden = false;

	public EdtTile(GamePanel gp, UserInterface ui, int layer, int x, int y, int width, int height) {
		super(gp, ui, layer, x, y, width, height);
		
	}
	
	public EdtTile(GamePanel gp, UserInterface ui, int layer, int x, int y) {
		super(gp, ui, layer, x, y, gp.tileSize, gp.tileSize);
		
	}
	
	public EdtTile (EdtTile other) {
		super(other.gp, other.ui, other.layer + 0, other.x + 0, other.y + 0, other.gp.tileSize, other.gp.tileSize);
	    for (Sprite image : other.images) {
	    	this.images.add(new Sprite(image));
	    }
	    this.name = other.name;
	}
	
	public void clear() {
		images.clear();
	}
	
	public String[] getTileLayerNames() {
		String[] names = new String[images.size()];
		for (int i = 0; i < images.size(); i++) {
			names[i] = images.get(i).getName();
		}
		return names;
	}
	
	public String getTileConfig(String[][] tileNames) {
		String config = "";
		String[] layerNames = getTileLayerNames();
		
		int i = 0;
		int j = 0;
		
		// 100% t0otarlly epic effisianshy
		for (String layerName : layerNames) {
			for (String[] row : tileNames) {
				for (String name : row) {
					try {
						if (name.equals(layerName)) {
							config += (String.valueOf(j) + String.valueOf(i) + ",");
						}
					} catch (NullPointerException e) {
						// Diddy don't care 
					}
					j++;
				}
				j = 0;
				i++;
			}
			j = 0;
			i = 0;
		}
		
	    if (config.endsWith(",")) {
	    	config = config.substring(0, config.length() - 1); // Remove last comma
	    }
	    
	    if (config.equals("")) {
	    	config = "00";
	    }
		
		return config;
	}

	public void addImage(String name, BufferedImage newImage) {
		
		for (Sprite image : images) {
			if (image.getName() != null) {
				if (image.getName().equals(name)) {
					return;
				}
			}
		}
		
		Sprite instance = new Sprite(gp, newImage);
		instance.setName(name);
		
		images.add(instance);
	}
	
	public ArrayList<Sprite> getAllLayers() {
		return images;
	}
	
	public void addImage(Pair<String, BufferedImage> pair) {
		addImage(pair.t(), pair.u());
	}
	
	public void moveBy(Vector veiwPoint) {
		this.x += veiwPoint.getX();
		this.y += veiwPoint.getY();
	}
	
	public void moveBy(int x, int y) {
		this.x += x;
		this.y += y;
	}
	
	public void hide() {hidden = true;}
	public void show() {hidden = false;}
	
	public void draw(Graphics2D g2) {
		if (hidden) {
			return;
		}
		for (Sprite image : images) {
			image.drawAt(g2, x, y);
		}
	}
	
	public void drawAt(Graphics2D g2, int x, int y) {
		if (hidden) {
			return;
		}
		for (Sprite image : images) {
			image.drawAt(g2, x, y);
		}
	}

	public void drawAtPosWidthAlpha(Graphics2D g2, int x, int y, float alpha) {
		if (hidden) {
			return;
		}
		for (Sprite image : images) {
			image.setTransparency(alpha);
			image.drawAt(g2, x, y);
			image.setTransparency(1f);
		}
	}
}
