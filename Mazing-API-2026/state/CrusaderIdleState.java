package state;

import fr.ubordeaux.ao.mazing.view.Orientation;
import model.CrusaderModel;

public class CrusaderIdleState extends AbstractCrusaderState {

    public CrusaderIdleState(CrusaderModel crusader) {
        super(crusader);
    }

    @Override
    public void move(double dx, double dy, Orientation newOrientation) {
        crusader.setOrientation(newOrientation);
        if (crusader.tryUpdatePosition(dx, dy)) {
            crusader.setState(new CrusaderWalkingState(crusader));
            crusader.notifyMoved();
        }
    }

    @Override
    public void attack(boolean hit) {
        if (hit) {
            crusader.setState(new CrusaderAttackingState(crusader));
            crusader.notifyAttackStarted();
        }
    }
}