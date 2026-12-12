package com.camelgames.doomsdayserver.service.path;

public class Int2 {
    public int x;
    public int y;

    public Int2(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof Int2) {
            Int2 other = (Int2) obj;
            return other.x == x && other.y == y;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return new Integer(x).hashCode() + new Integer(y).hashCode();
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isZero() {
        return x == 0 && y == 0;
    }
}
