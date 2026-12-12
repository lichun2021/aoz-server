package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class OfflineConf extends MessageBase {

    private long id;

    private int category;

    private String desc;

    private OfflineTextConf title;

    private OfflineTextConf content;

    public void init(Row row) {
        this.id = row.getCellByName("id").getLong();
        this.category = row.getCellByName("category").getInt();
        this.desc = row.getCellByName("desc").getString();
    }

    public void addTitle(OfflineTextConf title) {
        this.title = title;
    }

    public void addContent(OfflineTextConf content) {
        this.content = content;
    }

    public long getId() {
        return id;
    }

    public int getCategory() {
        return category;
    }

    public String getDesc() {
        return desc;
    }

    public OfflineTextConf getTitle() {
        return title;
    }

    public OfflineTextConf getContent() {
        return content;
    }

}
