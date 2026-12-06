package state;

import model.ChestModel;

public class ChestOpenState implements ChestState {
    
    @Override
    public void interact(ChestModel chest) {
        // Déjà ouvert : rien à faire
    }

    @Override
    public boolean isOpen() {
        return true;
    }
}