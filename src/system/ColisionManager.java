package system;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;

import component.Sprite;
import component.Tile;
import entity.Block;
import entity.Entity;
import entity.MovingEntity;
import entity.Player;
import main.GamePanel;
import scene.Level;

public class ColisionManager {
	
	GamePanel gp;
	
	private Tile[][] tiles;
	private Sprite tileColisionAreaImage;
	private Sprite entityCheckTileAreaImage;
	private ArrayList<int[]> entityCheckTilePositions;
	private Boolean visible = false;
	
	public ColisionManager(GamePanel gp) {
		
		this.gp = gp;
		
		tileColisionAreaImage = new Sprite(gp, "/tiles/redTranslucentTile16x16.png");
		entityCheckTileAreaImage = new Sprite(gp, "/tiles/blueTranslucentTile16x16.png");
		
		entityCheckTilePositions = new ArrayList<>();
	}
	
	public void setTileColisionMapSize(int x, int y) {
		
		tiles = new Tile[y][x];
		
		for (int i = 0; i < y; i++) {
			for (int j = 0; j < x; j++) {
				tiles[i][j] = new Tile();
			}
		}
		
		System.out.println(tiles.length + " " + tiles[0].length);
	}
	
	public void addTile(int x, int y) {
		
		tiles[y][x].setSolid();
	}
	
	public void addItemTile(int x, int y, Block block) {
		
		tiles[y][x].setSolid();
		tiles[y][x].setBlock(block);
	}
	
