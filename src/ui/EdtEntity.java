package ui;

import java.awt.Graphics2D;
import java.util.Collection;

import component.AnimatedSprite;
import main.GamePanel;
import menu.EntityMenu;
import system.UserInterface;

public class EdtEntity extends UIPanel {

	protected EntityMenu menu;
	protected AnimatedSprite image;
	private String type = "none";
	
	public EdtEntity(GamePanel gp, UserInterface ui, int layer, int x, int y) {
		super(gp, ui, layer, x, y, gp.tileSize, gp.tileSize);
		// TODO Auto-generated constructor stub
	}
	
	public EdtEntity(GamePanel gp, UserInterface ui, int layer, int x, int y, int width, int height) {
		super(gp, ui, layer, x, y, width, height);
		// TODO Auto-generated constructor stub
	}
	
	public void update() {
		menu.update();
	}
	
	public Boolean isMenuActive() {
		return menu.isActive();
	}
	
	public void openMenu() {
		menu.open();
	}
	
	public void closeMenu() {
		menu.close();
	}
	
	public void toggleMenu() {
		if (menu.isActive()) {
			menu.close();
		} else {
			menu.open();
		}
	}
	
	public String getType() {return type;}
	public void setType(String type) {this.type = type;}
	
	public void moveBy(int x, int y) {
		this.x += x;
		this.y += y;
		menu.moveBy(x, y);
	}
	
	public void draw(Graphics2D g2) {
		if (image != null) {
			image.drawAt(g2, x, y);
		}
		menu.draw(g2);
	}
}
