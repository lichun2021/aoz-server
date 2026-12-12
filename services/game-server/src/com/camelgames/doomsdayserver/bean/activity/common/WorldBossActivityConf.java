package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.tools.Time;

public class WorldBossActivityConf {
    public static final String broadcast_title = "3";
    public static final String broadcast_content = "4";

    protected ActivityBaseConf base;
    private int protectDay = 7;
    private int lastHour = 24;
    private int eventDay = 1;

    public WorldBossActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseConstants();
    }

    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("data");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            protectDay = row.getCellByName("protect_time").getInt();
            lastHour = row.getCellByName("last_time").getInt();
            eventDay = row.getCellByName("event_time").getInt();
        }
    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }


    public ActivityExhibitionItem toExhibitonItem(UserInfo user) {
        return null;
    }

    public int getProtectTime() {
        return protectDay * 24 * 3600;
    }

    public int getLastHour() {
        return lastHour;
    }

    public int getEventDay() {
        return eventDay;
    }

}
