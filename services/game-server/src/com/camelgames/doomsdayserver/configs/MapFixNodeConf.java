package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.google.common.collect.Lists;

public class MapFixNodeConf {

    int gid;
    List<MapFixNodeConfPos> posConfs = Lists.newArrayList();

    public MapFixNodeConf() {

    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
    }

    public void addPos(Row row) {
        MapFixNodeConfPos fixPos = new MapFixNodeConfPos();
        fixPos.init(row);
        this.posConfs.add(fixPos);
    }

    public static class MapFixNodeConfPos {
        int x;
        int y;
        int index;

        public void init(Row row) {
            String pos[] = row.getCellByName("pos").getString().split(",");
            x = Integer.parseInt(pos[0]);
            y = Integer.parseInt(pos[1]);
            index = row.getCellByName("index").getInt(0);
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public int getIndex() {
            return index;
        }

    }

    public int getGid() {
        return gid;
    }

    public List<MapFixNodeConfPos> getPosConfs() {
        return posConfs;
    }

}
