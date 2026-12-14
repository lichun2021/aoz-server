package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.CosmeticModuleView;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.CosmeticResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.CosmeticStageView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCosmetic;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 Cosmetic (万象华彩) RPC Handler.
 * Official action IDs: 60044, 60045, 60046, 60047.
 */
@RPCAnnotation
public class CosmeticHandler {

    private List<RPCCosmetic.ViewStageReward> toStageViews(CosmeticResult res) {
        List<RPCCosmetic.ViewStageReward> list = new ArrayList<RPCCosmetic.ViewStageReward>();
        for (CosmeticStageView sv : res.stages) {
            RPCCosmetic.ViewStageReward v = new RPCCosmetic.ViewStageReward();
            v.id = sv.stageId;
            v.stageId = sv.stageId;
            v.point = sv.needPoint;
            v.point2 = 0;
            v.state = sv.state;
            v.rewards = sv.rewards;
            v.unlock = sv.level;
            v.newTip = false;
            v.shineTip = false;
            v.shineRewards = Collections.<Reward> emptyList();
            list.add(v);
        }
        return list;
    }

    private RPCCosmetic.ViewCosmeticInfo toCosmeticInfo(CosmeticResult res) {
        if (res == null || !res.hasData) {
            return null;
        }
        RPCCosmetic.ViewCosmeticInfo info = new RPCCosmetic.ViewCosmeticInfo();
        info.cosmeticPoint = res.cosmeticPoint;
        info.cosmeticLevel = res.cosmeticLevel;
        info.visible = res.visible;
        info.red = res.rewardRedPoint;

        info.modules = new ArrayList<RPCCosmetic.ViewCosmeticModule>();
        for (CosmeticModuleView mv : res.modules) {
            RPCCosmetic.ViewCosmeticModule vm = new RPCCosmetic.ViewCosmeticModule();
            vm.sourceType = mv.sourceType;
            vm.point = mv.point;
            info.modules.add(vm);
        }
        info.rewards = toStageViews(res);
        return info;
    }

    @RPCMethodAnnotation
    public RPCCosmetic.InfoResponse cosmeticInfo(RequestContext context, RPCCosmetic.InfoRequest request) {
        UserInfo user = context.getUser();
        Long targetUid = (request != null) ? request.uid : null;
        CosmeticResult res = Batch2GameplayService.instance.queryCosmetic(user, targetUid);
        RPCCosmetic.InfoResponse resp = new RPCCosmetic.InfoResponse();
        resp.info = toCosmeticInfo(res);
        resp.wearBg = res.wearBgGid;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCosmetic.ClaimRewardResponse cosmeticClaimReward(RequestContext context, RPCCosmetic.ClaimRewardRequest request) {
        UserInfo user = context.getUser();
        int stage = (request != null) ? request.stage : 0;
        CosmeticResult res = Batch2GameplayService.instance.claimCosmeticReward(user, stage);
        RPCCosmetic.ClaimRewardResponse resp = new RPCCosmetic.ClaimRewardResponse();
        resp.rewards = res.grantedRewards;
        resp.stageList = toStageViews(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCosmetic.SwitchVisibleResponse cosmeticSwitchVisible(RequestContext context, RPCCosmetic.SwitchVisibleRequest request) {
        UserInfo user = context.getUser();
        boolean vis = (request != null && request.visible != null) ? request.visible.booleanValue() : true;
        CosmeticResult res = Batch2GameplayService.instance.switchCosmeticVisible(user, vis);
        RPCCosmetic.SwitchVisibleResponse resp = new RPCCosmetic.SwitchVisibleResponse();
        resp.info = toCosmeticInfo(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCosmetic.WearProfileBgResponse cosmeticWearProfileBg(RequestContext context, RPCCosmetic.WearProfileBgRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null) ? request.gid : 0;
        CosmeticResult res = Batch2GameplayService.instance.wearCosmeticProfileBg(user, gid);
        RPCCosmetic.WearProfileBgResponse resp = new RPCCosmetic.WearProfileBgResponse();
        resp.wearBg = res.wearBgGid;
        resp.info = toCosmeticInfo(res);
        return resp;
    }
}
