package com.camelgames.doomsdayserver.messagepack.messages.battle;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class BattleSnapData extends MessageBase {

    @MessageField(name = "start_t")
    public long startTime;
    @MessageField(name = "item_id")
    public int itemId;
    @MessageField(name = "frame_c")
    public int frameCount;
    @MessageField(name = "time_nc")
    public float timeNotCounted;
    @MessageField(name = "armies")
    public List<BattleArmyData> armies = new ArrayList<BattleArmyData>();
    @MessageField(name = "r_s")
    public int randomSeed;


    public BattleSnapData copy() {
        BattleSnapData battleSnapData = new BattleSnapData();
        battleSnapData.startTime = startTime;
        battleSnapData.itemId = itemId;
        battleSnapData.frameCount = frameCount;
        battleSnapData.timeNotCounted = timeNotCounted;
        battleSnapData.armies = new ArrayList<BattleArmyData>(armies);
        return battleSnapData;
    }
}
