package entity;

import org.json.JSONObject;

import main.GamePanel;
import scene.Level;

public class Goomba extends SlidingEntity {

	public Goomba(GamePanel gp, JSONObject entityConfig, int x, int y) {
		super(gp, entityConfig, x * gp.tileSize, y * gp.tileSize);
		
		image.setAnimation("woddle_right");
		fsm.changeState("move_state");
	}
	
	protected void manageAnimations() {
		
		if (moveVector.getX() > 0) {
			
			image.setAnimation("woddle_right");
		}
		if (moveVector.getX() < 0) {
			 
			image.setAnimation("woddle_left");
		}
	}
	
	public void entityColision(MovingEntity entity, String direction) {
		
		if (entity.getName() == "player" && direction.equals("top")) {
			
			System.out.println("+100");
			((Level) gp.owner).getPlayer().jump(6);
			((Level) gp.owner).getEntityManager().removeEntityAtStartOfNextLoop(this);
		}
		if (entity.getName() == "player" && (direction.equals("left") || direction.equals("right"))) {
			
			System.out.println("ouch!");
		}
	}
	
	public void update() {
		
		super.update();
		manageAnimations();
	}
}
