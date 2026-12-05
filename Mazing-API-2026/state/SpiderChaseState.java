package state;

import model.CrusaderModel;
import model.SpiderModel;
import strategy.SpiderAttackStrategy;
import strategy.SpiderStrategy;

public class SpiderChaseState extends AbstractSpiderState {
    private final SpiderStrategy strategy = new SpiderAttackStrategy();

    public SpiderChaseState(SpiderModel spider) {
        super(spider);
    }

    @Override
    public void update(CrusaderModel crusader) {
        double distance = spider.distanceTo(crusader);
        if (spider.getHitNumber() >= SpiderModel.FLEE_HIT_THRESHOLD && distance < SpiderModel.FLEE_RANGE) {
            spider.setState(new SpiderFleeState(spider));
            spider.update(crusader);
        } else if (distance >= SpiderModel.CHASE_RANGE) {
            spider.setState(new SpiderPatrolState(spider));
            spider.update(crusader);
        } else {
            strategy.execute(spider, crusader);
            if (spider.distanceTo(crusader) <= SpiderModel.MELEE_RANGE) {
                crusader.takeDamage(SpiderModel.ATTACK_DAMAGE);
            }
        }
    }
}