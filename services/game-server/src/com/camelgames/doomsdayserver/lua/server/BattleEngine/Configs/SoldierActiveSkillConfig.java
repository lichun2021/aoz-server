package com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs;

import java.util.*;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.configs.ActiveSpellConf;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SkillCastCondition;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SkillCastType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SkillEffectTargetType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SkillEffectType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SkillSideType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper;

public strictfp class SoldierActiveSkillConfig {

    public strictfp static class SkillEffectData {
        public SkillEffectType type;
        public double effectData;
        public int preferType;
        public int targetCount;
        public SkillEffectTargetType targetType;

        public SkillEffectData(int effectType, double effectData, int targetCount) {
            this.type = IdEnum.get(SkillEffectType.class, effectType);
            this.effectData = effectData;
            if (SkillEffectType.Buff != this.type && this.effectData > 0) {
                this.effectData = this.effectData / 1000d;
            }
            if (0 < targetCount) {
                this.preferType = targetCount / 100;
                this.targetCount = targetCount % 100;
            } else {
                this.targetCount = targetCount;
            }
        }

        public void DataSetFinish() {
            this.targetType = BattleGlobal.GetTargetTypeByEffectTypeAndCount(type, this.targetCount);
        }
    }

    public strictfp static class SoldierActiveSkill {
        public int gid;
        public int type;
        public int sideType;
        public double totalFrame;
        public double doFrame;
        public boolean isSilentSkill;

        public double castLimit;
        public double castWait;

        public boolean isByCount;

        public double castCD;
        public double castChance;

        public List<SkillEffectData> effects;

        public TreeMap<SkillEffectTargetType, Integer> targetTypes;
        public void FromMp(ActiveSpellConf mp) {
            this.gid = mp.getGid();
            this.type = mp.getSkillType();
            this.sideType = mp.getSideType();

            this.totalFrame = Math.floor(((double) mp.getAnimTime()) * BattleHelper.FPS);
            this.doFrame = Math.floor(((double) mp.getDmgTime()) * BattleHelper.FPS);

            this.isSilentSkill = (0 >= this.totalFrame);
            this.castLimit = mp.getCastLimit();
            this.castWait = mp.getCastWait();

            this.isByCount = mp.getCastType() == SkillCastType.ByCount.id();
            if (this.isByCount) {
                this.castCD = mp.getCastData();
            } else {
                this.castChance = mp.getCastData() / 1000d;
            }
            
            List<Integer> effs = mp.getEffects();
            this.effects = new ArrayList<>();
            this.targetTypes = new TreeMap<>();
            for (int i = 0; i < effs.size(); i += 3) {
                SkillEffectData effect = new SkillEffectData(effs.get(i), effs.get(i + 1), effs.get(i + 2));
                this.AddEffect(effect);
            }
        }

        public void AddEffect(SkillEffectData effect) {
            effect.DataSetFinish();
            SkillCastCondition skillType = BattleGlobal.SkillEffectValidSkillType.get(effect.type);
            if (skillType == null || skillType.id() == this.type) {
                this.effects.add(effect);
                if (!this.targetTypes.containsKey(effect.targetType)) {
                    this.targetTypes.put(effect.targetType, 0);
                }
            }
        }

        public boolean IsValidForSide(boolean isAttack) {
            return (SkillSideType.All.id() == this.sideType) || (isAttack == (SkillSideType.Attack.id() == this.sideType));
        }

        public boolean IsAttackerSkill() {
            return SkillCastCondition.Attacker.id() == this.type;
        }
    }

    public Map<Integer, SoldierActiveSkill> skills = new HashMap<>();
    public void FromMp(List<ActiveSpellConf> mp) {
        for (ActiveSpellConf v : mp) {
            SoldierActiveSkill activeSkill = new SoldierActiveSkill();
            activeSkill.FromMp(v);
            skills.put(activeSkill.gid, activeSkill);
        }
    }

    public SoldierActiveSkill GetSkillById(int gid) {
        return this.skills.get(gid);
    }

}
