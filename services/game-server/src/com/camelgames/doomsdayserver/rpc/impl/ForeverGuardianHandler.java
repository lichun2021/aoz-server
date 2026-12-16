package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService;
import com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.CityBuffLevelUpResult;
import com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.CitySkillClaimResult;
import com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.CitySkillQueryResult;
import com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.CitySkillUseResult;
import com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.PotentialLevelUpResult;
import com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.ShareGuardResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 Phase 2 Worker 3 RPC Handler:
 *   - ForeverGuardian / CityGuard:  60030-60034
 *   - ForeverCastle / ForeverSkins: 60040-60042
 *   - ForeverCitySkill:             971235-971237
 *   - ZombiePet Potential Awakening: 870020
 *
 * Auto-discovered by RequestProcessor (handlerPackages = com.camelgames.doomsdayserver.rpc.impl).
 */
@RPCAnnotation
public class ForeverGuardianHandler {

    // ==================== ForeverGuardian / CityGuard (60030-60034) ====================

    @RPCMethodAnnotation
    public RPCForeverGuardian.LevelUpCityGuardResponse levelUpCityGuard(
            RequestContext context, RPCForeverGuardian.LevelUpCityGuardRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.cityGuardGid != null) ? request.cityGuardGid.intValue() : 0;
        RPCForeverGuardian.LevelUpCityGuardResponse resp = new RPCForeverGuardian.LevelUpCityGuardResponse();
        resp.guard = ForeverGuardianService.instance.levelUpCityGuard(user, gid);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCForeverGuardian.ShadeCityGuardResponse shadeCityGuard(
            RequestContext context, RPCForeverGuardian.ShadeCityGuardRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.cityGuardGid != null) ? request.cityGuardGid.intValue() : 0;
        int colorType = (request != null && request.colorType != null) ? request.colorType.intValue() : 0;
        RPCForeverGuardian.ShadeCityGuardResponse resp = new RPCForeverGuardian.ShadeCityGuardResponse();
        resp.guard = ForeverGuardianService.instance.shadeCityGuard(user, gid, colorType);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCForeverGuardian.WearCityGuardResponse wearCityGuard(
            RequestContext context, RPCForeverGuardian.WearCityGuardRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.cityGuardGid != null) ? request.cityGuardGid.intValue() : 0;
        boolean wear = (request != null && request.wear != null) ? request.wear.booleanValue() : true;
        RPCForeverGuardian.WearCityGuardResponse resp = new RPCForeverGuardian.WearCityGuardResponse();
        resp.guard = ForeverGuardianService.instance.wearCityGuard(user, gid, wear);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCForeverGuardian.RecordCityGuardGuideResponse recordCityGuardGuide(
            RequestContext context, RPCForeverGuardian.RecordCityGuardGuideRequest request) {
        UserInfo user = context.getUser();
        RPCForeverGuardian.RecordCityGuardGuideResponse resp = new RPCForeverGuardian.RecordCityGuardGuideResponse();
        resp.hasGuide = Boolean.valueOf(ForeverGuardianService.instance.recordCityGuardGuide(user));
        return resp;
    }

    @RPCMethodAnnotation
    public RPCForeverGuardian.ShareCityGuardResponse shareCityGuard(
            RequestContext context, RPCForeverGuardian.ShareCityGuardRequest request) {
        UserInfo user = context.getUser();
        boolean world = (request != null && request.world != null) ? request.world.booleanValue() : true;
        int gid = (request != null && request.cityGuardGid != null) ? request.cityGuardGid.intValue() : 0;
        int colorType = (request != null && request.colorType != null) ? request.colorType.intValue() : -1;
        ShareGuardResult res = ForeverGuardianService.instance.shareCityGuard(user, world, gid, colorType);
        RPCForeverGuardian.ShareCityGuardResponse resp = new RPCForeverGuardian.ShareCityGuardResponse();
        resp.gid = Integer.valueOf(res.gid);
        resp.colorType = Integer.valueOf(res.colorType);
        resp.level = Integer.valueOf(res.level);
        resp.power = Integer.valueOf(res.power);
        return resp;
    }

    // ==================== ForeverCastle / ForeverSkins (60040-60042) ====================

