package com.camelgames.doomsdayserver.valleywar.callbacks;

import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

import com.camelgames.doomsdayserver.GameEnums.OperateValleyWarLogType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSpy;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;

public class ValleyWarSpyCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCValleyWarSpy.Response> clazz = RPCValleyWarSpy.Response.class;

    private RPCValleyWarSpy.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarSpy.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarSpy-res:" + response);
        if (response.success) {
            costItem(this.response.userId);
        }
        response.nodeId = response.innerReq.nodeId;
        this.commitToSend(response);

        Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.viewAlli.id);
        member.remove(response.userId);
        RPCValleyWarSpy.Response res = new RPCValleyWarSpy.Response();
        res.view = response.view;
        res.users = new ArrayList<Long>(member);
        res.success = true;
        res.sid = 0;
        res.nodeId = response.innerReq.nodeId;
        this.commitToSend(res);
        
        ValleyWarService.instance.log(response.userId, OperateValleyWarLogType.SpyScore, response.addScore);
        ValleyWarService.instance.log(response.userId, OperateValleyWarLogType.Score, response.addScore);
    }

    private void costItem(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        if (conf == null) { 
            return;
        }
        RewardService.getInstance().pay(user, GlobalType.ValleyWarShopCoin.id(), conf.getSpyNeed());
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
