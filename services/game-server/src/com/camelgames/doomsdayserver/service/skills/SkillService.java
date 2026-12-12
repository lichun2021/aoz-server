package com.camelgames.doomsdayserver.service.skills;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.SkillStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.UserSkillConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishSkillEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UserTechService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.skills.processor.BattleFieldFirstAidProcessor;
import com.camelgames.doomsdayserver.service.skills.processor.ExpansionTeamProcessor;
import com.camelgames.doomsdayserver.service.skills.processor.FarmSpeedUpProcessor;
import com.camelgames.doomsdayserver.service.skills.processor.MassacreProcessor;
import com.camelgames.doomsdayserver.service.skills.processor.RecallAllTroopProcessor;
import com.camelgames.doomsdayserver.service.skills.processor.RichHarvestProcessor;
import com.camelgames.doomsdayserver.service.skills.processor.StaminaRecoverProcessor;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class SkillService {

    public static SkillService instance;

    protected GameStorageManager storageManager;

    public static Map<SkillType, SkillProcessor> skillProcessors = Maps.newHashMap();

    public static final Set<Class<? extends SkillProcessor>> ProcessorClazzCo = Sets.newConcurrentHashSet();

    static {
        ProcessorClazzCo.add(BattleFieldFirstAidProcessor.class);
        ProcessorClazzCo.add(ExpansionTeamProcessor.class);
        ProcessorClazzCo.add(FarmSpeedUpProcessor.class);
        ProcessorClazzCo.add(RecallAllTroopProcessor.class);
        ProcessorClazzCo.add(RichHarvestProcessor.class);
        ProcessorClazzCo.add(StaminaRecoverProcessor.class);
        ProcessorClazzCo.add(MassacreProcessor.class);

        try {
            for (Class<? extends SkillProcessor> clazz : ProcessorClazzCo) {
                SkillProcessor processor = clazz.newInstance();
                skillProcessors.put(processor.type(), processor);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public SkillService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserSkill userSkill) {
        this.storageManager.create(userSkill);
    }

    public void update(UserSkill userSkill) {
        this.storageManager.update(userSkill);

        UserInfo user = AccountService.instance.getUserInfo(userSkill.getUserId());
        CityService.instance.refreshUserEffects(user);
        CommonResponse.getUpdate(userSkill.getUserId()).add(ViewService.instance.createViewSkill(userSkill));
    }

    public void delete(UserSkill userSkill) {
        this.storageManager.delete(userSkill);
    }

    public List<UserSkill> findByUserId(long userId) {
        return this.storageManager.query(UserSkill.class, userId);
    }

    public UserSkill findSkillByGid(long userId, int gid) {
        UserSkill skill = null;

        List<UserSkill> skillList = this.findByUserId(userId);
        for (UserSkill temp : skillList) {
            if (temp.getGid() == gid) {
                skill = temp;
                break;
            }
        }

        if (skill == null) {
            skill = new UserSkill();
            skill.setUserId(userId);
            skill.setGid(gid);
            if (isLearnSkill(userId, gid)) {
                skill.learn();
            } else {
                skill.unlearn();
            }
            this.create(skill);
        }

        return skill;
    }

    public void processLogin(UserInfo user) {
        // 检查所有的技能是否已经开启
        for (UserSkillConf conf : ConfigManager.getInstance().getUserSkillConfMap().values()) {
            this.findSkillByGid(user.getId(), conf.getGid());
        }
        loadUserAllSkillEvent(user);
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        List<UserSkill> skillList = this.findByUserId(user.getId());
        if (skillList.size() > 0) {
            Map<Integer, Integer> map = new HashMap<Integer, Integer>();
            for (UserSkill skill : skillList) {
                if (skill.isInBuff()) {
                    UserSkillConf conf = ConfigManager.getInstance().getUserSkillConfMap().get(skill.getGid());
                    List<Integer> effects = conf.getEffect();
                    for (int i = 0; i < effects.size(); i += 2) {
                        GameUtility.addAnyValue(map, effects.get(i), effects.get(i + 1));
                    }
                }
            }
            return map;
        } else {
            return null;
        }
    }

    public int getTechEffectValue(UserInfo user, TechEffectType type) {
        int count = 0;

        List<UserSkill> skillList = this.findByUserId(user.getId());
        for (UserSkill skill : skillList) {
            if (skill.isInBuff()) {
                UserSkillConf conf = ConfigManager.getInstance().getUserSkillConfMap().get(skill.getGid());
                if (conf != null) {
                    count += conf.getEffect(type.id());
                }
            }
        }

        return count;
    }

    public Object useSkill(long userId, int gid) {
        LoggerService.debug("SkillService.useSkill, user={}, gid={}", userId, gid);
        SkillType skillType = IdEnum.get(SkillType.class, gid);

        UserSkill skill = this.findSkillByGid(userId, gid);
        Assertion.isTrue(skill.isLearned(), RPCErrorType.ErrorDataError, "user %d skill %d status %d", userId, gid, skill.getState().id());

        return skillProcessors.get(skillType).use(userId);
    }

    public boolean isLearnSkill(long userId, int gid) {
        return UserTechService.instance.findById(userId).getTechs().containsKey(gid);
    }

    public void useInCDSkill(long userId, SkillType type) {
        UserSkill skill = SkillService.instance.findSkillByGid(userId, type.id());
        skill.inCD();
        SkillService.instance.update(skill);

        ScheduleEventManager.instance.submit(new FinishSkillEvent(userId, skill.getState(), skill.getGid(), skill.getFinishTime()));
    }

    public void checkIsOpen(long userId, int gid) {
        if (SkillType.isSkill(gid)) {
            UserSkill skill = findSkillByGid(userId, gid);
            if (skill.getState() == SkillStatus.unlearned) {
                skill.learn();
                this.update(skill);
            }
            CommonResponse.getUpdate(userId).add(ViewService.instance.createViewSkill(skill));
        }
    }

    public void loadSkillEvent(UserSkill skill) {
        loadSkillEvent(skill.getUserId(), skill.getState(), skill.getGid(), skill.getFinishTime());
    }

    public void loadSkillEvent(long userId, SkillStatus state, int gid, int finishTime) {
        if (state == SkillStatus.inCD) {
            ScheduleEventManager.instance.submit(new FinishSkillEvent(userId, state, gid, finishTime));
        } else if (state == SkillStatus.inBuff) { // 处理类型复杂点
            if (gid == SkillType.RichHarvest.id() || gid == SkillType.StaminaRecover.id() || gid == SkillType.RecallAllTroop.id()) {
                // 比较特殊,处于inBuff状态时,理论上不可能出现这种情况，加个容错处理
                LoggerService.error("user %d skill %d finishTime %d not zero", userId, gid, finishTime);

                UserSkill skill = SkillService.instance.findSkillByGid(userId, gid);
                skill.learn();
                SkillService.instance.update(skill);
            } else if (gid == SkillType.FarmSpeedUp.id() || gid == SkillType.ExpansionTeam.id()) {
                ScheduleEventManager.instance.submit(new FinishSkillEvent(userId, state, gid, finishTime));
            } else if (gid == SkillType.BattleFieldFirstAid.id()) {
                // 比较特殊,处于inBuff状态时,没有过期时间
            }
        }
    }

    public void loadUserAllSkillEvent(UserInfo user) {
        boolean load = false;
        if (user.isJumpedCrossWar()) {
            if (user.getJumpedServerId() == ConstantConfig.server_id) {
                load = true;
            } else {
                load = false;
            }
        } else {
            load = true;
        }
        if (load) {
            List<UserSkill> skills = SkillService.instance.findByUserId(user.getId());
            for (UserSkill skill : skills) {
                SkillService.instance.loadSkillEvent(skill);
            }
        }
    }

}
