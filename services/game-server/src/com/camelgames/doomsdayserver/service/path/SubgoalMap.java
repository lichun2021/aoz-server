package com.camelgames.doomsdayserver.service.path;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.common.collect.Lists;

public class SubgoalMap {
    private BigMap map;

    /**
     * subgoal的图 key: (x,y)
     * 
     * 坐标转换成的单个数字 value: 对应的edge的列表，格式是 (x1,y1,x2,y2,.....)
     */
    private Map<Integer, int[]> sMap;

    private short[] clearanceNew;

    public final static int WESTNORTH = 0;
    public final static int WESTSOUTH = 1;
    public final static int EASTNORTH = 2;
    public final static int EASTSOUTH = 3;
    public final static int WEST = 4;
    public final static int EAST = 5;
    public final static int NORTH = 6;
    public final static int SOUTH = 7;
    public final static int[] directionX = new int[] { -1, -1, 1, 1,-1, 1, 0, 0 };
    public final static int[] directionY = new int[] { -1, 1, -1, 1, 0, 0, -1,1 };

    public final static int[][] cardinalD = { { WEST, NORTH }, { WEST, SOUTH }, { EAST, NORTH }, { EAST, SOUTH } };

    public SubgoalMap(BigMap map) {
        this.map = map;
    }

    public int toId(int x, int y) {
        return y * map.getMapWidth() + x;
    }

    public int toX(int id) {
        return id % map.getMapWidth();
    }

    public int toY(int id) {
        return id / map.getMapWidth();
    }

    private int toIndex(int x, int y, int d) {
        return ((y * map.getMapWidth() + x) << 3) + d;
    }
    public boolean isClearanceSubgoal(int x, int y, int d) {
        return clearanceNew[toIndex(x, y, d)] > 10000;
    }

    public int getClearance(int x, int y, int d) {
        int value = clearanceNew[toIndex(x, y, d)];
        return value > 10000 ? value - 10000 : value;
    }

    public boolean checkClearance(int x, int y, int direction, int length) {
        int realLength = 0;
        do {
            int value = clearanceNew[toIndex(x, y, direction)];
            if (value <= 10000) {
                realLength += value;
                break;
            } else {
                int dd = value - 10000;
                realLength += dd;
                x += directionX[direction] * dd;
                y += directionY[direction] * dd;
            }
        } while (realLength < length);
        return realLength >= length;
    }

    public int getClearanceRealValue(int x, int y, int d) {
        int value = clearanceNew[((y * map.getMapWidth() + x) << 3) + d];
        return value;
    }

    public void init() {
        long time = System.currentTimeMillis();
        initSubgoalNode();
        System.out.println("init subgoal node cost: " + (System.currentTimeMillis() - time));

        time = System.currentTimeMillis();
        initClearance();
        System.out.println("init clearance cost: " + (System.currentTimeMillis() - time));

        time = System.currentTimeMillis();
        initSubgoalEdge();
        System.out.println("init subgoaledge cost: " + (System.currentTimeMillis() - time));
    }

    private void initSubgoalNode() {
        sMap = new HashMap<Integer, int[]>();
        for (int i = 0; i < map.getMapWidth(); ++i) {
            for (int j = 0; j < map.getMapHeight(); ++j) {
                if (map.isSubgoal(i, j)) {
                    sMap.put(toId(i, j), null);
                }
            }
        }
    }

    private void initSubgoalEdge() {
        for (int id : sMap.keySet()) {
            int x = toX(id);
            int y = toY(id);
            sMap.put(id, getDirectHReachable(x, y));
        }
    }
    
    public int[] getDirectHReachable(int x, int y) {
        List<Integer> r = Lists.newArrayList();
        for (int i = 0; i < directionX.length; ++i) {
            if (isClearanceSubgoal(x, y, i)) {
                int v = getClearance(x, y, i);
                r.add(this.toId(x + v * directionX[i], y + v * directionY[i]));
            }
        }
        for (int d = 0; d < 4; ++d) {
            for (int c : cardinalD[d]) {
                int max = getClearance(x, y, c);
                int diag = getClearance(x, y, d);
                if (isClearanceSubgoal(x, y, c)) {
                    max--;
                }
                if (isClearanceSubgoal(x, y, d)) {
                    diag--;
                }
                for (int i = 1; i <= diag; ++i) {
                    int x1 = x + i * directionX[d];
                    int y1 = y + i * directionY[d];
                    int j = getClearance(x1, y1, c);
                    if (j <= max && isClearanceSubgoal(x1, y1, c)) {
                        int x2 = x1 + j * directionX[c];
                        int y2 = y1 + j * directionY[c];
                        r.add(this.toId(x2, y2));
                        j--;
                    }
                    if (j < max) {
                        max = j;
                    }
                }
            }
        }
        int[] result = new int[r.size()];
        for (int i = 0; i < result.length; ++i) {
            result[i] = r.get(i);
        }
        return result;
    }

