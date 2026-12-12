package com.camelgames.doomsdayserver;

public class Rect {
    public double left;
    public double top;
    public double right;
    public double bottom;

    public Rect(double left, double top, double right, double bottom) {
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;

    }

    public boolean isIntersect(double x, double y) {
        return x >= left && x <= right && y >= top && y <= bottom;
    }

    public boolean isIntersect(Rect rect) {
        boolean xIntersect = Math.abs((rect.left + rect.right) - (left + right)) < Math.abs((rect.right - rect.left) + (right - left));
        boolean yIntersect = Math.abs((rect.top + rect.bottom) - (top + bottom)) < Math.abs((rect.bottom - rect.top) + (bottom - top));
        return xIntersect && yIntersect;
    }
    
    public boolean inside(Rect rect) {
        return rect.left <= left && rect.right >= right && rect.top >= top && rect.bottom <= bottom;
    }

    public double getArea() {
        return (right - left) * (bottom - top);
    }

    @Override
    public String toString() {
        return "left:" + left + ", top:" + top + ", right:" + right + ", bottom:" + bottom;
    }
}