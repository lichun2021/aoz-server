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
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.heroactiveskills.HeroActiveSkillProcessor;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.tools.Time;

import java.util.Map;

public class HeroSkillDefenceWeakProcessor extends HeroActiveSkillProcessor {

    @Override
    protected Object doUse(UserInfo user, HeroActiveSkill skill, UserInfo targetUser) {
        skill.inCD();
        HeroService.instance.update(skill,skill.getHeroGid());
        HeroActiveSkillConf conf = ConfigManager.getInstance().getHeroActiveSkillConfMap().get(skill.getGid());
        
        CityBuff weakBuff = CityBuffService.instance.findBuff(targetUser.getId(), GlobalType.defenceWeak);
        if (weakBuff == null) {
            weakBuff = CityBuffService.instance.createBuff(targetUser.getId(), GlobalType.defenceWeak.id(), 0, Time.nowLong() + conf.getDuration()*Time.Second);
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(targetUser.getId(), GlobalType.defenceWeak.id(), weakBuff.getExpireTime()));
        } else {
            weakBuff.setExpireTime(Time.nowLong() + conf.getDuration()*Time.Second);
            CityBuffService.instance.update(weakBuff);
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(targetUser.getId(), GlobalType.defenceWeak.id(), weakBuff.getExpireTime()));
        }
        weakBuff.setLevel(skill.getLevel());
        weakBuff.setFromUserName(user.getName());
        Map<Integer, Integer> effectMap = conf.getEffectMapByLevel(skill.getLevel());
        int effectValue = effectMap.get(TechEffectType.defenceWeak.id()) == null ? 0 : effectMap.get(TechEffectType.defenceWeak.id());
        weakBuff.setEffectValue(effectValue);
        
        if(user.hasAlliance()){
            AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            weakBuff.setFromAllianceName(allianceInfo.getShortName());
        }
        CityBuffService.instance.update(weakBuff);
        
        MapNodeManager.getInstance().syncCityNodeView(targetUser);

        ScheduleEventManager.instance.submit(new FinishHeroActiveSkillEvent(user.getId(), skill.getState(), skill.getId(), skill.getFinishTime(),skill.getHeroGid()));
        HeroService.instance.recordSkillUseLog(user.getId(), skill.getId(), skill.getGid(), skill.getStartTime(), skill.getFinishTime());
        return null;
    }

    @Override
    public HeroSkillType type() {
        return HeroSkillType.defenceWeak;
    }

}
