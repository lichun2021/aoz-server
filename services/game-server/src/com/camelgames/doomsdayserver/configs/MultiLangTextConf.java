package com.camelgames.doomsdayserver.configs;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.messages.MessageBase;


public class MultiLangTextConf extends MessageBase {

    private String id;

    // 语言
    private Map<GameLanguage, String> texts = new HashMap<GameLanguage, String>();

    public void init(Row row) {
        this.id = row.getCellByName("id").getString();
        for (GameLanguage lan : GameLanguage.values()) {
            texts.put(lan, row.getCellByName(lan.toString()).getString());
        }
    }

    public String getId() {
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

}
