package com.camelgames.doomsdayserver.messagepack.messages.battle;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class BattleRetreatUser extends MessageBase implements Cloneable {
    @MessageField(name = "uid")
    public long userId;
    @MessageField(name = "asid")
    public long armySourceId;
    @MessageField(name = "time")
    public long time;
    @MessageField(name = "frame")
    public int frame;

    public BattleRetreatUser getCopyForBattleEngine() { //Java版本战斗引擎使用的copy
        try {
            return (BattleRetreatUser) super.clone();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
