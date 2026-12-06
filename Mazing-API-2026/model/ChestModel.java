package model;

import java.util.ArrayList;
import java.util.List;

import state.ChestClosedState;
import state.ChestState;

public class ChestModel implements Subject{

    
    private final List<Observer> observers = new ArrayList<>();

    private final double x; 
    private final double y; 
    private final double z; 

    public ChestModel(double x, double y, double z){
        this.x = x; 
        this.y = y; 
        this.z = z; 
    }
    public double getX() {return x;}
    public double getY(){ return y;}
    public double getZ(){ return z;}

    private ChestState state = new ChestClosedState();

    public void interact() {
        state.interact(this);
    }

    public boolean isOpen() {
        return state.isOpen();
    }

    public void setState(ChestState state) {
        this.state = state;
        for (Observer observer : observers) {
            observer.onChestStateChanged(this);
        }
    }

    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

}