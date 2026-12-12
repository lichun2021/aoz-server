package com.camelgames.doomsdayserver.threekingdom.callbacks;

import com.camelgames.doomsdayserver.GameEnums.OperateTkWarLogType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKQueryInspire;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDbToolManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomInspire;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.ThreeKingdomInspireUser;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.Set;

public class TKInspireCallbackEvent extends TKCallbackEvent {

    public static Class<RPCTKInspire.Response> clazz = RPCTKInspire.Response.class;
    
    private RPCTKInspire.Response response;

    
    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKInspire.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKInspire-res:" + response);
        if (response.success) {
            costHonor(this.response.userId, this.response.pay);

            RPCTKInspire.Request request = this.response.innerReq;
            long actId = request.actId;
            long userId = request.userId;
            long allianceId = request.allianceId;
            ThreeKingdomAct act = ThreeKingdomDataManager.instance.getActById(actId);
            ThreeKingdomInspireUser iu = ThreeKingdomService.instance.findInspireUser(userId, actId);
            if (iu == null) {
                iu = new ThreeKingdomInspireUser();
                iu.setActId(actId);
                iu.setUserId(userId);
                iu.setAllianceId(allianceId);
                iu.setCount(1);
                iu.setTotal(this.response.pay);
                iu.setLastTime(Time.nowLong());
                ThreeKingdomService.instance.create(iu);
            } else {
                long now = Time.nowLong();
                if (act.needRefreshInspire(iu.getLastTime())) {
                    iu.setCount(1);
                    iu.setDestroyCount(0);
                } else {
                    iu.setCount(iu.getCount() + 1);
                    if (iu.getCount() % GlobalConf.instance.getTKGVGInspireCount() == 0) {
                        iu.setDestroyCount(iu.getDestroyCount() + 1);
                    }
                }
                iu.setTotal(iu.getTotal() + this.response.pay);
                iu.setLastTime(now);
                ThreeKingdomService.instance.update(iu);
            }
            response.count = iu.getCount();
            response.destroyCount = iu.getDestroyCount();

            ThreeKingdomService.instance.logInspire(actId, response.userId, response.inspireIndex);

            ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.InspireScore, response.honor);
            ThreeKingdomService.instance.log(response.userId, OperateTkWarLogType.Score, response.honor);
            ThreeKingdomService.instance.log(this.response.userId, OperateTkWarLogType.Inspire, response.pay );
            ThreeKingdomService.instance.log(this.response.userId, OperateTkWarLogType.InspireNum, 1 );
            this.commitToSend(response);
            syncToMember();
        }
    }
    
    private void costHonor(long userId, int cost) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RewardService.getInstance().pay(user, GlobalType.tkWarShopCoin.id(), cost);
    }
    
    private void syncToMember() {
        UserInfo user = AccountService.instance.getUserInfo(response.userId);
        RPCTKQueryInspire.Response resp = new RPCTKQueryInspire.Response();
        RPCTKInspire.Request request = response.innerReq;
        long actId = request.actId;
        long allianceId = request.allianceId;
        long warId = request.warId;
        resp.alliances = ThreeKingdomService.instance.getTKInspireAlliByWarId(actId, warId, allianceId,true);
        ThreeKingdomInspire inspire = ThreeKingdomService.instance.findInspire(ThreeKingdomDbToolManager.instance.getWriteDbTool(), actId, allianceId);
        resp.canInspire = TKGVGConfManager.getInstance().canInspire(inspire.getInspireCount());
        if (resp.canInspire) {
            resp.cost = TKGVGConfManager.getInstance().getInspireCost(inspire.getInspireCount());
        }
        resp.logs = ThreeKingdomService.instance.findBreakLogs(actId, warId, allianceId);
        Set<Long> member = AllianceService.instance.getAllianceMemberIdList(user.getAllianceId());
        member.remove(request.userId);
        resp.success = true;
        resp.sid = 0;
        resp.users = new ArrayList<Long>(member);
        this.commitToSend(resp);
    }   

}
