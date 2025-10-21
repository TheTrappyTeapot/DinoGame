package menu;

import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import component.Sprite;
import main.GamePanel;
import system.UserInterface;
import ui.EdtEntity;
import ui.UIButton;
import ui.UIPanel;

public class EntityMenu extends UIPanel {
	
	protected Sprite backPanel;
	protected UIButton closeMenuButton;
	protected EdtEntity entity;
	protected Boolean active = false;

	public EntityMenu(GamePanel gp, UserInterface ui, int layer, EdtEntity entity) {
		super(gp, ui, layer, 0, 0, 0, 0);
		this.entity = entity;
	}
	
	public void setupMenu() {
		setColisionArea(backPanel.getScaledWidth(), backPanel.getScaledHeight());
		setPos(entity.x + gp.tileSize, entity.y);
		
		try {
			closeMenuButton = new UIButton(gp, ui, layer, 0, 0, new JSONObject(new String(Files.readAllBytes(Paths.get(
					"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\closeMenuButton\\config.json"
					)))));
		} catch (JSONException | IOException e) {
			e.printStackTrace();
			System.out.println("Failed to load closeMenuButton JSON");
			return;
		}
		closeMenuButton.setPos(entity.x + (48 * gp.scale) + gp.tileSize, entity.y + (1 * gp.scale));
	}
	
	public void update() {
		if (!active) {
			return;
		}
		closeMenuButton.update();
		
		if (closeMenuButton.up) {
			close();
		}
	}
	
	public void moveBy(int x, int y) {
		this.x += x;
		this.y += y;
		closeMenuButton.moveBy(x,y);
	}
	
	public Boolean isActive() {
		return active;
	}
	
	public void open() {
		this.show();
		closeMenuButton.show();
		active = true;
	}
	
	public void close() {
		this.hide();
		closeMenuButton.hide();
		active = false;
	}
	
	public void draw(Graphics2D g2) {
		if (!active) {
			return;
		}
		if (backPanel != null) {
			backPanel.drawAt(g2, x, y);
		}
		closeMenuButton.draw(g2);
	}
}
