package system;

import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import entity.Block;
import entity.Entity;
import entity.Goomba;
import entity.Player;
import main.GamePanel;
import scene.Level;

public class EntityManager {
	
	GamePanel gp;
	JSONArray config;
	ArrayList<Entity> entities;
	ArrayList<Entity> entitiesToAdd;
	ArrayList<Entity> entitiesToRemove;
	
	public EntityManager(GamePanel gp, JSONArray config) {
		
		this.gp = gp;
		this.config = config;
		
		entities = new ArrayList<>();
		entitiesToAdd = new ArrayList<>();
		entitiesToRemove = new ArrayList<>();
		
		setUpObjects();
	}
	
	private void setUpObjects() {
		
		for (int i = 0; i < config.length(); i++) {
			
			JSONObject obj = config.getJSONObject(i);
			
			if (obj.getString("type").equals("mystery_box")) {
				try {
					JSONObject instanceImageData = new JSONObject(new String(Files.readAllBytes(
							Paths.get("C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\entities\\mystery_box\\config.json")
							)));
					Block instance = new Block(gp, instanceImageData.getJSONObject("animation_data"), obj.getInt("x") * gp.tileSize, obj.getInt("y") * gp.tileSize, obj.getString("contents"));
					((Level) gp.owner).getColisionManager().addItemTile(obj.getInt("x"), obj.getInt("y"), instance);
					addEntity(instance);
				} catch (JSONException | IOException e) {
					e.printStackTrace();
				}
			}
			if (obj.getString("type").equals("player")) {
				try {
					Player instance = new Player(gp, new JSONObject(new String(Files.readAllBytes(
							Paths.get("C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\characters\\dino\\config.json")
							))),
							obj.getInt("x"),
							obj.getInt("y"));
					instance.setName("player");
					addEntity(instance);
				} catch (JSONException | IOException e) {
					e.printStackTrace();
				}
			}
			if (obj.getString("type").equals("goomba")) {
				try {
					Goomba instance = new Goomba(gp, new JSONObject(new String(Files.readAllBytes(
							Paths.get("C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\entities\\goomba\\config.json")
							))),
							obj.getInt("x"),
							obj.getInt("y"));
					instance.setName("goomba");
					instance.setDirection(obj.getString("direction"));
					addEntity(instance);
				} catch (JSONException | IOException e) {
					e.printStackTrace();
				}
			}
		}
	}
	
	public void addEntity(Entity entity) {
		
		entities.add(entity);
	}
	
	public void addEntityAtStartOfNextLoop(Entity entity) {
		
		entitiesToAdd.add(entity);
	}
	
	public void removeEntityAtStartOfNextLoop(Entity entity) {
		
		entitiesToRemove.add(entity);
	}
	
	public Entity getEntityByName(String name) {
		
		for (Entity entity : entities) {
			if (entity.getName().equals(name)) {
				return entity;
			}
		}
		
		return null;
	}
	
	public ArrayList<Entity> getEntities() {
		
		return entities;
	}
	
	public void update() {
		
		for (Entity entity : entitiesToAdd) {
			if (!entities.contains(entity)) {
				entities.add(entity);
			}
		}
		
		for (Entity entity : entitiesToRemove) {
			if (entities.contains(entity)) {
				entities.remove(entity);
			}
		}
		
		for (Entity entity : entities) {
			entity.update();
		}
	}
	
	public void draw(Graphics2D g2) {
		
		Iterator<Entity> iterator = entities.iterator();
		while (iterator.hasNext()) {
			iterator.next().draw(g2);
		}
	}
}
