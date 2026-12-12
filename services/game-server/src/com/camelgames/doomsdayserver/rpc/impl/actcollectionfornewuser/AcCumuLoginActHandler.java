package com.camelgames.doomsdayserver.rpc.impl.actcollectionfornewuser;

import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.BlackFridayTaskStateEnum;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcCumuLoginAct;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginRuleConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser.RPCAcQueryCumuLoginPanel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser.RPCAcTakeCumuLoginRwd;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewCumuLoginRuleConf;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcCumuLoginActivityService;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcCumuLoginActivityManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;


@RPCAnnotation
public class AcCumuLoginActHandler {

    @RPCMethodAnnotation
    public RPCAcQueryCumuLoginPanel.Response queryCumuLoginPanel(RequestContext context, RPCAcQueryCumuLoginPanel.Request request) {
        UserInfo user = context.getUser();
        RPCAcQueryCumuLoginPanel.Response resp = new RPCAcQueryCumuLoginPanel.Response();

        AcCumuLoginActivityConf actConf = AcCumuLoginActivityManager.instance.getCurrConf();

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d , cumu login act conf error", user.getId());


        UserAcCumuLoginAct userAct = AcCumuLoginActivityService.instance.getOrCreateUserAct(user.getId(), actConf);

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

        resp.cumuRuleConfs = ruleConfs;
        resp.buyStatus = userAct.getBuyStatus();

        resp.cumuDays = userAct.getCumuDays();
        resp.takeFreeRwdStatus = userAct.getTakeFreeRewardStaus();
        if(resp.takeFreeRwdStatus==2){
            resp.remainTakeFreeRwdSeconds = calFreeRwdsTakeRemainSeconds(userAct);
        }
        resp.takeCumuRwdStatus = userAct.getTakePaidRewardStaus();

        resp.endBuySecond = userAct.getCanBuyEnd();
        resp.endBuyTimeStr = Time.getLocalTimeFormatter(Time.getDateTimeOfTimestamp(userAct.getCanBuyEnd()*1000L), "yyyy-MM-dd HH:mm:ss");
        resp.endTakeTimeStr = Time.getLocalTimeFormatter(Time.getDateTimeOfTimestamp(userAct.getCanTakePaidRwsEnd()*1000L), "yyyy-MM-dd HH:mm:ss");

        return resp;
    }



    @RPCMethodAnnotation
    public RPCAcTakeCumuLoginRwd.Response takeRwds(RequestContext context, RPCAcTakeCumuLoginRwd.Request request) {

        UserInfo user = context.getUser();
        RPCAcTakeCumuLoginRwd.Response resp = new RPCAcTakeCumuLoginRwd.Response();

        AcCumuLoginActivityConf actConf = AcCumuLoginActivityManager.instance.getCurrConf();

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d , cumu login act conf error", user.getId());
        UserAcCumuLoginAct userAct = AcCumuLoginActivityService.instance.getUserAct(user.getId(), actConf);

        int type = request.type;
        List<Reward> rwds = Lists.newArrayList();
        //免费奖励
        if (type == 1) {
            Assertion.isTrue(userAct.getTakeFreeRewardStaus()== BlackFridayTaskStateEnum.COMPLETE.id(), RPCErrorType.ErrorDataError,
                    "user %d , cumu login act free reward is not in correct state", user.getId());
            rwds = AcCumuLoginActivityService.instance.takeFreeRwd(user, userAct, actConf);

        } else {
            //购买后领奖
            Assertion.isTrue(userAct.getTakePaidRewardStaus() == GameEnums.BlackFridayTaskStateEnum.COMPLETE.id() && userAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id(),
                    RPCErrorType.ErrorDataError, "user %d , cumu login act paied reward is not in correct state", user.getId());
            rwds = AcCumuLoginActivityService.instance.takePaidRwd(user, userAct, actConf);
        }

        resp.rwds = rwds;
        if(userAct.getTakeFreeRewardStaus() == 2){
            resp.remainTakeFreeRwdSeconds = calFreeRwdsTakeRemainSeconds(userAct);
        }

        return resp;

    }

    private int calFreeRwdsTakeRemainSeconds(UserAcCumuLoginAct userAct) {
        int now = Time.nowInt();
        if(now<userAct.getTakrFreeEnd()){
            return userAct.getTakrFreeEnd() - now;
        }
        return -1;
    }


}
