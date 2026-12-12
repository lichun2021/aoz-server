package com.camelgames.doomsdayserver.service.skills.processor;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.BuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.schedule.FinishSkillEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.skills.SkillProcessor;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 0025817: 主动技能丰收的效果调整
 * 
 * 丰收效果改成不受 资源产量提升 道具的影响。
 */
public class RichHarvestProcessor extends SkillProcessor {

    @Override
    protected Object doUse(UserInfo user, UserSkill skill) {
        // 计算6小时产出
        int time = (int) (6 * Time.Hour / Time.Second);

        Map<Integer, Integer> resourceMap = Maps.newHashMap();
        List<Building> builds = CityService.instance.getBuildings(user.getId());
        for (Building building : builds) {
            if (building.getGid() == GlobalType.cityMagicCrystalOre.id())
                continue;
            if (GlobalType.isCityResourceBuilding(building.getGid())) {
                GlobalType buildingType = GlobalType.get(building.getGid());
                GlobalType productionType = GlobalType.getResourceTypeByBuildingType(buildingType);
                int productCount = getResourceOfResourceBuilding(user, building, time);
                if (resourceMap.containsKey(productionType.id())) {
                    productCount += resourceMap.get(productionType.id());
                }
                resourceMap.put(productionType.id(), productCount);
            }
        }
        RewardService.getInstance().giveReward(user, resourceMap);

        skill.inCD();
        SkillService.instance.update(skill);

        ScheduleEventManager.instance.submit(new FinishSkillEvent(user.getId(), skill.getState(), skill.getGid(), skill.getFinishTime()));

        List<Reward> rewards = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : resourceMap.entrySet()) {
            rewards.add(new Reward(ent.getKey(), ItemInfo.DefaultLevel, ent.getValue()));
        }
        return rewards;
    }

    @Override
    public SkillType type() {
        return SkillType.RichHarvest;
    }

    public int getResourceOfResourceBuilding(UserInfo user, Building building, int time) {
        GlobalType buildingType = GlobalType.get(building.getGid());
        GlobalType productionType = GlobalType.getResourceTypeByBuildingType(buildingType);
        String prefix = productionType.name();
        TechEffectType amountAddType = TechEffectType.valueOf(prefix + "Production");
        TechEffectType percentAddType = TechEffectType.valueOf(prefix + "ProductionPercent");
        TechEffectType stockType = TechEffectType.valueOf(prefix + "Stock");
        int amountAddValue = BuildingConfManager.getInstance().getBuildingEffect(building, amountAddType);

        int percentAddValue = CityService.instance.getUserEffectValue(user, percentAddType);
        percentAddValue += CityService.instance.getUserEffectValue(user, TechEffectType.resProductionRate);

        int productionAddItemEffect = getProductionAddItemEffect(user, buildingType);
        percentAddValue = Math.max(0, percentAddValue - productionAddItemEffect);

        int stock = BuildingConfManager.getInstance().getBuildingEffect(building, stockType);
        stock = (int) (stock * (1.0 + percentAddValue / ConstantConfig.base_percent_value));
        int count = (int) (amountAddValue * (1.0 + percentAddValue / ConstantConfig.base_percent_value) * time / ConstantConfig.seconds_per_hour);
        return Math.min(stock, count);
    }

    private int getProductionAddItemEffect(UserInfo user, GlobalType gt) {
        int value = 0;
        CityBuff buff = null;
        if (gt == GlobalType.cityOilMine) {
            buff = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemOilProductionAdd);
        } else if (gt == GlobalType.cityFoodMine) {
            buff = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemFoodProductionAdd);
        } else if (gt == GlobalType.cityIronMine) {
            buff = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemIronProductionAdd);
        } else if (gt == GlobalType.cityRareEarthMine) {
            buff = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemRareEarthProductionAdd);
        }

        if (buff != null && buff.isTakeEffect()) {
            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(buff.getGid(), buff.getLevel());
            if (conf != null) {
                value = conf.getEffectValue1();
            }
        }

        return value;
    }

}
