package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseSkill;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.skills.SkillService;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWUseSkillCallbackEvent extends LWCallbackEvent {

    public static Class<RPCUseSkill.Response> clazz = RPCUseSkill.Response.class;

    private RPCUseSkill.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCUseSkill.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCUseSkill-res:" + response);
        if (this.response.success) {
            SkillService.instance.useSkill(this.response.userId, this.response.innerReq.gid);
            this.commitToSend(this.response.userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
