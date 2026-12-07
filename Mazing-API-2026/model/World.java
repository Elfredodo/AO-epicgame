package model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class World implements Subject, Observer {
    private static final double WALL_HALF_THICKNESS = 0.22;
    private static final double WALL_END_MARGIN = 0.08;
    private static final double PROP_HALF_SIZE = 0.28;

    private final int width;
    private final int height;
    private final Set<GridPos> obstacles = new HashSet<>();
    private final List<Wall> walls = new ArrayList<>();
    private final List<Obstacle> props = new ArrayList<>();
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
    }

    public void addChest(ChestModel chest) {
        block((int) Math.round(chest.getX()), (int) Math.round(chest.getY()));
        chests.add(chest);
        chest.addObserver(this);
    }

    public void addObstacle(Obstacle obstacle) {
        block(obstacle.x(), obstacle.y());
        props.add(obstacle);
    }

    @Override
    public void onChestStateChanged(ChestModel chest) {
        if (!victoryTriggered && !chests.isEmpty() && chests.stream().allMatch(ChestModel::isOpen)) {
            victoryTriggered = true;
            observers.forEach(Observer::onVictory);
        }
    }

    public boolean isWalkable(Position pos) {
        double x = pos.getX();
        double y = pos.getY();

        // Limites extérieures alignées sur les bords visuels des dalles [-0.5, width - 0.5]
        if (x < -0.5 + WALL_HALF_THICKNESS || x > width - 0.5 - WALL_HALF_THICKNESS
                || y < -0.5 + WALL_HALF_THICKNESS || y > height - 0.5 - WALL_HALF_THICKNESS) {
            return false;
        }

        // Collision sur l'arête visuelle réelle de chaque mur bloquant
        // (NORTH = arête y + 0.5 sur [x - 0.5, x + 0.5], WEST = arête x - 0.5 sur [y - 0.5, y + 0.5])
        for (Wall wall : walls) {
            if (!wall.blocksMovement()) {
                continue;
            }
            if (wall.side() == Wall.Side.NORTH) {
                double edgeY = wall.y() + 0.5;
                if (x >= wall.x() - 0.5 - WALL_END_MARGIN && x <= wall.x() + 0.5 + WALL_END_MARGIN
                        && Math.abs(y - edgeY) < WALL_HALF_THICKNESS) {
                    return false;
                }
            } else {
                double edgeX = wall.x() - 0.5;
                if (y >= wall.y() - 0.5 - WALL_END_MARGIN && y <= wall.y() + 0.5 + WALL_END_MARGIN
                        && Math.abs(x - edgeX) < WALL_HALF_THICKNESS) {
                    return false;
                }
            }
        }

        // Collision sur les obstacles et coffres centrés sur leur case (avec soudure des cases adjacentes)
        int rx = (int) Math.round(x);
        int ry = (int) Math.round(y);
        for (int ox = rx - 1; ox <= rx + 1; ox++) {
            for (int oy = ry - 1; oy <= ry + 1; oy++) {
                if (!obstacles.contains(new GridPos(ox, oy))) {
                    continue;
                }
                double minX = obstacles.contains(new GridPos(ox - 1, oy)) ? ox - 0.5 : ox - PROP_HALF_SIZE;
                double maxX = obstacles.contains(new GridPos(ox + 1, oy)) ? ox + 0.5 : ox + PROP_HALF_SIZE;
                double minY = obstacles.contains(new GridPos(ox, oy - 1)) ? oy - 0.5 : oy - PROP_HALF_SIZE;
                double maxY = obstacles.contains(new GridPos(ox, oy + 1)) ? oy + 0.5 : oy + PROP_HALF_SIZE;

                if (x >= minX && x <= maxX && y >= minY && y <= maxY) {
                    return false;
                }
            }
        }
        return true;
    }

    public List<Wall> getWalls() {
        return List.copyOf(walls);
    }

    public List<Obstacle> getObstacles() {
        return List.copyOf(props);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
