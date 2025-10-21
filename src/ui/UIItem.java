package ui;

import java.awt.Graphics2D;
import java.awt.Rectangle;

import org.json.JSONObject;

import component.AnimatedSprite;
import main.GamePanel;
import system.UserInterface;

public class UIItem extends UIPanel{
	
	protected AnimatedSprite image;
	public Boolean hidden = false;
	
	
	public UIItem(GamePanel gp, UserInterface ui, int layer, int x, int y, int width, int height, JSONObject config) {
		super(gp, ui, layer, x, y, width, height);
		
		image = new AnimatedSprite(gp, config);
	}
	
	public UIItem(GamePanel gp, UserInterface ui, int layer, JSONObject config) {
		super(gp, ui, layer, 0, 0, 0, 0);
		
		image = new AnimatedSprite(gp, config);
		
		setColisionArea(image.getScaledWidth(), image.getScaledHeight());
	}
	
	public UIItem(GamePanel gp, UserInterface ui, int layer, int x, int y, int width, int height) {
		super(gp, ui, layer, x, y, width, height);
		
		image = new AnimatedSprite(gp);
	}
	
	public void configure(JSONObject config) {
		
		image.configureObject(config);
	}
	
	
	public void hide() {hidden = true;}
	public void show() {hidden = false;}
	
	public void update() {
		
		image.update();
	}
	
	public void draw(Graphics2D g2) {
		if (hidden) {
			return;
		}
		image.drawAt(g2, x, y);
	}
}
