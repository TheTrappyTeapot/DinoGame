package entity;

import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.json.JSONException;
import org.json.JSONObject;

import main.GamePanel;
import scene.Level;

public class Block extends Entity {
	
	private String contents;
	private int x;
	private int y;

	public Block(GamePanel gp, JSONObject imageConfig, int x, int y, String contents) {
		super(gp, imageConfig, x, y);
		
		this.contents = contents;
		this.x = x;
		this.y = y;
		
		image.setAnimation("active");
	}

	public void colision(String direction) {
		if (direction.equals("bottom")) {
			image.setAnimation("inactive");
			try {
				Entity instance = new Mushroom(gp, new JSONObject(new String(Files.readAllBytes(
						Paths.get("C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\entities\\" + contents + "\\config.json")
						))),
						x,
						y);
				((Level) gp.owner).getEntityManager().addEntityAtStartOfNextLoop(instance);
			} catch (JSONException | IOException e) {
				e.printStackTrace();
			}
		}
	}
}
