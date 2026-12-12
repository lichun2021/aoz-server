package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.GameEnums.SurvivalWarBuyLog;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarInspireConf;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryInspire;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.gamedb.SurvivalWarUserInspire;
import com.camelgames.doomsdayserver.valleywar.view.ViewInspireEffect;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SWInspireCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWInspire.Response> clazz = RPCSWInspire.Response.class;

    private RPCSWInspire.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWInspire.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSurvivalWarInspire-res:" + response);
        long userId = this.response.userId;
        int cost = this.response.pay;
        Long activityId = response.innerReq.actId;
        Long allianceId = response.innerReq.allianceId;
        Long warId = response.innerReq.warId;
        if (response.success) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            RewardService.getInstance().pay(user, GlobalType.survivalCoupons.id(), cost);
            SurvivalWar war = SurvivalWarDataManager.instance.findWar(warId);
            if (war != null) {
                SurvivalWarUserInspire userInspire = SurvivalWarService.instance.getOrCreateUserInspire(userId, warId, activityId, war.getRound(), allianceId);
                userInspire.addCount(1);
                userInspire.addCost(cost);
                SurvivalWarService.instance.update(userInspire);
                SurvivalWarService.instance.log(SurvivalWarLog.inspire, user.getId(), 0, 0, 1, SurvivalWarBuyLog.costCoin, cost);
                AllianceChat chatMsg = ChatService.instance.addSurvivalWarInspire(user, String.valueOf(cost), String.valueOf(response.honor));
                ChatService.instance.pushAllianceChatToAlliance(chatMsg);
            }
            // ValleyWarService.instance.log(userId, OperateValleyWarLogType.InspireScore, response.honor);
            // ValleyWarService.instance.log(userId, OperateValleyWarLogType.Score, response.honor);
            this.commitToSend(response);
            syncToMember();
        }
    }

    private void syncToMember() {
        UserInfo user = AccountService.instance.getUserInfo(response.userId);
        RPCSWQueryInspire.Response resp = new RPCSWQueryInspire.Response();
        Map<Integer, SurvivalWarInspireConf> inspireConfMap = ConfigManager.getInstance().getSurvivalWarInspireConfMap();
        int count = response.count;
        List<ViewInspireEffect> effect = Lists.newArrayList();
        for (SurvivalWarInspireConf inspireConf : inspireConfMap.values()) {
            ViewInspireEffect view = new ViewInspireEffect();
            view.value = inspireConf.getLvValue() * count;
            view.level = count;
            view.msg = inspireConf.getText();
            effect.add(view);
        }
        resp.effect = effect;
        resp.canInspire = SurvivalWarConfManager.getInstance().canInspire(count);
        resp.count = count;
        if (resp.canInspire) {
            resp.cost = SurvivalWarConfManager.getInstance().getInspireCost(count);
        }
        resp.userInspireLog = response.userInspireLog;
        Set<Long> member = AllianceService.instance.getAllianceMemberIdList(user.getAllianceId());
        resp.success = true;
        resp.sid = 0;
        resp.users = new ArrayList<Long>(member);
        resp.addTroopLimit = response.addTroopLimit;
        this.commitToSend(resp);
    }

}
