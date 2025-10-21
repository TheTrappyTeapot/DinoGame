package ui;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;

import org.json.JSONException;
import org.json.JSONObject;

import component.AnimatedSprite;
import component.Pair;
import component.Sprite;
import component.Vector;
import main.GamePanel;
import main.Node;
import menu.ItemSelector;
import menu.MapEditor;
import system.UserInterface;

public class LEPicker extends Node {
	
	UserInterface ui;
	ItemSelector is;
	MapEditor me;
	
	int mouseX = 0;
	int mouseY = 0;
	int pickPointX = 0;
	int pickPointY = 0;
	int mapClickPointX = 0;
	int mapClickPointY = 0;
	
	Boolean lmbPressed = false;
	Boolean lmbDown = false;
	Boolean lmbUp = false;
	Boolean rmbPressed = false;
	Boolean rmbDown = false;
	Boolean rmbUp = false;
	
	Boolean undo = false;
	Boolean newChunk = false;
	Boolean deletePressed = false;
	
	ArrayList<EdtTile> holdCache = new ArrayList<EdtTile>();
	ArrayList<EdtTile> holdCacheReferenceVer = new ArrayList<EdtTile>();
	ArrayList<EdtTile> hoverCache = new ArrayList<EdtTile>();
	ArrayList<Pair<ArrayList<EdtTile>, Vector>> changeStack = new ArrayList<Pair<ArrayList<EdtTile>, Vector>>();
	EdtTile previouslyRemovedTile;
	String holdCacheHighlightLayer = "none";
	String hoverCacheLayer = "none";
	Rectangle selectionArea;
	
	String[] entityNames = {"red_mushroom", "goomba", "coin", "mystery_box_block", "block", "brick_block"};
	
	AnimatedSprite holdHighlight;
	AnimatedSprite hoverHighlight;
	AnimatedSprite newChunkHighlight;
	int newChunkHighlightX = 0;
	int newChunkHighlightY = 0;

	public LEPicker(GamePanel gp, UserInterface ui, ItemSelector itemSelector, MapEditor mapEditor) {
		super(gp);
		this.ui = ui;
		this.is = itemSelector;
		this.me = mapEditor;
		
		// Setup tileHighlight and itemHighlight
		JSONObject highlightConfig;
		try {
			highlightConfig = new JSONObject(new String(Files.readAllBytes(
					Paths.get("C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res"
							+ "\\userinterface\\tile_highlight\\config.json")
					)));
		} catch (JSONException | IOException e) {
			e.printStackTrace();
			return;
		}
		holdHighlight = new AnimatedSprite(gp, highlightConfig);
		holdHighlight.setAnimation("active");
		hoverHighlight = new AnimatedSprite(gp, highlightConfig);
		hoverHighlight.setAnimation("hovered");
		
		// Setup newChunkHighlight
		try {
			highlightConfig = new JSONObject(new String(Files.readAllBytes(
					Paths.get("C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res"
							+ "\\userinterface\\new_chunk_highlight\\config.json")
					)));
		} catch (JSONException | IOException e) {
			e.printStackTrace();
			return;
		}
		newChunkHighlight = new AnimatedSprite(gp, highlightConfig);
	}
	
