package com.camelgames.doomsdayserver.configs;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.messages.MessageBase;

public class ErrorTextConf extends MessageBase {

    private int id;

    // 语言
    private Map<GameLanguage, String> texts = new HashMap<GameLanguage, String>();
    private int antiIndulged = 0;

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        for (GameLanguage lan : GameLanguage.values()) {
            texts.put(lan, row.getCellByName(lan.toString()).getString());
        }
        this.antiIndulged = row.getCellByName("antiIndulged").getInt(0);
    }

    public int getId() {
        return id;
    }

    public String getText(GameLanguage lan) {
        String text = texts.get(lan);
        if (text == null) {
            return texts.get(GameLanguage.en_US);
        } else {
            return text;
        }

    }

    public void setText(GameLanguage lan, String text) {
        texts.put(lan, text);
    }

    public int getAntiIndulged() {
        return antiIndulged;
    }

}
