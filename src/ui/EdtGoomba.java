package ui;

import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.json.JSONException;
import org.json.JSONObject;

import component.AnimatedSprite;
import main.GamePanel;
import system.UserInterface;
import menu.EntityMenu;
import menu.GoombaMenu;

public class EdtGoomba extends EdtEntity {
	
	private String direction = "left";

	public EdtGoomba(GamePanel gp, UserInterface ui, int layer, int x, int y) {
		super(gp, ui, layer, x, y);
		setType("goomba");
		
		// Instantiate menu
		menu = new GoombaMenu(gp, ui, 3, this);
		
		// Load image
		image = null;
		try {
			image = new AnimatedSprite(gp, new JSONObject(new String(Files.readAllBytes(Paths.get("C:\\Users\\Georg\\OneDrive\\Documents"
		+ "\\---- IMPORTANT THINGS ----\\Dino Game\\res\\entities\\goomba\\config.json")))).getJSONObject("image_config"));
		} catch (JSONException | IOException e) {
			e.printStackTrace();
			System.out.println("Failed to load JSON");
		}
		if (image != null) {
			image.setAnimation("inactive");
		}
	}
	
	public void setDirection(String direction) {
		this.direction = direction;
	}
	
	public String getDirection() {
		return direction;
	}
}
