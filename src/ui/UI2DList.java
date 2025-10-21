package ui;

import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import component.Sprite;
import main.GamePanel;
import system.UserInterface;

public class UI2DList extends UIPanel{
	
	private class UI2DListControlPanel extends UIPanel {
		
		private UIButton upButton;
		private UIButton downButton;
		
		public UI2DListControlPanel(UI2DList owner) {
			super(owner.gp, owner.ui, owner.layer + 1, (int) owner.getColisionArea().getMaxX() - owner.gp.tileSize, owner.y, owner.gp.tileSize, owner.gp.tileSize);
			upButton = new UIButton(gp, ui, layer, x + (gp.scale * 5), y + gp.scale, 
					"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\"
					+ "Dino Game\\res\\userinterface\\up_arrow\\config.json");
			downButton = new UIButton(gp, ui, layer, x + (gp.scale * 5), y + (gp.scale * 10), 
					"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\"
					+ "Dino Game\\res\\userinterface\\down_arrow\\config.json");
		}
		
		public void hide() {
			upButton.hide();
			downButton.hide();
		}
		
		public void show() {
			upButton.show();
			downButton.show();
		}

		public void update() {
			upButton.update();
			downButton.update();
			
			// Go up
			if (upButton.down) {
				if ((focusedRowIndex + 1) > 1 && (focusedRowIndex + 1) <= items.size()) {
					focusedRowIndex -= 1;
					System.out.println("up");
					System.out.println((focusedRowIndex + 1) + " " + items.size());
					hideAllRows();
					showFocusedRow();
				}
			}
			
			// go down
			if (downButton.down) {
				if ((focusedRowIndex + 1) >= 0 && (focusedRowIndex + 1) < items.size()) {
					focusedRowIndex += 1;
					System.out.println("down");
					System.out.println((focusedRowIndex + 1) + " " + items.size());
					hideAllRows();
					showFocusedRow();
				}
			}
		}

		public void draw(Graphics2D g2) {
			upButton.draw(g2);
			downButton.draw(g2);
		}
	}
	
	private ArrayList<ArrayList<EdtTile>> items = new ArrayList<ArrayList<EdtTile>>();
	private int focusedRowIndex = 0;
	private UI2DListControlPanel controlPanel;

	public UI2DList(GamePanel gp, UserInterface ui, int layer, int x, int y, int width, int height) {
		super(gp, ui, layer, x, y, width, height);
	}
	
	public void setupItems(JSONArray config) {
		
		// Load index of all items that are in the game
		JSONArray all_items;
		
		try {
			all_items = new JSONArray(new String(Files.readAllBytes(
					Paths.get("C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res"
							+ "\\userinterface\\item_configs\\all_items.json")
					)));
		} catch (JSONException | IOException e) {
			e.printStackTrace();
			return;
		}
		
		// Retrieve data from all_items 
		for (int i = 0; i < config.length(); i++) {
			for (int j = 0; j < all_items.length(); j++) {
				if (all_items.getJSONObject(j).getString("name").equals(config.getString(i))) {
					JSONObject itemConfig = all_items.getJSONObject(j);
					EdtTile item = new EdtTile(gp, ui, 1, 0, 0, gp.tileSize, gp.tileSize);
					item.addImage(itemConfig.getString("name"), 
							new Sprite(gp, itemConfig.getString("image_set"))
							.getSubImage(itemConfig.getInt("ISX")*16, itemConfig.getInt("ISY")*16, 16, 16));
					addItem(item);
				}
			}
		}
		
		// Construct control panel
		controlPanel = new UI2DListControlPanel(this);
	}
	
	public void addItem(EdtTile item) {	
		// Make a row if there is not one
		if (items.isEmpty()) {
			items.add(new ArrayList<EdtTile>());
		}
		
		// Define temporary attributes
		int lastRowIndex = items.size()-1;
		int lastItemIndex = 0; 
		
		// Set last item index, only if there is an item. This is to avoid null pointer blah blah
		if (items.get(lastRowIndex).size() > 0) {
			lastItemIndex = items.get(lastRowIndex).size()-1;
		}
		
		if (items.get(lastRowIndex).size() == 0) {
			// If this item is first in row
			item.setPos(this.x, this.y);
		} else {
			// Make new row if the next item can't fit in the current row
			if (items.get(lastRowIndex).get(lastItemIndex).getColisionArea().getMaxX() + (gp.scale * 2) + gp.tileSize > this.colisionArea.getMaxX() - gp.tileSize) {
				lastRowIndex += 1;
				lastItemIndex = 0;
				items.add(new ArrayList<EdtTile>());
				item.setPos(this.x, this.y);
			} else {
				item.setPos((int) items.get(lastRowIndex).get(lastItemIndex).getColisionArea().getMaxX() + (gp.scale * 2), this.y);
			}
		}
		
		// If this item is not in the focused row 
		if (lastRowIndex != focusedRowIndex) {
			item.hide();
		}
		
		// Add item to the list
		items.get(lastRowIndex).add(item);
	}

	public void offsetItems(int x, int y) {
		for (ArrayList<EdtTile> list : items) {
			for (EdtTile item : list) {
				item.setPos(item.x + x, item.y + y);
			}
		}
	}
	
	public void hide() {
		hideAllRows();
		controlPanel.hide();
	}
	
	public void show() {
		showFocusedRow();
		controlPanel.show();
	}
	
	public void hideSpesificRow(int i) {
		for (EdtTile item : items.get(i)) {
			item.hide();
		}
	}
	
	public void hideAllRows() {
		for (ArrayList<EdtTile> list : items) {
			for (EdtTile item : list) {
				item.hide();
			}
		}
	}
	
	public void showFocusedRow() {
		for (EdtTile item : items.get(focusedRowIndex)) {
			item.show();
		}
	}
	
	public ArrayList<EdtTile> getSelectedList() {
		return items.get(focusedRowIndex);
	}
	
	public void update() {
		
		// Update control panel
		if (items.size() == 1) {
			controlPanel.hide();
		} else {
			controlPanel.update();
		}
		
		// Update all items 
		for (ArrayList<EdtTile> list : items) {
			for (EdtTile item : list) {
				item.update();
			}
		}
	}
	
	public void draw(Graphics2D g2) {
		
		// Update control panel if necessary
		if (items.size() > 1) {
			controlPanel.draw(g2);
		}
		
		// Draw all items 
		for (ArrayList<EdtTile> list : items) {
			for (EdtTile item : list) {
				item.draw(g2);
			}
		}
	}
}
