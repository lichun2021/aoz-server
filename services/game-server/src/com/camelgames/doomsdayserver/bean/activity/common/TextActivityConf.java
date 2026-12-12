package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.tools.Time;

public class TextActivityConf {
    protected ActivityBaseConf base;
    public TextActivityConf(){
        
    }
    public TextActivityConf(ActivityBaseConf base){
        this.base = base;
    }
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

     public boolean timeIsInActivity(int time) {
        if (base.getBeginTime() <= time && time <= base.getEndTime()) {
            return true;
        }
        return false;
    }
}