	public void checkTileColision(MovingEntity entity) { // A light-load collision engine for tile collisions
		
		int screenX = 0;
		int screenY = 0;
		
		if (entity instanceof Player) {
			screenX = (int) ((Player) entity).getScreenPos().getX();
			screenY = (int) ((Player) entity).getScreenPos().getY();
		}
		
		// current x & y positions for each side of the entity
		int entityLeft = (int) (screenX + entity.getWorldPos().getX() + entity.getColisionArea().x - screenX);
		int entityRight = (int) (screenX + entity.getWorldPos().getX() + entity.getColisionArea().x + entity.getColisionArea().width - screenX);
		int entityTop = (int) (screenY + entity.getWorldPos().getY() + entity.getColisionArea().y - screenY);
		int entityBottom = (int) (screenY + entity.getWorldPos().getY() + entity.getColisionArea().y + entity.getColisionArea().height - screenY);
		
		// potential future x & y positions for each side of the entity
		int ghostLeft = (int) (entityLeft + entity.getMoveVector().getX());
		int ghostRight = (int) (entityRight + entity.getMoveVector().getX());
		int ghostTop = (int) (entityTop + entity.getMoveVector().getY());
		int ghostBottom = (int) (entityBottom + entity.getMoveVector().getY());
		
		// current x tile positions that the ghost will overlap with
		int entityLeftTile = ((entityLeft) - (entityLeft % gp.tileSize)) / gp.tileSize;
		int entityRightTile = ((entityRight) - (entityRight % gp.tileSize)) / gp.tileSize;
		
		// potential future x & y tile positions that the ghost will overlap with
		int left = ((ghostLeft) - (ghostLeft % gp.tileSize)) / gp.tileSize;
		int right = ((ghostRight) - (ghostRight % gp.tileSize)) / gp.tileSize;
		int top = ((ghostTop) - (ghostTop % gp.tileSize)) / gp.tileSize;
		int bottom = ((ghostBottom) - (ghostBottom % gp.tileSize)) / gp.tileSize;
		
		Boolean topColision = false;
		Boolean bottomColision = false;
		Boolean leftColision = false;
		Boolean rightColision = false;
		
		// a list of positions that corrospond to tiles on the map, more spesifically only the tiles that the entity is checking for colisions with.
		entityCheckTilePositions.clear();
				
		// list for all horizontal tiles and all vertical tiles that the ghost overlaps with if the entity colisionArea is bigger than 1 tile
		ArrayList<Integer> horizontalTilePositions = new ArrayList<>();
		for (int i = 0; i <= (right - left); i++) {
			horizontalTilePositions.add(left + i);
			entityCheckTilePositions.add(new int[] {left + i,top});
			entityCheckTilePositions.add(new int[] {left + i,bottom});
		}
		ArrayList<Integer> verticalTilePositions = new ArrayList<>();
		for (int i = 0; i <= (bottom - top); i++) {
			verticalTilePositions.add(top + i);
			entityCheckTilePositions.add(new int[] {right,top + i});
			entityCheckTilePositions.add(new int[] {left,top + i});
		}
		
		// edge collisions
		if (horizontalTilePositions.size() <= 2) { // top collision
			if (tiles[top][right].getSolid() && tiles[top][left].getSolid()) {
				entity.getMoveVector().adjust(0, gp.tileSize - ((ghostTop + gp.tileSize) % gp.tileSize));
				entity.getVelocityVector().setY(0);
				topColision = true;
				tiles[top][right].colision("bottom");
				tiles[top][left].colision("bottom");
				entity.staticObjectColision("top");
			}
		} else if (horizontalTilePositions.size() > 2) {
			for (int i = 1; i < (horizontalTilePositions.size() - 1); i++) {
				if (tiles[top][horizontalTilePositions.get(i)].getSolid()) {
					entity.getMoveVector().adjust(0, gp.tileSize - ((ghostTop + gp.tileSize) % gp.tileSize));
					entity.getVelocityVector().setY(0);
					topColision = true;
					tiles[top][horizontalTilePositions.get(i)].colision("bottom");
					entity.staticObjectColision("top");
					break;
				}
			}
		}
			
		if (horizontalTilePositions.size() <= 2) { // bottom collision
			if (tiles[bottom][right].getSolid() && tiles[bottom][left].getSolid()) {
				entity.getMoveVector().adjust(0, -((ghostBottom % gp.tileSize) + 1));
				bottomColision = true;
				entity.staticObjectColision("bottom");
			}
		} else if (horizontalTilePositions.size() > 2) {
			for (int i = 1; i < (horizontalTilePositions.size() - 1); i++) {
				if (tiles[bottom][horizontalTilePositions.get(i)].getSolid()) {
					entity.getMoveVector().adjust(0, -((ghostBottom % gp.tileSize) + 1));
					bottomColision = true;
					entity.staticObjectColision("bottom");
					break;
				}
			}
		}
		
		if (verticalTilePositions.size() <= 2) { // left collision
			if (tiles[top][left].getSolid() && tiles[bottom][left].getSolid()) {
				entity.getMoveVector().adjust(gp.tileSize - ((ghostLeft + gp.tileSize) % gp.tileSize), 0);
				leftColision = true;
				entity.staticObjectColision("left");
			}
		} else if (verticalTilePositions.size() > 2) {
			for (int i = 1; i < (verticalTilePositions.size() - 1); i++) {
				if (tiles[verticalTilePositions.get(i)][left].getSolid()) {
					entity.getMoveVector().adjust(gp.tileSize - ((ghostLeft + gp.tileSize) % gp.tileSize), 0);
					leftColision = true;
					entity.staticObjectColision("left");
					break;
				}
			}
		}
		
		if (verticalTilePositions.size() <= 2) {
			if (tiles[top][right].getSolid() && tiles[bottom][right].getSolid()) {
				entity.getMoveVector().adjust(-((ghostRight % gp.tileSize) + 1), 0);
				rightColision = true;
				entity.staticObjectColision("right");
			}
		} else if (verticalTilePositions.size() > 2) { // right collision
			for (int i = 1; i < (verticalTilePositions.size() - 1); i++) {
				if (tiles[verticalTilePositions.get(i)][right].getSolid()) {
					entity.getMoveVector().adjust(-((ghostRight % gp.tileSize) + 1), 0);
					rightColision = true;
					entity.staticObjectColision("right");
					break;
				}
			}
		}
		
		// corner collisions
		if (tiles[top][left].getSolid() && !topColision && !leftColision) {
			int penetrationX = gp.tileSize - (ghostLeft % gp.tileSize);
			int penetrationY = gp.tileSize - (ghostTop % gp.tileSize);
			if (penetrationX < penetrationY) {
				entity.getMoveVector().adjust(gp.tileSize - ((ghostLeft + gp.tileSize) % gp.tileSize), 0);
			} else {
				entity.getMoveVector().adjust(0, gp.tileSize - ((ghostTop + gp.tileSize) % gp.tileSize));
				entity.getVelocityVector().setY(0);
				tiles[top][left].colision("bottom");
			}
		}
		if (tiles[top][right].getSolid() && !topColision && !rightColision) {
			int penetrationX = (ghostRight + gp.tileSize) % gp.tileSize;
			int penetrationY = gp.tileSize - (ghostTop % gp.tileSize);
			if (penetrationX < penetrationY) {
				entity.getMoveVector().adjust(-((ghostRight % gp.tileSize) + 1), 0);
			} else {
				entity.getMoveVector().adjust(0, gp.tileSize - ((ghostTop + gp.tileSize) % gp.tileSize));
				entity.getVelocityVector().setY(0);
				tiles[top][right].colision("bottom");
			}
		}
		if (tiles[bottom][left].getSolid() && !bottomColision && !leftColision) {
			int penetrationX = gp.tileSize - (ghostLeft % gp.tileSize);
			int penetrationY = (ghostBottom + gp.tileSize) % gp.tileSize;
			if (penetrationX < penetrationY) {
				entity.getMoveVector().adjust(gp.tileSize - ((ghostLeft + gp.tileSize) % gp.tileSize), 0);
			} else {
				entity.getMoveVector().adjust(0, -((ghostBottom % gp.tileSize) + 1));
			}
		}
		if (tiles[bottom][right].getSolid() && !bottomColision && !rightColision) {
			int penetrationX = (ghostRight + gp.tileSize) % gp.tileSize;
			int penetrationY = (ghostBottom + gp.tileSize) % gp.tileSize;
			if (penetrationX < penetrationY) {
				entity.getMoveVector().adjust(-((ghostRight % gp.tileSize) + 1), 0);
			} else {
				entity.getMoveVector().adjust(0, -((ghostBottom % gp.tileSize) + 1));
			}
		}
		
		// this code is for checking that the entity in constant contact with a surface
		int bottomOffsetBy1 = ((ghostBottom + 1) - ((ghostBottom + 1) % gp.tileSize)) / gp.tileSize;
		
		if ((int) (entityBottom + entity.getMoveVector().getY()) % gp.tileSize == (gp.tileSize - 1) 
				&& (tiles[bottomOffsetBy1][entityLeftTile].getSolid() || tiles[bottomOffsetBy1][entityRightTile].getSolid())) {
			entity.setIsGrounded(true);
		} else {
			entity.setIsGrounded(false);
		}
	}

