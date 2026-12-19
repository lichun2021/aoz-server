package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class WarriorConf extends MessageBase {
    protected int gid;
    protected String name;
    protected WarriorType wtype;
    protected int level;
    protected long hp;
    protected int defense;
    protected int attack;
    protected long hpShow;
    protected int attackShow;
    protected int defenseShow;
    protected float attackRange;
    protected float attackCD;
    protected int weaponSpeed;
    protected float moveSpeed;
    protected float battleSpeed;
    protected int load;
    protected int upkeep;
    protected List<Reward> cost;
    protected int recruitTime;
    protected List<Integer> skillData;
    protected float power;
    protected int recruitBuilding;
    protected int buildingLevel;
    protected boolean canCure;
    protected int seekRange;
    protected float attackDo;
    protected int battleRow;
    protected int battleRowOrder;
    protected int groupId;
    protected int attackPriority;
    protected int population;
    protected List<Reward> preTech = new ArrayList<Reward>();

    protected boolean canProduce;
    protected int order;
    protected int fluidCost;
    protected int costGlory;
    protected List<Integer> skillAdd = Lists.newArrayList();
    

    static Set<WarriorType> monster_type = Sets.newHashSet(WarriorType.monster1, WarriorType.monster2, WarriorType.monster3, WarriorType.monster4, WarriorType.monster5, WarriorType.monster6,
            WarriorType.allianceBoss1, WarriorType.allianceBoss2, WarriorType.allianceBoss3, WarriorType.allianceBoss4, WarriorType.activityNpc,
            WarriorType.enemyCreep, WarriorType.enemyButcher, WarriorType.enemyBear, WarriorType.enemyEater, WarriorType.enemyBlade,
            WarriorType.enemyMother, WarriorType.enemyDog, WarriorType.enemyZombie, WarriorType.enemyZombieA, WarriorType.enemyZombieAA,
            WarriorType.enemyZombieB, WarriorType.enemyZombieBB, WarriorType.enemyMiniExp, WarriorType.enemyBigEye);
    static Set<WarriorType> boss_type = Sets.newHashSet(WarriorType.bossDragon);
    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        name = row.getCellByName("name").getString();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        wtype = IdEnum.get(WarriorType.class, row.getCellByName("type").getInt());
        hp = row.getCellByName("hp").getLong(1);
        attack = row.getCellByName("attack").getInt();
        defense = row.getCellByName("defense").getInt();
        hpShow = row.getCellByName("hpShow").getLong(1);
        attackShow = row.getCellByName("attackShow").getInt();
        defenseShow = row.getCellByName("defenseShow").getInt();
        attackRange = row.getCellByName("attackRange").getFloat();
        attackCD = row.getCellByName("attackCD").getFloat(0);
        weaponSpeed = row.getCellByName("weaponSpeed").getInt(0);
        moveSpeed = row.getCellByName("moveSpeed").getFloat();
        battleSpeed = row.getCellByName("battleSpeed").getFloat();
        if (battleSpeed == 0) {
            battleSpeed = moveSpeed;
        }
        load = row.getCellByName("load").getInt();
        upkeep = row.getCellByName("upkeep").getInt();

        int costOil = row.getCellByName("costOil").getInt();
        int costIron = row.getCellByName("costIron").getInt();
        int costFood = row.getCellByName("costFood").getInt();
        int costRareEarth = row.getCellByName("costRareEarth").getInt();
        costGlory = row.getCellByName("costGlory").getInt();
        cost = new ArrayList<Reward>();
        cost.add(new Reward(GlobalType.oil.getId(), costOil));
        cost.add(new Reward(GlobalType.food.getId(), costFood));
        cost.add(new Reward(GlobalType.rareEarth.getId(), costRareEarth));
        cost.add(new Reward(GlobalType.iron.getId(), costIron));
        cost.add(new Reward(GlobalType.guardianXp.id() , costGlory));
        cost = Collections.unmodifiableList(cost);
        recruitTime = row.getCellByName("recruitTime").getInt();
        power = row.getCellByName("fightPower").getFloat();
        recruitBuilding = row.getCellByName("recruitBuilding").getInt();
        buildingLevel = row.getCellByName("buildingLevel").getInt();
        canProduce = buildingLevel > 0;
        buildingLevel = ConfUtil.getDataLevel(buildingLevel);
        canCure = ConfUtil.getDataBoolean(row.getCellByName("canCure").getInt());

        int skillIndex = 1;
        skillData = new ArrayList<Integer>();
        while (true) {
            String fieldName = "skill" + skillIndex + "Id";
            Cell idCell = row.getCellByName(fieldName);

            if (idCell == Cell.Null || idCell.getString().isEmpty()) {
                break;
            }
            int skillId = idCell.getInt(skillIndex);
            if (skillId == 0) {
                break;
            }
            skillData.add(skillId);
            skillIndex++;
        }
        skillData = Collections.unmodifiableList(skillData);
        seekRange = row.getCellByName("seekRange").getInt(0);
        attackDo = row.getCellByName("attackDo").getFloat(0);
        battleRow = row.getCellByName("battleRow").getInt(0);
        battleRowOrder = row.getCellByName("battleRowOrder").getInt(0);
        groupId = row.getCellByName("model").getInt();
        population = row.getCellByName("population").getInt();

        ConfUtil.parseRewardWithLevel(row.getCellByName("preTech").getString(), preTech);
        preTech = Collections.unmodifiableList(preTech);
        order = row.getCellByName("order").getInt();
        fluidCost = row.getCellByName("fluidCost").getInt();
        skillAdd = GameUtility.convertStringToList(row.getCellByName("skillAdd").getString(), Integer.class);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "wty")
    public WarriorType getWtype() {
        return wtype;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "hp")
    public long getHp() {
        return hp;
    }

    @MessageField(name = "atk")
    public int getAttack() {
        return attack;
    }

    @MessageField(name = "def")
    public int getDefense() {
        return defense;
    }

    @MessageField(name = "hp_s")
    public long getHpShow() {
        return hpShow;
    }

    @MessageField(name = "atk_s")
    public int getAttackShow() {
        return attackShow;
    }

    @MessageField(name = "def_s")
    public int getDefenseShow() {
        return defenseShow;
    }

    @MessageField(name = "atr")
    public float getAttackRange() {
        return attackRange;
    }

    @MessageField(name = "at_cd")
    public float getAttackCD() {
        return attackCD;
    }

    @MessageField(name = "w_sp")
    public int getWeaponSpeed() {
        return weaponSpeed;
    }

    @MessageField(name = "m_sp")
    public float getMoveSpeed() {
        return moveSpeed;
    }

    @MessageField(name = "b_sp")
    public float getBattleSpeed() {
        return battleSpeed;
    }

    @MessageField(name = "ld")
    public int getLoad() {
        return load;
    }

    @MessageField(name = "upk")
    public int getUpkeep() {
        return upkeep;
    }

    @MessageField(name = "mo")
    public int getGroupId() {
        return groupId;
    }

    public List<Reward> getCost() {
        return cost;
    }

    @MessageField(name = "cost")
    public List<Integer> getCostData() {
        if (cost == null) {
            return null;
        } else {
            List<Integer> ret = new ArrayList<Integer>();
            for (Reward reward : cost) {
                ret.add(reward.getId());
                ret.add(reward.getCount());
            }
            return ret;
        }
    }

    @MessageField(name = "rec_t")
    public int getRecruitTime() {
        return recruitTime;
    }

    @MessageField(name = "pwr")
    public float getPower() {
        return power;
    }

    @MessageField(name = "rec_b")
    public int getRecruitBuilding() {
        return recruitBuilding;
    }

    @MessageField(name = "b_lv")
    public int getBuildingLevel() {
        return buildingLevel;
    }

    @MessageField(name = "can_c")
    public boolean isCanCure() {
        return canCure;
    }

    // @MessageField(name = "a_spe")
    // public ActiveSpellConf getActiveSpellId() {
    // return
    // ConfigManager.getInstance().getActiveSpellConfMap().get(skillData.get(0));
    // }

    //    @MessageField(name = "a_spe")
    //    public List<ActiveSpellConf> getActiveSpellIds() {
    //        List<ActiveSpellConf> ret = new ArrayList<ActiveSpellConf>();
    //        for (Integer skillId : skillData) {
    //            ActiveSpellConf conf = ConfigManager.getInstance().getActiveSpellConfMap().get(skillId);
    //            if (conf != null) {
    //                ret.add(conf);
    //            }
    //        }
    //        return ret;
    //    }
    //
    //    @MessageField(name = "p_spe")
    //    public List<PassiveSpellConf> getPassiveSpellIds() {
    //        List<PassiveSpellConf> ret = new ArrayList<PassiveSpellConf>();
    //        for (Integer skillId : skillData) {
    //            PassiveSpellConf conf = ConfigManager.getInstance().getPassiveSpellConfMap().get(skillId);
    //            if (conf != null) {
    //                ret.add(conf);
    //            }
    //        }
    //        return ret;
    //    }

    @MessageField(name = "spe")
    public List<Integer> getSkillData() {
        return skillData;
    }

    @MessageField(name = "s_r")
    public int getSeekRange() {
        return seekRange;
    }

    @MessageField(name = "b_r")
    public int getBattleRow() {
        return battleRow;
    }

    public int getBattleRowOrder() {
        return battleRowOrder;
    }

    @MessageField(name = "a_p")
    public int getAttackPriority() {
        return attackPriority;
    }

    @MessageField(name = "a_d")
    public float getAttackDo() {
        return attackDo;
    }

    @MessageField(name = "pop")
    public int getPopulation() {
        return population;
    }
    
    @MessageField(name = "order")
    public int getOrder(){
        return order;
    }
    
    @MessageField(name = "fluid_c")
    public int getFluidCost(){
        return fluidCost;
    }
    
    @MessageField(name = "cos_gl")
    public int getCostGlory(){
        return costGlory;
    }


    public int getModelType() {
        //return wtype.id() * 10 + groupId; 原wao实现，现在dd这边已经不需要groupId了
        return wtype.id();
    }

    public boolean isMonster() {
        return boss_type.contains(wtype);
//        return false;
    }

    @MessageField(name = "pret")
    public List<Integer> getPreTechData() {
        return GameUtility.convertRewardTypeLevelList(preTech);
    }

    public boolean isCanProduce() {
        return canProduce;
    }
    
    @MessageField(name = "sk_a")
    public List<Integer> getSkillAdd(){
    	return skillAdd;
    }

    public String getName() {
        return name;
    }
}
