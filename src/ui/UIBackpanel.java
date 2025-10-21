package ui;

import java.awt.Graphics2D;

import component.Sprite;
import main.GamePanel;
import system.UserInterface;

public class UIBackpanel extends UIPanel {
	
	protected Sprite image;

	public UIBackpanel(GamePanel gp, UserInterface ui, int layer, int x, int y, String imageDirectory) {
		super(gp, ui, layer, x, y, 0, 0);
		
		image = new Sprite(gp, imageDirectory);
		
		setColisionArea(image.getScaledWidth(), image.getScaledHeight());
	}
	
	public void draw(Graphics2D g2) {
		
		image.drawAt(g2, x, y);
	}
}
