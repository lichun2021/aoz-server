package com.camelgames.doomsdayserver.service.newminigame;

import com.camelgames.GameEnum;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledHero;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledTalent;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameHero;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameSkill;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameTalentConf.UnrivaledGameTalentLevelConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class UnrivaledCheaterDetectService {
    public static UnrivaledCheaterDetectService instance;

    private ConcurrentHashMap<Long, CheaterRecord> records = new ConcurrentHashMap<>();

    public UnrivaledCheaterDetectService() {
        instance = this;
        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {

            @Override
            public void exec() {
                if (Bootstrap.isStarted()) {
                    reset();
                }
            }
        }, Time.Day, Time.Day);
    }

    public void reset() {
        records.clear();
        LoggerService.debug("UnrivaledCheaterDetectService clear all records!");
    }

    private void logCheater(long userId, CheaterRecord record) {
        record.addCheatCount();
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        float paidAmount = PaymentService.instance.getPaidAmount(userId);
        RewardLog log = new RewardLog(wu.getCityLevel(), record.getCheatCount(), record.getCheatType(), record.getCheatMsg(), String.valueOf(paidAmount));
        log.setLogName("unrivaled_cheater");
        RequestContext.addRewardLog(userId, log);
        if (ValveManager.instance.getOpenUnrivaledCheck() == 2 && !record.isBan()) {
            // todo 是否直接封禁
            record.setBan(true);
        }
    }

    public boolean checkHeroes(long userId, Map heroes) {
        CheaterRecord record = records.computeIfAbsent(userId, r -> new CheaterRecord());
        record.cheatType = 0; // 检查之前先清理一次；
        record.checkHeroes(userId, heroes);
        if (record.bCheater()) {
            logCheater(userId, record);
        }
        return record.bCheater();
    }

    public boolean checkSkills(long userId, Map skills) {
        CheaterRecord record = records.computeIfAbsent(userId, r -> new CheaterRecord());
        record.cheatType = 0; // 检查之前先清理一次；
        record.checkSkills(userId, skills);
        if (record.bCheater()) {
            logCheater(userId, record);
        }
        return record.bCheater();
    }

    public boolean checkHp(UserInfo user, double hp, int totalHp) {
        CheaterRecord record = records.computeIfAbsent(user.getId(), r -> new CheaterRecord());
        record.cheatType = 0; // 检查之前先清理一次；
        record.checkHp(user, hp, totalHp);
        if (record.bCheater()) {
            logCheater(user.getId(), record);
        }
        return record.bCheater();
    }

    static class CheaterRecord {
        private int cheatType;
        private String msg;
        private boolean ban; // 是否已经封禁
        private int cheatCount;

        public boolean bCheater() {
            return cheatType > 0;
        }

        public int getCheatType() {
            return cheatType;
        }

        public String getCheatMsg() {
            return msg;
        }

        public boolean isBan() {
            return ban;
        }

        public void setBan(boolean ban) {
            this.ban = ban;
        }

        public int getCheatCount() {
            return cheatCount;
        }

        public void addCheatCount() {
            cheatCount++;
        }

        public void checkHeroes(long userId, Map heroes) {
            UserUnrivaledHero hero = UserNewMiniGameService.instance.findUserUnrivaledHero(userId);
            if (hero == null) {
                msg = "还未上阵英雄";
                cheatType = UnrivaledCheatType.EMPTY_HERO.id;
                return;
            }
            for (Object heroGid : heroes.keySet()) {
                if (!hero.getHeroGids().contains(Integer.valueOf(heroGid.toString()))) {
                    msg = "上阵英雄不符";
                    cheatType = UnrivaledCheatType.ERROR_HERO.id;
                    return;
                }
            }
        }

        public void checkSkills(long userId, Map skills) {
            UserUnrivaledHero hero = UserNewMiniGameService.instance.findUserUnrivaledHero(userId);
            if (hero == null) {
                msg = "还未上阵英雄";
                cheatType = UnrivaledCheatType.EMPTY_HERO.id;
                return;
            }
            for (Object skillId : skills.keySet()) {
                Map skill = (Map) skills.get(skillId);
                int level = (int) skill.get("Level");
                UnrivaledGameSkill skillConf = ConfigManager.getInstance().getUnrivaledGameSkillConfMap().get(Integer.valueOf(skillId.toString()));
                if (skillConf == null) {
                    msg = "技能id错误, skillId=" + skillId;
                    cheatType = UnrivaledCheatType.ERROR_SKILL.id;
                    return;
                }
                if (!hero.getHeroGids().contains(skillConf.getHeroId())) {
                    msg = "技能id所属副官未上阵, skillId=" + skillId;
                    cheatType = UnrivaledCheatType.ERROR_SKILL_FOR_HERO.id;
                    return;
                }
                if (level >= skillConf.getLevels().size()) {
                    msg = "技能等级超出上限, skillId=" + skillId + ", level=" + level;
                    cheatType = UnrivaledCheatType.ERROR_SKILL_LEVEL.id;
                }
            }
        }

        public void checkHp(UserInfo user, double hp, int totalHp) {
            double configHp = 0;
            UserUnrivaledHero hero = UserNewMiniGameService.instance.findUserUnrivaledHero(user.getId());
            for (int heroGid : hero.getHeroGids()) {
                UnrivaledGameHero heroConf = ConfigManager.getInstance().getUnrivaledGameHeroConfMap().get(heroGid);
                configHp += (heroConf.getLife() + HeroService.instance.getHeroAbility(user, heroGid) * heroConf.getPower2life());
            }
            List<UserUnrivaledTalent> talents = UserNewMiniGameService.instance.findUserUnrivaledTalent(user.getId());
            for (UserUnrivaledTalent talent : talents) {
                for (Entry<Integer, Integer> entry : talent.getLevels().entrySet()) {
                    int talentId = entry.getKey();
                    int level = entry.getValue();
                    UnrivaledGameTalentLevelConf talentConf = ConfigManager.getInstance().getUnrivaledGameTalentConf(talentId).getLevelConf(level);
                    for (int i = 0; i < talentConf.getEffect().size(); i += 2) {
                        if (talentConf.getEffect().get(i) == 50462922) {
                            configHp += talentConf.getEffect().get(i + 1);
                        }
                    }
                }
            }

            configHp *= (ConfigManager.getInstance().getUnrivaledGlobalConf().getTeamLifeFactor() / ConstantConfig.base_percent_value);

            if (totalHp > configHp) {
                msg = "totalHp超出配置, totalHp=" + totalHp + ", configHp=" + configHp;
                cheatType = UnrivaledCheatType.ERROR_TOTAL_HP.id;
                return;
            }

            if (hp > totalHp) {
                msg = "hp超出上限, hp=" + hp + ", totalHp=" + totalHp;
                cheatType = UnrivaledCheatType.ERROR_CURRENT_HP.id;
            }
        }
    }

    enum UnrivaledCheatType implements GameEnum {
        EMPTY_HERO(1), // 还未上阵英雄
        ERROR_HERO(2), //
        ERROR_SKILL(3),
        ERROR_SKILL_FOR_HERO(4),
        ERROR_SKILL_LEVEL(5),
        ERROR_TOTAL_HP(6),
        ERROR_CURRENT_HP(7),
        ;

        int id;
        UnrivaledCheatType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

}
