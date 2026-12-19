package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.gameplay13885.SuperHumanService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSuperHuman;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 SuperHuman RPC Handler (940001~940006).
 */
@RPCAnnotation
public class SuperHumanHandler {

    @RPCMethodAnnotation
    public RPCSuperHuman.SuperHumanChangeNameResponse superHumanChangeName(
            RequestContext context, RPCSuperHuman.SuperHumanChangeNameRequest req) {
        RPCSuperHuman.SuperHumanChangeNameResponse resp = new RPCSuperHuman.SuperHumanChangeNameResponse();
        resp.superHuman = SuperHumanService.instance.changeName(
                context.getUser(), req != null ? req.wty : null, req != null ? req.name : null);
        resp.ok = Boolean.TRUE;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSuperHuman.SuperHumanActiveResponse superHumanActive(
            RequestContext context, RPCSuperHuman.SuperHumanActiveRequest req) {
        RPCSuperHuman.SuperHumanActiveResponse resp = new RPCSuperHuman.SuperHumanActiveResponse();
        resp.superHuman = SuperHumanService.instance.active(
                context.getUser(), req != null ? req.wty : null);
        resp.ok = Boolean.TRUE;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSuperHuman.SuperHumanAddXpResponse superHumanAddXp(
            RequestContext context, RPCSuperHuman.SuperHumanAddXpRequest req) {
        RPCSuperHuman.SuperHumanAddXpResponse resp = new RPCSuperHuman.SuperHumanAddXpResponse();
        resp.superHuman = SuperHumanService.instance.addXp(
                context.getUser(), req != null ? req.wty : null,
                req != null ? req.count : null, req != null ? req.xp : null);
        resp.ok = Boolean.TRUE;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSuperHuman.SuperHumanAdvanceResponse superHumanAdvance(
            RequestContext context, RPCSuperHuman.SuperHumanAdvanceRequest req) {
        RPCSuperHuman.SuperHumanAdvanceResponse resp = new RPCSuperHuman.SuperHumanAdvanceResponse();
        resp.superHuman = SuperHumanService.instance.advance(
                context.getUser(), req != null ? req.wty : null);
        resp.ok = Boolean.TRUE;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSuperHuman.SuperHumanSkillUpgradeResponse superHumanSkillUpgrade(
            RequestContext context, RPCSuperHuman.SuperHumanSkillUpgradeRequest req) {
        RPCSuperHuman.SuperHumanSkillUpgradeResponse resp = new RPCSuperHuman.SuperHumanSkillUpgradeResponse();
        resp.superHuman = SuperHumanService.instance.skillUpgrade(
                context.getUser(), req != null ? req.wty : null, req != null ? req.skillGid : null);
        resp.ok = Boolean.TRUE;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSuperHuman.SuperHumanShareResponse superHumanShare(
            RequestContext context, RPCSuperHuman.SuperHumanShareRequest req) {
        RPCSuperHuman.SuperHumanShareResponse resp = new RPCSuperHuman.SuperHumanShareResponse();
        resp.superHuman = SuperHumanService.instance.share(
                context.getUser(), req != null ? req.wty : null, req != null ? req.channel : null);
        resp.ok = Boolean.TRUE;
        return resp;
    }
}
