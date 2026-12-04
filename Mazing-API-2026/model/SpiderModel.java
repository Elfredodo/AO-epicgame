package model;

import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.ArrayList;
import java.util.List;

import model.CrusaderModel;
import strategy.SpiderMoveAroundStrategy;
import strategy.SpiderStrategy;

public class SpiderModel implements Subject {
private static int nextId = 0;
    private final int id;

    private double x;
    private double y;
    private double z;
    private Orientation orientation;

    private final double startX;
    private final double startY;
    private final double startZ;
    private final Orientation startOrientation;

    private double scale ; 
    private boolean moving;
    private boolean attacking;
    private boolean dead;
    private boolean isBoss ; 
    private final List<Observer> observers;


    private static final double MIN_X = 1;
    private static final double MAX_X = 8;
    private static final double MIN_Y = 1;
    private static final double MAX_Y = 8;

    private SpiderStrategy strategy; 
    public int hit_number ; 
    

    public SpiderModel(double startX, double startY, double startZ, Orientation orientation, boolean isBoss) {
        this.id = nextId++;
        this.x = startX;
        this.y = startY;
        this.z = startZ;
        this.orientation = orientation;
        this.startOrientation = orientation;

        this.startX = startX;
        this.startY = startY;
        this.startZ = startZ;
        this.isBoss = isBoss ; 

        this.moving = false;
        this.attacking = false;
        this.dead = false;
        this.observers = new ArrayList<>();
        this.strategy = new SpiderMoveAroundStrategy(); 
    }
    

    public double getX() { 
        return x; 
    }

    public double getY() { 
        return y; 
    }

    public double getZ() { 
        return z; 
    }

    public Orientation getOrientation() { 
        return orientation; 
    }


    public boolean isMoving() { 
        return moving; 
    }

    public SpiderStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(SpiderStrategy strategy){
        this.strategy = strategy; 
    }

    public void executeStrategy(CrusaderModel model) {
        if (strategy!= null){
            strategy.execute(this, model); 
        }
    }

    public void random_move(){

        
    }

    public void move(double dx, double dy){
        // Limites a ne pas franchir
        double nextX = Math.max(MIN_X, Math.min(MAX_X, this.x + dx));
        double nextY = Math.max(MIN_Y, Math.min(MAX_Y, this.y + dy));

        this.x = nextX;
        this.y = nextY;

        this.moving = true ; 
        this.attacking = false ; 

        notifyMoved();
    }

    

    public void moveTowards(CrusaderModel model) {
        double distance_x = model.getX() - this.x; 
        double distance_y = model.getY()-this.y; 

        double distance = Math.sqrt(distance_x * distance_x + distance_y * distance_y);

        if (distance > 0.5) {
            double speed = 0.1;

            this.x += (distance_x / distance) * speed;
            this.y += (distance_y / distance) * speed;



            // Déterminer la direction
            if (Math.abs(distance_x) > Math.abs(distance_y)) {
                if (distance_x > 0) {
                    setOrientation(Orientation.EAST);
                } else {
                    setOrientation(Orientation.WEST);
                }
            } else {
                if (distance_y > 0) {
                    setOrientation(Orientation.NORTH);
                } else {
                    setOrientation(Orientation.SOUTH);
                }
            }

            this.moving = true ; 
            this.attacking = false ; 

            notifyMoved();
        }
        
            else {

                this.moving = false ; 
                this.attacking = true ; 

                notifyAttacked(); 
            }
    
    }

    public void die() {
        if (!this.dead) {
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
        this.orientation = this.startOrientation;
        this.moving = false;
        this.attacking = false;
        this.dead = false;
        notifyReset();
    }


    public void setOrientation (Orientation orientation) {
        this.orientation = orientation ; 

    }

    public boolean isAttacking() { 
        return attacking; 
    
    }
    public boolean isDead() { 
        return dead; 
    }

    public boolean isBoss() {
        return isBoss; 
    }

    public double getScale() { //a changer

        final double scale ; 

        if (isBoss){
            scale  = 2.0 ; 
    
        } else {

            scale = 1.0 ; 
        
        }
        return scale ; 
    }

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
    //Now there is more types of notifications
    public void notifyCreated() {
        for (Observer observer : observers) {
            observer.onSpiderCreated(this.id, this.x, this.y, this.z, this.orientation,this.getScale()); //this.getScale() => if boss == 0 => 1 else => 2 
        }
    }

    private void notifyMoved() {
        for (Observer observer : observers) {
            observer.onSpiderMoved(this.id, this.x, this.y, this.z, this.orientation, this.getScale() );
        }
    }

    private void notifyAttacked() {
        for (Observer observer : observers) {
            observer.onSpiderAttacked(this.id, this.orientation);
        }
    }

    private void notifyDied() {
        for (Observer observer : observers) {
            observer.onSpiderDied(this.id);
        }
    }

    private void notifyReset() {
        for (Observer observer : observers) {
            observer.onSpiderReset(this.id, this.x, this.y, this.z, this.orientation);
        }
    }

}
