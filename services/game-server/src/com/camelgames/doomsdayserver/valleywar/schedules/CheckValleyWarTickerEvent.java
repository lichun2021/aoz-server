package com.camelgames.doomsdayserver.valleywar.schedules;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameEnums.ValleyActAlliGrade;
import com.camelgames.doomsdayserver.GameEnums.ValleyWarMail;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.bean.mail.AlliVsSimple;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDbToolManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarMailManager;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class CheckValleyWarTickerEvent extends ScheduleEvent {

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        if (conf == null) {
            return;
        }

        long now = Time.nowLong();

        if (now >= act.getStartTime() && now <= act.getStartTime() + Time.Minute) {
            List<Long> activeUserIds = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.ValleyWarStart.id();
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

//        if (now >= act.getActStatusStartTime() && now <= act.getActStatusStartTime() + Time.Minute && now > act.getGroupPrepareSTime() && now < act.getTop2EndTime()) {
//            List<Long> activeUserIds = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
//            ViewTicker ticker = new ViewTicker();
//            ticker.type = TickerNoticeType.ValleyWarPhaseStart.id();
//            for (long userId : activeUserIds) {
//                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
//                if (user == null) {
//                    continue;
//                }
//                ticker.value2 = act.getActStatus().id() + "";
//                ticker.value1 = getActName(userId, conf);
//                CommonResponse.addUpdateView(userId, ticker);
//            }
//            LoggerService.debug("add ValleyWar notice :" + ticker.type);
//        }

//        if ((now >= act.getActStatusEndTimes() - 10 * Time.Minute && now <= act.getActStatusEndTimes() - 9 * Time.Minute) || (now >= act.getActStatusEndTimes() - Time.Minute && now <= act
//                .getActStatusEndTimes() - Time.Hour + Time.Minute) && now > act.getGroupPrepareSTime() && now < act.getTop2EndTime()) {
//            List<Long> activeUserIds = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
//            ViewTicker ticker = new ViewTicker();
//            ticker.type = TickerNoticeType.ValleyWarPhaseEnd.id();
//            for (long userId : activeUserIds) {
//                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
//                if (user == null) {
//                    continue;
//                }
//
//                ticker.value2 = act.getActStatus().id() + "";
//                ticker.value1 = getActName(userId, conf);
//                CommonResponse.addUpdateView(userId, ticker);
//            }
//            LoggerService.debug("add ValleyWar notice :" + ticker.type);
//        }
//
//        if (act.getTop1State() && now <= act.getTop2EndTime() + 2 * Time.Minute && now >= act.getTop2EndTime()) {
//            List<Long> activeUserIds = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
//
//            List<Map> resultMap = ValleyWarDbToolManager.instance.getAlliMsgByGrade(act.getActId(), ValleyActAlliGrade.Champion.id(), conf.getServerMap().get(ConstantConfig.server_id));
//            List<AlliVsSimple> list = ValleyWarMailManager.fillList(resultMap, ValleyActAlliGrade.Champion.id(), ValleyWarMail.Champion);
//            ViewTicker ticker = new ViewTicker();
//            ticker.type = TickerNoticeType.ValleyWarChampion.id();
//            String n = "#" + list.get(0).getServerId() + "(" + list.get(0).getShortName() + ")" + list.get(0).getFullName();
//            ticker.value1 = n;
//            if (list.size() != 0) {
//                for (long userId : activeUserIds) {
//                    WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
//                    if (user == null) {
//                        continue;
//                    }
//                    CommonResponse.addUpdateView(userId, ticker);
//                }
//            }
//            LoggerService.debug("add ValleyWar notice :" + ticker.type);
//        }

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public String getActName(long userId, ValleyWarActivityConf conf) {
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
        return conf.getBase().getTitle(toLan);
    }

}
