package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;

/**
 * 独立的跨服激战活动的配置，在配置层和普通的跨服激战活动基本一致
 * 
 * @author ocean
 *
 */
public class SuperCarnivalIndependentActivityConf extends SuperCarnivalActivityConf {

    public SuperCarnivalIndependentActivityConf(ActivityBaseConf baseConf) {
        super(baseConf);
        this.independent = true;
    }

}
