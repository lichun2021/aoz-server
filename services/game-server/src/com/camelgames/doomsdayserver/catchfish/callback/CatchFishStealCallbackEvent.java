package com.camelgames.doomsdayserver.catchfish.callback;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.FishConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishSteal;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishSynInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishInfo;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.*;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

/**
 * 跨服偷鱼
 * 
 * 
 * @author liming
 * @date   2022-06-07 15:59
 */
public class CatchFishStealCallbackEvent extends CatchFishCallbackEvent {

    public static Class<RPCCatchFishSteal.Response> clazz = RPCCatchFishSteal.Response.class;
    private RPCCatchFishSteal.Response response;
    
    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCatchFishSteal.Response) message;
    }

    @Override
    public void exec() {
        long now = Time.nowLong();
        long userId = response.userId;
        LoggerService.debug("user {} CatchFishStealCallbackEvent response {}.", userId, response);
        // 除了计算单次偷鱼的成就，其他的数据直接同步中心服的数据用来展示，以中心服的数据为准
        if (response.success) {
            long aid = response.request.aid;
            long stealUserId = response.request.stealUserId;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            int cost = 1;
            RewardService.getInstance().pay(user, new Reward(GlobalType.itemCatchFishStealMap, cost));
            UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(userId, aid);
            Map<Integer, Integer> userCollMap = userAct.getFishCollectionMap();
            CatchFishActivityConf actConf = CatchFishActivityManager.instance.getActConfById(aid);
            Map<Integer, Integer> fishMap = GameUtility.convertIntListToMap(response.fishIdCountList);
            List<ViewFishInfo> viewFishList = Lists.newArrayList();
            for (Entry<Integer, Integer> fish : fishMap.entrySet()) {
                FishConf fishConf = actConf.getFishConfMap().get(fish.getKey());
                if (fishConf == null) {
                    continue;
                }
                ViewFishInfo view = fishConf.toView();
                if (!userCollMap.containsKey(fish.getKey())) {
                    view.isNew = true;
                    userAct.getTipList().add(view.gid);
                }
                Integer cnt = userCollMap.containsKey(fish.getKey()) ? userCollMap.get(fish.getKey()) : 0;
                userCollMap.put(fish.getKey(), cnt + fish.getValue());
                view.count = fish.getValue();
                viewFishList.add(view);
            }
            response.viewFishList = viewFishList;
            //处理偷鱼结果：成就、偷鱼记录
            CatchFishActivityService.instance.updateStealAchieve(aid, userId, response.fishList, response.fishIdCountList);
            //处理偷鱼结果：图鉴
            //userAct.setFishCollectionMap(GameUtility.convertIntListToMap(response.fishList));
            userAct.setScore(response.score);
            userAct.setScoreTime(now);
            userAct.getStealRankUserMap().put(stealUserId, 1L);
            CatchFishActivityService.instance.update(userAct);
            CatchFishActivityService.instance.logStealOther(userAct, fishMap, response.addScore, cost);
            //处理被偷的记录
            int userServerId = GameStorageManager.getInstance().getUserServerId(stealUserId);
            if (userServerId == ConstantConfig.server_id) {
                UserCatchFishAct stealUserAct = CatchFishActivityService.instance.getUserCatchFishAct(stealUserId, aid);
                stealUserAct.setScore(response.stealUserScore);
                stealUserAct.setScoreTime(now);
                CatchFishActivityService.instance.update(stealUserAct);
                CatchFishActivityService.instance.recordSteal(response);
                CatchFishActivityService.instance.logStolen(stealUserAct, response.addScore);
            } else {
                RPCCatchFishSynInfo.Request request = new RPCCatchFishSynInfo.Request();
                request.aid = aid;
                request.userId = stealUserId;
                request.score = response.stealUserScore;
                request.response = response;
                GSService.instance.tryForwardRequestByUserId(stealUserId, request, null);
            }
            response.fishIdCountList = null;
            response.fishList = null;
            response.stealUserScore = 0;
            response.request = null;
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        }
        this.commitToSend(response);
    }

}
