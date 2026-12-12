package com.camelgames.doomsdayserver.bean.activity.item;

import java.util.List;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ItemActivityMessage;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public abstract class ItemActivityConf {
    protected ActivityBaseConf base;

    public abstract void init();

    public long getId() {
        return base.getId();
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public void setBase(ActivityBaseConf base) {
        this.base = base;
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public abstract ItemActivityMessage toMessage(WorldUser user);

    public ItemActivityMessage toMessage(UserInfo user) {
        if (user == null) {
            return null;
        }
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        return toMessage(wu);
    }

    public abstract List<Integer> getAllActivityItemIds();

    public boolean timeIsInActivity(int time) {
        if (base.getBeginTime() <= time && time <= base.getEndTime()) {
            return true;
        }
        return false;
    }
}
