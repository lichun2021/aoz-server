package com.camelgames.doomsdayserver.configs.safecode;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;

public class SafeCodeConf extends MessageBase {

    private int id;
    private final Map<GameEnums.GameLanguage, String> texts = new HashMap<GameEnums.GameLanguage, String>();

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        for (GameEnums.GameLanguage lan : GameEnums.GameLanguage.values()) {
            texts.put(lan, row.getCellByName(lan.toString()).getString());
        }
    }

    public int getId() {
        return id;
    }

    public String getText(GameEnums.GameLanguage lan) {
        String text = texts.get(lan);
        if (text == null) {
            return texts.get(GameEnums.GameLanguage.en_US);
        } else {
            return text;
        }

    }

    public void setText(GameEnums.GameLanguage lan, String text) {
        texts.put(lan, text);
    }

}