	public void update() {
		
		// Define mouse pos
		mouseX = gp.mouseHandler.getPos()[0];
		mouseY = gp.mouseHandler.getPos()[1];
		pickPointX = (mouseX - me.x);
		pickPointY = (mouseY - me.y);
		
		// Reset mouse state
		lmbDown = false;
		lmbUp = false;
		rmbDown = false;
		rmbUp = false;
		
		// Interpret mouse input
		if (gp.mouseHandler.lmbPressed) {
			if (!lmbPressed) {
				lmbPressed = true;
				lmbDown = true;
				onLmbDown();
			} else {
				onLmbHold();
			}
		} else if (gp.mouseHandler.rmbPressed) {
			if (!rmbPressed) {
				rmbPressed = true;
				rmbDown = true;
				onRmbDown();
			} else {
				onRmbHold();
			}
		} else {
			if (lmbPressed) {
				lmbPressed = false;
				lmbUp = true;
				onLmbUp();
			}
			if (rmbPressed) {
				rmbPressed = false;
				rmbUp = true;
				onRmbUp();
			}
			onHover();
		}
		
		// Check if new chunk needs to be placed
		isHoveringNewChunkBoundry();
		
		if (gp.keyHandler.BackSpacePressed) {
			if (deletePressed) {
				deletePressed = false;
				if (!holdCache.isEmpty()) {
					// Collect data to put into changeStack
					ArrayList<EdtTile> changeRecord = new ArrayList<>();
									
					for (EdtTile tile : holdCache) {
						changeRecord.add(new EdtTile(tile));
					}
					
					for (EdtTile tile : holdCacheReferenceVer) {
						tile.clear();
					}
					
					// Commit change record to changeStack
					changeStack.add(new Pair<ArrayList<EdtTile>, Vector>(changeRecord, new Vector(me.x, me.y)));
				}
			}
		} else {
			if (!deletePressed) {
				deletePressed = true;
			}
		}
		
		if (gp.keyHandler.CtrlPressed && gp.keyHandler.Zpressed) {
			if (!undo) {
				undo = true;
				undo();
			}
		} else {
			if (undo) {
				undo = false;
			}
		}
		
		// Update highlights
		newChunkHighlight.update();
		holdHighlight.update();
		hoverHighlight.update();
	}
	
	private Boolean entityMenuIsOpen() {
		for (EdtEntity entity : me.getEntities()) {
			if (entity.isMenuActive()) {
				return true;
			}
		}
		return false;
	}

	private void isHoveringNewChunkBoundry() {		
		newChunk = false;
		
		if (!ui.isSelected(me)) {
			return;
		}
		
		// Find new chunk pos
		int chunkSize = gp.tileSize * 16;
		
		// New chunk left of map editor
		if (pickPointX < 0 && pickPointX > -chunkSize && pickPointY > 0 && pickPointY < me.colisionArea.height) {
			newChunkHighlightX = -chunkSize + me.x;
			newChunkHighlightY = me.y + (pickPointY - (pickPointY % chunkSize));
			if (lmbUp) {me.addNewChunk("left"); deSelectAll();}
			newChunk = true;
		} 
		
		// New chunk right of map editor
		if (pickPointX > me.colisionArea.width && pickPointX < me.colisionArea.width + chunkSize && pickPointY > 0 && pickPointY < me.colisionArea.height) {
			newChunkHighlightX = me.colisionArea.width + me.x;
			newChunkHighlightY = me.y + (pickPointY - (pickPointY % chunkSize));
			if (lmbUp) {me.addNewChunk("right"); deSelectAll();}
			newChunk = true;
		}
		
		// New chunk above map editor
		if (pickPointY < 0 && pickPointY > -chunkSize && pickPointX > 0 &&  pickPointX < me.colisionArea.width) {
			newChunkHighlightX = me.x + (pickPointX - (pickPointX % chunkSize));
			newChunkHighlightY = -chunkSize + me.y;
			if (lmbUp) {me.addNewChunk("top"); deSelectAll();}
			newChunk = true;
		}
		
		// New chunk below map editor
		if (pickPointY > me.colisionArea.height && pickPointY < me.colisionArea.height + chunkSize && pickPointX > 0 &&  pickPointX < me.colisionArea.width) {
			newChunkHighlightX = me.x + (pickPointX - (pickPointX % chunkSize));
			newChunkHighlightY = me.colisionArea.height + me.y;
			if (lmbUp) {me.addNewChunk("bottom"); deSelectAll();} 	
			newChunk = true;
		}
	}
	
	private void undo() {
		
		System.out.println("undo pressed");
		
		if (changeStack.isEmpty()) {
			System.out.println("change stack is empty");
			return;
		}
		
		Pair<ArrayList<EdtTile>, Vector> change = changeStack.get(changeStack.size()-1);
		
		for (EdtTile tile : change.first()) {
			// Take the recorded map offset away from tile position
			int x = (int) (tile.x - change.seccond().getX());
			int y = (int) (tile.y - change.seccond().getY());
			
			// Clear current map tile
			me.getTileAt(x, y).clear();
			
			// Add the recorded layers back to the cleared tile
			for (Sprite image : tile.getAllLayers()) {
				if (image.getName() != null) {
					me.getTileAt(x, y).addImage(image.getName(), image.getImage());
				}
			}
		}
		
		changeStack.remove(changeStack.get(changeStack.size()-1));
	}
	
