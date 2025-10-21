package menu;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import component.AnimatedSprite;
import component.Pair;
import component.Sprite;
import component.Vector;
import main.GamePanel;
import system.UserInterface;
import ui.EdtChunk;
import ui.EdtEntity;
import ui.EdtGoomba;
import ui.EdtTile;
import ui.UIPanel;

public class MapEditor extends UIPanel {
	
	private EdtChunk[][] chunks;
	private AnimatedSprite newChunkImage;
	private JSONObject config;
	private String configDirectory;
	private String[][] tileNames;
	private ArrayList<EdtEntity> entities = new ArrayList<>();
	
	public MapEditor(GamePanel gp, UserInterface ui, int layer) {
		super(gp, ui, layer, 0, 0, 0, 0);
	}
	
	public void loadMap(String configDirectory) {
		
		// Load config
		try {
			config = new JSONObject(new String(Files.readAllBytes(Paths.get("C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\maps\\test.json"))));
		} catch (JSONException | IOException e) {
			e.printStackTrace();
			System.out.println("Failed to load JSON");
			return;
		}
		
		// Instantiate tileSet Sprite
		Sprite tileSet = new Sprite(gp, "/tiles/tile_set.png");
		
		// Instantiate tileNames 2DArray
		tileNames = new String[tileSet.getHeight() / 16][tileSet.getWidth() / 16];
		for (String[] row : tileNames) {
			for (String tileName : row) {
				tileName = "none";
			}
		}
		
		// Load items config to add items to tileNames
		JSONArray itemsConfig;
		try {
			itemsConfig = new JSONArray(new String(Files.readAllBytes(Paths.get(
					"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\item_configs\\all_items.json"
					))));
		} catch (JSONException | IOException e) {
			e.printStackTrace();
			System.out.println("Failed to load chunk JSON");
			return;
		}
		
		// Add items from tileNameConfig to tileNames
		for (int i = 0; i < itemsConfig.length(); i++) {
			JSONObject item = itemsConfig.getJSONObject(i);
			if (item.getString("image_set").equals("/tiles/tile_set.png")) {
				tileNames[item.getInt("ISY")][item.getInt("ISX")] = item.getString("name");
			}
		}
		
		// Define map width and height 
		int width = config.getInt("chunks_wide");
		int height = config.getInt("chunks_high");
		
		// Instantiate 2d chunk array and get JSONArray of chunks
		chunks = new EdtChunk[height][width];
		JSONArray chunksData = config.getJSONArray("chunks");
		
		// Add chunks to array
		for (int i = 0; i < height; i++) {
			for (int j = 0; j < width; j++) {
				EdtChunk chunk = new EdtChunk(gp, ui, layer);
				chunk.loadChunk(chunksData.getJSONObject(j + (i * width)), tileSet, tileNames);
				chunk.moveBy(j * 16 * gp.tileSize, i * 16 * gp.tileSize);
				chunks[i][j] = chunk;
			}
		}
		
		// Setup map editor collision area 
		setColisionArea(width * (gp.tileSize * 16), height * (gp.tileSize * 16));
		
		// Load entities
		JSONArray entitiesData = config.getJSONArray("entities");
		
		for (int i = 0; i < entitiesData.length(); i++) {
			JSONObject entityConfig = entitiesData.getJSONObject(i);
			
			EdtEntity instance;
			
			
			if (entityConfig.getString("type").equals("goomba")) {
				instance = new EdtGoomba(gp, ui, 0, entityConfig.getInt("x") * gp.tileSize, entityConfig.getInt("y") * gp.tileSize);
				((EdtGoomba) instance).setDirection(entityConfig.getString("direction"));
				entities.add(instance);
				System.out.println("huh");
			}
		}
	}
	
