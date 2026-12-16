package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.GameEnums.FighterStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.FighterShareInfo;
import com.camelgames.doomsdayserver.bean.FighterSkill;
import com.camelgames.doomsdayserver.bean.FighterSkin;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.mail.SpyFighter;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.FighterAdvanceConf;
import com.camelgames.doomsdayserver.configs.FighterConfManager;
import com.camelgames.doomsdayserver.configs.FighterLevelConf;
import com.camelgames.doomsdayserver.configs.FighterSkillConf;
import com.camelgames.doomsdayserver.configs.FighterSkillConf.FighterSkillLevelConf;
import com.camelgames.doomsdayserver.configs.FighterSkinConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkin;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FighterService {
    public static FighterService instance;
    protected GameStorageManager storageManager;

    public FighterService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createFighter(Fighter fighter) {
        storageManager.create(fighter);
    }

    public void updateFighter(Fighter fighter) {
        storageManager.update(fighter);
        CommonResponse.addUpdateView(fighter.getUserId(), ViewService.instance.createFighterView(fighter));
    }

    public void createFighterSkill(FighterSkill fighterSkill, boolean check) {
        storageManager.create(fighterSkill);
        CommonResponse.addCreateView(fighterSkill.getUserId(), ViewService.instance.createFighterSkillView(fighterSkill, check));
    }

    public void updateFightSkill(FighterSkill fighterSkill, boolean check) {
        storageManager.update(fighterSkill);
        CommonResponse.addUpdateView(fighterSkill.getUserId(), ViewService.instance.createFighterSkillView(fighterSkill, check));
    }

    public void createFighterSkin(FighterSkin fighterSkin) {
        storageManager.create(fighterSkin);
        CommonResponse.getUpdate(fighterSkin.getUserId()).fighterSkins = ViewService.instance.createAllFighterSkinView(fighterSkin.getUserId());
    }

    public void updateFighterSkin(FighterSkin fighterSkin) {
        storageManager.update(fighterSkin);
        CommonResponse.getUpdate(fighterSkin.getUserId()).fighterSkins = ViewService.instance.createAllFighterSkinView(fighterSkin.getUserId());
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    public List<Fighter> getFighters(long userId) {
        return this.findByOwnerId(Fighter.class, userId);
    }

    public List<FighterSkin> getFighterSkins(long userId) {
        return this.findByOwnerId(FighterSkin.class, userId);
    }

    public List<Fighter> getActiveFighters(long userId) {
        List<Fighter> fighters = getFighters(userId);
        return fighters.stream().filter(Fighter::isActive).collect(Collectors.toList());
    }

    public List<FighterSkill> getFighterSkills(long userId) {
        return this.findByOwnerId(FighterSkill.class, userId);
    }

    public Fighter getUserFighterById(long userId, Long fighterId) {
        if (fighterId != null) {
            List<Fighter> fighters = getFighters(userId);
            for (Fighter fighter : fighters) {
                if (fighter.getId() == fighterId) {
                    return fighter;
                }
            }
        }
        return null;
    }

    public Fighter getFighter(long userId, int number) {
        List<Fighter> fighters = getFighters(userId);
        Fighter fighter = null;
        for (Fighter plane : fighters) {
            if (plane.getNumber() == number) {
                fighter = plane;
                break;
            }
        }
        return fighter;
    }

    public List<FighterSkin> getFighterSkinByFighterId(long userId, long fighterId) {
        List<FighterSkin> fighterSkins = Lists.newArrayList();
        List<FighterSkin> skins = getFighterSkins(userId);
        for (FighterSkin skin : skins) {
            if (skin.getFighterId() == fighterId) {
                fighterSkins.add(skin);
            }
        }
        return fighterSkins;
    }

    public FighterSkin getFighterSkin(long userId, long fighterId, int skinGid) {
        List<FighterSkin> skins = getFighterSkins(userId);
        for (FighterSkin skin : skins) {
            if (skin.getFighterId() == fighterId && skin.getSkinGid() == skinGid) {
                return skin;
            }
        }
        return null;
    }

    public Fighter getMainFighter(long userId) {
        return getFighter(userId, 1);
    }

    public FighterSkill getFighterSkill(long userId, int skillGid) {
        List<FighterSkill> fighterSkills = getFighterSkills(userId);
        FighterSkill fighterSkill = null;
        for (FighterSkill skill : fighterSkills) {
            if (skill.getGid() == skillGid) {
                fighterSkill = skill;
                break;
            }
        }
        return fighterSkill;
    }

    public void processLogin(UserInfo user) {
        checkUserFighterOpen(user);
        checkUserFighterIdle(user.getId());
    }

    private void checkUserFighterOpen(UserInfo user) {
        List<Integer> fighterOpenLevel = GlobalConf.instance.getFighterOpenLevel();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        List<Integer> numbers = Lists.newArrayList();
        for (int i = 0; i < fighterOpenLevel.size(); ++i) {
            if (cityLevel >= ConfUtil.getDataLevel(fighterOpenLevel.get(i))) {
                numbers.add(i + 1);
            }
        }
        List<Integer> fighterNumber = getFighters(user.getId()).stream().map(Fighter::getNumber).collect(Collectors.toList());
        for (Integer number : numbers) {
            if (!fighterNumber.contains(number)) {
                createFighter(user.getId(), number);
                if (number == 1) {
                    List<Reward> rewards = GlobalConf.instance.getFighterRewards();
                    RewardService.getInstance().giveRewards(user, rewards);
                }
            }
        }
    }

    private void checkUserFighterIdle(long userId) {
        List<Fighter> fighters = getActiveFighters(userId);
        for (Fighter fighter : fighters) {
            if (!fighter.isIdle()) {
                TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, fighter.getTroopId());
                if (troopInfo == null) {
                    fighter.setTroopId(0);
                    updateFighter(fighter);
                }
            }
        }
    }

    private Fighter createFighter(long userId, int number) {
        FighterLevelConf conf = FighterConfManager.getInstance().getInitFighterLevelConf();
        Fighter fighter = new Fighter();
        fighter.setUserId(userId);
        fighter.setNumber(number);
        fighter.setGid(conf.getGid());
        fighter.setLevel(conf.getLevel());
        fighter.setXp(0);
        fighter.setStatus(FighterStatus.inactive);
        createFighter(fighter);
        return fighter;
    }

    public void processCityUpgrade(UserInfo user, int cityLevel) {
        List<Integer> fighterOpenLevel = GlobalConf.instance.getFighterOpenLevel();
        for (int i = 0; i < fighterOpenLevel.size(); ++i) {
            if (cityLevel == ConfUtil.getDataLevel(fighterOpenLevel.get(i))) {
                Fighter fighter = createFighter(user.getId(), i + 1);
                CommonResponse.addCreateView(user.getId(), ViewService.instance.createFighterView(fighter));
                if (i == 0) {
                    List<Reward> rewards = GlobalConf.instance.getFighterRewards();
                    RewardService.getInstance().giveRewards(user, rewards);
                }
                break;
            }
        }
    }

    public void changeFighterName(UserInfo user, long fighterId, String name) {
        name = StringUtils.trim(name);
        name = name.replace("%", "");
        name = GameUtility.eraseEmojis(name);
        Assertion.isTrue(name.length() <= 16 && name.length() >= 2, RPCErrorType.ErrorDataError, "fighter name length must in range [2,16]");
        Assertion.isTrue(ServerUtility.checkInvalidChar(name), RPCErrorType.ErrorSetNameInvalidChar, "fighter %d invalid name", user.getId());
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getFighterChangeNameMojo());
        BadWordManager.instance.checkInvalidName(user.getId(), name);
        Fighter fighter = getUserFighterById(user.getId(), fighterId);
        checkFighter(fighter, user.getId(), fighterId);
        Fighter mainFighter;
        if (fighter.getNumber() == 1) {
            mainFighter = fighter;
        } else {
            mainFighter = getMainFighter(user.getId());
        }
        int cd = mainFighter.getNextNameResetTime() - Time.nowInt();
        Assertion.isTrue(cd <= 0, RPCErrorType.ErrorSetStarNameLimit, "user %d set fighter name cd %ds", user.getId(), cd);
        fighter.setName(name);
        updateFighter(fighter);
    }

    public void activeFighter(UserInfo user, long fighterId) {
        Fighter fighter = getUserFighterById(user.getId(), fighterId);
        Assertion.notNull(fighter, RPCErrorType.ErrorDataError, "user fighter is null, userId: %d, fighterId: %d", user.getId(), fighterId);
        Assertion.isTrue(!fighter.isActive(), RPCErrorType.ErrorDataError, "user fighter is inactive, userId: %d, fighterId: %d", user.getId(), fighterId);
        fighter.setStatus(FighterStatus.active);
        updateFighter(fighter);
        checkUserInitFighterSkill(user.getId());
        UserStatisticService.instance.refreshFighter(user);
    }

    public void addFighterXp(UserInfo user, long fighterId, List<Reward> rewards, int increaseXp) {
        Fighter fighter = getUserFighterById(user.getId(), fighterId);
        checkFighter(fighter, user.getId(), fighterId);
        int beforeLevel = fighter.getLevel();
        int beforeXp = fighter.getXp();
        int maxLevel = FighterConfManager.getInstance().getFighterMaxLevel();
        int xp = beforeXp + increaseXp;
        int newLevel = beforeLevel;
        for (int level = beforeLevel; level <= maxLevel; ++level) {
            FighterLevelConf fighterLevelConf = FighterConfManager.getInstance().getFighterLevelConf(level);
            if (level >= maxLevel) {
                xp = 0;
                newLevel = level;
                break;
            } else {
                if (xp >= fighterLevelConf.getCostExp()) {
                    xp -= fighterLevelConf.getCostExp();
                } else {
                    newLevel = level;
                    break;
                }
            }
        }
        fighter.setLevel(newLevel);
        fighter.setXp(xp);
        int oldGid = fighter.getGid();
        FighterLevelConf conf = FighterConfManager.getInstance().getFighterLevelConf(newLevel);
        fighter.setGid(conf.getGid());
        updateFighter(fighter);
        if (oldGid != fighter.getGid()) {
            WorldUserManager.getInstance().refreshUser(user.getId());
        }
        UserStatisticService.instance.refreshFighter(user);
        int advance = fighter.getAdvance();
        int advanceNum = fighter.getAdvanceNum();
        List<Integer> s = Lists.newArrayList(beforeLevel, fighter.getLevel(), beforeXp, fighter.getXp(), advance, advance, advanceNum, advanceNum);
        recordLeveUpLog(user.getId(), rewards, "addFighterXp", fighter.getNumber(), GameUtility.convertListToString(s));
    }

    public void advanceFighter(UserInfo user, long fighterId) {
        Fighter fighter = getUserFighterById(user.getId(), fighterId);
        checkFighter(fighter, user.getId(), fighterId);
        int beforeAdvance = fighter.getAdvance();
        int beforeAdvanceNum = fighter.getAdvanceNum();
        FighterAdvanceConf fighterAdvanceConf = FighterConfManager.getInstance().getFighterAdvanceConf(beforeAdvance);
        int maxAdvance = FighterConfManager.getInstance().getFighterMaxAdvanceLevel();
        Assertion.isTrue(beforeAdvance < maxAdvance || (beforeAdvance == maxAdvance && beforeAdvanceNum <= fighterAdvanceConf.getRankNum()), RPCErrorType.ErrorDataError,
                "user fighter advance error. userId: %d, fighter advance: %d, fighter advanceNum: %d", user.getId(), beforeAdvance, beforeAdvanceNum);
        List<Reward> costItem = fighterAdvanceConf.getCost();
        RewardService.getInstance().pay(user, costItem);
        int oldAdvance = fighter.getAdvance();
        if (oldAdvance == maxAdvance) {
            fighter.setAdvanceNum(beforeAdvanceNum + 1);
        } else {
            if (fighterAdvanceConf.getRankNum() == beforeAdvanceNum + 1) {
                fighter.setAdvance(oldAdvance + 1);
                fighter.setAdvanceNum(0);
            } else {
                fighter.setAdvanceNum(beforeAdvanceNum + 1);
            }
        }
        updateFighter(fighter);
        int newAdvance = fighter.getAdvance();
        int newAdvanceNum = fighter.getAdvanceNum();
        FighterAdvanceConf checkSkillsConf;
        FighterAdvanceConf nextAdvanceConf = FighterConfManager.getInstance().getFighterAdvanceConf(oldAdvance + 1);
        if (oldAdvance != newAdvance) {
            checkSkillsConf = nextAdvanceConf;
            FighterSkill fighterSkill = getFighterSkill(user.getId(), checkSkillsConf.getActiveSkill());
            if (fighterSkill == null) {
                fighterSkill = new FighterSkill();
                fighterSkill.setUserId(user.getId());
                fighterSkill.setGid(checkSkillsConf.getActiveSkill());
                fighterSkill.setLevel(0);
                createFighterSkill(fighterSkill, false);
            } else {
                CommonResponse.addCreateView(fighterSkill.getUserId(), ViewService.instance.createFighterSkillView(fighterSkill, false));
            }
        } else {
            checkSkillsConf = fighterAdvanceConf;
        }
        List<Integer> passiveUnlock = checkSkillsConf.getPassiveUnlock();
        List<Integer> passiveSkillGids = checkSkillsConf.getPassiveSkill();
        for (int i = 0; i < passiveUnlock.size(); ++i) {
            if (newAdvanceNum >= passiveUnlock.get(i)) {
                int passiveFighterSkillGid = passiveSkillGids.get(i);
                FighterSkill passiveFighterSkill = getFighterSkill(user.getId(), passiveFighterSkillGid);
                if (passiveFighterSkill == null) {
                    passiveFighterSkill = new FighterSkill();
                    passiveFighterSkill.setUserId(user.getId());
                    passiveFighterSkill.setGid(passiveFighterSkillGid);
                    passiveFighterSkill.setLevel(0);
                    createFighterSkill(passiveFighterSkill, false);
                } else {
                    CommonResponse.addCreateView(passiveFighterSkill.getUserId(), ViewService.instance.createFighterSkillView(passiveFighterSkill, false));
                }
            }
        }
        WorldUserManager.getInstance().refreshUser(user.getId());
        UserStatisticService.instance.refreshFighter(user);
        com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.onFighterAdvanced(user, fighter);
        int level = fighter.getLevel();
        int xp = fighter.getXp();
        List<Integer> s = Lists.newArrayList(level, level, xp, xp, beforeAdvance, newAdvance, beforeAdvanceNum, newAdvanceNum);
        recordLeveUpLog(user.getId(), costItem, "advanceFighter", fighter.getNumber(), GameUtility.convertListToString(s));
    }

    public void resetFighter(UserInfo user, long fighterId) {
        Fighter fighter = getUserFighterById(user.getId(), fighterId);
        checkFighter(fighter, user.getId(), fighterId);
        Fighter mainFighter;
        boolean needUpdateMainFighter = false;
        if (fighter.getNumber() == 1) {
            mainFighter = fighter;
        } else {
            mainFighter = getMainFighter(user.getId());
            needUpdateMainFighter = true;
            checkFighter(mainFighter, user.getId(), fighterId);
        }
        long now = Time.nowInt();
        int fighterResetCD = GlobalConf.instance.getFighterResetCD();
        float fighterResetRate = GlobalConf.instance.getFighterResetRate();
        Assertion.isTrue(now > mainFighter.getLastResetTime() + fighterResetCD, RPCErrorType.ErrorDataError, "user fighter in reset cd. last reset time: %d", mainFighter.getLastResetTime());
        Fighter highestFighter = findHighestAdvanceFighter(user.getId());
        boolean needRefreshSkill = highestFighter.getNumber() == fighterId;
        // 重置等级
        List<FighterLevelConf> fighterLevelConfs = ConfigManager.getInstance().getFighterLevelConfs();
        int totalXp = 0;
        for (int i = 0; i < fighter.getLevel(); ++i) {
            totalXp += fighterLevelConfs.get(i).getCostExp();
        }
        totalXp += fighter.getXp();
        ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(GlobalType.fighterXp.id(), 0);
        int count = (int) (totalXp * fighterResetRate / levelConf.getEffectValue1());
        Assertion.isTrue(count > 0, RPCErrorType.ErrorDataError, "fighter Xp too small. userId: %d, fighter id: %d, fighterXp: %d", user.getId(), fighterId, totalXp);
        RewardService.getInstance().giveReward(user, GlobalType.fighterXp.id(), count, 0);
        fighter.setLevel(0);
        fighter.setXp(0);
        // 重置改装
        List<FighterAdvanceConf> fighterAdvanceConfs = ConfigManager.getInstance().getFighterAdvanceConfs();
        List<Reward> realCost = Lists.newArrayList();
        List<Reward> realRatedCost = Lists.newArrayList();
        for (int i = 0; i < fighter.getAdvance(); ++i) {
            FighterAdvanceConf fighterAdvanceConf = fighterAdvanceConfs.get(i);
            for (Reward reward : fighterAdvanceConf.getCost()) {
                realCost.add(new Reward(reward.getId(), reward.getLevel(), reward.getCount() * fighterAdvanceConf.getRankNum()));
            }
        }
        FighterAdvanceConf fighterAdvanceConf = fighterAdvanceConfs.get(fighter.getAdvance());
        for (Reward reward : fighterAdvanceConf.getCost()) {
            realCost.add(new Reward(reward.getId(), reward.getLevel(), reward.getCount() * fighter.getAdvanceNum()));
        }
        RewardUtil.combine(realCost);
        for (Reward reward : realCost) {
            realRatedCost.add(new Reward(reward.getId(), reward.getLevel(), (int) (reward.getCount() * fighterResetRate)));
        }
        RewardService.getInstance().giveRewards(user, realRatedCost);
        fighter.setAdvance(0);
        fighter.setAdvanceNum(0);
        mainFighter.setLastResetTime(now);
        updateFighter(fighter);
        if (needUpdateMainFighter) {
            updateFighter(mainFighter);
        }
        if (needRefreshSkill) {
            CommonResponse.getMessage(user.getId()).getAll().fighterSkills = ViewService.instance.createFighterSkillView(user.getId());
        }
        UserStatisticService.instance.refreshFighter(user);
    }

    public AllianceChat shareFighter(UserInfo user, long fighterId) {
        Fighter fighter = getUserFighterById(user.getId(), fighterId);
        checkFighter(fighter, user.getId(), fighterId);
        FighterShareInfo fighterShareInfo = new FighterShareInfo(fighter);
        return ChatService.instance.addShareFighterMessage(user, fighterShareInfo);
    }

    public void upgradeFighterSkill(UserInfo user, int skillGid) {
        FighterSkill fighterSkill = getFighterSkill(user.getId(), skillGid);
        Assertion.notNull(fighterSkill, RPCErrorType.ErrorDataError, "user fighter skill is null. userId: %d, skillGid: %d", user.getId(), skillGid);
        Fighter highestLevelFighter = findHighestLevelFighter(user.getId());
        FighterLevelConf fighterLevelConf = FighterConfManager.getInstance().getFighterLevelConf(highestLevelFighter.getLevel());
        int maxSkillLevel = ConfUtil.getDataLevel(fighterLevelConf.getSkillLevelMax());
        int beforeLevel = fighterSkill.getLevel();
        Assertion.isTrue(beforeLevel < maxSkillLevel, RPCErrorType.ErrorDataError, "fighter skill level error.user highest level: %d, maxSkillLevel: %d", beforeLevel,
                maxSkillLevel);
        FighterSkillLevelConf fighterSkillLevelConf = FighterConfManager.getInstance().getFighterSkillLevelConf(skillGid, beforeLevel);
        Assertion.notNull(fighterSkillLevelConf, RPCErrorType.ErrorDataError, "no fighter skill level conf. skillGid: %d, level: %d", skillGid, beforeLevel);
        List<Reward> costItem = fighterSkillLevelConf.getCost();
        RewardService.getInstance().pay(user, costItem);
        fighterSkill.setLevel(beforeLevel + 1);
        updateFightSkill(fighterSkill, false);
        List<Fighter> fighters = getActiveFighters(user.getId());
        for (Fighter fighter : fighters) {
            CommonResponse.addUpdateView(fighter.getUserId(), ViewService.instance.createFighterView(fighter));
        }
        UserStatisticService.instance.refreshFighter(user);
        recordSkillLog(user.getId(), costItem, "upgradeFighterSkill", fighterSkill.getGid(), beforeLevel, beforeLevel + 1);
    }

    public void fighterSkinLevelUp(UserInfo user, long fighterId, int skinGid) {
        FighterSkinConf fighterSkinConf = ConfigManager.getInstance().getFighterSkinConfs().get(skinGid);
        Assertion.notNull(fighterSkinConf, RPCErrorType.ErrorDataError, "no this skinGid %d conf.", skinGid);
        Fighter fighter = getUserFighterById(user.getId(), fighterId);
        Assertion.notNull(fighter, RPCErrorType.ErrorDataError, "no this user fighter userId: %d, fighterId: %d", user.getId(), fighterId);
        FighterSkin fighterSkin = getFighterSkin(user.getId(), fighterId, skinGid);
        if (fighterSkin != null) {
            int currentLevel = fighterSkin.getLevel();
            FighterSkinConf.FighterSkinLevelConf levelConf = fighterSkinConf.getSkinLevelConfs().get(currentLevel + 1);
            Assertion.notNull(levelConf, RPCErrorType.ErrorDataError, "no next level conf. userId: %d, fighterId: %d, skinGid: %d, currentLevel: %d", user.getId(), fighterId, skinGid, currentLevel);
            int gid = levelConf.getItemGid();
            int count = levelConf.getItemNum();
            RewardService.getInstance().pay(user, gid, count);
            fighterSkin.setLevel(currentLevel + 1);
            updateFighterSkin(fighterSkin);
        } else {
            FighterSkinConf.FighterSkinLevelConf levelConf = fighterSkinConf.getSkinLevelConfs().get(0);
            int gid = levelConf.getItemGid();
            int count = levelConf.getItemNum();
            RewardService.getInstance().pay(user, gid, count);
            fighterSkin = new FighterSkin();
            fighterSkin.setUserId(user.getId());
            fighterSkin.setFighterId(fighterId);
            fighterSkin.setSkinGid(skinGid);
            fighterSkin.setLevel(0);
            createFighterSkin(fighterSkin);
            fighter.setWearSkinGid(skinGid);
            updateFighter(fighter);
        }
        UserStatisticService.instance.refreshFighter(user);
        CommonResponse.addUpdateView(fighter.getUserId(), ViewService.instance.createFighterView(fighter));
    }

    public void fighterSkinWear(UserInfo user, long fighterId, Integer skinGid) {
        if (skinGid > 0) {
            FighterSkin fighterSkin = getFighterSkin(user.getId(), fighterId, skinGid);
            Assertion.notNull(fighterSkin, RPCErrorType.ErrorDataError, "user has no fighter %d skin %d. can not wear.", fighterId, skinGid);
        }
        Fighter fighter = FighterService.instance.getFighter(user.getId(), fighterId);
        Assertion.notNull(fighter, RPCErrorType.ErrorDataError, "user has no fighter. userId: %d, fighterId: %d", user.getId(), fighterId);
        fighter.setWearSkinGid(skinGid);
        updateFighter(fighter);
    }

    public List<ViewFighterSkin> createAllFighterSkinView4CrossWar(long userId) {
        List<ViewFighterSkin> viewFighterSkins = Lists.newArrayList();
        List<FighterSkin> fighterSkins = getFighterSkins(userId);
        for (FighterSkin fighterSkin : fighterSkins) {
            viewFighterSkins.add(createFighterSkinView4CrossWar(fighterSkin));
        }
        return viewFighterSkins;
    }

    private ViewFighterSkin createFighterSkinView4CrossWar(FighterSkin fighterSkin) {
        ViewFighterSkin viewFighterSkin = new ViewFighterSkin();
        viewFighterSkin.fighterId = fighterSkin.getFighterId();
        viewFighterSkin.skinGid = fighterSkin.getSkinGid();
        viewFighterSkin.skinLevel = fighterSkin.getLevel();
        return viewFighterSkin;
    }

    public List<ViewFighter> createAllFighterView4CrossWar(long userId) {
        List<ViewFighter> viewFighters = Lists.newArrayList();
        List<Fighter> fighters = getFighters(userId);
        for (Fighter fighter : fighters) {
            viewFighters.add(createFighterView4CrossWar(fighter));
        }
        return viewFighters;
    }

    private ViewFighter createFighterView4CrossWar(Fighter fighter) {
        ViewFighter view = new ViewFighter();
        view.id = fighter.getId();
        view.number = fighter.getNumber();
        view.gid = fighter.getGid();
        view.level = fighter.getLevel();
        view.status = fighter.getStatus().id();
        view.xp = fighter.getXp();
        view.advance = fighter.getAdvance();
        view.advanceNum = fighter.getAdvanceNum();
        view.name = fighter.getName();
        view.idle = fighter.isIdle();
        view.power = getFighterPower(fighter);
        view.skinGid = fighter.getWearSkinGid();
        return view;
    }

    public List<SpyFighter> getSpyFighterList(long userId) {
        return getSpyFighterList(userId, 0L);
    }

    public List<SpyFighter> getSpyFighterList(long userId, long troopId) {
        List<SpyFighter> spyFighters = Lists.newArrayList();
        List<Fighter> fighters = getActiveFighters(userId);
        for (Fighter fighter : fighters) {
            if (fighter.getTroopId() == troopId) {
                SpyFighter spyFighter = new SpyFighter();
                spyFighter.gid = fighter.getGid();
                spyFighter.level = fighter.getLevel();
                spyFighter.advance = fighter.getAdvance();
                spyFighter.skinGid = fighter.getWearSkinGid();
                spyFighters.add(spyFighter);
            }
        }
        return spyFighters;
    }

    public int getAllFighterPower(long userId) {
        int totalPower = 0;
        List<Fighter> fighters = getActiveFighters(userId);
        for (Fighter fighter : fighters) {
            totalPower += getFighterPower(fighter);
        }
        return totalPower;
    }

    public int getAllFighterSkinPower(long userId) {
        int totalPower = 0;
        List<FighterSkin> fighterSkins = getFighterSkins(userId);
        for (FighterSkin fighterSkin : fighterSkins) {
            totalPower += getFighterSkinPower(fighterSkin);
        }
        return totalPower;
    }

    public int getFighterPower(Fighter fighter) {
        int totalPower = 0;
        if (fighter != null) {
            totalPower += getFighterDifferencePower(fighter);
            List<FighterSkill> fighterSkills = getFighterSkills(fighter.getUserId());
            for (FighterSkill fighterSkill : fighterSkills) {
                if (checkFighterSkillStage(fighter, fighterSkill.getGid())) {
                    FighterSkillConf fighterSkillConf = FighterConfManager.getInstance().getFighterSkillConf(fighterSkill.getGid());
                    if (fighterSkillConf != null) {
                        totalPower += fighterSkillConf.getFighterSkillLevelConfs().get(fighterSkill.getLevel()).getFightPower();
                    }
                }
            }
            List<FighterSkin> fighterSkins = getFighterSkins(fighter.getUserId());
            for (FighterSkin fighterSkin : fighterSkins) {
                if (fighterSkin.getFighterId() == fighter.getId()) {
                    totalPower += getFighterSkinPower(fighterSkin);
                }
            }
        }
        return totalPower;
    }

    public int getFighterSkinPower(FighterSkin fighterSkin) {
        int totalPower = 0;
        if (fighterSkin != null) {
            FighterSkinConf fighterSkinConf = ConfigManager.getInstance().getFighterSkinConfs().get(fighterSkin.getSkinGid());
            if (fighterSkinConf != null) {
                for (FighterSkinConf.FighterSkinLevelConf levelConf : fighterSkinConf.getSkinLevelConfs()) {
                    if (levelConf.getStarLevel() == fighterSkin.getLevel()) {
                        totalPower += levelConf.getPower();
                        break;
                    }
                }
            }
        }
        return totalPower;
    }

    private int getFighterDifferencePower(Fighter fighter) {
        int totalPower = 0;
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(fighter.getGid());
        if (warriorConf != null) {
            totalPower += warriorConf.getPower();
        }
        FighterAdvanceConf advanceConf = FighterConfManager.getInstance().getFighterAdvanceConf(fighter.getAdvance());
        if (advanceConf != null) {
            totalPower += advanceConf.getFightPower().get(fighter.getAdvanceNum());
        }
        return totalPower;
    }

    public void checkFighterCount(UserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId) {
        if (soldiers == null || soldiers.isEmpty()) {
            return;
        }
        int count = 0;
        for (Integer gid : soldiers.keySet()) {
            if (GlobalType.isFighter(gid)) {
                count++;
            }
        }
        Assertion.isTrue(count <= 1, RPCErrorType.ErrorDataError, "start march fighter count error! count = %d", count);
        if (count == 1) {
            Assertion.notNull(fighterId, RPCErrorType.ErrorDataError, "start march fighter error! no fighterId!");
            Fighter fighter = FighterService.instance.getUserFighterById(userInfo.getId(), fighterId);
            checkFighter(fighter, userInfo.getId(), fighterId);
        }
    }

    private void checkUserInitFighterSkill(long userId) {
        int skillGid = FighterConfManager.getInstance().getInitFighterSkillGid();
        FighterSkill fighterSkill = getFighterSkill(userId, skillGid);
        if (fighterSkill == null) {
            fighterSkill = new FighterSkill();
            fighterSkill.setUserId(userId);
            fighterSkill.setGid(skillGid);
            fighterSkill.setLevel(0);
            createFighterSkill(fighterSkill, false);
        }
    }

    public Fighter findHighestLevelFighter(long userId) {
        List<Fighter> fighters = getActiveFighters(userId);
        Fighter fighter = null;
        for (Fighter plane : fighters) {
            if (fighter == null) {
                fighter = plane;
            } else {
                if (plane.getLevel() >= fighter.getLevel()) {
                    fighter = plane;
                }
            }
        }
        return fighter;
    }

    public Fighter findHighestAdvanceFighter(long userId) {
        List<Fighter> fighters = getActiveFighters(userId);
        Fighter fighter = null;
        for (Fighter plane : fighters) {
            if (fighter == null) {
                fighter = plane;
            } else {
                if (plane.getAdvance() > fighter.getAdvance() || ((plane.getAdvance() == fighter.getAdvance()) && (plane.getAdvanceNum() >= fighter.getAdvanceNum()))) {
                    fighter = plane;
                }
            }
        }
        return fighter;
    }

    public Fighter findHighestPowerFighter(long userId, boolean checkIdle) {
        List<Fighter> fighters = getActiveFighters(userId);
        Fighter fighter = null;
        for (Fighter plane : fighters) {
            if (checkIdle && !plane.isIdle()) {
                continue;
            }
            if (fighter == null) {
                fighter = plane;
            } else {
                int fighterPower = getFighterDifferencePower(fighter);
                int planePower = getFighterDifferencePower(plane);
                if (planePower > fighterPower) {
                    fighter = plane;
                }
            }
        }
        return fighter == null ? null : fighter;
    }

    public List<FighterSkill> getFighterSkillByType(Fighter fighter, FighterSkillType type) {
        List<FighterSkill> fighterSkillList = Lists.newArrayList();
        List<FighterSkill> fighterSkills = getFighterSkills(fighter.getUserId());
        List<Integer> activeGids = FighterConfManager.getInstance().getFighterSkillGidsByType(type.id());
        for (FighterSkill fighterSkill : fighterSkills) {
            if (checkFighterSkillStage(fighter, fighterSkill.getGid()) && activeGids.contains(fighterSkill.getGid())) {
                fighterSkillList.add(fighterSkill);
            }
        }
        return fighterSkillList;
    }

    /*
     * 格式:number1,key1,value1,key2,...,-100,number2,...
     */
    public List<Integer> getAllFighterSkillEffect(long userId, FighterSkillType type) {
        List<Integer> fighterBattleInfo = Lists.newArrayList();
        List<Fighter> fighters = getActiveFighters(userId);
        for (Fighter fighter : fighters) {
            fighterBattleInfo.add(fighter.getNumber());
            if (type == FighterSkillType.passive) {
                Map<Integer, Integer> effects = Maps.newHashMap();
                FighterAdvanceConf advanceConf = FighterConfManager.getInstance().getFighterAdvanceConf(fighter.getAdvance());
                int effectGid1 = advanceConf.getEffectId1();
                int effectValue1 = advanceConf.getEffectValue1().get(fighter.getAdvanceNum());
                int effectGid2 = advanceConf.getEffectId2();
                int effectValue2 = advanceConf.getEffectValue2().get(fighter.getAdvanceNum());
                int effectGid3 = advanceConf.getEffectId3();
                int effectValue3 = advanceConf.getEffectValue3().get(fighter.getAdvanceNum());
                if (effectValue1 > 0) {
                    effects.put(effectGid1, effectValue1);
                }
                if (effectValue2 > 0) {
                    GameUtility.add(effects, effectGid2, effectValue2);
                }
                if (effectValue3 > 0) {
                    GameUtility.add(effects, effectGid3, effectValue3);
                }

                FighterLevelConf fighterLevelConf = FighterConfManager.getInstance().getFighterLevelConf(fighter.getLevel());
                if (fighterLevelConf != null) {
                    effects = GameUtility.add(effects, fighterLevelConf.getEffects());
                }

                List<FighterSkill> fighterSkillList = getFighterSkillByType(fighter, type);
                for (FighterSkill fighterSkill : fighterSkillList) {
                    FighterSkillLevelConf fighterSkillLevelConf = FighterConfManager.getInstance().getFighterSkillLevelConf(fighterSkill.getGid(), fighterSkill.getLevel());
                    List<Integer> confEffects = fighterSkillLevelConf.getAttributeEffect();
                    if (confEffects.size() > 0) {
                        addEffects(effects, confEffects);
                    }
                }
                fighterBattleInfo.addAll(GameUtility.convertMapToIntList(convertGlobalEffects(effects)));
            } else {
                List<FighterSkill> fighterSkillList = getFighterSkillByType(fighter, type);
                for (FighterSkill fighterSkill : fighterSkillList) {
                    fighterBattleInfo.add(fighterSkill.getGid());
                    fighterBattleInfo.add(fighterSkill.getLevel());
                }
            }
            fighterBattleInfo.add(-100);
        }
        return fighterBattleInfo;
    }

    public List<Integer> getAllFighterAdvanceLevel(long userId) {
        List<Integer> levels = Lists.newArrayList();
        List<Fighter> fighters = getActiveFighters(userId);
        for (Fighter fighter : fighters) {
            levels.add(fighter.getNumber());
            levels.add(fighter.getAdvance());
        }
        return levels;
    }

    public List<Integer> getAllFighterSkinGid(long userId) {
        List<Integer> skinGids = Lists.newArrayList();
        List<Fighter> fighters = getActiveFighters(userId);
        for (Fighter fighter : fighters) {
            skinGids.add(fighter.getNumber());
            skinGids.add(fighter.getWearSkinGid());
        }
        return skinGids;
    }

    public Fighter getFighter(long userId, long fighterId) {
        List<Fighter> fighters = getActiveFighters(userId);
        for (Fighter fighter : fighters) {
            if (fighter.getId() == fighterId) {
                return fighter;
            }
        }
        return null;
    }

    public int getFighterAdvanceLevel(long userId, Long fighterId) {
        if (fighterId == null) {
            return -1;
        }
        Fighter fighter = getFighter(userId, fighterId);
        return fighter != null ? fighter.getAdvance() : -1;
    }

    public int getFighterSkinGid(long userId, Long fighterId) {
        if (fighterId == null) {
            return 0;
        }
        Fighter fighter = getFighter(userId, fighterId);
        return fighter != null ? fighter.getWearSkinGid() : 0;
    }

    public List<Integer> getFighterSkillEffect(int stage, int skillLevel) {
        List<FighterAdvanceConf> list = ConfigManager.getInstance().getFighterAdvanceConfs();
        int advanceLevel = stage / 10; // 10 -> 1,0 40 -> 3, 10
        int advanceNum = stage % 10;
        if (advanceLevel == list.size()) {
            advanceLevel--;
            advanceNum = 10;
        }
        List<Integer> ret = new ArrayList<>();
        for (int i = 0; i <= advanceLevel; i++) {
            FighterAdvanceConf conf = FighterConfManager.getInstance().getFighterAdvanceConf(i);
            FighterSkillConf skillConf = FighterConfManager.getInstance().getFighterSkillConf(conf.getActiveSkill());
            if (skillConf.getType() == FighterSkillType.active.id()) {
                ret.add(conf.getActiveSkill());
                ret.add(skillLevel);
            }
            List<Integer> unlock = conf.getPassiveUnlock();
            for (int j = 0; j < unlock.size(); j++) {
                int level = unlock.get(j);
                if (advanceLevel > i || advanceNum >= level) {
                    int skill = conf.getPassiveSkill().get(j);
                    FighterSkillConf unlockSkill = FighterConfManager.getInstance().getFighterSkillConf(skill);
                    if (unlockSkill.getType() == FighterSkillType.active.id()) {
                        ret.add(skill);
                        ret.add(skillLevel);
                    }
                }
            }
        }
        return ret;
    }

    public List<Integer> getFighterSkillEffect(long userId, Long fighterId, FighterSkillType type) {
        List<Integer> fighterBattleInfo = Lists.newArrayList();
        List<Fighter> fighters = getActiveFighters(userId);
        if (fighterId != null) {
            for (Fighter fighter : fighters) {
                if (fighter.getId() == fighterId) {
                    List<FighterSkill> fighterSkillList = getFighterSkillByType(fighter, type);
                    for (FighterSkill fighterSkill : fighterSkillList) {
                        fighterBattleInfo.add(fighterSkill.getGid());
                        fighterBattleInfo.add(fighterSkill.getLevel());
                    }
                    break;
                }
            }
        }
        return fighterBattleInfo;
    }

    public Map<Integer, Integer> getFighterEffects(int gid, int stage, int skillLevel) {
        List<FighterAdvanceConf> list = ConfigManager.getInstance().getFighterAdvanceConfs();
        int advanceLevel = stage / 10; // 10 -> 1,0 40 -> 3, 10
        int advanceNum = stage % 10;
        if (advanceLevel == list.size()) {
            advanceLevel--;
            advanceNum = 10;
        }
        Map<Integer, Integer> effects = new HashMap<>();
        FighterAdvanceConf advanceConf = FighterConfManager.getInstance().getFighterAdvanceConf(advanceLevel);
        int effectGid1 = advanceConf.getEffectId1();
        int effectValue1 = advanceConf.getEffectValue1().get(advanceNum);
        int effectGid2 = advanceConf.getEffectId2();
        int effectValue2 = advanceConf.getEffectValue2().get(advanceNum);
        int effectGid3 = advanceConf.getEffectId3();
        int effectValue3 = advanceConf.getEffectValue3().get(advanceNum);
        if (effectValue1 > 0) {
            effects.put(effectGid1, effectValue1);
        }
        if (effectValue2 > 0) {
            GameUtility.add(effects, effectGid2, effectValue2);
        }
        if (effectValue3 > 0) {
            GameUtility.add(effects, effectGid3, effectValue3);
        }
        FighterLevelConf fighterLevelConf = FighterConfManager.getInstance().getFighterLevelConfByGid(gid);
        if (fighterLevelConf != null) {
            effects = GameUtility.add(effects, fighterLevelConf.getEffects());
        }
        for (int i = 0; i <= advanceLevel; i++) {
            FighterAdvanceConf conf = FighterConfManager.getInstance().getFighterAdvanceConf(i);
            FighterSkillConf skillConf = FighterConfManager.getInstance().getFighterSkillConf(conf.getActiveSkill());
            if (skillConf.getType() == FighterSkillType.passive.id()) {
                getSkillEffect(skillLevel, effects, skillConf);
            }
            List<Integer> unlock = conf.getPassiveUnlock();
            for (int j = 0; j < unlock.size(); j++) {
                int level = unlock.get(j);
                if (advanceLevel > i || advanceNum >= level) {
                    int skill = conf.getPassiveSkill().get(j);
                    FighterSkillConf unlockSkill = FighterConfManager.getInstance().getFighterSkillConf(skill);
                    if (unlockSkill.getType() == FighterSkillType.passive.id()) {
                        getSkillEffect(skillLevel, effects, unlockSkill);
                    }
                }
            }
        }
        return effects;
    }

    private void getSkillEffect(int skillLevel, Map<Integer, Integer> effects, FighterSkillConf skillConf) {
        FighterSkillLevelConf fighterSkillLevelConf = FighterConfManager.getInstance().getFighterSkillLevelConf(skillConf.getGid(), skillLevel);
        List<Integer> confEffects = fighterSkillLevelConf.getAttributeEffect();
        if (confEffects.size() > 0) {
            for (int j = 0; j < confEffects.size(); j += 2) {
                int effGid = confEffects.get(j);
                int value = confEffects.get(j + 1);
                effects.put(effGid, effects.getOrDefault(effGid, 0) + value);
            }
        }
    }

    public Map<Integer, Integer> getFighterEffects(long userId, Long fighterId) {
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
        List<Fighter> fighters = getActiveFighters(userId);
        if (fighterId != null) {
            for (Fighter fighter : fighters) {
                if (fighter.getId() == fighterId) {
                    FighterAdvanceConf advanceConf = FighterConfManager.getInstance().getFighterAdvanceConf(fighter.getAdvance());
                    int effectGid1 = advanceConf.getEffectId1();
                    int effectValue1 = advanceConf.getEffectValue1().get(fighter.getAdvanceNum());
                    int effectGid2 = advanceConf.getEffectId2();
                    int effectValue2 = advanceConf.getEffectValue2().get(fighter.getAdvanceNum());
                    int effectGid3 = advanceConf.getEffectId3();
                    int effectValue3 = advanceConf.getEffectValue3().get(fighter.getAdvanceNum());
                    if (effectValue1 > 0) {
                        effects.put(effectGid1, effectValue1);
                    }
                    if (effectValue2 > 0) {
                        GameUtility.add(effects, effectGid2, effectValue2);
                    }
                    if (effectValue3 > 0) {
                        GameUtility.add(effects, effectGid3, effectValue3);
                    }

                    FighterLevelConf fighterLevelConf = FighterConfManager.getInstance().getFighterLevelConf(fighter.getLevel());
                    if (fighterLevelConf != null) {
                        effects = GameUtility.add(effects, fighterLevelConf.getEffects());
                    }

                    List<FighterSkill> fighterSkillList = getFighterSkillByType(fighter, FighterSkillType.passive);
                    for (FighterSkill fighterSkill : fighterSkillList) {
                        FighterSkillLevelConf fighterSkillLevelConf = FighterConfManager.getInstance().getFighterSkillLevelConf(fighterSkill.getGid(), fighterSkill.getLevel());
                        List<Integer> confEffects = fighterSkillLevelConf.getAttributeEffect();
                        if (confEffects.size() > 0) {
                            addEffects(effects, confEffects);
                        }
                    }
                    List<FighterSkin> fighterSkins = getFighterSkinByFighterId(userId, fighterId);
                    for (FighterSkin fighterSkin : fighterSkins) {
                        Map<Integer, Integer> skinEffects = getFighterSkinEffect(fighterSkin);
                        effects = GameUtility.add(effects, skinEffects);
                    }
                    effects = GameUtility.add(effects,
                            com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.getFighterExtEffects(userId, fighterId));
                    break;
                }
            }
        }
        return convertGlobalEffects(effects);
    }

    private Map<Integer, Integer> getFighterSkinEffect(FighterSkin fighterSkin) {
        Map<Integer, Integer> effects = Maps.newHashMap();
        FighterSkinConf skinConf = ConfigManager.getInstance().getFighterSkinConfs().get(fighterSkin.getSkinGid());
        for (FighterSkinConf.FighterSkinLevelConf skinLevelConf : skinConf.getSkinLevelConfs()) {
            if (skinLevelConf.getStarLevel() == fighterSkin.getLevel()) {
                List<Integer> attributeEffects = skinLevelConf.getAttributeEffect();
                addEffects(effects, attributeEffects);

                List<Integer> extraEffect = skinLevelConf.getStarEffect();
                if (!extraEffect.isEmpty()) {
                    addEffects(effects, extraEffect);
                }
            }
            if (skinLevelConf.getStarLevel() < fighterSkin.getLevel()) {
                List<Integer> extraEffect = skinLevelConf.getStarEffect();
                if (!extraEffect.isEmpty()) {
                    addEffects(effects, extraEffect);
                }
            }
        }
        return effects;
    }

    private void addEffects(Map<Integer, Integer> effects, List<Integer> attributeEffects) {
        for (int i = 0; i < attributeEffects.size(); i += 2) {
            int effGid = attributeEffects.get(i);
            int value = attributeEffects.get(i + 1);
            Integer oldValue = effects.get(effGid);
            effects.put(effGid, value + (oldValue != null ? oldValue.intValue() : 0));
        }
    }

    private Map<Integer, Integer> convertGlobalEffects(Map<Integer, Integer> effects) {
        Map<Integer, Integer> newEffects = new HashMap<>();
        for (Map.Entry<Integer, Integer> entry : effects.entrySet()) {
            if (entry.getKey() == TechEffectType.battleAtt.id()) {
                for (TechEffectType type : TechEffectType.attTypes) {
                    GameUtility.add(newEffects, type.id(), entry.getValue());
                }
            } else if (entry.getKey() == TechEffectType.battleDef.id()) {
                for (TechEffectType type : TechEffectType.defTypes) {
                    GameUtility.add(newEffects, type.id(), entry.getValue());
                }
            } else if (entry.getKey() == TechEffectType.battleHp.id()) {
                for (TechEffectType type : TechEffectType.hpTypes) {
                    GameUtility.add(newEffects, type.id(), entry.getValue());
                }
            } else {
                GameUtility.add(newEffects, entry.getKey(), entry.getValue());
            }
        }
        return newEffects;
    }

    public void FighterToTroop(UserInfo userInfo, TroopInfo troopInfo, Long fighterId) {
        if (fighterId != null) {
            Fighter fighter = getUserFighterById(userInfo.getId(), fighterId);
            checkFighter(fighter, userInfo.getId(), fighterId);
            fighter.setTroopId(troopInfo.getId());
            updateFighter(fighter);
        }
    }

    public void FighterBackFromTroop(long userId, long troopId) {
        List<Fighter> fighters = getActiveFighters(userId);
        for (Fighter fighter : fighters) {
            if (fighter.getTroopId() == troopId) {
                fighter.setTroopId(0);
                updateFighter(fighter);
            }
        }
    }

    public void checkFighter(Fighter fighter, long userId, long fighterId) {
        Assertion.notNull(fighter, RPCErrorType.ErrorDataError, "user fighter is null, userId: %d, fighterId: %d", userId, fighterId);
        Assertion.isTrue(fighter.isActive(), RPCErrorType.ErrorDataError, "user fighter is inactive, userId: %d, fighterId: %d", userId, fighterId);
    }

    public boolean checkFighterSkillStage(Fighter fighter, int skillGid) {
        FighterAdvanceConf fighterAdvanceConf = FighterConfManager.getInstance().getFighterAdvanceConfBySkillGid(skillGid);
        if (fighterAdvanceConf != null) {
            if (fighter.getAdvance() > fighterAdvanceConf.getAdvanceLevel()) {
                return true;
            } else if (fighter.getAdvance() == fighterAdvanceConf.getAdvanceLevel()) {
                if (fighterAdvanceConf.getActiveSkill() == skillGid) {
                    return true;
                }
                int index = -1;
                List<Integer> passiveSkills = fighterAdvanceConf.getPassiveSkill();
                for (int i = 0; i < passiveSkills.size(); ++i) {
                    if (passiveSkills.get(i) == skillGid) {
                        index = i;
                        break;
                    }
                }
                return index >= 0 && fighter.getAdvanceNum() >= fighterAdvanceConf.getPassiveUnlock().get(index);
            }
        }
        return false;
    }

    public double getFighterBattleReduce(Map<Integer, Integer> soliders, long userId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        if (userInfo == null)
            return 0;
        int maxLevel = 0;
        Map<Integer, Integer> userSolidersMap = ArmyService.instance.getMineWarSolider(userInfo);
        if (userSolidersMap != null) {
            for (Integer gid : userSolidersMap.keySet()) {
                if (GlobalType.isTitan(gid) || GlobalType.isFighter(gid))
                    continue;
                WarriorConf conf = ConfigManager.getInstance().getWarriorConfMap().get(gid);
                int level = conf.getLevel();
                if (level > maxLevel) {
                    maxLevel = level;
                }
            }
        }
        LoggerService.debug("getFighterBattleReduce user: {},maxLevel: {}", userId, maxLevel);
        int reduceSoliderLv = GlobalConf.instance.getFighterBattleReduceMap().get(maxLevel + 1);

        int reduceSoliderPop = 0;
        for (Map.Entry<Integer, Integer> entry : soliders.entrySet()) {
            int gid = entry.getKey();
            int count = entry.getValue();
            if (GlobalType.isTitan(gid) || GlobalType.isFighter(gid))
                continue;
            WarriorConf conf = ConfigManager.getInstance().getWarriorConfMap().get(gid);
            int level = conf.getLevel();
            if (level + 1 <= reduceSoliderLv) {
                reduceSoliderPop += WarriorConfManager.getInstance().getWarriorPopulation(gid) * count;
            }
        }

        int troopLimit = TroopService.instance.getTroopSoliderCountLimit(userInfo, BattleService.instance.serverInCrossWar());

        double reducePopPer = ((double) reduceSoliderPop) / troopLimit;

        double reducePer = 1 - Math.min(1, reducePopPer / 0.3) * 0.8;
        LoggerService.debug("getFighterBattleReduce user:{}, reduceSoliderPop:{} , troopLimit:{},reducePer :{}", userId, reduceSoliderPop, troopLimit, reducePer);
        return reducePer;
    }

    private void recordLeveUpLog(long userId, List<Reward> rewards, String logName, int fighterNumber, String value) {
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount(), String.valueOf(fighterNumber), value);
                log.setLogName(logName);
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("record fighter levelUp log error.");
        }
    }

    private void recordSkillLog(long userId, List<Reward> rewards, String logName, int skillGid, int beforeSkillLevel, int afterSkillLevel) {
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount(), String.valueOf(skillGid), String.valueOf(beforeSkillLevel), String.valueOf(afterSkillLevel));
                log.setLogName(logName);
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("record fighter skill log error.");
        }
    }
}
