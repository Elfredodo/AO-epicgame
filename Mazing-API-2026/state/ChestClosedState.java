
package state;

import model.ChestModel;

public class ChestClosedState implements ChestState {
    @Override
    public void interact(ChestModel chest) {
        chest.setState(new ChestOpenState());
    }

    @Override
    public boolean isOpen() {
        return false;
    }
}