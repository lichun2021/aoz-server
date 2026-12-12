package com.camelgames.doomsdayserver.catchfish.callback;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.FishConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishCatchGetReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishInfo;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CatchFishActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.noviceguidance.NoviceGuidanceStatusService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * 跨服捕鱼
 * 
 * 
 * @author liming
 * @date   2022-06-07 15:52
 */
public class CatchFishLotteryCallbackEvent extends CatchFishCallbackEvent {

    public static Class<RPCCatchFishCatchGetReward.Response> clazz = RPCCatchFishCatchGetReward.Response.class;
    private RPCCatchFishCatchGetReward.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCatchFishCatchGetReward.Response) message;
    }

    @Override
    public void exec() {
        long userId = response.userId;
        LoggerService.debug("user {} CatchFishLotteryCallbackEvent response:" + response, userId);
        // 除了计算单次捕鱼的成就，其他的数据直接同步中心服的数据用来展示，以中心服的数据为准
        if (response.success) {
            long aid = response.request.aid;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            CatchFishActivityConf actConf = CatchFishActivityManager.instance.getActConfById(aid);
            int cost = actConf.getFoodNum() * response.request.type;
            RewardService.getInstance().pay(user, new Reward(GlobalType.itemCatchFishFood, cost));
            CatchFishActivityService.instance.updateAchieve(aid, userId, response.totalFishList, response.request.fishIdList);
            UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(userId, aid);
            Map<Integer, Integer> userColMap = userAct.getFishCollectionMap();
            Map<Integer, Integer> fishIdMap = GameUtility.convertIntListToMap(response.request.fishIdList);
            List<ViewFishInfo> viewFishList = Lists.newArrayListWithCapacity(fishIdMap.size());
            Map<Integer, FishConf> fishConfMap = actConf.getFishConfMap();
            for (Entry<Integer, Integer> fish : fishIdMap.entrySet()) {
                FishConf fishConf = fishConfMap.get(fish.getKey());
                if (fishConf == null) {
                    continue;
                }
                ViewFishInfo view = fishConf.toView();
                if (!userColMap.containsKey(fish.getKey())) {
                    // 图鉴里没有，捕鱼结果弹板显示new
                    view.isNew = true;
                    userAct.getTipList().add(view.gid);
                }
                Integer cnt = userColMap.getOrDefault(fish.getKey(), 0);
                userColMap.put(fish.getKey(), cnt + fish.getValue());
                view.count = fish.getValue();
                viewFishList.add(view);
            }
            userAct.setCatchFishCount(userAct.getCatchFishCount() + response.request.type);
            int addScore = actConf.calcCatchFishScore(fishIdMap);
            userAct.setScore(response.score);
            userAct.setScoreTime(Time.nowLong());
            userAct.setCatchCntTotalSet(Sets.newHashSet(response.request.catchCntTotalList));
            CatchFishActivityService.instance.update(userAct);
            CatchFishActivityService.instance.logCatchAfter(userAct, response.request.distance, response.request.type, fishIdMap, addScore, cost);
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
            response.addScore = addScore;
            response.level = userAct.getCatchLevel();
            response.exp = userAct.getCatchExp();
            response.maxExp = actConf.showMaxExp(response.level);
            response.fishList = viewFishList;
            response.args = actConf.catch3StarFishTip(userAct);
            response.totalFishList.clear();
            response.request = null;
        }
        this.commitToSend(response);
    }
    

}