    @RPCMethodAnnotation
    public RPCForeverGuardian.CityBuffLevelUpResponse cityBuffLevelUp(
            RequestContext context, RPCForeverGuardian.CityBuffLevelUpRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        CityBuffLevelUpResult res = ForeverGuardianService.instance.cityBuffLevelUp(user, gid);
        RPCForeverGuardian.CityBuffLevelUpResponse resp = new RPCForeverGuardian.CityBuffLevelUpResponse();
        resp.gid = Integer.valueOf(res.gid);
        resp.level = Integer.valueOf(res.level);
        resp.rewards = res.rewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCForeverGuardian.ShareCitySkinResponse shareCitySkin(
            RequestContext context, RPCForeverGuardian.ShareCitySkinRequest request) {
        UserInfo user = context.getUser();
        boolean world = (request != null && request.world != null) ? request.world.booleanValue() : true;
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        int lv = ForeverGuardianService.instance.shareCitySkin(user, world, gid);
        RPCForeverGuardian.ShareCitySkinResponse resp = new RPCForeverGuardian.ShareCitySkinResponse();
        resp.gid = Integer.valueOf(gid);
        resp.level = Integer.valueOf(lv);
        resp.skinLevel = Integer.valueOf(lv);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCForeverGuardian.CitySkinSwitchResponse citySkinSwitch(
            RequestContext context, RPCForeverGuardian.CitySkinSwitchRequest request) {
        UserInfo user = context.getUser();
        boolean permanent = (request != null && request.permanent != null) ? request.permanent.booleanValue() : true;
        boolean res = ForeverGuardianService.instance.citySkinSwitch(user, permanent);
        RPCForeverGuardian.CitySkinSwitchResponse resp = new RPCForeverGuardian.CitySkinSwitchResponse();
        resp.permanent = Boolean.valueOf(res);
        return resp;
    }

    // ==================== ForeverCitySkill (971235-971237) ====================

    @RPCMethodAnnotation
    public RPCForeverGuardian.ForeverCitySkillClaimResponse foreverCitySkillClaim(
            RequestContext context, RPCForeverGuardian.ForeverCitySkillClaimRequest request) {
        UserInfo user = context.getUser();
        long tuid = (request != null && request.targetUserId != null) ? request.targetUserId.longValue() : user.getId();
        CitySkillClaimResult res = ForeverGuardianService.instance.claimForeverCitySkill(user, tuid);
        RPCForeverGuardian.ForeverCitySkillClaimResponse resp = new RPCForeverGuardian.ForeverCitySkillClaimResponse();
        resp.rewards = res.rewards;
        resp.remaining = Integer.valueOf(res.remaining);
        resp.dailyClaimed = Integer.valueOf(res.dailyClaimed);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCForeverGuardian.ForeverCitySkillQueryInfoResponse foreverCitySkillQueryInfo(
            RequestContext context, RPCForeverGuardian.ForeverCitySkillQueryInfoRequest request) {
        UserInfo user = context.getUser();
        long tuid = (request != null && request.targetUserId != null) ? request.targetUserId.longValue() : user.getId();
        CitySkillQueryResult res = ForeverGuardianService.instance.queryForeverCitySkillInfo(user, tuid);
        RPCForeverGuardian.ForeverCitySkillQueryInfoResponse resp = new RPCForeverGuardian.ForeverCitySkillQueryInfoResponse();
        resp.targetUserId = Long.valueOf(res.targetUserId);
        resp.skillGid = Integer.valueOf(res.skillGid);
        resp.status = Integer.valueOf(res.status);
        resp.startTime = Long.valueOf(res.startTime);
        resp.finishTime = Long.valueOf(res.finishTime);
        resp.effectEndTime = Long.valueOf(res.effectEndTime);
        resp.remaining = Integer.valueOf(res.remaining);
        resp.totalLimit = Integer.valueOf(res.totalLimit);
        resp.claimed = Boolean.valueOf(res.claimed);
        resp.dailyClaimed = Integer.valueOf(res.dailyClaimed);
        resp.personalDailyLimit = Integer.valueOf(res.personalDailyLimit);
        resp.rewards = res.rewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCForeverGuardian.ForeverCitySkillUseResponse foreverCitySkillUse(
            RequestContext context, RPCForeverGuardian.ForeverCitySkillUseRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.gid != null)
                ? request.gid.intValue()
                : ForeverGuardianService.SKILL_WINTER_QUEEN_GIFT;
        CitySkillUseResult res = ForeverGuardianService.instance.useForeverCitySkill(user, gid);
        RPCForeverGuardian.ForeverCitySkillUseResponse resp = new RPCForeverGuardian.ForeverCitySkillUseResponse();
        resp.success = res.succ;
        resp.effectEndTime = Long.valueOf(res.effectEndTime);
        resp.activationId = Long.valueOf(res.activationId);
        resp.status = Integer.valueOf(res.status);
        resp.startTime = Long.valueOf(res.startTime);
        resp.finishTime = Long.valueOf(res.finishTime);
        return resp;
    }

    // ==================== ZombiePet Potential Awakening (870020) ====================

    @RPCMethodAnnotation
    public RPCForeverGuardian.ZombiePetPotentialLevelUpResponse zombiePetPotentialLevelUp(
            RequestContext context, RPCForeverGuardian.ZombiePetPotentialLevelUpRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        int type = (request != null && request.type != null) ? request.type.intValue() : 0;
        PotentialLevelUpResult res = ForeverGuardianService.instance.levelUpZombiePetPotential(user, gid, type);
        RPCForeverGuardian.ZombiePetPotentialLevelUpResponse resp = new RPCForeverGuardian.ZombiePetPotentialLevelUpResponse();
        resp.gid = Integer.valueOf(res.gid);
        resp.type = Integer.valueOf(res.type);
        resp.level = Integer.valueOf(res.level);
        resp.petGid = Integer.valueOf(res.petGid);
        resp.power = Integer.valueOf(res.power);
        return resp;
    }
}
