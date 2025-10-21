package main;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;



public class MouseHandler implements MouseMotionListener, MouseListener, MouseWheelListener {
	
	// Define attributes
	private int mouseX = 0;
	private int mouseY = 0;
    private int prevMouseX = 0;
    private int prevMouseY = 0;
    private int[] movementVector = {0, 0};
	private int[] pos = {0, 0};
	public boolean rmbPressed, lmbPressed, mmbPressed;
	public int scrollValue;
	
	@Override
	public void mouseDragged(MouseEvent e) {
		mouseMoved(e);
	}
	
	@Override
	public void mouseMoved(MouseEvent e) {
		prevMouseX = mouseX;
        prevMouseY = mouseY;
        
		mouseX = e.getX();
        mouseY = e.getY();
        
        pos[0] = mouseX;
        pos[1] = mouseY;
        
        movementVector[0] = mouseX - prevMouseX;
        movementVector[1] = mouseY - prevMouseY;
	}
	
	public int[] getPos() {
		return pos;
	}
	
	@Override
	public void mouseClicked(MouseEvent e) {
		
	}

	@Override
	public void mouseEntered(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void mouseExited(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON3) {
        	rmbPressed = true;
        } else if (e.getButton() == MouseEvent.BUTTON2) {
        	mmbPressed = true;
        } else if (e.getButton() == MouseEvent.BUTTON1) {
        	lmbPressed = true;
        }
	}

	public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON3) {
        	rmbPressed = false;
        } else if (e.getButton() == MouseEvent.BUTTON2) {
        	mmbPressed = false;
        } else if (e.getButton() == MouseEvent.BUTTON1) {
        	lmbPressed = false;
        }
	}

	public int[] getMovementVector() {
		return movementVector;
	}

	@Override
	public void mouseWheelMoved(MouseWheelEvent e) {
		
		scrollValue += e.getWheelRotation();
	}
}