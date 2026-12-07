package model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class World implements Subject, Observer {
    private final int width;
    private final int height;
    private final Set<GridPos> obstacles = new HashSet<>();
    private final List<Wall> walls = new ArrayList<>();
    private final List<Observer> observers = new ArrayList<>();
    private final List<ChestModel> chests = new ArrayList<>();
    private boolean victoryTriggered = false;

    public World(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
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
        chests.add(chest);
        chest.addObserver(this);
    }

    @Override
    public void onChestStateChanged(ChestModel chest) {
        if (!victoryTriggered && !chests.isEmpty() && chests.stream().allMatch(ChestModel::isOpen)) {
            victoryTriggered = true;
            observers.forEach(Observer::onVictory);
        }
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

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
