package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInviteDisplay;

public class InviteDisplayActivityConf {
    protected ActivityBaseConf base;
    private String text;

    public void initTime(Row row) {
        text = row.getString("text");
    }

    public String getStartTime() {
        return text;
    }

    public ViewInviteDisplay toDisplay() {
        ViewInviteDisplay display = new ViewInviteDisplay();
        display.displayText = text;
        return display;
    }

    public void setBaseConf(ActivityBaseConf baseConf) {
        this.base = baseConf;

    }

    public ActivityBaseConf getBase() {
        return base;
    }

}
