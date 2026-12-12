package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SkillEffectTargetType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.TowerEffectGid;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.WarriorType2Map;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper.WarriorData;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleTechs.BattleEffectGid;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierActiveSkillConfig.SoldierActiveSkill;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.GVGSpell.GVGSpellBase;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.OccupiedWarSpell.OccupiedWarSpellBase;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.SurvivalSpell.SurvivalSpellBase;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.TKSpell.TKSpellBase;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.GidPlayerData;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.UnitData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public strictfp class Army {

    public static enum ArmyState implements GameEnum {
        Fighting(1), Win(2);
        static {
            IdEnum.check(ArmyState.class);
        }
    
        private final int id;
    
        private ArmyState(int id) {
            this.id = id;
        }
    
        @Override
        public int id() {
            return this.id;
        }
    }

    public strictfp static class TowerExecuteData {
        public TowerSpell towerSpell;
        public double x;
        public double y;

        private TowerExecuteData(TowerSpell towerSpell, double x, double y) {
            this.towerSpell = towerSpell;
            this.x = x;
            this.y = y;
        }
    }

    public strictfp static class TowerRecord {
        public int frameCount;
        public int gid;
        public double x;
        public double y;

        public TowerRecord(int frameCount, int gid, double x, double y) {
            this.frameCount = frameCount;
            this.gid = gid;
            this.x = x;
            this.y = y;
        }
    }

    public BattleManager battleManager;

    public boolean isAttackSide;
    public int userCount;
    public double population;
    public double power;
    public Army targetArmy;
    public List<Warrior> warriors;
    public TreeMap<Integer, TowerSpell> towerSpells;
    public boolean autoTowerSpell;
    public List<TowerExecuteData> towerExecutes;
    public List<TowerRecord> towerRecords;
    public ArmyState state;
    public long sourceId;
    public Double criticalRate;
    public boolean isDirtyAdd = false;
    public TreeMap<DWarriorType, TitanAttack> titan2Attacks;
    public WarPlaneAttack warPlane2Attacks;
    public double damageToRate = 0;
    public double damageFromRate = 0;

    public boolean endDeath = false;

    public List<GVGSpellBase> gvgSpells = null;
    public long gvgUserId;
    public long tkUserId;
    public List<Integer> gvgSpellGids = null;

    public List<TKSpellBase> tkSpells = null;
    public List<Integer> tkSpellGids = null;
    public List<SurvivalSpellBase> survivalSpells = null;
    public List<OccupiedWarSpellBase> occupiedWarSpells = null;

    public TreeMap<Integer, Warrior> type2Titan = null;
    
    public TreeMap<Integer, Double> subDamageRate2Warrior;
    
    public double subEnemyAttackForNT;
    public double subEnemyDefenceForNT;
    public double addDamageToForNT;

    public double single_refDamageRate;
    public double single_addDamageRate;
    public WarriorType2Map addAttackRate2Type;
    public double single_damageImmunityRate;	// --单对单 伤害免疫
    public boolean silenceSpell;

    public ArmySorter sorter;
    public List<OnWarriorChangeHandle> onWarriorChange;
    
    public Map<Integer, ArmyMiscSpell> miscSpells = null;
    public Map<Integer, Boolean> miscSpellsDone = null;

    public ArmyMiscSpell miscSpell_TwoAttack = null;
    public ArmyMiscSpell miscSpell_4SubDamage = null;

    public ArmyMiscSpell miscSpell_50397452 = null;

    public ArmyMiscSpell miscSpell_50397456 = null;
    public ArmyMiscSpell miscSpell_50397457 = null;
    public ArmyMiscSpell miscSpell_50462916 = null;
    public ArmyMiscSpell miscSpell_50397458 = null;
    public ArmyMiscSpell miscSpell_50462920 = null;
    public ArmyMiscSpell miscSpell_50397494 = null;

    public Map<Integer, ArmyMiscSpell> miscUpdateSpells = null;

    public int inheritCount; //-- 传承之力次数
    public int focusCount; //-- 集群攻击次数
    public int stormItemCount; //-- 能量风暴次数
    public boolean isMirrorArmy;

    public Map<Integer,Double> towerTechs;
    public Long survivalUserId;

    public static interface OnWarriorChangeHandle {
        void execute(Warrior warrior);
    }
    
    public Army(BattleManager battleManager, boolean isAttackSide) {
        this.battleManager = battleManager;
        this.warriors = new ArrayList<>();
        this.userCount = 0;

        this.isAttackSide = isAttackSide;
        this.titan2Attacks=new TreeMap<>();
        this.warPlane2Attacks = new WarPlaneAttack(0, new TreeMap<>());

        this.damageToRate = 0;
        this.damageFromRate = 0;


        this.population = 0;
        this.power = 0;
        this.type2Titan = new TreeMap<>();

        this.subDamageRate2Warrior = new TreeMap<>();
        
        this.subEnemyAttackForNT = 0;
        this.subEnemyDefenceForNT = 0;
        this.addDamageToForNT = 0;
        
        this.criticalRate = 0d;

        this.single_refDamageRate = 0; //           --单对单 反伤
        this.single_addDamageRate = 0; //              --单对单 加伤害
        this.addAttackRate2Type = new WarriorType2Map(false);
        this.single_damageImmunityRate = 0;		// --单对单 伤害免疫
        this.silenceSpell = false;
        this.sorter = new ArmySorter(this);

        this.onWarriorChange = new ArrayList<>();
    }

    public void AddTowerSpells(Map<Integer, Integer> towerTechs, List<Integer> towerSpells) {
        if (this.towerSpells != null) {    //--只处理一次
            return;
        }
        double attackBaseScale = 0;
        double cdBaseScale = 0;
        if (towerTechs != null) {
            attackBaseScale = towerTechs.getOrDefault(TowerEffectGid.TowerSpell_Attack.id(), 0);
            cdBaseScale = towerTechs.getOrDefault(TowerEffectGid.TowerSpell_CD.id(), 0);
        }
        attackBaseScale = attackBaseScale / 1000d;
        cdBaseScale = cdBaseScale / 1000d;

        for (int i = 0; i < towerSpells.size(); i += 2) { //lua下标从1开始
            int gid = towerSpells.get(i);
            int level = towerSpells.get(i + 1);
    
            if (this.towerSpells == null) {
                this.towerSpells = new TreeMap<>();
            }
            TowerSpell towerSpell = new TowerSpell(this, gid, level);
            this.towerSpells.put(gid, towerSpell);
            this.autoTowerSpell = true;

            double attackScale = 0;
            double cdScale = 0;
            if (towerTechs != null) {
                int[] effectGids = BattleGlobal.TowerGid2EffectGids.get(towerSpell.gid);
                attackScale = towerTechs.getOrDefault(effectGids[0], 0); //Lua下标从1开始
                cdScale = towerTechs.getOrDefault(effectGids[1], 0);
            }
            attackScale = attackScale / 1000d + attackBaseScale;
            cdScale = cdScale / 1000d + cdBaseScale;
    
            towerSpell.SetDamageScale(attackScale);
            towerSpell.SetCDScale(cdScale);
        }
    }

    public void SetAutoTowerSpell(boolean auto) {
        this.autoTowerSpell = auto;
    }

    public void PostSpellExecute(TowerSpell towerSpell, double x, double y) {
        if (this.towerExecutes == null) { 
            this.towerExecutes = new ArrayList<Army.TowerExecuteData>();
        }
        this.towerExecutes.add(new TowerExecuteData(towerSpell, x, y));
    }

    public void AddMiscSpellByTroop(BattleTroopData troop) {
        Map<Integer, Integer> spell2Values = this.battleManager.user2MiscSpellTechs.get(troop.userView.id);
        for (int gid : ArmyMiscSpell.GidArray.keySet()) {
            int v = spell2Values.getOrDefault(gid, 0);
            if (ArmyMiscSpell.CheckSpellValid(gid, this)) {
                this.AddMiscSpell(gid, v, troop.population);
            }
        }
    }

    public void AddMiscSpell(int effectGid, double effectData, double addPop) {
        if (this.miscSpells == null) {
            this.miscSpells = new TreeMap<>();
            this.miscSpellsDone = new TreeMap<>();
            this.miscUpdateSpells = new TreeMap<>();
        }

        if (this.miscSpellsDone.getOrDefault(effectGid, false)) {
            return;
        }

        ArmyMiscSpell miscSpell = this.miscSpells.get(effectGid);

        if (miscSpell == null && effectData == 0) {
            return;
        }

        if (miscSpell == null) {
            miscSpell = new ArmyMiscSpell(effectGid, this);
            this.miscSpells.put(effectGid, miscSpell);
            if (ArmyMiscSpell.IsUpdateAble(effectGid)) {
                this.miscUpdateSpells.put(effectGid, miscSpell);
            }
        }

        miscSpell.AddEffectData(effectData, addPop / this.population);
    }

    public void AddWarriorData(WarriorData data) {
        Warrior warrior = this.FindWarriorByType(data.type);
        if (warrior == null) {
            warrior = new Warrior(data, this);
            this.AddWarrior(warrior);
            this.WarriorHandle(warrior);
        } else {
            warrior.AddUnits(data, false);
        }
    
        this.UpdatePopulation();
    }
    
    public double UpdatePopulation() {
        this.population = 0;
        for (Warrior warrior : this.warriors) {
            this.population = this.population + warrior.population;
        }
        return this.population;
    }
    
    public void AddWarrior(Warrior warrior) {
        this.warriors.add(warrior);
        this.battleManager.AddWarriorToBattle(warrior);
    }

    private static volatile TreeMap<DWarriorType, int[]> TitanType2Attack = new TreeMap<DWarriorType, int[]>() {
        {
            put(DWarriorType.Titan_Bison, new int[] { BattleTechs.BattleEffectGid.Titan_Attack.id(), BattleTechs.BattleEffectGid.Titan_Bison_Attack.id() });
            put(DWarriorType.Titan_Empress, new int[] { BattleTechs.BattleEffectGid.Titan_Attack.id(), BattleTechs.BattleEffectGid.Titan_Empress_Attack.id() });
    }};

    public static class TitanUserAttack {
        public double attack;
        public double rate;

        public TitanUserAttack(double attack, double rate) {
            this.attack = attack;
            this.rate = rate;
        }
    }

    public static class TitanAttack {
        public double total;
        public TreeMap<Long, TitanUserAttack> user2Attack;

        public TitanAttack(double total, TreeMap<Long, TitanUserAttack> user2Attack) {
            this.total = total;
            this.user2Attack = user2Attack;
        }
    }

    public static class WarPlaneUserAttack {
        public double attack;
        public double rate;

        public WarPlaneUserAttack(double attack, double rate) {
            this.attack = attack;
            this.rate = rate;
        }
    }

    public static class WarPlaneAttack {
        public double total;
        public TreeMap<Long, WarPlaneUserAttack> user2Attack;

        public WarPlaneAttack(double total, TreeMap<Long, WarPlaneUserAttack> user2Attack) {
            this.total = total;
            this.user2Attack = user2Attack;
        }
    }

    public void UpdateTitanAttacks(long userId, Map<Integer, Integer> userTechs,TreeMap<DWarriorType, WarriorPBConfig> titanType2Configs) {
        /*
        if not TitanType2Attack then
            TitanType2Attack = {
                [DWarriorType.Titan_Bison] = {
                    BattleEffectGid.Titan_Attack, BattleEffectGid.Titan_Bison_Attack,
                },
    
                [DWarriorType.Titan_Empress] = {
                    BattleEffectGid.Titan_Attack, BattleEffectGid.Titan_Empress_Attack,
                },
            }
        end
        */
        //--计算科技 amount
        for (Entry<DWarriorType, WarriorPBConfig> entry: titanType2Configs.entrySet()) {
            DWarriorType wType = entry.getKey();
            WarriorPBConfig config = entry.getValue();
            if (!this.titan2Attacks.containsKey(wType)) {
                this.titan2Attacks.put(wType,new TitanAttack(0, new TreeMap<>()));
            }
    
            TitanUserAttack userId2Attack = new TitanUserAttack(config.attack, 0);
            this.titan2Attacks.get(wType).user2Attack.put(userId,userId2Attack);
    
            int[] checkAttackTech = TitanType2Attack.get(wType);
            for (int gid :checkAttackTech) {
                userId2Attack.attack = userId2Attack.attack + (userTechs.getOrDefault(gid, 0));
            }
    
            this.titan2Attacks.get(wType).total = this.titan2Attacks.get(wType).total + userId2Attack.attack;
        }
    
        for (TitanAttack v1:this.titan2Attacks.values()) {
            double total = v1.total;
            TreeMap<Long, TitanUserAttack> user2Attack = v1.user2Attack;
            for (TitanUserAttack v2 : user2Attack.values()) {
                v2.rate = v2.attack / total;
            }
        }
    }

    public double GetTitanAttackRate(long userId, DWarriorType warriorType) {
        return this.titan2Attacks.get(warriorType).user2Attack.get(userId).rate;
    }

    public TreeMap<DWarriorType, TreeMap<Long, TitanUserAttack>> GetTitanAttackRateData(TreeMap<Long, Integer> player2Levels) {
        TreeMap<DWarriorType, TreeMap<Long, TitanUserAttack>> titan2Attacks = new TreeMap<>();
        for (DWarriorType titanType : this.titan2Attacks.keySet()) {
            TreeMap<Long, TitanUserAttack> user2Attack = new TreeMap<>();
            for (long userId : player2Levels.keySet()) {
                if (this.titan2Attacks.get(titanType).user2Attack.containsKey(userId)) {
                    user2Attack.put(userId, this.titan2Attacks.get(titanType).user2Attack.get(userId));
                }
            }
            double totalAttack = 0d;
            for (TitanUserAttack v : user2Attack.values()) {
                totalAttack = totalAttack + v.attack;
            }
            for (TitanUserAttack v : user2Attack.values()) {
                v.rate = v.attack / totalAttack;
            }
            titan2Attacks.put(titanType, user2Attack);
        }
        return titan2Attacks;
    }


    public void UpdateWarPlaneAttacks(long userId, Map<Integer, Integer> userTechs, WarriorPBConfig warPlaneConfig) {
        WarPlaneUserAttack userId2Attack = new WarPlaneUserAttack(warPlaneConfig.attack + (userTechs.getOrDefault(BattleEffectGid.WarPlane_Attack.id(), 0)), 0);
        this.warPlane2Attacks.user2Attack.put(userId, userId2Attack);
        this.warPlane2Attacks.total = this.warPlane2Attacks.total + userId2Attack.attack;
        double total = this.warPlane2Attacks.total;
        TreeMap<Long, WarPlaneUserAttack> user2Attack = this.warPlane2Attacks.user2Attack;
        for (WarPlaneUserAttack v : user2Attack.values()) {
            v.rate = v.attack / total;
        }
    }

    public double GetWarPlaneAttackRate(long userId) {
        return this.warPlane2Attacks.user2Attack.get(userId).rate;
    }

    public TreeMap<Long, WarPlaneUserAttack> GetWarPlaneAttackRateData(TreeMap<Long, Integer> player2Levels) {
        TreeMap<Long, WarPlaneUserAttack> user2Attack = new TreeMap<>();
        for (long userId : player2Levels.keySet()) {
            user2Attack.put(userId, this.warPlane2Attacks.user2Attack.get(userId));
        }
        double totalAttack = 0d;
        for (WarPlaneUserAttack v : user2Attack.values()) {
            totalAttack = totalAttack + v.attack;
        }
        for (WarPlaneUserAttack v : user2Attack.values()) {
            v.rate = v.attack / totalAttack;
        }
        return user2Attack;
    }

    public void Clear() {
        this.warriors = new ArrayList<>();
        this.towerSpells = null;
        this.userCount = 0;
        this.towerRecords = null;
        this.towerExecutes = null;
        //this.towerReplays = null; 和客户端确认似乎没有引用
        this.population = 0;
        this.criticalRate = 0d;
        this.miscSpells = null;
        this.miscSpellsDone = null;
        this.miscUpdateSpells = null;

        this.miscSpell_TwoAttack = null;
        this.miscSpell_4SubDamage = null;
        this.miscSpell_50397452 = null;
        this.miscSpell_50397456 = null;
        this.miscSpell_50397457 = null;
        this.miscSpell_50462916 = null;
        this.miscSpell_50397458 = null;
        this.miscSpell_50462920 = null;
        this.miscSpell_50397494 = null;

        this.gvgSpellGids = null;
        this.gvgSpells = null;
        this.tkSpellGids = null;
        this.tkSpells = null;
        this.survivalSpells = null;
        this.occupiedWarSpells = null;

        this.titan2Attacks = new TreeMap<>();
        this.warPlane2Attacks = new WarPlaneAttack(0, new TreeMap<>());

        this.damageToRate = 0;
        this.damageFromRate = 0;

        //--sub damage for warrior
        this.subDamageRate2Warrior = new TreeMap<>();

        this.subEnemyAttackForNT = 0;
        this.subEnemyDefenceForNT = 0;
        this.addDamageToForNT = 0;

        this.single_refDamageRate = 0; //           --单对单 反伤
        this.single_addDamageRate = 0; //               --单对单 加伤害
        this.addAttackRate2Type.Reset();
        this.single_damageImmunityRate = 0; //		--单对单 伤害免疫
        this.silenceSpell = false;
        this.type2Titan = new TreeMap<>();
        this.onWarriorChange = new ArrayList<>();
    }
    
    public void StartFight() {
        this.state = ArmyState.Fighting;

        this.sorter.Reset();
        for (Warrior warrior : this.warriors) {
            this.power = this.power + warrior.power;
            this.sorter.InsertWarrior(warrior);
        }
        this.sorter.needSort = false;
    }
    
    public void InitGVGSpells(List<Integer> specialSpell) {
        if (specialSpell != null && specialSpell.size() > 0) {
            this.gvgSpellGids.add(specialSpell.get(0));
        }
        List<GVGSpellBase> spells = GVGSpell.CreateGVGSpells(this.gvgSpellGids, this.gvgUserId, this, BattleConfigManager.GetGVGSpellConfigs(), specialSpell != null ? specialSpell.get(1) : 0);
        if (spells.size() > 0) {
            this.gvgSpells = spells;
        }
    }

    public void InitTKSpells(Integer inheritCount, Integer focusCount, Integer stormItemCount, List<Integer> specialSpell) {
        this.inheritCount = inheritCount != null ? inheritCount : 0;//-- 传承之力次数
        this.focusCount = focusCount != null ? focusCount : 0;//-- 集群攻击次数
        this.stormItemCount = stormItemCount != null ? stormItemCount : 0;//-- 能量风暴次数
        if (specialSpell != null && specialSpell.size() > 0) {
            this.tkSpellGids.add(specialSpell.get(0));
        }
        List<TKSpellBase> spells = TKSpell.CreateTKSpells(this.tkSpellGids, this.tkUserId, this, BattleConfigManager.GetTKSpellConfigs(), specialSpell != null ? specialSpell.get(1) : 0);
        if (spells.size() > 0) {
            this.tkSpells = spells;
        }
    }

    public void InitSurvivalSpells(long userId, List<Integer> spellGids) {
        this.survivalUserId = userId;
        List<SurvivalSpellBase> spells = SurvivalSpell.CreateSurvivalSpells(spellGids, this.survivalUserId, this, BattleConfigManager.GetSurvivalSpellConfigs());
        if (spells.size() > 0) {
            this.survivalSpells = spells;
        }
    }

    public void AddOccupiedWarSpells(long userId, List<Integer> buffGid, List<Integer> spellGids, List<BattleTroopWarriorData> battleData_warrs) {
        if (this.occupiedWarSpells == null) {
            this.occupiedWarSpells = new ArrayList<>();
        }
        OccupiedWarSpell.CreateOccupiedWarSpells(buffGid, spellGids, userId, this, BattleConfigManager.GetOccupiedWarSpellConfigs(), battleData_warrs);
    }

    public double UpdatePower() {
        this.power = 0;
        
        for (Warrior warrior : this.warriors) {
            this.power = this.power + warrior.power;
        }
        return this.power;
    }

    public Warrior GetNearestTarget(Warrior source) {
        double distance = -1;
        Warrior result = null;
        Army targetArmy = this.targetArmy;
        
        if (targetArmy.warriors.size() == 1) { 
            result = targetArmy.warriors.get(0); //lua下标从1开始
//            if (this.IsMissFront2WarPlane(source, result)) {
//                result = null;
//            }
            source.onlyOneTarget = true;
        } else {
            if (source.onlyOneTarget) { 
                source.onlyOneTarget = false;
                source.agent.extendRange = null;
            }
            for (Warrior target: targetArmy.warriors) {
                if (source.banTarget != target) { //--and not self:IsMissFront2WarPlane(source, target) then
                    double disX, disY;
                    {
                        double[] xy = source.GetDistance(target);
                        disX = xy[0]; disY = xy[1];
                    }
                    if (distance == -1 || disX + disY < distance) { 
                        result = target;
                        distance = disX + disY;
                    } 
                }
            }
        } 
        return result;
    }

    public boolean IsMissFront2WarPlane(Warrior source, Warrior target, Integer cdFrame) {
        return (cdFrame == null || cdFrame > 0) && DWarriorType.IsMissFrontWarrior(source.wtype) && DWarriorType.IsWarPlane(target.wtype);
    }

    public Warrior GetRandomTarget() {
        return this.warriors.get(this.battleManager.battleRandom.RandomInt(this.warriors.size()) - 1); //Lua下标从1开始，Java这边需要-1
    }

    public List<Warrior> GetRandomTargetByCount(int count, boolean titanPrefer) {
        List<Warrior> result = new ArrayList<>();
        int warriorCount = this.warriors.size();

        if (warriorCount <= count) {
            for (Warrior v : this.warriors) {
                result.add(v);
            }
        } else {
            boolean needReplace = titanPrefer;
            Double index = null;
            double margin = (double) warriorCount / count;

            for (int i = 1; i <= count; i++) {
                if (index == null) {
                    index = (double) this.battleManager.battleRandom.RandomInt(warriorCount);
                } else {
                    index = index + margin;
                    if (index >= warriorCount + 1) {
                        index = index - warriorCount;
                    }
                }
                Warrior target = this.warriors.get(index.intValue() - 1); //Lua下标从1开始，Java这边需要-1
                if (needReplace && DWarriorType.IsTitan(target.wtype)) {
                    needReplace = false;
                }
                result.add(target);
            }

            if (needReplace) {
                if (this.battleManager.battleRandom.Random(0.5)) {
                    Warrior titan = this.type2Titan.get(DWarriorType.Titan_Bison.id()) != null ? this.type2Titan.get(DWarriorType.Titan_Bison.id()) : this.type2Titan.get(DWarriorType.Titan_Empress.id());
                    if (titan != null) {
                        result.set(0, titan);
                    }
                } else {
                    Warrior titan = this.type2Titan.get(DWarriorType.Titan_Empress.id()) != null ? this.type2Titan.get(DWarriorType.Titan_Empress.id()) : this.type2Titan.get(DWarriorType.Titan_Bison.id());
                    if (titan != null) {
                        result.set(0, titan);
                    }
                }
            }
        }
        return result;
    }

    public Warrior GetAttRangeRandom(Warrior source, double factor) {
        double distance = source.attackRange * factor;
        Army targetArmy = this.targetArmy;
        Warrior result = null;

        if (targetArmy.warriors.size() == 1) {
            result = targetArmy.warriors.get(0);
            source.onlyOneTarget = true;
        } else {
            List<Warrior> warriors = new ArrayList<>();
            if (source.onlyOneTarget) {
                source.onlyOneTarget = false;
                source.agent.extendRange = null;
            }
            for (Warrior target : targetArmy.warriors) {
                if (source.banTarget != target) {
                    double[] dis = source.GetDistance(target);
                    double disX = dis[0];
                    double disY = dis[1];
                    if (disX + disY < distance) {
                        warriors.add(target);
                    }
                }
            }

            if (warriors.size() == 0) {
                List<Warrior> tempWarriors = new ArrayList<>();
                for (Warrior target : targetArmy.warriors) {
                    if (target.isTitan) {
                        tempWarriors.add(target);
                    } else {
                        warriors.add(target);
                    }
                }
                if (warriors.size() == 0) {
                    warriors = tempWarriors;
                }
            }

            result = warriors.get(this.battleManager.battleRandom.RandomInt(warriors.size()) - 1);
        }

        return result;
    }

    public TreeMap<SkillEffectTargetType, List<Warrior>> GetTargetsForSkill(Warrior source, SoldierActiveSkill skillConfig, Warrior attackTarget) {
        TreeMap<SkillEffectTargetType, List<Warrior>> result = new TreeMap<>();
        for (SkillEffectTargetType targetType : skillConfig.targetTypes.keySet()) {
            List<Warrior> targets = this.GetTargetsByType(source, targetType, attackTarget);
            if (targets.size() > 0) {
                result.put(targetType, targets);
            }
        }

        return result;
    }

    private double getSkillRangeFactor(DWarriorType dWarriorType) {
        if (dWarriorType == DWarriorType.TeslaMan) {
            return 3;
        }
        return 2;
    }

    public List<Warrior> GetTargetsByType(Warrior source, SkillEffectTargetType targetType, Warrior attackTarget) {
        List<Warrior> warriors = null;

        if (SkillEffectTargetType.Ally == targetType || SkillEffectTargetType.AllyAll == targetType) {
            warriors = this.warriors;
        } else if (SkillEffectTargetType.Enemy == targetType || SkillEffectTargetType.EnemyAll == targetType) {
            warriors = this.targetArmy.warriors;
    
        } else if (SkillEffectTargetType.Self == targetType) {
            warriors = new ArrayList<>();
            warriors.add(source);
        } else if (SkillEffectTargetType.Attackee == targetType) {
            warriors = new ArrayList<>();
            if (attackTarget != null) {
                warriors.add(attackTarget);
            }
        }
        
        if (SkillEffectTargetType.EnemyAll == targetType || SkillEffectTargetType.AllyAll == targetType) {
            return warriors;
        } else {
            List<Warrior> result = new ArrayList<>();
            double skillRange = getSkillRangeFactor(source.wtype);// SkillRangeFactor[source.wtype] or SkillRangeFactor.default
            for (Warrior target : warriors) {
                //-- 技能范围为攻击距离2倍                
                if (source.IsTargetValid(target, skillRange)) {
                    result.add(target);
                }
            }
            return result;
        }
    }

    public List<Warrior> GetTargetsInRange(double centerX, double centerY, double range, Warrior excludeTarget) {
        List<Warrior> result = new ArrayList<>();
        for (Warrior warrior : this.warriors) {
            if (warrior != excludeTarget) {
                double distance = warrior.GetDistanceXY(centerX, centerY);
                if (distance < range + 0.5d) {
                    result.add(warrior);
                }
            }

        }

        return result;
    }

    public void EndDeath() {
        this.endDeath = true;
    }

    public void Win() {
        this.state = ArmyState.Win;

        if (this.endDeath) {
            for (Warrior warrior : this.warriors) {
                warrior.StartDie();
            }
        } else {
            for (Warrior warrior : this.warriors) {
                warrior.Win();
            }
        }
    }

    public void PreInit() {
        if (this.state == ArmyState.Fighting) {
            this.subEnemyAttackForNT = 0;
            this.subEnemyDefenceForNT = 0;
            this.addDamageToForNT = 0;
            this.criticalRate = 0d;

            this.single_refDamageRate = 0; // --单对单 反伤
            this.single_addDamageRate = 0; //     --单对单 加伤害
            this.addAttackRate2Type.Reset();
            this.single_damageImmunityRate = 0; //		--单对单 伤害免疫
        }
    }

    public void Pretreat() {
        if (this.state == ArmyState.Fighting) {
            if (this.miscUpdateSpells != null) {
                List<Integer> removedGids = new ArrayList<>();
                miscUpdateSpells.forEach((gid, v) -> {
                    if (v.Update()) {
                        removedGids.add(gid); //Lua里面设置table的value为nil就表示删除, Java不能在遍历里面做删除操作
                    }
                });
                for (Integer gid : removedGids) {
                    miscSpells.remove(gid);
                    miscUpdateSpells.remove(gid);
                }
            }

            this.UpdateGVGSpells();
            this.UpdateTKSpells();
            this.UpdateSurvivalSpells();
            this.UpdateOccupiedSpells();
        }
    }

    public void Update() {
        if (this.state == ArmyState.Fighting) {
            for (int i = this.warriors.size() - 1; i >= 0; --i) { //Lua下标从1开始
                Warrior warrior = this.warriors.get(i);
                warrior.Update();
            }

            //--tower spells
            if (this.towerSpells != null) {
                for (TowerSpell v : this.towerSpells.values()) {
                    v.Update();
                }
            }
        }
    }

    public void UpdateGVGSpells() {
        if (this.gvgSpells != null) {
            for (int i = this.gvgSpells.size() - 1; i >= 0; --i) { //Lua下标从1开始
                GVGSpellBase spell = this.gvgSpells.get(i);
                spell.Update();
                if (spell.finished) {
                    this.gvgSpells.remove(i);
                }
            }
        }
    }

    public void UpdateTKSpells() {
        if (this.tkSpells != null) {
            for (int i = this.tkSpells.size() - 1; i >= 0; --i) {
                TKSpellBase spell = this.tkSpells.get(i);
                spell.Update();
                if (spell.finished) {
                    this.tkSpells.remove(i);
                }
            }
        }
    }

    public void UpdateSurvivalSpells() {
        if (this.survivalSpells != null) {
            for (int i = this.survivalSpells.size() - 1; i >= 0; i--) {
                SurvivalSpellBase spell = this.survivalSpells.get(i);
                spell.Update();
                if (spell.finished) {
                    this.survivalSpells.remove(i);
                }
            }
        }
    }

    public void UpdateOccupiedSpells() {
        if (this.occupiedWarSpells != null) {
            for (int i = this.occupiedWarSpells.size() - 1; i >= 0; i--) {
                OccupiedWarSpellBase spell = this.occupiedWarSpells.get(i);
                spell.Update();
                if (spell.finished) {
                    this.occupiedWarSpells.remove(i);
                }
            }
        }
    }

    public void LateUpdate() {
        this.power = 0;
        this.population = 0;
    
        if (this.state == ArmyState.Fighting) {
            this.sorter.Update();
            boolean needSort = this.sorter.needSort;

            for (int i = this.warriors.size() - 1; i >=0; --i) { //Lua下标从1开始
                Warrior warrior = warriors.get(i);
                warrior.LateUpdate();
    
                if (!warrior.IsFighting()) {
                    this.warriors.remove(i);
                } else { 
                    this.power = this.power + warrior.power;
                    this.population = this.population + warrior.population;
                    if (needSort) {
                        this.sorter.InsertWarrior(warrior);
                    }
                }
                this.sorter.needSort = false;
            }
            
            if (this.towerExecutes != null) { 
                int frameCount = this.battleManager.frameCount;
                for (TowerExecuteData v: this.towerExecutes) {
                    v.towerSpell.Execute(v.x, v.y);
                    if (this.towerRecords != null) {
                        towerRecords.add(new TowerRecord(frameCount, v.towerSpell.gid, v.x, v.y));
                    }
                }
                this.towerExecutes = new ArrayList<>();
            }
        }
    }
    
    public boolean IsAttackSide() { 
        return this.isAttackSide;
    }
    
    public boolean IsWarriorsEmpty() {
        return this.warriors.size() == 0;
    }
    
    public Warrior FindWarriorByType(DWarriorType type) {
        for (Warrior warrior : this.warriors) {
            if (type == warrior.wtype) {
                return warrior;
            }
        }
        return null;
    }
    
    public boolean IsPlayerIn(long sourceId) {
        for (Warrior warrior : this.warriors) {
            if (warrior.IsPlayerIn(sourceId)) {
                return true;
            }
        }
        return false;
    }
    
    public List<UnitData> RetreatPlayer(long sourceId) {
        List<UnitData> result = new ArrayList<>();
        for (Warrior warrior : this.warriors) {
            UnitData retreatItem = warrior.RetreatPlayer(sourceId);
            if (retreatItem != null) {
                result.add(retreatItem);
            }
        }
        
        if (result.size() > 0) {
            this.userCount = this.userCount - 1;
        }
        return result;
    }
    
    public void RefreshAfterTroopAdd() {
        if (this.isDirtyAdd) {
            this.isDirtyAdd = false;
            Map<Long, Double> popRates = this.RefreshPlayerPopRate();

            for (Warrior warrior : this.warriors) {
                if (warrior.isTitan) {
                    for (TitanSpell spell : warrior.titanSpells.values()) {
                        spell.RefreshByPopRate(popRates);
                    }
                }
            }
        }
    }

    public Map<Long, Double> RefreshPlayerPopRate() {
        Map<Long, Double> player2PopCount = new HashMap<>();
        double totalPop = 0d;
        for (Warrior warrior:this.warriors) {
            for (GidPlayerData v :warrior.gidPlayerDatas){
                for (Entry<Long, Double> entry: v.datas.entrySet()) {
                    long playerId = entry.getKey();
                    double count = entry.getValue();
                    /*
                    if (!player2PopCount.containsKey(playerId)) {
                        player2PopCount.put(playerId, 0d);
                    }
                     */
                    double popCount = warrior.config.population * count;
                    player2PopCount.put(playerId, player2PopCount.getOrDefault(playerId,0d) + popCount);
                    totalPop = totalPop + popCount;
                }
            }
        }

        final double totalPopFinal = totalPop;
        player2PopCount.replaceAll((k,v)-> v/totalPopFinal);
        return player2PopCount;
        /*
        TreeMap<Long, Double> result = new TreeMap<>();
        for (Entry<Long, Double> entry : player2PopCount.entrySet()) {
            long id = entry.getKey();
            double popCount = entry.getValue();
            result.put(id, popCount / totalPop);
        }
        return result;
         */
    }

    public double GetLeftBossHp() {
        for (Warrior warrior : this.warriors) {
            if (DWarriorType.IsBoss_Worm(warrior.wtype)
                    || warrior.wtype == DWarriorType.Boss_Dragon
                    || warrior.wtype == DWarriorType.Boss_Terr
                    || warrior.wtype == DWarriorType.Boss_ZombieKing
                    || warrior.wtype == DWarriorType.Boss_Alli
                    || warrior.wtype == DWarriorType.Boss_Buster
                    || DWarriorType.IsBoss_Daily(warrior.wtype)) {

                return warrior.count;
            }
        }
        return 0;
    }

    /**
     * 这个是对数字做正则化处理
     * 
     * 当Lua和Java都统一使用如下指令时候 String.format("%14.13e", d);
     * 
     * Java的结果 6.7543282170031e+06
     * 
     * Luajit的结果 6.7543282170031e+06
     * 
     * Lua 5.1的结果 6.7543282170031e+006
     *
     * 一般本机执行用Lua5.1 ， 所以为了兼容Java做了增加0的操作，如果需要在服务器上进行比较测试，那么需要把增加的0去掉
     * 
     */
    private static String myFormat(Double dd) {
        if (dd == null) {
            return "nil";
        } else {
            double d = dd.doubleValue();
            if (d == 0) {
                return "0";
            }
            if (d == Math.floor(d)) {
                return new Double(d).longValue() + "";
            }
            String result = String.format("%14.10e", d);
            int index = result.indexOf("e+");
            if (result.length() - index == 4) {
                return result.replace("e+", "e+0");
            }

            index = result.indexOf("e-");
            if (result.length() - index == 4) {
                return result.replace("e-", "e-0");
            } else {
                return result;
            }
        }
    }

    private static String myFormatTable(String name, Map tableData) {
        if (tableData != null) {
            StringBuilder result = new StringBuilder();
            for (Object key : tableData.keySet()) {
                Double value = (Double) tableData.get(key);
                String keyStr = key.toString();
                if (key instanceof GameEnum) {
                    keyStr = ((GameEnum) key).id() + "";
                }
                result.append(name).append(" key:").append(keyStr).append(",value:").append(myFormat(value)).append("\n");
            }
            return result.toString() + "\n";
        } else {
            return name + " null\n\n";
        }
    }

    public String BattleResultToString() {
        StringBuilder result = new StringBuilder("Army Data : ").append(this.isAttackSide).append("\n");
        for (Warrior warrior : this.warriors) {
            result.append("Warrior Data : ").append(warrior.wtype.id()).append(" , count : ").append(myFormat(warrior.count))
                    .append(" , x : ").append(myFormat(warrior.x))
                    .append(" , y : ").append(myFormat(warrior.y))
                    .append(" , state : ").append(warrior.state.id())
                    .append(" , shield : ").append(myFormat(warrior.shield))
                    .append(" , hp : ").append(myFormat(warrior.hp))
                    //.append(" , singleDefence : ").append(formatDouble(warrior.singleDefence))
                    .append("\n");
            result.append(String.format("buff_speed=%s,buff_attack=%s,buff_damageResist=%s,buff_defence=%s,buff_hp=%s\n", myFormat(warrior.buff_speed),
                    myFormat(warrior.buff_attack), myFormat(warrior.buff_damageResist), myFormat(warrior.buff_defence),
                    myFormat(warrior.buff_hp)));
            
            result.append(String.format("attack=%s,defence=%s,titanPveTotalRate=%s,warPlanePveTotalRate=%s,singleAttack=%s,singleDefence=%s,shieldDamageRatio=%s\n", myFormat(warrior.attack),
                    myFormat(warrior.defence), myFormat(warrior.titanPveTotalRate), myFormat(warrior.warPlanePveTotalRate), myFormat(warrior.singleAttack), myFormat(warrior.singleDefence),
                    myFormat(warrior.shieldDamageRatio)));

            //result.append(myFormatTable("damageRatioOnRegions", warrior.damageRatioOnRegions));
            result.append(myFormatTable("damageRatioOnRows", warrior.damageRatioOnRows));

            //result.append(String.format("gvg_refDamageRate=%s,gvg_damageRate=%s,gvg_subDamageRate=%s\n\n", myFormat(warrior.gvg_refDamageRate), myFormat(warrior.gvg_damageRate), myFormat(warrior.gvg_subDamageRate)));

            result.append(myFormatTable("singleAttack2Types", warrior.singleAttack2Types));
            result.append(myFormatTable("singleDefence2Types", warrior.singleDefence2Types));
            result.append(myFormatTable("attack2Types", warrior.attack2Types));
            result.append(myFormatTable("defence2Types", warrior.defence2Types));
            
            if (warrior.gidPlayerDatas != null) {
                for (GidPlayerData data : warrior.gidPlayerDatas) {
                    result.append("gidPlayerDatas gid : ").append(data.gid).append(" , level : ").append(data.level).append(" , count : ")
                            .append(myFormat(data.count)).append(" , attack : ").append(myFormat(data.attack)).append("\n");
                }
            }
            if (warrior.effectTargets != null) {
                result.append("effectTargets: ");
                for (List<Warrior> warriors : warrior.effectTargets) {
                    for (Warrior w : warriors) {
                        result.append(w.wtype.id()).append(",");
                    }
                    result.append(";");
                }
                result.append("\n");
            }
            result.append("\n");
        }

        if (this.towerSpells != null) {
            for (TowerSpell spell : this.towerSpells.values()) {
                result.append("TowerSpell gid=").append(spell.gid).append(", level=").append(spell.level).append(", damage=").append(myFormat(spell.damage))
                        .append("\n");
            }
        }
        result.append("Army Data : End\n");
        result.append("battleRandom: " + myFormat((double) this.battleManager.battleRandom.result) + "\n");
        return result.toString();
    }

    public double GetWarriorLeftHpRate(DWarriorType type) {
        for (Warrior warrior: this.warriors) {
            if (warrior.wtype == type) {
                return warrior.hp / warrior.totalHp;
            }
        }
    
        return 0;
    }
    
    public OnWarriorChangeHandle AddWarriorHandles(OnWarriorChangeHandle func) {
        if (func != null) {
            this.onWarriorChange.add(func);
        }
        return func;
    }
    
    public void RemoveWarriorHandles(OnWarriorChangeHandle func) {
        if (this.onWarriorChange != null) {
            this.onWarriorChange.remove(func);
        }
    }

    public void WarriorHandle(Warrior warrior) {
        for (OnWarriorChangeHandle func : this.onWarriorChange) {
            func.execute(warrior);
        }
    }
}
