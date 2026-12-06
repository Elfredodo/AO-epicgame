package state;

import fr.ubordeaux.ao.mazing.view.Orientation;
import model.CrusaderModel;

public abstract class AbstractCrusaderState implements CrusaderState {
    protected final CrusaderModel crusader;

    protected AbstractCrusaderState(CrusaderModel crusader) {
        this.crusader = crusader;
    }

    @Override
    public void move(double dx, double dy, Orientation newOrientation) {}

    @Override
    public void stop() {}

    @Override
    public void attack(boolean hit) {}

    @Override
    public void stopAttack() {}

    @Override
    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }
        crusader.reduceHealth(amount);
        crusader.notifyHealthChanged();
        if (crusader.getHealth() == 0) {
            crusader.setState(new CrusaderDeadState(crusader));
            crusader.notifyDied();
        }
    }

    @Override
    public void reset() {
        crusader.restoreInitialAttributes();
        crusader.setState(new CrusaderIdleState(crusader));
        crusader.notifyReset();
    }

    @Override
    public boolean isMoving() { return false; }

    @Override
    public boolean isAttacking() { return false; }

    @Override
    public boolean isDead() { return false; }

}
