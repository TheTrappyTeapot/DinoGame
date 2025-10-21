package component;

import entity.Block;
import entity.Entity;

public class Tile {
	
	private Boolean solid;
	private Block block;

	public Tile() {
		
		solid = false;
		block = null;
	}
	
	public void colision(String direction) {
		if (block != null) {
			block.colision(direction);
		}
	}

	public void setSolid() {
		
		solid = true;
	}
	
	public Boolean getSolid() {
		
		return solid;
	}
	
	public void setBlock(Block block) {
		
		this.block = block;
	}
}