	public void checkEntityColision(MovingEntity focusEntity) {
		
		for (Entity entityInstance : ((Level) gp.owner).getEntityManager().getEntities()) {
			
			if (entityInstance instanceof MovingEntity && entityInstance != focusEntity) {
				
				MovingEntity entity = (MovingEntity) entityInstance;
				
				Rectangle entityRect = new Rectangle(
						entity.getColisionArea().x + (int) entity.getWorldPos().getX(),
						entity.getColisionArea().y + (int) entity.getWorldPos().getY(),
						entity.getColisionArea().width,
						entity.getColisionArea().height
						);
				Rectangle focusEntityRect = new Rectangle(
						focusEntity.getColisionArea().x + (int) focusEntity.getWorldPos().getX(),
						focusEntity.getColisionArea().y + (int) focusEntity.getWorldPos().getY(),
						focusEntity.getColisionArea().width,
						focusEntity.getColisionArea().height
						);
				
				if (focusEntityRect.intersects(entityRect)) {
					
					String entityCollideDirection = "none";
					String focusEntityCollideDirection = "none";
					
					Rectangle intersectionRect = entityRect.intersection(focusEntityRect);
					
					if (intersectionRect.width < intersectionRect.height) {
						if (entityRect.x < focusEntityRect.x) {
							focusEntityCollideDirection = "left";
							entityCollideDirection = "right";
						}
						if (entityRect.x > focusEntityRect.x) {
							focusEntityCollideDirection = "right";
							entityCollideDirection = "left";
						}
					}
					
					if (intersectionRect.width > intersectionRect.height) {
						if (entityRect.y < focusEntityRect.y) {
							focusEntityCollideDirection = "top";
							entityCollideDirection = "bottom";
						}
						if (entityRect.y > focusEntityRect.y) {
							focusEntityCollideDirection = "bottom";
							entityCollideDirection = "top";
						}
					}
					
					focusEntity.entityColision(entity, focusEntityCollideDirection);
					((MovingEntity) entityInstance).entityColision(focusEntity, entityCollideDirection);
				}
			}
		}
	}
		
