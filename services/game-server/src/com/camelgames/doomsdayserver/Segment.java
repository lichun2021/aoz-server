package com.camelgames.doomsdayserver;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.tools.JsonUtils;

public class Segment {
    public double fromX;
    public double fromY;
    public double toX;
    public double toY;

    public Segment() {
    }

    public Segment(double fromX, double fromY, double toX, double toY) {
        if (fromX < toX) {
            this.fromX = fromX;
            this.fromY = fromY;
            this.toX = toX;
            this.toY = toY;
        } else {
            this.toX = fromX;
            this.toY = fromY;
            this.fromX = toX;
            this.fromY = toY;
        }
    }

    public boolean isIntersect(Rect rect) {
        Segment seg1 = new Segment(rect.left, rect.top, rect.right, rect.top);
        Segment seg2 = new Segment(rect.left, rect.top, rect.left, rect.bottom);
        Segment seg3 = new Segment(rect.right, rect.top, rect.right, rect.bottom);
        Segment seg4 = new Segment(rect.right, rect.bottom, rect.left, rect.bottom);
        if (rect.isIntersect(fromX, fromY) || rect.isIntersect(toX, toY)) {
            return true;
        } else if (getIntersectPoint(seg1) != null) {
            return true;
        } else if (getIntersectPoint(seg2) != null) {
            return true;
        } else if (getIntersectPoint(seg3) != null) {
            return true;
        } else if (getIntersectPoint(seg4) != null) {
            return true;
        } else {
            return false;
        }
    }

    public boolean isIntersect(double x, double y) {
        if (fromX == toX) {
            return x == fromX && between(fromY, toY, y);
        } else if (fromY == toY) {
            return y == fromY && between(fromX, toX, x);
        } else {
            double a = (fromY - toY) / (fromX - toX);
            return y == (x - fromX) * a + fromY;
        }
    }

    public List<double[]> getIntersectPoints(Rect rect) {
        Segment[] segments = new Segment[] { new Segment(rect.left, rect.top, rect.right, rect.top), new Segment(rect.left, rect.top, rect.left, rect.bottom),
                new Segment(rect.right, rect.top, rect.right, rect.bottom), new Segment(rect.right, rect.bottom, rect.left, rect.bottom) };
        List<double[]> intersectPoints = new ArrayList<double[]>();
        for (Segment seg : segments) {
            double[] intersectPoint = getIntersectPoint(seg);
            if (intersectPoint != null) {
                boolean existed = false;
                for (double[] point : intersectPoints) {
                    if (point[0] == intersectPoint[0] && point[1] == intersectPoint[1]) {
                        existed = true;
                    }
                }
                if (!existed) {
                    intersectPoints.add(intersectPoint);
                }
            }
        }
        return intersectPoints;
    }

    public double getIntersectDistance(Rect rect) {
        if ((this.fromX < rect.left && this.toX < rect.left) || (this.fromX > rect.right && this.toX > rect.right)
                || (this.fromY < rect.top && this.toY < rect.top) || (this.fromY > rect.bottom && this.toY > rect.bottom)) {
            return 0;
        }
        Segment[] segments = new Segment[] { new Segment(rect.left, rect.top, rect.right, rect.top), new Segment(rect.left, rect.top, rect.left, rect.bottom),
                new Segment(rect.right, rect.top, rect.right, rect.bottom), new Segment(rect.right, rect.bottom, rect.left, rect.bottom) };
        // 全线段在矩形里面
        if (rect.isIntersect(fromX, fromY) && rect.isIntersect(toX, toY)) {
            return Math.sqrt((fromX - toX) * (fromX - toX) + (fromY - toY) * (fromY - toY));
        }

        List<double[]> intersectPoints = getIntersectPoints(rect);
        if (intersectPoints.size() == 1) { // 只与一边相关
            double x = intersectPoints.get(0)[0];
            double y = intersectPoints.get(0)[1];
            if (rect.isIntersect(fromX, fromY)) {
                return Math.sqrt((x - fromX) * (x - fromX) + (y - fromY) * (y - fromY));
            } else if (rect.isIntersect(toX, toY)) {
                return Math.sqrt((x - toX) * (x - toX) + (y - toY) * (y - toY));
            } else {
                return 0;
            }
        } else if (intersectPoints.size() == 2) { // 与两边相交
            double x1 = intersectPoints.get(0)[0];
            double y1 = intersectPoints.get(0)[1];
            double x2 = intersectPoints.get(1)[0];
            double y2 = intersectPoints.get(1)[1];
            return Math.sqrt((x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2));
        } else {
            for (Segment seg : segments) {
                double overlap = getOverlapDistance(seg);
                if (overlap > 0) {
                    return overlap;
                }
            }
        }
        return 0;
    }

    private double getOverlapDistance(Segment seg) {
        double x1 = fromX, y1 = fromY, x2 = toX, y2 = toY;
        double x3 = seg.fromX, y3 = seg.fromY, x4 = seg.toX, y4 = seg.toY;

        if (seg.isIntersect(x1, y1) || seg.isIntersect(x2, y2)) {
            if (x1 > x3) {
                return Math.sqrt((x3 - x2) * (x3 - x2) + (y3 - y2) * (y3 - y2));
            } else {
                return Math.sqrt((x1 - x4) * (x1 - x4) + (y1 - y4) * (y1 - y4));
            }
        }
        return 0;
    }

    private double[] getIntersectPoint(Segment seg) {
        double x1 = fromX, y1 = fromY, x2 = toX, y2 = toY;
        double x3 = seg.fromX, y3 = seg.fromY, x4 = seg.toX, y4 = seg.toY;

        if ((x1 == x2 && x3 == x4) || (y1 == y2 && y3 == y4)) {
            return null;
        } else {
            double x = ((x1 - x2) * (x3 * y4 - x4 * y3) - (x3 - x4) * (x1 * y2 - x2 * y1)) / ((x3 - x4) * (y1 - y2) - (x1 - x2) * (y3 - y4));
            double y = ((y1 - y2) * (x3 * y4 - x4 * y3) - (x1 * y2 - x2 * y1) * (y3 - y4)) / ((y1 - y2) * (x3 - x4) - (x1 - x2) * (y3 - y4));
            if (between(fromX, toX, x) && between(seg.fromX, seg.toX, x) && between(fromY, toY, y) && between(seg.fromY, seg.toY, y)) {
                return new double[] { x, y };
            } else {
                return null;
            }
        }

    }

    private boolean between(double left, double right, double value) {
        return value >= Math.min(left, right) && value <= Math.max(left, right);
    }

    public static void main(String[] argv) {
        // System.out.println(new Segment(0, 50, 100, 50).isIntersect(new
        // Rect(0, 0, 50, 50)));
        System.out.println(JsonUtils.toString(new Segment(25, 50, 75, 50).getIntersectPoint(new Segment(25, 100, 25, 0))));
        System.out.println(new Segment(0, 0, 50, 50).getOverlapDistance(new Segment(25, 25, 75, 75)));
        // System.out.println(new Segment(25, 10, 25,
        // 35).getIntersectDistance(new Rect(25, 25, 75, 75)));

    }

    public double distance() {
        return distance(fromX, fromY, toX, toY);
    }

    public static double distance(double fromx, double fromy, double tox, double toy) {
        return Math.sqrt((fromx - tox) * (fromx - tox) + (fromy - toy) * (fromy - toy));
    }
}