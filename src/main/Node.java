package main;

public class Node {
	
	public GamePanel gp;
	protected String name = "No name";
	
	public Node(GamePanel gp) {
		this.gp = gp;
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
}
