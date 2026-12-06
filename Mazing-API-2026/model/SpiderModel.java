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

    private Position position;
    private Orientation orientation;
    private final Position startPosition;
    private final Orientation startOrientation;
    private final boolean isBoss;
    private final World world;

    private int hitNumber;
    private SpiderState state;
    private final List<Observer> observers;

    public SpiderModel(double startX, double startY, double startZ, Orientation orientation, boolean isBoss,
            World world) {
        this.id = nextId++;
        this.position = new Position(startX, startY, startZ);
        this.orientation = orientation;
        this.startOrientation = orientation;
        this.startPosition = this.position;
        this.isBoss = isBoss;
        this.world = world;
        this.hitNumber = 0;
        this.observers = new ArrayList<>();
        this.state = new SpiderPatrolState(this);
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
        return this.position.distanceTo(crusader.getPosition());
    }

    public void incrementHitNumber() {
        this.hitNumber++;
    }

    public int getHitNumber() {
        return hitNumber;
    }

    public void move(double dx, double dy) {
        Position nextPos = this.position.translatedRounded(dx, dy);
        if (world.isWalkable(nextPos)) {
            this.position = nextPos;
            notifyMoved();
        }
    }

    public void moveTowards(CrusaderModel target) {
        Position targetPos = target.getPosition();
        double distance = position.distanceTo(targetPos);

        if (distance <= MELEE_RANGE) {
            setOrientation(position.orientationToward(targetPos));
            notifyAttacked();
            return;
        }

        double vx = ((targetPos.getX() - position.getX()) / distance) * 0.1;
        double vy = ((targetPos.getY() - position.getY()) / distance) * 0.1;
        Position nextPos = position.translatedRounded(vx, vy);

        if (!world.isWalkable(nextPos)) {
            return;
        }

        position = nextPos;
        setOrientation(position.orientationToward(targetPos));
        notifyMoved();
    }

    public void restoreInitialAttributes() {
        this.position = this.startPosition;
        this.orientation = this.startOrientation;
        this.hitNumber = 0;
    }

    public void setOrientation(Orientation orientation) {
        this.orientation = orientation;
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

    public boolean isDead() {
        return state.isDead();
    }

    public boolean isBoss() {
        return isBoss;
    }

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
            observer.onSpiderCreated(this.id, position.getX(), position.getY(), position.getZ(), this.orientation,
                    this.getScale());
        }
    }

    public void notifyMoved() {
        for (Observer observer : observers) {
            observer.onSpiderMoved(this.id, position.getX(), position.getY(), position.getZ(), this.orientation,
                    this.getScale());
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
            observer.onSpiderReset(this.id, position.getX(), position.getY(), position.getZ(), this.orientation);
        }
    }
}