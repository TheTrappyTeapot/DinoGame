package entity;

import org.json.JSONObject;

import main.GamePanel;
import scene.Level;

public class Mushroom extends SlidingEntity {

	public Mushroom(GamePanel gp, JSONObject entityConfig, int x, int y) {
		super(gp, entityConfig, x, y);
		
		name = "red_mushroom";
		image.setAnimation("bobbing");
		fsm.changeState("emerge_state");
	}
	
	public void entityColision(MovingEntity entity, String direction) {
		
		if (entity.getName() == "player") {
			
			System.out.println("+100");
			((Level) gp.owner).getEntityManager().removeEntityAtStartOfNextLoop(this);
		}
	}
}
