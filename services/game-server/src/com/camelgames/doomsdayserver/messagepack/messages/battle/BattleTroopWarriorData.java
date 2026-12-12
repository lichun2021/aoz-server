package com.camelgames.doomsdayserver.messagepack.messages.battle;

import java.util.Map;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class BattleTroopWarriorData extends MessageBase implements Cloneable {
    @MessageField(name = "sid")
    public long sourceId;
    @MessageField(name = "so")
    public Map<Integer, Double> soldiers;

    public BattleTroopWarriorData getCopyForBattleEngine() { //Java版本战斗引擎使用的copy
        try {
            return (BattleTroopWarriorData) super.clone();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
