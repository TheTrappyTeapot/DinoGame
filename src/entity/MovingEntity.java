package entity;

import java.awt.Rectangle;

import org.json.JSONObject;

import component.Vector;
import main.GamePanel;
import scene.Level;
import system.FiniteStateMachine;
import system.State;

public class MovingEntity extends Entity {
	
	protected FiniteStateMachine fsm;
	protected Rectangle colisionArea;
	protected Vector moveVector;
	protected Vector preColisionMoveVector;
	protected Vector velocityVector;
	protected int speed;
	protected float jumpPower = 0;
	protected boolean isGrounded = false;
	
	
	public MovingEntity(GamePanel gp, JSONObject entityConfig, int x, int y) {
		super(gp, entityConfig.getJSONObject("image_config"), x, y);
		
		setColisionArea(entityConfig.getJSONObject("colision_area_config"));
		
		moveVector = new Vector(0,0);
		preColisionMoveVector = new Vector(0,0);
		velocityVector = new Vector(0,0);
		speed = entityConfig.getInt("speed");
		jumpPower = entityConfig.getInt("jump_power");
		
		fsm = new FiniteStateMachine();
		initiateStates();
		fsm.changeState("inactive_state");
	}
	
	
	protected void initiateStates() {
		
		fsm.addState("inactive_state", new InactiveState());
		fsm.addState("emerge_state", new EmergeState());
		fsm.addState("move_state", new MoveState());
	}
	
	private class InactiveState implements State {

		public void enter() {
			
			image.hide();
		}

		public void update() {
			
		}

		public void exit() {
			
		}
	}
	
	private class EmergeState implements State {
		
		int emergeFrames = 30;
		int currentFrame = 0;
		
		public void enter() {
			
			image.show();
			
			moveVector.setY(-(gp.tileSize / emergeFrames));
		}

		public void update() {
			
			if (currentFrame >= emergeFrames) {
				
				exit();
			}
			
			move();
			
			currentFrame++;
		}

		public void exit() {
			
			fsm.changeState("move_state");
		}
	}
	
	private class MoveState implements State {

		public void enter() {
			image.show();
		}

		public void update() {
			
			updateMovement();
		}

		public void exit() {
			
		}
	}
	
	public FiniteStateMachine getFSM() {return fsm;}
	
	public Vector getMoveVector() {return moveVector;}
	public Vector getPreColisionMoveVector() {return preColisionMoveVector;}
	public Vector getVelocityVector() {return velocityVector;}
	
	
	public void setIsGrounded(Boolean b) {isGrounded = b;}
	
	
	protected void setColisionArea(int x, int y, int width, int height) {
		
		colisionArea = new Rectangle(x, y, width, height);
	}
	
	
	protected void setColisionArea(JSONObject colisionAreaConfig) {
		
		colisionArea = new Rectangle(
				colisionAreaConfig.getInt("x") * gp.scale,   
				colisionAreaConfig.getInt("y") * gp.scale, 
				colisionAreaConfig.getInt("width") * gp.scale, 
				colisionAreaConfig.getInt("height") * gp.scale
				);
	}
	
	
	public Rectangle getColisionArea() {return colisionArea;}
	
	
	public void entityColision(MovingEntity foreignEntity, String direction) {}
	
	
	public void staticObjectColision(String direction) {}
	
	
	public void applyGravity() {
		
		if (!isGrounded) {
			velocityVector.shiftY(gp.gravity);
			if (velocityVector.getY() >= gp.terminalVelocity) {
				velocityVector.setY(gp.terminalVelocity);
			}
		} else {
			velocityVector.setY(0);
		}
	}
	
	
	public void jump(float power) {
		velocityVector.setY(-power);
        isGrounded = false;
	}
	
	protected void move() {
		
		worldPos.shiftX(moveVector.getX());
		worldPos.shiftY(moveVector.getY());
	}
	
	public void updateMovement() {
		
		moveVector.clear();
		
		applyGravity();
		
		moveVector.setX(velocityVector.getX());
		moveVector.setY(velocityVector.getY());
		
		preColisionMoveVector.setX(moveVector.getX());
		preColisionMoveVector.setY(moveVector.getY());
		
		((Level) gp.owner).getColisionManager().checkTileColision(MovingEntity.this);
		
		move();
	}
	
	public void update() {
		
		fsm.update();
		image.update();
	}
}