	private void placeSelectedTiles() {
		
		// Collect data to put into changeStack
		ArrayList<EdtTile> changeRecord = new ArrayList<>();
		
		try {
			
			int firstTileX = holdCache.get(0).x;
			int firstTileY = holdCache.get(0).y;
			
			for (EdtTile tile : holdCache) {
				
				int x = (pickPointX - (pickPointX % gp.tileSize)) + ((tile.x + me.x) - (firstTileX + me.x));
				int y = (pickPointY - (pickPointY % gp.tileSize)) + ((tile.y + me.y) - (firstTileY + me.y));
				
				// Record tile from the map, not hold cache tile
				EdtTile instance = new EdtTile(me.getTileAt(x, y));
				changeRecord.add(new EdtTile(instance));
				
				for (Sprite image : tile.getAllLayers()) {
					if (Arrays.asList(entityNames).contains(image.getName()) && me.getEntityAt(mouseX, mouseY) == null) {
						me.addEntity(x, y, image.getName());
					} else {
						me.getTileAt(x, y).addImage(image.getName(), image.getImage());
					}
				}
			}
			
			changeStack.add(new Pair<ArrayList<EdtTile>, Vector>(changeRecord, new Vector(me.x, me.y)));
		} catch (NullPointerException e) {
			changeStack.add(new Pair<ArrayList<EdtTile>, Vector>(changeRecord, new Vector(me.x, me.y)));
			return;
		}
	}
	
	private void deSelectAll() {
		holdCache.clear();
		selectionArea = null;
		hoverCache.clear();		
		holdCacheHighlightLayer = "none";
	}

	private void onHover() {
		hoverCacheLayer = "none";
		hoverCache.clear();
		
		if (ui.isSelected(is)) {
			hoverCacheLayer = "is";
			EdtTile tile = is.getTileAt(mouseX, mouseY);
			if (tile != null) {
				hoverCache.add(tile);
			}
		}
		
		if (ui.isSelected(me)) {
			hoverCacheLayer = "me";
			EdtTile tile = me.getTileAt(pickPointX, pickPointY);
			if (tile != null) {
				hoverCache.add(tile);
			}
		}
	}

	private void onLmbDown() {
		hoverHighlight.setAnimation("pressed");
		mapClickPointX = pickPointX;
		mapClickPointY = pickPointY;
	}
	
	private void onLmbHold() {
		hoverCacheLayer = "none";

		if (ui.isSelected(me)) {
			hoverCacheLayer = "me";
			
			if (holdCache.isEmpty()) {
				if (selectionArea == null) {
					selectionArea = new Rectangle(mapClickPointX, mapClickPointY, 0, 0);
				} else {
					selectionArea.width = pickPointX - selectionArea.x;
					selectionArea.height = pickPointY - selectionArea.y;
				}
				
				hoverCache = me.getTilesUnderRect(selectionArea);
			} else {
				if (holdCache.size() == 1) {
					placeSelectedTiles();
				}
			}
		} else {
			selectionArea = null;
			hoverCache.clear();
		}
		
		if (ui.isSelected(is)) {
			hoverCacheLayer = "is";
			hoverCache.clear();
			hoverCache.add(is.getTileAt(mouseX, mouseY));
		}
	}
	
