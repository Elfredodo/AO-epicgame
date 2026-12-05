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
        if (spider.getHitNumber() > spider.getMaxHits()) {
            spider.setState(new SpiderDeadState(spider));
            spider.notifyDied();
        } else if (spider.getHitNumber() >= SpiderModel.FLEE_HIT_THRESHOLD) {
            onWounded(crusader);
        }
    }

    protected SpiderState createWoundedState() {
        return spider.isBoss()
            ? new SpiderAngryState(spider)
            : new SpiderFleeState(spider);
    }

    protected void onWounded(CrusaderModel crusader) {
        spider.setState(createWoundedState());
        if (!spider.isBoss()) {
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