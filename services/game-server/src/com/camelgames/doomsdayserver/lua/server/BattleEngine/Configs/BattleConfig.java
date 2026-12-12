package com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.DefenceTowerSpellConf;
import com.camelgames.doomsdayserver.configs.DefenceTowerSpellConf.DefenceTowerSpellLevelConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.HeroActiveSkillConf;
import com.camelgames.doomsdayserver.configs.WarriorAddSkillConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.ZombieSoliderSkillConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKItemConf;
import com.camelgames.doomsdayserver.configs.valleywar.GvgItemConf;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierPropertyType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRegion;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRow;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierPassiveSkillConfig.SoldierPassiveSkill;
import com.camelgames.doomsdayserver.lua.server.Utils.GIDHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public strictfp class BattleConfig {

    public strictfp static class SideRatios {
        public TreeMap<SoldierPropertyType, Double> attack;
        public TreeMap<SoldierPropertyType, Double> defend;
    }

    public strictfp static class WarriorPBConfig {
        public double hp;
        public double power;
        public double attackCD;
        public double attackDo;
        public double doFrame;
        public double totalFrame;
        public int population;
        public boolean canCure;
        public int battleRow;
        public int buildingLevel;
        public DWarriorType wtype;
        public int recruitTime;
        public int level;
        public List<Reward> costData; //可以干掉
        public List<Integer> needTech;
        public int recruitBuilding;
        public SoldierRegion region;
        public double attack;
        public double defence;
        public int unkeep;
        public int load;
        public double weaponSpeed;
        public double attackRange;
        public int gid;
        public double moveSpeed;
        public double battleSpeed;
        public int rank;
        public List<Integer> skills;
        public int order;
        public int fluidCost;
        public TreeMap<Integer, Integer> costGlory = new TreeMap<Integer, Integer>();

        public TreeMap<SoldierPropertyType, Double> propertyRatios;
        public SideRatios sideRatios;

        public TreeMap<SoldierRegion, Double> damageRatioOnRegions;
        public TreeMap<SoldierRow, Double> damageRatioOnRows;
        public List<Integer> updateSpells;

        public double shieldDamageRatio;

        public void FromMp(WarriorConf mp, SoldierPassiveSkillConfig passiveSkills) {
            this.hp = mp.getHp();
            this.power = mp.getPower();
            this.attackCD = mp.getAttackCD();
            this.attackDo = mp.getAttackDo();
            this.doFrame = Math.floor(this.attackDo / BattleHelper.FixedFrameTime) + 1;
            this.totalFrame = Math.floor(this.attackCD / BattleHelper.FixedFrameTime);
            this.population = mp.getPopulation();
            this.canCure = mp.isCanCure();
            this.battleRow = mp.getBattleRow();
            this.buildingLevel = mp.getBuildingLevel();
            this.wtype = IdEnum.get(DWarriorType.class, mp.getWtype().id());
            this.recruitTime = mp.getRecruitTime();
            this.level = mp.getLevel();
            this.costData = mp.getCost();
            this.needTech = mp.getPreTechData() != null ? mp.getPreTechData() : new ArrayList<Integer>();
            this.recruitBuilding = mp.getRecruitBuilding();
            this.region = BattleGlobal.BuildingType2SoldierRegion.get(this.recruitBuilding);
            this.attack = mp.getAttack();
            this.defence = mp.getDefense();
            this.unkeep = mp.getUpkeep();
            this.load = mp.getLoad();
            this.weaponSpeed = mp.getWeaponSpeed();
            this.attackRange = mp.getAttackRange();
            this.gid = mp.getGid();
            this.moveSpeed = mp.getMoveSpeed();
            this.battleSpeed = mp.getBattleSpeed();
            this.rank = this.wtype.id() * 100 + this.level;
            this.skills = mp.getSkillData();
            this.order = mp.getOrder();
            this.fluidCost = mp.getFluidCost();
            this.costGlory.put(67174429, mp.getCostGlory());

            SoldierPassiveSkillConfig.PrepareSoldier(this, true);
            for (int skillgid : this.skills) {
                if (GIDHelper.IsSoldierPassiveSkill(skillgid)) {
                    SoldierPassiveSkill passiveskill = passiveSkills.GetSkillById(skillgid);
                    if (passiveskill != null) {
                        passiveskill.AffectSoldier(this);
                    }
                }
            }

            this.hp = this.hp * this.propertyRatios.get(SoldierPropertyType.HP);
            this.attack = this.attack * this.propertyRatios.get(SoldierPropertyType.Attack);
            this.defence = this.defence * this.propertyRatios.get(SoldierPropertyType.Defence);

//            self.hpShow = mp.hp_s and mp.hp_s * self.propertyRatios[SoldierPropertyType.HP] or self.hp
//            self.attackShow = mp.atk_s and mp.atk_s * self.propertyRatios[SoldierPropertyType.Attack] or self.attack
//            self.defenceShow = mp.def_s and mp.def_s * self.propertyRatios[SoldierPropertyType.HP] or self.defence

            this.shieldDamageRatio = this.propertyRatios.get(SoldierPropertyType.ShieldDamage);
            this.propertyRatios = null;
            this.updateSpells = mp.getSkillAdd();
        }

        public boolean IsFarRange() {
            return this.weaponSpeed != 0d;
        }
    }

    public strictfp static class WarriorPBConfigs {
        public TreeMap<Integer, WarriorPBConfig> configs = new TreeMap<>();

        public void FromMp(List<WarriorConf> mpWarrior, SoldierPassiveSkillConfig passiveSkills) {
            for (WarriorConf item : mpWarrior) {
                WarriorPBConfig warriorConf = new WarriorPBConfig();
                warriorConf.FromMp(item, passiveSkills);
                configs.put(warriorConf.gid, warriorConf);
            }
        }
    }

    public strictfp static class TowerSpellLevelConfig {
        public double damage;
        public double range;
        public double pveRatio;
        public List<Integer> resTypes;
        public double restrainRatio;

        public double doTime;
        public double initCD;
        public double cd;
        public void FromMp(DefenceTowerSpellLevelConf mp) {
            this.damage = mp.getDamage();
            this.range = mp.getRange();
            this.pveRatio = mp.getPveRatio();

            this.resTypes = mp.getRestrainType();
            this.restrainRatio = mp.getRestrainRatio();

            this.doTime = mp.getDoTime();

            this.initCD = mp.getInitCD();
            this.cd = mp.getCd();
        }
    }

    public strictfp static class TowerSpellConfigs {
        public TreeMap<Integer, List<TowerSpellLevelConfig>> configs;

        public void FromMp(List<DefenceTowerSpellConf> mp) {
            configs = new TreeMap<>();
            for (DefenceTowerSpellConf v : mp) {
                List<TowerSpellLevelConfig> levelConfigs = new ArrayList<>();
                for (DefenceTowerSpellLevelConf lv : v.getLevelConfs()) {
                    TowerSpellLevelConfig levelConfig = new TowerSpellLevelConfig();
                    levelConfig.FromMp(lv);
                    levelConfigs.add(levelConfig);
                }
                configs.put(v.getGid(), levelConfigs);
            }
        }

        public List<TowerSpellLevelConfig> GetSpellConfig(int gid) {
            return this.configs.get(gid);
        }
    }

    public strictfp static class HeroSuperSpellConfig {
        public int gid;

        public double worldCD;
        public double battleCD;
        public double descCD;
        public double duration;
        public boolean isActive;

        public int effectType;
        public List<Double> effectValues;

        public int maxLevel;

        public List<Integer> upgradeCost;
        public int upgradeType;

        public void FromMp(HeroActiveSkillConf mp) {
            this.gid = mp.getGid();
            
            this.worldCD = mp.getCd();
            this.battleCD = mp.getCd1();
            this.descCD = mp.getCd1();
            this.duration = mp.getDuration();
            
            this.isActive = mp.getCd() > 0;
            this.effectType = mp.getEffectTypes().get(0); //self.effectType = mp.eff_t[1], 注意Lua数组下标的区别
            
            /*
    local result = {}
    local values = string.split( mp.eff_v[1], ',')
    for i = 1, #values do
        table.insert(result,tonumber(values[i]))
    end
    self.effectValues = result 
             */
            this.effectValues = GameUtility.convertStringToListByDelimiter(mp.getEffectValues().get(0), ",", Double.class); //注意Lua数组下标区别

            this.maxLevel = this.effectValues.size();
            this.upgradeCost = mp.getUpgradeCost();
            this.upgradeType = mp.getUpgradeType();
        }

        public double GetEffectData(int level) { //注意Lua和Java的下标差别
            return effectValues.get(level);
        }
    }

    public strictfp static class HeroSuperSpellConfigs {
        public Map<Integer, HeroSuperSpellConfig> configs = new HashMap<>();
        public void FromMp(List<HeroActiveSkillConf> mp) {
            for (HeroActiveSkillConf v : mp) {
                HeroSuperSpellConfig config = new HeroSuperSpellConfig();
                config.FromMp(v);
                this.configs.put(v.getGid(), config);
            }
        }

        public HeroSuperSpellConfig GetConfig(int gid) {
            return this.configs.get(gid);
        }
    }

    public strictfp static class BioTechSpellConfig {
        public int gid;
        public List<Double> effectValues;

        public void FromMp(ZombieSoliderSkillConf mp) {
            this.gid = mp.getGid();
            this.effectValues = GameUtility.convertStringToListByDelimiter(mp.getEffectData(), ",", Double.class);
        }
    }

    public strictfp static class BioTechSpellConfigs {
        public Map<Integer, BioTechSpellConfig> configs = new HashMap<>();
        public void FromMp(List<ZombieSoliderSkillConf> mp) {
            for (ZombieSoliderSkillConf v : mp) {
                BioTechSpellConfig config = new BioTechSpellConfig();
                config.FromMp(v);
                this.configs.put(v.getGid(), config);
            }
        }

        public BioTechSpellConfig GetConfig(int gid) {
            return this.configs.get(gid);
        }
    }

    public strictfp static class SoldierUpdateSkillConfig {
        public int gid;
        public int type;
        public int targetType;
        public double doTime;
        public int castLimit;
        public double castWait;
        public double castCD;
        public int targetCount;
        public List<Double> effectValues;
        
        public void FromMp(WarriorAddSkillConf mp) {
            this.gid = mp.getGid();
            this.type = mp.getType();
            this.targetType = mp.getType();
            this.doTime = mp.getDmgTime();
            this.castLimit = mp.getCastLimit();
            this.castWait = mp.getCastWait();
            this.castCD = mp.getCastData();
            this.targetCount = mp.getTarget();
    
            this.effectValues = GameUtility.convertStringToListByDelimiter(mp.getEffects(), ",", Double.class);
        }
    }

    public strictfp static class SoldierUpdateSkillConfigs {
        TreeMap<Integer, SoldierUpdateSkillConfig> configs;

        public SoldierUpdateSkillConfigs() {
            this.configs = new TreeMap<>();
        }

        public void FromMp(List<WarriorAddSkillConf> mp) {
            if (mp != null) {
                for (WarriorAddSkillConf v : mp) {
                    SoldierUpdateSkillConfig config = new SoldierUpdateSkillConfig();
                    config.FromMp(v);
                    this.configs.put(v.getGid(), config);
                }
            }
        }

        public SoldierUpdateSkillConfig GetConfig(int gid) {
            return this.configs.get(gid);
        }
    }
    
    public strictfp static class GVGItemConfig {
        public List<Integer> compose; //合成配方 
        public int gid;
        public int points; //使用积分
        public int quality;
        public int sort;
        public int type;
        public boolean useInEmpty;
        public List<Integer> effects;
        public boolean canBuy;
        public int price;

        public void FromMp(GvgItemConf mp) {
            this.compose = mp.getCompose();
            this.gid = mp.getGid();
            this.points = mp.getPoints();
            this.quality = mp.getQuality();
            this.sort = mp.getSort();
            this.type = mp.getType();
            this.useInEmpty = mp.isUseInEmpty();
            this.effects = mp.getEffect();
            this.canBuy = mp.isCanBuy();
            this.price = mp.getPrice();

        }
    }

    public strictfp static class GVGItemConfigs {
        TreeMap<Integer, GVGItemConfig> itemConfigs;
        List<GVGItemConfig> compoundItems;
        TreeMap<Integer, List<GVGItemConfig>> itemType;
        public GVGItemConfigs() {
            this.itemConfigs = new TreeMap<>();
            this.itemType = new TreeMap<>();
            this.compoundItems = new ArrayList<>();
        }

        public void FromMp(List<GvgItemConf> mp) {
            if (mp == null) {
                return;
            }
            this.itemConfigs = new TreeMap<>();

            this.itemType = new TreeMap<>();
            this.compoundItems = new ArrayList<>();
            
            if (mp != null) {
                for (GvgItemConf v:mp) {
                    GVGItemConfig data = new GVGItemConfig();
                    data.FromMp(v);
                    this.itemConfigs.put(data.gid,data);

                    if (data.compose != null && data.compose.size() > 0) { //Lua下标从1开始
                        this.compoundItems.add(data);
                    }

                    if (!this.itemType.containsKey(data.type)) {
                        this.itemType.put(data.type, new ArrayList<>());
                    }
                    this.itemType.get(data.type).add(data);
                }
            }
        }

        public GVGItemConfig GetItemConfig(int gid) {
            return this.itemConfigs.get(gid);
        }

        public TreeMap<Integer, GVGItemConfig> GetAllItemConfig() {
            return this.itemConfigs;
        }

        public List<GVGItemConfig> GetItemByType(int type) {
            return this.itemType.getOrDefault(type, new ArrayList<>());
        }
    
        public List<GVGItemConfig> GetItemComposeConfig(){
            return this.compoundItems != null ? this.compoundItems:new ArrayList<>();
        }
    }

    public strictfp static class TKItemConfig {
        public boolean canBuy;
        public int effectType;
        public List<Integer> effects;
        public List<Integer> effects1;
        public int gid;
        public int points;
        public int price;
        public int quality;
        public int revive;
        public int sort;
        public int type;
        public boolean useInEmpty;
        public int win;
        public int winEffect;

        public void FromMp(TKItemConf mp) {
            this.canBuy = mp.isCanBuy();
            this.effectType = mp.getEffectType();
            this.effects = mp.getEffect();
            this.effects1 = mp.getEffect1();
            this.gid = mp.getGid();
            this.points = mp.getPoints();
            this.price = mp.getPrice();
            this.quality = mp.getQuality();
            this.revive = mp.getRevive();
            this.sort = mp.getSort();
            this.type = mp.getType();
            this.useInEmpty = mp.isUseInEmpty();
            this.win = mp.getWin();
            this.winEffect = mp.getWinEffect();
        }
    }

    public strictfp static class TKItemConfigs {

        TreeMap<Integer, TKItemConfig> itemConfigs;
        TreeMap<Integer, List<TKItemConfig>> itemType;
        List<TKItemConfig> compoundItems;

        public TKItemConfigs() {
            this.itemConfigs = new TreeMap<>();
            this.itemType = new TreeMap<>();
            this.compoundItems = new ArrayList<>();
        }

        public void FromMp(List<TKItemConf> mp) {
            if (mp == null) {
                return;
            }
            this.itemConfigs = new TreeMap<>();
            this.itemType = new TreeMap<>();
            this.compoundItems = new ArrayList<>();
            TKItemConfig data;
            if (mp != null) {
                for (TKItemConf v : mp) {
                    data = new TKItemConfig();
                    data.FromMp(v);
                    this.itemConfigs.put(data.gid, data);

                    if (!this.itemType.containsKey(data.type)) {
                        this.itemType.put(data.type, new ArrayList<>());
                    }
                    this.itemType.get(data.type).add(data);
                }
            }
        }


        public TKItemConfig GetItemConfig(int gid) {
            return this.itemConfigs.get(gid);
        }

        public TreeMap<Integer, TKItemConfig> GetAllItemConfig() {
            return this.itemConfigs;
        }

        public List<TKItemConfig> GetItemByType(int type) {
            return this.itemType.getOrDefault(type, new ArrayList<>());
        }
    }

    public strictfp static class BattleGlobalConfig {
        public double attackAmountRate;

        public BattleGlobalConfig() {
            this.attackAmountRate = 0;
        }

        public void FromMp(GlobalConf mp) {
            if (mp == null) {
                return;
            }
            this.attackAmountRate = mp.getAttackAmountRate();
        }
    }
}
