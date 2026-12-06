package model;

import java.util.ArrayList;
import java.util.List;

import javax.swing.text.Position;

public class World {

    private record Position(double x, double y) {}

    private final List<Position> blocked = new ArrayList<>();
    private final List<Wall> walls = new ArrayList<>();


    public void block(double x, double y) {
        blocked.add(new Position((int) Math.round(x), (int) Math.round(y)));
    }

    public boolean isWalkable(double x, double y) {
        return !blocked.contains(new Position((int) Math.round(x), (int) Math.round(y)));
    }

    public void addChest(ChestModel chest){
        block((int) Math.round(chest.getX()), (int) Math.round(chest.getY()));
    }

    public void addWall(Wall wall) {
        walls.add(wall);

        if (wall.blocksMovement()) {
            block(wall.x(), wall.y());
        }
    }


    public List<Position> getWallCoord(List<Position> walls){

        return walls; 
      
    }

    public List<Wall> getWalls() {
            return List.copyOf(walls);
    }

    

}





