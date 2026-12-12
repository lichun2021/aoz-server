package com.camelgames.doomsdayserver.survivalwar.callback;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarStatus;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWEnd;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSync;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDbToolManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class SWSyncCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWSync.Response> clazz = RPCSWSync.Response.class;

    private RPCSWSync.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWSync.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSurvivalWarSync-res:" + response);
        if (this.response.success) {
            SurvivalWar war = SurvivalWarDataManager.instance.findWar(this.response.warId);
            List<Long> survialWarUsers = Lists.newArrayList();
            survialWarUsers = AccountExtService.instance.querySurvivalWarUserList(war.getId());
            for (long userId : survialWarUsers) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                AccountExtService.instance.updateSurvivalWar(userId, 0, 0);
                CommonResponse.updateUserSimpleView(userId);
                CommonResponse.getUpdate(userId).setPosition(MapNode.idToX(user.getCityNodeId()), MapNode.idToY(user.getCityNodeId()));
            }
            SurvivalWarService.instance.syncAct();
            List<SurvivalWarFlagUser> pushUserList = SurvivalWarDbToolManager.instance.findFlagUserList(this.response.warId);
            pushGameOverMsg(war, pushUserList);
        }
    }

    private void pushGameOverMsg(SurvivalWar war, List<SurvivalWarFlagUser> survialWarUsers) {
        Map<Long, Long> alliScoreMap = Maps.newHashMap();
        for (int idx = 0; idx < this.response.alliScores.size(); idx += 2) {
            alliScoreMap.put(this.response.alliScores.get(idx), this.response.alliScores.get(idx + 1));
        }
        
        Map<Long, Long> alliBeforeScoreMap = Maps.newHashMap();
        for (int idx = 0; idx < this.response.alliBeforeScores.size(); idx += 2) {
        	alliBeforeScoreMap.put(this.response.alliScores.get(idx), this.response.alliBeforeScores.get(idx + 1));
        }
        
        Map<Long, Long> userScoreMap = Maps.newHashMap();
        Map<Long, Long> userScoreBeforeMap = Maps.newHashMap();
        for (int idx = 0; idx < this.response.userScores.size(); idx += 3) {
        	userScoreBeforeMap.put(this.response.userScores.get(idx), this.response.userScores.get(idx + 1));
            userScoreMap.put(this.response.userScores.get(idx), this.response.userScores.get(idx + 2));
        }
        for (SurvivalWarFlagUser survivalWarFlagUser : survialWarUsers) {
        	long userId = survivalWarFlagUser.getUserId();
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);

            RPCSWEnd.Response end = new RPCSWEnd.Response();
            end.success = true;
            end.sid = 0;
            end.alliScore = alliScoreMap.containsKey(user.getAllianceId()) ? alliScoreMap.get(user.getAllianceId()) : 0l;
            end.alliBeforeScore = alliBeforeScoreMap.containsKey(user.getAllianceId()) ? alliBeforeScoreMap.get(user.getAllianceId()) : 0l;
            end.userScore = userScoreMap.containsKey(userId) ? userScoreMap.get(userId) : 0l;
            end.userBeforeScore = userScoreBeforeMap.containsKey(userId) ? userScoreBeforeMap.get(userId) : 0l;
            end.alliRank = this.response.alliOrders.indexOf(user.getAllianceId()) + 1;
            end.userRank = this.response.userOrders.indexOf(userId) + 1;
            end.isLadderProtected = this.response.ladderProAlliances.contains(user.getAllianceId());
            WorldMessageManager.instance.send(userId, end);
            LoggerService.debug("sw pushGameOverMsg warStatus:{} survialWarUser:{}",war.getWarStatus().id(),userId);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.warId == null ? "" : this.response.warId);
    }

}
