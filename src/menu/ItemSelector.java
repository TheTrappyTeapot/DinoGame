package menu;

import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import main.GamePanel;
import system.UserInterface;
import ui.EdtTile;
import ui.UI2DList;
import ui.UIBackpanel;
import ui.UIToggleButton;

public class ItemSelector extends UIBackpanel {
	
	private ArrayList<UIToggleButton> tabs = new ArrayList<>();
	private UIToggleButton selectedTab;
	private ArrayList<UI2DList> itemLists = new ArrayList<>();
	private UI2DList selectedList;
	
	public ItemSelector(GamePanel gp, UserInterface ui, int layer) {
		super(gp, ui, layer, 0, 0, "/userinterface/item_selector/item_picker_panel_horizontal.png");
		
		// Set position of menu at bottom middle of the screen
		setPos((gp.screenWidth - image.getScaledWidth()) / 2, gp.screenHeight - image.getScaledHeight());
		
		// Setup each tab's button 
		setupButtons();
		
		// Lock the first tab open
		selectedTab = tabs.get(0);
		selectedTab.active = true;
		selectedTab.lock();  
		
		// Setup each tab's list
		setupLists();
		
		// Set selectedList as first list in itemLists
		selectedList = itemLists.get(0);
		
		// Hide all other lists
		for (UI2DList list : itemLists) {
			if (!list.equals(selectedList)) {
				list.hide();
			}
		}
	}
	
	private void setupButtons() {
		
		// Define file directories for each list's config.json
		String[] tabDirectories = {
				"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\item_selector\\tabs\\blocks_tab\\button_config.json",
				"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\item_selector\\tabs\\edges_tab\\button_config.json",
				"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\item_selector\\tabs\\entities_tab\\button_config.json",
				"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\item_selector\\tabs\\items_tab\\button_config.json"
		};
		
		// Define a name for each list for logical purposes later
		String[] tabNames = {
				"blocks",
				"edges",
				"entities",
				"items"
		};
		
		// Build all tabs
		for (int i = 0; i < 4; i++) { 
			
			UIToggleButton tab = null;
			
			try {
				tab = new UIToggleButton(gp, ui, layer, 0, 0, new JSONObject(new String(Files.readAllBytes(
						Paths.get(tabDirectories[i])))));
				tab.setName(tabNames[i]);
			} catch (JSONException | IOException e) {
				e.printStackTrace();
			}
			
			tabs.add(tab);
		}
		
		// Define common y position
		int tabY = (y - tabs.get(0).getColisionArea().height) + (gp.scale * 3);
		
		// Set first tab to specific pos
		tabs.get(0).setPos(x - gp.scale, tabY);
		UIToggleButton previousTab = tabs.get(0);
		
		// Set other tab positions
		for (int i = 1; i < 4; i++) {
			UIToggleButton tab = tabs.get(i);
			int tabX = (int) previousTab.getColisionArea().getMaxX();
			tab.setPos(tabX, tabY);
			previousTab = tab;
		}
	}
	
	private void setupLists() {
		// Define common attributes for all lists
		int listX = x + (gp.scale * 4);
		int listY = y + (gp.scale * 6);
		int listWidth = image.getScaledWidth() - (gp.scale * 8);
		int listHeight = gp.tileSize;
				
		// Define file directories for each list's config.json
		String[] listDirectories = {
				"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\item_selector\\tabs\\blocks_tab\\item_list_config.json",
				"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\item_selector\\tabs\\edges_tab\\item_list_config.json",
				"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\item_selector\\tabs\\entities_tab\\item_list_config.json",
				"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\item_selector\\tabs\\items_tab\\item_list_config.json"
		};
		
		// Define a name for each list for logical purposes later
		String[] listNames = {
				"blocks",
				"edges",
				"entities",
				"items"
		};
				
		// Build lists
		for (int i = 0; i < listDirectories.length; i++) {
			
			// Instantiate list with common attributes
			UI2DList itemList = new UI2DList(gp, ui, layer, listX, listY, listWidth, listHeight);
			
			// Attempt item setup with corresponding config.json directory from the listDirectories array
			try {
				itemList.setupItems(new JSONArray(new String(Files.readAllBytes(Paths.get(listDirectories[i])))));
			} catch (JSONException | IOException e) {
				e.printStackTrace();
			}
			
			// Give item list a name
			itemList.setName(listNames[i]);
			
			// Offset all items in list by 2 pixels for aesthetics 
			itemList.offsetItems(gp.scale * 2, 0);
			
			// Add itemList to itemLists
			itemLists.add(itemList);
		}
	}
	
	public ArrayList<EdtTile> getSelectedList() {
		return selectedList.getSelectedList();
	}
	
	public EdtTile getTileAt(int x, int y) {
		EdtTile tileToReturn = null;
		
		for (EdtTile tile : getSelectedList()) {
			if (tile.contains(x, y)) {
				tileToReturn = tile;
			}
		}
		
		return tileToReturn;
	}
	
	public void update() {
		
		// Update Buttons
		for (UIToggleButton tab : tabs) {
			tab.update();
			
			// Check if tab is to be switched
			if (tab.active && !tab.equals(selectedTab)) {
				
				// Switch current tab
				selectedTab.unlock();
				selectedTab.active = false;
				selectedTab.updateImageState();
				selectedTab = tab;
				selectedTab.lock();
				
				// Switch current list
				for (UI2DList list : itemLists) {
					if (list.getName().equals(tab.getName())) {
						selectedList.hide();
						selectedList = list;
						selectedList.show();
					}
				}
			}
		}
		
		
		// Update lists
		for (UI2DList list : itemLists) {
			list.update();
		}
	}
	
	public void draw(Graphics2D g2) {
		super.draw(g2);
		for (UIToggleButton tab : tabs) {
			tab.draw(g2);
		}
		if (selectedList != null) {
			selectedList.draw(g2);
		}
	}
}
