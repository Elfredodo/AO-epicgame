package model;

import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.ArrayList;
import java.util.List;
import state.CrusaderIdleState;
import state.CrusaderState;

public class CrusaderModel implements Subject {

    private Position position;
    private Orientation orientation;
    private final Position startPosition;
    private final World world;

    private final int maxHealth;
    private int health;
    private CrusaderState state;
    private final List<Observer> observers;

    public CrusaderModel(double startX, double startY, double startZ, World world) {
        this.position = new Position(startX, startY, startZ);
        this.orientation = Orientation.SOUTH;
        this.startPosition = this.position;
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
        Position nextPos = this.position.translatedRounded(dx, dy);
        if (!world.isWalkable(nextPos)) {
            return false;
        }
        this.position = nextPos;
        return true;
    }

    public void reduceHealth(int amount) {
        this.health = Math.max(0, this.health - amount);
    }

    public void restoreInitialAttributes() {
        this.position = this.startPosition;
        this.orientation = Orientation.SOUTH;
        this.health = this.maxHealth;
    }

    // --- Getters ---
    public Position getPosition() {
        return position;
    }

    public double getX() {
        return position.getX();
    }

    public double getY() {
        return position.getY();
    }

    public double getZ() {
        return position.getZ();
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public boolean isMoving() {
        return state.isMoving();
    }

    public boolean isAttacking() {
        return state.isAttacking();
    }

    public boolean isDead() {
        return state.isDead();
    }

    // --- Observer ---
    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void notifyCreated() {
        for (Observer observer : observers) {
            observer.onCrusaderCreated(position.getX(), position.getY(), position.getZ(), this.orientation);
            observer.onCrusaderHealthChanged(this.health, this.maxHealth);
        }
    }

    public void notifyMoved() {
        for (Observer observer : observers) {
            observer.onCrusaderMoved(position.getX(), position.getY(), position.getZ(), this.orientation);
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
            observer.onCrusaderReset(position.getX(), position.getY(), position.getZ(), this.orientation);
            observer.onCrusaderHealthChanged(this.health, this.maxHealth);
        }
    }
}