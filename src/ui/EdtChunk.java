package ui;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Collection;

import org.json.JSONArray;
import org.json.JSONObject;

import component.Sprite;
import component.Vector;
import main.GamePanel;
import system.UserInterface;

public class EdtChunk extends UIPanel {
	
	private EdtTile[][] tiles;
	private JSONObject config;
	
	public EdtChunk(GamePanel gp, UserInterface ui, int layer) {
		super(gp, ui, layer, 0, 0, gp.tileSize * 16, gp.tileSize * 16);
	}
	
	public void loadBlankChunk() {
		// Build all the EdtTiles
		tiles = new EdtTile[16][16];
		
		for (int y = 0; y < 16; y++) {
			for (int x = 0; x < 16; x++) {
				tiles[y][x] = new EdtTile(gp, ui, layer, this.x + (x * gp.tileSize), this.y + (y * gp.tileSize), gp.tileSize, gp.tileSize);
			}
		}
	}
	
	public void loadChunk(JSONObject chunkConfig, Sprite tileSet, String[][] tileNames) {
		
		// Set this chunk's config to chunkConfig
		config = chunkConfig;
		
		// Get chunkData from config
		JSONArray chunkData = config.getJSONArray("data");
		
		// Build all the EdtTiles
		tiles = new EdtTile[16][16];
		
		for (int y = 0; y < 16; y++) {
			for (int x = 0; x < 16; x++) {
				// Create an instance of EdtTile
				EdtTile tile = new EdtTile(gp, ui, layer, this.x + (x * gp.tileSize), this.y + (y * gp.tileSize), gp.tileSize, gp.tileSize);
				
				// Get tileData from chunkData by calculating tileIndex
				int tileIndex = x + (y * 16);
				String[] tileData = chunkData.getString(tileIndex).split(",");
				
				// Add subImages from tileSet to this tile instance
				for (int i = 0; i < tileData.length; i++) {
					
					// Get imageSetPos for this tileData element
					int imageSetX = Integer.parseInt(tileData[i].substring(0, 1));
					int imageSetY = Integer.parseInt(tileData[i].substring(1, 2));
					
					// Get subImage from tileSet then get image name from tileNames and add to tile's list of images
					tile.addImage(tileNames[imageSetY][imageSetX], tileSet.getSubImage(imageSetX * 16, imageSetY * 16, 16, 16));
				}
				
				// Add this tile instance
				tiles[y][x] = tile;
			}
		}
	}
	
	public JSONObject getUpdatedJSON(String[][] tileNames) {
		JSONObject chunkConfig = new JSONObject();
		
		chunkConfig.put("width", 16);
		chunkConfig.put("height", 16);
		
		JSONArray chunkData = new JSONArray();
		for (EdtTile[] row : tiles) {
			for (EdtTile tile : row) {
				chunkData.put(tile.getTileConfig(tileNames));
			}
		}
		
		chunkConfig.put("data", chunkData);
		
		return chunkConfig;
	}
	
	public void moveBy(Vector veiwPoint) {
		for (EdtTile[] row : tiles) {
			for (EdtTile tile : row) {
				tile.moveBy(veiwPoint);
			}
		}
		this.x += veiwPoint.getX();
		this.y += veiwPoint.getY();
	}
	
	public void moveBy(int x, int y) {
		for (EdtTile[] row : tiles) {
			for (EdtTile tile : row) {
				tile.moveBy(x, y);
			}
		}
		this.x += x;
		this.y += y;
	}
	
	public EdtTile[][] getTiles() {
		return tiles;
	}
	
	public void draw(Graphics2D g2) {
		for (EdtTile[] row : tiles) {
			for (EdtTile tile : row) {
				tile.draw(g2);
			}
		}
	}
}
