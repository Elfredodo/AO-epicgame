package model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class World {
    private final int width;
    private final int height;
    private final Set<GridPos> obstacles = new HashSet<>();
    private final List<Wall> walls = new ArrayList<>();

    public World(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void block(int x, int y) {
        obstacles.add(new GridPos(x, y));
    }

    public void addWall(Wall wall) {
        walls.add(wall);
        if (wall.blocksMovement()) {
            block((int) Math.round(wall.x()), (int) Math.round(wall.y()));
        }
    }

    public void addChest(ChestModel chest) {
        block((int) Math.round(chest.getX()), (int) Math.round(chest.getY()));
    }

    public boolean isWalkable(Position pos) {
        GridPos cell = pos.toGridPos();
        if (cell.getX() < 0 || cell.getX() >= width || cell.getY() < 0 || cell.getY() >= height) {
            return false;
        }
        return !obstacles.contains(cell);
    }

    public List<Wall> getWalls() {
        return List.copyOf(walls);
    }
}
