package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService;
import com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.EquipOpResult;
import com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.SkillOpResult;
import com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.SkinOpResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p1.RPCWarplaneWingman;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter.RPCFighterSkinLevelUp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter.RPCFighterSkinWear;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Warplane Extended RPC Handler (Skin 62010-62011 & Equipment/EquipSkill 62012-62013).
 *
 * IMPORTANT STARTUP-SAFETY NOTE (RequestProcessor.addRPCMethodFromHandler):
 *   - FighterHandler ALREADY registers @RPCMethodAnnotation for 62010 (fighterSkinLevelUp) & 62011 (fighterSkinWear).
 *   - Batch3P1Handler ALREADY registers @RPCMethodAnnotation for 62012 (fighterEquipUpgrade) & 62013 (fighterEquipSkillUpgrade).
 *   - RequestProcessor throws "rpcAction duplicated" on startup if two @RPCAnnotation classes register the same RPCAction.
 *
 * Therefore this class intentionally omits @RPCAnnotation out-of-the-box so compiling it never breaks startup:
 *   - Recommended Integration (Route 1): Keep the existing @RPCMethodAnnotation entry points in FighterHandler (62010/62011)
 *     and Batch3P1Handler (62012/62013) and delegate their method bodies to WarplaneExtHandler.instance.xxx(context, request).
 *   - Alternative Integration (Route 2): Remove 62010/62011 from FighterHandler and 62012/62013 from Batch3P1Handler,
 *     then add @RPCAnnotation on this class and @RPCMethodAnnotation on the 4 methods below.
 */
public class WarplaneExtHandler {

    public static final WarplaneExtHandler instance = new WarplaneExtHandler();

    // ==================== 62010: FighterSkinLevelUp ====================

    public void fighterSkinLevelUp(RequestContext context, RPCFighterSkinLevelUp.Request request) {
        UserInfo user = context.getUser();
        long fighterId = (request != null && request.fighterId != null) ? request.fighterId.longValue() : 0L;
        int skinGid = (request != null && request.skinGid != null) ? request.skinGid.intValue() : 0;
        SkinOpResult res = WarplaneExtService.instance.skinLevelUp(user, fighterId, skinGid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
    }

    public RPCWarplaneExt.SkinLevelUpResp handleSkinLevelUp(RequestContext context, RPCWarplaneExt.SkinLevelUpReq request) {
        UserInfo user = context.getUser();
        long fighterId = (request != null && request.fighterId != null) ? request.fighterId.longValue() : 0L;
        int skinGid = (request != null && request.skinGid != null) ? request.skinGid.intValue() : 0;
        SkinOpResult res = WarplaneExtService.instance.skinLevelUp(user, fighterId, skinGid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCWarplaneExt.SkinLevelUpResp resp = new RPCWarplaneExt.SkinLevelUpResp();
        resp.fighterId = Long.valueOf(res.fighterId);
        resp.skinGid = Integer.valueOf(res.skinGid);
        resp.starLevel = Integer.valueOf(res.starLevel);
        resp.skinShow = Integer.valueOf(res.skinShow);
        resp.power = Integer.valueOf(res.power);
        return resp;
    }

    // ==================== 62011: FighterSkinWear ====================

    public void fighterSkinWear(RequestContext context, RPCFighterSkinWear.Request request) {
        UserInfo user = context.getUser();
        long fighterId = (request != null && request.fighterId != null) ? request.fighterId.longValue() : 0L;
        int skinGid = (request != null && request.skinGid != null) ? request.skinGid.intValue() : 0;
        SkinOpResult res = WarplaneExtService.instance.skinWear(user, fighterId, skinGid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
    }

    public RPCWarplaneExt.SkinWearResp handleSkinWear(RequestContext context, RPCWarplaneExt.SkinWearReq request) {
        UserInfo user = context.getUser();
        long fighterId = (request != null && request.fighterId != null) ? request.fighterId.longValue() : 0L;
        int skinGid = (request != null && request.skinGid != null) ? request.skinGid.intValue() : 0;
        SkinOpResult res = WarplaneExtService.instance.skinWear(user, fighterId, skinGid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCWarplaneExt.SkinWearResp resp = new RPCWarplaneExt.SkinWearResp();
        resp.fighterId = Long.valueOf(res.fighterId);
        resp.skinGid = Integer.valueOf(res.skinGid);
        resp.starLevel = Integer.valueOf(res.starLevel);
        return resp;
    }

    // ==================== 62012: FighterEquipUpgrade ====================

    public RPCWarplaneWingman.EquipUpgradeResponse fighterEquipUpgrade(
            RequestContext context, RPCWarplaneWingman.EquipUpgradeRequest request) {
        UserInfo user = context.getUser();
        long equipId = (request != null && request.equipId != null) ? request.equipId.longValue() : 0L;
        EquipOpResult res = WarplaneExtService.instance.upgradeEquip(user, equipId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCWarplaneWingman.EquipUpgradeResponse resp = new RPCWarplaneWingman.EquipUpgradeResponse();
        resp.equipId = Integer.valueOf((int) res.id);
        resp.level = Integer.valueOf(res.level);
        resp.power = Integer.valueOf(res.totalPower);
        return resp;
    }

    public RPCWarplaneExt.EquipUpgradeResp handleEquipUpgrade(RequestContext context, RPCWarplaneExt.EquipUpgradeReq request) {
        UserInfo user = context.getUser();
        long equipId = (request != null && request.equipId != null) ? request.equipId.longValue() : 0L;
        EquipOpResult res = WarplaneExtService.instance.upgradeEquip(user, equipId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCWarplaneExt.EquipUpgradeResp resp = new RPCWarplaneExt.EquipUpgradeResp();
        resp.equipId = Long.valueOf(res.id);
        resp.fighterId = Long.valueOf(res.fighterId);
        resp.equipGid = Integer.valueOf(res.equipGid);
        resp.level = Integer.valueOf(res.level);
        resp.power = Integer.valueOf(res.power);
        resp.unlockedSkills = res.newlyUnlockedSkills;
        return resp;
    }

    // ==================== 62013: FighterEquipSkillUpgrade ====================

    public RPCWarplaneWingman.SkillUpgradeResponse fighterEquipSkillUpgrade(
            RequestContext context, RPCWarplaneWingman.SkillUpgradeRequest request) {
        UserInfo user = context.getUser();
        int skillGid = (request != null && request.skillGid != null) ? request.skillGid.intValue() : 0;
        SkillOpResult res = WarplaneExtService.instance.upgradeEquipSkill(user, skillGid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCWarplaneWingman.SkillUpgradeResponse resp = new RPCWarplaneWingman.SkillUpgradeResponse();
        resp.skillGid = Integer.valueOf(res.skillGid);
        resp.level = Integer.valueOf(res.level);
        resp.power = Integer.valueOf(res.totalPower);
        return resp;
    }

    public RPCWarplaneExt.EquipSkillUpgradeResp handleEquipSkillUpgrade(
            RequestContext context, RPCWarplaneExt.EquipSkillUpgradeReq request) {
        UserInfo user = context.getUser();
        int skillGid = (request != null && request.skillGid != null) ? request.skillGid.intValue() : 0;
        SkillOpResult res = WarplaneExtService.instance.upgradeEquipSkill(user, skillGid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCWarplaneExt.EquipSkillUpgradeResp resp = new RPCWarplaneExt.EquipSkillUpgradeResp();
        resp.skillGid = Integer.valueOf(res.skillGid);
        resp.level = Integer.valueOf(res.level);
        resp.power = Integer.valueOf(res.power);
        return resp;
    }
}
