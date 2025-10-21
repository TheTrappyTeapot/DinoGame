package component;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

import main.Node;
import scene.Level;

public class WorldMap extends Node {
	
	Level lvl;
	ArrayList<Chunk> chunks = new ArrayList<>();

	public WorldMap(Level lvl, JSONObject config) {
		super(lvl.gp);
		this.lvl = lvl;
		
		configureMap(config);
	}

	private void configureMap(JSONObject config) {
		lvl.getColisionManager().setTileColisionMapSize(config.getInt("chunks_wide") * 16, config.getInt("chunks_high") * 16);
		
		Sprite tileSet = new Sprite(gp, "/tiles/tile_set.png");
		JSONArray chunksConfig = config.getJSONArray("chunks");
		
		for (int i = 0; i < chunksConfig.length(); i++) {
			chunks.add(new Chunk(lvl, tileSet, chunksConfig.getJSONObject(i)));
		}
	}
	
	public void moveBy(int x, int y) {
		for (Chunk chunk : chunks) {
			chunk.moveBy(x, y);
		}
	}

	public void drawAt(Graphics2D g2, int x, int y) {
		for (Chunk chunk : chunks) {
			chunk.drawAt(g2, x, y);
		}
	}
}

class Chunk extends Node {
	
	Sprite image;
	Level lvl;
	int x = 0;
	int y = 0;

	public Chunk(Level lvl, Sprite tileSet, JSONObject config) {
		super(lvl.gp);
		this.lvl = lvl;
		configureChunk(config, tileSet);
	}

	private void configureChunk(JSONObject config, Sprite tileSet) {
		x = config.getInt("x") * gp.tileSize;
		y = config.getInt("y") * gp.tileSize;
		
		JSONArray chunkData = config.getJSONArray("data");
		BufferedImage chunkImage = new BufferedImage(
				16 * gp.tileSize,
				16 * gp.tileSize,
				BufferedImage.TYPE_INT_ARGB
		);
		Graphics2D g2d = chunkImage.createGraphics();
		
		for (int row = 0; row < 16; row++) {
		    for (int column = 0; column < 16; column++) {
		        String[] tileConfig = chunkData.getString(row * 16 + column).strip().split(",");
		        // For each tile in this cell, draw the corresponding subimage
		        for (String tileTypeConfig : tileConfig) {
		            int first = Character.getNumericValue(tileTypeConfig.charAt(0));
		            int second = Character.getNumericValue(tileTypeConfig.charAt(1));
		            
		            g2d.drawImage(
		            	tileSet.getSubImage(first * 16, second * 16, 16, 16),
		                column * 16,
		                row * 16,
		                null
		            );
		            
		            // Add collision tiles if necessary
		            if (first == 0 && (second == 1 || second == 2 || second == 3)) {
		                lvl.getColisionManager().addTile(column + (x / gp.tileSize), row + (y / gp.tileSize));
		            }
		        }
		    }
		}
		
		g2d.dispose();
		
		image = new Sprite(gp, chunkImage);
	}
	
	public void moveBy(int x, int y) {
		this.x += x;
		this.y += y;
	}

	public void drawAt(Graphics2D g2, int cameraX, int cameraY) {
		int screenX = x - cameraX + (gp.screenWidth / 2) - (gp.tileSize / 2);
		int screenY = y - cameraY + (gp.screenHeight / 2) - (gp.tileSize / 2);
		g2.drawRect(screenX, screenY, 16 * gp.tileSize, 16 * gp.tileSize);
		image.drawAt(g2, screenX, screenY);
	}
}