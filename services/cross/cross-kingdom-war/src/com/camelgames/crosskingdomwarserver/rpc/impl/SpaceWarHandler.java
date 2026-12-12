package com.camelgames.crosskingdomwarserver.rpc.impl;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.crosskingdomwarserver.rpc.RPCAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RPCMethodAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.crosskingdomwarserver.spacewar.RevengeWarService;
import com.camelgames.crosskingdomwarserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarRevengeEnemy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarUpdateAlliUserData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarUpdateEnemy;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTimeManager;
import com.camelgames.doomsdayserver.spacewar.bean.RevengeWar;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceAlliance;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerCycleGroup;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceUser;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class SpaceWarHandler {

    @RPCMethodAnnotation(auth = false)
    public void updateSpaceAlliUserData(RequestContext context, RPCSTWarUpdateAlliUserData.Request request) {
        if (request.viewAlli != null) {
            SpaceAlliance alli = SpaceWarService.instance.findSpaceAlliance(request.viewAlli.id);
            if (alli == null) {
                alli = new SpaceAlliance();
                alli.fillData(request.viewAlli);
                SpaceWarService.instance.createSpaceAlli(alli);
            } else {
                alli.fillData(request.viewAlli);
                SpaceWarService.instance.updateSpaceAlli(alli);
            }
        }
        if (request.viewUser != null) {
            SpaceUser user = SpaceWarService.instance.findSpaceUser(request.viewUser.id);
            if (user == null) {
                user = new SpaceUser();
                user.fillData(request.viewUser);
                SpaceWarService.instance.createSpaceUser(user);
            } else {
                user.fillData(request.viewUser);
                SpaceWarService.instance.updateSpaceUser(user);
            }
        }
    }

    @RPCMethodAnnotation(auth = false)
    public void updateEnemy(RequestContext context, RPCSTWarUpdateEnemy.Request request) {
        int lose = request.loseServerId;
        int win = request.winServerId;

        RevengeWarService.instance.createEnemy(lose, win);
        RevengeWarService.instance.removeEnemy(win, lose);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSTWarRevengeEnemy.Response stWarRevengeEnemy(RequestContext context, RPCSTWarRevengeEnemy.Request request) {
        long userId = request.userId;
        Assertion.isTrue(request.lastKing, RPCErrorType.ErrorDataError, "user %d not the last king", userId);
        Assertion.isTrue(request.revengeStatus, RPCErrorType.ErrorRevenge3, "user %d realm %d not in revenge stage", userId, request.fromServerId);
        int attackServerId = request.fromServerId;
        int defendServerId = request.revengeServerId;

        long now = Time.nowLong();
        long loopWarTime = SpaceWarTimeManager.getCurrentLoopStartTime(now) + SpaceWarTimeManager.getLoopInterval();
        SpaceServerCycleGroup cycleGroup = SpaceWarService.instance.findCycleGroup(attackServerId);
        Assertion.notNull(cycleGroup, RPCErrorType.ErrorDataError, "user %d data error", userId);
        long cycleTime = Time.startOfDay(cycleGroup.getStartTime() * Time.Second) / Time.Second * Time.Second;
        int weekIdx = 0;
        long initLoopTime = SpaceWarTimeManager.getInitLoopStartTime();
        for (long time = initLoopTime; time <= cycleTime + SpaceWarTimeManager.getLoopInterval() * 20; time += SpaceWarTimeManager.getLoopInterval()) {
            List<Long> list = Lists.newArrayList();
            for (int i = 0; i < GlobalConf.instance.getStWarIntervalWeek(); i++) {
                list.add(time + Time.Week * (i));
            }
            if (list.contains(cycleTime)) {
                weekIdx = list.indexOf(cycleTime);
                break;
            }
        }
        loopWarTime = SpaceWarTimeManager.getCurrentLoopStartTime(now) + Time.Day * (GlobalConf.instance.getStWarPrepareStartTime() + 1) + (weekIdx % 2) * Time.Week;
        if (loopWarTime < now) {
            loopWarTime += SpaceWarTimeManager.getLoopInterval();
        }
        Assertion.isFalse(RevengeWarService.instance.hasRevegendWar(attackServerId, loopWarTime), RPCErrorType.ErrorRevenge1, "user %d atk %d def %d time %d error 1", userId, attackServerId,
                defendServerId, loopWarTime);
        Assertion.isFalse(RevengeWarService.instance.hasRevegendWar(defendServerId, loopWarTime), RPCErrorType.ErrorRevenge2, "user %d atk %d def %d time %d error 2", userId, attackServerId,
                defendServerId, loopWarTime);

        RevengeWar war = RevengeWarService.instance.findRevengeWar(attackServerId, defendServerId, loopWarTime);
        if (war == null) {
            war = new RevengeWar();
            war.setUserId(userId);
            war.setAttackServer(attackServerId);
            war.setDefendServer(defendServerId);
            war.setStartTime(loopWarTime);
            RevengeWarService.instance.createRevengeWar(war);
        }

        RevengeWarService.instance.removeEnemy(attackServerId, defendServerId);
        RevengeWarService.instance.removeEnemy(defendServerId, attackServerId);

        RPCSTWarRevengeEnemy.Response resp = new RPCSTWarRevengeEnemy.Response();
        resp.innerReq = request;
        return resp;
    }

}
