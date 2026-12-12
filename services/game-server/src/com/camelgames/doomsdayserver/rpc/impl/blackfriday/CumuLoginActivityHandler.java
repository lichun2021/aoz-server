package com.camelgames.doomsdayserver.rpc.impl.blackfriday;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.BlackFridayBuyState;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserCumuLoginAct;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginRuleConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday.RPCQueryCumuLoginPanel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday.RPCTakeCumuLoginRwd;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewCumuLoginRuleConf;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.PopPanelSuitActivityService;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.CumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.CumuLoginActivityService;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

/**
 * @Title: CumuLoginHandler
 * @ClassName: com.camelgames.doomsdayserver.rpc.impl.blackfriday.CumuLoginHandler.java
 * @Description: 黑五累登处理器
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-10-18
 */
@RPCAnnotation
public class CumuLoginActivityHandler {

    @RPCMethodAnnotation
    public RPCQueryCumuLoginPanel.Response queryCumuLoginPanel(RequestContext context, RPCQueryCumuLoginPanel.Request request) {
        UserInfo user = context.getUser();
        RPCQueryCumuLoginPanel.Response resp = new RPCQueryCumuLoginPanel.Response();

        CumuLoginActivityConf actConf = CumuLoginActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d , cumu login act conf error", user.getId());


        UserCumuLoginAct userAct = CumuLoginActivityService.instance.getUserAct(user.getId(), actConf);

        List<ViewCumuLoginRuleConf> ruleConfs = Lists.newArrayList();
        for (Map.Entry<Integer, CumuLoginRuleConf> entry : actConf.getRuleConfMap().entrySet()) {
            if (entry.getKey() != 0) {
                ViewCumuLoginRuleConf ruleConfView = new ViewCumuLoginRuleConf();
                CumuLoginRuleConf ruleConf = entry.getValue();
                ruleConfView.days = ruleConf.getDay();
                ruleConfView.rewards = ruleConf.getRewards();
                ruleConfs.add(ruleConfView);
            }
        }
        /*if (userAct.getAlertRedPointStatus() == 1) {
            userAct.setAlertRedPointStatus(2);
            CumuLoginActivityService.instance.getStorageManager().update(userAct);
        }*/

        resp.cumuRuleConfs = ruleConfs;
        resp.buyStatus = userAct.getBuyStatus() == BlackFridayBuyState.refund.id() ? BlackFridayBuyState.alreadyBuy.id() : userAct.getBuyStatus();

        resp.cumuDays = userAct.getCumuDays();
        resp.takeFreeRwdStatus = userAct.getTakeFreeRewardStaus();
        if(resp.takeFreeRwdStatus==2){
            resp.remainTakeFreeRwdSeconds = calFreeRwdsTakeRemainSeconds(actConf);
        }
        resp.takeCumuRwdStatus = userAct.getTakePaidRewardStaus();

        ZoneId zone = ZoneId.systemDefault();
        long timestamp = actConf.getBuyEndDateTime().atZone(zone).toInstant().toEpochMilli();

        resp.endBuySecond = (int) (timestamp / 1000);
        resp.endBuyStr = actConf.getStr();
        resp.endTakeTimeStr = actConf.getTakeEndTimeStr();

        return resp;
    }



    @RPCMethodAnnotation
    public RPCTakeCumuLoginRwd.Response takeRwds(RequestContext context, RPCTakeCumuLoginRwd.Request request) {

        UserInfo user = context.getUser();
        RPCTakeCumuLoginRwd.Response resp = new RPCTakeCumuLoginRwd.Response();

        CumuLoginActivityConf actConf = CumuLoginActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d , cumu login act conf error", user.getId());
        UserCumuLoginAct userAct = CumuLoginActivityService.instance.getUserAct(user.getId(), actConf);

        int type = request.type;
        List<Reward> rwds = Lists.newArrayList();
        //免费奖励
        if (type == 1) {
            if (userAct.getTakeFreeRewardStaus() == GameEnums.BlackFridayTaskStateEnum.COMPLETE.id()) {
                rwds = CumuLoginActivityService.instance.takeFreeRwd(user, userAct, actConf);
            }
        } else {
            //购买后领奖
            boolean canTakeReward = userAct.getTakePaidRewardStaus() == GameEnums.BlackFridayTaskStateEnum.COMPLETE.id() && userAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id();
            Assertion.isTrue(canTakeReward, RPCErrorType.ErrorDataError, "user %d TakeCumuLoginRwd error. TakePaidRewardStatus=%d, BuyStatus=%d", user.getId(), userAct.getTakePaidRewardStaus(), userAct.getBuyStatus());
            if (canTakeReward) {
                rwds = CumuLoginActivityService.instance.takePaidRwd(user, userAct, actConf);
            }
            PopPanelSuitActivityService.instance.addSuitPart(user.getId(), rwds);
        }
        resp.rwds = rwds;
        if(userAct.getTakeFreeRewardStaus() == 2){
            resp.remainTakeFreeRwdSeconds = calFreeRwdsTakeRemainSeconds(actConf);
        }

        return resp;

    }

    private Long calFreeRwdsTakeRemainSeconds(CumuLoginActivityConf actConf) {
        LocalDateTime now = LocalDateTime.now();
        if(now.isBefore(actConf.getBuyEndDateTime())){
            Duration duration = Duration.between(now, LocalDateTime.of(now.toLocalDate(), LocalTime.MAX));
            return duration.getSeconds();
        }
        return null;
    }


}
