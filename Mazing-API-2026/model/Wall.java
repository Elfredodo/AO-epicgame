package model;

public record Wall(double x, double y, Side side, Type type, boolean blocksMovement) {
    public enum Side {
        NORTH,
        WEST
    }

    public enum Type {
        STONE,
        DOOR
    }
}