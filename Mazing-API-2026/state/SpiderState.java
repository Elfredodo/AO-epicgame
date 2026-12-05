package state;

import model.CrusaderModel;

public interface SpiderState {
    void update(CrusaderModel crusader);
    void takeHit(CrusaderModel crusader);
    void reset();
    boolean isDead();
}