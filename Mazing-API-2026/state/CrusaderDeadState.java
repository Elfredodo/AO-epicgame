package state;

import model.CrusaderModel;

public class CrusaderDeadState extends AbstractCrusaderState {

    public CrusaderDeadState(CrusaderModel crusader) {
        super(crusader);
    }

    @Override
    public void takeDamage(int amount) {
        // Ya está muerto: ignora cualquier daño adicional
    }

    @Override
    public boolean isDead() {
        return true;
    }
}
