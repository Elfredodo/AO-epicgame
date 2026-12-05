package state;

import model.CrusaderModel;
import model.SpiderModel;

public abstract class AbstractSpiderState implements SpiderState {
    protected final SpiderModel spider;

    protected AbstractSpiderState(SpiderModel spider) {
        this.spider = spider;
    }

    @Override
    public void takeHit(CrusaderModel crusader) {
        spider.incrementHitNumber();
        if (spider.getHitNumber() > SpiderModel.MAX_HITS) {
            spider.setState(new SpiderDeadState(spider));
            spider.notifyDied();
        } else if (spider.getHitNumber() >= SpiderModel.FLEE_HIT_THRESHOLD) {
            spider.setState(new SpiderFleeState(spider));
            spider.update(crusader);
        }
    }

    @Override
    public void reset() {
        spider.restoreInitialAttributes();
        spider.setState(new SpiderPatrolState(spider));
        spider.notifyReset();
    }

    @Override
    public boolean isDead() {
        return false;
    }
}