package ui;

import main.GamePanel;
import system.UserInterface;

public class UIToggleButton extends UIButton {

	public Boolean active = false;

	public UIToggleButton(GamePanel gp, UserInterface ui, int layer, int x, int y, Object config) {
		super(gp, ui, layer, x, y, config);
	}
	
	@Override
	public void updateImageState() {
		if (pressed) {
			image.setAnimation("pressed");
			return;
		}
		if (active) {
			image.setAnimation("active");
			return;
		}
		if (hovered) {
			image.setAnimation("hovered");
			return;
		}
		image.setAnimation("inactive");
	}
	
	@Override
	protected void onUp() {
		if (active) {
			active = false;
		} else {
			active = true;
		}
	}
}
