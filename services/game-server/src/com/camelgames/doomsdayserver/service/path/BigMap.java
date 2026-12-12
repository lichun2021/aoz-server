package com.camelgames.doomsdayserver.service.path;

public class BigMap {
    private int mapHeight, mapWidth;
    private boolean weightMap[][];

    public BigMap(int width, int height) {
        this.mapHeight = height;
        this.mapWidth = width;
        weightMap = new boolean[this.mapWidth][this.mapHeight];
    }

    public BigMap(BigMap map) {
        this.mapHeight = map.mapHeight;
        this.mapWidth = map.mapWidth;
        this.weightMap = new boolean[this.mapWidth][this.mapHeight];
        for (int i = 0; i < weightMap.length; ++i) {
            System.arraycopy(map.weightMap[i], 0, weightMap[i], 0, weightMap[i].length);
        }
    }

    public void paint(Int2 leftTop, int paintWidth, int paintHeight, boolean add) {
        for (int i = 0; i < paintHeight; i++) {
            int y = i + leftTop.y;
            if (y < 0 || y >= this.mapHeight) {
                continue;
            }

            for (int j = 0; j < paintWidth; j++) {
                int x = j + leftTop.x;
                if (x < 0 || x >= this.mapWidth) {
                    continue;
                }

                weightMap[x][y] = add;
            }
        }
    }

    public boolean isEmpty(int x, int y) {
        if (x >= 0 && x < mapWidth && y >= 0 && y < mapHeight) {
            return !weightMap[x][y];
        }

        return false;
    }

    public boolean isBlock(int x, int y) {
        if (x >= 0 && x < mapWidth && y >= 0 && y < mapHeight) {
            return weightMap[x][y];
        }

        return true;
    }

    public boolean isForceNeighbor(int x, int y, int x2, int y2) {
        if (x >= 0 && x < mapWidth && y >= 0 && y < mapHeight && x2 >= 0 && x2 < mapWidth && y2 >= 0 && y2 < mapHeight) {
            return weightMap[x][y] && !weightMap[x2][y2];
        }
        return false;
    }

    public boolean isSubgoal(int x, int y) {
        if (weightMap[x][y]) {
            return false;
        }
        for (int dx = -1; dx <= 1; dx += 2) {
            for (int dy = -1; dy <= 1; dy += 2) {
                int newX = x + dx;
                int newY = y + dy;
                if (newX >= 0 && newX < mapWidth && newY >= 0 && newY < mapHeight && weightMap[newX][newY]) {
                    if (!weightMap[newX][y] && !weightMap[x][newY]) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public int getMapWidth() {
        return mapWidth;
    }

    public int getMapHeight() {
        return mapHeight;
    }

    public void fillStageData(byte[][] stageMap, int level) {
        for (int x = 0; x < this.weightMap.length; x++) {
            for (int y = 0; y < this.weightMap[x].length; y++) {
                weightMap[x][y] |= (stageMap[x][y] > level);
            }
        }

    }
}
