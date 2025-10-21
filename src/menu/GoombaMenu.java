package menu;

import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.json.JSONException;
import org.json.JSONObject;

import component.Sprite;
import entity.Goomba;
import main.GamePanel;
import system.UserInterface;
import ui.EdtGoomba;
import ui.UIButton;

public class GoombaMenu extends EntityMenu {
	
	private UIButton leftButton;
	private UIButton rightButton;

	public GoombaMenu(GamePanel gp, UserInterface ui, int layer, EdtGoomba entity) {
		super(gp, ui, layer, entity);
		
		backPanel = new Sprite(gp, "/userinterface/goomba_menu/backpanel.png");
		setupMenu();
	}
	
	public void setupMenu() {
		super.setupMenu();
		
		try {
			leftButton = new UIButton(gp, ui, layer, 0, 0, new JSONObject(new String(Files.readAllBytes(Paths.get(
					"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\bubble_arrows\\left\\config.json"
					)))));
		} catch (JSONException | IOException e) {
			e.printStackTrace();
			System.out.println("Failed to load leftButton JSON");
			return;
		}
		leftButton.setPos(entity.x + (18 * gp.scale) + gp.tileSize, entity.y + (14 * gp.scale));
		leftButton.hide();
		
		
		try {
			rightButton = new UIButton(gp, ui, layer, 0, 0, new JSONObject(new String(Files.readAllBytes(Paths.get(
					"C:\\Users\\Georg\\OneDrive\\Documents\\---- IMPORTANT THINGS ----\\Dino Game\\res\\userinterface\\bubble_arrows\\right\\config.json"
					)))));
		} catch (JSONException | IOException e) {
			e.printStackTrace();
			System.out.println("Failed to load rightButton JSON");
			return;
		}
		rightButton.setPos(entity.x + (33 * gp.scale) + gp.tileSize, entity.y + (14 * gp.scale));
		rightButton.hide();
	}
	
	public void configureButtonStates() {
		
		leftButton.clearStates();
		rightButton.clearStates();
		leftButton.unlock();
		rightButton.unlock();
		
		if (((EdtGoomba) entity).getDirection().equals("left")) {
			leftButton.pressed = true;
			rightButton.updateImageState();
			leftButton.lock();
		}
		if (((EdtGoomba) entity).getDirection().equals("right")) {
			rightButton.pressed = true;
			leftButton.updateImageState();
			rightButton.lock();
		}
	}
	
	public void moveBy(int x, int y) {
		super.moveBy(x, y);
		leftButton.moveBy(x, y);
		rightButton.moveBy(x, y);
	}
	
	public void open() {
		super.open();
		leftButton.show();
		rightButton.show();
		configureButtonStates();
	}
	
	public void close() {
		super.close();
		leftButton.hide();
		rightButton.hide();
	}
	
	public void update() {
		super.update();
		
		leftButton.update();
		rightButton.update();
		
		if (leftButton.down) {
			((EdtGoomba) entity).setDirection("left");
			configureButtonStates();
		}
		
		if (rightButton.down) {
			((EdtGoomba) entity).setDirection("right");
			configureButtonStates();
		}
	}
	
	public void draw(Graphics2D g2) {
		super.draw(g2);
		leftButton.draw(g2);
		rightButton.draw(g2);
	}
}
