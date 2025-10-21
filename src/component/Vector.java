package component;

public class Vector {
	
	private float x;
	private float y;
	
	public Vector(float x, float y) {
		
		this.x = x;
		this.y = y;
	}
	
	public float getX() {return x;}
	public void setX(float x) {this.x = x;}
	public void shiftX(float offset) {x += offset;}
	
	public float getY() {return y;}
	public void setY(float y) {this.y = y;}
	public void shiftY(float offset) {y += offset;}
	
	public void clear() {x = 0; y = 0;}

	public void adjust(int x, int y) {shiftX(x); shiftY(y);}

}