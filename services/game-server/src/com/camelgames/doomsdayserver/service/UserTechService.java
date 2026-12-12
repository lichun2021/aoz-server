package com.camelgames.doomsdayserver.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserTech;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.EquipConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.UserTechConf;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSkill;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.rpc.RPCErrorType;

public class UserTechService {

    public static UserTechService instance;

    private GameStorageManager storageManager;

    public UserTechService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserTech t) {
        this.storageManager.create(t);
    }

    public void update(UserTech t) {
        this.storageManager.update(t);
    }

    public void delete(UserTech t) {
        this.storageManager.delete(t);
    }

    public UserTech findById(long userId) {
        UserTech tech = this.storageManager.getCross(UserTech.class, userId);
        if (tech == null) {
            tech = new UserTech();
            tech.setUserId(userId);
            UserTechService.instance.create(tech);
        }
        return tech;
    }

    public void processLogin(UserInfo user) {
        UserTechService.instance.findById(user.getId());
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        UserTech userTech = UserTechService.instance.findById(user.getId());
        if (userTech != null) {
            // 玩家科技加成
            for (Entry<Integer, Integer> ent : userTech.getTechs().entrySet()) {
                int gid = ent.getKey();
                if (SkillType.isSkill(gid)) { // 技能的效果加成单独计算，不放入池子中
                    continue;
                }
                TypeCount tc = EquipConfManager.getInstance().getTypeCountByTech(gid, ent.getValue());
                if (tc != null) {
                    GameUtility.addAnyValue(map, tc.type, tc.count);
                }
            }
        }
        return map;
    }

    public int getTechEffectValue(UserInfo user, TechEffectType type) {
        int count = 0;
        UserTech userTech = UserTechService.instance.findById(user.getId());
        if (userTech != null) {
            // 玩家科技加成
            for (Entry<Integer, Integer> ent : userTech.getTechs().entrySet()) {
                int gid = ent.getKey();
                if (SkillType.isSkill(gid)) { // 技能的效果加成单独计算，不放入池子中
                    continue;
                }
                TypeCount tc = EquipConfManager.getInstance().getTypeCountByTech(gid, ent.getValue());
                if (tc != null && tc.type == type.id()) {
                    count += tc.count;
                }
            }
        }
        return count;
    }
    
    public List<Integer> getDefaultTech(long userId) {
        UserTech userTech = UserTechService.instance.findById(userId);
        return userTech == null ? new ArrayList<Integer>() {
        } : GameUtility.convertMapToIntList(userTech.getDefaultTechs());
    }

    public List<Integer> getTech(long userId) {
        UserTech userTech = UserTechService.instance.findById(userId);
        return GameUtility.convertMapToIntList(userTech.getTechs());
    }

    public int calcLeftTechPoint(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserTech userTech = UserTechService.instance.findById(userId);

        // 计算剩余技能点数
        int totalPoint = ConfigManager.getInstance().getUserLevelConfMap().get(user.getLevel()).getTotalTechCount();

        int usedPoint = 0;
        for (Entry<Integer, Integer> ent : userTech.getTechs().entrySet())
            usedPoint += ent.getValue() + 1;

        return totalPoint - usedPoint;
    }

    public void reset(UserInfo user) {
        UserTech userTech = UserTechService.instance.findById(user.getId());

        Assertion.isTrue(userTech.getTechs().size() != 0, RPCErrorType.ErrorDataError, "user %d can't reset user tech, current tech %s", user.getId(), JSON.toJSONString(userTech.getTechs()));

        userTech.clearTech();

        UserTechService.instance.update(userTech);

        CommonResponse.getUpdate(user.getId()).skillPoints = UserTechService.instance.calcLeftTechPoint(user.getId());
        CommonResponse.getUpdate(user.getId()).userTech = UserTechService.instance.getTech(user.getId());

        CityService.instance.refreshUserEffects(user);

        List<ViewSkill> skills = ViewService.instance.createViewSkills(user.getId());
        for (ViewSkill skill : skills) {
            CommonResponse.getUpdate(user.getId()).add(skill);
        }
    }


    public boolean canUpgradeTech(long userId, int techGid) {
        boolean open = false;

        UserTech userTech = UserTechService.instance.findById(userId);

        UserTechConf conf = ConfigManager.getInstance().getUserTechConfMap().get(techGid);
        Assertion.notNull(conf, "user tech conf %d not exists", techGid);

        if (conf.getPreTechData().size() == 0) {
            open = true;
        } else {
            for (Reward condition : conf.getPreTechData()) {
                if (userTech.getTechLevel(condition.getId()) >= condition.getLevel()) {
                    open = true; // 玩家科技不会出现与的情况
                    break;
                }
            }
        }

        return open;
    }

}
