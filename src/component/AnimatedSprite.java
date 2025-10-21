package component; 

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

import main.GamePanel;

public class AnimatedSprite extends Sprite {
	
	JSONObject config;
	
	private ArrayList<Animation> animations = new ArrayList<>();
	
	Sprite characterSet;
	int frameWidth;
	int frameHeight;
	
	boolean locked = false;
	
	Animation currentAnimation;
	

	public AnimatedSprite(GamePanel gp, JSONObject config) {
		super(gp, "/nothing.png");
		
		this.config = config;
		
		configureObject(config);
	}
	
	
	public AnimatedSprite(GamePanel gp) {
		super(gp, "/nothing.png");
	}

	public void configureObject(JSONObject config) {
		
		this.frameWidth = config.getInt("frame_width");
		this.frameHeight = config.getInt("frame_height");
		
		characterSet = new Sprite(gp, config.getString("character_set"));
		
		JSONArray animationsData = config.getJSONArray("animations");
		
		for (int index = 0; index < animationsData.length(); index++) {
			
			animations.add(new Animation(this, animationsData.getJSONObject(index)));
		}
		
		currentAnimation = animations.get(0);
	}
	
	public void lockAnimation(String name) {
		setAnimation(name);
		locked = true;
	}
	
	public void unlock() {
		locked = false;
	}
	
	public void setAnimation(String name) {
		
		if (locked) {
			return;
		}
		
		for (Animation animation : animations) {
			if (animation.name.equals(name) && animation != currentAnimation) {
				currentAnimation = animation;
				currentAnimation.start();
				image = currentAnimation.currentFrame.image;
			}
		}
	}
	
	public String getAnimation() {
		
		return currentAnimation.name;
	}
	
	public void addAnimation(String name, BufferedImage[] frames, int duration) {
		animations.add(new Animation(this, name, frames, duration));
	}
	
	public void addImage(String name, BufferedImage image) {
		animations.add(new Animation(this, name, new BufferedImage[] {image}, 0) );
		}
	
	public void update() {
		
		currentAnimation.update();
	}
}

class Animation {
	
	JSONObject animationData;
	AnimatedSprite owner;
	
	String name;
	
	ArrayList<Frame> frames = new ArrayList<>();;
	Frame currentFrame;
	int currentFrameIndex = 0;
	int maxFrames = 0;
	int currentFrameStartTick = 0;
	
	public Animation(AnimatedSprite owner, JSONObject animationData) {
		
		this.animationData = animationData;
		this.owner = owner;
		
		buildAnimation();
	}

	public Animation(AnimatedSprite owner, String name, BufferedImage[] frames, int duration) {
		this.owner = owner;
		this.name = name;
		maxFrames = frames.length;
		
		for (int i = 0; i < maxFrames; i++) {
			this.frames.add(new Frame(frames[i], duration));
		}
		currentFrame = this.frames.get(currentFrameIndex);
		owner.setImage(currentFrame.image);
	}

	private void buildAnimation() {
		
		name = animationData.getString("name");
		
		JSONArray framesData = animationData.getJSONArray("frames");
		maxFrames = framesData.length();
		
		for (int i = 0; i < maxFrames; i++) {
			
			JSONObject frameData = framesData.getJSONObject(i);
			BufferedImage frameImage = owner.characterSet.getSubImage(frameData.getInt("csX") * owner.frameWidth, frameData.getInt("csY") * owner.frameHeight, owner.frameWidth, owner.frameHeight);
			
			frames.add(new Frame(frameImage, frameData.getInt("duration")));
		}
		
		currentFrame = frames.get(currentFrameIndex);
		owner.setImage(currentFrame.image);
	}
	
	public void start() {currentFrameIndex = 0; currentFrameStartTick = owner.gp.tick;}
	
	public void update() {
		
		if (currentFrameStartTick + currentFrame.duration <= owner.gp.tick) {
			
			currentFrameStartTick = owner.gp.tick;
			currentFrameIndex++;
			
			if (currentFrameIndex >= maxFrames) {
				currentFrameIndex = 0;
			}
			
			currentFrame = frames.get(currentFrameIndex);
			owner.setImage(currentFrame.image);
		}
	}
}

class Frame {
	
	BufferedImage image;
	int duration;
	
	public Frame(BufferedImage image, int duration) {
		
		this.image = image;
		this.duration = duration;
	}
}