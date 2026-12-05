package state;

import model.CrusaderModel;
import model.SpiderModel;
import strategy.SpiderEscapeStrategy;
import strategy.SpiderStrategy;

public class SpiderFleeState extends AbstractSpiderState {
    private final SpiderStrategy strategy = new SpiderEscapeStrategy();

    public SpiderFleeState(SpiderModel spider) {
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
        }
    }
}
