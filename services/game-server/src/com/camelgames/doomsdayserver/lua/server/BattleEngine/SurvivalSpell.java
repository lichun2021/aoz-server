package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SurvivalSpellType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SurvivalConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SurvivalConfigs.SurvivalConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public strictfp class SurvivalSpell {
    public abstract static strictfp class SurvivalSpellBase {
        public Army army;
        public Army targetArmy;
        public BattleManager battleManager;
        public int gid;
        public List<Integer> effects;
        public boolean started;
        public boolean finished;

        public SurvivalSpellBase(Army army, int gid, List<Integer> effects) {
            this.army = army;
            this.targetArmy = army.targetArmy;
            this.battleManager = army.battleManager;
            this.gid = gid;
            this.effects = effects;
            this.started = false;
        }

        public abstract void Update();

        public void Finish() {

        }
    }

    public static strictfp class Survival_ReboundDamage extends SurvivalSpellBase {
        public double refDamageRate;
        public Survival_ReboundDamage(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);
            if (!army.isAttackSide) {
                this.refDamageRate = this.effects.get(0) / 1000d;
            }
        }

        @Override
        public void Update() {
            if (!this.army.isAttackSide) {
                this.army.single_refDamageRate = this.army.single_refDamageRate + this.refDamageRate;
            }
        }
    }

    public static strictfp class Survival_HackerAttack extends SurvivalSpellBase {
        public int cd;
        public Map<Integer, Integer> userTech;

        public Survival_HackerAttack(Army army, int gid, List<Integer> effects, long sourceId, SurvivalConfig config) {
            super(army,  gid, effects);
            this.cd = config.duration * 60 * BattleHelper.FPS;
            this.userTech = this.battleManager.user2Techs.get(sourceId);
            for (int i = 0; i < effects.size(); i += 2) {
                int techGid = effects.get(i);
                int techValue = effects.get(i + 1);
                if (!this.userTech.containsKey(techGid)) {
                    this.userTech.put(techGid, 0);
                }
                this.userTech.put(techGid, this.userTech.get(techGid) + techValue);
            }
            this.battleManager.onSurvivalSpellExecute.Handle(gid, army);
        }

        @Override
        public void Update() {
            this.cd = this.cd - 1;
            if (this.cd <= 0) {
                this.Finish();
            }
        }

        @Override
        public void Finish() {
            this.finished = true;
            for (int i = 0; i < this.effects.size(); i += 2) {
                int techGid = this.effects.get(i);
                int techValue = this.effects.get(i + 1);
                if (this.userTech.containsKey(techGid)) {
                    this.userTech.put(techGid, this.userTech.get(techGid) - techValue);
                }
            }
            for (Warrior warrior : this.army.warriors) {
                warrior.UpdateTech(this.userTech, warrior.count, 1);
            }
        }
    }

    public static Map<Integer, Boolean> SurvivalTechSpells = new HashMap<Integer, Boolean>() {
        {
            put(SurvivalSpellType.Attack_ForDef.id(), true);
            put(SurvivalSpellType.Nucleus_Attack.id(), true);
        }
    };


    public static List<SurvivalSpellBase> CreateSurvivalSpells(List<Integer> gids, long sourceId, Army army, SurvivalConfigs spellConfigs) {
        List<SurvivalSpellBase> result = new ArrayList<>();
        BattleManager battleManager = army.battleManager;
        for (int gid : gids) {
            gid = Math.abs(gid);
            SurvivalConfig config = spellConfigs.GetItemConfig(gid);
            List<Integer> effects = config.effects;
            if (SurvivalTechSpells.getOrDefault(gid, false)) {
                Map<Integer, Integer> userTech = battleManager.user2Techs.get(sourceId);
                for (int i = 0; i < effects.size(); i += 2) {
                    int techGid = effects.get(i);
                    int techValue = effects.get(i + 1);
                    if (!userTech.containsKey(techGid)) {
                        userTech.put(techGid, 0);
                    }
                    userTech.put(techGid, userTech.get(techGid) + techValue);
                }

                battleManager.onSurvivalSpellExecute.Handle(gid, army);
            } else {
                if (gid == SurvivalSpellType.Rebound_Damage.id()) {
                    SurvivalSpellBase spell = new Survival_ReboundDamage(army, gid, effects);
                    result.add(spell);
                } else if (gid == SurvivalSpellType.Hacker_Attack.id()) {
                    SurvivalSpellBase spell = new Survival_HackerAttack(army, gid, effects, sourceId, config);
                    result.add(spell);
                }
            }
        }
        return result;
    }
}
