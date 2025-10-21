package entity;

import java.awt.Graphics2D;
import java.io.IOException;

import org.json.JSONException;
import org.json.JSONObject;

import component.Vector;
import main.GamePanel;
import scene.Level;

public class Player extends MovingEntity {
	
	private JSONObject playerConfig;
	private Vector screenPos;
	

	public Player(GamePanel gp, JSONObject playerConfig, int x, int y) {
		super(gp, playerConfig.getJSONObject("entity_config"), x, y);
		
		this.playerConfig = playerConfig;
		screenPos = new Vector(gp.screenWidth / 2 - gp.tileSize / 2, gp.screenHeight / 2 - gp.tileSize / 2);
		
		fsm.changeState("move_state");
	}
	
	private void findDirection() {
		
		if (!gp.keyHandler.Apressed && !gp.keyHandler.Dpressed) {
			if (velocityVector.getX() != 0) {
				velocityVector.setX(0);
			}
		}
		
		if (gp.keyHandler.Apressed) {
			if (velocityVector.getX() != -speed) {
				velocityVector.setX(-speed);
			}
		}
		
		if (gp.keyHandler.Dpressed) {
			if (velocityVector.getX() != speed) {
				velocityVector.setX(speed);
			}
		}
		
		// Jump input
	    if (gp.keyHandler.Wpressed && isGrounded) {
	        jump(jumpPower);
	    }
	}
	
	
	private void manageAnimations() {
		
		if (moveVector.getX() == speed) {
			if (isGrounded) {
				image.setAnimation("move_right");
			} else {
				image.setAnimation("jump_right");
			}
		}
		if (moveVector.getX() == -speed) {
			if (isGrounded) {
				image.setAnimation("move_left");
			} else {
				image.setAnimation("jump_left");
			}
		}
		if (moveVector.getX() == 0) {
			
			image.setAnimation("idle_" + image.getAnimation().split("_")[1]);
		}
	}
	
	
	public Vector getScreenPos() {
		
		return screenPos;
	}
	
	public void entityColision(MovingEntity entity, String direction) {
		
	}
	
	
	public void update() {
		
		findDirection();
		super.update();
		((Level) gp.owner).getColisionManager().checkEntityColision(this);
		manageAnimations();
	}
	
	public void draw(Graphics2D g2) {
		
		image.drawAt(g2, screenPos.getX(), screenPos.getY());
	}
}
