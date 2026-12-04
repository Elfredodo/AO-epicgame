package model;

import java.util.ArrayList;
import java.util.List;

import javax.swing.plaf.TreeUI;

import fr.ubordeaux.ao.mazing.view.Orientation;

public class CrusaderModel implements Subject{
    
    private double x;
    private double y;
    private double z;
    private Orientation orientation;

    private final double startX;
    private final double startY;
    private final double startZ;

    private boolean moving;
    private boolean attacking; 
    private final List<Observer> observers;

    private final int maxHealth;
    private int health;
    private boolean dead;


    //For the collision detection, we define the boundaries of the grid where the crusader can move
    private static final double MIN_X = -0.5;
    private static final double MAX_X = 9.5;
    private static final double MIN_Y = -0.5;
    private static final double MAX_Y = 9.5;

    public CrusaderModel(double startX, double startY, double startZ) {
        this.x = startX;
        this.y = startY;
        this.z = startZ;
        this.orientation = Orientation.SOUTH;

        this.startX = startX;
        this.startY = startY;
        this.startZ = startZ;

        this.moving = false;
        this.attacking = false;
        this.observers = new ArrayList<>();

        this.maxHealth = 100;
        this.health = this.maxHealth;
        this.dead = false;
    }

    public void move(double dx, double dy, Orientation newOrientation) {
        if(this.dead) {
            return;
        }
        double nextX = this.x + dx;
        double nextY = this.y + dy;

        // Update the orientation 
        this.orientation = newOrientation;

        // Check if the next position is within the defined boundaries before updating the position
        if (nextX >= MIN_X && nextX <= MAX_X && nextY >= MIN_Y && nextY <= MAX_Y) {
            this.x = nextX;
            this.y = nextY;
        } 

        this.moving = true;
        notifyMoved();
    }

    public void stop() {
        if (this.moving) {
            this.moving = false;
            notifyStopped();
        }
    }

    public void attack(boolean hit){
                if(this.dead) {
            return;
        }
        if (hit && !this.attacking) {
            this.attacking = true;
            notifyAttackStarted();
        } else if (!hit){
            this.attacking = false;
        }
        
    }

    public void stopAttack() {
        this.attacking = false;
    
    }

    public void takeDamage(int amount) {
        if (this.dead || amount <= 0) {
            return;
        }
        this.health = Math.max(0, this.health - amount);
        notifyHealthChanged();

        if (this.health == 0) {
            this.dead = true;
            this.moving = false;
            this.attacking = false;
            notifyDied();
        }
    }
    public void reset() {
        this.x = this.startX;
        this.y = this.startY;
        this.z = this.startZ;
        this.orientation = Orientation.SOUTH;
        this.moving = false;
        this.attacking = false;
        this.health = this.maxHealth;
        this.dead = false;
        notifyReset();
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public Orientation getOrientation() { return orientation; }
    public boolean isMoving() { return moving; }
    public boolean isAttacking() { return attacking;} 

    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public boolean isDead() { return dead; }

    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    /* 
    @Override
    public void notifyObservers() {
        for (Observer observer : observers) {
            observer.update(this);
        }
    }
    */
   public void notifyCreated() {
        for (Observer observer : observers) {
            observer.onCrusaderCreated(this.x, this.y, this.z, this.orientation);
        }
    }

    private void notifyMoved() {
        for (Observer observer : observers) {
            observer.onCrusaderMoved(this.x, this.y, this.z, this.orientation);
            observer.onCrusaderHealthChanged(this.health, this.maxHealth);
        }
    }

    private void notifyStopped() {
        for (Observer observer : observers) {
            observer.onCrusaderStopped();
        }
    }

    private void notifyAttackStarted() {
        for (Observer observer : observers) {
            observer.onCrusaderAttackStarted();
        }
    }

    private void notifyHealthChanged() {
        for (Observer observer : observers) {
            observer.onCrusaderHealthChanged(this.health, this.maxHealth);
        }
    }

    private void notifyDied() {
        for (Observer observer : observers) {
            observer.onCrusaderDied();
        }
    }
        private void notifyReset() {
        for (Observer observer : observers) {
            observer.onCrusaderReset(this.x, this.y, this.z, this.orientation);
            observer.onCrusaderHealthChanged(this.health, this.maxHealth);
        }
    }
}
