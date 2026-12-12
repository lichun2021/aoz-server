package com.camelgames.doomsdayserver.merge.service.modifier;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.storage.EntryObject;

public class HeroSkillModifer extends EntryModifier {
    ConcurrentHashMap<Long, Long> activeSkillIdMap = new ConcurrentHashMap<Long, Long>();
    private long lastSkillId = 0;

    
    @Override
    public EntryObject before(EntryObject entry) {
        if(entry ==null){
            return null;
        }
        if (entry instanceof HeroActiveSkill) {
            lastSkillId = ((HeroActiveSkill) entry).getId();
        } else if (entry instanceof HeroInfo) {
            HeroInfo heroInfo = (HeroInfo) entry;
            if (heroInfo.getActiveSkillId() > 0) {
                if (activeSkillIdMap.containsKey(heroInfo.getActiveSkillId())) {
                    heroInfo.setActiveSkillId(activeSkillIdMap.get(heroInfo.getActiveSkillId()));
                } else {
                    LoggerService.error("something wrong! can not find hero skill id! user={}, herogid={} heroSkillId={}", heroInfo.getUserId(),
                            heroInfo.getGid(), heroInfo.getActiveSkillId());
                }
            }
        }
        return entry;
    }

    @Override
    public void after(EntryObject entry) {
        if (lastSkillId > 0 && entry instanceof HeroActiveSkill) {
            activeSkillIdMap.put(lastSkillId, ((HeroActiveSkill) entry).getId());
            lastSkillId = 0;
        }
    }

    @Override
    public void init(MergeParams params) {
    }

}
