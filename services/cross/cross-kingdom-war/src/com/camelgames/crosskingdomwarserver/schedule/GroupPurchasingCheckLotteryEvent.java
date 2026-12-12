package com.camelgames.crosskingdomwarserver.schedule;

import java.util.Map;
import java.util.Set;

import com.camelgames.crosskingdomwarserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomServerService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.GroupPurchasingLotteryType;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.tools.Time;

public class GroupPurchasingCheckLotteryEvent extends ScheduleEvent {

    public GroupPurchasingCheckLotteryEvent() {
        super(Time.Minute);
    }

    @Override
    public void exec() {
        if (ConstantConfig.server_id != CrossKingdomServerService.instance.minBattleServer())
            return;

        Map<Long, GroupPurchasingActivityConf> map = GroupPurchasingService.instance.getConfs();
        for (GroupPurchasingActivityConf conf : map.values()) {
            LoggerService.debug("GroupPurchasingCheckLotteryEvent actid {}", conf.getBase().getId());
            GroupPurchasingAct act = GroupPurchasingService.instance.findAct(conf.getBase().getId());
            if (act == null) {
                continue;
            }
            if (act.isInPurchasing() && !act.isLotterySettle()) {
                LoggerService.debug("GroupPurchasingCheckLotteryEvent actid {} check lottery", conf.getBase().getId());
                Set<Integer> groupIds = conf.getGroupMap().keySet();
                for (int groupId : groupIds) {
                    if (GroupPurchasingService.instance.getLotteryResultCount(act.getActId(), groupId,
                            GroupPurchasingLotteryType.FirstPrize.id()) == 0) {
                        // 检查填充1等奖
                        GroupPurchasingService.instance.fillFirstPrize(act.getActId(), groupId);
                    }
                }
                act.setLotterySettle(true);
                GroupPurchasingService.instance.update(act);
            }
        }

        ScheduleEventManager.instance.submit(new GroupPurchasingCheckLotteryEvent());
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new GroupPurchasingCheckLotteryEvent());
    }
}
