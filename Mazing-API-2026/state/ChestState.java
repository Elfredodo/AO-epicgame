
package state;

import model.ChestModel;

public interface ChestState {

    void interact(ChestModel chest);

    boolean isOpen();
}