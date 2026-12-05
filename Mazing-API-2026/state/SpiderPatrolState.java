package state;

import model.CrusaderModel;
import model.SpiderModel;
import strategy.SpiderMoveAroundStrategy;
import strategy.SpiderStrategy;

public class SpiderPatrolState extends AbstractSpiderState {
    private final SpiderStrategy strategy = new SpiderMoveAroundStrategy();

    public SpiderPatrolState(SpiderModel spider) {
        super(spider);
    }

    @Override
    public void update(CrusaderModel crusader) {
        double distance = spider.distanceTo(crusader);
        if (spider.getHitNumber() >= SpiderModel.FLEE_HIT_THRESHOLD && distance < SpiderModel.FLEE_RANGE) {
            spider.setState(new SpiderFleeState(spider));
            spider.update(crusader);
        } else if (distance < SpiderModel.CHASE_RANGE) {
            spider.setState(new SpiderChaseState(spider));
            spider.update(crusader);
        } else {
            strategy.execute(spider, crusader);
        }
    }
}