package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AlliRaidNpcAiType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class AllianceRaidTroopConf extends MessageBase {

    @MessageField(name = "id")
    public int id;

    @MessageField(name = "npc_list")
    public List<Integer> npcList = Lists.newArrayList();

    @MessageField(name = "t")
    public int aiType;

    @MessageField(name = "d")
    public int difficulty;

    @MessageField(name = "sat")
    public int startActionTime;

    // 单位秒
    private int moveInterval;

    private int troopCount;

    public AllianceRaidTroopConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.npcList = GameUtility.convertStringToList(row.getCellByName("npcList").getString().replace(";", ","), Integer.class);
        this.aiType = row.getCellByName("aiType").getInt();
        this.difficulty = row.getCellByName("difficulty").getInt();
        this.startActionTime = row.getCellByName("startActionTime").getInt();
        this.moveInterval = row.getInt("IntervalTime");
        this.troopCount = row.getInt("armyAmount");
    }

    public int getId() {
        return id;
    }

    public List<Integer> getNpcList() {
        return npcList;
    }

    public int getAiType() {
        return aiType;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public int getStartActionTime() {
        return startActionTime;
    }

    public boolean isMoved() {
        return aiType == AlliRaidNpcAiType.random.id() || aiType == AlliRaidNpcAiType.shortest_path.id();
    }

    public int getMoveInterval() {
        return moveInterval;
    }

    public int getTroopCount() {
        return troopCount;
    }

}
