package system;

import java.util.HashMap;
import java.util.Map;

import system.State;

public class FiniteStateMachine {
	
	
    private State currentState;
    private Map<String, State> states = new HashMap<>();

    
    public void addState(String name, State state) {
    	
        states.put(name, state);
    }

    
    public void changeState(String name) {
    	
        currentState = states.get(name);
        
        if (currentState != null) {
            currentState.enter();
        }
    }


    public void update() {
    	
        if (currentState != null) {
            currentState.update();
        }
    }

    
    public State getCurrentState() {
    	
        return currentState;
    }
}
