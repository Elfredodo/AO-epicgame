package model;

import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.ArrayList;
import java.util.List;
import state.SpiderDeadState;
import state.SpiderPatrolState;
import state.SpiderState;

public class SpiderModel implements Subject {
    public static final int ATTACK_DAMAGE = 5;
    public static final int FLEE_HIT_THRESHOLD = 2;
    public static final int MAX_HITS = 6;
    public static final int BOSS_MAX_HITS = 15;
    public static final double MELEE_RANGE = 0.5;
    public static final double CHASE_RANGE = 3.0;
    public static final double FLEE_RANGE = 5.0;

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
    private final boolean isBoss;
    private final World world ; 

    private int hitNumber;
    private SpiderState state;
    private final List<Observer> observers;

    private static final double MIN_X = 1.0;
    private static final double MAX_X = 8.0;
    private static final double MIN_Y = 1.0;
    private static final double MAX_Y = 8.0;

    public SpiderModel(double startX, double startY, double startZ, Orientation orientation, boolean isBoss, World world) {
        this.id = nextId++;
        this.x = startX;
        this.y = startY;
        this.z = startZ;
        this.orientation = orientation;
        this.startOrientation = orientation;
        this.startX = startX;
        this.startY = startY;
        this.startZ = startZ;
        this.isBoss = isBoss;
        this.hitNumber = 0;
        this.observers = new ArrayList<>();
        this.state = new SpiderPatrolState(this);
        this.world = world ; 
    }

    // --- Acciones delegadas al estado actual ---
    public void update(CrusaderModel crusader) {
        state.update(crusader);
    }

    public void takeHit(CrusaderModel crusader) {
        state.takeHit(crusader);
    }

    public void die() {
        if (!state.isDead()) {
            this.state = new SpiderDeadState(this);
            notifyDied();
        }
    }

    public void reset() {
        state.reset();
    }

    // --- Operaciones utilizadas por los estados y las estrategias ---
    public void setState(SpiderState newState) {
        this.state = newState;
    }

    public double distanceTo(CrusaderModel crusader) {
        return Math.hypot(crusader.getX() - this.x, crusader.getY() - this.y);
    }

    public void incrementHitNumber() {
        this.hitNumber++;
    }

    public int getHitNumber() {
        return hitNumber;
    }

    public void move(double dx, double dy) {
        double nextX = Math.max(MIN_X, Math.min(MAX_X, this.x + dx));
        double nextY = Math.max(MIN_Y, Math.min(MAX_Y, this.y + dy));
        if (!world.isWalkable(nextX, nextY)) {
        return;
        }
        this.x=nextX; 
        this.y=nextY;    
        notifyMoved();
    }

    public void moveTowards(CrusaderModel model) {
        double dx = model.getX() - this.x;
        double dy = model.getY() - this.y;
        double distance = Math.hypot(dx, dy);

        if (distance > MELEE_RANGE) {
            double speed = 0.1;
            move((dx / distance) * speed, (dy / distance) * speed);

            if (Math.abs(dx) > Math.abs(dy)) {
                setOrientation(dx > 0 ? Orientation.EAST : Orientation.WEST);
            } else {
                setOrientation(dy > 0 ? Orientation.NORTH : Orientation.SOUTH);
            }
            notifyMoved();
        } else {
            notifyAttacked();
        }
    }

    public void restoreInitialAttributes() {
        this.x = this.startX;
        this.y = this.startY;
        this.z = this.startZ;
        this.orientation = this.startOrientation;
        this.hitNumber = 0;
    }

    public void setOrientation(Orientation orientation) {
        this.orientation = orientation;
    }

    // --- Getters ---
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public Orientation getOrientation() { return orientation; }
    public boolean isDead() { return state.isDead(); }
    public boolean isBoss() { return isBoss; }

    public double getScale() {
        return isBoss ? 2.0 : 1.0;
    }
    
    public int getMaxHits() {
        if (isBoss) {
            return BOSS_MAX_HITS;
        } else {
            return MAX_HITS;
        }
    }

    // --- Observer ---
    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void notifyCreated() {
        for (Observer observer : observers) {
            observer.onSpiderCreated(this.id, this.x, this.y, this.z, this.orientation, this.getScale());
        }
    }

    public void notifyMoved() {
        for (Observer observer : observers) {
            observer.onSpiderMoved(this.id, this.x, this.y, this.z, this.orientation, this.getScale());
        }
    }

    public void notifyAttacked() {
        for (Observer observer : observers) {
            observer.onSpiderAttacked(this.id, this.orientation);
        }
    }

    public void notifyDied() {
        for (Observer observer : observers) {
            observer.onSpiderDied(this.id);
        }
    }

    public void notifyReset() {
        for (Observer observer : observers) {
            observer.onSpiderReset(this.id, this.x, this.y, this.z, this.orientation);
        }
    }
}