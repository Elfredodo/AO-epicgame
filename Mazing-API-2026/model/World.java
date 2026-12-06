package model;

import java.util.ArrayList;
import java.util.List;

public class World {

    private record Position(int x, int y) {}

    private final List<Position> blocked = new ArrayList<>();


    public void block(int x, int y) {
        blocked.add(new Position(x, y));
    }

    public boolean isWalkable(double x, double y) {
        return !blocked.contains(new Position((int) Math.round(x), (int) Math.round(y)));
    }

    public void addChest(ChestModel chest){
        block((int) Math.round(chest.getX()), (int) Math.round(chest.getY()));
    }
}





