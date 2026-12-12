package com.camelgames.doomsdayserver.rpc.impl;

import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossAlli;
import com.camelgames.doomsdayserver.bean.AllianceDailyBossProgress;
import com.camelgames.doomsdayserver.bean.UserAllianceDailyBoss;
import com.camelgames.doomsdayserver.bean.UserAllianceDailyBossHistory;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AllianceDailyBigBossConstantConf;
import com.camelgames.doomsdayserver.configs.AllianceDailyBigBossRankConf;
import com.camelgames.doomsdayserver.configs.AllianceDailyBossIndexConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFightAllianceDailyBoss;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceDailyBossHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAllianceDailyBossStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceDailyBossHistory;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AllianceDailyBigBossService;
import com.camelgames.doomsdayserver.service.AllianceDailyBossService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class AllianceDailyBossHandler {

    @RPCMethodAnnotation
    public RPCFightAllianceDailyBoss.Response fightAllianceDailyBoss(RequestContext context, RPCFightAllianceDailyBoss.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user {} has no alliance!", user.getId());
        WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(request.soldiers);
        Long fighterId = request.fighterId;
        TroopService.instance.checkTroopSoldierCountLimit(user, soldiers, false, false);

        boolean gidAndCounLimit = ArmyService.instance.checkMineSoliders(user, GameUtility.convertIntListToMap(request.soldiers));
        Assertion.isTrue(gidAndCounLimit, RPCErrorType.ErrorTroopSoliderLimit, "fightAllianceDailyBoss : userArmy not enough soldier ");

        RPCFightAllianceDailyBoss.Response response = new RPCFightAllianceDailyBoss.Response();

        if (request.bigBossStatus != null && (request.bigBossStatus == 1 || request.bigBossStatus == 2)) {// 26级boss
            Assertion.isTrue(AllianceDailyBigBossService.instance.isOpenBigBoss(user.getAllianceId()), RPCErrorType.ErrorDataError, "user {} alli {} in big boss", user.getId(), user.getAllianceId());
            AllianceDailyBigBossService.instance.tryRefreshBigBossAlli(user.getAllianceId());
            UserAllianceDailyBoss userDailyBoss = AllianceDailyBossService.instance.getUserAllianceDailyBoss(user.getId());
            Assertion.isTrue(userDailyBoss.getFightCount() < GlobalConf.instance.getAllianceDailyBossAttackCount(), RPCErrorType.ErrorDataError, "fight count exceed limit! user=%d, fight count=%d",
                    user.getId(), userDailyBoss.getFightCount());

            AllianceDailyBigBossAlli bossAlli = AllianceDailyBigBossService.instance.findNearestBossAlli(user.getAllianceId());
            Assertion.isTrue(bossAlli.isFight(), RPCErrorType.ErrorDataError, "user {} alli {} must in fight", user.getId(), user.getAllianceId());

            AllianceDailyBigBossService.instance.fight(user, soldiers, fighterId, response);
        } else {// 1-25级boss
            Assertion.isFalse(AllianceDailyBigBossService.instance.isOpenBigBoss(user.getAllianceId()), RPCErrorType.ErrorDataError, "user {} alli {} in normal boss", user.getId(), user
                    .getAllianceId());
            UserAllianceDailyBoss userDailyBoss = AllianceDailyBossService.instance.getUserAllianceDailyBoss(user.getId());
            Assertion.isTrue(userDailyBoss.getFightCount() < GlobalConf.instance.getAllianceDailyBossAttackCount(), RPCErrorType.ErrorDataError,
                    "fight count exceed limit! user=%d, fight count=%d", user.getId(), userDailyBoss.getFightCount());
            AllianceDailyBossProgress progress = AllianceDailyBossService.instance.getAllianceDailyBossProgress(user.getAllianceId());
            Assertion.isTrue(progress.getCurrentIndex() == request.index.intValue() && progress.getCurrentKillCount() == request.killCount.intValue(),
                    RPCErrorType.ErrorAllianceDailyBossTarget, "index or killCount error!server index=%d, server kill count=%d", progress.getCurrentIndex(),
                    progress.getCurrentKillCount());


            AllianceBuildingInfo allianceCity = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), GlobalType.mapAllianceCity);
            Assertion.isTrue(allianceCity != null && allianceCity.getLevel() >= GlobalConf.instance.getDailyBossAllianceCityLevel(),
                    RPCErrorType.ErrorDataError, "no alliance city or city level limit!user=%d, allianceId=%d", user.getId(), user.getAllianceId());
            AllianceDailyBossService.instance.fight(user, soldiers, fighterId, progress, response);
        }

        BattlePassService.instance.asynRecord(user, BattlePassTaskType.AllianceBoss, 1);
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryAllianceDailyBossStatus.Response queryAllianceDailyBossStatus(RequestContext context, RPCQueryAllianceDailyBossStatus.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), "user has no alliance!");
        WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
        RPCQueryAllianceDailyBossStatus.Response response = new RPCQueryAllianceDailyBossStatus.Response();


        if (AllianceDailyBigBossService.instance.isOpenBigBoss(user.getAllianceId())) { // 26级boss
            AllianceDailyBigBossService.instance.tryRefreshBigBossAlli(user.getAllianceId());

            AllianceDailyBigBossConstantConf conf = ConfigManager.getInstance().getAllianceDailyBigBossConstantConf();
            response.bigBossGid = conf.getBossId();
            response.bigBossBuff = conf.getBossBuff();
            response.bigBossDamageRewards = Lists.newArrayList();
            response.bigBossDamageRewards.add(ConfigManager.getInstance().getAllianceDailyBigBossDamageConf().toView());
            response.bigBossRankRewards = Lists.newArrayList();
            for (AllianceDailyBigBossRankConf c : ConfigManager.getInstance().getAllianceDailyBigBossRankConfList()) {
                response.bigBossRankRewards.add(c.toView());
            }

            AllianceDailyBigBossAlli bossAlli = AllianceDailyBigBossService.instance.findNearestBossAlli(user.getAllianceId());
            Assertion.notNull(bossAlli, RPCErrorType.ErrorDataError, "user %d alli %d bigbossalli is null", user.getId(), user.getAllianceId());
            if (bossAlli.isWait()) {
                response.bigBossStatus = 1;
                response.bigBossTimeLeft = (int) ((bossAlli.getStartTime() - Time.nowLong()) / Time.Second);
            } else if (bossAlli.isFight()) {
                response.bigBossStatus = 2;
                response.bigBossTimeLeft = (int) ((bossAlli.getEndTime() - Time.nowLong()) / Time.Second);
            }
            response.bigBossFirstLook = bossAlli.getLooks().contains(user.getId()) ? 0 : 1;
            if (!bossAlli.getLooks().contains(user.getId())) {
                bossAlli.getLooks().add(user.getId());
                AllianceDailyBigBossService.instance.updateBossAlli(bossAlli);
            }
            WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(conf.getBossId());
            response.index = AllianceDailyBigBossService.instance.getMaxIndex() + 1;
            response.killCount = 0;
            response.maxHp = wConf.getHp();
            response.currentHp = wConf.getHp();
            response.memberRanks = Lists.newArrayList();
            List<Map> orderList = AllianceDailyBigBossService.instance.findBossUserList(bossAlli.getAllianceId(), bossAlli.getStartTime());
            int idx = 0;
            for (Map row : orderList) {
                long userId = ((Number) row.get("user_id")).longValue();
                long damage = ((Number) row.get("damage")).longValue();
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
                if (worldUser == null || worldUser.getAllianceId() != user.getAllianceId()) {
                    continue;
                }

                ViewUserSimple viewUser = new ViewUserSimple();
                viewUser.id = userId;
                viewUser.name = worldUser.getName();
                viewUser.iconBox = worldUser.getIconBox();
                viewUser.icon = worldUser.getSystemIcon();
                viewUser.customIcon = worldUser.getCustomIcon();
                viewUser.commnRankScore = damage;
                viewUser.commonRankIndex = idx;
                response.memberRanks.add(viewUser);
                idx++;
            }

        } else { // 1-25级boss
            AllianceDailyBossProgress progress = AllianceDailyBossService.instance.getAllianceDailyBossProgress(user.getAllianceId());
            response.bigBossStatus = 0;
            response.index = progress.getCurrentIndex();
            response.killCount = progress.getCurrentKillCount();
            AllianceDailyBossIndexConf conf = ConfigManager.getInstance().getAllianceDailyBossConfs().get(progress.getCurrentIndex() - 1);
            WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(conf.getBossId());
            response.maxHp = wConf.getHp();
            response.currentHp = Math.max(1, (long) (wConf.getHp() * progress.getHpPercent()));
            List<UserAllianceDailyBoss> userBossList = AllianceDailyBossService.instance.findAndSortUserAllianceDailyBossList(user.getAllianceId(), progress.getBattleUsers());
            response.memberRanks = Lists.newArrayList();
            for (int index = 0; index < userBossList.size(); index++) {
                UserAllianceDailyBoss userBoss = userBossList.get(index);
                ViewUserSimple viewUser = new ViewUserSimple();
                viewUser.id = userBoss.getUserId();
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userBoss.getUserId());
                viewUser.name = worldUser.getName();
                viewUser.iconBox = worldUser.getIconBox();
                viewUser.icon = worldUser.getSystemIcon();
                viewUser.customIcon = worldUser.getCustomIcon();
                viewUser.commnRankScore = (long) (userBoss.getDamagePercent() * wConf.getHp());
                viewUser.commonRankIndex = index;
                response.memberRanks.add(viewUser);
            }
            //这个相当于刷新一次当天玩家的攻击次数
            AllianceDailyBossService.instance.getUserAllianceDailyBoss(user.getId());
        }

        return response;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceDailyBossHistory.Response getAllianceDailyBossHistory(RequestContext context, RPCGetAllianceDailyBossHistory.Request request) {
        UserInfo user = context.getUser();
        List<UserAllianceDailyBossHistory> list = AllianceDailyBossService.instance.findHistoryList(user.getId());
        RPCGetAllianceDailyBossHistory.Response resp = new RPCGetAllianceDailyBossHistory.Response();
        for (UserAllianceDailyBossHistory l : list) {
            ViewAllianceDailyBossHistory view = new ViewAllianceDailyBossHistory();
            view.bossId = l.getBossId();
            view.bossIndex = l.getBossIndex();
            view.fightTime = l.getCreateTime() / Time.Second;
            view.damagePoint = l.getDamageHp();
            view.kill = l.isAttackerWin() ? 1 : 0;
            view.playBackId = l.getPlayBackId();
            resp.list.add(view);
        }
        return resp;
    }

}
