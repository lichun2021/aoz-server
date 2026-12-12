package com.camelgames.doomsdayserver.threekingdom.callbacks;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKBreak;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKQueryInspire;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDbToolManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomInspire;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.ThreeKingdomInspireUser;

import java.util.ArrayList;
import java.util.Set;

public class TKBreakCallbackEvent extends TKCallbackEvent {
    
    public static Class<RPCTKBreak.Response> clazz = RPCTKBreak.Response.class;
    
    private RPCTKBreak.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKBreak.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKBreak-res:" + response);
        if (response.success) {
            RPCTKBreak.Request request = response.innerReq;
            long actId = request.actId;
            long userId = request.userId;
            ThreeKingdomInspireUser iu = ThreeKingdomService.instance.findInspireUser(userId, actId);
            iu.setDestroyCount(iu.getDestroyCount() - 1);
            ThreeKingdomService.instance.update(iu);
            response.destroyCount = iu.getDestroyCount();

            //ThreeKingdomService.instance.log(request.userId, OperateTkWarLogType.Break, 1);


            this.commitToSend(response);
            syncToMember();
        }
    }
    
    private void syncToMember() {
        UserInfo user = AccountService.instance.getUserInfo(response.userId);
        RPCTKQueryInspire.Response resp = new RPCTKQueryInspire.Response();
        RPCTKBreak.Request request = response.innerReq;
        long actId = request.actId;
        long allianceId = request.allianceId;
        long warId = request.warId;
        resp.alliances = ThreeKingdomService.instance.getTKInspireAlliByWarId(actId, warId, allianceId, true);
        ThreeKingdomInspire inspire = ThreeKingdomService.instance.findInspire(ThreeKingdomDbToolManager.instance.getWriteDbTool(), actId, allianceId);
        resp.canInspire = TKGVGConfManager.getInstance().canInspire(inspire.getInspireCount());
        if (resp.canInspire) {
            resp.cost = TKGVGConfManager.getInstance().getInspireCost(inspire.getInspireCount());
        }
        resp.logs = ThreeKingdomService.instance.findBreakLogs(actId, warId, allianceId);
        Set<Long> member = AllianceService.instance.getAllianceMemberIdList(user.getAllianceId());
        resp.success = true;
        resp.sid = 0;
        resp.users = new ArrayList<Long>(member);
        this.commitToSend(resp);
    }   

}
