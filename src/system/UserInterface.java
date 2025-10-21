package system;

import java.awt.Graphics2D;
import java.util.ArrayList;

import main.GamePanel;
import main.Node;
import ui.UIPanel;

public class UserInterface extends Node {
	
	private ArrayList<UIPanel> allPanels = new ArrayList<>();
	public ArrayList<UIPanel> selecetdPanels = new ArrayList<>();
	
	public UserInterface(GamePanel gp) {
		super(gp);
	}
	
	public void addPanel(UIPanel panel) {
		allPanels.add(panel);
	}
	
	public Boolean isSelected(UIPanel panel) {
		for (UIPanel selecetdPanel : selecetdPanels) {
			if (selecetdPanel.equals(panel)) {
				return true;
			}
		}
		return false;
	}
	
	private void selectPanel() {
		int mouseX = gp.mouseHandler.getPos()[0];
		int mouseY = gp.mouseHandler.getPos()[1];
		int topLayer = 0;
		
		selecetdPanels.clear();
		
		for (UIPanel panel : allPanels) {
			if (panel.contains(mouseX, mouseY)) {
				if (panel.getLayer() > topLayer) {
					topLayer = panel.getLayer();
				}
			}
		}
		for (UIPanel panel : allPanels) {
			if (panel.getLayer() == topLayer) {
				selecetdPanels.add(panel);
			} else {
				panel.setWasSelectedLastLoop(false);
			}
		}
	}
	
	public void update() {
		selectPanel();
		for (UIPanel panel: allPanels) {
			panel.update();
		}
		for (UIPanel panel: selecetdPanels) {
			panel.setWasSelectedLastLoop(true);
		}
	}

	public void draw(Graphics2D g2) {
		for (UIPanel panel: allPanels) {
			panel.draw(g2);
		}
	}
}
