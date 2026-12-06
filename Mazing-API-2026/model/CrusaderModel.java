package model;

import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.ArrayList;
import java.util.List;
import state.CrusaderIdleState;
import state.CrusaderState;

public class CrusaderModel implements Subject {

    private double x;
    private double y;
    private double z;
    private Orientation orientation;
    private final double startX;
    private final double startY;
    private final double startZ;
    private final World world;

    private final int maxHealth;
    private int health;
    private CrusaderState state;
    private final List<Observer> observers;

    private static final double MIN_X = -0.5;
    private static final double MAX_X = 11;
    private static final double MIN_Y = -0.5;
    private static final double MAX_Y = 11;

    public CrusaderModel(double startX, double startY, double startZ, World world) {
        this.x = startX;
        this.y = startY;
        this.z = startZ;
        this.orientation = Orientation.SOUTH;
        this.startX = startX;
        this.startY = startY;
        this.startZ = startZ;
        this.maxHealth = 100;
        this.health = this.maxHealth;
        this.observers = new ArrayList<>();
        this.state = new CrusaderIdleState(this);
        this.world = world; 
    }

    // --- Acciones delegadas al estado actual ---
    public void move(double dx, double dy, Orientation newOrientation) {
        state.move(dx, dy, newOrientation);
    }

    public void stop() {
        state.stop();
    }

    public void attack(boolean hit) {
        state.attack(hit);
    }

    public void stopAttack() {
        state.stopAttack();
    }

    public void takeDamage(int amount) {
        state.takeDamage(amount);
    }

    public void reset() {
        state.reset();
    }

    // --- Operaciones internas utilizadas por los estados ---
    public void setState(CrusaderState newState) {
        this.state = newState;
    }

    public void setOrientation(Orientation orientation) {
        this.orientation = orientation;
    }

    public boolean tryUpdatePosition(double dx, double dy) {
        double nextX = this.x + dx;
        double nextY = this.y + dy;

        this.x = Math.round(nextX * 10) / 10.0;
        this.y = Math.round(nextY * 10) / 10.0;
       
        if (nextX >= MIN_X && nextX <= MAX_X && nextY >= MIN_Y && nextY <= MAX_Y && world.isWalkable(nextX, nextY)) {
            this.x = nextX;
            this.y = nextY;
            return true;
        }
        return false;
    }

    public void reduceHealth(int amount) {
        this.health = Math.max(0, this.health - amount);
    }

    public void restoreInitialAttributes() {
        this.x = this.startX;
        this.y = this.startY;
        this.z = this.startZ;
        this.orientation = Orientation.SOUTH;
        this.health = this.maxHealth;
    }

    // --- Getters ---
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public Orientation getOrientation() { return orientation; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public boolean isMoving() { return state.isMoving(); }
    public boolean isAttacking() { return state.isAttacking(); }
    public boolean isDead() { return state.isDead(); }

    // --- Observer ---
    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void notifyCreated() {
        for (Observer observer : observers) {
            observer.onCrusaderCreated(this.x, this.y, this.z, this.orientation);
            observer.onCrusaderHealthChanged(this.health, this.maxHealth);
        }
    }

    public void notifyMoved() {
        for (Observer observer : observers) {
            observer.onCrusaderMoved(this.x, this.y, this.z, this.orientation);
        }
    }

    public void notifyStopped() {
        for (Observer observer : observers) {
            observer.onCrusaderStopped();
        }
    }

    public void notifyAttackStarted() {
        for (Observer observer : observers) {
            observer.onCrusaderAttackStarted();
        }
    }

    public void notifyHealthChanged() {
        for (Observer observer : observers) {
            observer.onCrusaderHealthChanged(this.health, this.maxHealth);
        }
    }

    public void notifyDied() {
        for (Observer observer : observers) {
            observer.onCrusaderDied();
        }
    }

    public void notifyReset() {
        for (Observer observer : observers) {
            observer.onCrusaderReset(this.x, this.y, this.z, this.orientation);
            observer.onCrusaderHealthChanged(this.health, this.maxHealth);
        }
    }
}