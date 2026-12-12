package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.dom4j.Element;

import java.util.List;

public abstract class CommonActivityConf {
    protected ActivityBaseConf base;
    protected int validTime = 24 * 3600;

    public abstract void init();

    public boolean isFinished() {
        return Time.nowInt() > base.getEndTime() + validTime;
    }

    public boolean timeIsInActivity(int time) {
        if (base.getBeginTime() <= time && time <= base.getEndTime()) {
            return true;
        }
        return false;
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public void setBase(ActivityBaseConf base) {
        this.base = base;
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser != null) {
            return this.base.toExhibitonItem(worldUser.getLanguage());
        } else {
            return null;
        }
    }

    public long id() {
        return base.getId();
    }

    @SuppressWarnings("unchecked")
    protected List<Element> elements(String name) {
        Element root = base.getXml().getRootElement().element(name);
        if (root == null) {
            return Lists.newArrayList();
        }
        return root.elements();
    }

}