	public void save() {
		
		// Create JSONObject for saving data
	    JSONObject saveConfig = new JSONObject();
	    
	    try {
	    	// Save general level data
	    	saveConfig.put("name", config.getString("name"));
	    	saveConfig.put("current_level_ID", config.getString("current_level_ID"));
	    	saveConfig.put("next_level_ID", config.getString("next_level_ID"));
	    	saveConfig.put("chunks_wide", chunks[0].length);
	    	saveConfig.put("chunks_high", chunks.length);
	    	saveConfig.put("tile_set", config.getString("tile_set"));
	    	
	    	// Get chunk JSONs
	    	JSONArray chunksArray = new JSONArray();
	    	
	    	for (int row = 0; row < chunks.length; row++) {
	            for (int col = 0; col < chunks[0].length; col++) {
	                JSONObject chunkConfig = chunks[row][col].getUpdatedJSON(tileNames);

	                chunkConfig.put("x", col * 16);
	                chunkConfig.put("y", row * 16);

	                chunksArray.put(chunkConfig);
	            }
	        }
	    	
	    	// Save chunksArray to saveConfig
	    	saveConfig.put("chunks", chunksArray);
	    	
	    	// Save entities
	    	JSONArray entitiesArray = new JSONArray();
	    	
	    	for (EdtEntity entity : entities) {
	    		JSONObject entityConfig = new JSONObject();
	    		entityConfig.put("type", entity.getType());
	    		int x = entity.x - this.x;
	    		int y = entity.y - this.y;
	    		x = (x - (x % gp.tileSize)) / gp.tileSize;
	    		y = (y - (y % gp.tileSize)) / gp.tileSize;
	    		entityConfig.put("x", x);
	    		entityConfig.put("y", y);
	    		
	    		if (entity.getType().equals("goomba")) {
	    			entityConfig.put("direction", ((EdtGoomba) entity).getDirection());
	    		}
	    		
	    		entitiesArray.put(entityConfig);
	    	}
	    	saveConfig.put("entities", entitiesArray);
	    
			// Save to file
			Files.write(Paths.get("C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\maps\\test.json"), saveConfig.toString(4).getBytes());
			
		} catch (JSONException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public void addNewChunk(String direction) {
		
		EdtChunk[][] newChunks = chunks;
		
		if (direction.equals("left")) {
			newChunks = new EdtChunk[chunks.length][chunks[0].length + 1];
			
			x -= 16 * gp.tileSize;
			
			for (int row = 0; row < chunks.length; row++) {
				EdtChunk firstChunk = new EdtChunk(gp, ui, layer);
				firstChunk.loadBlankChunk();
				firstChunk.moveBy(x, y + (row * 16 * gp.tileSize));
				newChunks[row][0] = firstChunk;
				
			    // Copy over all existing chunks
			    for (int column = 1; column <= chunks[0].length; column++) {
			        if (column - 1 < chunks[0].length) {
			            EdtChunk chunk = chunks[row][column - 1];
			            chunk.setPos(x + (column * 16 * gp.tileSize), y + (row * 16 * gp.tileSize));
			            newChunks[row][column] = chunk;
			        }
			    }
			}
			
			chunks = newChunks;
		}
		if (direction.equals("right")) {
			newChunks = new EdtChunk[chunks.length][chunks[0].length + 1];
			
			for (int row = 0; row < chunks.length; row++) {
				EdtChunk firstChunk = new EdtChunk(gp, ui, layer);
				firstChunk.loadBlankChunk();
				firstChunk.moveBy(x + ((chunks[0].length) * 16 * gp.tileSize), y + (row * 16 * gp.tileSize));
				newChunks[row][chunks[0].length] = firstChunk;
				
			    // Copy over all existing chunks
			    for (int column = 0; column <= chunks[0].length - 1; column++) {
			        if (column - 1 < chunks[0].length) {
			            EdtChunk chunk = chunks[row][column];
			            chunk.setPos(x + (column * 16 * gp.tileSize), y + (row * 16 * gp.tileSize));
			            newChunks[row][column] = chunk;
			        }
			    }
			}
			
			chunks = newChunks;
		}
		if (direction.equals("top")) {
			newChunks = new EdtChunk[chunks.length + 1][chunks[0].length];
			
			y -= 16 * gp.tileSize;
			
			for (int column = 0; column < chunks[0].length; column++) {
				EdtChunk firstChunk = new EdtChunk(gp, ui, layer);
				firstChunk.loadBlankChunk();
				firstChunk.moveBy(x + (column * 16 * gp.tileSize), y);
				newChunks[0][column] = firstChunk;
				
				for (int row = 1; row <= chunks.length; row++) {
					if (row - 1 < chunks.length) {
						EdtChunk chunk = chunks[row - 1][column];
						chunk.setPos(x + (column * 16 * gp.tileSize), y + (row * 16 * gp.tileSize));
			            newChunks[row][column] = chunk;
					}
				}
			}
			
			chunks = newChunks;
		}
		if (direction.equals("bottom")) {

		}
		
		// Resize colisionArea
		colisionArea.width = chunks[0].length * 16 * gp.tileSize;
		colisionArea.height = chunks.length * 16 * gp.tileSize;
	}
	
	
	public EdtChunk[][] getChunks() {
		return chunks;
	}
	
	public EdtTile getTileAt(int x, int y) {
		if (x < 0 || y < 0) {
			return null;
		}
		EdtTile tile = null;
		try {
			int chunkX = (x - (x % (gp.tileSize * 16))) / (gp.tileSize * 16);
			int chunkY = (y - (y % (gp.tileSize * 16))) / (gp.tileSize * 16);
			int tileX = ((x - (x % gp.tileSize)) / gp.tileSize) - (chunkX * 16);
			int tileY = ((y - (y % gp.tileSize)) / gp.tileSize) - (chunkY * 16);
			tile = chunks[chunkY][chunkX].getTiles()[tileY][tileX];
		} catch (ArrayIndexOutOfBoundsException e) {
			tile = null;
		}
		return tile;
	}
	
	public ArrayList<EdtTile> getTilesUnderRect(Rectangle area) {
		ArrayList<EdtTile> selectedTiles = new ArrayList<>();
		
		// Normalize selection area
	    int normX = area.x;
	    int normY = area.y;
	    int normWidth = area.width;
	    int normHeight = area.height;
	    
	    if (area.width < 0 && area.height < 0) {
	    	normX = area.x - Math.abs(area.width);
	    	normY = area.y - Math.abs(area.height);
	    	normWidth = Math.abs(area.width);
	    	normHeight = Math.abs(area.height);
	    } 
	    if (area.width < 0 && area.height > 0) {
	    	normX = area.x - Math.abs(area.width);
	    	normWidth = Math.abs(area.width);
	    } 
	    if (area.width > 0 && area.height < 0) {
	    	normY = area.y - Math.abs(area.height);
	    	normHeight = Math.abs(area.height);
	    }
	    
	    // Calculate selection range from selection area
	    int startX = (normX - (normX % gp.tileSize)) / gp.tileSize;
	    int startY = (normY - (normY % gp.tileSize)) / gp.tileSize;
	    int endX = ((normX + normWidth) - ((normX + normWidth) % gp.tileSize)) / gp.tileSize;
	    int endY = ((normY + normHeight) - ((normY + normHeight) % gp.tileSize)) / gp.tileSize;

	    // Iterate through the tile grid
	    for (int x = startX; x < endX + 1; x++) {
	        for (int y = startY; y < endY + 1; y++) {
	            EdtTile tile = getTileAt(x * gp.tileSize, y * gp.tileSize);
	            if (tile != null) {
	                selectedTiles.add(new EdtTile(tile));
	            }
	        }
	    }

	    return selectedTiles;
	}
	
	public void addEntity(int x, int y, String name) {
		if (name.equals("goomba")) {
			entities.add(new EdtGoomba(gp, ui, 0, x + this.x, y + this.y));
		}
	}
	
	public EdtEntity getEntityAt(int x, int y) {
		for (EdtEntity entity : entities) {
			if (entity.contains(x, y)) {
				return entity;
			}
		}
		return null;
	}
	
	public ArrayList<EdtEntity> getEntities() {
		return entities;
	}
	
	public void moveBy(Vector veiwPoint) {
		moveBy((int) veiwPoint.getX(), (int) veiwPoint.getY());
	}
	
	public void moveBy(int x, int y) {
		for (EdtChunk[] row : chunks) {
			for (EdtChunk chunk : row) {
				chunk.moveBy(x, y);
			}
		}
		for (EdtEntity entity : entities) {
			entity.moveBy(x, y);
		}
		this.x += x;
		this.y += y;
	}
	
	public void update() {
		for (EdtEntity entity : entities) {
			entity.update();
		}
	}
	
	public void draw(Graphics2D g2) {
		for (EdtChunk[] row : chunks) {
			for (EdtChunk chunk : row) {
				if (chunk == null) {
					return;
				}
				chunk.draw(g2);
			}
		}
		for (EdtEntity entity : entities) {
			entity.draw(g2);
		}
		g2.drawRect(x, y, colisionArea.width, colisionArea.height);
	}
}