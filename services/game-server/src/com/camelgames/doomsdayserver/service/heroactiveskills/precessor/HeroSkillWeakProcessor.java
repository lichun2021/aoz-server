package com.camelgames.doomsdayserver.service.heroactiveskills.precessor;

import com.camelgames.doomsdayserver.GameEnums.HeroSkillType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HeroActiveSkillConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.FinishHeroActiveSkillEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.heroactiveskills.HeroActiveSkillProcessor;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.tools.Time;

import java.util.Map;

public class HeroSkillWeakProcessor extends HeroActiveSkillProcessor {

    @Override
    protected Object doUse(UserInfo user, HeroActiveSkill skill, UserInfo targetUser) {
        skill.inCD();
        HeroService.instance.update(skill,skill.getHeroGid());
        HeroActiveSkillConf conf = ConfigManager.getInstance().getHeroActiveSkillConfMap().get(skill.getGid());
        if(targetUser.getId() == user.getId()){
            LoggerService.error("HeroSkillType.weak cant use on self userId {}", user.getId());
        }
        
        CityBuff weakBuff = CityBuffService.instance.findBuff(targetUser.getId(), GlobalType.weak);
        if (weakBuff == null) {
            weakBuff = CityBuffService.instance.createBuff(targetUser.getId(), GlobalType.weak.id(), 0, Time.nowLong() + conf.getDuration()*Time.Second);
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(targetUser.getId(), GlobalType.weak.id(), weakBuff.getExpireTime()));
        } else {
            weakBuff.setExpireTime(Time.nowLong() + conf.getDuration()*Time.Second);
            CityBuffService.instance.update(weakBuff);
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(targetUser.getId(), GlobalType.weak.id(), weakBuff.getExpireTime()));
        }
        
        weakBuff.setLevel(skill.getLevel());
        weakBuff.setFromUserName(user.getName());
        Map<Integer, Integer> effectMap = conf.getEffectMapByLevel(skill.getLevel());
        int effectValue = effectMap.get(TechEffectType.weak.getId()) == null ? 0 : effectMap.get(TechEffectType.weak.getId());
        weakBuff.setEffectValue(effectValue);
        if(user.hasAlliance()){
            AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            weakBuff.setFromAllianceName(allianceInfo.getShortName());
        }
        
        CityBuffService.instance.update(weakBuff);
        MapNodeManager.getInstance().syncCityNodeView(targetUser);
        
        ScheduleEventManager.instance.submit(new FinishHeroActiveSkillEvent(user.getId(), skill.getState(), skill.getId(), skill.getFinishTime() , skill.getHeroGid()));

        return null;
    }

    @Override
    public HeroSkillType type() {
        return HeroSkillType.weak;
    }

}
