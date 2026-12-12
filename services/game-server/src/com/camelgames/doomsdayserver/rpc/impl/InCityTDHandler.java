package com.camelgames.doomsdayserver.rpc.impl;


import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInCityTDInfo;
import com.camelgames.doomsdayserver.bean.UserInCityTDLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.InCityTDRewardsConf;
import com.camelgames.doomsdayserver.configs.InCityTDStageConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFinishInCityWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStartInCityWar;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ArriveInCityWarEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.InCityTDService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.RangeMap;
import com.google.common.hash.Hashing;

@RPCAnnotation
public class InCityTDHandler {
    
    @RPCMethodAnnotation
    public RPCStartInCityWar.Response startInCityWar(RequestContext context, RPCStartInCityWar.Request request) {
        Assertion.isTrue(SystemConfigService.instance.isCityWarOpen() || SystemConfigService.instance.isCityWarABTest(), "city war not open");
        UserInfo user = context.getUser();
        int level = SystemConfigService.instance.isCityWarOpen() ? GlobalConf.instance.getInCityWarOpenLevel()
                : GlobalConf.instance.getInCityWarABTestOpenLevel(user.getId());
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= level, "city level too low!required=%d, current=%d", level, cityLevel);
        UserInCityTDInfo info = InCityTDService.instance.findById(user.getId());
        if(info == null){
            info = new UserInCityTDInfo();
            info.setUserId(user.getId());
            info.setCount(0);
            info.setCurLevel(0);
            info.setNextStartTime((int) ((Time.nowLong() + (GlobalConf.instance.getInCityWarTime(info.getCount())*Time.Minute))/Time.Second));
            InCityTDService.instance.create(info);
            int delay = info.getNextStartTime()-Time.nowInt();
            ScheduleEventManager.instance.submit(new ArriveInCityWarEvent(info.getUserId(),delay*Time.Second));
        }
        Assertion.isTrue(Time.nowInt() >= info.getNextStartTime(), RPCErrorType.ErrorCityWarTimeLimit,"citywar still in the CD!required=%d, current=%d", info.getNextStartTime(), Time.nowInt());
        RPCStartInCityWar.Response response = new RPCStartInCityWar.Response();
        response.count = info.getCount();
        response.key = InCityTDService.instance.createFightKey(user);
        response.curLevel = info.getCurLevel();
        response.bloodAdd = 0;
        InCityTDStageConf stageConf = ConfigManager.getInstance().getInCityTDStageConfMap().get(info.getCurLevel());
        if(stageConf != null){
            response.bloodAdd = stageConf.getBloodAdd();
        }
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCFinishInCityWar.Response finishInCityWar(RequestContext context, RPCFinishInCityWar.Request request) {
        UserInfo user = context.getUser();
        RPCFinishInCityWar.Response response = new RPCFinishInCityWar.Response();
        response.rewards = Lists.newArrayList();
        UserInCityTDInfo info = InCityTDService.instance.findById(user.getId());
        Assertion.notNull(info, RPCErrorType.ErrorCityWarTimeLimit,"userincitytdinfo is null!userId=%d",user.getId());
        
        String myCheckSum = Hashing.sha256().hashString(request.summary, StandardCharsets.UTF_8).toString();
        Assertion.isTrue(myCheckSum.equals(request.checksum), "checksum error! summary=%s, mychecksum=%s, inputchecksum=%s", request.summary, myCheckSum, request.checksum);
        Assertion.isTrue(info.getKey().equals(request.key), "key not match! requiredkey=%s, inputkey=%s", info.getKey(), request.key);
        Assertion.isTrue(Time.nowInt() >= info.getNextStartTime(), RPCErrorType.ErrorCityWarTimeLimit,"citywar still in the CD!required=%d, current=%d", info.getNextStartTime(), Time.nowInt());
        
        Map m = JsonUtils.fromStringToMap(request.summary);
        Assertion.isTrue(m != null, "summary invalid!summary=%s", request.summary);

        int point = Integer.parseInt(m.get("point").toString());
        
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        if(cityLevel > ConfigManager.getInstance().getInCityTDRewardConfRangeMap().size()){
            cityLevel = ConfigManager.getInstance().getInCityTDRewardConfRangeMap().size();
        }
        RangeMap<Integer, Integer> rangeMap = ConfigManager.getInstance().getInCityTDRewardConfRangeMap().get(cityLevel);
        if(rangeMap == null){
            LoggerService.debug("incitytdreward rangeMap is null, citylevel="+cityLevel);
            response.count = info.getCount();
            response.cityTDNextStartTime = info.getNextStartTime();
            response.rewards = Lists.newArrayList();
            return response;
        }
        Integer id = rangeMap.get(point);
        if(id == null){
            LoggerService.debug("incitytdreward pointdata is null, citylevel="+cityLevel+"  ,point="+point);
            response.count = info.getCount();
            response.cityTDNextStartTime = info.getNextStartTime();
            response.rewards = Lists.newArrayList();
            return response;
        }
        InCityTDRewardsConf rewardsConf = ConfigManager.getInstance().getInCityTDRewardConfMap().get(id);
        if(rewardsConf == null){
            LoggerService.debug("incitytdreward incitytdrewardsconf is null, citylevel="+cityLevel+"  ,point="+point+"  ,id="+id);
            response.count = info.getCount();
            response.cityTDNextStartTime = info.getNextStartTime();
            response.rewards = Lists.newArrayList();
            return response;
        }
        List<Reward> rewards = rewardsConf.getRewards();
        InCityTDStageConf stageConf = ConfigManager.getInstance().getInCityTDStageConfMap().get(info.getCurLevel());
        if(stageConf != null){
            rewards = new ArrayList<Reward>();
            for(Reward r:rewardsConf.getRewards()){
                int rewardCount = (int) Math.ceil(r.getCount()*stageConf.getRewardCoe());
                Reward reward = new Reward(r.getId(), r.getLevel(), rewardCount);
                rewards.add(reward);
            }
        }
        RewardService.getInstance().giveRewards(user, rewards);
        
        info.setCount(info.getCount()+1);
        info.setNextStartTime((int) ((Time.nowLong() + (GlobalConf.instance.getInCityWarTime(info.getCount())*Time.Minute))/Time.Second));
        InCityTDStageConf nextStageConf = ConfigManager.getInstance().getInCityTDStageConfMap().get(info.getCurLevel()+1);
        if(nextStageConf != null && point >= nextStageConf.getNeedPoints()){
            info.setCurLevel(info.getCurLevel() + 1);
        }
        InCityTDService.instance.update(info);
        
        response.count = info.getCount();
        response.cityTDNextStartTime = info.getNextStartTime();
        response.rewards = rewards;
        response.curLevel = info.getCurLevel();
        
        int delay = info.getNextStartTime()-Time.nowInt();
        ScheduleEventManager.instance.submit(new ArriveInCityWarEvent(info.getUserId(),delay*Time.Second));
        
        UserInCityTDLog log = new UserInCityTDLog();
        log.setUserId(user.getId());
        log.setPoint(point);
        log.setLogTime(Time.nowLong());
        log.setCurLevel(info.getCurLevel());
        log.setCityLevel(cityLevel);
        InCityTDService.instance.create(log);
        
        return response;
    }
}
