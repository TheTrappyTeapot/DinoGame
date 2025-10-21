package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {
	

	// Some useless shit that breaks the program if i get rid of it so here it is just fucking around wasting my time
	public void keyTyped(KeyEvent e) {}
	
	// Define attributes
	public boolean Wpressed, Spressed, Apressed, Dpressed, Epressed, Zpressed, SpacebarPressed, ShiftPressed, ESCpressed, BackSpacePressed, CtrlPressed;

	// Key pressed sensor 
	@Override
	public void keyPressed(KeyEvent e) { // This method is not being called (Problem Is Here)
		
		int code = e.getKeyCode();
		// The console will output this message when in main menu and any key is pressed but no message when in level1 (example2)
		if (code == KeyEvent.VK_W) {Wpressed = true;}
		if (code == KeyEvent.VK_S) {Spressed = true;}
		if (code == KeyEvent.VK_A) {Apressed = true;}
		if (code == KeyEvent.VK_D) {Dpressed = true;}
		if (code == KeyEvent.VK_E) {Epressed = true;}
		if (code == KeyEvent.VK_SPACE) {SpacebarPressed = true;}
		if (code == KeyEvent.VK_SHIFT) {ShiftPressed = true;}
		if (code == KeyEvent.VK_ESCAPE) {ESCpressed = true;}
		if (code == KeyEvent.VK_BACK_SPACE) {BackSpacePressed = true;}
		if (code == KeyEvent.VK_Z) {Zpressed = true;}
		if (code == KeyEvent.VK_CONTROL) {CtrlPressed = true;}
	}

	// Key released sensor 
	@Override
	public void keyReleased(KeyEvent e) {
		
		int code = e.getKeyCode();
		
		if (code == KeyEvent.VK_W) {Wpressed = false;}
		if (code == KeyEvent.VK_S) {Spressed = false;}
		if (code == KeyEvent.VK_A) {Apressed = false;}
		if (code == KeyEvent.VK_D) {Dpressed = false;}
		if (code == KeyEvent.VK_E) {Epressed = false;}
		if (code == KeyEvent.VK_SPACE) {SpacebarPressed = false;}
		if (code == KeyEvent.VK_SHIFT) {ShiftPressed = false;}
		if (code == KeyEvent.VK_ESCAPE) {ESCpressed = false;}
		if (code == KeyEvent.VK_BACK_SPACE) {BackSpacePressed = false;}
		if (code == KeyEvent.VK_Z) {Zpressed = false;}
		if (code == KeyEvent.VK_CONTROL) {CtrlPressed = false;}
	}
	
	public void checkExists() {
		System.out.println("yep, key thinggy exists");
	}
}
