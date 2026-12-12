package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.ArmorSkillType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.BuffEffectGid;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DamageType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SkillEffectTargetType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SkillEffectType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierPropertyType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRegion;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRow;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.TitanSpellType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.WarPlaneSpellType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.WarriorType2Map;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.WarriorType2Map.WarriorCoverMapFunction;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper.WarriorData;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleManager.LuaTitanInfo;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleManager.LuaWarPlaneInfo;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierActiveSkillConfig.SkillEffectData;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierActiveSkillConfig.SoldierActiveSkill;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierBuffConfig.SoldierBuff;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierPassiveSkillConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Path.PathAgent;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Path.PathSimulator;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell.TitanSpell_DefaultAttack;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Bison.TitanSpell_BisonCharge;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Bison.TitanSpell_BisonLaser;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Bison.TitanSpell_BisonShield;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Empress.TitanSpell_EmpressAddBuff;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Empress.TitanSpell_EmpressBlood;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Empress.TitanSpell_EmpressTail;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Equip.TitanSpell_BisonPowerReduceEquip;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Equip.TitanSpell_BisonRuinLightingEquip;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Equip.TitanSpell_BisonThorEquip;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Equip.TitanSpell_EmpressAddTail_Equip;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Equip.TitanSpell_EmpressFrontBlood_Equip;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Equip.TitanSpell_EmpressSubDamage_Equip;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Plus.TitanSpell_BisonLaser_Plus;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Plus.TitanSpell_EmpressAddBuff_Plus;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell_Plus.TitanSpell_EmpressBlood_Plus;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell.WarPlaneSpell_AttackCrit;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell.WarPlaneSpell_AttackTwoMore;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell.WarPlaneSpell_DefaultAttack;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell_Misc.WarPlaneSpell_LockLaser;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell_Misc.WarPlaneSpell_LockLaser_OneMore;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell_Misc.WarPlaneSpell_MSBomb;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell_Misc.WarPlaneSpell_MSBomb_MSRate;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell_Misc.WarPlaneSpell_MSCount_PlaneAttack;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell_Misc.WarPlaneSpell_MS_Master;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell_Misc.WarPlaneSpell_MS_SubAttack;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell_Misc.WarPlaneSpell_Robot;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData.DamageExecute;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarriorSpell.WarriorUpdateSpell;
import com.camelgames.doomsdayserver.lua.server.EventHandler;
import com.camelgames.doomsdayserver.lua.server.Utils.GIDHelper;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.view.ViewUserSimple;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import static com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.ArmyMiscSpell_50397452_BuffGid;

