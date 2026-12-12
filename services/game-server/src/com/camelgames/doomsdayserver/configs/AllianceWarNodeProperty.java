package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AllianceWarNodeProperty extends MessageBase {
    private String type;
    private int count;
    private float effect;
    private int speed;
    private String formations;

    public AllianceWarNodeProperty() {
    }

    public void init(Row row) {
        this.type = row.getString("Type");
        this.count = row.getInt("Count");
        this.effect = row.getFloat("Effect");
        this.speed = row.getInt("Speed");
        this.formations = row.getString("Formations");
    }

    @MessageField(name = "t")
    public String getType() {
        return type;
    }

    @MessageField(name = "cnt")
    public int getCount() {
        return count;
    }

    @MessageField(name = "eft")
    public float getEffect() {
        return effect;
    }

    @MessageField(name = "sp")
    public int getSpeed() {
        return speed;
    }

    @MessageField(name = "fs")
    public String getFormations() {
        return formations;
    }

}
