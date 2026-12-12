package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkill;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.google.common.collect.Lists;

import java.util.List;

public class FighterShareInfo {

    private Fighter fighter;

    public FighterShareInfo(Fighter fighter) {
        this.fighter = fighter;
    }

    public Fighter getFighter() {
        return fighter;
    }

    public int getFighterPower() {
        return FighterService.instance.getFighterPower(fighter);
    }

    public List<ViewFighterSkill> getFighterSkill() {
        List<ViewFighterSkill> fighterSkills = Lists.newArrayList();
        List<FighterSkill> fighterSkillsActive = FighterService.instance.getFighterSkillByType(fighter, FighterSkillType.active);
        for (FighterSkill fighterSkill : fighterSkillsActive) {
            fighterSkills.add(ViewService.instance.createFighterSkillView(fighterSkill, true));
        }
        List<FighterSkill> fighterSkillsPassive = FighterService.instance.getFighterSkillByType(fighter, FighterSkillType.passive);
        for (FighterSkill fighterSkill : fighterSkillsPassive) {
            fighterSkills.add(ViewService.instance.createFighterSkillView(fighterSkill, true));
        }
        return fighterSkills;
    }

    public FighterSkin getFighterSkin() {
        if (fighter.getWearSkinGid() > 0) {
            return FighterService.instance.getFighterSkin(fighter.getUserId(), fighter.getId(), fighter.getWearSkinGid());
        }
        return null;
    }
}
