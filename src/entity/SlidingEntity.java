package entity;


import org.json.JSONObject;

import main.GamePanel;
import system.State;

public class SlidingEntity extends MovingEntity {

	public SlidingEntity(GamePanel gp, JSONObject entityConfig, int x, int y) {
		super(gp, entityConfig, x, y);
		velocityVector.setX(speed);
	}
	
	public void staticObjectColision(String direction) {
		setDirection(direction);
	}
	
	public void setDirection(String direction) {
		if (direction.equals("left")) {
			velocityVector.setX(speed);
		}
		if (direction.equals("right")) {
			velocityVector.setX(-speed);
		}
	}
}
