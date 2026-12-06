package model;

import java.util.ArrayList;
import java.util.List;

import state.ChestClosedState;
import state.ChestState;

import fr.ubordeaux.ao.mazing.view.Orientation;

public class ChestModel implements Subject{

    
    private final List<Observer> observers = new ArrayList<>();

    private final double x; 
    private final double y; 
    private final double z; 
    private final Orientation orientation; 

    public ChestModel(double x, double y, double z, Orientation orientation, ChestState state) {
        this.x = x; 
        this.y = y; 
        this.z = z; 
        this.state = state;
        this.orientation = orientation;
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

    public Orientation getOrientation() {
        return orientation;
    }

}