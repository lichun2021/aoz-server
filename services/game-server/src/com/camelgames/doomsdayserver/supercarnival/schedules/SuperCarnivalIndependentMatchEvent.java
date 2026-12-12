package com.camelgames.doomsdayserver.supercarnival.schedules;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalIndependentActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTimeManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalDbToolManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalMatch;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.tools.Time;

public class SuperCarnivalIndependentMatchEvent extends ScheduleEvent {

    /**
     * 周四执行的程序，生成独立跨服激战活动的匹配信息
     * 
     * 第一期用作参考，后续会考虑作为自动匹配的依据
     */
    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        if (SuperCycleService.instance.isCloseOldCycleGroupAct()) { //开启跨服大循环以后就不再参加匹配
            return;
        }

        if (ConstantConfig.audit_status != 0) { //审核服不加入匹配
            LoggerService.debug("SuperCarnivalIndependentMatchEvent server in audit status");
            return;
        }
        if (SuperCarnivalIndependentActivityManager.instance.getCurAct() == null) { //本服没有配置独立激战活动，不生成匹配数据
            return;
        }

        long now = Time.nowLong();
        long weekStartTime = SpaceWarTimeManager.monday(now);

        if (now < weekStartTime + 3 * Time.Day) { // 周四之前不检查匹配数据
            return;
        }

        if (ActivityConfManager.instance.getServerLoopOpenTime() == 0) { //还没有设置开服时间的服务器不生成匹配数据
            return;
        }

        if (weekStartTime - ActivityConfManager.instance.getServerLoopOpenTime() * 1000L < (60 - 6) * Time.Day) { //到本周日如果开服时间不够60天则不开
            LoggerService.debug("SuperCarnivalIndependentMatchEvent server open too short!current week={}, opentime={}", weekStartTime,
                    ActivityConfManager.instance.getServerLoopOpenTime() * 1000L);
            return;
        }
        
        long baseWeek = GlobalConf.instance.getSuperCarnivalIndependentBaseWeek();
        if (((weekStartTime - baseWeek) / Time.Week) % 4 >= 2) {
            //从某个固定时间点开始,每两周寻找没有大循环的服匹配独立激战,另外两周休息，保证每一个服的独立跨服激战间隔1个月
            LoggerService.debug("SuperCarnivalIndependentMatchEvent not valid week!current week={}, baseweek={}", weekStartTime, baseWeek);
            return;
        }


        if (CycleGroupRankActManager.instance.hasValidCycleActivity()) { //本周有开启的大循环，不生成相关数据
            LoggerService.debug("SuperCarnivalIndependentMatchEvent has valid cycle activity");
            return;
        }

        SuperCarnivalMatch match = SuperCarnivalDbToolManager.instance.findMatch(weekStartTime, ConstantConfig.server_id);
        if (match != null) { //本周已经生成了数据
            LoggerService.debug("SuperCarnivalIndependentMatchEvent already has match");
            return;
        }
        SuperCarnivalService.instance.createMatchInfo(weekStartTime);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
