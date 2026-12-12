package com.camelgames.doomsdayserver.rpc.impl.actcollectionfornewuser;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ActCollectionRwdState;
import com.camelgames.doomsdayserver.GameEnums.ActCollectionType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserActCollectionData;
import com.camelgames.doomsdayserver.bean.activity.common.actcollectionfoenewuser.ActCollectionActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.actcollectionfoenewuser.ActCollectionSubActConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClActivityConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser.RPCQueryActCollection;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser.RPCTakeActCollectionRwd;
import com.camelgames.doomsdayserver.messagepack.messages.view.actcollectionfornewuser.ViewActCollectionSubConf;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcClActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcCumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.ActCollectionActivityManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class ActCollectionActivityHandler {

    @RPCMethodAnnotation
    public RPCQueryActCollection.Response queryConnectPanel(RequestContext context, RPCQueryActCollection.Request request) {
        UserInfo user = context.getUser();
        RPCQueryActCollection.Response resp = new RPCQueryActCollection.Response();

        ActCollectionActivityConf actConf = ActCollectionActivityManager.instance.getCurrentConf();

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d , act conf error", user.getId());
        //Assertion.isTrue(Time.nowInt() - user.getCreateTime() < actConf.getUserCreateDuration(), RPCErrorType.ErrorDataError, "user %d too old - %d", user.getId(), user.getCreateTime());

        //long serverOpenEndTime = ActivityConfManager.instance.getServerLoopOpenTime()+actConf.getServerOpenLoopDuration();
        //Assertion.isTrue(user.getCreateTime() < serverOpenEndTime, "server %d too old - now %d", serverOpenEndTime, Time.nowInt());


        UserActCollectionData userAct = ActCollectionService.instance.queryUserAct(user.getId(), actConf.getBase().getId());

        if(userAct==null){
            LoggerService.debug("client access query api.  XXXXXX");
            return resp;
        }
        List<ViewActCollectionSubConf> vacscs = Lists.newArrayList();

        Map<Integer, Integer> subConfData = userAct.getSubActData();
        for(Entry e : subConfData.entrySet()) {
            ActCollectionSubActConf subActConf = actConf.getSubActTypeConfMap().get(e.getKey());
            ViewActCollectionSubConf v = new ViewActCollectionSubConf();
            v.id = subActConf.getId();
            v.icon = subActConf.getIcon();
            v.rwds = subActConf.getRwds();
            v.startTimeSec = userAct.getSubStartTimeMap().get(subActConf.getType()) ;
            v.endTimeSec = userAct.getSubEndTimeMap().get(subActConf.getType());
            v.type = subActConf.getType();
            v.state = subConfData.get(v.type);
            v.minCityLv = subActConf.getMinCityLv();
            String textId = String.valueOf(v.type);

            v.tile = actConf.getBase().getl10nText(textId, user.getLanguage());

            switch (ActCollectionType.getByType(v.type)){
                case OpenFund:
                    v.subActRedPoint = v.state == ActCollectionRwdState.CanGetRwd.id()?1:0;
                    break;
                case GoldQueue:
                    v.subActRedPoint = v.state == ActCollectionRwdState.CanGetRwd.id()?1:0;
                    break;
                case CumuLoginForNu:
                    List<Long> tips = ActCollectionService.instance.checkAcCumuLoginTips(user.getId(), Time.nowInt());
                    AcCumuLoginActivityConf acCumuLoginActivityConf = AcCumuLoginActivityManager.instance.getCurrConf();
                    int redPoint =  acCumuLoginActivityConf!=null && tips.contains(acCumuLoginActivityConf.getBase().getId())?1:0;
                    v.subActRedPoint = v.state == ActCollectionRwdState.CanGetRwd.id()?1:0;
                    if(v.subActRedPoint == 0){
                        v.subActRedPoint = redPoint;
                    }
                    break;
                case ConnectLineForNu:
                    List<Long> acclTips = ActCollectionService.instance.checkAcClTips(user.getId(), Time.nowInt());
                    AcClActivityConf acClActivityConf = AcClActivityManager.instance.getCurrentConf();
                    v.subActRedPoint = acClActivityConf!=null&&acclTips.contains(acClActivityConf.getBase().getId())?1:0;
                    break;

                default:
                    break;
            }


            vacscs.add(v);
        }


        resp.finalRewards = actConf.getFinalRewards();
        resp.finalRewardsState = userAct.getFinalRwdState();
        resp.subActConfs = vacscs;

        return resp;
    }


    @RPCMethodAnnotation
    public RPCTakeActCollectionRwd.Response takeTaskRwd(RequestContext context, RPCTakeActCollectionRwd.Request request) {
        UserInfo user = context.getUser();
        ActCollectionActivityConf actConf = ActCollectionActivityManager.instance.getCurrentConf();

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d takeTaskRwd, act collection act conf error", user.getId());

        UserActCollectionData userAct = ActCollectionService.instance.queryUserAct(user.getId(), actConf.getBase().getId());

        Assertion.isTrue(userAct != null, RPCErrorType.ErrorDataError, "user %d takeTaskRwd, act collection user task  error", user.getId());

        List<Reward> rwds = Lists.newArrayList();
        if(request.subActType != null && actConf.getSubActTypeConfMap().keySet().contains(request.subActType)){
            rwds = ActCollectionService.instance.takeSubActRwd(actConf.getSubActTypeConfMap().get(request.subActType), userAct, user );
        }else{
            rwds = ActCollectionService.instance.takeFinalRwd(actConf, userAct, user);
        }


        RPCTakeActCollectionRwd.Response resp = new RPCTakeActCollectionRwd.Response();

        resp.rwds = rwds;

        return resp;
    }


}
