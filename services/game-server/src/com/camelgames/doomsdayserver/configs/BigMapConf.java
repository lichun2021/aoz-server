package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class BigMapConf extends MessageBase {
    List<Integer> obstacles = new ArrayList<Integer>();
    List<Integer> invalidGrids = new ArrayList<Integer>();
    List<Integer> waterMonsters = new ArrayList<Integer>();

    @MessageField(name = "obs")
    public List<Integer> getObstacles() {
        return obstacles;
    }

    public void addObstacles(Integer obstacle) {
        if (this.obstacles == null)
            this.obstacles = new ArrayList<Integer>();
        this.obstacles.add(obstacle);
    }

    @MessageField(name = "inv_g")
    public List<Integer> getInvalidGrids() {
        return invalidGrids;
    }

    public void addInvalidGrids(Integer invalidGrid) {
        if (this.invalidGrids == null)
            this.invalidGrids = new ArrayList<Integer>();
        this.invalidGrids.add(invalidGrid);
    }

    @MessageField(name = "obs")
    public void setObstacles(List<Integer> obstacles) {
        this.obstacles = obstacles;
    }

    @MessageField(name = "inv_g")
    public void setInvalidGrids(List<Integer> invalidGrids) {
        this.invalidGrids = invalidGrids;
    }

    @MessageField(name = "water")
    public List<Integer> getWaterMonsters() {
        return waterMonsters;
    }

    @MessageField(name = "water")
    public void setWaterMonsters(List<Integer> waterMonsters) {
        this.waterMonsters = waterMonsters;
    }

}
