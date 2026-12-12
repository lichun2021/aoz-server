package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerAssess;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPowerAssess;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.UserPowerAssessService;

@RPCAnnotation
public class PowerAssessHandler {
    
    @RPCMethodAnnotation
    public void powerAssessRecord(RequestContext context, RPCPowerAssess.Request request) {
        UserInfo user = context.getUser();
        UserPowerAssess upa = UserPowerAssessService.instance.getOrCreateUserPowerAssess(user.getId());
        UserPowerAssessService.instance.updateAssessPower(upa, request.assessedPower);
        UserPowerAssessService.instance.updatePartPower(upa, request.partPower);
        UserPowerAssessService.instance.updateBuildings(upa, request.buildingPower);
        UserPowerAssessService.instance.updateEquips(upa, request.equipPower);
        UserPowerAssessService.instance.updateTitans(upa, request.titanPower);
        UserPowerAssessService.instance.updateZombies(upa, request.zombiePower);
        UserPowerAssessService.instance.updateHeroes(upa, request.heroPower);
        //UserPowerAssessService.instance.updateFighters(upa, request.fighterPower);
        UserPowerAssessService.instance.update(upa);
    }
}
