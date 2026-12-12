package com.camelgames.doomsdayserver.survivalwar.callback;

import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

import com.camelgames.doomsdayserver.GameEnums.SurvivalWarBuyLog;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSpy;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;

public class SWSpyCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWSpy.Response> clazz = RPCSWSpy.Response.class;

    private RPCSWSpy.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWSpy.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSurvivalWarSpy-res:" + response);
        if (response.success) {
            costItem(this.response.userId);
        }
        response.nodeId = response.innerReq.nodeId;
        this.commitToSend(response);
        
        UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
        AllianceChat chatMsg = ChatService.instance.addSurvivalWarSpy(user, String.valueOf(response.innerReq.warId) ,String.valueOf(response.innerReq.nodeId) );
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);

        Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.alliId);
        member.remove(response.userId);
        RPCSWSpy.Response res = new RPCSWSpy.Response();
        res.users = new ArrayList<Long>(member);
        res.success = true;
        res.sid = 0;
        res.nodeId = response.innerReq.nodeId;
        res.node = response.node;
        this.commitToSend(res);
    }

    private void costItem(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        SurvivalAct act = SurvivalWarDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        SurvivalWarConstantConf conf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        if (conf == null) {
            return;
        }
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), conf.getInvestigatePrice());
        SurvivalWarService.instance.log(SurvivalWarLog.spy, user.getId(), 0, 0, 1, SurvivalWarBuyLog.costMojo, conf.getInvestigatePrice());
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
