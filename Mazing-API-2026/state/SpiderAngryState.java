package state;

import model.CrusaderModel;
import model.SpiderModel;
import strategy.SpiderAngryStrategy;
import strategy.SpiderStrategy;

public class SpiderAngryState extends AbstractSpiderState {
    private final SpiderStrategy strategy = new SpiderAngryStrategy();

    public SpiderAngryState(SpiderModel spider) {
        super(spider);
    }

    @Override
    public void update(CrusaderModel crusader) {
        double distance = spider.distanceTo(crusader);
        if (distance >= SpiderModel.FLEE_RANGE) {
            spider.setState(new SpiderPatrolState(spider));
            spider.update(crusader);
        } else {
            strategy.execute(spider, crusader);
            if (spider.distanceTo(crusader) <= SpiderModel.MELEE_RANGE) {
                crusader.takeDamage(strategy.getDamage());
            }
        }
    }

    @Override
    protected void onWounded(CrusaderModel crusader) {
        // Ya está enfadado: no reinicia el estado ni lanza golpes extra fuera del timer
    }
}
