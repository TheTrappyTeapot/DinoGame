package ui;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;

import main.GamePanel;
import main.Node;
import scene.LevelEditor;
import system.UserInterface;

public class UIPanel extends Node {
	
	protected UserInterface ui;
	protected int layer;
	protected Rectangle colisionArea;
	public int x;
	public int y;
	protected Boolean wasSelectedLastLoop = false;
	protected ArrayList<Rectangle> masks = new ArrayList<Rectangle>();
	public Boolean hidden = false;
	
	public UIPanel(GamePanel gp, UserInterface ui, int layer, int x, int y, int width, int height) {
		super(gp);
		this.ui = ui;
		this.ui.addPanel(this);
		setColisionArea(width, height);
		setLayer(layer);
		setPos(x, y);
	}
	
	public Boolean contains(int x, int y) {
		
		if (hidden) {
			return false;
		}
		
		Rectangle instanceRect = new Rectangle(this.x, this.y, colisionArea.width, colisionArea.height);
		if (instanceRect.contains(x, y)) {
			for (Rectangle mask : masks) {
				Rectangle maskRect = new Rectangle(this.x + mask.x, this.y + mask.y, mask.width, mask.height);
				if (maskRect.contains(x, y)) {
					return false;
				}
			}
			return true;
		}
		return false;
	}
	
	public void addMask(Rectangle area) {
		masks.add(area);
	}
	
	public void removeMasks() {
		masks.clear();
	}
	
	public int getLayer() {return layer;}
	public void setLayer(int layer) {this.layer = layer;}
	public void setPos(int x, int y) {this.x = x; colisionArea.x = x; this.y = y; colisionArea.y = y;}
	public void translate(int x, int y) {this.x += x; colisionArea.x += x; this.y += y; colisionArea.y += y;}
	public Rectangle getColisionArea() {return colisionArea;}
	public void setColisionArea(Rectangle colisionArea) {this.colisionArea = colisionArea;}
	public void setColisionArea(int width, int height) {colisionArea = new Rectangle(0, 0, width, height);}
	public void setWasSelectedLastLoop(boolean b) {wasSelectedLastLoop = b;}
	public boolean getWasSelectedLastLoop() {return wasSelectedLastLoop;}
	public void hide() {hidden = true;}
	public void show() {hidden = false;}
	
	public void moveBy(int x, int y) {
		this.x += x;
		colisionArea.x += x;
		this.y += y;
		colisionArea.y += y;
	}
	
	public void update() {
		// 
		
	}
	
	public void displayColisionArea(Graphics2D g2) {
		g2.drawRect(x, y, colisionArea.width, colisionArea.height);
	}

	public void draw(Graphics2D g2) {
		// 
	}
}