public strictfp class Warrior {
    public static TreeMap<Integer, Class<? extends TitanSpell>> TitanSpellClass = new TreeMap<Integer, Class<? extends TitanSpell>>() {
        {
            put(TitanSpellType.Empress_DefaultAttack.id(), TitanSpell_DefaultAttack.class);
            put(TitanSpellType.Empress_AddBuff.id(), TitanSpell_EmpressAddBuff.class);
            put(TitanSpellType.Empress_Blood.id(), TitanSpell_EmpressBlood.class);
            put(TitanSpellType.Empress_Tail.id(), TitanSpell_EmpressTail.class);

            put(TitanSpellType.Bison_DefaultAttack.id(), TitanSpell_DefaultAttack.class);
            put(TitanSpellType.Bison_Laser.id(), TitanSpell_BisonLaser.class);
            put(TitanSpellType.Bison_Shield.id(), TitanSpell_BisonShield.class);
            put(TitanSpellType.Bison_Charge.id(), TitanSpell_BisonCharge.class);

            put(TitanSpellType.Empress_AddBuff_Plus.id(), TitanSpell_EmpressAddBuff_Plus.class);
            put(TitanSpellType.Empress_Blood_Plus.id(), TitanSpell_EmpressBlood_Plus.class);
            put(TitanSpellType.Bison_Laser_Plus.id(), TitanSpell_BisonLaser_Plus.class);  
            
            put(TitanSpellType.Bison_RuinLighting_Equip.id(), TitanSpell_BisonRuinLightingEquip.class);
            put(TitanSpellType.Bison_Thor_Equip.id(), TitanSpell_BisonThorEquip.class);
            put(TitanSpellType.Bison_PowerReduce_Equip.id(), TitanSpell_BisonPowerReduceEquip.class);
            put(TitanSpellType.Empress_FrontBlood_Equip.id(), TitanSpell_EmpressFrontBlood_Equip.class);
            put(TitanSpellType.Empress_SubDamage_Equip.id(), TitanSpell_EmpressSubDamage_Equip.class);
            put(TitanSpellType.Empress_AddTail_Equip.id(), TitanSpell_EmpressAddTail_Equip.class);
        }
    };

    public static TreeMap<Integer, Class<? extends WarPlaneSpell>> WarPlaneSpellClass = new TreeMap<Integer, Class<? extends WarPlaneSpell>>() {
        {
            put(WarPlaneSpellType.DefaultAttack.id(), WarPlaneSpell_DefaultAttack.class);
            put(WarPlaneSpellType.AttackTwoMore.id(), WarPlaneSpell_AttackTwoMore.class);
            put(WarPlaneSpellType.Robot.id(), WarPlaneSpell_Robot.class);
            put(WarPlaneSpellType.AttackCrit.id(), WarPlaneSpell_AttackCrit.class);
            put(WarPlaneSpellType.MSBomb.id(), WarPlaneSpell_MSBomb.class);
            put(WarPlaneSpellType.MS_Master.id(), WarPlaneSpell_MS_Master.class);
            put(WarPlaneSpellType.MSBomb_MSRate.id(), WarPlaneSpell_MSBomb_MSRate.class);
            put(WarPlaneSpellType.MS_SubAttack.id(), WarPlaneSpell_MS_SubAttack.class);
            put(WarPlaneSpellType.LockLaser.id(), WarPlaneSpell_LockLaser.class);
            put(WarPlaneSpellType.LockLaser_OneMore.id(), WarPlaneSpell_LockLaser_OneMore.class);
            put(WarPlaneSpellType.MSCount_AddAttack.id(), WarPlaneSpell_MSCount_PlaneAttack.class);
        }
    };

    public strictfp static class Buff {
        public int count;
        public double leftFrame;
        public SoldierBuff config;

        public int gid;
        public TreeMap<Integer, Double> effectValues;
        public int checkFrame;
        public Double damage = null;
        public Buff() {
            this.count = 0;
            this.leftFrame = 0;
        }

        public BuffUpdate Update = null;
    }

    public static Map<Integer, Double> BuffDamageDelay = new TreeMap<Integer, Double>() {
        {
            put(ArmyMiscSpell_50397452_BuffGid, 20d);
        }
    };

    public static interface BuffUpdate {
        public void update();
    }

    public strictfp static class BuffManager {
        public TreeMap<Integer, Buff> buffs;

        public TreeMap<Integer, Double> effects;

        public Warrior owner;

        public TreeMap<Integer, Buff> buffsMix;

        public boolean isPvp;
        public BuffManager(Warrior owner) {
            buffs = new TreeMap<Integer, Warrior.Buff>();
            effects = new TreeMap<>();
            this.owner = owner;
            //---@type table<number, BattleEngineBuff>
            this.buffsMix = new TreeMap<>();
            this.isPvp = this.owner.battleManager.isPvp;
        }

        public void AddBuff(double buffgidDouble, Warrior caster) {
            int buffgid = (int) buffgidDouble;
            if (Math.abs(buffgid - buffgidDouble) > 1e-6) {
                throw new RuntimeException("find error!!!!!");
            }
            SoldierBuff buffconfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffgid);
            if (BuffEffectGid.AddShield.id() == buffconfig.effectid) {
                this.owner.shield = this.owner.shield + (caster.attack * buffconfig.effectValue);
            } else {
                //--logYellow('received: ' .. buffconfig:GetDesc())
                Buff buff = this.buffs.get(buffgid);
                if (buff == null) {
                    buff = new Buff();
                    buff.config = buffconfig;
                    this.buffs.put(buffgid,buff);
                }
                
                if (!this.effects.containsKey(buffconfig.effectid)) {
                    this.effects.put(buffconfig.effectid, 0d);
                }
                
                if ((0 == buffconfig.multiCount) || (buff.count < buffconfig.multiCount)) {
                    buff.count = buff.count + 1;
                    this.effects.put(buffconfig.effectid, this.effects.get(buffconfig.effectid) + buffconfig.GetEffectValue(this.isPvp));
                }
                
                if (0 < buffconfig.lastFrame) {
                    buff.leftFrame = buffconfig.GetLastFrame(this.isPvp);
                } else {
                    buff.leftFrame = 1;
                }
                
                this.UpdateBuffValue(buffconfig.effectid);
            }
            this.owner.onBuffAdd.Handle(buffconfig.effectid);
        }

        public void AddBuffMix(int buffGid,List<Integer> effectGids, TreeMap<Integer, Double> effectValues, int lastFrame, Warrior caster) {
            this.AddBuffMix(buffGid, effectGids, effectValues, lastFrame, caster, false);
        }

        public void AddBuffMix(int buffGid,List<Integer> effectGids, TreeMap<Integer, Double> effectValues, int lastFrame, Warrior caster, boolean replace) {
            Buff buff = this.buffsMix.get(buffGid);
            if (buff == null || replace) {
                buff = new Buff();
                buff.gid = buffGid;
                buff.effectValues = new TreeMap<>();
                buff.count = 0;
                this.buffsMix.put(buffGid,buff);
            }

            SoldierBuff buffConfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid);
            if (buffConfig == null || ((0 == buffConfig.multiCount) || (buff.count < buffConfig.multiCount))) {
                buff.count = buff.count + 1;
                for (int i = 0; i < effectGids.size(); i++) { // lua下标从1开始
                    int effectGid = effectGids.get(i);
                    if (effectGid == BuffEffectGid.AddShield.id()) {
                        this.owner.shield = this.owner.shield + effectValues.get(effectGid) * caster.attack;
                        this.owner.onBuffAdd.Handle(effectGid);
                    } else if (effectGid == BuffEffectGid.Damage.id()) {
                        buff.checkFrame = 0;
                        if (buff.damage == null) {
                            buff.damage = 0d;
                        }
                        buff.damage = buff.damage + effectValues.get(effectGid) * caster.GetDamageData(this.owner);
                        final Buff buff1 = buff;
                        buff.Update = new BuffUpdate() {
                            @Override
                            public void update() {
                                Buff buff = buff1; //这个有点技巧，主要是保证命名不被修改
                                if (buff.checkFrame == 0) {
                                    buff.checkFrame = BattleHelper.FPS;
                                    DamageData damageData = new DamageData("AddBuffMix", owner.battleManager.frameCount);
                                    damageData.damage = buff.damage;
                                    damageData.delay = BuffDamageDelay.getOrDefault(buffGid, 1d);

                                    owner.ReceiveDamage(caster, damageData);
                                } else {
                                    buff.checkFrame = buff.checkFrame - 1;
                                }

                            }
                        };
//                        -- for client
//                        -- self.owner.onBuffAdd:Handle(effectGid, buffGid)-- damage buff warrior type
//                        -- for client end
                    } else {
                        Integer validEffectGid = BattleGlobal.ConvertValidBuff(effectGid, this.owner.wtype);
                        if (validEffectGid != null) {
                            if (!this.effects.containsKey(validEffectGid)) {
                                this.effects.put(validEffectGid, 0d);
                            }
                            if (!buff.effectValues.containsKey(validEffectGid)) {
                                buff.effectValues.put(validEffectGid, 0d);
                            }
                            this.effects.put(validEffectGid, this.effects.get(validEffectGid) + effectValues.get(effectGid));
                            buff.effectValues.put(validEffectGid, buff.effectValues.get(validEffectGid) + effectValues.get(effectGid));
                            this.UpdateBuffValue(validEffectGid);
                            this.owner.onBuffAdd.Handle(validEffectGid, effectValues.get(effectGid));

                        }
                    }
                }
            }
            buff.leftFrame = lastFrame;
        }

        /**
         * Java的单独实现，从RemoveBuffMix中抽象出来
         *
         * 主要是在update方法遍历 buffsMix的时候可以直接删除buff，标准的RemoveBuffMix(gid)会导致Java代码遍历报错
         * @param buff
         */
        public void RemoveBuffMixJava(Buff buff) {
            for (Entry<Integer, Double> entry : buff.effectValues.entrySet()) {
                int effectGid = entry.getKey();
                double value = entry.getValue();

                this.effects.put(effectGid, this.effects.get(effectGid) - value);
                if (this.UpdateBuffValue(effectGid) == 0) {
                    this.owner.onBuffRemove.Handle(effectGid);
                }
            }
        }
        public void RemoveBuffMix(int gid) {
            Buff buff = this.buffsMix.get(gid);
            if (buff != null) {
                RemoveBuffMixJava(buff);
                this.buffsMix.remove(gid);
            }
        }

        public double UpdateBuffValue(int buffEffect) {
            double deltaValue = this.GetBuffValue(buffEffect);
            if (buffEffect == BuffEffectGid.SpeedUp.id()) {
                this.owner.buff_speed = deltaValue + 1;
            } else if (buffEffect == BuffEffectGid.AttackUp.id()) {
                this.owner.buff_attack = deltaValue;
            } else if (buffEffect == BuffEffectGid.DamageResistUp.id()) {
                this.owner.buff_damageResist = deltaValue;
            } else if (buffEffect == BuffEffectGid.DefenceUp.id()) {
                this.owner.buff_defence = deltaValue;
            } else if (buffEffect == BuffEffectGid.DamageReduce.id()) {
                this.owner.buff_damageReduce = deltaValue;
            } else if (buffEffect == BuffEffectGid.DamagedAdd.id()) {
                this.owner.buff_damagedAdd = deltaValue;
            } else if (buffEffect == BuffEffectGid.BanSkill.id()) {
                this.owner.buff_banSkill = deltaValue > 0 ? true : false;
            } else if (buffEffect == BuffEffectGid.HpUp.id()) {

                if (this.owner.isTitan || this.owner.isWarPlane) {
                    this.owner.hp = this.owner.hp / this.owner.buff_hp;
                    this.owner.totalHp = this.owner.totalHp / this.owner.buff_hp;
                    this.owner.buff_hp = deltaValue + 1d;
                    this.owner.hp = this.owner.hp * this.owner.buff_hp;
                    this.owner.totalHp = this.owner.totalHp * this.owner.buff_hp;
                } else {
                    this.owner.singleHp = this.owner.singleHp / this.owner.buff_hp;
                    this.owner.totalHp = this.owner.totalHp / this.owner.buff_hp;
                    this.owner.buff_hp = deltaValue + 1d;
                    this.owner.singleHp = this.owner.singleHp * this.owner.buff_hp;
                    this.owner.hp = this.owner.singleHp * this.owner.count;
                }
            }
            return deltaValue;
        }

        public void Update() {
            for (Buff buff: this.buffs.values()) {
                if (0 < buff.config.lastFrame && 0 < buff.count) {
                    if (0 >= buff.leftFrame) {
                        this.effects.put(buff.config.effectid,
                                this.effects.get(buff.config.effectid) - buff.config.GetEffectValue(this.isPvp) * buff.count);
                        buff.count = 0;
                        this.UpdateBuffValue(buff.config.effectid);
                        this.owner.onBuffRemove.Handle(buff.config.effectid);
                    } else {
                        buff.leftFrame = buff.leftFrame - 1;
                    }
                }
            }

            //this.RemoveBuffMix(buff.gid); Java不支持遍历的时候删除,所以先把所有buff弄到一个list里面再遍历
            for (Iterator<Entry<Integer, Buff>> it = this.buffsMix.entrySet().iterator(); it.hasNext();) {
                Buff buff = it.next().getValue();
                if (buff.leftFrame > 0) {
                    buff.leftFrame = buff.leftFrame - 1;
                    if (buff.leftFrame == 0) {
                        this.RemoveBuffMixJava(buff);
                        it.remove();
                    } else {
                        if (buff.Update != null) {
                            buff.Update.update();
                        }
                    }
                }
            }
        }
    
        public double GetBuffValue(int buffeffect) {
            return this.effects.containsKey(buffeffect) ? effects.get(buffeffect) : 0;
        }
    }

    public strictfp static class GidPlayerData {
        public int gid;
        public int level;
        public WarriorPBConfig config;
        public TreeMap<Long, Double> datas;
        public double count;

        public double attack;
        public TreeMap<Long, Integer> bindGid;
        public GidPlayerData(int gid, int level, WarriorPBConfig config) {
            this.gid = gid;
            this.level = level;
            this.config = config;
            this.bindGid = new TreeMap<>();
            this.datas = new TreeMap<>();

            this.count = 0;
            this.attack = 0;
        }

        public GidPlayerData() {

        }

        public GidPlayerData GetCopyData() {
            GidPlayerData result = new GidPlayerData();
            result.datas = new TreeMap<>(this.datas);
            
            result.config = this.config;
            result.attack = this.attack;
            result.count = this.count;
            result.bindGid = this.bindGid;
            return result;
        }
    
    
        public void UpdateWarriorCount(long sourceId, double count) {
            double warriorCount = this.datas.containsKey(sourceId) ? this.datas.get(sourceId) : 0d;
            warriorCount = warriorCount + count;
            if (warriorCount < 0) { 
                warriorCount = 0;
            }
            this.datas.put(sourceId,warriorCount); 
            
            this.count = this.count + count;
            if (this.count < 0) {
                this.count = 0;
            }
            this.attack = this.config.attack * this.count;
        }
    
        public void RemovePlayer(long sourceId) {
            if (this.datas.containsKey(sourceId)) { 
                double count = this.datas.get(sourceId);
                this.datas.remove(sourceId);
                this.count = this.count - count;
                if (this.count < 0){
                    this.count = 0;
                }
                if (datas.size() == 0 && this.count < 1e-5) { //特殊的调整，主要是防止浮点数计算误差导致的不一致
                    this.count = 0;
                }
                this.attack = this.config.attack * this.count;
            }
        }
    }

    public strictfp static class TechData {
        public int rowType;
        public Boolean isAttackSide;
        public DWarriorType warriorType;

        public double attackScale;
        public double defenceScale;
        public double hpScale;

        public double attack, defence, hp;

        public double accuracy;

        public double critical;

        public WarriorType2Map damageToMap;
        public WarriorType2Map damageFromMap;
        public WarriorType2Map evadeValueToMap;
        public WarriorType2Map evadeToMap;
        public boolean isPvp;
        public double damageFromRate_Moving;
        public TreeMap<DWarriorType, Double> attackScale2Types = null, subAttacker2Types = null, defenceScale2Types = null, subDefender2Types = null;

        public TechData(int rowType, Boolean isAttackSide, DWarriorType warriorType, boolean isPvp) {
            this.rowType = rowType;
            this.isAttackSide = isAttackSide;
            this.warriorType = warriorType;
            this.isPvp = isPvp;
            
            this.attackScale = 0;
            this.defenceScale = 0;
            this.hpScale = 0;

            this.attack = 0;
            this.defence = 0;
            this.hp = 0;

            this.accuracy = 0;
            this.critical = 0;

            this.damageToMap = new WarriorType2Map(true);
            this.damageFromMap = new WarriorType2Map(true);
            this.evadeValueToMap = new WarriorType2Map(true);
            this.evadeToMap = new WarriorType2Map(true);

            this.damageFromRate_Moving = 0;
        }

        public TreeMap<DWarriorType, Double> GetAttackScale2Types() {
            if (this.attackScale2Types == null) {
                this.attackScale2Types = DWarriorType.CreateWarriorTypeMap_Normal(null);
            }
            return this.attackScale2Types;
        }

        public TreeMap<DWarriorType, Double> GetSubAttacker2Types() {
            if (this.subAttacker2Types == null) {
                this.subAttacker2Types = DWarriorType.CreateWarriorTypeMap_Normal(null);
            }
            return this.subAttacker2Types;
        }

        public TreeMap<DWarriorType, Double> GetDefenceScale2Types() {
            if (this.defenceScale2Types == null) {
                this.defenceScale2Types = DWarriorType.CreateWarriorTypeMap_Normal(null);
            }
            return this.defenceScale2Types;
        }

        public TreeMap<DWarriorType, Double> GetSubDefender2Types() {
            if (this.subDefender2Types == null) {
                this.subDefender2Types = DWarriorType.CreateWarriorTypeMap_Normal(null);
            }
            return this.subDefender2Types;
        }

        public void Affect(Map<Integer, Integer> tech, double count) {
            if (tech != null) {
                for (Entry<Integer, Integer> entry : tech.entrySet()) {
                    int techGid = entry.getKey();
                    int techData = entry.getValue();
                    BattleTechs.Affect(techGid, techData, this, count);
                }

                if (!DWarriorType.IsTitanOrWP(this.warriorType)) {
                    this.hpScale = BattleTechs.ConvertAHD(this.hpScale, this.isPvp);
                    if (this.attackScale2Types != null) {
                        for (Entry<DWarriorType, Double> entry : this.attackScale2Types.entrySet()) {
                            DWarriorType t = entry.getKey();
                            this.attackScale2Types.put(t, this.attackScale2Types.get(t) + this.attackScale);
                        }
                    }

                    this.attackScale = BattleTechs.ConvertAHD(this.attackScale, this.isPvp);

                    if (this.attackScale2Types != null) {
                        for (Entry<DWarriorType, Double> entry : this.attackScale2Types.entrySet()) {
                            DWarriorType t = entry.getKey();
                            Double v = entry.getValue();
                            this.attackScale2Types.put(t, BattleTechs.ConvertAHD(v, this.isPvp));
                        }
                    }

                    if (this.defenceScale2Types != null) {
                        for (Entry<DWarriorType, Double> entry : this.defenceScale2Types.entrySet()) {
                            DWarriorType t = entry.getKey();
                            this.defenceScale2Types.put(t, this.defenceScale2Types.get(t) + this.defenceScale);
                        }
                    }

                    this.defenceScale = BattleTechs.ConvertAHD(this.defenceScale, this.isPvp);
                    if (this.defenceScale2Types != null) {
                        for (Entry<DWarriorType, Double> entry : this.defenceScale2Types.entrySet()) {
                            DWarriorType t = entry.getKey();
                            Double v = entry.getValue();
                            this.defenceScale2Types.put(t, BattleTechs.ConvertAHD(v, this.isPvp));
                        }
                    }
                    
                    if (this.subAttacker2Types != null) {
                        for (Entry<DWarriorType, Double> entry:this.subAttacker2Types.entrySet()) {
                            DWarriorType t= entry.getKey();
                            Double v = entry.getValue();
                            this.subAttacker2Types.put(t, BattleTechs.ConvertSubADRate(v));
                        }
                    }
    
                    if (this.subDefender2Types != null) {
                        for (Entry<DWarriorType, Double> entry : this.subDefender2Types.entrySet()) {
                            DWarriorType t = entry.getKey();
                            Double v = entry.getValue();
                            this.subDefender2Types.put(t, BattleTechs.ConvertSubADRate(v));
                        }
                    }
                }
            }
        }

        public static void MixTech(TechData tech, TechData addTech, double addRate) {
            double rate = 1 - addRate;
            tech.damageToMap.AddMap(rate, addTech.damageToMap, addRate);
            tech.damageFromMap.AddMap(rate, addTech.damageFromMap, addRate);

            if (tech.subAttacker2Types != null || addTech.subAttacker2Types != null) {
                TreeMap<DWarriorType, Double> subAttacker2Types = tech.GetSubAttacker2Types();
                TreeMap<DWarriorType, Double> add_subAttacker2Types = addTech.GetSubAttacker2Types();

                for (DWarriorType t : subAttacker2Types.keySet()) {
                    subAttacker2Types.put(t, subAttacker2Types.get(t) * rate + add_subAttacker2Types.get(t) * addRate);
                }
            }

            if (tech.subDefender2Types != null || addTech.subDefender2Types != null) {
                TreeMap<DWarriorType, Double> subDefender2Types = tech.GetSubDefender2Types();
                TreeMap<DWarriorType, Double> add_subDefender2Types = addTech.GetSubDefender2Types();

                for (DWarriorType t : subDefender2Types.keySet()) {
                    subDefender2Types.put(t, subDefender2Types.get(t) * rate + add_subDefender2Types.get(t) * addRate);
                }
            }

            tech.evadeToMap.AddMap(rate, addTech.evadeToMap, addRate);
            tech.evadeValueToMap.CoverMap(tech.evadeToMap, new WarriorCoverMapFunction() {
                @Override
                public double execute(Double evadeValue) {
                    if (evadeValue != null) {
                        return evadeValue / (1 - evadeValue);
                    }
                    return 0;
                }
            });

            tech.accuracy = tech.accuracy * rate + addTech.accuracy * addRate;
            tech.critical = tech.critical * rate + addTech.critical * addRate;
            tech.damageFromRate_Moving = tech.damageFromRate_Moving * rate + addTech.damageFromRate_Moving * addRate;
        }
    }
    public static enum State implements GameEnum {
        wait(1),
        move(2),
        attack(3),
        dead(4),
        win(5),
        play(6),
        skill(7),
        faint(8),;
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

    public int gid;
    public WarriorPBConfig config;
    public DWarriorType wtype;

    public Double bioAttackAdd;
    public int battleRow;
    public double attackRange;
    public double defaultSpeed;
    public double checkNextMargin;
    public BattleManager battleManager;
    public PathSimulator pathSimuLator;
    public Army army, targetArmy;
    public boolean isAttackSide;
    public double attackRateToDefault;
    public int warPlaneAdvLevel;
    public int size;
    public double halfSize;
    public double x, y;
    public double left, right, top, bottom;
    public PathAgent agent;
    public int currentStateIndex;
    public Integer currentSkillIndex;
    public BattleRandom battleRandom;

    public double shield;
    public double overlayShield;
    public double buff_speed;
    public double buff_attack;
    public double buff_attackBio;
    public double buff_damageResist;
    public double buff_damageReduce;
    public double buff_damagedAdd;
    public double buff_defence;
    public double buff_hp;
    public boolean buff_banSkill;

    public double banTargetCD;

    public List<Long> playerIds;
    public int playerCount = 0;
    public List<GidPlayerData> gidPlayerDatas;
    public double hp, attack, defence;
    public BuffManager buffManager;
    public TreeMap<Integer, BioTechSpell> bioSpells;
    public TreeMap<Integer, TitanSpell> titanSpells = null;
    public TreeMap<Integer, WarPlaneSpell> warPlaneSpells = null;
    public Double titanPveRate = null;
    public double titanPveTotalRate = 0;
    public Double warPlanePveRate = null;
    public double warPlanePveTotalRate = 0;
    public double population;
    public double singleAttack, singleDefence;
    public TechData tech;
    public Warrior target, banTarget;
    public boolean attacked;
    public State state;
    public double count;
    public double power;
    public double singlePower;
    public double level;
    public SoldierActiveSkill attackerSkill;
    //---@type SoldierActiveSkill
    public SoldierActiveSkill attackeeSkill;
    public Double attackCount, attackedCount;
    public double shieldDamageRatio;

    public TreeMap<SoldierRegion, Double> damageRatioOnRegions;
    public TreeMap<SoldierRow, Double> damageRatioOnRows;

    public TreeMap<Integer, Integer> skillCastCount;
    public int faintFrame;
    public Boolean startNextState = null;
    public List<List<Warrior>> effectTargets;
    public TreeMap<SkillEffectTargetType, List<Warrior>> skilltargets;

    public List<DamageData> damageData;
    public Long asid;
    public double totalHp;
    public double maxHp;

    public double singleHp;
    public double singleLevel;
    public boolean isWorldBoss;
    public boolean onlyOneTarget;
    public boolean isTitan = false;
    public boolean isWarPlane = false;
    public Double immeDeadFrame;

    public int titanSkinGid;

    public EventHandler onStateChanged;
    public EventHandler onCountChange;
    public EventHandler onDamageForEachPlayer;
    public EventHandler onSilentSkillCast;

    public EventHandler onStartWeaponAciton;
    public EventHandler onAttackeeSkillCast;
    public EventHandler onBuffAdd;
    public EventHandler onBuffRemove;
    public EventHandler onDamageFromWarrior;
    public EventHandler onDoAttack;

    public EventHandler onDirectionUpdate;
    public EventHandler onCastAgentSkill;
    public EventHandler onTotalDamageSkill;
    public EventHandler onDoSkill;

    public EventHandler onBioSpellAction;

    public EventHandler onShowDamageAmount;
    public EventHandler onStartWeaponAction;
    public EventHandler onDoUpdateSpell;

    public EventHandler onTitanSkinUpdate;
    public EventHandler onAttackMiss;
    public EventHandler onArmorSkill;

    public List<WarriorUpdateSpell> updateSpells;

    public WarriorArmorSkill armorSkill = null;
    public WarriorArmorSkill armorSkillExtra = null;

    public Double gvg_refDamageRate = null;
    public Double gvg_damageRate = null;
    public Double gvg_subDamageRate = null;
    public boolean frozenEnemy = false;

    public TreeMap<DWarriorType, Double> singleAttack2Types = null, singleDefence2Types = null, attack2Types = null, defence2Types = null;
    public WarPlaneSpell_MSCount_PlaneAttack msCountAttackSpell;
    public WarPlaneSpell_MS_SubAttack msSubAttackSpell;
    public WarPlaneSpell_MS_Master msMasterSpell;
    public WarPlaneSpell_AttackCrit criticalSpell;
    public WarPlaneSpell_AttackTwoMore attackSpellPlus;
    public BaseSpell baseAttackSpell;
    public Integer evadeCDFrame = null;

    public Warrior(WarriorData data, Army army) {
        this.onStateChanged = new EventHandler();
        this.onCountChange = new EventHandler();          
        this.onDamageForEachPlayer = new EventHandler();
        this.onAttackMiss = new EventHandler();
        
        this.onShowDamageAmount = new EventHandler();
        this.onStartWeaponAction = new EventHandler();

        this.onStartWeaponAciton = new EventHandler();
        this.onAttackeeSkillCast = new EventHandler();
        this.onBuffAdd = new EventHandler();
        this.onBuffRemove = new EventHandler();
        this.onDamageFromWarrior = new EventHandler();
        this.onDoAttack = new EventHandler();
        
        this.onDirectionUpdate = new EventHandler();
        this.onCastAgentSkill = new EventHandler(); 
        this.onTotalDamageSkill = new EventHandler(); 
        this.onDoSkill = new EventHandler();
        this.onDoUpdateSpell = new EventHandler();
        this.onTitanSkinUpdate = new EventHandler();
        
        this.onArmorSkill = new EventHandler();

        this.gid = data.gid;
        this.config = BattleConfigManager.GetWarriorConfig(this.gid);
        this.wtype = this.config.wtype;
        if (this.wtype == DWarriorType.BioTech) {
            this.bioSpells = new TreeMap<>();
            this.onBioSpellAction = new EventHandler();
        } else if (DWarriorType.IsTitan(wtype)) {
            this.isTitan = true;
            this.titanSpells = new TreeMap<>();
        } else if (DWarriorType.IsWarPlane(wtype)) {
            this.isWarPlane = true;
            this.warPlaneSpells = new TreeMap<>();
            this.evadeCDFrame = 90 * BattleHelper.FPS;
        }

        this.battleManager = army.battleManager;
        this.pathSimuLator = this.battleManager.pathSimuLator;
        this.army = army;
        this.targetArmy = this.army.targetArmy;
        this.isAttackSide = army.IsAttackSide();
        this.attackRateToDefault = this.config.attackCD / BattleHelper.DefaultAttackCD;
        
        this.battleRow = this.config.battleRow;
        this.attackRange = this.isAttackSide ? this.config.attackRange * this.battleManager.attackRangeRate : this.config.attackRange;
        this.defaultSpeed = this.config.battleSpeed / 10d;
        this.checkNextMargin = this.attackRange < 1 ? 10d : 20d;

        if (DWarriorType.IsTitan(this.wtype)) {
            this.titanSkinGid = 0;
        } else if (DWarriorType.IsWarPlane(this.wtype)) {
            this.attackRateToDefault = 1;
            this.warPlaneAdvLevel = 1;
        }

        if (DWarriorType.IsWarPlane(this.wtype)) {
            this.battleRandom = new BattleRandom();
        } else {
            this.battleRandom = this.battleManager.battleRandom;
        }
        this.buff_hp = 1;

        this.InitAttackData();
        this.AddUnits(data, true);

        this.size = 1;
        this.halfSize = this.size / 2d;
        
        data.x = Math.max(1d, Math.min(BattleHelper.ColumnCount - 1d, data.x));
        
        this.SetX(data.x);
        this.SetY(data.y);   

        //--init path agent
        this.agent = this.pathSimuLator.AddAgent(this);
        this.agent.Initiate();
        
        //--remove this litong  
        this.attackRange = BattleHelper.PathToEngine(this.agent.attackRange);

        //--state 
        this.StartWait();
        this.currentStateIndex = 0;
        this.currentSkillIndex = null;
        

        
        this.shield = 0;
        this.overlayShield = 0;
        this.buff_speed = 1;
        this.buff_attack = 0;
        this.buff_damageResist = 0;
        this.buff_damageReduce = 0;
        
        this.buff_defence = 0;
        this.buff_damagedAdd = 0;

        this.banTargetCD = 0;
        
        this.isWorldBoss = DWarriorType.IsWorldBoss(this.wtype);
    }

    public void SetX(double x) {
        this.x = x;
        this.left = this.x - this.halfSize;
        this.right = this.x + this.halfSize;
    }

    public void SetY(double y) {
        this.y = y;
        this.top = this.y - this.halfSize;
        this.bottom = this.y + this.halfSize;
    }

    public boolean IsAttackSide() {
        return this.army.IsAttackSide();
    }

    public boolean IsPlayerIn(long sourceId) {
        for (long id : this.playerIds) {
            if (id == sourceId) {
                return true;
            }
        }
        return false;
    }

    public strictfp static class TypeUnit {
        public int gid;
        public double count;

        public TypeUnit(int gid, double count) {
            this.gid = gid;
            this.count = count;
        }
    }

    public strictfp static class UnitData {
        public long sourceId;
        public List<TypeUnit> typeUnits;
    }

    public UnitData RetreatPlayer(long retreatSid) {
        UnitData unit = new UnitData();
        unit.sourceId = retreatSid;
        unit.typeUnits = new ArrayList<Warrior.TypeUnit>();

        double subCount = 0;
        for (GidPlayerData gidPlayerData : this.gidPlayerDatas) {
            int gid = gidPlayerData.gid;
            Double count = gidPlayerData.datas.get(retreatSid);
            if (count != null) {
                unit.typeUnits.add(new TypeUnit(gid, count));
                subCount = subCount + count;
                gidPlayerData.RemovePlayer(retreatSid);
            }
        }

        if (this.titanSpells != null) {
            for (TitanSpell spell : this.titanSpells.values()) {
                spell.RemovePlayer(retreatSid);
            }
        }

        if (this.warPlaneSpells != null) {
            for (WarPlaneSpell spell : this.warPlaneSpells.values()) {
                spell.RemovePlayer(retreatSid);
            }
        }

        this.playerIds.remove(retreatSid);

        this.UpdateCount(-subCount, null);
        if (this.hp <= 0) {
            this.StartDie();
        }
        return unit;
    }

    public void Update() {
        if (this.state == State.move) {
            this.Moving();
        } else if (this.state == State.attack) {
            this.Attacking();
//        } else if (this.state == State.skill) {
//            this.Skilling();
        } else if (this.state == State.wait) {
            this.Waiting();
        } else if (this.state == State.faint) {
            this.Fainting();
        }

        if (this.currentSkillIndex != null) {
            this.Skilling();
        }

        if (!this.army.silenceSpell) {
            if (this.bioSpells != null) {
                for (BioTechSpell spell : this.bioSpells.values()) {
                    spell.Update();
                }
            }

            if (!this.frozenEnemy) {
                if (this.titanSpells != null) {
                    for (TitanSpell spell : this.titanSpells.values()) {
                        spell.Update();
                    }
                } else if (this.warPlaneSpells != null) {
                    for (WarPlaneSpell spell : this.warPlaneSpells.values()) {
                        spell.Update();
                    }
                }
            }
        }

        
        if (this.updateSpells != null) {
            for (int i = this.updateSpells.size(); i>=1; --i) {
                if (this.updateSpells.get(i - 1).Update()) { //Lua下标从1开始
                    this.updateSpells.remove(i - 1); //Lua下标从1开始
                }
            }
        }
        
        if (this.armorSkill != null && this.armorSkill.Is_Update()) {
            this.armorSkill.On_Update();
        }

        
        this.buffManager.Update();
        this.currentStateIndex = this.currentStateIndex + 1;
    }

    public double GetDamageData(Warrior target) {
        return GetDamageData(target, false);
    }

    public double GetDamageData(Warrior target, boolean skipBASpell) {
        double population = this.population > 1 ? this.population : 1;

        double damage = this.singleAttack;
        if (this.singleAttack2Types != null && this.singleAttack2Types.containsKey(target.wtype)) {
            damage = this.singleAttack2Types.get(target.wtype);
        }

        if (this.msCountAttackSpell != null) {
            damage = damage * this.msCountAttackSpell.GetAttackAdd();
        }

        damage = damage * this.GetAttackAdd(target);

        double subAttack = !DWarriorType.IsTitanOrWP(this.wtype) ? this.targetArmy.subEnemyAttackForNT : 0;
        if (target.tech.subAttacker2Types != null && target.tech.subAttacker2Types.containsKey(this.wtype)) {
            subAttack = subAttack + target.tech.subAttacker2Types.get(this.wtype);
        }
        damage = damage / (1 + subAttack);
        
        if (this.baseAttackSpell != null && !skipBASpell) {
            damage = damage * this.baseAttackSpell.damageRate;
        }
        
        double singleDefence = target.singleDefence2Types != null ? (target.singleDefence2Types.getOrDefault(this.wtype, target.singleDefence))
                : target.singleDefence;
        Double subDefence = !DWarriorType.IsTitanOrWP(target.wtype) ? this.army.subEnemyDefenceForNT : 0;
        if (this.tech.subDefender2Types != null && this.tech.subDefender2Types.containsKey(target.wtype)) {
            subDefence = subDefence + this.tech.subDefender2Types.get(target.wtype);
        }        
        if (subDefence != null) {
            singleDefence = singleDefence / (1d + subDefence);
        }

        damage = 0.8 * population * (Math.pow(damage, 1.975d) / (damage + 1.6d * singleDefence * (1d + target.buff_defence))) * this.attackRateToDefault;


        if (this.isTitan && this.titanPveRate != null) {
            damage = damage * Math.pow(this.titanPveRate, 1.975d) * 0.8d / (this.titanPveRate + 1.6d * target.defence) / this.titanPveRate / 0.54d;
        }

        if (this.isWarPlane && this.warPlanePveRate != null) {
            damage = damage * Math.pow(this.warPlanePveRate, 1.975) * 0.8 / (this.warPlanePveRate + 1.6 * target.defence) / this.warPlanePveRate / 0.54;
        }
        double addDamage = !DWarriorType.IsTitanOrWP(target.wtype) ? this.army.addDamageToForNT : 0;
        addDamage = addDamage + this.tech.damageToMap.GetValue(target.wtype, target.battleRow);

        addDamage = addDamage + target.buff_damagedAdd;

        if (this.army.miscSpell_50397457 != null) {
            addDamage = addDamage + this.army.miscSpell_50397457.Check_50397457(target);
        }
        double subDamage = target.tech.damageFromMap.GetValue(this.wtype, this.battleRow) + this.buff_damageReduce;
        if (target.army.miscSpell_4SubDamage != null) {
            subDamage = subDamage + target.army.miscSpell_4SubDamage.Check_FourSubDamage(target);
        }
        if (target.army.miscSpell_50397456 != null) {
            subDamage = subDamage + target.army.miscSpell_50397456.Check_50397456(target);
        }
        
        double deltaDamage = addDamage - subDamage;
        
        if (deltaDamage >= 0) {
            damage = damage * (1 + deltaDamage);
        } else {
            damage = damage / (1 - deltaDamage);
        }

        double deltaArmyDamage = this.army.damageToRate - target.army.damageFromRate;
        if (deltaArmyDamage != 0d) {
            if (deltaArmyDamage > 0) {
                damage = damage * (1 + deltaArmyDamage);
            } else {
                damage = damage / (1 - deltaArmyDamage);
            }
        }

        if (target.IsMoving()) {
            damage = damage / (1 + target.tech.damageFromRate_Moving);
        }

        return damage;
    }

    double minAttackAdd = 0.01;
    public double GetAttackAdd(Warrior target) {
        //target.region好像没有定义, 这个来自一个更加古老的代码
        double attAdd = 1d + this.buff_attack + this.army.addAttackRate2Type.GetValue(this.wtype, null) + this.damageRatioOnRows.getOrDefault(IdEnum.get(SoldierRow.class, target.battleRow) , 0d);
        return Math.max(attAdd, minAttackAdd);
    }

    public void StartAttack(Warrior target) {
        this.target = target;
        this.attacked = false;
        this.SetState(State.attack);
    }

    public void StartAttackerSkill(TreeMap<SkillEffectTargetType, List<Warrior>> skilltargets, Warrior attacktarget) {
        this.target = attacktarget;
        this.SetSkillTargets(skilltargets);
        this.SetState(State.skill);
        this.currentSkillIndex = 0;

        if (this.armorSkill != null && this.armorSkill.Is_StartSkill()) {
            this.armorSkill.On_StartSkill();
            this.currentSkillIndex = null;
        }

    }

    public void CastAttackerSkillSilent(TreeMap<SkillEffectTargetType, List<Warrior>> skilltargets, Warrior attacktarget) {
        this.target = attacktarget;
        this.SetSkillTargets(skilltargets);
        this.DoSkill();
    }

    public void StartWait() {
        this.SetState(State.wait);
    }

    public void StartDie() {
        if (this.state != State.dead) {
            if (this.agent != null) {
                this.agent.Remove();
            }

            if (this.titanSpells != null) {
                for (TitanSpell spell : this.titanSpells.values()) {
                    spell.Clear();
                }
                this.titanSpells = null;
            } else if (this.warPlaneSpells != null) {
                for (WarPlaneSpell spell : this.warPlaneSpells.values()) {
                    spell.Clear();
                }
                this.warPlaneSpells = null;
            }

            if (this.isTitan) {
                this.army.type2Titan.put(this.wtype.id(), null);
            } else if (this.isWarPlane) {

            }

            this.SetState(State.dead);
            this.army.WarriorHandle(this);
        }
    }

    public boolean StartMove(Warrior target) {
        this.agent.SetTarget(target.agent);
        if (this.agent.Run()) {
            this.target = target;
            this.SetState(State.move);
            this.agent.locked = false;
            return true;
        } else {
            this.banTarget = target;
            this.banTargetCD = 0;
            return false;
        }
    }

    public strictfp static class CastSkillData {
        boolean castskill = false;
        TreeMap<SkillEffectTargetType, List<Warrior>> skilltargets = null;
        Warrior attacktarget = null;
        boolean needmove = false;

        public CastSkillData(boolean castskill, TreeMap<SkillEffectTargetType, List<Warrior>> skilltargets, Warrior attacktarget, boolean needmove) {
            this.castskill = castskill;
            this.skilltargets = skilltargets;
            this.attacktarget = attacktarget;
            this.needmove = needmove;
        }
    }

    public CastSkillData TryCastSkill() {
        boolean castskill = false;
        TreeMap<SkillEffectTargetType, List<Warrior>> skilltargets = null;
        Warrior attacktarget = null;
        boolean needmove = false;
        
        if (this.target != null && this.target.IsFighting()) {
            attacktarget = this.target;
        } else {
            attacktarget = this.army.GetNearestTarget(this);
        }
        
        if (attacktarget != null) {
            needmove = !this.IsTargetValid(attacktarget, null);
        }

        if (this.buff_banSkill) {
            return new CastSkillData(castskill, skilltargets, attacktarget, needmove);
        }
        
        //-- ����ʱ��
        if (this.attackCount != null) {
            castskill = (0 <= this.attackCount);
            
            if (!this.attackerSkill.isByCount) {
                castskill = castskill && this.battleRandom.Random(this.attackerSkill.castChance);
            }
        }
        
        //-- ������������
        if (castskill) {
            if (!this.skillCastCount.containsKey(this.attackerSkill.gid)) {
                this.skillCastCount.put(this.attackerSkill.gid, 0);
            }
            
            //-- castLimit == 0 ��ʾ������
            if (0 != this.attackerSkill.castLimit && this.attackerSkill.castLimit <= this.skillCastCount.get(this.attackerSkill.gid)) {
                castskill = false;
            }
        }
        
        //-- ������չ��ļ������⴦�� û���չ�Ŀ������չ�Ŀ�겻�ڹ�����Χ�� �����ƶ�
        if (castskill && this.attackerSkill.isSilentSkill && ((attacktarget == null) || needmove)) {
            castskill = false;
        }
        
        //-- ����
        if (castskill) {
            skilltargets = this.army.GetTargetsForSkill(this, this.attackerSkill, attacktarget);
            if (skilltargets.size() == 0) {
                castskill = false;
            }
        }
        
        return new CastSkillData(castskill, skilltargets, attacktarget, needmove);
    }
    
    public void StartFaint(int faintFrame) {
        this.SetState(State.faint);
        this.faintFrame = faintFrame;
        this.agent.StopMove();
    }

    public void Fainting() {
        if (this.currentStateIndex >= this.faintFrame) {
            this.startNextState = true;
            this.frozenEnemy = false;
        }
    }

    public void CheckNextState() {
        CastSkillData data = this.TryCastSkill();
        boolean castskill = data.castskill;
        TreeMap<SkillEffectTargetType, List<Warrior>> skilltargets = data.skilltargets;
        Warrior attacktarget = data.attacktarget;
        boolean needmove = data.needmove;

        if (castskill && !this.army.silenceSpell) {
            if (this.attackerSkill.isSilentSkill) {
                this.StartAttack(attacktarget);
                this.CastAttackerSkillSilent(skilltargets, attacktarget);
            } else {
                this.StartAttackerSkill(skilltargets, attacktarget);
            }
        } else {
            if (attacktarget != null) {
                if (needmove) {
                    if (!this.StartMove(attacktarget)) {
                        this.StartWait();
                    }
                } else {
                    this.StartAttack(attacktarget);
                }
            } else {
                this.StartWait();
            }
        }
    }

    public void SetState(State state) {
        this.agent.locked = true;
        State oldState = this.state;
        this.state = state;

        //this.onStateChanged.Handle(oldState, this.state);

        this.currentStateIndex = 0;
        if (state != State.wait && state != State.move) {
            this.banTarget = null;
        }
    }

    public void Win() {
        this.SetState(State.win);
    }

    public void Moving() {
        this.SetX(BattleHelper.PathToEngine(this.agent.interpolateX));
        this.SetY(BattleHelper.PathToEngine(this.agent.interpolateY));

        if (!this.agent.running) {
            if (this.agent.locked || this.currentStateIndex > (this.agent.checkNextMargin != null ? this.agent.checkNextMargin : this.checkNextMargin)) {
                this.agent.CheckCleanPath();
                this.target = null;
                this.startNextState = true;
            }
        }
    }

    public void Attacking() {
        if (this.currentStateIndex * this.buff_speed >= this.config.doFrame && (! this.attacked)) {
            this.attacked = true;
            if (this.isTitan && !this.target.IsFighting()) { //包睿说不需要在这里判断this.target是否为空
                this.target = this.army.GetNearestTarget(this);
            }

            if (this.target != null && this.target.IsFighting()) {
                DamageType criticalType = null;
                double damageScale = 0;
                if (this.criticalSpell != null) {
                    if (this.battleRandom.Random(this.criticalSpell.randomRate)) {
                        criticalType = DamageType.Critical;
                        damageScale = 1.5;
                    }
                } else {
                    if (this.army.miscSpell_50397458 != null && this.army.miscSpell_50397458.Check_50397458(this)) {
                        criticalType = DamageType.Critical;
                        double dmgScale = this.army.miscSpell_50397458.Execute_50397458(this);
                        damageScale = dmgScale > damageScale ? dmgScale : damageScale;
                    }
                    if (this.army.criticalRate > 0 && this.battleRandom.Random(this.army.criticalRate)) {
                        criticalType = DamageType.Critical;
                        double dmgScale = 1.5;
                        damageScale = dmgScale > damageScale ? dmgScale : damageScale;
                    }
//                    --[[				if 0 < self.tech.critical and self.battleRandom:Random(self.tech.critical) then
//                    local rate = 1.5
//                    if rate > criticalRate then
//                            criticalType = DamageType.AttackCritical
//                    criticalRate = rate
//                    end
//                    end]]
                }

                if (criticalType != null) {
                    DamageData d = new DamageData("Attacking", this.battleManager.frameCount);
                    d.type = criticalType;
                    d.canEvade = true;
                    d.damageScale = damageScale;
                    this.DoDamage(this.target, d);
                } else {
                    DamageData d = new DamageData("Attacking", this.battleManager.frameCount);
                    d.canEvade = true;
                    this.DoDamage(this.target, d);
                }
                if (this.army.miscSpell_TwoAttack != null) {
                    this.army.miscSpell_TwoAttack.Check_AttackOneMore(this);
                }
                if (this.attackSpellPlus != null) {
                    this.attackSpellPlus.Execute();
                }

                if (attackCount != null) {
                    this.attackCount = this.attackCount + 1;
                }
            } else {
                this.attacked = false;
                this.startNextState = true;
            }
        } else if (this.currentStateIndex * this.buff_speed >= this.config.totalFrame) {
            this.attacked = false;
            this.startNextState = true;
        }
    }

    public void Skilling() {
        if (this.currentSkillIndex != null) {
            if (this.currentSkillIndex == this.attackerSkill.doFrame) {
                this.DoSkill();
            } else if (this.currentSkillIndex >= this.config.totalFrame) {
                this.startNextState = true;
                this.currentSkillIndex = null;
                return;
            }
            this.currentSkillIndex = this.currentSkillIndex + 1;
        }
    }

    public void DoSkill() {
        //--logYellow('warrior: ' .. MultiLanguage:GetGIDName(this.gid) .. ' cast active skill')
        
        this.skillCastCount.put(this.attackerSkill.gid, this.skillCastCount.get(this.attackerSkill.gid) + 1);
        
        if (this.attackerSkill.isByCount) {
            this.attackCount = 1 - this.attackerSkill.castCD;
        }
        
        for (int i = 0; i < this.attackerSkill.effects.size(); ++i) {
            SkillEffectData effect = this.attackerSkill.effects.get(i);
            this.MakeEffect(effect, this.effectTargets.get(i));
        }
        
        this.onDoSkill.Handle();

        if (this.armorSkill != null && this.armorSkill.Is_DoSkill()) {
            this.armorSkill.On_DoSkill();
        }

        if (this.armorSkillExtra != null && this.armorSkillExtra.Is_DoSkill()) {
            this.armorSkillExtra.On_DoSkill();
        }
    }

    public void MakeEffect(SkillEffectData skilleffect, List<Warrior> targets) {
        if (0 < targets.size()) {
            if (SkillEffectType.Buff == skilleffect.type) {
                for (Warrior t: targets) {
                    t.buffManager.AddBuff(skilleffect.effectData, this);
                }
            } else if (SkillEffectType.DoDamage == skilleffect.type) {
                for (Warrior t:targets) {
                    DamageData d = new DamageData("MakeEffect_DoDamage", this.battleManager.frameCount);
                    d.damageRatio = skilleffect.effectData;
                    d.direct = true;
                    this.DoDamage(t, d);
                }
            } else if (SkillEffectType.CastAgent == skilleffect.type) {
                //--������
                int delayIndex = 0;
                for (Warrior t:targets) {
                    DamageData d = new DamageData("MakeEffect_CastAgent", this.battleManager.frameCount);
                    d.damageRatio = skilleffect.effectData;
                    d.direct = true;
                    d.delay = BattleHelper.FPS * delayIndex * 0.2d;
                    this.DoDamage(t, d);
                    t.onCastAgentSkill.Handle();
                    delayIndex = delayIndex + 1;
                }
    
            } else if (SkillEffectType.TotalDamage == skilleffect.type) {
                //--���˺�
                int realCount = targets.size(); 
                double readData = skilleffect.effectData * skilleffect.targetCount / realCount; 
                for (int i = 0; i < targets.size(); ++i) { //Lua下标从1开始 
                    Warrior t = targets.get(i);
                    double delay = (i + 1) * 0.15d; //Lua下标从1开始
                    DamageData d = new DamageData("MakeEffect_TotalDamage", this.battleManager.frameCount);
                    d.damageRatio = readData;
                    d.direct = true;
                    d.delay = BattleHelper.FPS * delay;
                    this.DoDamage(t, d);
                    t.onTotalDamageSkill.Handle(delay);
                } 
            }
        }
    }

    public void SetSkillTargets(TreeMap<SkillEffectTargetType, List<Warrior>> skilltargets) {
        this.skilltargets = skilltargets;
        this.effectTargets = new ArrayList<>();
        for (int i = 0; i < this.attackerSkill.effects.size(); ++i) { //Lua下标从1开始
            //---@type SoldierActiveSkillEffect
            SkillEffectData effect = this.attackerSkill.effects.get(i);
            if (effect.effectData == 234881031d) {//--shield 
                List<Warrior> allTargets = this.skilltargets.get(effect.targetType);
                if (allTargets != null) {
                    Warrior target = this.GetTargetForShield(allTargets);
                    if (target != null) {
                        List<Warrior> list = new ArrayList<>();
                        list.add(target);
                        this.effectTargets.add(list);
                    }
                }
            } else {
                this.effectTargets.add(this.GetSkillTargets(effect, this.attackerSkill.gid));
            }
        }
    }

    /*
     * ZhangHua 2020.12.08 这一段代码实现可能有问题，当第一个t.shield >0的时候，会强制取第1个，按照逻辑我猜测应该是按照front/middle/back顺序取
     */
    public Warrior GetTargetForShield(List<Warrior> targets) {
        Warrior front = null, middle = null, back = null;
        for (Warrior t : targets) {
            if (t.shield <= 0) {
                return t;
            } else {
                if (front == null && middle == null && back == null) {
                    if (t.config.battleRow == SoldierRow.Front.id() && front == null) {
                        front = t;
                    } else if (t.config.battleRow == SoldierRow.Middle.id() && middle == null) {
                        middle = t;
                    } else if (back == null) {
                        back = t;
                    }
                }
            }
        }

        if (front != null) {
            return front;
        }

        if (middle != null) {
            return middle;
        }

        return back;
    }

    public List<Warrior> GetSkillTargets(SkillEffectData effect, Integer skillGid) {
        List<Warrior> result = new ArrayList<>();
        List<Warrior> candidates = this.skilltargets.get(effect.targetType);
        int count = effect.targetCount;
        if (candidates != null) {
            if ((0 < count) && (count < candidates.size())) {
                List<Warrior> preferTargets = new ArrayList<>();
                TreeMap<Integer, Boolean> preferIndexes = new TreeMap<>();

                for (int index = 0; index < candidates.size(); ++index) { //Lua下标从1开始
                    Warrior c = candidates.get(index);
                    if (c.config.battleRow == effect.preferType) {
                        preferTargets.add(c);
                        preferIndexes.put(index,true);
                    }
                }
                
                TreeMap<Integer, Boolean > indexList = new TreeMap<>();
                
                if (count > preferTargets.size()) {
                    count = count - preferTargets.size();
                    indexList = preferIndexes;
                } else {
                    candidates = preferTargets;
                }
                
                int totalCount = candidates.size();
                double singleChance = ((double)count) / totalCount;
                
                int index = 0;
                while (0 < count) {
                    index = index % totalCount;
                    index = index + 1;
                    
                    if (!indexList.containsKey(index - 1) && this.battleRandom.Random(singleChance)) { //Lua下标从1开始
                        indexList.put(index-1, true);//Lua下标从1开始
                        count = count - 1;
                    }
                }
                for (int i: indexList.keySet()) {
                    result.add(candidates.get(i));
                }
            } else {
                if (skillGid != null && skillGid.intValue() == 100728843) {
                    int index = 1;
                    for (int i = 1; i <=count; ++i) {
                        result.add(candidates.get(index - 1)); //Lua下标从1开始，需要做特殊处理
                        index = index + 1;
                        if (index > candidates.size()) {
                            index = 1;
                        }
                    }
                } else {
                    result = candidates;
                }
            }
        }
        return result;
    }

    public strictfp static class DamageData {
        public Warrior source = null;
        public Double damage = null;
        public Double delay = null;
        public Boolean directDamage = null;
        public Double damageRatio = null;
        public Boolean direct = null;
        public Integer spellGid = null;
        public List<GidPlayerData> attackerGidData = null;
        public ArmyMiscSpell heroSpell = null;

        public String debugSource;
        public int debugFrameCount;
        public DamageType type = null;
        public boolean canEvade = false;
        public Integer minKillCount = null;
        public Double damageScale;

        public KillExecute killExecute = null;
        public interface KillExecute {
            void execute(Warrior dieWarrior);
        }

        public DamageExecute damageExecute = null;
        public interface DamageExecute {
            void execute();
        }

        public boolean ignoreImmunityRate = false;
         
        public DamageData(String debugSource, int debugFrameCount) {
            this.debugSource = debugSource;
            this.debugFrameCount = debugFrameCount;
        }
    }

    public void DoDamage(Warrior target, DamageData damageData) {
        if (damageData == null) {
            damageData = new DamageData("DoDamage", this.battleManager.frameCount);
        }
    
        double ratio = damageData.damageRatio != null ? damageData.damageRatio.doubleValue() : 1d;
        double attackDelayTime = damageData.delay != null ? damageData.delay.doubleValue() : 0;
        DamageExecute hitCallBack = null;

        if (!(damageData.direct != null && damageData.direct.booleanValue())) {
            if (this.config.IsFarRange()) {
                double distance = Math.abs(this.x - target.x) + Math.abs(this.y - target.y);
                attackDelayTime = distance / this.config.weaponSpeed;
                this.onStartWeaponAciton.Handle(attackDelayTime);
            }
    
            if (attackDelayTime > 0) {
                attackDelayTime = Math.floor(BattleHelper.FPS * attackDelayTime) + 1;
            }
            
            if (attackDelayTime == 0) {
                this.onDoAttack.Handle();
            }
            hitCallBack = this.GetHitCallBack(target);
        }
        
        if (ratio == -1d) { // --world boss skill
            //table.insert(target.damageData, {source = self, damage = target.hp * 2, delay = attackDelayTime, directDamage = true})
            DamageData d = new DamageData("DoDamage", this.battleManager.frameCount);
            d.source = this;
            d.damage = 1d;
            d.delay = attackDelayTime;
            d.type = DamageType.DeathKill;
            target.damageData.add(d);
        } else {
            //target:ReceiveDamage(self, {damage = self:GetDamageData(target) * ratio, delay = attackDelayTime, type = damageData.type, canEvade = damageData.canEvade, callBack = hitCallBack, criticalRate = damageData.criticalRate} )
            DamageData d = new DamageData("DoDamage", this.battleManager.frameCount);
            d.damage = this.GetDamageData(target) * ratio;
            d.delay = attackDelayTime;
            d.type = damageData.type;
            d.canEvade = damageData.canEvade;
            d.damageExecute = hitCallBack;
            d.damageScale = damageData.damageScale;
            target.ReceiveDamage(this, d);
        }
    }

    public DamageExecute GetHitCallBack(Warrior target) {
        List<DamageExecute> hitCallBack = new ArrayList<>();
        if (this.army.miscSpell_50397452 != null) {
            DamageExecute funcTemp = this.army.miscSpell_50397452.Check_50397452(this, target);
            if (funcTemp != null) {
                hitCallBack.add(funcTemp);
            }
        }

        if (this.army.miscSpell_50397494 != null) {
            DamageExecute funcTemp = this.army.miscSpell_50397494.Check_50397494(this, target);
            if (funcTemp != null) {
                hitCallBack.add(funcTemp);
            }
        }


        if (this.msMasterSpell != null) {
            DamageExecute funcTemp = this.msMasterSpell.GetHitEffectCallBack(target, true);
            if (funcTemp != null) {
                hitCallBack.add(funcTemp);
            }
        }
        final List<DamageExecute> hitCallBack1 = hitCallBack;
        return new DamageExecute() {
            List<DamageExecute> hitCallBack = hitCallBack1;
            @Override
            public void execute() {
                for (DamageExecute func : hitCallBack) {
                    func.execute();
                }
                hitCallBack = null;
            }
        };
    }
    
    public void ReceiveDamage(Warrior attacker, DamageData damageData) { //--damage, delay)
        double dmg = (1 > this.buff_damageResist) ? (damageData.damage * (1 - this.buff_damageResist)) : 0d;
        
        if (this.army.single_refDamageRate > 0) {
            double refDamage = dmg * this.army.single_refDamageRate;
            if (this.hp < refDamage) {
                refDamage = this.hp;
            }
            if (0 < refDamage) {
                //                --for client
                //                --table.insert(attacker.damageData, {source = self, damage = refDamage, delay = 1, directDamage = true})
                //                --self.onAttackeeSkillCast:Handle(100728842)
                //                --for client end

                //                --for server
                //table.insert(attacker.damageData, {source = self, damage = refDamage, delay = 1, directDamage = true, attackerGidData = self:GetGidPlayerCopyData()})                
                DamageData d = new DamageData("ReceiveDamage_gvg", this.battleManager.frameCount);
                d.source = this;
                d.damage = refDamage;
                d.delay = 1d;
                d.directDamage = true;
                d.attackerGidData = this.GetGidPlayerCopyData();
                attacker.damageData.add(d);
                //                --for server end
            }
        }
        
        boolean castskill = false;
        if (this.attackeeSkill != null && !this.buff_banSkill) {
            if (0 > this.attackedCount) {
                this.attackedCount = this.attackedCount + 1;
            } else {
                castskill = this.attackeeSkill.isByCount ? 0 < this.attackedCount : this.battleRandom.Random(this.attackeeSkill.castChance);
            }
        }
        
        if (castskill) {
            for (SkillEffectData effect:this.attackeeSkill.effects) {
                if (SkillEffectType.Block == effect.type) {
                    dmg = (1 > effect.effectData) ? dmg * (1 - effect.effectData) : 0;
                }
            }
            
            for (SkillEffectData effect:this.attackeeSkill.effects) {
                if (SkillEffectType.RefDamage == effect.type) {
                    double refdmg = dmg;
                    if (refdmg > this.hp){
                        refdmg = this.hp;
                    }
                    
                    double dmgratio = Math.pow(this.singleAttack, 0.975d) * 3.46d / (this.singleAttack + 1.6d * attacker.singleDefence);
                    if (1 < dmgratio) {
                        dmgratio = 1;
                    }
                    
                    refdmg = refdmg * dmgratio * effect.effectData;
                    
                    /*
                    --for client
                    --table.insert(attacker.damageData, {source = self, damage = refdmg, delay = damageData.delay, spellGid = self.attackeeSkill.gid, directDamage = true})
                    --for client end
                    */
                    //table.insert(attacker.damageData, {source = self, damage = refdmg, delay = damageData.delay, spellGid = self.attackeeSkill.gid, directDamage = true, attackerGidData = self:GetGidPlayerCopyData()})
                    DamageData d = new DamageData("ReceiveDamage", this.battleManager.frameCount);
                    d.source = this;
                    d.damage = refdmg;
                    d.delay = damageData.delay;
                    d.spellGid = this.attackeeSkill.gid;
                    d.directDamage = true;
                    d.attackerGidData = this.GetGidPlayerCopyData();
                    attacker.damageData.add(d);
                }
            }
            
            for (SkillEffectData effect:this.attackeeSkill.effects) {
                if (SkillEffectType.Buff == effect.type) {
                    this.buffManager.AddBuff(effect.effectData, this);
                }
            }
            
            if (this.attackeeSkill.isByCount) {
                this.attackedCount = -this.attackeeSkill.castCD;
            }
            this.onAttackeeSkillCast.Handle(this.attackeeSkill.gid);
        }
        
        if (0 < dmg) {
            /*
            --for client
		    --table.insert(self.damageData, {source = attacker, damage = dmg, delay = damageData.delay, type = damageData.type, canEvade = damageData.canEvade, killExecute = damageData.killExecute, callBack = damageData.callBack, damageScale = damageData.damageScale})
		    --for client end
            */

            //table.insert(self.damageData, {source = attacker, damage = dmg, delay = damageData.delay, type = damageData.type, canEvade = damageData.canEvade, attackerGidData = attacker:GetGidPlayerCopyData()})

            DamageData d = new DamageData("ReceiveDamage", this.battleManager.frameCount);
            d.source = attacker;
            d.damage = dmg;
            d.delay = damageData.delay;
            d.type = damageData.type;
            d.canEvade = damageData.canEvade;
            d.attackerGidData = attacker.GetGidPlayerCopyData();
            d.killExecute = damageData.killExecute;
            d.damageExecute = damageData.damageExecute;
            d.damageScale = damageData.damageScale;
            this.damageData.add(d);
        }
    }
    
    public List<GidPlayerData> GetGidPlayerCopyData() {
        List<GidPlayerData> result = new ArrayList<>();

        for (GidPlayerData gidData : this.gidPlayerDatas) {
            result.add(gidData.GetCopyData());
        }
        return result;
    }

    public void LateUpdate() {
        if (this.damageData.size() > 0) {
            for (int i = this.damageData.size() - 1; i >= 0; --i) { //Lua下标从1开始  
                DamageData data = this.damageData.get(i);
                if (data.delay <= 0) {
                    Warrior attackSource = data.source;
                    boolean normalAttack = true;
                    if (data.canEvade) {
                        double evade = this.tech.evadeValueToMap.GetValue(attackSource.wtype, null) - (attackSource.tech.accuracy); // (attackSource.tech.accuracy or 0), java默认值就是0
                        if ((this.isWarPlane && this.army.IsMissFront2WarPlane(attackSource, this, this.evadeCDFrame)) || (0 < evade && this.battleRandom.Random(evade / (evade + 1)))) {
                            this.onAttackMiss.Handle();
                            this.damageData.remove(i);
                            normalAttack = false;
                        }
                    }
                    if (normalAttack) {
                        this.Damage(attackSource, data);
                        this.onDamageFromWarrior.Handle(attackSource, data);
                        
                        if (this.hp <= 0) {
                            if (data.killExecute != null) {
                                data.killExecute.execute(this);
                                data.killExecute = null;
                            } else {
                                for (int j = this.damageData.size() - 1; j >= 0; j--) {
                                    DamageData damData = this.damageData.get(j);
                                    if (damData.killExecute != null) {
                                        damData.killExecute.execute(null);
                                        damData.killExecute = null;
                                    }
                                }
                            }
                            this.damageData = new ArrayList<>();
                            this.StartDie();
                            return;
                        } else {
                            if (data.killExecute != null) {
                                data.killExecute.execute(null);
                                data.killExecute = null;
                            }
                            if (data.heroSpell != null) {
                                this.OnHeroSpellHit(data.heroSpell);
                            }
                            this.damageData.remove(i);
                        }
                    }
                } else {
                    data.delay = data.delay - 1;
                }
            }
        }

        if (this.evadeCDFrame != null && this.evadeCDFrame > 0) {
            this.evadeCDFrame = this.evadeCDFrame - 1;
        }

        if (this.startNextState != null && this.startNextState.booleanValue()) {
            this.CheckNextState();
            this.startNextState = null;
        }

        if (this.immeDeadFrame != null) {
            if (this.immeDeadFrame > 0) {
                this.immeDeadFrame = this.immeDeadFrame - 1;
            } else {
                if (this.hp >= 0) {
                    this.hp = 0;
                    this.damageData = new ArrayList<>();
                    this.StartDie();
                    this.immeDeadFrame = null;
                }
            }
        }
    }

    public void OnHeroSpellHit(ArmyMiscSpell heroSpell) {
        if (heroSpell.gid == 100859984) {
            if (this.battleRandom.Random(0.35d)) {
                this.StartFaint(2 * BattleHelper.FPS);
            }
        }
    }

    public void Waiting() {
        if (this.currentStateIndex > 2) {
            this.startNextState = true;
        }
        if (this.banTarget != null) {
            this.banTargetCD = this.banTargetCD + 1;
            if (this.banTargetCD > BattleHelper.FPS * 2d) {
                this.banTargetCD = 0;
                this.banTarget = null;
            }
        }
    }

    public boolean IsFighting() {
        return this.hp > 0;
    }

    public boolean IsAttacking() {
        return this.state == State.attack;
    }

    public boolean IsMoving() {
        return this.state == State.move;
    }

    public boolean IsWaiting() {
        return this.state == State.wait;
    }

    /*
    function class:IsSpelling()
    return self.state == class.State.spell
    end 
    这个好像是没用，写的也有问题 
     */

    public boolean IsTargetValid(Warrior target, Double factor) {
        double disX, disY;
        {
            double[] xy = this.GetDistance(target);
            disX = xy[0];
            disY = xy[1];
        }
        if (factor == null) {
            factor = 1d;
        }
        return target.IsFighting() && disX <= this.attackRange * factor && disY <= this.attackRange * factor;
    }

    public double[] GetDistance(Warrior target) {
        double disX = Math.abs(target.x - this.x) - this.halfSize - target.halfSize;
        double disY = Math.abs(target.y - this.y) - this.halfSize - target.halfSize;
        if (disX < 0) {
            disX = 0;
        }
        
        if (disY < 0) {
            disY = 0;
        }
        return new double[] { disX, disY };
    }

    public double GetDistanceXY(double x, double y) {
        double disX = Math.abs(x - this.x);
        double disY = Math.abs(y - this.y);
        
        return Math.abs(disX - disY) + Math.min(disX, disY) * 1.414d;
    }
    
    //--For Attack and Damage 
    public void InitAttackData() {
        this.gidPlayerDatas = new ArrayList<>();          
        this.playerIds = new ArrayList<>();
        this.playerCount = 0;
        
        this.damageData = new ArrayList<>();
        //this.damageSpells = {}; 没有其他地方引用，可能写错了？

        this.count = 0;
        this.population = 0;
        this.hp = 0;
        this.attack = 0;
        this.singleAttack = 0;
        this.defence = 0;
        this.power = 0;
        this.level = 0;
        
        this.totalHp = 0;

        this.maxHp = 0;

        this.titanPveTotalRate = 0d;
        this.warPlanePveTotalRate = 0d;

        this.skillCastCount = new TreeMap<>();
        this.buffManager = new BuffManager(this);
        
        this.tech = new TechData(this.battleRow, this.isAttackSide, this.wtype, this.battleManager.isPvp);
        
        //---@type SoldierActiveSkill
        this.attackerSkill = null;
        //---@type SoldierActiveSkill
        this.attackeeSkill = null;

        boolean isAttackside = this.army.IsAttackSide();
        for (int skillgid: this.config.skills) {
            if (GIDHelper.IsSoldierActiveSkill(skillgid)) {
                //---@type SoldierActiveSkill
                SoldierActiveSkill skillconfig = BattleConfigManager.GetSoldierActiveSkillConfig(skillgid);
                if (skillconfig.IsValidForSide(isAttackside)) {
                    if (skillconfig.IsAttackerSkill()) { 
                        this.attackerSkill = skillconfig;
                        //--logGreen((isAttackside and '[attack side]' or '[defend side]') .. 'warrior: ' .. MultiLanguage:GetGIDName(self.gid) .. ' active skill: ' .. skillconfig:GetDesc() .. ' attack range:' .. self.attackRange)
                    } else { 
                        this.attackeeSkill = skillconfig; 
                        //--logGreen((isAttackside and '[attack side]' or '[defend side]') .. 'warrior: ' .. MultiLanguage:GetGIDName(self.gid) .. ' passive skill: ' .. skillconfig:GetDesc() .. ' attack range:' .. self.attackRange)
                    }
                }
            }
        }
        
        if (this.attackerSkill != null) {
            this.attackCount = 1 - this.attackerSkill.castWait;
        }
        
        if (this.attackeeSkill  != null ) {
            this.attackedCount = 1 - this.attackeeSkill.castWait;
        }
        
        //-- passive skill ��ͬ�ȼ��ı���һ��
        SoldierPassiveSkillConfig.PrepareSoldier(this);
        this.shieldDamageRatio = 1d;
    }
    
    public void AddUnits(WarriorData data, boolean init) {
        double preCount = this.count;
    
        long sourceId = data.sourceId;

        boolean findPlayer = this.IsPlayerIn(sourceId);
        if (!findPlayer) {
            this.playerIds.add(sourceId);
            this.playerCount = this.playerCount + 1;
        }

        for (Entry<Integer, Double> entry: data.soldiers.entrySet()){
            int gid = entry.getKey();
            double count = entry.getValue();
            if (count > 0) {
                this.AddWarriorCount(sourceId, gid, count, data.player2Rate);
            }
        }

        this.immeDeadFrame = data.immeDeadFrame;

        if (this.asid == null) { 
            this.asid = this.battleManager.users.get(sourceId).armySourceId;
        }
            
        if (!init) {
            this.onCountChange.Handle(this.count - preCount);
        } else {
            if (DWarriorType.IsBoss(this.wtype)) {
                this.totalHp = this.config.hp;
            } else if (!this.isTitan && !this.isWarPlane) {
                this.totalHp = this.hp;
            }
        }
    }
    
    public void AddWarriorCount(long sourceId, int gid, double count, TreeMap<Long, Double> player2Rate) {
        WarriorPBConfig warriorConfig = BattleConfigManager.GetWarriorConfig(gid);
        int warriorLevel = warriorConfig.level;
        
        ViewUserSimple userData = this.battleManager.users.get(sourceId);
        //--total data
        double addRate = ((double) count) / (this.count + (double) count);
        this.count = this.count + count;
        this.population = this.count * this.config.population;

        //--gid player data 
        GidPlayerData playerData = this.FindGidPlayerData(gid);
        if (playerData == null) { 
            playerData = new GidPlayerData(gid, warriorLevel, warriorConfig);
            //--update sorted gid 
            boolean insert = false;
            
            for (int i = 0; i < this.gidPlayerDatas.size(); ++i) { //Lua下标从1开始
                if (warriorLevel < this.gidPlayerDatas.get(i).level) { 
                    this.gidPlayerDatas.add(i, playerData);
                    insert = true;
                    break;
                }
            }
            
            if (!insert) { 
                this.gidPlayerDatas.add(playerData);
            }
        }
        if (player2Rate != null && this.wtype == DWarriorType.WarPlane_Bot) {
            int playerCount = this.BindKillGid(playerData);
            double pCount = count / playerCount;
            for (long playerId : player2Rate.keySet()) {
                if (playerData.bindGid.containsKey(playerId)) {
                    playerData.UpdateWarriorCount(playerId, pCount);
                }
            }
        } else {
            playerData.UpdateWarriorCount(sourceId, count);
        }

    
        Map<Integer, Integer> playerTech = this.battleManager.user2Techs.get(sourceId);
    
        TechData addTech = new TechData(this.battleRow, this.isAttackSide, this.wtype, this.battleManager.isPvp);
        addTech.Affect(playerTech, count);
    
        TechData.MixTech(this.tech, addTech, addRate);
    
        double attackratio = 1;
        double defenceratio = 1;
        
        if (this.IsAttackSide()) {
            {
                Double v = warriorConfig.sideRatios.attack.get(SoldierPropertyType.Attack);
                attackratio = v != null? v.doubleValue():1;
            }
            {
                Double v = warriorConfig.sideRatios.attack.get(SoldierPropertyType.Defence);
                defenceratio = v != null?v.doubleValue():1;
            }
        } else {
            {
                Double v = warriorConfig.sideRatios.defend.get(SoldierPropertyType.Attack);
                attackratio = v != null? v.doubleValue():1;
            }
            {
                Double v = warriorConfig.sideRatios.defend.get(SoldierPropertyType.Defence);
                defenceratio = v != null ? v.doubleValue():1;
            }
        }
        
        /*
        double hp = (warriorConfig.hp * count + addTech.hp) * (addTech.hpScale + 1d);
        double defence = (warriorConfig.defence * count * defenceratio + addTech.defence) * (addTech.defenceScale + 1d);
        double attack = (warriorConfig.attack * count * attackratio + addTech.attack) * (addTech.attackScale + 1d);
        */

        double hp, defence, attack;

        if (DWarriorType.IsTitan(this.wtype)) {
            hp = (warriorConfig.hp * count + addTech.hp) * (addTech.hpScale + 1d) * this.buff_hp;
            defence = (warriorConfig.defence * count * defenceratio + addTech.defence) * (addTech.defenceScale + 1d);
            attack = (warriorConfig.attack * count * attackratio + addTech.attack) * (addTech.attackScale + 1d);
            if (userData.titanBattleReduce != null) {
                attack = attack * userData.titanBattleReduce;
            }
            if (userData.titanBattlePopReduce != null) {
                attack = attack * userData.titanBattlePopReduce;
            }
        } else if (DWarriorType.IsWarPlane(this.wtype)) {
            hp = (warriorConfig.hp * count + addTech.hp) * (addTech.hpScale + 1) * this.buff_hp;
            defence = (warriorConfig.defence * count * defenceratio + addTech.defence) * (addTech.defenceScale + 1);
            attack =  (warriorConfig.attack * count * attackratio + addTech.attack) * (addTech.attackScale + 1);
            if (userData.fighterBattleReduce != null) {
                attack = attack * userData.fighterBattleReduce;
            }
            if (userData.titanBattlePopReduce != null) {
                attack = attack * userData.titanBattlePopReduce;
            }
        } else {
            hp = (warriorConfig.hp * count) * (addTech.hpScale + 1d) * this.buff_hp + Math.min(addTech.hp / 2d, warriorConfig.hp * BattleGlobal.SoliderAHDRate) * count;
            if (this.army.miscSpell_50462920 != null) {
                hp = hp + this.army.miscSpell_50462920.Check_50462920(this, warriorConfig) * count;
            }
            double attack1 = warriorConfig.attack * count * attackratio;
            double attack2 = Math.min(addTech.attack / 2d, warriorConfig.attack * BattleGlobal.SoliderAHDRate) * count * attackratio;

            double attack3 = 0;
            if (this.army.miscSpell_50462916 != null) {
                attack3 = this.army.miscSpell_50462916.Check_50462916(this, warriorConfig) * count * attackratio;
            }
            attack = attack1 * (addTech.attackScale + 1) + attack2 + attack3;

            if (addTech.attackScale2Types != null || this.singleAttack2Types != null) {
                if (this.singleAttack2Types == null) {
                    this.attack2Types = DWarriorType.CreateWarriorTypeMap_Normal(this.attack);
                    this.singleAttack2Types = DWarriorType.CreateWarriorTypeMap_Normal(null);
                }
                if (addTech.attackScale2Types == null) {
                    for (DWarriorType wType:this.singleAttack2Types.keySet()) {
                        this.attack2Types.put(wType,this.attack2Types.get(wType) + attack);
                        this.singleAttack2Types.put(wType,this.attack2Types.get(wType) / this.population);
                    }
                } else {
                    for (DWarriorType wType:addTech.attackScale2Types.keySet()) {
                        double addAttack = attack1 * (addTech.attackScale2Types.get(wType) + 1d) + attack2 + attack3;
                        this.attack2Types.put(wType,this.attack2Types.get(wType) + addAttack);
            
                        this.singleAttack2Types.put(wType,this.attack2Types.get(wType) / this.population);
                    }
                }
                
            }


            double defence1 = (warriorConfig.defence * count * defenceratio);
            double defence2 = Math.min(addTech.defence / 2d, warriorConfig.defence * BattleGlobal.SoliderAHDRate) * count * defenceratio;
            defence = defence1 * (addTech.defenceScale + 1d) + defence2;

            if (addTech.defenceScale2Types != null || this.singleDefence2Types != null) {
                if (this.singleDefence2Types == null) {
                    this.defence2Types = DWarriorType.CreateWarriorTypeMap_Normal(this.defence);
                    this.singleDefence2Types = DWarriorType.CreateWarriorTypeMap_Normal(null);
                }

                if (addTech.defenceScale2Types == null) {
                    for (DWarriorType wType : this.singleDefence2Types.keySet()) {
                        this.defence2Types.put(wType, this.defence2Types.get(wType) + defence);
                        this.singleDefence2Types.put(wType, this.defence2Types.get(wType) / this.population);
                    }
                } else {
                    for (DWarriorType wType : addTech.defenceScale2Types.keySet()) {
                        double addDefence = defence1 * (addTech.defenceScale2Types.get(wType) + 1d) + defence2;
                        this.defence2Types.put(wType, this.defence2Types.get(wType) + addDefence);

                        this.singleDefence2Types.put(wType, this.defence2Types.get(wType) / this.population);
                    }
                }

            }
            
        }

        double power = warriorConfig.power * count * (this.isAttackSide ? this.battleManager.attackPowerRate : this.battleManager.defencePowerRate);
        double level = warriorConfig.level * count;
        
        double totalcount = this.attack + attack;
        double selfamount = this.attack / totalcount;
        double addamount = attack / totalcount;
        
        /*
        for (SoldierRegion v: SoldierRegion.values()) {
            double newValue = this.damageRatioOnRegions.get(v) * selfamount + warriorConfig.damageRatioOnRegions.get(v) * addamount;
            this.damageRatioOnRegions.put(v, newValue);
        }
        */
        
        for (SoldierRow v: SoldierRow.values()) {
            double newValue = this.damageRatioOnRows.get(v) * selfamount + warriorConfig.damageRatioOnRows.get(v) * addamount;
            this.damageRatioOnRows.put(v, newValue);
        }
    
        this.shieldDamageRatio = this.shieldDamageRatio * selfamount +  warriorConfig.shieldDamageRatio * addamount;
    
        //--update spell
        if (warriorConfig.updateSpells.size() > 0 && this.wtype != DWarriorType.BioTech) {
            this.updateSpells = new ArrayList<>();

            for (int i = 1; i <= warriorConfig.updateSpells.size(); i += 2) {
                int spellGid = warriorConfig.updateSpells.get(i-1); //Lua下标从1开始
                int spellLevel = warriorConfig.updateSpells.get(i); //Lua下标从1开始

                WarriorUpdateSpell updateSpell = new WarriorUpdateSpell(this, spellGid, spellLevel);
                this.updateSpells.add(updateSpell);
            }
        }
        
        if (!this.isTitan && !this.isWarPlane) {
            this.totalHp = this.totalHp + hp;
        }

        //-- bio tech spell check
        if (this.wtype == DWarriorType.BioTech) {
            TreeMap<Integer, Double> spellData = new TreeMap<>();
            spellData.put(BattleGlobal.BioSpellGid_Charge, 0d);
            spellData.put(BattleGlobal.BioSpellGid_PowerAttack, 0d);
            spellData.put(BattleGlobal.BioSpellGid_ReduceTitanAttack, 0d);
    
            for (int i = 0; i < this.config.updateSpells.size(); i += 2) { //Lua下标从1开始
                int localGid = this.config.updateSpells.get(i); //java禁止同一个方法里面定义多个gid，只能改名
                int value = this.config.updateSpells.get(i + 1);
                spellData.put(localGid, value / 1000d);
                if (!this.bioSpells.containsKey(localGid)) {
                    this.bioSpells.put(localGid, BioTechSpell.CreateSpell(localGid, this));
                }
            }
            
            //--bio tech handler
            for (Entry<Integer, Integer> entry : playerTech.entrySet()) {
                int techGid = entry.getKey();
                int techData = entry.getValue();
                if (techGid == BattleGlobal.BioSpellGid_Charge || techGid == BattleGlobal.BioSpellGid_PowerAttack || techGid == BattleGlobal.BioSpellGid_ReduceTitanAttack) {
                    spellData.put(techGid, spellData.getOrDefault(techGid, 0d) + techData / 1000d);
                    if (!this.bioSpells.containsKey(techGid)) {
                        this.bioSpells.put(techGid, BioTechSpell.CreateSpell(techGid, this));
                    }
                }
            }
    
            for (Entry<Integer, BioTechSpell> entry: this.bioSpells.entrySet()) {
                int bioGid = entry.getKey(); //把Lua里面的gid换成bioGid,否则会冲突
                BioTechSpell spell = entry.getValue();
                spell.AddEffectData(spellData.get(bioGid), addRate);
            }
        } else if (this.isTitan) {
            LuaTitanInfo titans = this.battleManager.titans.get(sourceId);
            this.army.type2Titan.put(this.wtype.id(), this);
            if (titans.spells != null) {
                List<Integer> spells = titans.spells.get(this.wtype.id());
                TreeMap<Integer, Integer> rates = titans.rates;

                {
                    double[] values = BattleTechs.SubTechForTitan(attack, defence, hp, titans.subTechs);
                    attack = values[0];
                    defence = values[1];
                    hp = values[2];
                }

                for (int i = 0; i < spells.size(); i += 2) { //Lua下标从1开始
                    int spellGid = spells.get(i);
                    int spellLevel = spells.get(i + 1);
                    Class<? extends TitanSpell> titanSpellClass = TitanSpellClass.get(spellGid);

                    if (titanSpellClass != null) {
                        if (!this.titanSpells.containsKey(spellGid)) {
                            try {
                                this.titanSpells.put(spellGid, titanSpellClass.getConstructor(int.class, Warrior.class).newInstance(spellGid, this));
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                            if (spellGid == TitanSpellType.Bison_DefaultAttack.id() || spellGid == TitanSpellType.Empress_DefaultAttack.id()) {
                                this.baseAttackSpell = this.titanSpells.get(spellGid);
                            }
                        }
                        this.titanSpells.get(spellGid).AddPlayer(sourceId, spellLevel, rates.get(spellGid));
                    }
                }

                for (TitanSpell spell : this.titanSpells.values()) {
                    spell.RefreshByTitanCount();
                }

                /*
                --for client
                --if self.totalHp ~= 0 then
                    --self.battleManager.onTitan_Add:Handle(self, hp)
                --end
                --for client end
                */
                this.totalHp = this.totalHp + hp;
                if (userData.titanPveRatio != null) {
                    this.titanPveTotalRate = this.titanPveTotalRate + userData.titanPveRatio;
                    this.titanPveRate = this.titanPveTotalRate / this.playerCount;
                }

                int skinGid = 0;

                if (userData.titanSkinInfo != null) {
                    for (int i = 0; i < userData.titanSkinInfo.size(); i += 2) {//Lua下标从1开始
                        if (userData.titanSkinInfo.get(i).intValue() == this.wtype.id()) {
                            skinGid = userData.titanSkinInfo.get(i + 1);
                            break;
                        }
                    }
                }

                if (skinGid != 0 && this.titanSkinGid == 0) {
                    this.titanSkinGid = skinGid;
                    this.onTitanSkinUpdate.Handle();
                }
            }
        } else if (this.isWarPlane) {
            LuaWarPlaneInfo warPlane = this.battleManager.warPlanes.get(sourceId);
            if (warPlane.spells != null) {
                List<Integer> spells = warPlane.spells;
                TreeMap<Integer, Integer> rates = warPlane.rates;

                //--attack, defence, hp = BattleTechs.SubTechForTitan(attack, defence, hp, titans.subTechs)

                for (int i = 0; i < spells.size(); i += 2) { //Lua下标从1开始
                    int spellGid = spells.get(i);
                    int spellLevel = spells.get(i + 1);
                    Class<? extends WarPlaneSpell> warPlaneSpellClass = WarPlaneSpellClass.get(spellGid);
                    if (warPlaneSpellClass != null) {
                        if (!this.warPlaneSpells.containsKey(spellGid)) {
                            try {
                                WarPlaneSpell spell = warPlaneSpellClass.getConstructor(int.class, Warrior.class).newInstance(spellGid, this);
                                if (spellGid == WarPlaneSpellType.DefaultAttack.id()) {
                                    this.baseAttackSpell = spell;
                                } else if (spellGid == WarPlaneSpellType.AttackTwoMore.id()) {
                                    this.attackSpellPlus = (WarPlaneSpell_AttackTwoMore) spell;
                                } else if (spellGid == WarPlaneSpellType.AttackCrit.id()) {
                                    this.criticalSpell = (WarPlaneSpell_AttackCrit) spell;
                                } else if (spellGid == WarPlaneSpellType.MS_SubAttack.id()) {
                                    this.msSubAttackSpell = (WarPlaneSpell_MS_SubAttack) spell;
                                } else if (spellGid == WarPlaneSpellType.MS_Master.id()) {
                                    this.msMasterSpell = (WarPlaneSpell_MS_Master) spell;
                                } else if (spellGid == WarPlaneSpellType.MSCount_AddAttack.id()) {
                                    this.msCountAttackSpell = (WarPlaneSpell_MSCount_PlaneAttack) spell;
                                }
                                this.warPlaneSpells.put(spellGid, spell);
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }

                        this.warPlaneSpells.get(spellGid).AddPlayer(sourceId, spellLevel, rates.get(spellGid));
                    }
                }
                for (WarPlaneSpell spell : this.warPlaneSpells.values()) {
                    spell.RefreshByCount();
                }
//                        --for client
//                        --self.warPlaneAdvLevel = userData.fighter_a_l and math.max(self.warPlaneAdvLevel, userData.fighter_a_l) or 1
//                        --if self.totalHp ~= 0 then
//                        --self.battleManager.onWarPlane_Add:Handle(self, hp)
//                        --end
//                        --for client end

                if (userData.fighterPveRatio != null) {
                    this.warPlanePveTotalRate = this.warPlanePveTotalRate + userData.fighterPveRatio;
                    this.warPlanePveRate = this.warPlanePveTotalRate / this.playerCount;
                }
                this.totalHp = this.totalHp + hp;
            }
        }

        //--hp defence attack power level        
        this.hp = this.hp + hp;
        this.defence = this.defence + defence;
        this.attack = this.attack + attack;
        this.power = this.power + power;
        this.level = this.level + level;

        this.singleHp = this.hp / this.count;
        this.singleLevel = Math.floor(this.level / this.count);

        this.singleDefence = this.defence / this.population;
        this.singleAttack = this.attack / this.population;
        this.singlePower = this.power / this.population;

        this.ParseArmorSkill(sourceId, addRate);
    }

    private void ParseArmorSkill(long sourceId, double addRate) {
        Integer armorSkillType = BattleGlobal.WarriorType2ArmorSkillType.get(this.wtype);
        if (armorSkillType == null) {
            return;
        }
        Map<Integer,Integer> asGid2Levels = this.battleManager.armors.get(sourceId); //     --gid, level
    
        if (asGid2Levels != null) {
            if (this.wtype == DWarriorType.GunMan) {
                int skillLevel = asGid2Levels.getOrDefault(ArmorSkillType.GunMan_AddActive.id(), -1);
                if (this.armorSkillExtra == null) {
                    if (skillLevel != -1) {
                        this.armorSkillExtra = new WarriorArmorSkill(ArmorSkillType.GunMan_AddActive.id(), this);
                        this.armorSkillExtra.MixSkillRate(skillLevel, addRate);
                    }
                } else {
                    this.armorSkillExtra.MixSkillRate(skillLevel, addRate);
                }
            } else if (this.wtype == DWarriorType.BioTech) {
                int skillLevel = asGid2Levels.getOrDefault(ArmorSkillType.BioTech_PowerAttackPlus.id(), -1);
                if (this.armorSkillExtra == null) {
                    if (skillLevel != -1) {
                        this.armorSkillExtra = new WarriorArmorSkill(ArmorSkillType.BioTech_PowerAttackPlus.id(), this);
                        this.armorSkillExtra.MixSkillRate(skillLevel, addRate);
                    }
                } else {
                    this.armorSkillExtra.MixSkillRate(skillLevel, addRate);
                }
            }
    
            int skillLevel = asGid2Levels.getOrDefault(armorSkillType, -1);
            if (this.armorSkill == null) {
                if (skillLevel != -1) {
                    this.armorSkill = new WarriorArmorSkill(armorSkillType, this);
                    this.armorSkill.MixSkillRate(skillLevel, addRate);
                }
            } else {
                this.armorSkill.MixSkillRate(skillLevel, addRate);
            }
        } else {
            if (this.armorSkill != null) {
                this.armorSkill.MixSkillRate(-1, addRate);
            }
    
            if (this.armorSkillExtra != null) {
                this.armorSkillExtra.MixSkillRate(-1, addRate);
            }
        }
    }
    

    /* 这个pet应该没用
    function class:RefreshCurrentPetCount()
    self.currentPetData = nil
    
    for _, v in ipairs(self.gidPlayerDatas) do 
        if v.count > 0 then 
            self.currentPetData = v.datas
            break
        end
    end
    end 
     
     */

    public GidPlayerData FindGidPlayerData(int gid) {
        for (GidPlayerData data : this.gidPlayerDatas) {
            if (data.gid == gid) {
                return data;
            }
        }
        return null;
    }

    public static TreeMap<DWarriorType, DWarriorType> transferKill = new TreeMap<DWarriorType, DWarriorType>() {
        {
            put(DWarriorType.WarPlane_Bot, DWarriorType.WarPlane);
        }
    };

    public int BindKillGid(GidPlayerData gidPlayerData) {
        DWarriorType bindWtype = transferKill.get(gidPlayerData.config.wtype);
        int playerCount = 0;
        if (bindWtype != null) {
            for (Warrior warrior : this.army.warriors) {
                if (warrior.wtype == bindWtype) {
                    for (Entry<Long, Double> entry : gidPlayerData.datas.entrySet()) {
                        long sourceId = entry.getKey();
                        double count = entry.getValue();
                        if (count > 0) {
                            for (GidPlayerData playerData : warrior.gidPlayerDatas) {
                                if (playerData.datas.containsKey(sourceId)) {
                                    gidPlayerData.bindGid.put(sourceId, playerData.gid);
                                    playerCount = playerCount + 1;
                                    break;
                                }
                            }
                        }
                    }
                    break;
                }
            }
        }
        return playerCount;
    }

    public interface DamageCalShieldCallback {
        void execute();
    }

    private Double[] CalShield(DamageData data, Warrior source, double dmg, double shield, DamageCalShieldCallback clientHandle) {
        if ((data.directDamage == null || !data.directDamage) && (0 < shield)) {
            double shieldRatio = source != null ? source.shieldDamageRatio : 1;
            double sd = shield / shieldRatio;

            if (sd >= dmg) {
                shield = shield - dmg * shieldRatio;
                dmg = 0;
            } else {
                dmg = dmg - sd;
                shield = 0;
                if (clientHandle != null) {
                    clientHandle.execute();
                }
            }
        }
        return new Double[] {dmg, shield};
    }

    public void Damage(Warrior source, DamageData data) {
        double dmg = 0d;
        boolean needReturn = false;
        if (data.type == DamageType.DeathKill) {
            dmg = this.hp;
            this.hp = 0;
        } else {
            if (DamageType.Critical == data.type) {
                dmg = (data.damageScale != null ? data.damageScale : 1.5) * data.damage;
            } else if (DamageType.AttackCritical == data.type) {
                dmg = BattleHelper.AttackCriticalDamageRate * data.damage;
            } else {
                dmg = data.damage;
            }

            dmg = dmg * this.battleManager.pvpRate;
            Warrior self = this;
            Double[] ret = CalShield(data, source, dmg, this.shield, new DamageCalShieldCallback() {
                @Override
                public void execute() {
                    self.onBuffRemove.Handle(BuffEffectGid.AddShield);
                }
            });
            dmg = ret[0];
            this.shield = ret[1];
            ret = CalShield(data, source, dmg, this.overlayShield, new DamageCalShieldCallback() {
                @Override
                public void execute() {
                    self.onBuffRemove.Handle(BuffEffectGid.AddShieldOverlay);
                }
            });
            dmg = ret[0];
            this.overlayShield = ret[1];

            if (source != null) {
                dmg = dmg * (1d + source.army.single_addDamageRate);
            }

            if (!this.isTitan && !this.isWarPlane && data.minKillCount != null && 0 < data.minKillCount) {
                double minDmg = data.minKillCount * this.singleHp;
                if (dmg < minDmg) {
                    dmg = minDmg + 0.6d;
                }
            }

            if (this.army.subDamageRate2Warrior.containsKey(this.wtype.id())) {
                dmg = dmg * (1 - this.army.subDamageRate2Warrior.get(this.wtype.id()));
            }

            if (!data.ignoreImmunityRate) {
                dmg = dmg * (1 - this.army.single_damageImmunityRate);
            }

            if (0 >= dmg) {
                needReturn = true;
            } else {
                this.hp = this.hp - dmg;
            }
        }

        if (data.damageExecute != null) {
            data.damageExecute.execute();
            data.damageExecute = null;
        }

        if (needReturn) {
            return;
        }

        /*
        --for client
        --self.onShowDamageAmount:Handle(dmg)
        --for client end
         */
        if (this.isWorldBoss) { 
            if (this.hp <= 0) { 
                this.hp = 1;
            }
            this.onShowDamageAmount.Handle(dmg);
        } else {
            if (this.hp <= 0) {
                this.hp = 0;
            }

            //--deltaCount
            double deltaCount = 0d;
            if (this.isTitan || this.isWarPlane) {
                deltaCount = this.count * (1 - this.hp / this.totalHp);
            } else {
                deltaCount = this.count - this.hp / this.singleHp;
            }

            HashMap<Long, HashMap<Integer, double[]>> attackDetail = new HashMap<>();
            if (data.attackerGidData != null) {
                attackDetail = source.GetAttackDetail(deltaCount, this.config, data.attackerGidData);
            } else {
                
            }

            this.DamageForEachPlayer(deltaCount, attackDetail);

            if (this.isTitan || this.isWarPlane) {
                this.UpdateCountLogic(-deltaCount);
                //--for client
                //--self.onCountChange:Handle(-deltaCount, data)
                //--for client end
                this.power = this.singlePower * this.population * (this.hp / this.totalHp);
            } else {
                this.UpdateCount(-deltaCount, data);
            }
        } 
    }

    public void DamageForEachPlayer(double deltaCount, HashMap<Long, HashMap<Integer, double[]>> attackDetail) {
        HashMap<Long, HashMap<Integer, Double>> deadDetail = this.UpdateDamage(deltaCount);
        this.onDamageForEachPlayer.Handle(attackDetail, deadDetail);
    }

    public void UpdateCountLogic(double count) {
        this.count = this.count + count;
        if (this.count > 0 && this.count < 1e-5) { //这个是针对某些极端情况的修正,Lua代码做了类似处理
            boolean allZero = true;
            for (GidPlayerData gidPlayerData : this.gidPlayerDatas) {
                if (gidPlayerData.count > 0) {
                    allZero = false;
                    break;
                }
            }
            if (allZero) {
                this.count = 0;
                LoggerService.debug("Java BattleEngine special change! correct warrior count to zero! frame={}, warrior={}", this.battleManager.frameCount,
                        this.gid);
            }
        }
    }

    public void UpdateCount(double count, DamageData data) {
        this.UpdateCountLogic(count);
        this.population = this.config.population * this.count;
        this.hp = this.singleHp * this.count;
        if (this.hp <= 0) { 
            this.hp = 0;
        }
        //--update attack defence 
        this.defence = this.singleDefence * this.population;
        this.attack = this.singleAttack * this.population;
        this.power = this.singlePower * this.population;
        
        //  这两个变量在Lua那边也没有定义,所以先注释掉 2021.12.21
        //        this.singleAttacks = {} 
        
        //this.onCountChange.Handle(count, data);

        if (this.hp == 0) {
            if (this.armorSkill != null) {
                this.armorSkill.On_Dead();
            }
        }
    }

    private static TreeMap<DWarriorType, Boolean> ignoreBeKilled = new TreeMap<DWarriorType, Boolean>() {
        {
            put(DWarriorType.WarPlane_Bot, true);
        }
    };

    public HashMap<Long, HashMap<Integer, Double>> UpdateDamage(double subCount) {
        HashMap<Long, HashMap<Integer, Double>> deadData = new HashMap<>();
        if (!ignoreBeKilled.getOrDefault(this.wtype, false)) {
            for (GidPlayerData playerData : this.gidPlayerDatas) {
                if (playerData.count > 0) {
                    subCount = this.UpdateDamageForEachPlayer(playerData, subCount, deadData);
                    if (subCount <= 0) {
                        break;
                    }
                }
            }
        }
        return deadData;
    }

    public double UpdateDamageForEachPlayer(GidPlayerData playerData, double subCount, HashMap<Long, HashMap<Integer, Double>> deadData) {
        double gidCount = playerData.count;
        TreeMap<Long, Double> datas = playerData.datas;
        int gid = playerData.gid;
        
        double leftCount = 0;
        if (subCount > gidCount) {
            leftCount = subCount - gidCount;
            subCount = gidCount;
        }
        
        List<Long> removeSourceIds = new ArrayList<>();
        for (Entry<Long, Double> entry : datas.entrySet()) {
            long sourceId = entry.getKey();
            double count = entry.getValue();
            double deltaCount = ((double) count / gidCount) * ((double) subCount);
            count = count - deltaCount;
            if (this.hp == 0) {
                count = 0;
            }
            
            if (count <= 1e-5) {
                removeSourceIds.add(sourceId);
            } else {
                playerData.UpdateWarriorCount(sourceId, -deltaCount);
            }

            /*
            //--dead data
            if (!deadData.containsKey(sourceId)) {
                deadData.put(sourceId, new TreeMap<>());
            }
            double deadCount = deadData.get(sourceId).containsKey(gid) ? deadData.get(sourceId).get(gid) : 0;
            deadCount = deadCount + deltaCount;
            deadData.get(sourceId).put(gid, deadCount);
             */
            Map<Integer, Double> userDeadData = deadData.computeIfAbsent(sourceId, k->new HashMap<>());
            userDeadData.put(gid, userDeadData.getOrDefault(gid,0d) + deltaCount);
        }
        
        
        if (removeSourceIds.size() > 0) {
            for (long sourceId : removeSourceIds) {
                playerData.RemovePlayer(sourceId);
                if (this.titanSpells != null) {
                    for (TitanSpell spell : this.titanSpells.values()) {
                        spell.RemovePlayer(sourceId);
                    }
                }

                if (this.warPlaneSpells != null) {
                    for (WarPlaneSpell spell : this.warPlaneSpells.values()) {
                        spell.RemovePlayer(sourceId);
                    }
                }
            }
        }
        
        return leftCount;
    }

    public HashMap<Long, HashMap<Integer, double[]>> GetAttackDetail(double deltaCount, WarriorPBConfig targetConfig, List<GidPlayerData> attackGidDatas) {
        HashMap<Long, HashMap<Integer, double[]>> result = new HashMap<>();
        double totalAttack = 0;
        for (GidPlayerData playerDatas : attackGidDatas) {
            totalAttack = totalAttack + playerDatas.attack;
        }

        if (totalAttack > 0) {
            for (GidPlayerData playerDatas : attackGidDatas) {
                double configAttack = playerDatas.config.attack;
                int gid = playerDatas.config.gid;
                for (Entry<Long, Double> entry : playerDatas.datas.entrySet()) {
                    long sourceId = entry.getKey();
                    double entryCount = entry.getValue(); //注意一下这里的命名和Lua不同，Lua支持同一个函数里面的命名覆盖，Java不支持
                    double attack = entryCount * configAttack;
                    double count = deltaCount * attack / totalAttack;
                    this.AddAttackData(sourceId, playerDatas.bindGid.getOrDefault(sourceId, gid), count, count * targetConfig.population, result);
                }
            }
        }

        return result;
    }

    public void AddAttackData(long sourceId, int gid, double killCount, double killPop, HashMap<Long, HashMap<Integer, double[]>> result) {
        Map<Integer, double[]> gidMap = result.computeIfAbsent(sourceId, k->new HashMap<>());
        double [] datas = gidMap.computeIfAbsent(gid, k->new double[2]);
        datas[0] = datas[0] + killCount; //Lua下标从1开始
        datas[1] = datas[1] + killPop; //Lua下标从1开始
    }

    public void UpdateTech(Map<Integer, Integer> playerTech, double count, double addRate) {
        TechData addTech = new TechData(this.battleRow, this.isAttackSide, this.wtype, this.battleManager.isPvp);
        addTech.Affect(playerTech, count);
        TechData.MixTech(this.tech, addTech, addRate);
    }
}
