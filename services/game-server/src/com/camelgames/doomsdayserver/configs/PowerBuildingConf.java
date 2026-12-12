package com.camelgames.doomsdayserver.configs;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.messages.MessageBase;

public class PowerBuildingConf extends MessageBase {
    int buildingLevel;
    Map<Integer, Integer> scores = new LinkedHashMap<>();
    List<Integer> buildingGids = Arrays.asList(
            GlobalType.cityMajorCity.id(),
            GlobalType.cityVehicleFactory.id(),
            GlobalType.cityHightechBarrack.id(),
            GlobalType.cityBarracks.id(),
            GlobalType.cityMachineBarrack.id(),
            GlobalType.cityHospital.id(),
            GlobalType.cityAcademy.id(),
            GlobalType.cityTrainField.id(),
            GlobalType.cityFirstAid.id()
            );
    
    public void init(Row row) {
        buildingLevel = row.getCellByName("level").getInt();
        for (int gid : buildingGids) {
            int score = row.getCellByName("score_"+gid).getInt();
            scores.put(gid, score);
        }
    }
    
    public int getBuildingLevel() {
        return buildingLevel;
    }
    
    public Map<Integer, Integer> getBuildingScores() {
        return scores;
    }
}