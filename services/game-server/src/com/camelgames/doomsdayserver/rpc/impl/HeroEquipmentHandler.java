package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService;
import com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.EquipOpResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCHeroEquipment;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 Hero Exclusive Equipment & Mastery RPC Handler.
 * Official Action IDs:
 *   10080 (LevelUpHeroEquipment)
 *   10081 (LevelUpHeroEquipmentMastery)
 *   10082 (ResetHeroEquipment)
 *   10083 (ResetHeroEquipmentMastery)
 *
 * Auto-discovered by RequestProcessor scanning package com.camelgames.doomsdayserver.rpc.impl.
 */
@RPCAnnotation
public class HeroEquipmentHandler {

    @RPCMethodAnnotation
    public RPCHeroEquipment.LevelUpResponse levelUpHeroEquipment(
            RequestContext context, RPCHeroEquipment.LevelUpRequest request) {
        UserInfo user = context.getUser();
        HeroEquipmentService.instance.levelUpEquipment(user, request.heroGid, request.heroEquipmentGid);
        return new RPCHeroEquipment.LevelUpResponse();
    }

    @RPCMethodAnnotation
    public RPCHeroEquipment.LevelUpMasteryResponse levelUpHeroEquipmentMastery(
            RequestContext context, RPCHeroEquipment.LevelUpMasteryRequest request) {
        UserInfo user = context.getUser();
        HeroEquipmentService.instance.levelUpMastery(
                user, request.heroGid, request.heroEquipmentGid, request.heroEquipmentMasteryGid);
        return new RPCHeroEquipment.LevelUpMasteryResponse();
    }

    @RPCMethodAnnotation
    public RPCHeroEquipment.ResetResponse resetHeroEquipment(
            RequestContext context, RPCHeroEquipment.ResetRequest request) {
        UserInfo user = context.getUser();
        EquipOpResult res = HeroEquipmentService.instance.resetEquipment(
                user, request.heroGid, request.heroEquipmentGid);
        RPCHeroEquipment.ResetResponse resp = new RPCHeroEquipment.ResetResponse();
        resp.showRewards = res.refundRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCHeroEquipment.ResetMasteryResponse resetHeroEquipmentMastery(
            RequestContext context, RPCHeroEquipment.ResetMasteryRequest request) {
        UserInfo user = context.getUser();
        EquipOpResult res = HeroEquipmentService.instance.resetMastery(
                user, request.heroGid, request.heroEquipmentGid, request.heroEquipmentMasteryGid);
        RPCHeroEquipment.ResetMasteryResponse resp = new RPCHeroEquipment.ResetMasteryResponse();
        resp.showRewards = res.refundRewards;
        return resp;
    }
}
