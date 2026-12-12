package com.camelgames.doomsdayserver.buildActivity.schedules;

import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityDataManager;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityDbToolManager;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildAct;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class BuildActRankTickerEvent extends ScheduleEvent {

    @Override
    public void exec() {
        BuildAct act = BuildActivityDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        BuildActivityConf conf = act.getActConf();
        if (conf == null) {
            return;
        }
        int groupId = conf.getServerGroupMap().get(ConstantConfig.server_id);
        List<ViewUserSimple> userRanks = BuildActivityDbToolManager.instance.queryRank(act.getActId(), groupId, 3, conf.getRankLimit(), true);
        if (userRanks.size() == 0) {
            return;
        }
        List<String> lst = Lists.newArrayList();
        for (ViewUserSimple view : userRanks) {
            lst.add(String.valueOf(view.serverId));
            lst.add(String.valueOf(view.allianceShortName));
            lst.add(String.valueOf(view.name));
        }
        ViewTicker ticker = new ViewTicker();
        ticker.type = TickerNoticeType.BuildActRank.id();
        ticker.value1 = StringUtils.join(lst, ",");

        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            CommonResponse.addUpdateView(userId, ticker);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}
