package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBackHomeAlliBattle;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.RewardService;

public class BackHomeAlliBattleCallback extends AlliBattleCallbackDefaultImpl {

    public static Class<RPCBackHomeAlliBattle.Response> clazz = RPCBackHomeAlliBattle.Response.class;

    private RPCBackHomeAlliBattle.Response resp;

    @Override
    public void init(ResponseMessage message) {
        super.init(message);
        resp = (RPCBackHomeAlliBattle.Response) message;
    }

    @Override
    public void exec() {
        super.exec();
        if (this.resp.success && this.resp.backHomeMojo != null && this.resp.backHomeMojo > 0) { // 扣除钻石
            UserInfo user = AccountService.instance.getUserInfo(this.resp.innerReq.userId);
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), this.resp.backHomeMojo);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.message.userId;
    }
}
