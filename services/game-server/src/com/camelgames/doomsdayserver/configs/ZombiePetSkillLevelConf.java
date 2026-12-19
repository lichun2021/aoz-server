package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.ZombiePetSkillType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.JsonUtils;

public class ZombiePetSkillLevelConf extends MessageBase {
    int gid;
    int petGid;
    int level;
    int cd; //如果为0表示是被动技能，直接生效
    List<Integer> effectOriginalData; //效果的原始配置值，用来发给前端

    List<Integer> effects; //被动效果列表，格式是gid, count, gid, count,....
    List<Reward> effectRewards; //使用后的奖励
    int effectCount; //使用后直接获取的丧尸士兵数目


	public void init(Row row) {
        gid = row.getInt("gid");
        petGid = row.getInt("petGid");
        level = ConfUtil.getDataLevel(row.getInt("level"));
        cd = row.getInt("cd", 0);
        effectOriginalData = GameUtility.splitAsIntegerList(row.getString("effectdata", null), ",");
        Assertion.isTrue(ZombiePetSkillType.isSkill(gid), "gid %d not zombie pet skill!!", gid);
        ZombiePetSkillType skillType = IdEnum.get(ZombiePetSkillType.class, gid);
        switch (skillType) {
        case GainBioMaterial:
            effectRewards = new ArrayList<Reward>();
            for (int i = 0; i < effectOriginalData.size(); i += 3) {
                effectRewards.add(new Reward(effectOriginalData.get(i), ConfUtil.getDataLevel(effectOriginalData.get(i + 1)), effectOriginalData.get(i + 2)));
            }
            break;
        case AddBioSoldier:
            Assertion.isTrue(effectOriginalData.size() == 1, "zombie pet effect data error!zombiePetGid: %s, effectData=%s", skillType.toString(),
                    JsonUtils.toString(effectOriginalData));
            effectCount = effectOriginalData.get(0);
            break;
        case BioSoldierEffect:
            Assertion.isTrue(effectOriginalData.size() % 2 == 0, "zombie pet effect data error!zombiePetGid: %s, effectData=%s", skillType.toString(),
                    JsonUtils.toString(effectOriginalData));
            this.effects = new ArrayList<>(effectOriginalData);
            break;
        case Creator:
            Assertion.isTrue(effectOriginalData.size() >= 4, "zombie pet creator effect data error!zombiePetGid: %s, effectData=%s", skillType.toString(),
                    JsonUtils.toString(effectOriginalData));
            effectRewards = new ArrayList<Reward>();
            effectRewards.add(new Reward(effectOriginalData.get(0), ConfUtil.getDataLevel(effectOriginalData.get(1)), effectOriginalData.get(2)));
            effectCount = effectOriginalData.get(3);
            break;
        }
    }

    public static ZombiePetSkillLevelConf createCreatorSkillConf(int level, int cd, int itemGid, int itemLevel, int materialCount, int soldierCount) {
        ZombiePetSkillLevelConf conf = new ZombiePetSkillLevelConf();
        conf.gid = ZombiePetSkillType.Creator.id();
        conf.petGid = GlobalType.zombiePet2.id();
        conf.level = level;
        conf.cd = cd;
        conf.effectOriginalData = new ArrayList<Integer>(4);
        conf.effectOriginalData.add(itemGid);
        conf.effectOriginalData.add(itemLevel);
        conf.effectOriginalData.add(materialCount);
        conf.effectOriginalData.add(soldierCount);
        conf.effectRewards = new ArrayList<Reward>(1);
        conf.effectRewards.add(new Reward(itemGid, ConfUtil.getDataLevel(itemLevel), materialCount));
        conf.effectCount = soldierCount;
        return conf;
    }
    
    @MessageField(name = "gid", comments = "技能gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "pet_gid", comments = "绑定的宝宝gid")
    public int getPetGid() {
        return petGid;
    }

    @MessageField(name = "lv", comments = "技能等级，从0开始")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "cd", comments = "技能cd, 0表示被动技能，一直生效")
    public int getCd() {
        return cd;
    }

    @MessageField(name = "effect", comments = "技能效果，int数组,根据不同技能格式含义不同")
    public List<Integer> getEffectOriginalData() {
        return effectOriginalData;
    }

    public List<Integer> getEffects() {
        return effects;
    }

    public List<Reward> getEffectRewards() {
        return effectRewards;
    }

    public int getEffectCount() {
        return effectCount;
    }

}
