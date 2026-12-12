package com.camelgames.doomsdayserver.rpc.impl;

import java.util.Calendar;
import java.util.List;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.AllianceRaidStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetBattleFieldWarId;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliraid.RPCAlliRaidHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliraid.RPCAlliRaidOpen;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliraid.RPCAlliRaidRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliRaidReportSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.raid.AlliancePveWarService;
import com.camelgames.doomsdayserver.raid.AllianceRaidArmyService;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidMailManager;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidRankManager;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveReminderEvent;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

@RPCAnnotation
public class AllianceRaidHandler {

    @RPCMethodAnnotation
    public RPCAlliRaidRankBoard.Response alliRaidRankBoard(RequestContext context, RPCAlliRaidRankBoard.Request request) {
        RPCAlliRaidRankBoard.Response response = new RPCAlliRaidRankBoard.Response();
        List<RankUnit> list = AllianceRaidRankManager.instance.findTop100(request.group);
        int idx = 0;
        for (RankUnit unit : list) {
            WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(unit.getId());
            if (wa != null) {
                ViewAlliance view = ViewService.instance.createAllianceSimpleView(wa);
                view.alliRaidDuration = (int) unit.getScore();
                response.ranks.add(view);
                if (unit.getId() == context.getUser().getAllianceId()) response.selfRank = idx+1;
                idx++;
            }
        }
        if (response.selfRank == null) response.selfRank = -1;
        //不使用RankUnit内的排名了，WorldAlliance wa == null时ranks内的排名和RankUnit内的会对不上，ranks内的index直接作为排名
        //response.selfRank = AllianceRaidRankManager.instance.getRank(request.group, context.getUser().getAllianceId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCAlliRaidHistory.Response alliRaidHistory(RequestContext context, RPCAlliRaidHistory.Request request) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<AllianceRaid> raids = dbTool.queryList("select * from " + AllianceRaid.EntryTableName + " where alliance_id=? and status = ?  order by start_time desc limit 10;", AllianceRaid.class,
                new Object[] { context.getUser().getAllianceId(), AllianceRaidStatus.finish.id() });

        RPCAlliRaidHistory.Response response = new RPCAlliRaidHistory.Response();
        for (AllianceRaid raid : raids) {
            ViewAlliRaidReportSimple view = new ViewAlliRaidReportSimple();
            view.group = raid.getGroupId();
            view.win = raid.isWin();
            view.startTime = (int) (raid.getEndTime() / 1000);
            view.duration = raid.getUseTime();
            view.playBackId = raid.getId();
            response.list.add(view);
        }
        return response;
    }

    @RPCMethodAnnotation
    public void alliRaidOpen(RequestContext context, RPCAlliRaidOpen.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not joined an alliance", user.getId());
        Assertion.isTrue(AllianceService.instance.isAllianceLeader(user.getId()), RPCErrorType.ErrorDataError, "user %d rank level not enough", user.getId());

        Assertion.isTrue(AllianceRaidService.instance.isOpenAlliRaid(), RPCErrorType.ErrorDataError, "server %d alliance raid not opend", ConstantConfig.server_id);

        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        AllianceBuildingInfo allianceCity = AllianceBuildingService.instance.getAllianceBuilding(alliance.getId(), GlobalType.mapAllianceCity);
        Assertion.isTrue(allianceCity != null && allianceCity.getLevel()+1 >= GlobalConf.instance.getAlliRaidCityLevel(), RPCErrorType.ErrorDataError,
                "alliance %d territory is less than %d", alliance.getId(), GlobalConf.instance.getAlliRaidMinTerritory());

        
        AllianceMember chief = AllianceService.instance.getAllianceChief(alliance.getId());
        Assertion.notNull(chief, RPCErrorType.ErrorDataError, "alliance %d chief is null", alliance.getId());
        MapNodeManager.getInstance().lockUser(chief.getUserId());

        AllianceRaidArmyService.instance.checkJoin(alliance.getId(), user.getId());

        Assertion.isTrue(AllianceRaidService.instance.findByAllianceId(alliance.getId()).size() == 0, RPCErrorType.ErrorAlliRaidOpened, "alliance %d has raid which status is open or fight", alliance
                .getId());
        AllianceRaidService.instance.refreshAllianceRaid(alliance.getId());
        Assertion.isTrue(alliance.getRaidTimes() < GlobalConf.instance.getAlliRaidTimesPerWeek(), RPCErrorType.ErrorAlliRaidMaxTimesPerWeek, "alliance %d max raid times this week", alliance.getId(),
                alliance.getRaidTimes());

        int lastPassId = AllianceRaidService.instance.getLastPassRaidId(alliance.getId());
        Assertion.isTrue(lastPassId + 1 >= request.group, RPCErrorType.ErrorDataError, "alliance %d raid %d is locked", alliance.getId(), request.group);

        long startTime = Time.nowLong() + GlobalConf.instance.getAlliRaidOpenTime() * Time.Minute;
        long finishTime = startTime + GlobalConf.instance.getAlliRaidFinishTime() * Time.Minute;

        // 周二,周四,周六不能开启副本
        int dayOfWeek = Time.calendar(startTime).get(Calendar.DAY_OF_WEEK);
        Assertion.isTrue(dayOfWeek != Calendar.SATURDAY && dayOfWeek != Calendar.THURSDAY && dayOfWeek != Calendar.TUESDAY, RPCErrorType.ErrorAlliRaidOpenTimeError, "");

        int normalCrossServer = (int) AlliBattleDataManager.instance.getNormalCrossServerId();
        long raidId = 0;
        try {
            RPCGetBattleFieldWarId.Request req = new RPCGetBattleFieldWarId.Request();
            req.allianceId = user.getAllianceId();
            req.startTime = startTime;
            req.finishTime = finishTime;
            RPCGetBattleFieldWarId.Response resp = GSService.instance.tryAlliBattleRequest(normalCrossServer, req, RPCGetBattleFieldWarId.Response.class);
            raidId = resp.warId;
        } catch (Exception e) {
            LoggerService.debug("alliance raid route msg error battleServer:{},userId:{},sid:{},request:{} inactive", normalCrossServer, user.getId(), request.commonRequest.sid, request);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
            return;
        }

        if (raidId == 0) {
            LoggerService.debug("alliance {} has alli battle in one hour ", alliance.getId());
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorHasAlliBattleInOneHour));
            return;
        }

        AllianceRaid raid = new AllianceRaid();
        raid.setId(raidId);
        raid.setAllianceId(alliance.getId());
        raid.setStartTime(startTime);
        raid.setFinishTime(finishTime);
        raid.setGroupId(request.group);
        raid.setStatus(AllianceRaidStatus.waiting);
        AllianceRaidService.instance.create(raid);

        alliance.setRaidLastOpenTime(startTime);
        AllianceService.instance.update(alliance);

        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(alliance.getId());
        for (long uid : members) {
            AllianceRaidMailManager.sendAlliRaidOpenMail(uid, raid, user.getName());

            CommonResponse.getUpdate(user.getId()).lastPassRaidId = AllianceRaidService.instance.getLastPassRaidId(user.getAllianceId());
            CommonResponse.getUpdate(user.getId()).raidLeftCount = AllianceRaidService.instance.getWeekRaidLeftTimes(user.getAllianceId());

            OfflineMsgService.instance.recordMessage(uid, NoticeType.AlliRaidReminder, null);
        }

        ScheduleEventManager.instance.submit(new AlliPveReminderEvent(raid.getId(), raid.getStartTime()));

        AllianceRaidService.instance.syncRaid(raid);

        AlliancePveWarService.instance.startWar(raid.getId());
    }

}
