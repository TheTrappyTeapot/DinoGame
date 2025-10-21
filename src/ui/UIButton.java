package ui;


import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.json.JSONObject;

import component.AnimatedSprite;
import main.GamePanel;
import system.UserInterface;

public class UIButton extends UIPanel {
	
	JSONObject config;
	AnimatedSprite image;
	
	// Button controls
	public Boolean locked = false;
	
	// Button states
	public Boolean down = false;
	public Boolean up = false;
	public Boolean hovered = false;
	public Boolean pressed = false;
	
	
	public UIButton(GamePanel gp, UserInterface ui, int layer, int x, int y, Object config) {
		super(gp, ui, layer, x, y, 0, 0);
		setupButton(config);
	}
	
	public void setupButton(Object config) {
		try {
			this.config = new JSONObject(new String(Files.readAllBytes(
					Paths.get((String) config))));
		} catch (ClassCastException e) {
			try {
				this.config = (JSONObject) config;
			} catch (ClassCastException e2) {
				e2.printStackTrace();
				System.out.println("inputed config is neither string directory or JSONObject");
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		setColisionArea(this.config.getInt("width")*gp.scale, this.config.getInt("height")*gp.scale);
		image = new AnimatedSprite(gp, this.config.getJSONObject("animation_data"));
		image.setAnimation("inactive");
	}
	
	public void clearStates() {
		up = false;
		down = false;
		hovered = false;
		pressed = false;
	}
	
	public void hide() {super.hide(); image.setAnimation("inactive"); lock();}
	public void show() {super.show(); unlock();}
	public void lock() {locked = true; updateImageState();}
	public void unlock() {locked = false;}
	
	public void updateImageState() {
		if (pressed) {
			image.setAnimation("pressed");
			return;
		}
		if (hovered) {
			image.setAnimation("hovered");
			return;
		}
		image.setAnimation("inactive");
	}
	
	protected void onUp() {}
	
	public void update() {
		if (locked) {
			image.update();
			return;
		}
		
		// Get mouse pos
		int mouseX = gp.mouseHandler.getPos()[0];
		int mouseY = gp.mouseHandler.getPos()[1];
		
		// Update button state
		down = false;
		up = false;
		
		if (contains(mouseX, mouseY)) {
			if (!hovered) {
				hovered = true;
				updateImageState();
			}
			if (gp.mouseHandler.lmbPressed) {
				if (!pressed) {
					pressed = true;
					down = true;
					updateImageState();
				}
			} else {
				if (pressed) {
					pressed = false;
					up = true;
					onUp();
					updateImageState();
				}
			}
		} else {
			if (hovered) {
				hovered = false;
				updateImageState();
			}
			if (pressed) {
				pressed = false;
				updateImageState();
			}
		}
		
		// Update image
		image.update();
	}
	
	public void draw(Graphics2D g2) {
		if (hidden) {
			return;
		}
		image.drawAt(g2, x, y);
	}
}