	public void drawTileColisionAreas(Graphics2D g2) {
		
		for (int y = 0; y < tiles.length; y++) {
			for (int x = 0; x < tiles[0].length; x++) {
				if (tiles[y][x].getSolid()) {
					
					float screenX = x * gp.tileSize - ((Level) gp.owner).getPlayer().getWorldPos().getX() + ((Level) gp.owner).getPlayer().getScreenPos().getX();
					float screenY = y * gp.tileSize - ((Level) gp.owner).getPlayer().getWorldPos().getY() + ((Level) gp.owner).getPlayer().getScreenPos().getY();
					
					tileColisionAreaImage.drawAt(g2, screenX, screenY);
				}
			}
		}
	}
	
	public void drawEntityCheckTileColisionAreas(Graphics2D g2) {
		
		for (int[] tilePos : entityCheckTilePositions) {
			
			float screenX = tilePos[0] * gp.tileSize - ((Level) gp.owner).getPlayer().getWorldPos().getX() + ((Level) gp.owner).getPlayer().getScreenPos().getX();
			float screenY = tilePos[1] * gp.tileSize - ((Level) gp.owner).getPlayer().getWorldPos().getY() + ((Level) gp.owner).getPlayer().getScreenPos().getY();
			
			entityCheckTileAreaImage.drawAt(g2, screenX, screenY);
		}
	}
	
	public void drawSolidEntityColisionAreas(Graphics2D g2) {
		
		for (Entity entity : ((Level) gp.owner).getEntityManager().getEntities()) {
			
			if (entity instanceof MovingEntity) {
				
				Rectangle colisionArea = ((MovingEntity) entity).getColisionArea();
				
				float screenX = entity.getWorldPos().getX() - ((Level) gp.owner).getPlayer().getWorldPos().getX() + ((Level) gp.owner).getPlayer().getScreenPos().getX();
				float screenY = entity.getWorldPos().getY() - ((Level) gp.owner).getPlayer().getWorldPos().getY() + ((Level) gp.owner).getPlayer().getScreenPos().getY();
				
				g2.setColor(Color.RED);
				
				g2.drawRect((int) screenX + colisionArea.x, (int) screenY + colisionArea.y, colisionArea.width, colisionArea.height);
			}
		}
	}

	public void drawAllColisionAreas(Graphics2D g2) {
		
		if (visible) {
			drawTileColisionAreas(g2);
			drawEntityCheckTileColisionAreas(g2);
			drawSolidEntityColisionAreas(g2);
		}
	}
	
	public void setVisible(Boolean visible) {this.visible = visible;}
	public Boolean getVisible() {return visible;}
	public void toggleVisible() {
		visible = !visible;
	}
}








