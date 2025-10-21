package scene;

import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.json.JSONException;
import org.json.JSONObject;

import component.WorldMap;
import entity.Player;
import main.SceneManager;
import system.ColisionManager;
import system.EntityManager;

public class Level extends Scene {
	
	JSONObject levelData;
	String name;
	String nextSceneID;
	
	Boolean hitboxesShown = false;
	
	private ColisionManager colisionManager;
	private EntityManager entityManager;
	private WorldMap worldMap;
	private Player player;
	 
	public Level(SceneManager sceneManager, String lvlID){
		super(sceneManager);
		
		try {
			levelData = new JSONObject(new String(Files.readAllBytes(
					Paths.get("C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\maps\\test.json")
					)));
		} catch (JSONException | IOException e) {
			e.printStackTrace();
		}
		
		name = levelData.getString("name");
		nextSceneID = levelData.getString("next_level_ID");
		
		
		colisionManager = new ColisionManager(gp);
		worldMap = new WorldMap(this, levelData);
		
		entityManager = new EntityManager(gp, levelData.getJSONArray("entities"));
		player = (Player) entityManager.getEntityByName("player");
	}
	
	public ColisionManager getColisionManager() {return colisionManager;}
	public EntityManager getEntityManager() {return entityManager;}
	public WorldMap getWorldMap() {return worldMap;}
	public Player getPlayer() {return player;}
	
	public void update(double delta) {
		
		entityManager.update();
		
		if (gp.keyHandler.SpacebarPressed) {
			if (!hitboxesShown) {
				colisionManager.toggleVisible();
				hitboxesShown = true;
			}
		} else {
			if (hitboxesShown) {
				hitboxesShown = false;
			}
		}
	}
	
	public void draw(Graphics2D g2) {
		
		worldMap.drawAt(g2, (int) player.getWorldPos().getX(), (int) player.getWorldPos().getY());
		entityManager.draw(g2);
		
		
		colisionManager.drawAllColisionAreas(g2);
	}
}













                              






