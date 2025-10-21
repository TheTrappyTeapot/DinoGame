package entity;

import java.awt.Graphics2D;

import org.json.JSONObject;

import component.AnimatedSprite;
import component.Vector;
import main.GamePanel;
import main.Node;
import scene.Level;

public class Entity extends Node {
	
	protected Vector worldPos;
	protected AnimatedSprite image;
	protected String name = "";
	
	public Entity(GamePanel gp, JSONObject imageConfig, int x, int y) {
		super(gp);
		
		image = new AnimatedSprite(gp, imageConfig);
		
		worldPos = new Vector(x, y);
	}
	
	public Vector getWorldPos() {return worldPos;}
	public AnimatedSprite getImage() {return image;} 
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		
		this.name = name;
	}

	public void update() {
		
		image.update();
	}

	public void draw(Graphics2D g2)  {
		
		float screenX = worldPos.getX() - ((Level) gp.owner).getPlayer().getWorldPos().getX() + ((Level) gp.owner).getPlayer().getScreenPos().getX();
		float screenY = worldPos.getY() - ((Level) gp.owner).getPlayer().getWorldPos().getY() + ((Level) gp.owner).getPlayer().getScreenPos().getY();
		
		image.drawAt(g2, screenX, screenY);
	}
}