	private void onLmbUp() {
		hoverHighlight.setAnimation("hovered");
		
		if (ui.isSelected(me)) {
			
			if (holdCache.isEmpty()) {
				
				if (hoverCache.size() == 1) {
					EdtEntity entity = me.getEntityAt(mouseX, mouseY);
					if (entity != null) {
						if (!entity.isMenuActive()) {
							entity.toggleMenu();
							selectionArea = null;
							return;
						} else {
							entity.toggleMenu();
						}
					}
				}
					
				holdCacheHighlightLayer = "me";
				
				holdCache = new ArrayList<>(hoverCache);
				holdCacheReferenceVer.clear();
				
				for (EdtTile tile : holdCache) {
					holdCacheReferenceVer.add(me.getTileAt(tile.x - me.x, tile.y - me.y));
				}
				hoverCache.clear();
			} else {
				placeSelectedTiles();
			}
			
			
			selectionArea = null;
		}
		
		if (ui.isSelected(is)) {
			
			holdCacheHighlightLayer = "is";
			
			hoverCache.clear();
			holdCache.clear();
			holdCacheReferenceVer.clear();
			EdtTile tile = is.getTileAt(mouseX, mouseY);
			if (tile != null) {
				holdCache.add(tile);
				holdCacheReferenceVer.add(tile);
			}
		}
	}
	
	private void onRmbDown() {}
	
	private void onRmbHold() {
		
		hoverCache.clear();
		
		if (holdCache.isEmpty() && ui.isSelected(me)) {
			
			EdtTile tile = me.getTileAt(pickPointX, pickPointY);
			
			if (previouslyRemovedTile != null) {
				if (!previouslyRemovedTile.equals(tile)) {
					tile.clear();
					previouslyRemovedTile = tile;
				}
			} else {
				tile.clear();
				previouslyRemovedTile = tile;
			}
		}
	}
	
	private void onRmbUp() {
		deSelectAll();
	}

	public void primaryDraw(Graphics2D g2) {
		
		if (newChunk) {
			newChunkHighlight.drawAt(g2, newChunkHighlightX, newChunkHighlightY);
		}

		if (holdCacheHighlightLayer.equals("me") && !holdCache.isEmpty()) {
			drawHoldCacheHighlight(g2);
		}
		if (hoverCacheLayer.equals("me") && !hoverCache.isEmpty() && holdCache.isEmpty()) {
			drawHoverCacheHighlight(g2);
		}
		if (selectionArea != null) {
			drawSelectionArea(g2);
		}
	}
	
	public void seccondaryDraw(Graphics2D g2) {
		if (holdCacheHighlightLayer.equals("is") && !holdCache.isEmpty()) {
			drawHoldCacheHighlight(g2);
		}
		if (hoverCacheLayer.equals("is") && !hoverCache.isEmpty()) {
			drawHoverCacheHighlight(g2);
		}
		if (!holdCache.isEmpty()) {
			drawHeldTiles(g2);
		}
	}

	private void drawHoldCacheHighlight(Graphics2D g2) {
		for (EdtTile tile : holdCacheReferenceVer) {
			if (tile != null) {
				holdHighlight.drawAt(g2, tile.x, tile.y);
			}
		}
	}
	
	private void drawHoverCacheHighlight(Graphics2D g2) {
		for (EdtTile tile : hoverCache) {
			if (tile != null) {
				hoverHighlight.drawAt(g2, tile.x, tile.y);
			}
		}
	}
	
	private void drawSelectionArea(Graphics2D g2) {
	    int x = Math.min(selectionArea.x + me.x, mouseX);
	    int y = Math.min(selectionArea.y + me.y, mouseY);
	    int width = Math.abs(selectionArea.width);
	    int height = Math.abs(selectionArea.height);
	    
	    g2.drawRect(x, y, width, height);
	}
	
	private void drawHeldTiles(Graphics2D g2) {
		int firstTileX = -1;
		int firstTileY = -1;
		
		for (EdtTile tile : holdCache) {
			if (tile != null) {
				if (firstTileX == -1) {
					firstTileX = tile.x;
				}
				if (firstTileY == -1) {
					firstTileY = tile.y;
				}
				
				// huh
				int x = (((mouseX - (me.x % gp.tileSize)) - ((mouseX - (me.x % gp.tileSize)) % gp.tileSize)) + tile.x) - firstTileX + (me.x % gp.tileSize);
				int y = (((mouseY - (me.y % gp.tileSize)) - ((mouseY - (me.y % gp.tileSize)) % gp.tileSize)) + tile.y) - firstTileY + (me.y % gp.tileSize);
				
				tile.drawAtPosWidthAlpha(g2, x, y, 0.5f);
				//hoverHighlight.drawAt(g2, x, y);
			}
		}
	}
}
