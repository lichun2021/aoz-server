package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.TitanSpellType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.WarPlaneSpellType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleTechs.BattleEffectGid;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.TitanTechConfigs.TitanEquipSkillConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.TitanTechConfigs.TitanTechConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.WarPlaneTechConfigs.WarPlaneTechConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Path.PathSimulator;
import com.camelgames.doomsdayserver.lua.server.EventHandler;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.messages.view.ViewUserSimple;

import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public strictfp class BattleManager {
    public strictfp static interface FrameHandler {
        public void process(int frameCount);
    }

    public static enum State implements GameEnum {
        NotStart(1),
        Prepare(2),
        Fighting(3),
        Finished(4),;

        static {
            IdEnum.check(State.class);
        }

        private final int id;

        private State(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public State state;
    public int gridRows;
    public int gridColumns;
    public List<Integer> techDatas;

    public double previousUpdatedTime;
    public double timeNotCounted;
    public int frameCount;
    public int lastPrintFrame;
    public PathSimulator pathSimuLator;

    public int itemId;

    public Army attackArmy, defenceArmy;
    public Army[] armies;
    public Army winArmy;

    public BattleRandom battleRandom;
    public Map<Long, ViewUserSimple> users;
    public TreeMap<Long, Map<Integer, Integer>> user2Techs;
    public TreeMap<Long, Map<Integer, Integer>> user2MiscSpellTechs;
    /**
     * key: userId
     * 
     * value key: type value: list
     * 
     * 
     */
    public TreeMap<Long, LuaTitanInfo> titans;
    public TreeMap<Long, LuaWarPlaneInfo> warPlanes;
    public TreeMap<Long, Map<Integer, Integer>> armors;

    public double attackPowerRate;
    public double defencePowerRate;
    public double pvpRate = 1;
    public double attackRangeRate = 1;

    public boolean disableTech;
    public boolean noSideTech;

    public boolean isMine = false; //从Lua的BattleTech搬到这里来的，Lua放在BattleTech的静态变量无法支持并发使用
    public boolean isPvp = false; //从Lua的BattleTech搬到这里来的，Lua放在BattleTech的静态变量无法支持并发使用

    public boolean isPve = false; //这个好像一直没有赋值，可能是客户端的bug

    public EventHandler onAddWarrior, onStart, onFinished;
    public EventHandler onTowerSpellReady, onTowerSpellExecute, onHeroSpellExecute, onHeroSpellHit, onTitanSpell_Launch, onTitanSpell_Execute,
            onTitanSpell_Cancel, onTitan_Add, onGVGSpellExecute, onTKSpellExecute, onSurvivalSpellExecute, onOccupiedWarSpellExecute, onWarPlane_Add, onWarPlaneSpell_Execute,
            onWarPlaneSpell_Launch, onMiscSpell_Execute, onMiscSpell_Cancel;

    public BattleManager(int gridRows, int gridColumns, List<Integer> techDatas) {
        this.onAddWarrior = new EventHandler();
        this.onStart = new EventHandler();
        this.onFinished = new EventHandler();

        this.onTowerSpellReady = new EventHandler();
        this.onTowerSpellExecute = new EventHandler();
        this.onHeroSpellExecute = new EventHandler();

        this.onTitanSpell_Launch = new EventHandler();
        this.onTitanSpell_Execute = new EventHandler();
        this.onTitanSpell_Cancel = new EventHandler();
        this.onTitan_Add = new EventHandler();

        this.onGVGSpellExecute = new EventHandler();
        this.onTKSpellExecute = new EventHandler();
        this.onSurvivalSpellExecute = new EventHandler();
        this.onOccupiedWarSpellExecute = new EventHandler();
        this.onWarPlane_Add = new EventHandler();
        this.onWarPlaneSpell_Execute = new EventHandler();
        this.onWarPlaneSpell_Launch = new EventHandler();
        this.onMiscSpell_Execute = new EventHandler();
        this.onMiscSpell_Cancel = new EventHandler();

        this.state = State.NotStart;
        this.gridRows = gridRows;
        this.gridColumns = gridColumns;

        this.techDatas = techDatas;

        this.previousUpdatedTime = 0;
        this.timeNotCounted = 0;
        this.frameCount = 0;
        this.pathSimuLator = new PathSimulator(this.gridRows * BattleHelper.GridToPathScale, this.gridColumns * BattleHelper.GridToPathScale);

        this.users = new TreeMap<>();
        this.user2Techs = new TreeMap<>();
        this.user2MiscSpellTechs = new TreeMap<>();
        this.titans = new TreeMap<>();
        this.warPlanes = new TreeMap<>();
        this.armors = new TreeMap<>();

        this.itemId = 0;

        this.attackArmy = new Army(this, true);
        this.defenceArmy = new Army(this, false);

        this.defenceArmy.targetArmy = this.attackArmy;
        this.attackArmy.targetArmy = this.defenceArmy;

        armies = new Army[] { this.defenceArmy, this.attackArmy };
        this.battleRandom = new BattleRandom();
    }

    public Army FindArmyBySourceId(long id) {
        if (this.defenceArmy.sourceId == id) {
            return this.defenceArmy;
        }

        if (this.attackArmy.sourceId == id) {
            return this.attackArmy;
        }
        return null;
    }

    public boolean IsPlayerInBattle(long armySourceId, long sourceId) {
        Army army = this.FindArmyBySourceId(armySourceId);
        if (army != null) {
            return army.IsPlayerIn(sourceId);
        }
        return false;
    }

    //--add troop data
    
    public void AddArmySpellByTroop(BattleTroopData troop) {
        Army army = this.FindArmyBySourceId(troop.armySourceId);
        if (troop.population == 0) {
            return;
        }
        army.AddMiscSpellByTroop(troop);
    }
    
    
    public void AddUserData(BattleTroopData troop) {
        ViewUserSimple user = troop.userView;
        long userId = user.id;
        Army army = this.FindArmyBySourceId(troop.armySourceId);
        
        this.users.put(userId, user);
        Map<Integer, Integer> user2Tech = this.user2Techs.get(userId);
        Map<Integer, Integer> user2MiscSpellTech = this.user2MiscSpellTechs.get(userId);
        Map<Integer, Integer> towerTechs = new TreeMap<>();

        if (user2Tech == null) {
            user2Tech = new TreeMap<>();
            user2MiscSpellTech = new TreeMap<>();

            if (user.battleTechs != null) {
                for (int i = user.battleTechs.size() - 1; i >= 0; i -= 2) {
                    int techGid = user.battleTechs.get(i - 1);
                    int techValue = user.battleTechs.get(i);

                    if (ArmyMiscSpell.GidArray.containsKey(techGid)) {
                        user2MiscSpellTech.put(techGid, techValue);
                    } else if (TowerSpell.GidArray.containsKey(techGid)) {
                        if (user.towerSpells != null) {
                            towerTechs.put(techGid, techValue);
                        }
                    } else {
                        if (!TitanSpellType.IsTitanSpell(techGid)) {
                            user2Tech.put(techGid, techValue);
                        }
                    }
                }
            }
            if (user.battleHiddenTechs != null) {
                for (int i = 0; i < user.battleHiddenTechs.size(); i += 2) {
                    int techGid = user.battleHiddenTechs.get(i);
                    int techValue = user.battleHiddenTechs.get(i + 1);
                    if (!BattleEffectGid.IsTitanSubTech(techGid)) {
                        if (!user2Tech.containsKey(techGid)) {
                            user2Tech.put(techGid, 0);
                        }
                        user2Tech.put(techGid, user2Tech.get(techGid) + techValue);
                    }
                }
            }


            this.user2Techs.put(userId, user2Tech);
            this.user2MiscSpellTechs.put(userId, user2MiscSpellTech);
        }
        if (user.towerSpells != null) {
            this.defenceArmy.AddTowerSpells(towerTechs, user.towerSpells);
        }

        if (!this.titans.containsKey(userId)) {
            /*
             *考虑如下场景
             *
             * 玩家A家里有一个Titan
             * 
             * 玩家A有一个不带Titan的部队正在返回
             * 
             * 玩家B有一只部队攻城
             * 
             * 这个时候BattleData里面玩家A有两只部队,所以要做判断
             */

            this.titans.put(userId, new LuaTitanInfo());
        }
        if (user.titanBattleInfo != null) {
            TreeMap<Integer, Integer> titanSubTechs = new TreeMap<>();
            if (user.battleHiddenTechs != null) {
                for (int i = 0; i < user.battleHiddenTechs.size(); i += 2) { //Lua下标从1开始
                    int techGid = user.battleHiddenTechs.get(i);
                    int techValue = user.battleHiddenTechs.get(i + 1);
                    if (BattleEffectGid.IsTitanSubTech(techGid)) {
                        titanSubTechs.put(techGid, techValue);
                    }
                }
            }

            TreeMap<DWarriorType, WarriorPBConfig> titanType2Configs = new TreeMap<>();
            for (BattleTroopWarriorData v:troop.warriors) {
                WarriorPBConfig warriorConfig = BattleConfigManager.GetWarriorConfig(v.soldiers.keySet().iterator().next());
                DWarriorType warriorType = warriorConfig.wtype;
                if (DWarriorType.IsTitan(warriorType)) {
                    titanType2Configs.put(warriorType,warriorConfig);
                }
            }
            if (titanType2Configs.size() > 0) {
                TreeMap<Integer, Integer> titanSpellRates = new TreeMap<>();
                if (user.battleTechs != null) {
                    for (int i = user.battleTechs.size() - 1; i >= 0; i -= 2) {
                        int techGid = user.battleTechs.get(i - 1);
                        int techValue = user.battleTechs.get(i);
                        if (TitanSpellType.IsTitanSpell(techGid)) {
                            titanSpellRates.put(techGid, techValue);
//                            table.remove(user.ba_tech, i)
//                            table.remove(user.ba_tech, i-1)
                        }
                    }
                }
                
                TreeMap<Integer, List<Integer>> titanSpells = this.ParseTitanTechs(user.titanBattleInfo, userId, titanType2Configs, army);
                this.titans.put(userId, new LuaTitanInfo(titanSpells, titanSpellRates, titanSubTechs));
            }
            /*
            TreeMap<Integer, Boolean> titanTypes = new TreeMap<>();
            for (BattleTroopWarriorData v :troop.warriors) {
                DWarriorType warriorType = BattleConfigManager.GetWarriorConfig(v.soldiers.keySet().iterator().next()).wtype;
                if (DWarriorType.IsTitan(warriorType)) {
                    titanTypes.put(warriorType.id(), true);
                }
            }
            if (titanTypes.size() > 0) {
                this.titans.put(userId,this.ParseTitanTechs(user.titanBattleInfo, userId, titanTypes));
            }
            */
        }
        if (!this.warPlanes.containsKey(userId)) {
            this.warPlanes.put(userId, new LuaWarPlaneInfo());
        }
        if (user.fighterBattleInfo != null) {
            WarriorPBConfig warPlaneConfig = null;
//                --find war plane
            for (BattleTroopWarriorData v : troop.warriors) {
                WarriorPBConfig warriorConfig = BattleConfigManager.GetWarriorConfig(v.soldiers.keySet().iterator().next());
                DWarriorType warriorType = warriorConfig.wtype;
                if (DWarriorType.IsWarPlane(warriorType)) {
                    warPlaneConfig = warriorConfig;
                    break;
                }
            }

            if (warPlaneConfig != null) {		//--has titan
                TreeMap<Integer, Integer> warPlaneSpellRates = new TreeMap<>();
                if (user.battleTechs != null) {
                    for (int i = user.battleTechs.size() - 1; i >= 0; i -= 2) {
                        int techGid = user.battleTechs.get(i - 1);
                        int techValue = user.battleTechs.get(i);
                        if (WarPlaneSpellType.IsWarPlaneSpell(techGid)) {
                            warPlaneSpellRates.put(techGid, techValue);
//                            table.remove(user.ba_tech, i)
//                            table.remove(user.ba_tech, i-1)
                        }
                    }
                }

                List<Integer> warPlaneSpells = this.ParseWarPlaneTechs(user.fighterBattleInfo, userId, warPlaneConfig, army);
                this.warPlanes.put(userId, new LuaWarPlaneInfo(warPlaneSpells, warPlaneSpellRates));
            }
        }

        if (user.armamentSkillBattleInfo != null) { 
            Map<Integer, Integer> asIds = new TreeMap<>();
            this.armors.put(userId, new TreeMap<Integer, Integer>());
            for (int i = 0; i < user.armamentSkillBattleInfo.size(); i += 2) { //Lua下标从1开始
                asIds.put(user.armamentSkillBattleInfo.get(i), user.armamentSkillBattleInfo.get(i + 1));
            }
            this.armors.put(userId, asIds);
        }
        
        if (user.battlePvpItemBuffs != null) { //--solo only,只考虑1v1实现
            army.gvgUserId = userId;
            army.gvgSpellGids = user.battlePvpItemBuffs;
            army.InitGVGSpells(user.battlePvpTkAlliAdjust);
        }

        if (user.battlePvpTkItemBuffs != null) {
            army.tkUserId = userId;
            army.tkSpellGids = user.battlePvpTkItemBuffs;
            army.InitTKSpells(user.inheritCount, user.focusCount, user.stormItemCount, user.battlePvpTkAlliAdjust);
        }

        if (user.royalItems != null) {
            army.InitSurvivalSpells(userId, user.royalItems);
        }

        if (user.survivalItems != null) {
            army.AddOccupiedWarSpells(userId, null, user.survivalItems, troop.warriors);
        }

        if (user.survivalNodeBuffs != null) {
            army.AddOccupiedWarSpells(userId, user.survivalNodeBuffs, null, null);
        }

        if (user.survivalSpecialEffect != null) {
            Map<Integer, Integer> miscSpellTechs = this.user2MiscSpellTechs.get(userId);
            for (int i = 0; i < user.survivalSpecialEffect.size(); i += 2) {
                int gid = user.survivalSpecialEffect.get(i);
                int value = user.survivalSpecialEffect.get(i + 1);
                if (ArmyMiscSpell.GidArray.containsKey(gid)) {
                    miscSpellTechs.put(gid, value);
                }
            }
        }
    }

    public static class LuaTitanInfo {
        public TreeMap<Integer, List<Integer>> spells = null;
        public TreeMap<Integer, Integer> rates = null;
        public TreeMap<Integer, Integer> subTechs = null;

        public LuaTitanInfo() {

        }

        public LuaTitanInfo(TreeMap<Integer, List<Integer>> titanSpells, TreeMap<Integer, Integer> titanSpellRates, TreeMap<Integer, Integer> titanSubTechs) {
            this.spells = titanSpells;
            this.rates = titanSpellRates;
            this.subTechs = titanSubTechs;
        }
    }


    public static class LuaWarPlaneInfo {
        public List<Integer> spells = null;
        public TreeMap<Integer, Integer> rates = null;
//        public TreeMap<Integer, Integer> subTechs = null;

        public LuaWarPlaneInfo() {

        }

        public LuaWarPlaneInfo(List<Integer> warPlaneSpells, TreeMap<Integer, Integer> warPlaneSpellRates) {
            this.spells = warPlaneSpells;
            this.rates = warPlaneSpellRates;
//            this.subTechs = titanSubTechs;
        }
    }

    public TreeMap<Integer, List<Integer>> ParseTitanTechs(List<Integer> titan_b_i, long userId, TreeMap<DWarriorType, WarriorPBConfig> titanType2Configs,
            Army army) {
        TreeMap<Integer, List<Integer>> titan2Spells = new TreeMap<>();
    
        List<Integer> spellInfo = null;
        for (int v:titan_b_i) {
            if (v == -100) {
                spellInfo = null;
            } else if (spellInfo == null) {
                spellInfo = new ArrayList<>();
                titan2Spells.put(v, spellInfo);
            } else {
                spellInfo.add(v);
            }
        }
        
        this.SortTitan2Spells(titan2Spells);
    
        TreeMap<Integer, Integer> titanTechSpells = new TreeMap<>();
        for (Entry<Integer, List<Integer>> entry : titan2Spells.entrySet()) {
            int wtype = entry.getKey();
            List<Integer> spells = entry.getValue();
            DWarriorType warriorType = IdEnum.get(DWarriorType.class, wtype);
            if (titanType2Configs.containsKey(warriorType)) {
                for (int i = spells.size() - 1; i >= 0; i -= 2) { //Lua下标从1开始
                    int value = spells.get(i);
                    int gid = spells.get(i - 1);
                    if (!TitanSpellType.IsTitanSpell(gid)) {
                        titanTechSpells.put(gid, value);
                        spells.remove(i);
                        spells.remove(i - 1);
                    }
                }
            }
        }
    
        Map<Integer, Integer> userTechs = this.user2Techs.get(userId);
        Map<Integer, Integer> miscSpellTechs = this.user2MiscSpellTechs.get(userId);
        
        for (Entry<Integer, Integer> entry: titanTechSpells.entrySet()) {
            int gid = entry.getKey();
            int level = entry.getValue();
            TitanTechConfig titanTechConfig = BattleConfigManager.GetTitanTechConfigByGid(gid);
            if (titanTechConfig != null) {
                List<Integer> effects = titanTechConfig.configs.get(level).effects;
                for (int i = 0; i < effects.size(); i += 2) { //Lua下标从1开始
                    int techGid = effects.get(i);
                    int value = effects.get(i+1);
                    if (ArmyMiscSpell.GidArray.containsKey(techGid)) {
                        miscSpellTechs.put(techGid, value);
                    } else {
                        if (!userTechs.containsKey(techGid)) {
                            userTechs.put(techGid, 0);
                        }
                        userTechs.put(techGid, userTechs.get(techGid) + value);
                    }
                }
            } else {
                TitanEquipSkillConfig titanEquipSkillConfig = BattleConfigManager.GetTitanEquipSpellConfigByGid(gid);
                if (titanEquipSkillConfig != null) {
                    List<Integer> effects = titanEquipSkillConfig.configs.get(level).effects;
                    for (int i = 0; i < effects.size(); i += 2) { //Lua下标从1开始
                        int techGid = effects.get(i);
                        int value = effects.get(i+1);
                        if (!userTechs.containsKey(techGid)) {
                            userTechs.put(techGid, 0);
                        }
                        userTechs.put(techGid, userTechs.get(techGid) + value);
                    }
                }
            }
        }
    
        //--计算泰坦攻击力
        army.UpdateTitanAttacks(userId, userTechs, titanType2Configs);
        return titan2Spells;
    }
    
    public void SortTitan2Spells(TreeMap<Integer, List<Integer>> titan2Spells) {
        for (Entry<Integer, List<Integer>> entrySet : titan2Spells.entrySet()) {
            int wType = entrySet.getKey();
            List<Integer> spells = entrySet.getValue();
            titan2Spells.put(wType, this.SortTitanSpells(spells));
        }
    }
    

    public List<Integer> SortTitanSpells(List<Integer> spellInfo) {
        List<Integer> gidTable = new ArrayList<>();
        Map<Integer, Integer> levelTable = new TreeMap<>();
        List<Integer> spells = new ArrayList<>();
        for (int i = 0; i < spellInfo.size(); i += 2) {
            int spellGid = spellInfo.get(i);
            int spellLevel = spellInfo.get(i + 1);
            gidTable.add(spellGid);
            levelTable.put(spellGid, spellLevel);
        }
        gidTable.sort(new Comparator<Integer>() {

            @Override
            public int compare(Integer o1, Integer o2) {
                return o1 - o2;
            }
            
        });
        for (int gid : gidTable) {
            spells.add(gid);
            spells.add(levelTable.get(gid));
        }
        return spells;
    }

    public List<Integer> ParseWarPlaneTechs(List<Integer> fighter_b_i, long userId, WarriorPBConfig warPlaneConfig,
                                                           Army army) {
        List<Integer> spells = this.SortTitanSpells(fighter_b_i);

        TreeMap<Integer, Integer> warPlaneTechSpells = new TreeMap<>();
        for (int i = spells.size() - 1; i >= 0; i -= 2) {
            int value = spells.get(i);
            int gid = spells.get(i - 1);
            if (!WarPlaneSpellType.IsWarPlaneSpell(gid)) {
                warPlaneTechSpells.put(gid, value);
//                table.remove(spells, i)
//                table.remove(spells, i - 1)
            }
        }

        Map<Integer, Integer> userTechs = this.user2Techs.computeIfAbsent(userId, k -> new TreeMap<>());
        Map<Integer, Integer> miscSpellTechs = this.user2MiscSpellTechs.computeIfAbsent(userId, k -> new TreeMap<>());
        for (Entry<Integer, Integer> entry : warPlaneTechSpells.entrySet()) {
            int gid = entry.getKey();
            int level = entry.getValue();
            WarPlaneTechConfig warPlaneTechConfig = BattleConfigManager.GetWarPlaneTechConfigByGid(gid);

            if (warPlaneTechConfig != null) {
                List<Integer> effects = warPlaneTechConfig.configs.get(level).effects;
                for (int i = 0; i < effects.size(); i += 2) {
                    int techGid = effects.get(i);
                    int value = effects.get(i + 1);
                    if (ArmyMiscSpell.GidArray.containsKey(techGid)) {
                        miscSpellTechs.put(techGid, value);
                    } else {
                        if (!userTechs.containsKey(techGid)) {
                            userTechs.put(techGid, 0);
                        }
                        userTechs.put(techGid, userTechs.get(techGid) + value);
                    }
                }
            }
        }

        // --计算泰坦攻击力
        army.UpdateWarPlaneAttacks(userId, userTechs, warPlaneConfig);

        return spells;
    }
    
    public void Prepare() {
        if (this.state == State.NotStart) {
            this.state = State.Prepare;
            this.onStart.Handle();
        }
    }
    
    public void Fight() {
        this.state = State.Fighting;
        this.defenceArmy.StartFight();
        this.attackArmy.StartFight();
    }

    public void JumpPrepare() {
        while (this.state == State.Prepare) {
            this.frameCount = this.frameCount + 1;
            if (this.frameCount == BattleHelper.PrepareCount) {
                this.Fight();
                break;
            }
        }
    }

    public void Update(double elapsedTime, FrameHandler frameHandler) {
        double totalTime = this.timeNotCounted + elapsedTime;
        int interation = (int)Math.floor(totalTime / BattleHelper.FixedFrameTime);
        int currentInteration = interation;
        
        if (this.state == State.Prepare) { 
            int addFrameCount = 0;
            if (this.frameCount + currentInteration >= BattleHelper.PrepareCount) {
                addFrameCount = BattleHelper.PrepareCount - this.frameCount;
                currentInteration = currentInteration - addFrameCount;
            } else { 
                addFrameCount = currentInteration;
                currentInteration = 0;
            }
            
            for (int i = 1; i <=addFrameCount; ++i) { 
                if (frameHandler!=null) {
                    frameHandler.process(this.frameCount);
                }
                this.frameCount = this.frameCount + 1;
                if (this.frameCount == BattleHelper.PrepareCount) { 
                    this.Fight();
                }
            }
        }
        
        if (currentInteration > 0) { 
            if (this.state == State.Fighting ){
                for (int i = 1; i <=currentInteration; ++i) {
                    if (frameHandler != null) {
                        frameHandler.process(this.frameCount);
                    }

                    this.defenceArmy.PreInit();
                    this.attackArmy.PreInit();

                    this.defenceArmy.Pretreat();
                    this.attackArmy.Pretreat();
                    
                    this.defenceArmy.Update();
                    this.attackArmy.Update();
                    
                    this.defenceArmy.LateUpdate();
                    this.attackArmy.LateUpdate();
                    
                    //-- If only one army is not empty, the battle finishes and the army is the winner.
                    Army winArmy = null;
                    boolean hasLeftCount = false;
                    
                    if (!this.defenceArmy.IsWarriorsEmpty()) {
                        hasLeftCount = true ;
                        winArmy = this.defenceArmy; 
                    }
                    
                    if (!this.attackArmy.IsWarriorsEmpty()){ 
                        hasLeftCount = true;
                        if (winArmy!=null) { 
                            winArmy = null;
                        } else { 
                            winArmy = this.attackArmy;
                        }
                    }
                    
                    //-- all army is finished
                    if (!hasLeftCount) {
                        winArmy = this.defenceArmy;
                    }
    
                    if (winArmy != null) {
                        this.Finish(winArmy);
                    } else {
                        this.frameCount = this.frameCount + 1;
                        this.pathSimuLator.Update();
                    }
                }
            }
        }
        
        this.previousUpdatedTime = BattleHelper.FixedFrameTime * interation;
        this.timeNotCounted = totalTime - this.previousUpdatedTime;
        //PrintBattleResult();
    }
    
    public void Finish(Army army) {
        if (this.state == State.Fighting){ 
            this.state = State.Finished;
            this.winArmy = army;
            this.winArmy.Win();
            
            //--battle finish call back
            this.onFinished.Handle();
        }
    }

    public boolean IsAttackWin() {
        return this.state == State.Finished && this.winArmy == this.attackArmy;
    }
    
    public Army GetAttackArmy() {
        return this.attackArmy;
    }
    
    public Army GetDefenceArmy() {
        return this.defenceArmy;
    }
    
    public void Clear() {
        this.previousUpdatedTime = 0;
        this.timeNotCounted = 0;
        this.frameCount = 0;
        this.itemId = 0;
        this.winArmy = null;
        
        this.defenceArmy.Clear();
        this.attackArmy.Clear();
        
        this.state = State.NotStart;
        
        this.user2Techs = new TreeMap<>();
        this.user2MiscSpellTechs = new TreeMap<>();
        this.users = new TreeMap<>();
        this.titans = new TreeMap<>();
        this.warPlanes = new TreeMap<>();
        this.armors = new TreeMap<>();
        //Todo this.user2Count = {}  似乎没有在别的地方被引用过
        
        this.pathSimuLator.Clear();
        this.battleRandom.Reset(null);
    }
    
    
    public boolean IsNotStart() {
        return this.state == State.NotStart;
    }
    
    public boolean IsPrepare() {
        return this.state == State.Prepare;
    }
    
    public boolean IsFighting() {
        return this.state == State.Fighting;
    }
    
    public boolean IsFinished() {
        return this.state == State.Finished;
    }
    
    public double GetPrepareLeftTime() {
        if (this.IsPrepare()) {
            return BattleHelper.FixedFrameTime * (BattleHelper.PrepareCount - this.frameCount);
        }
        return 0;
    }
    
    public void AddWarriorToBattle(Warrior warrior) {
        this.onAddWarrior.Handle(warrior);
    }
    
    public double GetElapsedTime() {
        return this.frameCount * BattleHelper.FixedFrameTime;
    }

    public void ClearDebugFile() {
        try {
            FileWriter f = new FileWriter("test_java.txt");
            f.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void PrintDebugStringToFile(String content) {
        try {
            FileWriter f = new FileWriter("test_java.txt", true);
            f.write(content);
            f.flush();
            f.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void PrintBattleResult() {
        try {
            if (this.frameCount < 150) {
                return;
            }
            if (this.frameCount == 150) {
                this.ClearDebugFile();
            }
            if (this.lastPrintFrame != this.frameCount) {
                StringBuilder sb = new StringBuilder("Lua Battle Data Begin: ").append(this.frameCount).append("\n");
                sb.append(this.defenceArmy.BattleResultToString());
                sb.append(this.attackArmy.BattleResultToString());
                sb.append("Lua Battle Data End\n\n");
                PrintDebugStringToFile(sb.toString());
                this.lastPrintFrame = this.frameCount;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void PrintPathResult(PathSimulator simulator, int fromIndex, int targetIndex, List<Integer> result) {
        StringBuilder sb = new StringBuilder();
        sb.append("from ").append(fromIndex).append(" to ").append(targetIndex).append(":");
        sb.append(toXYDebugString(simulator, fromIndex)).append(",");
        for (int index : result) {
            sb.append(toXYDebugString(simulator, index)).append(",");
        }
        sb.append("\n");
        PrintDebugStringToFile(sb.toString());
    }

    public String toXYDebugString(PathSimulator simulator, int index) {
        int[] xy = simulator.GetLeftTop(index);
        return "(" + xy[0] + "," + xy[1] + ")";
    }
}
