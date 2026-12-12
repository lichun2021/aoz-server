package com.camelgames.doomsdayserver.bean.activity.common;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleGroup;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleTime;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class SuperCycleTextActivityConf {

    protected ActivityBaseConf base;

    public SuperCycleTextActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        long now = Time.nowLong();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null || !user.isLocalUser()) {
            return null;
        }

        // 5周随意写的,只要大于第一次大循环开启之前就行了
        long serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        if (0 == serverOpenTime || serverOpenTime + 5 * Time.Week > Time.nowLong()) {
            return null;
        }

        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(user.getLanguage())) && !StringUtils.isEmpty(this.base.getDesc(user.getLanguage()))) {
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                {
                    String background = null;
                    SuperCycleWar war = SuperCycleService.instance.getLastWar();
                    if (war != null) {
                        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
                        if (groupType == SuperCycleGroup.CarnivalWar) { //玩家上一次如果是激战，那么这一次是时空
                            background = this.base.getBackGround1();
                        } else if (groupType == SuperCycleGroup.SpaceWar) {
                            background = this.base.getBackGround2();
                        }
                    }
                    if (StringUtils.isEmpty(background)) {
                        background = this.base.getBackGround();
                    }
                    item.background = background;
                }
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.type = this.getBase().getType().id();

                int baseId = getBaseTextId();
                item.title = this.base.getContent3(new Integer(baseId + 1).toString(), user.getLanguage());
                item.desc = this.base.getContent3(new Integer(baseId + 2).toString(), user.getLanguage());
                item.text1 = this.base.getContent3(new Integer(baseId + 3).toString(), user.getLanguage());

                item.startTime = Time.startOfWeek(now) / Time.Second;

                long endTime = Time.startOfWeek(now + Time.Week) / Time.Second;
                SuperCycleTime ct = SuperCycleService.instance.getCycleTime();
                if (ct != null && ct.getNextTime() >= Time.nowLong()) {
                    endTime = ct.getNextTime() / Time.Second;
                }
                item.endTime = endTime;
                item.superCycleTextTime1 = Math.max(0, (int) (item.endTime - Time.nowInt()));
                item.superCycleTextTime2 = Math.max(0, (int) (item.endTime - Time.nowInt() - Time.DailyTime * 2 + 2 * 3600));
                return item;
            }
        }
        return null;
    }

    private int getBaseTextId() {
        int baseTextId = 0;
        SuperCycleWar war = SuperCycleService.instance.getLastWar();
        if (war != null) {
            SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
            if (groupType == SuperCycleGroup.CarnivalWar) { //玩家上一次如果是激战，那么这一次是时空
                return 10;
            } else if (groupType == SuperCycleGroup.SpaceWar) {
                return 20;
            }
        }
        return baseTextId;
    }
}
