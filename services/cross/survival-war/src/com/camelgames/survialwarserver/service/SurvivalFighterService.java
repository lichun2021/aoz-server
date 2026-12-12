package com.camelgames.survialwarserver.service;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.FighterAdvanceConf;
import com.camelgames.doomsdayserver.configs.FighterConfManager;
import com.camelgames.doomsdayserver.configs.FighterLevelConf;
import com.camelgames.doomsdayserver.configs.FighterSkillConf;
import com.camelgames.doomsdayserver.configs.FighterSkillConf.FighterSkillLevelConf;
import com.camelgames.doomsdayserver.configs.FighterSkinConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterState;
import com.camelgames.storage.EntryObject;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarFighter;
import com.camelgames.survialwarserver.bean.SurvivalWarFighterSkill;
import com.camelgames.survialwarserver.bean.SurvivalWarFighterSkin;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SurvivalFighterService {

    public static SurvivalFighterService instance;

    protected GameStorageManager storageManager;

    public SurvivalFighterService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    public void createFighter(SurvivalWarFighter fighter) {
        storageManager.create(fighter);
    }

    public void updateFighter(SurvivalWarFighter fighter) {
        storageManager.update(fighter);
        SurvivalArmyService.instance.updateViewSWUserData(fighter.getUserId());
    }

    public void createFighterSkill(SurvivalWarFighterSkill fighterSkill) {
        storageManager.create(fighterSkill);
    }

    public void updateFightSkill(SurvivalWarFighterSkill fighterSkill) {
        storageManager.update(fighterSkill);
    }

    public void createFighterSkin(SurvivalWarFighterSkin fighterSkin) {
        storageManager.create(fighterSkin);
    }

    public void updateFightSkin(SurvivalWarFighterSkin fighterSkin) {
        storageManager.update(fighterSkin);
    }

    public List<SurvivalWarFighter> getFighters(long userId) {
        return findByOwnerId(SurvivalWarFighter.class, userId);
    }

    public SurvivalWarFighter getFighter(long userId, long gameFighterId) {
        List<SurvivalWarFighter> fighters = getFighters(userId);
        for (SurvivalWarFighter fighter : fighters) {
            if (fighter.getGameFighterId() == gameFighterId) {
                return fighter;
            }
        }
        return null;
    }

    public List<SurvivalWarFighterSkill> getFighterSkills(long userId) {
        return this.findByOwnerId(SurvivalWarFighterSkill.class, userId);
    }

    public SurvivalWarFighterSkill getFighterSkill(long userId, int skillGid) {
        List<SurvivalWarFighterSkill> fighterSkills = getFighterSkills(userId);
        SurvivalWarFighterSkill fighterSkill = null;
        for (SurvivalWarFighterSkill skill : fighterSkills) {
            if (skill.getGid() == skillGid) {
                fighterSkill = skill;
                break;
            }
        }
        return fighterSkill;
    }

    public List<SurvivalWarFighterSkin> getFighterSkins(long userId) {
        return this.findByOwnerId(SurvivalWarFighterSkin.class, userId);
    }

    public SurvivalWarFighterSkin getFighterSkin(long userId, long fighterId, int skinGid) {
        List<SurvivalWarFighterSkin> fighterSkins = getFighterSkins(userId);
        for (SurvivalWarFighterSkin fighterSkin : fighterSkins) {
            if (fighterSkin.getFighterId() == fighterId && fighterSkin.getSkinGid() == skinGid) {
                return fighterSkin;
            }
        }
        return null;
    }

    public List<SurvivalWarFighterSkin> getFighterSkinByFighterId(long userId, long fighterId) {
        List<SurvivalWarFighterSkin> fighterSkins = getFighterSkins(userId);
        List<SurvivalWarFighterSkin> fighterSkinList = Lists.newArrayList();
        for (SurvivalWarFighterSkin fighterSkin : fighterSkins) {
            if (fighterSkin.getFighterId() == fighterId) {
                fighterSkinList.add(fighterSkin);
            }
        }
        return fighterSkinList;
    }

    public void FighterToTroop(SurvivalWarFighter fighter, long troopId) {
        fighter.setTroopId(troopId);
        updateFighter(fighter);
    }

    public void FighterBackFromTroop(long userId, long troopId) {
        List<SurvivalWarFighter> fighters = getFighters(userId);
        for (SurvivalWarFighter fighter : fighters) {
            if (fighter.getTroopId() == troopId) {
                fighter.setTroopId(0);
                updateFighter(fighter);
            }
        }
    }

    private boolean checkFighterSkillStage(SurvivalWarFighter fighter, int skillGid) {
        FighterAdvanceConf fighterAdvanceConf = FighterConfManager.getInstance().getFighterAdvanceConfBySkillGid(skillGid);
        if (fighterAdvanceConf != null) {
            if (fighter.getAdvance() > fighterAdvanceConf.getAdvanceLevel()) {
                return true;
            } else if (fighter.getAdvance() == fighterAdvanceConf.getAdvanceLevel()) {
                if (fighterAdvanceConf.getActiveSkill() == skillGid) {
                    return true;
                }
                int index = -1;
                List<Integer> passiveSkills = fighterAdvanceConf.getPassiveSkill();
                for (int i = 0; i < passiveSkills.size(); ++i) {
                    if (passiveSkills.get(i) == skillGid) {
                        index = i;
                        break;
                    }
                }
                if (index >= 0 && fighter.getAdvanceNum() + 1 >= fighterAdvanceConf.getPassiveUnlock().get(index)) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<SurvivalWarFighterSkill> getFighterSkillByType(SurvivalWarFighter fighter, GameEnums.FighterSkillType type) {
        List<SurvivalWarFighterSkill> fighterSkillList = Lists.newArrayList();
        List<SurvivalWarFighterSkill> fighterSkills = getFighterSkills(fighter.getUserId());
        List<Integer> activeGids = FighterConfManager.getInstance().getFighterSkillGidsByType(type.id());
        for (SurvivalWarFighterSkill fighterSkill : fighterSkills) {
            if (checkFighterSkillStage(fighter, fighterSkill.getGid()) && activeGids.contains(fighterSkill.getGid())) {
                fighterSkillList.add(fighterSkill);
            }
        }
        return fighterSkillList;
    }

    public Integer getFighterAdvanceLevel(long userId, Long fighterId) {
        if (fighterId == null) {
            return -1;
        }
        SurvivalWarFighter fighter = getFighter(userId, fighterId);
        return fighter != null ? fighter.getAdvance() : -1;
    }

    public Integer getFighterSkinGid(long userId, Long fighterId) {
        if (fighterId == null) {
            return 0;
        }
        SurvivalWarFighter fighter = getFighter(userId, fighterId);
        return fighter != null ? fighter.getSkinGid() : 0;
    }

    public List<Integer> getFighterSkillEffect(long userId, Long fighterId, GameEnums.FighterSkillType type) {
        List<Integer> fighterBattleInfo = Lists.newArrayList();
        List<SurvivalWarFighter> fighters = getFighters(userId);
        if (fighterId != null) {
            for (SurvivalWarFighter fighter : fighters) {
                if (fighter.getGameFighterId() == fighterId) {
                    List<SurvivalWarFighterSkill> fighterSkillList = getFighterSkillByType(fighter, type);
                    for (SurvivalWarFighterSkill fighterSkill : fighterSkillList) {
                        fighterBattleInfo.add(fighterSkill.getGid());
                        fighterBattleInfo.add(fighterSkill.getLevel());
                    }
                    break;
                }
            }
        }
        return fighterBattleInfo;
    }

    public SurvivalWarFighter findHighestPowerFighter(long userId) {
        List<SurvivalWarFighter> fighters = getFighters(userId);
        SurvivalWarFighter fighter = null;
        for (SurvivalWarFighter plane : fighters) {
            if (plane.isIdle()) {
                if (fighter == null) {
                    fighter = plane;
                } else {
                    int fighterPower = getFighterDifferencePower(fighter);
                    int planePower = getFighterDifferencePower(plane);
                    if (planePower > fighterPower) {
                        fighter = plane;
                    }
                }
            }
        }
        return fighter == null ? null : fighter;
    }

    private int getFighterDifferencePower(SurvivalWarFighter fighter) {
        int totalPower = 0;

        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(fighter.getGid());
        if (warriorConf != null) {
            totalPower += warriorConf.getPower();
        }

        FighterAdvanceConf advanceConf = FighterConfManager.getInstance().getFighterAdvanceConf(fighter.getAdvance());
        if (advanceConf != null) {
            totalPower += advanceConf.getFightPower().get(fighter.getAdvanceNum());
        }

        return totalPower;
    }

    public Map<Integer, Integer> getFighterEffects(long userId, Long fighterId) {
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
        List<SurvivalWarFighter> fighters = getFighters(userId);
        if (fighterId != null) {
            for (SurvivalWarFighter fighter : fighters) {
                if (fighter.getGameFighterId() == fighterId) {
                    FighterAdvanceConf advanceConf = FighterConfManager.getInstance().getFighterAdvanceConf(fighter.getAdvance());
                    int effectGid1 = advanceConf.getEffectId1();
                    int effectValue1 = advanceConf.getEffectValue1().get(fighter.getAdvanceNum());
                    int effectGid2 = advanceConf.getEffectId2();
                    int effectValue2 = advanceConf.getEffectValue2().get(fighter.getAdvanceNum());
                    int effectGid3 = advanceConf.getEffectId3();
                    int effectValue3 = advanceConf.getEffectValue3().get(fighter.getAdvanceNum());
                    if(effectValue1 > 0) {
                        effects.put(effectGid1, effectValue1);
                    }
                    if(effectValue2 > 0) {
                        GameUtility.add(effects, effectGid2, effectValue2);
                    }
                    if(effectValue3 > 0) {
                        GameUtility.add(effects, effectGid3, effectValue3);
                    }

                    FighterLevelConf fighterLevelConf = FighterConfManager.getInstance().getFighterLevelConf(fighter.getLevel());
                    if (fighterLevelConf != null) {
                        effects = GameUtility.add(effects, fighterLevelConf.getEffects());
                    }

                    List<SurvivalWarFighterSkill> fighterSkillList = getFighterSkillByType(fighter, GameEnums.FighterSkillType.passive);
                    for (SurvivalWarFighterSkill fighterSkill : fighterSkillList) {
                        FighterSkillConf.FighterSkillLevelConf fighterSkillLevelConf = FighterConfManager.getInstance().getFighterSkillLevelConf(fighterSkill.getGid(), fighterSkill.getLevel());
                        List<Integer> confEffects = fighterSkillLevelConf.getAttributeEffect();
                        if (confEffects.size() > 0) {
                            for (int i = 0; i < confEffects.size(); i += 2) {
                                int effGid = confEffects.get(i);
                                int value = confEffects.get(i + 1);
                                Integer oldValue = effects.get(effGid);
                                effects.put(effGid, value + (oldValue != null ? oldValue.intValue() : 0));
                            }
                        }
                    }

                    List<SurvivalWarFighterSkin> fighterSkins = getFighterSkinByFighterId(userId, fighterId);
                    for (SurvivalWarFighterSkin fighterSkin : fighterSkins) {
                        Map<Integer, Integer> skinEffects = getFighterSkinEffect(fighterSkin);
                        effects = GameUtility.add(effects, skinEffects);
                    }
                    break;
                }
            }
        }
        return convertGlobalEffects(effects);
    }

    private Map<Integer, Integer> getFighterSkinEffect(SurvivalWarFighterSkin fighterSkin) {
        Map<Integer, Integer> effects = Maps.newHashMap();
        FighterSkinConf skinConf = ConfigManager.getInstance().getFighterSkinConfs().get(fighterSkin.getSkinGid());
        for (FighterSkinConf.FighterSkinLevelConf skinLevelConf : skinConf.getSkinLevelConfs()) {
            if (skinLevelConf.getStarLevel() == fighterSkin.getLevel()) {
                List<Integer> attributeEffects = skinLevelConf.getAttributeEffect();
                addEffects(effects, attributeEffects);

                List<Integer> extraEffect = skinLevelConf.getStarEffect();
                if (!extraEffect.isEmpty()) {
                    addEffects(effects, extraEffect);
                }
            }
            if (skinLevelConf.getStarLevel() < fighterSkin.getLevel()) {
                List<Integer> extraEffect = skinLevelConf.getStarEffect();
                if (!extraEffect.isEmpty()) {
                    addEffects(effects, extraEffect);
                }
            }
        }
        return effects;
    }

    private void addEffects(Map<Integer, Integer> effects, List<Integer> attributeEffects) {
        for (int i = 0; i < attributeEffects.size(); i += 2) {
            int effGid = attributeEffects.get(i);
            int value = attributeEffects.get(i + 1);
            Integer oldValue = effects.get(effGid);
            effects.put(effGid, value + (oldValue != null ? oldValue.intValue() : 0));
        }
    }

    private Map<Integer, Integer> convertGlobalEffects(Map<Integer, Integer> effects) {
        Map<Integer, Integer> newEffects = new HashMap<>();
        for (Map.Entry<Integer, Integer> entry : effects.entrySet()) {
            if (entry.getKey() == TechEffectType.battleAtt.id()) {
                for (TechEffectType type : TechEffectType.attTypes) {
                    GameUtility.add(newEffects, type.id(), entry.getValue());
                }
            } else if (entry.getKey() == TechEffectType.battleDef.id()) {
                for (TechEffectType type : TechEffectType.defTypes) {
                    GameUtility.add(newEffects, type.id(), entry.getValue());
                }
            } else if (entry.getKey() == TechEffectType.battleHp.id()) {
                for (TechEffectType type : TechEffectType.hpTypes) {
                    GameUtility.add(newEffects, type.id(), entry.getValue());
                }
            } else {
                GameUtility.add(newEffects, entry.getKey(), entry.getValue());
            }
        }
        return newEffects;
    }

    public List<ViewFighterState> getFighterState(long userId) {
        List<ViewFighterState> fighterStates = Lists.newArrayList();
        for (SurvivalWarFighter fighter : getFighters(userId)) {
            ViewFighterState state = new ViewFighterState();
            state.id = fighter.getGameFighterId();
            state.gid = fighter.getGid();
            state.idle = fighter.isIdle();
            fighterStates.add(state);
        }
        return fighterStates;
    }

    public List<Integer> getFighterSkillEffect(int stage, int skillLevel) {
        List<FighterAdvanceConf> list = ConfigManager.getInstance().getFighterAdvanceConfs();
        int advanceLevel = stage / 10; // 10 -> 1,0 40 -> 3, 10
        int advanceNum = stage % 10;
        if (advanceLevel == list.size()) {
            advanceLevel--;
            advanceNum = 10;
        }
        List<Integer> ret = new ArrayList<>();
        for (int i = 0; i <= advanceLevel; i++) {
            FighterAdvanceConf conf = FighterConfManager.getInstance().getFighterAdvanceConf(i);
            FighterSkillConf skillConf = FighterConfManager.getInstance().getFighterSkillConf(conf.getActiveSkill());
            if (skillConf.getType() == FighterSkillType.active.id()) {
                ret.add(conf.getActiveSkill());
                ret.add(skillLevel);
            }
            List<Integer> unlock = conf.getPassiveUnlock();
            for (int j = 0; j < unlock.size(); j++) {
                int level = unlock.get(j);
                if (advanceLevel > i || advanceNum >= level) {
                    int skill = conf.getPassiveSkill().get(j);
                    FighterSkillConf unlockSkill = FighterConfManager.getInstance().getFighterSkillConf(skill);
                    if (unlockSkill.getType() == FighterSkillType.active.id()) {
                        ret.add(skill);
                        ret.add(skillLevel);
                    }
                }
            }
        }
        return ret;
    }

    public Map<Integer, Integer> getFighterEffects(int gid, int stage, int skillLevel) {
        List<FighterAdvanceConf> list = ConfigManager.getInstance().getFighterAdvanceConfs();
        int advanceLevel = stage / 10; // 10 -> 1,0 40 -> 3, 10
        int advanceNum = stage % 10;
        if (advanceLevel == list.size()) {
            advanceLevel--;
            advanceNum = 10;
        }
        Map<Integer, Integer> effects = new HashMap<>();
        FighterAdvanceConf advanceConf = FighterConfManager.getInstance().getFighterAdvanceConf(advanceLevel);
        int effectGid1 = advanceConf.getEffectId1();
        int effectValue1 = advanceConf.getEffectValue1().get(advanceNum);
        int effectGid2 = advanceConf.getEffectId2();
        int effectValue2 = advanceConf.getEffectValue2().get(advanceNum);
        int effectGid3 = advanceConf.getEffectId3();
        int effectValue3 = advanceConf.getEffectValue3().get(advanceNum);
        if (effectValue1 > 0) {
            effects.put(effectGid1, effectValue1);
        }
        if (effectValue2 > 0) {
            GameUtility.add(effects, effectGid2, effectValue2);
        }
        if (effectValue3 > 0) {
            GameUtility.add(effects, effectGid3, effectValue3);
        }
        FighterLevelConf fighterLevelConf = FighterConfManager.getInstance().getFighterLevelConfByGid(gid);
        if (fighterLevelConf != null) {
            effects = GameUtility.add(effects, fighterLevelConf.getEffects());
        }
        for (int i = 0; i <= advanceLevel; i++) {
            FighterAdvanceConf conf = FighterConfManager.getInstance().getFighterAdvanceConf(i);
            FighterSkillConf skillConf = FighterConfManager.getInstance().getFighterSkillConf(conf.getActiveSkill());
            if (skillConf.getType() == FighterSkillType.passive.id()) {
                getSkillEffect(skillLevel, effects, skillConf);
            }
            List<Integer> unlock = conf.getPassiveUnlock();
            for (int j = 0; j < unlock.size(); j++) {
                int level = unlock.get(j);
                if (advanceLevel > i || advanceNum >= level) {
                    int skill = conf.getPassiveSkill().get(j);
                    FighterSkillConf unlockSkill = FighterConfManager.getInstance().getFighterSkillConf(skill);
                    if (unlockSkill.getType() == FighterSkillType.passive.id()) {
                        getSkillEffect(skillLevel, effects, unlockSkill);
                    }
                }
            }
        }
        return effects;
    }

    private void getSkillEffect(int skillLevel, Map<Integer, Integer> effects, FighterSkillConf skillConf) {
        FighterSkillLevelConf fighterSkillLevelConf = FighterConfManager.getInstance().getFighterSkillLevelConf(skillConf.getGid(), skillLevel);
        List<Integer> confEffects = fighterSkillLevelConf.getAttributeEffect();
        if (confEffects.size() > 0) {
            for (int j = 0; j < confEffects.size(); j += 2) {
                int effGid = confEffects.get(j);
                int value = confEffects.get(j + 1);
                effects.put(effGid, effects.getOrDefault(effGid, 0) + value);
            }
        }
    }
}
