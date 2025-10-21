package scene;

import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.json.JSONException;
import org.json.JSONObject;

import component.Vector;
import main.SceneManager;
import menu.ItemSelector;
import menu.MapEditor;
import system.UserInterface;
import ui.LEPicker;
import ui.UIButton;

public class LevelEditor extends Scene {
	
	private JSONObject levelData;
	private String configDirectory;
	private UserInterface ui;
	private ItemSelector itemSelector;
	private LEPicker picker;
	private MapEditor mapEditor;
	public Vector veiwPoint;
	private UIButton saveButton;

	public LevelEditor(SceneManager sceneManager, String lvlID) {
		super(sceneManager);
		
		configDirectory = "C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\"
				+ "Dino Game\\res\\maps\\" + lvlID + ".json";
		
		try {
			levelData = new JSONObject(new String(Files.readAllBytes(Paths.get(configDirectory))));
		} catch (JSONException | IOException e) {
			e.printStackTrace();
		}

		ui = new UserInterface(gp);
		mapEditor = new MapEditor(gp, ui, 0);
		mapEditor.loadMap(configDirectory);
		itemSelector = new ItemSelector(gp, ui, 2);
		picker = new LEPicker(gp, ui, itemSelector, mapEditor);
		veiwPoint = new Vector(0,0);
		saveButton = new UIButton(gp, ui, 2, 0, 0, "C:\\Users\\Georg\\OneDrive\\Documents\\"
				+ "---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\save_button\\config.json");
		
	}
	
	public void update(double delta) {
		
		veiwPoint.clear();
		
		if (gp.keyHandler.Wpressed) {
			veiwPoint.shiftY(3);
		}
		if (gp.keyHandler.Apressed) {
			veiwPoint.shiftX(3);
		}
		if (gp.keyHandler.Spressed) {
			veiwPoint.shiftY(-3);
		}
		if (gp.keyHandler.Dpressed) {
			veiwPoint.shiftX(-3);
		}
		if (gp.keyHandler.ShiftPressed) {
			veiwPoint.shiftX(veiwPoint.getX() * 3);
			veiwPoint.shiftY(veiwPoint.getY() * 3);
		}
		
		if (saveButton.down) {
			mapEditor.save();
		}
		
		mapEditor.update();
		mapEditor.moveBy(veiwPoint);
		ui.update();
		picker.update();
	}
	
	public void draw(Graphics2D g2) {
		
		mapEditor.draw(g2);
		picker.primaryDraw(g2);
		itemSelector.draw(g2);
		picker.seccondaryDraw(g2);
		saveButton.draw(g2);
	}
	
	

}
