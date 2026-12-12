package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.ArmorSkillType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SkillEffectTargetType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.ArmamentSkillConfs.ArmamentSkillConf;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.ArmamentSkillConfs.ArmamentSkillLevelConf;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierBuffConfig.SoldierBuff;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class WarriorArmorSkill {
    private static enum Timing implements GameEnum {
        DoSkill(1),
        StartSkill(2),
        ArmyBuff(3),
        Dead(4),
        Update(5),
        LuaNil(-1),;

        static {
            IdEnum.check(Timing.class);
        }

        private final int id;

        private Timing(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    private static Map<Integer, Integer> SkillType2Timing = new TreeMap<Integer, Integer>() {
        {
            put(ArmorSkillType.FootMan_AddActive.id(), Timing.DoSkill.id());

            put(ArmorSkillType.FightCar_AddActive.id(), Timing.DoSkill.id());

            put(ArmorSkillType.FlameCar_DeathBomb.id(), Timing.Dead.id());

            put(ArmorSkillType.GunMan_AddActive.id(), Timing.DoSkill.id());
            put(ArmorSkillType.GunMan_AddOther.id(), Timing.DoSkill.id());

            put(ArmorSkillType.RocketMan_ExtraHit.id(), Timing.StartSkill.id());

            put(ArmorSkillType.Moto_LiveBuff.id(), Timing.ArmyBuff.id());

            put(ArmorSkillType.TeslaMan_AddActive.id(), Timing.DoSkill.id());

            put(ArmorSkillType.Sniper_AddActive.id(), Timing.DoSkill.id());

            put(ArmorSkillType.ShieldCar_AddActive.id(), Timing.DoSkill.id());

            put(ArmorSkillType.Laser_AddActive.id(), Timing.DoSkill.id());

            put(ArmorSkillType.BioTech_TitanEffect.id(), Timing.Update.id());
        }
    };

    public Warrior warrior;
    public Army army;
    public Army targetArmy;
    public BattleManager battleManager;
    public BattleRandom battleRandom;
    public int gid;
    public ArmamentSkillConf config;
    public Map<Integer, ArmamentSkillLevelConf> levelConfs;
    public double value;
    public int timing;
    public int waitFrame, doFrame, currentFrame;
    public boolean enabled = false;
    public double defaultValue;


    public SoldierBuff buffConfig;
    public Integer buffGid = null;
    public List<Integer> effectGids;
    public int buffLastFrame;
    public TreeMap<Integer, Double> effectValues;

    public WarriorArmorSkill(int gid, Warrior warrior) {
        this.warrior = warrior;
        this.army = warrior.army;
        this.targetArmy = this.army.targetArmy;
        this.battleManager = warrior.battleManager;
        this.battleRandom = this.battleManager.battleRandom;

        this.gid = gid;
        this.config = BattleConfigManager.GetArmorConfigs().GetConfig(this.gid);
        this.levelConfs = this.config.levelConfs;

        ArmamentSkillLevelConf levelConfig = this.levelConfs.get(0); //levelConfs是一个Map

        if (levelConfig.buffGid != null) {
            this.ParseBuffConfig(levelConfig.buffGid);
        } else {
            this.value = 0;
        }

        //这里的语义和Lua稍微有一些差别, Lua支持nil，这边为了方便定义了一个LuaNil的int常量绕过去
        this.timing = SkillType2Timing.getOrDefault(this.gid, Timing.LuaNil.id);

        if (this.timing == Timing.Update.id()) {
            this.waitFrame = levelConfig.spEffects.get(1) * BattleHelper.FPS; //Lua下标从1开始
            this.doFrame = levelConfig.spEffects.get(2) * BattleHelper.FPS; //Lua下标从1开始
            this.currentFrame = 0;
        }

        if (this.gid == ArmorSkillType.FightCar_AddActive.id()) {
            this.enabled = true;
        }

        if (this.gid == ArmorSkillType.GunMan_AddOther.id()) {
            this.defaultValue = BattleConfigManager.GetSoldierSkillBuffConfig((int) Math.round(this.warrior.attackerSkill.effects.get(0).effectData))
                    .GetEffectValue(battleManager.isPvp); //Lua下标从1开始
        }
    }

    //--buff spell
    public void ParseBuffConfig(int buffGid) {
        this.buffConfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid);
        this.buffGid = this.buffConfig.gid;
        this.effectGids = this.buffConfig.effectIdArray;
        this.buffLastFrame = (int) Math.round(this.buffConfig.lastFrame);
        this.effectValues = new TreeMap<>();
        for (int gid : this.effectGids) {
            this.effectValues.put(gid, 0d);
        }
    }
    
    public void MixSkillRate(int level, double addRate) {
        if (this.gid == ArmorSkillType.FightCar_AddActive.id() && !this.enabled) {
            return;
        }
        
    
        double rate = 1 - addRate;
    
        if (this.buffGid!= null) {
            for (Integer gid:this.effectGids) {
                double newValue = (level == -1) ? 0 : this.buffConfig.effectValueArray.get(gid)[level]; //Lua下标从1开始
                this.effectValues.put(gid,this.effectValues.get(gid) * rate + newValue * addRate);
            }
        } else {
            double newValue = (level == -1) ? 0 : this.levelConfs.get(level).spEffects.get(0); //Lua下标从1开始
            this.value = this.value * rate + newValue * addRate;
        }
    
        if (this.timing == Timing.ArmyBuff.id) { //            --即可生效
            if (this.gid == ArmorSkillType.Moto_LiveBuff.id()) {
                this.army.damageToRate = this.army.damageToRate + this.value / 1000d;
            }
        }
    }

    public boolean Is_DoSkill() {
        return this.timing == Timing.DoSkill.id;
    }

    public boolean Is_StartSkill() {
        return this.timing == Timing.StartSkill.id;
    }

    public boolean Is_ArmyBuff() {
        return this.timing == Timing.ArmyBuff.id;
    }

    public boolean Is_Dead() {
        return this.timing == Timing.Dead.id;
    }

    public boolean Is_Update() {
        return this.timing == Timing.Update.id;
    }

    public void On_DoSkill() {
        if (this.gid == ArmorSkillType.FootMan_AddActive.id()){ //           --释放给自己
            this.warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
        } else if (this.gid == ArmorSkillType.FightCar_AddActive.id()) { // then       --额外释放给全部前排部队
            if (this.enabled) {
                for (Warrior warrior:this.army.warriors) {
                    if (warrior != this.warrior) {
                        warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
                    }
                }
                this.enabled = false;
            }
        } else if (this.gid == ArmorSkillType.GunMan_AddActive.id()) {// then     --额外释放给自己
            this.warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
        } else if (this.gid == ArmorSkillType.GunMan_AddOther.id()){ // then      --额外释放给本方单位数最多的
            double maxAttack = -1;
            Warrior target = null;
            for (Warrior warrior:this.army.warriors) {
                if (warrior.attack > maxAttack) {
                    target = warrior;
                    maxAttack = warrior.attack;
                }
            }
            if (target != null) {
                WarriorArmorSkill armorSkillExtra = this.warrior.armorSkillExtra;
                int effectGid = armorSkillExtra.effectGids.get(0); //Lua下标从1开始
                double extraValue = armorSkillExtra.effectValues.get(effectGid);
                double newValue =  (extraValue + this.defaultValue ) * this.value / 1000d;
                TreeMap<Integer, Double> effectValues = new TreeMap<>();
                effectValues.put(effectGid, newValue);

                target.buffManager.AddBuffMix(armorSkillExtra.buffGid, armorSkillExtra.effectGids, effectValues,
                        armorSkillExtra.buffLastFrame, this.warrior);
            }
        } else if (this.gid == ArmorSkillType.TeslaMan_AddActive.id()) {// then       --释放给击中的目标
            for (List<Warrior> v:this.warrior.effectTargets) {
                for (Warrior target:v) {
                    target.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
                }
            }
        } else if (this.gid == ArmorSkillType.Sniper_AddActive.id()){// then         --释放给击中的目标
            for (List<Warrior> v:this.warrior.effectTargets) {
                for (Warrior target:v){ 
                    target.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
                }
            }
        } else if (this.gid == ArmorSkillType.ShieldCar_AddActive.id()){// then      --释放给击中的目标
            for (List<Warrior> v:this.warrior.effectTargets) {
                for (Warrior target :v) {
                    target.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
                }
            }
        } else if (this.gid == ArmorSkillType.Laser_AddActive.id()){// then          --释放给击中的目标
            for (List<Warrior> v:this.warrior.effectTargets) {
                for (Warrior target:v){
                    target.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
                }
            }
        }
    }

    public void On_StartSkill() {
        if (this.gid == ArmorSkillType.RocketMan_ExtraHit.id()) {
            double doFrame = this.warrior.attackerSkill.doFrame + 5;
            //        local targets = self.warrior.skilltargets[1], 1对应的常量是SkillEffectTargetType.Enemy
            List<Warrior> targets = this.warrior.skilltargets.get(SkillEffectTargetType.Enemy);
            Warrior target = targets.size() > 1 ?targets.get(1): targets.get(0); //Lua下标从1开始
    
            DamageData d = new DamageData("WarriorArmorSkill_On_StartSkill", this.battleManager.frameCount);
            d.damageRatio = this.value /1000d;
            d.direct = true;
            d.delay = doFrame;
            d.canEvade = true;
            this.warrior.DoDamage(target,d /* {damageRatio = this.value / 1000, direct = true, delay = doFrame}*/);
            this.warrior.onArmorSkill.Handle(/*{target = target, doFrame = doFrame}*/); //这个应该是纯客户端显示的，服务器这边直接注释掉参数，不处理
        }
    }
    
    public void On_Dead() {
        if (this.timing == Timing.ArmyBuff.id) {// then                   -- remove army buff
            if (this.gid == ArmorSkillType.Moto_LiveBuff.id()){
                this.army.damageToRate = this.army.damageToRate - this.value / 1000d;
            }
        }
    
        if (this.gid == ArmorSkillType.FlameCar_DeathBomb.id()){// then           --喷火车自爆
            //        local targets = self.targetArmy:GetTargetsInRange(self.warrior.x, self.warrior.y, self.levelConfs[1].spEffects[2] / 10)
            //        levelConfs是一个table, spEffects是一个list，Lua下标从1开始,levelConfs.get(1)取的实际上是第2级的数据，这一块未来可能会有坑
            List<Warrior> targets = this.targetArmy.GetTargetsInRange(this.warrior.x, this.warrior.y, this.levelConfs.get(1).spEffects.get(1) / 10d, null);
            if (targets.size() > 0) {
                double dmg = this.warrior.totalHp * this.value / 1000d;
                dmg = dmg / targets.size();
    
                for (Warrior v:targets) {
                    double rate = Math.min(1, Math.pow(this.warrior.singleAttack, 0.975d) * 3.46d / (this.warrior.singleAttack + 1.6d * v.singleDefence));
                    DamageData d = new DamageData("WarriorArmorSkill_On_Dead", this.battleManager.frameCount);
                    d.damage = dmg * rate;
                    d.source = this.warrior;
                    v.Damage(this.warrior, d/*{damage = dmg * rate, source = this.warrior}*/);
                }
            }
            this.warrior.onArmorSkill.Handle();
        }
    }
    
    public void On_Update() {
        if (this.gid == ArmorSkillType.BioTech_TitanEffect.id()) {
            this.currentFrame = this.currentFrame + 1;
            if (this.currentFrame == this.doFrame) {
                for (Warrior v : this.targetArmy.warriors) {
                    if (DWarriorType.IsTitan(v.wtype)) {
                        v.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, null);
                    }
                }
            } else if (this.currentFrame >= this.waitFrame) {
                this.currentFrame = 0;
            }
        }
    }
    
}
