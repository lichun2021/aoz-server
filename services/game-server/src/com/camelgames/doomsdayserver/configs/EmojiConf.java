package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class EmojiConf extends MessageBase {
    int gid;
    int sort;
    String textId;
    int resId;
    String act;

    public void init(Row row) {
        gid = row.getCellByName("id").getInt();
        sort = row.getCellByName("sort").getInt();
        textId = row.getCellByName("textid").getString();
        resId = row.getCellByName("resId").getInt();
        act = row.getCellByName("act").getString();
    }

    @MessageField(name = "g")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "s")
    public int getSort() {
        return sort;
    }

    @MessageField(name = "t")
    public String getTextId() {
        return textId;
    }

    @MessageField(name = "r_id", comments = "用于识别表情spin的资源Id")
    public int getResId() {
        return resId;
    }

    @MessageField(name = "a", comments = "用于识别表情该spin下的动作Id")
    public String getActId() {
        return act;
    }
}
