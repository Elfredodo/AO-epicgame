package state;

import fr.ubordeaux.ao.mazing.view.Orientation;
import model.CrusaderModel;
import model.World; 

public class CrusaderWalkingState extends AbstractCrusaderState {


    public CrusaderWalkingState(CrusaderModel crusader) {
        super(crusader);
    }

    @Override
    public void move(double dx, double dy, Orientation newOrientation) {
        crusader.setOrientation(newOrientation);
        if (crusader.tryUpdatePosition(dx, dy)) {
            crusader.notifyMoved();
        } else {
            crusader.setState(new CrusaderIdleState(crusader));
            crusader.notifyStopped();
        }
    }

    @Override
    public void stop() {
        crusader.setState(new CrusaderIdleState(crusader));
        crusader.notifyStopped();
    }

    @Override
    public void attack(boolean hit) {
        if (hit) {
            crusader.setState(new CrusaderAttackingState(crusader));
            crusader.notifyAttackStarted();
        }
    }

    @Override
    public boolean isMoving() {
        return true;
    }
}
