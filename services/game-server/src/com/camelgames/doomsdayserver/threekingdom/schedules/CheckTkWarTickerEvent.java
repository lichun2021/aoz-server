package com.camelgames.doomsdayserver.threekingdom.schedules;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class CheckTkWarTickerEvent extends ScheduleEvent {

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        if (conf == null) {
            return;
        }

        long now = Time.nowLong();

        if (now >= act.getStartTime() && now <= act.getStartTime() + Time.Minute) {
            List<Long> activeUserIds = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.TkStart.id();
            for (long userId : activeUserIds) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                if (user == null) {
                    continue;
                }
                ticker.value1 = getActName(userId, conf);
                CommonResponse.addUpdateView(userId, ticker);
            }
            LoggerService.debug("add ValleyWar notice :" + ticker.type);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public String getActName(long userId, ThreeKingdomActivityConf conf) {
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
        return conf.getBase().getTitle(toLan);
    }

}
