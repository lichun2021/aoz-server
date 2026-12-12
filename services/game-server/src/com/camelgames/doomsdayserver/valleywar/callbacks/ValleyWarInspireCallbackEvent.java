package com.camelgames.doomsdayserver.valleywar.callbacks;

import com.camelgames.doomsdayserver.GameEnums.OperateValleyWarLogType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.valleywar.GVGConfManager;
import com.camelgames.doomsdayserver.configs.valleywar.GvgInspireConf;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarQueryInspire;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarInspireUser;
import com.camelgames.doomsdayserver.valleywar.view.ViewInspireEffect;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ValleyWarInspireCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCValleyWarInspire.Response> clazz = RPCValleyWarInspire.Response.class;
    
    private RPCValleyWarInspire.Response response;
    
    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarInspire.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarInspire-res:" + response);
        if (response.success) {
            costHonor(this.response.userId, this.response.pay);
        }
        RPCValleyWarInspire.Request request = response.innerReq;
        long actId = request.actId;
        long userId = request.userId;
        long allianceId = request.allianceId;
        ValleyWarInspireUser vu = ValleyWarService.instance.findValleyWarInspireUser(userId, actId);
        if (vu == null) {
            vu = new ValleyWarInspireUser();
            vu.setActId(actId);
            vu.setUserId(userId);
            vu.setAllianceId(allianceId);
            vu.setCount(1);
            vu.setTotal(this.response.pay);
            ValleyWarService.instance.createLocalDBEntry(vu);
        } else {
            vu.setCount(vu.getCount() + 1);
            vu.setTotal(vu.getTotal() + this.response.pay);
            ValleyWarService.instance.updateLocalDBEntry(vu);
        }
        
        ValleyWarService.instance.log(response.userId, OperateValleyWarLogType.InspireScore, response.honor);
        ValleyWarService.instance.log(response.userId, OperateValleyWarLogType.Score, response.honor);
        this.commitToSend(response);
        syncToMember();
    }
    
    private void syncToMember() {
        UserInfo user = AccountService.instance.getUserInfo(response.userId);
        RPCValleyWarQueryInspire.Response resp = new RPCValleyWarQueryInspire.Response();
        Map<Integer, GvgInspireConf> map = ConfigManager.getInstance().getGvgInspireConfMap();
        List<Integer> progress = response.progress;
        int count = response.count;
        List<ViewInspireEffect> effect = Lists.newArrayList();
        for (int i = 0; i < progress.size(); i++) {
            GvgInspireConf conf = map.get(i + 1);
            int level = progress.get(i);
            if (level > 0) {
                ViewInspireEffect view = new ViewInspireEffect();
                view.value = conf.getLvValue() * level;
                view.level = level;
                view.msg = conf.getText();
                effect.add(view);
            }
        }
        resp.effect = effect;
        resp.canInspire = GVGConfManager.getInstance().canInspire(count);
        resp.count = count;
        if (resp.canInspire) {
            resp.cost = GVGConfManager.getInstance().getInspireCost(count);
        }
        Set<Long> member = AllianceService.instance.getAllianceMemberIdList(user.getAllianceId());
        resp.success = true;
        resp.sid = 0;
        resp.users = new ArrayList<Long>(member);
        this.commitToSend(resp);
    }   
    
    private void costHonor(long userId, int cost) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RewardService.getInstance().pay(user, GlobalType.ValleyWarShopCoin.id(), cost);
        ValleyWarService.instance.log(userId, OperateValleyWarLogType.Inspire, cost);
    }
    
    

}