    private void initClearance() {
        clearanceNew = new short[map.getMapWidth() * map.getMapHeight() * 8];
        for (int x = 0; x < map.getMapWidth(); ++x) {
            for (int y = 0; y < map.getMapHeight(); ++y) {
                if (map.isEmpty(x, y)) {
                    boolean isSubGoal = sMap.containsKey(toId(x, y));
                    for (int d = 0; d < directionX.length; ++d) {
                        int dx = directionX[d];
                        int dy = directionY[d];
                        if (!isSubGoal) {
                            if (dx > 0 || (dx == 0&& dy > 0)) { //方向d的反方向格子的clearance值已经进行了计算，可以直接用已经获取的值来计算
                                int newX = x - dx;
                                int newY = y - dy;
                                if (newX >= 0 && newY >= 0 && newX < map.getMapWidth() && newY < map.getMapHeight()) {
                                    int value = getClearanceRealValue(newX, newY, d);
                                    if (value > 0) {
                                        clearanceNew[((y * map.getMapWidth() + x) << 3) + d] = (short) (value - 1);
                                        continue;
                                    }
                                }
                            } else { //方向d是直线，并且对应的 clearance值已经经过计算
                                int newX = x + dx;
                                int newY = y + dy;
                                int value = 0;
                                if (map.isBlock(newX, newY) || 
                                        (d < 4 && (map.isBlock(x, newY) || map.isBlock(newX, y)))) {
                                    value = 0;
                                } else if (sMap.containsKey(toId(newX, newY))) {
                                    value = (short) (10000 + 1);
                                } else {
                                    value = getClearanceRealValue(newX, newY, d) + 1;
                                }
                                clearanceNew[((y * map.getMapWidth() + x) << 3) + d] = (short) value;
                                continue;
                            }
                        }
                        clearanceNew[((y * map.getMapWidth() + x) << 3) + d] = computeClearance(x, y, d);
                    }
                }
            }
        }
    }

    private short computeClearance(int x, int y, int d) {
        short i = 0;
        int oldX = x;
        int oldY = y;
        while (true) {
            int newX = oldX + directionX[d];
            int newY = oldY + directionY[d];
            if (map.isBlock(newX, newY)) {
                return i;
            } else if (d < 4) { //表示是斜线
                if (map.isBlock(oldX, newY) || map.isBlock(newX, oldY)) {
                    return i;
                }
            }
            ++i;
            if (sMap.containsKey(toId(newX, newY))) {
                return (short) (i + 10000);
            }
            oldX = newX;
            oldY = newY;
        }
    }

    public String getDebugInfo() {
        int subgoalCount = sMap.size();
        int edgeCount = 0;
        for (int[] edges : sMap.values()) {
            if (edges != null) {
                edgeCount += edges.length;
            }
        }
        return "subgoalCount:" + subgoalCount + " simple graph edge count:" + edgeCount;
    }

    public BigMap getMap() {
        return map;
    }

    public int[] getEdgeList(int nodeId) {
        return sMap.get(nodeId);
    }

    public int[] getDirection(int x1, int y1, int x2, int y2) {
        if (x1 == x2 && y1 == y2) {
            return new int[0];
        } else if (x1 == x2) {
            return new int[] { (y1 < y2) ? SOUTH : NORTH };
        } else if (y1 == y2) {
            return new int[] { (x1 < x2) ? EAST : WEST };
        } else { //一定是斜线或者斜线  + 直线
            int dx = x2 - x1;
            int dy = y2 - y1;
            
            int diagonal = -1;
            if (dx > 0 && dy > 0) {
                diagonal = EASTSOUTH;
            } else if (dx > 0 && dy < 0) {
                diagonal = EASTNORTH;
            } else if (dx < 0 && dy > 0) {
                diagonal = WESTSOUTH;
            } else {
                diagonal = WESTNORTH ;
            }
            if (Math.abs(dx) == Math.abs(dy)) {
                return new int[] { diagonal };
            } else if (Math.abs(dx) < Math.abs(dy)) {
                return new int[] { diagonal, cardinalD[diagonal][1] };
            } else {
                return new int[] { diagonal, cardinalD[diagonal][0] };
            }
        }
    }

    public boolean checkPath(List<Int2> path) {
        for (int i = 0; i < path.size() - 1; ++i) {
            Int2 a = path.get(i);
            Int2 b = path.get(i + 1);
            int[] direction = this.getDirection(a.x, a.y, b.x, b.y);
            if (direction.length != 1) {
                return false;
            }
            int len = Math.max(Math.abs(a.x - b.x), Math.abs(a.y - b.y));
            Int2 c = new Int2(a.x, a.y);
            for (int j = 1; j <= len; ++j) {
                c.x += directionX[direction[0]];
                c.y += directionY[direction[0]];
                if (!map.isEmpty(c.x, c.y)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static int getDistance(int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        if (dx < dy) {
            return dx * 1414 + (dy - dx) * 1000;
        } else {
            return dy * 1414 + (dx - dy) * 1000;
        }
    }

    public static int computeDistance(List<Int2> path) {
        if (path.size() < 2) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < path.size() - 1; ++i) {
            total += getDistance(path.get(i).x, path.get(i).y, path.get(i + 1).x, path.get(i + 1).y);
        }
        return total;
    }

}
