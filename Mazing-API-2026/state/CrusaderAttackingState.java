package state;

import fr.ubordeaux.ao.mazing.view.Orientation;
import model.CrusaderModel;

public class CrusaderAttackingState extends AbstractCrusaderState {

    public CrusaderAttackingState(CrusaderModel crusader) {
        super(crusader);
    }

    @Override
    public void move(double dx, double dy, Orientation newOrientation) {
        crusader.setOrientation(newOrientation);
        if (crusader.tryUpdatePosition(dx, dy)) {
            crusader.notifyMoved();
        }
    }

    @Override
    public void stopAttack() {
        crusader.setState(new CrusaderIdleState(crusader));
    }

    @Override
    public boolean isAttacking() {
        return true;
    }
}