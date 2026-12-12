package com.camelgames.doomsdayserver.messagepack.messages.battle;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class BattleArmyData extends MessageBase {
    @MessageField(name = "id")
    public int id;
    @MessageField(name = "source")
    public long sourceId;
    @MessageField(name = "stat")
    public int state;
    @MessageField(name = "warrs")
    public List<BattleWarriorData> warriors;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public long getSourceId() {
        return sourceId;
    }

    public void setSourceId(long sourceId) {
        this.sourceId = sourceId;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public List<BattleWarriorData> getWarriors() {
        return warriors;
    }

    public void setWarriors(List<BattleWarriorData> warriors) {
        this.warriors = warriors;
    }

}
