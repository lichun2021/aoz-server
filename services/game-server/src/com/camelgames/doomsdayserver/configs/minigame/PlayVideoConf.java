package com.camelgames.doomsdayserver.configs.minigame;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class PlayVideoConf extends MessageBase {
    private int id;
    private String resId;
    private String textId;
    private String flame;
    private String x;
    private String y;

    public PlayVideoConf() {

    }

    public void init(Row row) {
        this.id = row.getInt("id");
        this.resId = row.getString("res_id");
        this.textId = row.getString("text_id");
        this.flame = row.getString("flame");
        this.x = row.getString("x");
        this.y = row.getString("y");
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "res_id")
    public String getResId() {
        return resId;
    }

    @MessageField(name = "text_id")
    public String getTextId() {
        return textId;
    }

    @MessageField(name = "flame")
    public String getFlame() {
        return flame;
    }

    @MessageField(name = "x")
    public String getX() {
        return x;
    }

    @MessageField(name = "y")
    public String getY() {
        return y;
    }
}
