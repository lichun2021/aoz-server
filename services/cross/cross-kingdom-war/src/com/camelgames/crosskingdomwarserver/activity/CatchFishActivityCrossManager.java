package com.camelgames.crosskingdomwarserver.activity;

import com.camelgames.crosskingdomwarserver.schedule.ScheduleEvent;
import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.crosskingdomwarserver.service.CatchFishActivityCrossService;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomServerService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.catchfish.CatchFishDataManager;
import com.camelgames.doomsdayserver.catchfish.beans.centerdb.CatchFishAct;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.tools.Time;

/**
 * 捕鱼活动跨服活动管理器
 * 
 * 
 * @author liming
 * @date   2022-06-07 18:28
 */
public class CatchFishActivityCrossManager extends CommonActivityCrossManager {

    public static CatchFishActivityCrossManager instance;
    
    public CatchFishActivityCrossManager() {
        instance = this;
    }
    
    @Override
    public ActivityType getType() {
        return ActivityType.CatchFish;
    }

    @Override
    public CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new CatchFishActivityConf();
    }

    @Override
    public void addToManager(CommonActivityConf conf) {
        super.addToManager(conf);
        CatchFishActivityCrossService.instance.createCatchFishAct((CatchFishActivityConf) conf);
        CatchFishActivityCrossService.instance.createActServer((CatchFishActivityConf)conf);
    }

    public void onBootstrap() {
        ScheduleEventManager.instance.submit(new LoadCatchFishActivityEvent());
    }
    
    public CatchFishActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (CatchFishActivityConf) conf;
            }
        }
        return null;
    }
    
    public CatchFishActivityConf getActConfById(long actId) {
        return (CatchFishActivityConf) activityConfMap.get(actId);
    }

    // 加载活动配置，创建排行榜，清理过期排行榜
    private class LoadCatchFishActivityEvent extends ScheduleEvent {

        public LoadCatchFishActivityEvent() {
            super(Time.Minute);
        }

        @Override
        public String getId() {
            return String.format("%s_%d", this.getClass().getName(), getType().id());
        }

        @Override
        public void exec() {
            if (ConstantConfig.server_id != CrossKingdomServerService.instance.minBattleServer()) {
                return;
            }
            try {
                ActivityConfCrossManager.instance.loadActivity(instance, new Object[] {getType().id()});
                CatchFishActivityCrossService.instance.loadRankCache();
                // 顺带清理一下过期的排行榜缓存
                CatchFishActivityCrossService.instance.clearRankCache();
            } catch (Exception e) {
                LoggerService.error(this.getId() + " error {}", e);
            } finally {
                ScheduleEventManager.instance.submit(new LoadCatchFishActivityEvent());
            }
        }
        
        @Override
        public void onFailed(Throwable e) {
            ScheduleEventManager.instance.submit(new LoadCatchFishActivityEvent());
        }
    }
}
