package model;

public record Obstacle(int x, int y, Type type) {
    public enum Type {
        PILLAR,
        CRATE,
        BARREL
    }
}
