package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPetChange;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPetChangeName;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPetIncubate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPetSkillUpgrade;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPetUpgrade;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPetUseSkill;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.PetService;

@RPCAnnotation
public class PetHandler {

    @RPCMethodAnnotation
    public void petIncubate(RequestContext context, RPCPetIncubate.Request request) {
        UserInfo user = context.getUser();
        PetService.instance.incubatePet(user, request.warriorType);
    }

    @RPCMethodAnnotation
    public void petChange(RequestContext context, RPCPetChange.Request request) {
        UserInfo user = context.getUser();
        PetService.instance.changePet(user, request.type);
    }

    @RPCMethodAnnotation
    public void petChangeName(RequestContext context, RPCPetChangeName.Request request) {
        UserInfo user = context.getUser();
        PetService.instance.changePetName(user, request.name);
    }

    @RPCMethodAnnotation
    public void petSkillUpgrade(RequestContext context, RPCPetSkillUpgrade.Request request) {
        UserInfo user = context.getUser();
        PetService.instance.upgradePetSkill(user, request.skillId, request.ids,request.xpCardCount);
    }

    @RPCMethodAnnotation
    public void petUpgrade(RequestContext context, RPCPetUpgrade.Request request) {
        UserInfo user = context.getUser();
        PetService.instance.upgradePet(user, request.useMojo, request.resItems);
    }

    @RPCMethodAnnotation
    public void petUseSkill(RequestContext context, RPCPetUseSkill.Request request) {
        UserInfo user = context.getUser();
        PetService.instance.usePetSkill(user, request.skillId, request.slot);
    }
}
