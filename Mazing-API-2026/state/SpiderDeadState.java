package state;

import model.CrusaderModel;
import model.SpiderModel;

public class SpiderDeadState extends AbstractSpiderState {

    public SpiderDeadState(SpiderModel spider) {
        super(spider);
    }

    @Override
    public void update(CrusaderModel crusader) {
        // Muerta: no se mueve ni ataca
    }

    @Override
    public void takeHit(CrusaderModel crusader) {
        // Muerta: ignora golpes
    }

    @Override
    public boolean isDead() {
        return true;
    }
}
