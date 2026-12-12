package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.BuffEffectGid;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.OccupiedWarSpellType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.OccupiedWarConfigs.OWItemConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.OccupiedWarConfigs.OWItemConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public strictfp class OccupiedWarSpell {

    public static strictfp class OccupiedWarSpellBase {
        public Army army;
        public Army targetArmy;
        public BattleManager battleManager;
        public int gid;
        public List<Integer> effects;
        public boolean started;
        public boolean executed;
        public boolean finished;

        public int cd;
        public int multiCount;
        public Map<Integer, Integer> userTech;

        public OccupiedWarSpellBase(Army army, int gid, List<Integer> effects) {
            this.army = army;
            this.targetArmy = army.targetArmy;
            this.battleManager = army.battleManager;
            this.gid = gid;
            this.effects = effects;
            this.started = false;
        }

        public void Update() {

        }

        public void Finish() {

        }

        public void SetPopulation(List<BattleTroopWarriorData> battleData_warrs, Long sourceId) {

        }
    }

    public static List<Integer> intensiveEffects = Lists.newArrayList(50397335, 50397336, 50397337);

    public static strictfp class OccupiedWar_NodeIntensive extends OccupiedWarSpellBase {

        public OccupiedWar_NodeIntensive(Army army, int gid, List<Integer> effects, long sourceId, OWItemConfig config, int multiCount) {
            super(army, gid, effects);
            this.cd = config.duration * 60 * BattleHelper.FPS;
            this.multiCount = multiCount;
            this.userTech = this.battleManager.user2Techs.get(sourceId);
            int techValue = effects.get(0) * this.multiCount;
            for (int techGid : intensiveEffects) {
                if (!this.userTech.containsKey(techGid)) {
                    this.userTech.put(techGid, 0);
                }
                this.userTech.put(techGid, this.userTech.get(techGid) + techValue);
            }
        }

        @Override
        public void Update() {
            if (!this.executed) {
                this.battleManager.onOccupiedWarSpellExecute.Handle(this.gid, this.army);
                this.executed = true;
            }
            this.cd = this.cd - 1;
            if (this.cd <= 0) {
                this.Finish();
            }
        }

        @Override
        public void Finish() {
            this.finished = true;
            int techValue = effects.get(0) * this.multiCount;
            for (int techGid : intensiveEffects) {
                if (this.userTech.containsKey(techGid)) {
                    this.userTech.put(techGid, this.userTech.get(techGid) - techValue);
                }
            }
            for (Warrior warrior : this.army.warriors) {
                warrior.UpdateTech(this.userTech, warrior.count, 1);
            }
        }
    }

    public static List<Integer> weakenEffects = Lists.newArrayList(50397245, 50397246, 50397247);

    public static strictfp class OccupiedWar_NodeWeaken extends OccupiedWarSpellBase {

        public OccupiedWar_NodeWeaken(Army army, int gid, List<Integer> effects, long sourceId, OWItemConfig config, int multiCount) {
            super(army, gid, effects);
            this.cd = config.duration * 60 * BattleHelper.FPS;
            this.multiCount = multiCount;
            this.userTech = this.battleManager.user2Techs.get(sourceId);
            int techValue = effects.get(0) * this.multiCount;
            for (int techGid : weakenEffects) {
                if (!this.userTech.containsKey(techGid)) {
                    this.userTech.put(techGid, 0);
                }
                this.userTech.put(techGid, this.userTech.get(techGid) - techValue);
            }
        }

        @Override
        public void Update() {
            if (!this.executed) {
                this.battleManager.onOccupiedWarSpellExecute.Handle(this.gid, this.army);
                this.executed = true;
            }
            this.cd = this.cd - 1;
            if (this.cd <= 0) {
                this.Finish();
            }
        }

        @Override
        public void Finish() {
            this.finished = true;
            int techValue = effects.get(0) * this.multiCount;
            for (int techGid : intensiveEffects) {
                if (this.userTech.containsKey(techGid)) {
                    this.userTech.put(techGid, this.userTech.get(techGid) + techValue);
                }
            }
            for (Warrior warrior : this.army.warriors) {
                warrior.UpdateTech(this.userTech, warrior.count, 1);
            }
        }
    }

    public static strictfp class OccupiedWar_IcePiton extends OccupiedWarSpellBase {

        public int targetCount;
        public int dmgPerson;
        public double addPopulation;

        public OccupiedWar_IcePiton(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);
            this.targetCount = this.effects.get(0);
            this.dmgPerson = this.effects.get(1);
            this.addPopulation = 0;
        }

        @Override
        public void SetPopulation(List<BattleTroopWarriorData> battleData_warrs, Long sourceId) {
            for (BattleTroopWarriorData v : battleData_warrs) {
                WarriorPBConfig warriorConfig = null;
                for (Entry<Integer, Double> entry : v.soldiers.entrySet()) {
                    int gid = entry.getKey();
                    double count = entry.getValue();
                    if (warriorConfig == null) {
                        warriorConfig = BattleConfigManager.GetWarriorConfig(gid);
                    }
                    this.addPopulation = this.addPopulation + count * warriorConfig.population;
                }
            }
        }

        public void Execute() {
            int targetCount = Math.min(this.targetCount, this.army.targetArmy.sorter.popArray.size());
            double dmg = this.dmgPerson * this.addPopulation;
            for (int i = 0; i < targetCount; i++ ) {
                Warrior target = this.army.targetArmy.sorter.popArray.get(i);
                DamageData d = new DamageData("OccupiedWar_IcePiton", this.battleManager.frameCount);
                d.damage = dmg;
                d.delay = 0.5 * BattleHelper.FPS;
                target.damageData.add(d);
//                        -- for client
//                        -- self.battleManager.onOccupiedWarSpellExecute:Handle(self.gid, target)
//                        -- for client end
            }
        }

        @Override
        public void Update() {
            this.finished = true;
            this.Execute();
        }

    }

    public static strictfp class OccupiedWar_FullArmy extends OccupiedWarSpellBase {

        public TreeMap<Integer, Integer> techs;
        public double shieldRate;
        public long sourceId;
        public double addPopulation;

        public OccupiedWar_FullArmy(Army army, int gid, List<Integer> effects, long sourceId, OWItemConfig config) {
            super(army, gid, effects);
            this.techs = new TreeMap<>();
            for (int i = 0; i < config.effects.size(); i += 2) {
                this.techs.put(config.effects.get(i), config.effects.get(i + 1));
            }
            this.shieldRate = config.effects1.get(0) / 1000.0d;
            this.sourceId = sourceId;
            this.addPopulation = 0;
        }

        @Override
        public void SetPopulation(List<BattleTroopWarriorData> battleData_warrs, Long sourceId) {
            for (BattleTroopWarriorData v : battleData_warrs) {
                WarriorPBConfig warriorConfig = null;
                for (Entry<Integer, Double> entry : v.soldiers.entrySet()) {
                    int gid = entry.getKey();
                    double count = entry.getValue();
                    if (warriorConfig == null) {
                        warriorConfig = BattleConfigManager.GetWarriorConfig(gid);
                    }
                    this.addPopulation = this.addPopulation + count * warriorConfig.population;
                }
            }
            Map<Integer, Integer> userTech = this.battleManager.user2Techs.get(sourceId);
            for (Entry<Integer, Integer> entry : this.techs.entrySet()) {
                int techGid = entry.getKey();
                int techValue = entry.getValue();
                if (! userTech.containsKey(techGid)) {
                    userTech.put(techGid, 0);
                }
                userTech.put(techGid, userTech.get(techGid) + techValue);
            }
        }

        public void Execute() {
            double rate = this.addPopulation / this.army.population;
            if (rate > 0) {
                for (Warrior warrior : this.army.warriors) {
                    double addShield = warrior.attack * this.shieldRate * rate;
                    warrior.overlayShield = warrior.overlayShield + addShield;
                    warrior.onBuffAdd.Handle(BuffEffectGid.AddShieldOverlay);
                }
            }

//            -- for client
//            -- self.battleManager.onOccupiedWarSpellExecute:Handle(self.gid, self.army)
//            -- for client end
        }

        @Override
        public void Update() {
            this.finished = true;
            this.Execute();
        }

    }

    public static Map<Integer, Boolean> Gid2SingleOWSpell = new HashMap<Integer, Boolean>() {
        {
            put(OccupiedWarSpellType.IcePiton.id(), true);
            put(OccupiedWarSpellType.FullArmy.id(), true);
        }
    };


    public static void CreateOccupiedWarSpells(List<Integer> buffGids, List<Integer> itemGids, long sourceId, Army army, OWItemConfigs spellConfigs,
                                               List<BattleTroopWarriorData> battleData_warrs) {

        if (buffGids != null) {
            for (int i = 0; i < buffGids.size(); i = i + 2) {
                int gid = buffGids.get(i);
                int multiCount = (i + 1) < buffGids.size() ? buffGids.get(i + 1) : 0;
                OWItemConfig config = spellConfigs.GetItemConfig(gid);
                List<Integer> effects = config.effects;
                OccupiedWarSpellBase spell = null;
                if (gid == OccupiedWarSpellType.NodeIntensive.id()) {
                    spell = new OccupiedWar_NodeIntensive(army, gid, effects, sourceId, config, multiCount);
                } else if (gid == OccupiedWarSpellType.NodeWeaken.id()) {
                    spell = new OccupiedWar_NodeWeaken(army, gid, effects, sourceId, config, multiCount);
                }
                if (spell != null) {
                    army.occupiedWarSpells.add(spell);
                }
            }
        } else if (itemGids != null) {
            for (int i = 0; i < itemGids.size(); i++) {
                int gid = itemGids.get(i);
                if (gid > 0) {
                    OWItemConfig config = spellConfigs.GetItemConfig(gid);
                    List<Integer> effects = config.effects;
                    if (Gid2SingleOWSpell.containsKey(gid)) {
                        OccupiedWarSpellBase tSpell = null;
                        for (OccupiedWarSpellBase owSpell : army.occupiedWarSpells) {
                            if (owSpell.gid == gid) {
                                tSpell = owSpell;
                                break;
                            }
                        }
                        if (tSpell == null) {
                            if (gid == OccupiedWarSpellType.IcePiton.id()) {
                                tSpell = new OccupiedWar_IcePiton(army, gid, effects);
                            } else if (gid == OccupiedWarSpellType.FullArmy.id()) {
                                tSpell = new OccupiedWar_FullArmy(army, gid, effects, sourceId, config);
                            }
                            army.occupiedWarSpells.add(tSpell);
                        }
                        tSpell.SetPopulation(battleData_warrs, sourceId);
                    }
                }
            }
        }
    }

}
