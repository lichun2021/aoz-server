package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Sets;

import java.util.Set;

public class ChatKeywordConf extends MessageBase {

    private int id;
    private int type;
    private Set<String> texts = Sets.newHashSet();

    public ChatKeywordConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt(0);
        this.type = row.getCellByName("type").getInt(0);
        for (int i = 1; i <= 1000; i++) {
            Cell cell = row.getCellByName("text" + i);
            if (cell == Cell.Null) {
                break;
            }
            String str = cell.getString();
            if (StringUtil.isNullOrTrimEmpty(str))
                continue;
            texts.add(str);
        }
    }

    public int getId() {
        return id;
    }

    public Set<String> getTexts() {
        return texts;
    }

    public int getType() {
        return type;
    }

    public int getFestivalId() {
        return this.id * 10000 + type;
    }

}
