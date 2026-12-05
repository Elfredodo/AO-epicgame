package state;

import fr.ubordeaux.ao.mazing.view.Orientation;

public interface CrusaderState {
    void move(double dx, double dy, Orientation newOrientation);
    void stop();
    void attack(boolean hit);
    void stopAttack();
    void takeDamage(int amount);
    void reset();

    boolean isMoving();
    boolean isAttacking();
    boolean isDead();
}
