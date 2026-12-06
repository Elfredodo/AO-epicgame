package model;

import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.Objects;

public final class Position {
    private final double x;
    private final double y;
    private final double z;

    public Position(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    /** Convertit la position continue en case de grille entière. */
    public GridPos toGridPos() {
        return new GridPos((int) Math.round(x), (int) Math.round(y));
    }

    /** Déplacement avec arrondi au millième pour éviter la dérive flottante tout en gardant les pas diagonaux. */
    public Position translatedRounded(double dx, double dy) {
        double nextX = Math.round((this.x + dx) * 1000.0) / 1000.0;
        double nextY = Math.round((this.y + dy) * 1000.0) / 1000.0;
        return new Position(nextX, nextY, this.z);
    }

    public double distanceTo(Position other) {
        return Math.hypot(this.x - other.x, this.y - other.y);
    }

    public Orientation orientationToward(Position target) {
        double dx = target.x - this.x;
        double dy = target.y - this.y;
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx >= 0 ? Orientation.EAST : Orientation.WEST;
        }
        return dy >= 0 ? Orientation.NORTH : Orientation.SOUTH;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position other)) return false;
        return Double.compare(other.x, x) == 0
            && Double.compare(other.y, y) == 0
            && Double.compare(other.z, z) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, z);
    }
}
