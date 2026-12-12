package com.camelgames.doomsdayserver.buildActivity.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActUserBuildLog;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActUserShop;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityDbToolManager;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityBuild;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.BuildActivityManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;

public class BuildActivityBuildCallback extends BuildActivityCallbackEvent {

    public static Class<RPCBuildActivityBuild.Response> clazz = RPCBuildActivityBuild.Response.class;

    private RPCBuildActivityBuild.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCBuildActivityBuild.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCBuildActivityBuild resp : " + response);
        if (response.success) {
            RPCBuildActivityBuild.Request request = response.innerReq;
            long actId = request.actId;
            long userId = request.userId;
            int groupId = response.groupId;
            MapNodeManager.getInstance().lockUser(userId);
            response.floors = BuildActivityDbToolManager.instance.findLog(actId, groupId, true);
            int addScore = response.score;
            BuildActUserShop shop = BuildActivityService.instance.getOrCreateUserShop(request.userId, actId);
            shop.setScore(shop.getScore() + addScore);
            shop.setFloor(shop.getFloor() + request.count);
            BuildActivityService.instance.update(shop);
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            RewardService.getInstance().giveReward(user, GlobalType.buildActivityShopCoin.id(), addScore); // 获得爱心数量
            response.floorScore = shop.getScore();
            response.userBuild = shop.getFloor();
            BuildActivityConf conf = BuildActivityManager.instance.getActivityConf(actId);
            if (conf != null) {
                response.stages = BuildActivityService.instance.getStageViews(conf, shop);
            }
            String token = request.logToken;
            BuildActUserBuildLog log = BuildActivityService.instance.findBuildLog(userId, token);
            if (log != null) {
                BuildActivityService.instance.delete(log);
            }
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        }
        this.commitToSend(response);
    }
}
