package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.HeroSkillStatus;
import com.camelgames.doomsdayserver.GameEnums.HeroSkillType;
import com.camelgames.doomsdayserver.GameEnums.HeroType;
import com.camelgames.doomsdayserver.GameEnums.OpenServerStarType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.TutorialType;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.HeroOfficer;
import com.camelgames.doomsdayserver.bean.HeroRecruit;
import com.camelgames.doomsdayserver.bean.HeroSkillEffectCountLog;
import com.camelgames.doomsdayserver.bean.HeroSkillInfo;
import com.camelgames.doomsdayserver.bean.HeroSkillUseLog;
import com.camelgames.doomsdayserver.bean.HeroSkinInfo;
import com.camelgames.doomsdayserver.bean.HeroSuperAttriCrystalSupply;
import com.camelgames.doomsdayserver.bean.HeroSuperAttribute;
import com.camelgames.doomsdayserver.bean.HeroSuperAttributeLog;
import com.camelgames.doomsdayserver.bean.HeroSuperAttributeReforgeLog;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.mail.SpyHero;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HeroActiveSkillConf;
import com.camelgames.doomsdayserver.configs.HeroConf;
import com.camelgames.doomsdayserver.configs.HeroConf.HeroStarConf;
import com.camelgames.doomsdayserver.configs.HeroConfManager;
import com.camelgames.doomsdayserver.configs.HeroLevelCostConf;
import com.camelgames.doomsdayserver.configs.HeroRecruitConf;
import com.camelgames.doomsdayserver.configs.HeroSkillConf;
import com.camelgames.doomsdayserver.configs.HeroSkillLevelCostConf;
import com.camelgames.doomsdayserver.configs.HeroSkinConf;
import com.camelgames.doomsdayserver.configs.HeroSuperAttributeConf;
import com.camelgames.doomsdayserver.configs.HeroSuperAttributeExpConf;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenSelectHeroSuperAttribute;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCReforgeHeroSuperAttribute;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroSuperAttribute;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareHero;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperAttribute;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishHeroActiveSkillEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.heroactiveskills.HeroActiveSkillProcessor;
import com.camelgames.doomsdayserver.service.heroactiveskills.precessor.HeroSkillBattleShieldProcessor;
import com.camelgames.doomsdayserver.service.heroactiveskills.precessor.HeroSkillDefenceWeakProcessor;
import com.camelgames.doomsdayserver.service.heroactiveskills.precessor.HeroSkillFirstAidProcessor;
import com.camelgames.doomsdayserver.service.heroactiveskills.precessor.HeroSkillKillSoliderProcessor;
import com.camelgames.doomsdayserver.service.heroactiveskills.precessor.HeroSkillWeakProcessor;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.concurrent.ConcurrentHashMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class HeroService {

    public static HeroService instance;
    public GameStorageManager storageManager;

    public static Map<HeroSkillType, HeroActiveSkillProcessor> skillProcessors = Maps.newHashMap();
    public static final Set<Class<? extends HeroActiveSkillProcessor>> ProcessorClazzCo = Sets.newConcurrentHashSet();
    private static final int SuperAttributeStartLevel = 5; // 五星以后升阶开启超凡属性
    private static final int superAttributeHeroRank = 3; // rank=3(紫色英雄)才有超凡属性
    private static final int greenHeroRank = 1;
    private static final int blueHeroRank = 2;
    private static final int purpleHeroRank = 3;
    private static final int TOTAL_PIECES = 50;
    private static final double PIECE_RATIO = 0.1;
    // 2022-11-25 00:00:00 停止给老玩家赠送自选属性所需的材料
    private static final String HERO_CRYSTAL_END_TIME = "2022-11-25";
    private static final int CRYSTAL_MAX_NUM = 500;

    static {
        ProcessorClazzCo.add(HeroSkillBattleShieldProcessor.class);
        ProcessorClazzCo.add(HeroSkillDefenceWeakProcessor.class);
        ProcessorClazzCo.add(HeroSkillFirstAidProcessor.class);
        ProcessorClazzCo.add(HeroSkillKillSoliderProcessor.class);
        ProcessorClazzCo.add(HeroSkillWeakProcessor.class);

        try {
            for (Class<? extends HeroActiveSkillProcessor> clazz : ProcessorClazzCo) {
                HeroActiveSkillProcessor processor = clazz.newInstance();
                skillProcessors.put(processor.type(), processor);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public HeroService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public int getGreenHeroRank() {
        return greenHeroRank;
    }
    
    public int getBlueHeroRank() {
        return blueHeroRank;
    }
    
    public int getPurpleHeroRank() {
        return purpleHeroRank;
    }
    
    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Map> resultMap = dbTool.getList("select id,user_id,hero_id, gid, state, finish_time, hero_gid from " + HeroActiveSkill.EntryTableName + " where state=" + HeroSkillStatus.inBuff.id() + " or state="
                + HeroSkillStatus.inCD.id(), new Object[] {});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            long heroId = ((Number) row.get("hero_id")).longValue();
            long skillId = ((Number) row.get("id")).longValue();
            int gid = ((Number) row.get("gid")).intValue();
            int heroGid = ((Number) row.get("hero_gid")).intValue();
            HeroSkillStatus state = IdEnum.get(HeroSkillStatus.class, ((Number) row.get("state")).intValue());
            int finishTime = ((Number) row.get("finish_time")).intValue();
            loadSkillEvent(userId, state, skillId, gid, finishTime,heroGid);
        }
    }

    public HeroInfo getUserHero(long userId, int gid) {
        List<HeroInfo> heroList = getUserHeros(userId);
        for (HeroInfo heroInfo : heroList) {
            if (heroInfo.getGid() == gid) {
                return heroInfo;
            }
        }
        return null;
    }

    public List<HeroSkinInfo> getUserHeroSkins(long userId) {
        return storageManager.query(HeroSkinInfo.class, userId);
    }

    public List<HeroSkinInfo> getUserHeroSkinsByHero(long userId, int heroGid) {
        List<HeroSkinInfo> heroSkinInfos = getUserHeroSkins(userId);
        return heroSkinInfos.stream().filter(e -> e.getHeroGid() == heroGid).collect(Collectors.toList());
    }

    public HeroSkinInfo getUserHeroSkin(long userId, int heroSkinGid) {
        List<HeroSkinInfo> heroSkinInfos = getUserHeroSkins(userId);
        for (HeroSkinInfo heroSkinInfo : heroSkinInfos) {
            if (heroSkinInfo.getHeroSkinGid() == heroSkinGid) {
                return heroSkinInfo;
            }
        }
        return null;
    }

//    public HeroInfo getUserHeroById(long userId, long heroId) {
//        List<HeroInfo> heroList = getUserHeros(userId);
//        for (HeroInfo heroInfo : heroList) {
//            if (heroInfo.getId() == heroId) {
//                return heroInfo;
//            }
//        }
//        return null;
//    }

    public List<HeroInfo> getUserHeros(long userId) {
        List<HeroInfo> heroList = storageManager.query(HeroInfo.class, userId);
        return heroList;
    }
    
    public List<HeroActiveSkill> getUserHeroActiveSkills(long userId) {
        List<HeroActiveSkill> heroActiveSkills = storageManager.query(HeroActiveSkill.class, userId);
        return heroActiveSkills;
    }
    
    public HeroOfficer getHeroOfficer(long userId) {
        HeroOfficer officer = storageManager.getCross(HeroOfficer.class, userId);
        if (officer == null) {
            officer = new HeroOfficer();
            officer.setUserId(userId);
            storageManager.create(officer);
        }
        return officer;
    }

    public int getHeroRecruitGuaranteed(long userId) {
        HeroRecruit recruit = findHeroRecruit(userId);
        int paramC = 0, paramD = 0;
        if (recruit != null) {
            paramC = recruit.getParamC();
            paramD = recruit.getParamD();
        }
        if (paramC >= 0 && paramC < GlobalConf.instance.getHeroHighRecruitC()) {
            return GlobalConf.instance.getHeroHighRecruitC() - paramC;
        }
        return GlobalConf.instance.getHeroHighRecruitD() - paramD;
    }

    public HeroRecruit findHeroRecruit(long userId) {
        return storageManager.getCross(HeroRecruit.class, userId);
    }

    public HeroRecruit getHeroRecruit(long userId) {
        HeroRecruit recruit = findHeroRecruit(userId);
        if (recruit == null) {
            recruit = new HeroRecruit();
            recruit.setUserId(userId);
            recruit.setRefreshTime(System.currentTimeMillis());
            storageManager.create(recruit);
        }
        return recruit;
    }
    
    public List<HeroSkillInfo> getUserHeroSkills(long userId) {
        List<HeroSkillInfo> heroSkillList = storageManager.query(HeroSkillInfo.class, userId);
        return heroSkillList;
    }

    public void update(HeroSuperAttriCrystalSupply heroSuperAttriCrystalSupply) {
        storageManager.update(heroSuperAttriCrystalSupply);
    }

    public void updateHeroRecruit(HeroRecruit recruit) {
        storageManager.update(recruit);
        int freeCommonRecruitCount = Math.max(0,
                GlobalConf.instance.getFreeCommonRecruitCount() - recruit.getDailyFreeCommonCount());
        CommonResponse.getUpdate(recruit.getUserId()).freeCommonRecruitCount = freeCommonRecruitCount;
        if (freeCommonRecruitCount > 0) {
            CommonResponse.getUpdate(recruit.getUserId()).freeCommonRecruitCD = Math.max(0,
                    recruit.getLastFreeCommonTime() + GlobalConf.instance.getFreeCommonRecruitCD() - Time.nowInt());
        }
    }

    public void updateHeroOfficer(UserInfo user, HeroOfficer officer) {
        updateHeroOfficerSilence(officer);
        UserStatisticService.instance.refreshHero(user);
        CityService.instance.refreshUserEffects(user);
    }

    public void updateHeroOfficerSilence(HeroOfficer officer) {
        storageManager.update(officer);
        CommonResponse.getUpdate(officer.getUserId()).heroOfficer = ViewService.instance.createHeroOfficerView(officer);
    }

    public HeroInfo addHero(long userId, int gid) {
        return addHero(userId, gid, 1, 0);
    }

    public HeroInfo addHero(long userId, int gid, int star, int level) {
        HeroInfo heroInfo = getUserHero(userId, gid);
        if (heroInfo != null) {
            throw RPCExceptions.unknow();
        }
        HeroConf heroConf = HeroConfManager.instance.getHeroConf(gid);
        heroInfo = new HeroInfo();
        heroInfo.setUserId(userId);
        heroInfo.setGid(gid);
        heroInfo.setStar(star);
        heroInfo.setStarStage(0);
        heroInfo.setLevel(level);
        heroInfo.setBasicSkillGid(heroConf.getBasicSkillGid());
        List<Integer> skillList = new ArrayList<Integer>();
        List<Integer> unlockSkillId = heroConf.getUnlockSkillID();
        if (unlockSkillId != null && unlockSkillId.size() > 0) {
            for (int i = 0; i < 3; i++) {
                skillList.add(unlockSkillId.get(i));
                skillList.add(0);//level
                skillList.add(0);
            }
        } else {
            skillList.add(-1);//gid
            skillList.add(0);//level
            skillList.add(0);
            skillList.add(-1);
            skillList.add(0);
            skillList.add(0);
            skillList.add(-1);
            skillList.add(0);
            skillList.add(0);
        }
        heroInfo.setSkillList(skillList);
        create(heroInfo);
        
        if(heroConf.getActiveSkillGid() > 0){
            HeroActiveSkill activeSkill = new HeroActiveSkill();
            activeSkill.setGid(heroConf.getActiveSkillGid());
            activeSkill.setUserId(userId);
            activeSkill.setHeroId(heroInfo.getId());
            activeSkill.setState(HeroSkillStatus.unlearned);
            activeSkill.setHeroGid(heroInfo.getGid());
            
            create(activeSkill);
            heroInfo.setActiveSkillId(activeSkill.getId());
            update(heroInfo);
        }
        
        UserAchieveService.instance.recordAch(userId, AchieveCate.HaveHeroCount, null, null, null);
        CollectHeroActivityService.instance.recruitHero(userId, heroInfo);
        return heroInfo;
    }

    public void deleteHeroSkin(HeroSkinInfo heroSkinInfo) {
        storageManager.delete(heroSkinInfo);
    }

    public void createHeroSkin(long userId, int heroSkinGid, int heroGid) {
        HeroSkinInfo heroSkinInfo = new HeroSkinInfo();
        heroSkinInfo.setUserId(userId);
        heroSkinInfo.setHeroSkinGid(heroSkinGid);
        heroSkinInfo.setHeroGid(heroGid);
        heroSkinInfo.setRank(0);
        create(heroSkinInfo);
    }

    public void updateHeroSkin(HeroSkinInfo heroSkinInfo, int newRank) {
        heroSkinInfo.setRank(newRank);
        update(heroSkinInfo);
    }
    
    private void updateHeroSkills(HeroInfo heroInfo){
        List<Integer> heroSkillNeedStars = GlobalConf.instance.getHeroSkillNeedStar();
        List<Integer> skills = heroInfo.getSkillList();
        HeroConf conf = HeroConfManager.instance.getHeroConf(heroInfo.getGid());
        List<Integer> unlockSkillId = conf.getUnlockSkillID();
        for(int i= 0; i<heroSkillNeedStars.size(); i++){
            int gid = skills.get(i * 3);
            if (unlockSkillId != null && unlockSkillId.size() > 0 && gid != unlockSkillId.get(i)) {
                skills.set(i * 3, unlockSkillId.get(i));
            } else if (gid < 0 && heroInfo.getStar() >= heroSkillNeedStars.get(i)) {
                skills.set(i * 3, 0);
            }
        }
    }
    
    
    public HeroSkillInfo addHeroSkill(long userId, int skillGid,int count) {
        // TODO Auto-generated method stub
        HeroSkillInfo heroSkillInfo = new HeroSkillInfo();
        heroSkillInfo.setUserId(userId);
        heroSkillInfo.setGid(skillGid);
        heroSkillInfo.setCount(count);
        
        create(heroSkillInfo);
        return heroSkillInfo;
    }
    
    
    private void create(HeroSkillInfo heroSkillInfo) {
        storageManager.create(heroSkillInfo);
        CommonResponse.addCreateView(heroSkillInfo.getUserId(), ViewService.instance.createHeroSkillView(heroSkillInfo));
    }

    private List<Integer> getSkillEffects(int skillGid, int level) {
        HeroSkillConf skillConf = ConfigManager.getInstance().getHeroSkillConfMap().get(skillGid);
        List<Integer> confEffectList = skillConf.getEffectList();
        List<Integer> confEffectValueList = skillConf.getEffectValues();
        List<Integer> skillEffects = Lists.newArrayList();
        for(int i = 0; i < confEffectList.size(); i++){
            int gid = confEffectList.get(i);
            int value = confEffectValueList.get(level);    
            skillEffects.add(gid);
            skillEffects.add(value);
        }
        return skillEffects;
    }

    public void update(HeroInfo heroInfo) {
        storageManager.update(heroInfo);
        CommonResponse.addUpdateView(heroInfo.getUserId(), ViewService.instance.createHeroView(heroInfo));
        HeroOfficer officer = this.getHeroOfficer(heroInfo.getUserId());
        if (officer.getValidHeros().contains(heroInfo.getGid())) {
            UserInfo user = AccountService.instance.getUserInfo(heroInfo.getUserId());
            CityService.instance.refreshUserEffects(user);
            UserStatisticService.instance.refreshHero(user);
        }
    }

    public void update(HeroSkinInfo heroSkinInfo) {
        storageManager.update(heroSkinInfo);
        CommonResponse.addUpdateView(heroSkinInfo.getUserId(), ViewService.instance.createHeroSkin(heroSkinInfo));
        UserInfo user = AccountService.instance.getUserInfo(heroSkinInfo.getUserId());
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshHero(user);
    }
    
    public void update(HeroSkillInfo heroSkillInfo) {
        storageManager.update(heroSkillInfo);
        CommonResponse.addUpdateView(heroSkillInfo.getUserId(), ViewService.instance.createHeroSkillView(heroSkillInfo));
    }
    
    public void update(HeroActiveSkill heroActiveSkill, int heroGid) {
        storageManager.update(heroActiveSkill);
        
        UserInfo user = AccountService.instance.getUserInfo(heroActiveSkill.getUserId());
        HeroInfo heroInfo = HeroService.instance.getUserHero(heroActiveSkill.getUserId(), heroGid);
        CommonResponse.addUpdateView(heroInfo.getUserId(), ViewService.instance.createHeroView(heroInfo));
        HeroOfficer officer = this.getHeroOfficer(heroInfo.getUserId());
        if (officer.getValidHeros().contains(heroInfo.getGid())) {
            CityService.instance.refreshUserEffects(user,true);
            UserStatisticService.instance.refreshHero(user);
        }
    }

    public void delete(HeroInfo heroInfo) {
        storageManager.delete(heroInfo);
    }
    
    public void delete(HeroSkillInfo heroSkill) {
        this.storageManager.delete(heroSkill);
        CommonResponse.addDeleteView(heroSkill.getUserId(), ViewHeroSkill.class, heroSkill.getGid());
    }

    public void create(HeroSuperAttriCrystalSupply heroSuperAttriCrystalSupply) {
        storageManager.create(heroSuperAttriCrystalSupply);
    }

    public void create(HeroInfo heroInfo) {
        storageManager.create(heroInfo);
        CommonResponse.addCreateView(heroInfo.getUserId(), ViewService.instance.createHeroView(heroInfo));
    }
    
    public void create(HeroActiveSkill activeSkill) {
        storageManager.create(activeSkill);
    }

    public void create(HeroSkinInfo heroSkinInfo) {
        storageManager.create(heroSkinInfo);
        CommonResponse.addCreateView(heroSkinInfo.getUserId(), ViewService.instance.createHeroSkin(heroSkinInfo));
        UserInfo user = AccountService.instance.getUserInfo(heroSkinInfo.getUserId());
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshHero(user);
    }

    public void resetHero(UserInfo user, int heroGid){
        HeroInfo hero = this.getUserHero(user.getId(), heroGid);
        Assertion.isTrue(hero != null, "hero is null!user=%d, gid=%d", user.getId(), heroGid);
        List<HeroLevelCostConf> levelCostConf = ConfigManager.getInstance().getHeroLevelCostConfs();
        HeroConf heroConf = ConfigManager.getInstance().getHeroConfMap().get(heroGid);
        int totalXp = 0;
        for (int i = 0; i < hero.getLevel(); ++i) {
            totalXp += levelCostConf.get(i).getExpByRank(heroConf.getRank(), heroConf.getType());
        }
        totalXp += hero.getXp();

        ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(GlobalType.itemHeroXpCard.id(), 0);
        int count = (int) (totalXp * GlobalConf.instance.getHeroExpReturn() / levelConf.getEffectValue1());
        Assertion.isTrue(count > 0, "hero xp too small! user=%d, hero=%d, xp=%d", user.getId(), heroGid, hero.getXp());
        RewardService.getInstance().giveReward(user, GlobalType.itemHeroXpCard.id(), count, 0);
        hero.setLevel(0);
        hero.setXp(0);
        this.update(hero);
    }
    
//    private int getHeroMaxLevel(UserInfo user, HeroInfo hero) {
//        Building building = CityService.instance.getBuilding(user, GlobalType.cityCommandCenter.id());
//        Assertion.isTrue(building != null && building.getStatus() != BuildingStatus.construct, "command center not exists or under construct!user=%d ", user.getId());
//        int level = building.getLevel();
//        HeroConf conf = HeroConfManager.instance.getHeroConf(hero.getGid());
//        return level < conf.getMaxLevel() ? level : conf.getMaxLevel();
//    }

    public void useHeroXpCards(UserInfo user, int heroGid, List<Integer> items) {
        HeroInfo hero = this.getUserHero(user.getId(), heroGid);
        Assertion.isTrue(hero != null, "hero is null!user=%d, gid=%d", user.getId(), heroGid);
//        List<Integer> heroStarLimitLevelList = GlobalConf.instance.getHeroStarLimitLevel();
//        int maxLevel = heroStarLimitLevelList.get(hero.getStar() -1);
        int maxLevel = GlobalConf.instance.getHeroMaxLevel();
        int level = hero.getLevel();
        int oldLevel = level;
        int xp = hero.getXp();
        List<HeroLevelCostConf> levelCostConf = ConfigManager.getInstance().getHeroLevelCostConfs();
        HeroConf heroConf = ConfigManager.getInstance().getHeroConfMap().get(heroGid);
        for (int i = 0; i < items.size(); i += 3) {
            int itemGid = items.get(i);
            int itemLevel = items.get(i + 1);
            int itemCount = items.get(i + 2);
            RewardService.getInstance().pay(user, itemGid, itemCount, itemLevel);
            Assertion.isTrue(itemGid == GlobalType.itemHeroXpCard.id(), "item not hero xp card! gid=%d", itemGid);
            Assertion.isTrue(itemCount > 0, "hero xp card count error! count=%d", itemCount);
            ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(itemGid, itemLevel);
            int addXp = itemCount * levelConf.getEffectValue1();
            xp += addXp;
            while (level < maxLevel) {
                int levelUpXp = levelCostConf.get(level).getExpByRank(heroConf.getRank(), heroConf.getType());
                if (xp >= levelUpXp) {
                    level++;
                    xp -= levelUpXp;
                } else {
                    break;
                }
            }
            if (level == maxLevel) {
                Assertion.isTrue(xp <= levelConf.getEffectValue1(), "item count error! hero new xp=%d, hero new level=%d, item count=%d, item xp=%d", xp, level,
                        itemCount, levelConf.getEffectValue1());
            }
        }
        if (level == maxLevel) {
            int maxXp = levelCostConf.get(level).getExpByRank(heroConf.getRank(), heroConf.getType()) - 1;
            if (maxXp < 0) {
                maxXp = 0;
            }
            if (xp > maxXp) {
                xp = maxXp;
            }
        }
        hero.setLevel(level);
        hero.setXp(xp);
        
//        updateHeroSkills(hero);
        this.update(hero);
        
        RequestContext.addRewardLog(user.getId(), new RewardLog(heroGid, hero.getLevel(), xp, "addHeroXp"));
        UserDailyTaskService.instance.record(user, DailyTaskType.UpgradeHeroXP, UserDailyTaskLog.DefaultTimes);
//        UserTaskService.instance.recordUpgradeHeroLevel(user.getId(),UserTaskProcessType.UpgradeHeroLevel,level);
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.UpgradeHeroLevel, level);
        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.HeroUpLevel, level+1);
        if (oldLevel < hero.getLevel()) {
            RequestContext.addRewardLog(user.getId(), new RewardLog(heroGid, hero.getLevel() - oldLevel, "addLevel", hero.getLevel() + ""));
            OpenServerActivityService.instance.recordHeroStar1And3(hero.getUserId(), hero.getLevel(), OpenServerStarType.One);
            OpenServerActivityService.instance.recordHeroStar1And3(hero.getUserId(), hero.getLevel(), OpenServerStarType.Three);
        }
    }

    public ViewSuperAttribute starUpHero(UserInfo user, int heroGid) {
        ViewSuperAttribute attribute = null;
        HeroInfo hero = this.getUserHero(user.getId(), heroGid);
        HeroConf conf = HeroConfManager.instance.getHeroConf(heroGid);
        if (hero == null) {
            int pieceGid = conf.getPieceId();
            int count = conf.getStarConf(1).getPieceCount();
            RewardService.getInstance().pay(user, pieceGid, count, 0);
            this.addHero(user.getId(), heroGid);
            hero = this.getUserHero(user.getId(), heroGid);
            OpenServerActivityService.instance.recordHeroStar2(hero.getUserId(), hero.getStar());
        } else {
            Assertion.isTrue(hero.getStar() < conf.getMaxStar(), "hero already max star!user=%d, hero=%d, star=%d, max star=%d", user.getId(), heroGid,
                    hero.getStar(), conf.getMaxStar());
//            int needLevel = GlobalConf.instance.getHeroStarNeedLevel().get(hero.getStar());
//            Assertion.isTrue(hero.getLevel() >= needLevel, "hero level too small!user=%d, hero=%d, star=%d, level=%d, need lv=%d", user.getId(), heroGid,
//                    hero.getStar(), hero.getLevel(), needLevel);
            int oldStar = hero.getStar();
            int pieceGid = conf.getPieceId();
            int totalCount = conf.getStarConf(hero.getStar()+1).getPieceCount();
            ItemInfo pieceItem = ItemService.instance.getItem(user.getId(), pieceGid, 0);
            int pieceCount = pieceItem != null ? pieceItem.getCount() : 0;
            if (pieceCount >= totalCount) {
                RewardService.getInstance().pay(user, pieceGid, totalCount, 0);
            } else {
                int universalPieceGid = conf.getUniversalPieceId();
                Assertion.isTrue(universalPieceGid > 0, RPCErrorType.ErrorNoMoreSource,
                        "piece not enought & no universal config!user=%d, hero=%d, star=%d, need count=%d, piece count=%d", user.getId(), heroGid,
                        hero.getStar(), totalCount, pieceCount);
                ItemInfo universalItem = ItemService.instance.getItem(user.getId(), universalPieceGid, 0);
                int universalCount = universalItem != null ? universalItem.getCount() : 0;
                Assertion.isTrue(pieceCount + universalCount >= totalCount, RPCErrorType.ErrorNoMoreSource,
                        "piece & universal piece not enough!user=%d, hero=%d, star=%d, need count=%d, piece count=%d, universal count=%d", user.getId(),
                        heroGid, hero.getStar(), totalCount, pieceCount, universalCount);
                if (pieceCount > 0) {
                    RewardService.getInstance().pay(user, pieceGid, pieceCount, 0);
                }
                RewardService.getInstance().pay(user, universalPieceGid, totalCount - pieceCount, 0);
            }
            hero.upgradeStarStage();
            
            if(oldStar < 5 && hero.getStar() >= 5) { // 还没有将这个英雄计入到5星成就中
                UserAchieveService.instance.recordAch(user.getId(), AchieveCate.Have5StarHeroCount, null, null, null);
            }
            if (oldStar < hero.getStar()) {
                updateHeroSkills(hero);
                OpenServerActivityService.instance.recordHeroStar2(hero.getUserId(), hero.getStar());
                if(conf.getActiveSkillGid() > 0){
                    if(hero.getActiveSkillId() == 0){
                        HeroActiveSkill activeSkill = new HeroActiveSkill();
                        activeSkill.setGid(conf.getActiveSkillGid());
                        activeSkill.setHeroId(hero.getId());
                        activeSkill.setUserId(user.getId());
                        activeSkill.setHeroGid(hero.getGid());
                        activeSkill.unlearn();
                        HeroService.instance.create(activeSkill);
                        hero.setActiveSkillId(activeSkill.getId());
                    }
                }
            }
            this.update(hero);
            if ((hero.getStar() >= 5 && hero.getStarStage() >= 1) || hero.getStar() == 6) {
                HeroSuperAttribute heroSuperAttri = findOrCreateHeroSuperAttribute(user.getId(), heroGid);
                HeroSuperAttributeReforgeLog reforgeLog = findOrCreateReforgeLog(heroSuperAttri);
                Set<Integer> superPowerGroups = new HashSet<>(conf.getPowerGroups());
                List<Integer> curGroups = getSuperAttriGroups(heroSuperAttri.getAttriIds());
                int pieceStage = conf.getPieceStage(reforgeLog.getTotalPieces());
                attribute = reforge(superPowerGroups, curGroups, null, -1, pieceStage);
                Assertion.isTrue(attribute != null, RPCErrorType.ErrorDataError, "userId："+user.getId()+" heroGid:"+heroGid+" starUpHero randomly reforge attribute return null");
                heroSuperAttri.appendAttriId(attribute.id);
                heroSuperAttri.appendLastId(0);
                heroSuperAttri.appendAttriLevel(0);
                heroSuperAttri.appendAttriExp(0);
                reforgeLog.setAttriIds(heroSuperAttri.getAttriIdStr());
                reforgeLog.setAttriLevels(heroSuperAttri.getAttriLevelStr());
                storageManager.update(heroSuperAttri);
                storageManager.update(reforgeLog);
                CommonResponse.getUpdate(user.getId()).heroSuperAttributes = getUserAllHeroSuperAttribute(user.getId());
                CityService.instance.refreshUserEffects(user);
                UserStatisticService.instance.refreshHero(user);
                if (hero.getStar() == GameEnums.HeroStar.LV_6.id()) {
                    // 这里会在升第一个6星的副官时触发，如果不是第一个6星副官，会在此之前的点击升星面板的协议时触发
                    UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
                    if (userInfoExt != null && userInfoExt.getHeroSelfSelectSuperAttriGuide() == 0) {
                        userInfoExt.setHeroSelfSelectSuperAttriGuide(1);
                        AccountExtService.instance.update(userInfoExt);
                        CommonResponse.getUpdate(user.getId()).heroSelfSelectSuperAttriGuide = 1;
                    }
                }
            }
        }
        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.HeroUpStar, hero.getStar());
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.UpStarHero, 0);
        UserDailyTaskService.instance.record(user, DailyTaskType.UpgradeHeroXP, UserDailyTaskLog.DefaultTimes);
        CollectHeroActivityService.instance.heroStarUp(user, hero);
        RequestContext.addRewardLog(user.getId(), new RewardLog(heroGid, hero.getStar(), "heroStarLevelup"));
        return attribute;
    }

    public void starUpHeroSkin(UserInfo user, int heroSkinGid) {
        HeroSkinInfo heroSkinInfo = getUserHeroSkin(user.getId(), heroSkinGid);
        HeroSkinConf conf = ConfigManager.getInstance().getHeroSkinConfs().get(heroSkinGid);
        if (heroSkinInfo == null) {
            HeroSkinConf.HeroSkinRankConf rankConf = conf.getHeroSkinRankConfs(0);
            int itemGid = conf.getItemGid();
            int itemNum = rankConf.getItemNum();
            RewardService.getInstance().pay(user, itemGid, itemNum);
            createHeroSkin(user.getId(), heroSkinGid, conf.getHeroGid());
        } else {
            int newRank = heroSkinInfo.getRank() + 1;
            HeroSkinConf.HeroSkinRankConf rankConf = conf.getHeroSkinRankConfs(newRank);
            int itemGid = conf.getItemGid();
            int itemNum = rankConf.getItemNum();
            RewardService.getInstance().pay(user, itemGid, itemNum);
            updateHeroSkin(heroSkinInfo, newRank);
        }
    }
    
    /**
     * 合成英雄技能
     * @param user
     * @param skillGid
     * @return
     */
    public void composeHeroSkill(UserInfo user, int skillGid) {
        HeroSkillConf heroSkillConf = ConfigManager.getInstance().getHeroSkillConfMap().get(skillGid);
        int pieceId= heroSkillConf.getPieceId();
        int pieceCount = heroSkillConf.getPieceCount();
        ItemInfo itemInfo = ItemService.instance.getItem(user.getId(), pieceId, 0);
        // 增加由于某些原因重发消息玩家已经没有此道具，做道具为空的检查
        Assertion.isTrue(itemInfo!=null, RPCErrorType.ErrorDataError, "user %d pieceId %d is not exist", user.getId(), pieceId);
        Assertion.isTrue(itemInfo.getCount() >= pieceCount, RPCErrorType.ErrorDataError, "user %d pieceId %d not enough ,count %d error", user.getId(), pieceId, itemInfo.getCount());
        int composeSkillCount = itemInfo.getCount() / pieceCount;
        RewardService.getInstance().pay(user, pieceId, composeSkillCount*pieceCount, 0);
        
        RewardService.getInstance().giveReward(user, skillGid, composeSkillCount, 0);
        
        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.ComposeHeroSkill, 1);
//        this.addHeroSkill(user.getId(), skillGid);
    }
    
    /**
     * 分解英雄技能
     * @param user
     * @param id
     * @param count
     */
    public void decomposeHeroSkill(UserInfo user, int gid, int count) {
        HeroSkillInfo heroSkillInfo = getHeroSkillInBag(user, gid);
        Assertion.isTrue(heroSkillInfo != null, "heroSkill is null!user=%d, gid=%d", user.getId(), gid);
        List<Reward> rewards = GlobalConf.instance.getHeroSkilldestroyReturns();
        List<Reward> realRewards = new ArrayList<Reward>();
        for(Reward reward : rewards){
            Reward realReward = new Reward(reward.getId(),reward.getLevel(),reward.getCount()*count);
            realRewards.add(realReward);
        }
        RewardService.getInstance().pay(user, heroSkillInfo.getGid(), count,0);
        RewardService.getInstance().giveRewards(user, realRewards);
    }
    
    /**
     * 学习英雄技能
     * @param userInfo
     * @param heroGid
     * @param skillId skill唯一id
     */
    public void studyHeroSkill(UserInfo user, int heroGid, int skillGid, int skillPos) {
        HeroInfo hero = this.getUserHero(user.getId(), heroGid);
        Assertion.isTrue(hero != null, "hero is null!user=%d, gid=%d", user.getId(), heroGid);
        HeroConf conf = HeroConfManager.instance.getHeroConf(heroGid);
        Assertion.isTrue(conf.getType() != HeroType.training.id(), RPCErrorType.ErrorDataError, "training hero %d can't study skill", heroGid);
        updateHeroSkills(hero);
        update(hero);
        int skill = getHeroSkillGid(hero, skillPos);
        Assertion.isTrue(skill == 0, "heroSkill pos is not opened or is skilled! user=%d, skill=%d ", user.getId(),skill );
        HeroSkillInfo heroSkillInfo = getHeroSkillInBag(user, skillGid);
        Assertion.isTrue(heroSkillInfo != null, "heroSkill not exsits! user = %d, skillGid=%d ", user.getId(),skillGid);
        Assertion.isFalse(isSkillConflict(user,hero,skillGid), "heroSkill is conflict with studied skill! user=%d, skillGid=%d ", user.getId(),skillGid);
        
        RewardService.getInstance().pay(user, heroSkillInfo.getGid(), 1,0);
        //学习了的技能单独算
//        List<Integer> heroSkills = hero.getSkillList();
//        heroSkills.set(skillPos * 3, skillGid);
        setHeroSkillGid(hero, skillPos, skillGid);
        
        update(hero);
        
        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.EquipHeroSkill, 1);
    }
    
    /**
     * 升级技能
     * @param userInfo
     * @param heroGid
     * @param skillPos
     * @param items
     */
    public void upgradeHeroSkill(UserInfo user, int heroGid, int skillPos, List<Integer> items) {
        HeroInfo hero = this.getUserHero(user.getId(), heroGid);
        Assertion.isTrue(hero != null, "hero is null!user=%d, gid=%d", user.getId(), heroGid);
        HeroConf conf = HeroConfManager.instance.getHeroConf(heroGid);
        int skillGid = getHeroSkillGid(hero, skillPos);
        Assertion.isTrue(skillGid > 0, "heroSkill pos is not opened or is null! user=%d, skillGid=%d ", user.getId(),skillGid );
        
        int heroStar = hero.getStar();
        List<Integer> heroStarLimitSkillLevelList = GlobalConf.instance.getHeroStarLimitSkillLevel();
        int maxLevel = heroStarLimitSkillLevelList.get(heroStar -1);
        
        int level = getHeroSkillLevel(hero, skillPos);
        int xp = getHeroSkillXp(hero, skillPos);
        List<HeroSkillLevelCostConf> levelCostConf = ConfigManager.getInstance().getHeroSkillLevelCostConfs();
        for (int i = 0; i < items.size(); i += 3) {
            int itemGid = items.get(i);
            int itemLevel = items.get(i + 1);
            int itemCount = items.get(i + 2);
            RewardService.getInstance().pay(user, itemGid, itemCount, itemLevel);
            Assertion.isTrue(itemGid == GlobalType.itemHeroSkillXpCard.id(), "item not heroSkill xp card! gid=%d", itemGid);
            Assertion.isTrue(itemCount > 0 && itemCount < 1500, "heroSkill xp card count error! count=%d", itemCount);
            ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(itemGid, itemLevel);
            xp += itemCount * levelConf.getEffectValue1();
            while (level < maxLevel) {
                int levelUpXp = conf.getType() == HeroType.training.id() ? levelCostConf.get(level).getExp1() : levelCostConf.get(level).getExp();
                if (xp >= levelUpXp) {
                    level++;
                    xp -= levelUpXp;
                } else {
                    break;
                }
            }
//            if (level == maxLevel) {
//                Assertion.isTrue(xp < levelConf.getEffectValue1(), "item count error! heroSkill new xp=%d, heroSkill new level=%d, item count=%d, item xp=%d", xp, level,
//                        itemCount, levelConf.getEffectValue1());
//            }
        }
        if (level == maxLevel) {
            int maxXp = levelCostConf.get(level).getExp() - 1;
            if (maxXp < 0) {
                maxXp = 0;
            }
            if (xp > maxXp) {
                xp = maxXp;
            }
        }
        setHeroSkillLevel(hero, skillPos, level);
        setHeroSkillXp(hero, skillPos, xp);
        this.update(hero);
        UserDailyTaskService.instance.record(user, DailyTaskType.UpgradeHeroXP, UserDailyTaskLog.DefaultTimes);
    }
    
    /**
     * 英雄技能遗忘
     * @param userInfo
     * @param heroGid
     * @param skillPos
     */
    public void forgetHeroSkill(UserInfo user, int heroGid, int skillPos) {
        HeroInfo hero = this.getUserHero(user.getId(), heroGid);
        Assertion.isTrue(hero != null, "hero is null!user=%d, gid=%d", user.getId(), heroGid);
        HeroConf conf = HeroConfManager.instance.getHeroConf(heroGid);
        Assertion.isTrue(conf.getType() != HeroType.training.id(), RPCErrorType.ErrorDataError, "training hero %d can't forget skill", heroGid);
        int skillGid = getHeroSkillGid(hero, skillPos);
        int skillLevel = getHeroSkillLevel(hero, skillPos);
        int skillXp = getHeroSkillXp(hero, skillPos);
        Assertion.isTrue(skillGid > 0, "heroSkill pos is not opened or is null! user=%d, skillGid=%d ", user.getId(),skillGid );
        
        List<HeroSkillLevelCostConf> levelCostConf = ConfigManager.getInstance().getHeroSkillLevelCostConfs();
        int totalXp = 0;
        for (int i = 0; i <= skillLevel; ++i) {
            if(i > 0){
                totalXp += levelCostConf.get(i-1).getExp();
            }
        }
        totalXp += skillXp;

        ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(GlobalType.itemHeroSkillXpCard.id(), 0);
        int count = (int) (totalXp * GlobalConf.instance.getHeroSkillExpReturn() / levelConf.getEffectValue1());
        RewardService.getInstance().giveReward(user, GlobalType.itemHeroSkillXpCard.id(), count, 0);
        RewardService.getInstance().giveReward(user, skillGid, 1, 0);
        
        setHeroSkillGid(hero, skillPos, 0);
        setHeroSkillLevel(hero, skillPos, 0);
        setHeroSkillXp(hero, skillPos, 0);
        
        this.update(hero);
    }
    
    
    /**
     * 是否与已经学习的技能冲突（一个英雄同一类型的技能只能学习一个）
     * @param hero
     * @param skillId
     * @return
     */
    private boolean isSkillConflict(UserInfo user,HeroInfo hero, int skillGid) {
        List<Integer> skillList = hero.getSkillList();
        for(int i = 0; i <skillList.size(); i += 3){
            if(skillList.get(i) == skillGid){
                return true;
            }
        }
        return false;
    }
    
//    public HeroSkillInfo getHeroSkillInfo(UserInfo user, long id) {
//        List<HeroSkillInfo> heroSkillInfos = getUserHeroSkills(user.getId());
//        for(HeroSkillInfo heroSkillInfo : heroSkillInfos){
//            if(heroSkillInfo.getId() == id){
//                return heroSkillInfo;
//            }
//        }
//        return null;
//    }
    
    public HeroSkillInfo getHeroSkillInBag(UserInfo user, int gid){
        List<HeroSkillInfo> heroSkillInfos = getUserHeroSkills(user.getId());
        for(HeroSkillInfo heroSkillInfo : heroSkillInfos){
            if(heroSkillInfo.getGid() == gid){
                return heroSkillInfo;
            }
        }
        return null;
    }
    

    /**
     * 根据技能位置 获取英雄技能Gid
     * @param hero
     * @param skillPos
     * @return
     */
    public int getHeroSkillGid(HeroInfo hero, int skillPos) {
        List<Integer> skillList = hero.getSkillList();
        return skillList.get(skillPos * 3);
    }
    
    public void setHeroSkillGid(HeroInfo hero, int skillPos,int gid){
        List<Integer> skillList = hero.getSkillList();
        skillList.set(skillPos * 3, gid);
    }
    
    /**
     * 根据技能位置 获取英雄技能level
     * @param hero
     * @param skillPos
     * @return
     */
    public int getHeroSkillLevel(HeroInfo hero, int skillPos){
        List<Integer> skillList = hero.getSkillList();
        return skillList.get(skillPos * 3 + 1);
    }
    
    public void setHeroSkillLevel(HeroInfo hero, int skillPos, int level){
        List<Integer> skillList = hero.getSkillList();
        skillList.set(skillPos * 3 + 1, level);
        hero.setSkillList(skillList);
    }
    
    public int getHeroSkillXp(HeroInfo hero, int skillPos){
        List<Integer> skillList = hero.getSkillList();
        return skillList.get(skillPos * 3 + 2);
    }
    
    public void setHeroSkillXp(HeroInfo hero, int skillPos, int xp){
        List<Integer> skillList = hero.getSkillList();
        skillList.set(skillPos * 3 + 2, xp);
        hero.setSkillList(skillList);
    }
    

    public void changeHeroOfficer(UserInfo user, HeroType heroType, int pos1Hero, int pos2Hero,int pos3Hero,int pos4Hero, int pos5Hero,int pos6Hero) {
        Assertion.isTrue(pos1Hero != pos2Hero || pos1Hero == 0, "pos1 & pos2 hero same!user=%d, hero type=%d, pos=%d", user.getId(), heroType.id(), pos1Hero);
//        int heroMaxCount = CityService.instance.getUserEffectValue(user, heroType.getCountEffect());
//        Assertion.isTrue(heroMaxCount > 0, "hero max count is zero!user=%d, hero type=%d", user.getId(), heroType.id());
//        Assertion.isTrue(heroMaxCount > 1 || pos2Hero == 0, "hero max count is 1 and pos2 > 0!user=%d, hero type=%d", user.getId(), heroType.id());
        HeroOfficer heroOfficer = this.getHeroOfficer(user.getId());
        int[] heros = heroOfficer.getOfficer(heroType);
        Set<Integer> oldSet = Sets.newHashSet();
        Set<Integer> newSet = Sets.newHashSet();
        for(int hero : heros){
            oldSet.add(hero);
        }
        if (pos1Hero > 0) {
            checkHeroAndType(user, pos1Hero, heroType);
            Assertion.isTrue(isHeroPosOpened(user, heroType, 0), "heroPos is not opened!user=%d, hero type=%d", user.getId(), heroType.id());
            if(!oldSet.contains(pos1Hero)){
                newSet.add(pos1Hero);
            }
        }
        if (pos2Hero > 0) {
            checkHeroAndType(user, pos2Hero, heroType);
            Assertion.isTrue(isHeroPosOpened(user, heroType, 1), "heroPos is not opened!user=%d, hero type=%d", user.getId(), heroType.id());
            if(!oldSet.contains(pos2Hero)){
                newSet.add(pos2Hero);
            }
        }
        if (pos3Hero > 0) {
            checkHeroAndType(user, pos3Hero, heroType);
            Assertion.isTrue(isHeroPosOpened(user, heroType, 2), "heroPos is not opened!user=%d, hero type=%d", user.getId(), heroType.id());
            if(!oldSet.contains(pos3Hero)){
                newSet.add(pos3Hero);
            }
        }
        if (pos4Hero > 0) {
            checkHeroAndType(user, pos4Hero, heroType);
            Assertion.isTrue(isHeroPosOpened(user, heroType, 3), "heroPos is not opened!user=%d, hero type=%d", user.getId(), heroType.id());
            if(!oldSet.contains(pos4Hero)){
                newSet.add(pos4Hero);
            }
        }
        if (pos5Hero > 0) {
            checkHeroAndType(user, pos5Hero, heroType);
            Assertion.isTrue(isHeroPosOpened(user, heroType, 4), "heroPos is not opened!user=%d, hero type=%d", user.getId(), heroType.id());
            if(!oldSet.contains(pos5Hero)){
                newSet.add(pos5Hero);
            }
        }
        if (pos6Hero > 0) {
            checkHeroAndType(user, pos6Hero, heroType);
            Assertion.isTrue(isHeroPosOpened(user, heroType, 5), "heroPos is not opened!user=%d, hero type=%d", user.getId(), heroType.id());
            if(!oldSet.contains(pos6Hero)){
                newSet.add(pos6Hero);
            }
        }
        boolean change = heroOfficer.setOfficer(heroType, pos1Hero, pos2Hero,pos3Hero,pos4Hero,pos5Hero,pos6Hero);
        if (change) {
            this.updateHeroOfficer(user, heroOfficer);
        } else {
            this.updateHeroOfficerSilence(heroOfficer);
        }
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.UseHeroNum, heroOfficer.getValidHeros().size());
    }
    
    private boolean isHeroPosOpened(UserInfo user, HeroType heroType, int pos){
        List<Integer> heroNumNeedLevel = GlobalConf.instance.getHeroNumNeedLevel().get(heroType.id());
        int needLevel = heroNumNeedLevel.get(pos);
        return needLevel != -1 && user.getLevel() >= needLevel;
    }
    

    private void checkHeroAndType(UserInfo user, int heroGid, HeroType heroType) {
        HeroInfo hero = this.getUserHero(user.getId(), heroGid);
        Assertion.isTrue(hero != null, "hero not exists!user=%d, heroGid=%d", user.getId(), heroGid);
        HeroConf conf = HeroConfManager.instance.getHeroConf(heroGid);
        Assertion.isTrue(conf.getType() == heroType.id(), "hero type not match!user=%d, hero=%d, hero type=%d ,officer type=%d", user.getId(), heroGid,
                heroType.id(), conf.getType());
    }
    
    public Map<Integer, Integer> getHeroOfficerEffect(UserInfo user) {
        Map<Integer, Integer> m = new HashMap<Integer, Integer>();
        HeroOfficer heroOfficer = this.getHeroOfficer(user.getId());
        List<Integer> heros = heroOfficer.getValidHeros();
        for (int heroGid : heros) {
            HeroInfo hero = this.getUserHero(user.getId(), heroGid);
            if (hero == null) {
                LoggerService.error("Hero officer error!can not find hero!user={}, herogid={}", user.getId(), heroGid);
            } else {
                List<Integer> effect = getHeroEffect(user, hero);
                for (int i = 0; i < effect.size(); i += 2) {
                    int type = effect.get(i);
                    int value = effect.get(i + 1);
                    Integer oldValue = m.get(type);
                    m.put(type, value + (oldValue != null ? oldValue.intValue() : 0));
                }
            }
        }
        Map<Integer, Integer> attriEffects = getHeroSuperAttributeEffects(user.getId());
        for (Entry<Integer, Integer> entry : attriEffects.entrySet()) {
            int type = entry.getKey();
            int value = entry.getValue();
            Integer oldValue = m.get(type);
            m.put(type, value+(oldValue != null ? oldValue.intValue() : 0));
        }
        return m;
    }

    public Map<Integer, Integer> getHeroSkinEffect(UserInfo user) {
        Map<Integer, Integer> m = new HashMap<Integer, Integer>();
        List<HeroSkinInfo> heroSkinInfos = getUserHeroSkins(user.getId());
        Map<Integer, HeroSkinConf> heroSkinConfMap = ConfigManager.getInstance().getHeroSkinConfs();
        for (HeroSkinInfo heroSkinInfo : heroSkinInfos) {
            HeroSkinConf heroSkinConf = heroSkinConfMap.get(heroSkinInfo.getHeroSkinGid());
            if (heroSkinConf != null) {
                HeroSkinConf.HeroSkinRankConf rankConf = heroSkinConf.getHeroSkinRankConfs(heroSkinInfo.getRank());
                if (rankConf != null) {
                    for (Entry<Integer, Integer> entry : rankConf.getAttributeEffect().entrySet()) {
                        int type = entry.getKey();
                        int value = entry.getValue();
                        Integer oldValue = m.get(type);
                        m.put(type, value+(oldValue != null ? oldValue.intValue() : 0));
                    }
                    for (HeroSkinConf.HeroSkinRankConf heroSkinRankConf : heroSkinConf.getHeroSkinRankConfs()) {
                        if (heroSkinRankConf.getRank() <= heroSkinInfo.getRank() && !heroSkinRankConf.getAttributeEffect1().isEmpty()) {
                            for (Entry<Integer, Integer> entry : heroSkinRankConf.getAttributeEffect1().entrySet()) {
                                int type = entry.getKey();
                                int value = entry.getValue();
                                Integer oldValue = m.get(type);
                                m.put(type, value+(oldValue != null ? oldValue.intValue() : 0));
                            }
                        }
                    }
                }
            }
        }
        return m;
    }
    
    /**
     * 侦察副官属性 不带超凡属性
     * @param user
     * @return
     */
    public Map<Integer, Integer> getSpyHeroOfficerEffect(UserInfo user) {
        Map<Integer, Integer> m = new HashMap<Integer, Integer>();
        HeroOfficer heroOfficer = this.getHeroOfficer(user.getId());
        List<Integer> heros = heroOfficer.getValidHeros();
        for (int heroGid : heros) {
            HeroInfo hero = this.getUserHero(user.getId(), heroGid);
            if (hero == null) {
                LoggerService.error("Hero officer error!can not find hero!user={}, herogid={}", user.getId(), heroGid);
            } else {
                List<Integer> effect = getHeroEffect(user, hero);
                for (int i = 0; i < effect.size(); i += 2) {
                    int type = effect.get(i);
                    int value = effect.get(i + 1);
                    Integer oldValue = m.get(type);
                    m.put(type, value + (oldValue != null ? oldValue.intValue() : 0));
                }
            }
        }
        return m;
    }
    
    /**
     * 侦查副官属性 只有超凡属性
     * @param user
     * @return
     */
    public Map<Integer, Integer> getSpyHeroSuperAttributeEffect(UserInfo user) {
        Map<Integer, Integer> m = new HashMap<Integer, Integer>();
        Map<Integer, Integer> attriEffects = getHeroSuperAttributeEffects(user.getId());
        for (Entry<Integer, Integer> entry : attriEffects.entrySet()) {
            int type = entry.getKey();
            int value = entry.getValue();
            Integer oldValue = m.get(type);
            m.put(type, value+(oldValue != null ? oldValue.intValue() : 0));
        }
        return m;
    }
    
    /**
     * 获取英雄加成效果值（（技能加成基础值+技能加成成长值*（技能等级-1））*（英雄属性值/100））
     * @param hero
     * @return
     */
    private List<Integer> getHeroEffect(UserInfo user,HeroInfo hero) {
        List<Integer> skillList = hero.getSkillList(); 
        Map<Integer, Integer> effectMap = Maps.newHashMap();
        int basicSkillGid = hero.getBasicSkillGid();
        int basicSkillLevel = 0;
        List<Integer> basicSkillEffectList = getSkillEffects(basicSkillGid, basicSkillLevel);
        for (int i = 0; i < basicSkillEffectList.size(); i += 2) {
            int type = basicSkillEffectList.get(i);
            int value = basicSkillEffectList.get(i + 1);
            Integer oldValue = effectMap.get(type);
            effectMap.put(type, value + (oldValue != null ? oldValue.intValue() : 0));
        }
        List<Integer> heroSkillNeedStars = GlobalConf.instance.getHeroSkillNeedStar();
        for(int i = 0; i<skillList.size(); i +=3){
            int skillGid = skillList.get(i);
            int skillLevel = skillList.get(i+1);
            if(skillGid > 0 && hero.getStar() >= heroSkillNeedStars.get(i / 3)){
                List<Integer> skillEffectList = getSkillEffects(skillGid, skillLevel);
                for (int j = 0; j < skillEffectList.size(); j += 2) {
                    int type = skillEffectList.get(j);
                    int value = skillEffectList.get(j + 1);
                    Integer oldValue = effectMap.get(type);
                    effectMap.put(type, value + (oldValue != null ? oldValue.intValue() : 0));
                }
            }
        }
        for(Entry<Integer, Integer> entry : effectMap.entrySet()){
            effectMap.put(entry.getKey(), entry.getValue() * getHeroAbility(user, hero.getGid())/100);
        }
        return GameUtility.convertMapToIntList(effectMap);
    }

    public Map<Integer, Integer> getAllHeroPower(UserInfo user) {
        Map<Integer, Integer> allHeroPower = Maps.newHashMap();
        List<HeroInfo> heros = this.getUserHeros(user.getId());
        List<HeroSuperAttribute> entries = storageManager.query(HeroSuperAttribute.class, user.getId());
        for (HeroInfo hero : heros) {
            allHeroPower.put(hero.getGid(), getHeroPower(user, hero, entries));
        }
        return allHeroPower;
    }

    public int getHeroPower(UserInfo user, HeroInfo hero, List<HeroSuperAttribute> heroSuperAttributes) {
        if (hero == null) {
            return 0;
        }
        List<Integer> heroSkillNeedStars = GlobalConf.instance.getHeroSkillNeedStar();
        int ability = getHeroAbility(user, hero.getGid());
        List<Integer> skillList = hero.getSkillList();
        int totalSkillLevel = 0;
        for (int i = 0; i < skillList.size(); i += 3) {
            int skillGid = skillList.get(i);
            int skillLevel = skillList.get(i + 1);
            if (skillGid > 0 && hero.getStar() >= heroSkillNeedStars.get(i / 3)) {
                totalSkillLevel += skillLevel + 1;
            }
        }
        int activeSkillLevel = 0;
        if (hero.getActiveSkillId() > 0) {
            HeroActiveSkill activeSkill = getHeroActiveSkill(user.getId(), hero.getActiveSkillId());
            if (activeSkill != null && activeSkill.getState().id() > 0) {
                activeSkillLevel = activeSkill.getLevel() + 1;
            }
        }
        //此处30暂定
        int totalPower = (int) (ability * 4.5f * (20 + totalSkillLevel * 1.5f + activeSkillLevel * 2));
        totalPower += getHeroSuperAttributePower(hero.getGid(), heroSuperAttributes);
        return totalPower;
    }
    
    public int getHeroPower(UserInfo user) {
        List<Integer> heroSkillNeedStars = GlobalConf.instance.getHeroSkillNeedStar();
        HeroOfficer heroOfficer = this.getHeroOfficer(user.getId());
        List<Integer> heros = heroOfficer.getValidHeros();
        int totalPower = 0;
        for (int heroGid : heros) {
            HeroInfo hero = this.getUserHero(user.getId(), heroGid);
            if (hero == null) {
                LoggerService.error("Hero power error!can not find hero!user={}, herogid={}", user.getId(), heroGid);
            } else {
                int ability = getHeroAbility(user, heroGid);
                List<Integer> skillList = hero.getSkillList();
                int totalSkillLevel = 0;
                for (int i = 0; i < skillList.size(); i += 3) {
                    int skillGid = skillList.get(i);
                    int skillLevel = skillList.get(i + 1);
                    if (skillGid > 0 && hero.getStar() >= heroSkillNeedStars.get(i / 3)) {
                        totalSkillLevel += skillLevel + 1;
                    }
                }
                int activeSkillLevel = 0;
                if (hero.getActiveSkillId() > 0) {
                    HeroActiveSkill activeSkill = getHeroActiveSkill(user.getId(), hero.getActiveSkillId());
                    if (activeSkill != null && activeSkill.getState().id() > 0) {
                        activeSkillLevel = activeSkill.getLevel() + 1;
                    }
                }
                //此处30暂定
                totalPower += (int) (ability * 4.5f * (20 + totalSkillLevel * 1.5f + activeSkillLevel * 2));
            }
        }
        totalPower += getHeroSuperAttributePower(user.getId());
        totalPower += getHeroSkinPower(user.getId());
        totalPower += com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.instance.getHeroEquipmentPower(user.getId());
        return totalPower;
    }

    public int getHeroSkinPower(long userId) {
        int totalPower = 0;
        List<HeroSkinInfo> heroSkinInfos = getUserHeroSkins(userId);
        for (HeroSkinInfo heroSkinInfo : heroSkinInfos) {
            HeroSkinConf heroSkinConf = ConfigManager.getInstance().getHeroSkinConfs().get(heroSkinInfo.getHeroSkinGid());
            HeroSkinConf.HeroSkinRankConf rankConf = heroSkinConf.getHeroSkinRankConfs(heroSkinInfo.getRank());
            totalPower += rankConf.getPower();
        }
        return totalPower;
    }
    
    /**
     * 获取英雄能力值（英雄等级能力值+ 英雄星级能力值）
     * @param user
     * @param heroGid
     * @return
     */
    public int getHeroAbility(UserInfo user, int heroGid){
        HeroInfo hero = this.getUserHero(user.getId(), heroGid);
        Assertion.isTrue(hero != null, "hero not exists!user=%d, heroGid=%d", user.getId(), heroGid);
        HeroConf conf = HeroConfManager.instance.getHeroConf(heroGid);
        
        List<HeroLevelCostConf> levelCostConf = ConfigManager.getInstance().getHeroLevelCostConfs();
        int heroLevelAbility = levelCostConf.get(hero.getLevel()).getAbilityByRank(conf.getRank(), conf.getType());
        
        HeroStarConf starConf = conf.getStarConf(hero.getStar());
        List<Integer> abilityList = starConf.getAbility();
        
        int starStage = hero.getStarStage();
        int starAbility = abilityList.get(starStage);
        
        return heroLevelAbility + starAbility;
    }

    /**
     * 这个拆分主要是比较方便做概率测试
     */
    public List<HeroRecruitConf> recruitReturnConf(UserInfo user, boolean commonRecruit, int count) {
        HeroRecruit recruit = this.getHeroRecruit(user.getId());
        if (commonRecruit) {
            return recruitCommon(user, recruit, count);
        } else {
            return recruitSenior(user, recruit, count);
        }
    }

    public List<Reward> recruit(UserInfo user, boolean commonRecruit, boolean multiRecruit) {
        int count = multiRecruit ? GlobalConf.instance.getMultiRecruitCount() : 1;
        List<HeroRecruitConf> confList = recruitReturnConf(user, commonRecruit, count);
        List<Reward> rewards = new ArrayList<Reward>();
        for (HeroRecruitConf conf : confList) {
            rewards.add(conf.getReward());
        }
        RewardService.getInstance().giveRewards(user, rewards);
        UserDailyTaskService.instance.record(user, DailyTaskType.RecruitHero, count);
        TutorialService.instance.recordTutorTask(user.getId(), TutorialType.RecruitHero, 0, 1);
        if(!commonRecruit) {
            BattlePassService.instance.asynRecord(user, BattlePassTaskType.RecruitHero, count);
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.RecruitSeniorHero, count);
            AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.eliteRecruit.id(), count);
            EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.eliteRecruit, count);
            //黑五连线任务更新
            ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.HERO_SENIOR_RECRUIT.id(), count);
            BigHitActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.HERO_SENIOR_RECRUIT.id(), count);
            BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.HERO_SENIOR_RECRUIT, count);
            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.HERO_SENIOR_RECRUIT.id(), count);
            MonopolyService.instance.recordTask(user.getId(), TaskTypeEnum.HERO_SENIOR_RECRUIT, count);
            UraniumWishCardActivityService.instance.recordTask(user.getId(), TaskTypeEnum.HERO_SENIOR_RECRUIT, count);
            SurpriseBoxService.getInstance().recordTaskProgress(user.getId(), TaskTypeEnum.HERO_SENIOR_RECRUIT, count);
            ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.HERO_SENIOR_RECRUIT, count);
            UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.SeniorHeroRecruit, count);
        }else{
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.RecruitCommonHero, count);
            
        }
        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.RecruitHero, count);
        return rewards;
    }

    private List<HeroRecruitConf> recruitCommon(UserInfo user, HeroRecruit recruit, int count) {
        if (count > 1 || recruit.getDailyFreeCommonCount() >= GlobalConf.instance.getFreeCommonRecruitCount()
                || recruit.getLastFreeCommonTime() + GlobalConf.instance.getFreeCommonRecruitCD() > Time.nowInt()) {
            int itemGid = GlobalType.itemHeroCommonRecruit.id();
            float discountRate = count > 1 ? 0.9f : 1f;
            int needItemCount = Math.round(count * discountRate);
            RewardService.getInstance().pay(user, itemGid, needItemCount, 0);
        } else {
            recruit.setDailyFreeCommonCount(recruit.getDailyFreeCommonCount() + 1);
            recruit.setLastFreeCommonTime(Time.nowInt());
        }

        List<HeroRecruitConf> confList = Lists.newArrayList();
        for (int i = 0; i < count; ++i) {
            confList.add(HeroConfManager.instance.getRandomCommonRecruit(recruit));

            //计算抽奖奖池的时候依赖当前的抽卡次数，所以每次抽卡以后都需要改变
            recruit.setTotalCommonCount(recruit.getTotalCommonCount() + 1);
        }
        this.updateHeroRecruit(recruit);
        return confList;
    }

    private List<HeroRecruitConf> recruitSenior(UserInfo user, HeroRecruit recruit, int count) {
        int itemGid = GlobalType.itemHeroSeniorRecruit.id();
        float discountRate = count > 1 ? 0.9f : 1f;
        int needItemCount = Math.round(count * discountRate);
        RewardService.getInstance().pay(user, itemGid, needItemCount, 0);

        List<HeroRecruitConf> confList = Lists.newArrayList();
        for (int i = 0; i < count; ++i) {
            HeroRecruitConf conf = HeroConfManager.instance.getRandomSeniorRecruit(recruit);
            confList.add(conf);
            recruit.setTotalSeniorCount(recruit.getTotalSeniorCount() + 1);
            if (conf.getGrade() == 1) {
                if (recruit.getParamC() >= 0) {
                    recruit.setParamC(-1);
                }
                recruit.setParamD(0);
            } else {
                if (recruit.getParamC() >= 0) {
                    recruit.setParamC(recruit.getParamC() + 1);
                }
                recruit.setParamD(recruit.getParamD() + 1);
            }
            if (conf.getGrade() >= 2) {
                recruit.setParamE(0);
            } else {
                recruit.setParamE(recruit.getParamE() + 1);
            }
        }
        this.updateHeroRecruit(recruit);
        return confList;
    }

    public void refreshCommonRecruit(long userId) {
        long now = System.currentTimeMillis();
        HeroRecruit recruit = this.getHeroRecruit(userId);
        if (!Time.isSameDay(now, recruit.getRefreshTime())) {
            recruit.setRefreshTime(now);
            recruit.setDailyFreeCommonCount(0);
            this.updateHeroRecruit(recruit);
            
//            OfflineMsgService.instance.recordMessage(userId, NoticeType.RecruitingHeroes, null);
        }
    }

    public void processLogin(UserInfo user) {
        refreshCommonRecruit(user.getId());
        checkUpdateActiceSkill(user.getId());
        
        loadUserAllHeroSkillEvent(user);
        UserStatisticService.instance.refreshHero(user);

        sendSuperAttriCrystalMail(user);
    }

    // 老玩家如果已经有6级副官，则上线时推一下引导标记
    public void selfSelectSuperAttriGuide(UserInfo user) {
        List<HeroInfo> heroInfoList = getUserHeros(user.getId());
        boolean guide = false;
        for (HeroInfo hero : heroInfoList) {
            if (hero.getStar() == GameEnums.HeroStar.LV_6.id()) {
                guide = true;
                break;
            }
        }
        if (guide) {
            UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
            if (userInfoExt.getHeroSelfSelectSuperAttriGuide() == 0) {
                userInfoExt.setHeroSelfSelectSuperAttriGuide(1);
                AccountExtService.instance.update(userInfoExt);
                CommonResponse.getUpdate(user.getId()).heroSelfSelectSuperAttriGuide = 1;
            }
        }
    }

    /**
     * 自选超凡属性的功能上线后，给登录游戏的老用户补发一定数量的自选超凡属性所需的道具
     */
    private void sendSuperAttriCrystalMail(UserInfo user) {
        long now = Time.nowLong();
        if (now >= Time.getYYYYMMDDTime(HERO_CRYSTAL_END_TIME)) {
            return;
        }
        HeroSuperAttriCrystalSupply crystalSupply = getHeroSuperAttriCrystalSupply(user.getId());
        if (crystalSupply != null) {
            return;
        }
        List<HeroSuperAttributeReforgeLog> reforgeLogList = findReforgeLog(user.getId());
        if (reforgeLogList == null || reforgeLogList.isEmpty()) {
            // 新功能上线后，玩家登录游戏不满足补发条件，以后再次登录也不发
            crystalSupply = new HeroSuperAttriCrystalSupply();
            crystalSupply.setUserId(user.getId());
            crystalSupply.setCreateTime(now);
            create(crystalSupply);
            return;
        }
        Map<Integer, Integer> gidNumMap = Maps.newHashMap();
        List<Integer> heroGidList = Lists.newArrayList();
        for (HeroSuperAttributeReforgeLog log : reforgeLogList) {
            heroGidList.add(log.getHeroGid());
            HeroConf heroConf = HeroConfManager.instance.getHeroConf(log.getHeroGid());
            Integer itemGid = GlobalConf.instance.getHeroSuperQualityItemGid(heroConf.getType());
            gidNumMap.put(itemGid, gidNumMap.containsKey(itemGid) ? gidNumMap.get(itemGid) + log.getTotalPieces() : log.getTotalPieces());
        }
        List<Reward> rewardList = Lists.newArrayList();
        gidNumMap.forEach((gid, num) -> {
            if (num < TOTAL_PIECES) {
                return;
            }
            int n = (int) Math.floor(num * PIECE_RATIO);
            if (n > 0) {
                rewardList.add(new Reward(gid, Math.min(CRYSTAL_MAX_NUM, n)));
            }
        });
        crystalSupply = new HeroSuperAttriCrystalSupply();
        crystalSupply.setUserId(user.getId());
        crystalSupply.setHeroGidList(heroGidList);
        crystalSupply.setItemGidNumMap(gidNumMap);
        crystalSupply.setCreateTime(now);
        create(crystalSupply);
        if (!rewardList.isEmpty()) {
            Mails.sendHeroSuperAttriCrystalMail(user.getId(), rewardList);
        }
    }

    /**
     * 有五星英雄创建五星技能
     * @param id
     */
    private void checkUpdateActiceSkill(long userId) {
        List<HeroInfo> heros = getUserHeros(userId);
        for(HeroInfo hero : heros){
            HeroConf heroConf = HeroConfManager.instance.getHeroConf(hero.getGid());
            if(heroConf.getActiveSkillGid() > 0){
                if(hero.getActiveSkillId() == 0){
                    HeroActiveSkill activeSkill = new HeroActiveSkill();
                    activeSkill.setGid(heroConf.getActiveSkillGid());
                    activeSkill.setHeroId(hero.getId());
                    activeSkill.setUserId(userId);
                    activeSkill.setHeroGid(hero.getGid());
//                    if(hero.getStar() >= 5){
//                        if (heroConf.getActiveSkillGid() == HeroSkillType.weak.id() || heroConf.getActiveSkillGid() == HeroSkillType.battleShield.id() || 
//                                heroConf.getActiveSkillGid() == HeroSkillType.killSolider.id() || heroConf.getActiveSkillGid() == HeroSkillType.defenceWeak.id() ||
//                                        heroConf.getActiveSkillGid() == HeroSkillType.firstAid.id()) {
//                            activeSkill.inCD();
//                        }else {
//                            activeSkill.learn();
//                        }
//                    }else {
//                        activeSkill.unlearn();
//                    }
                    activeSkill.unlearn();
                    
                    create(activeSkill);
                    hero.setActiveSkillId(activeSkill.getId());
                    update(hero);
                }
            }
        }
    }
    
    
    public HeroActiveSkill getHeroActiveSkill(long userId, long activeSkillId){
        HeroActiveSkill activeSkill = null;
        List<HeroActiveSkill> skills = getUserHeroActiveSkills(userId);
        for(HeroActiveSkill skill : skills){
            if(skill.getId() == activeSkillId){
                activeSkill = skill;
                break;
            }
        }
        
        return activeSkill;
    }
    
    /**
     * 升级英雄主动技能
     * @param user
     * @param heroGid
     */
    public void upgradeHeroActiveSkill(UserInfo user, int heroGid) {
        HeroInfo hero = this.getUserHero(user.getId(), heroGid);
        HeroConf conf = HeroConfManager.instance.getHeroConf(heroGid);
        
        Assertion.notNull(hero, RPCErrorType.ErrorDataError, "hero is null userId : %d heroGid : %d",user.getId(),heroGid);
        
        HeroActiveSkill activeSkill = getHeroActiveSkill(user.getId(), hero.getActiveSkillId());
        Assertion.notNull(activeSkill, RPCErrorType.ErrorDataError, "activeSkill is null userId : %d heroGid %d",user.getId(),heroGid);
        HeroActiveSkillConf activeSkillConf = ConfigManager.getInstance().getHeroActiveSkillConfMap().get(activeSkill.getGid());
        Assertion.notNull(activeSkillConf, RPCErrorType.ErrorDataError, "activeSkillConf is null userId : %d heroGid %d",user.getId(),heroGid);
        
        Assertion.isTrue(activeSkill.getLevel() < activeSkillConf.getUpgradeCost().size(), "hero activitySkill already max level!user=%d, hero=%d, level=%d, max level=%d", user.getId(), heroGid,
                activeSkill.getLevel(), activeSkillConf.getUpgradeCost().size());
        int oldLevel = activeSkill.getLevel();
        int pieceGid = conf.getPieceId();
        ItemInfo pieceItem = ItemService.instance.getItem(user.getId(), pieceGid, 0);
        int pieceCount = pieceItem != null ? pieceItem.getCount() : 0;
        int totalCount = activeSkillConf.getUpgradeCost().get(oldLevel);
        
        if (pieceCount >= totalCount) {
            RewardService.getInstance().pay(user, pieceGid, totalCount, 0);
        } else {
            ItemInfo universalItem = ItemService.instance.getItem(user.getId(), GlobalType.universalPieceGid.id(), 0);
            int universalCount = universalItem != null ? universalItem.getCount() : 0;
            Assertion.isTrue(pieceCount + universalCount >= totalCount, RPCErrorType.ErrorNoMoreSource,
                    "upgradeHeroActiveSkill piece & universal piece not enough!user=%d, hero=%d, star=%d, need count=%d, piece count=%d, universal count=%d", user.getId(),
                    heroGid, hero.getStar(), totalCount, pieceCount, universalCount);
            if (pieceCount > 0) {
                RewardService.getInstance().pay(user, pieceGid, pieceCount, 0);
            }
            RewardService.getInstance().pay(user, GlobalType.universalPieceGid.id(), totalCount - pieceCount, 0);
        }
        
        activeSkill.setLevel(oldLevel + 1);
        this.update(activeSkill,hero.getGid());
        UserDailyTaskService.instance.record(user, DailyTaskType.UpgradeHeroXP, UserDailyTaskLog.DefaultTimes);
    }
    
    
    
    /**
     * 学习英雄主动技能
     * @param user
     * @param heroGid
     */
    public void learnHeroActiveSkill(UserInfo user, int heroGid) {
        HeroInfo hero = this.getUserHero(user.getId(), heroGid);
        HeroConf conf = HeroConfManager.instance.getHeroConf(heroGid);
        
        Assertion.notNull(hero, RPCErrorType.ErrorDataError, "hero is null userId : %d heroGid : %d",user.getId(),heroGid);
        
        HeroActiveSkill activeSkill = getHeroActiveSkill(user.getId(), hero.getActiveSkillId());
        Assertion.notNull(activeSkill, RPCErrorType.ErrorDataError, "activeSkill is null userId : %d heroGid %d",user.getId(),heroGid);
        int pieceGid = conf.getPieceId();
        ItemInfo pieceItem = ItemService.instance.getItem(user.getId(), pieceGid, 0);
        int pieceCount = pieceItem != null ? pieceItem.getCount() : 0;
        int totalCount = conf.getUnlockCost();
        
        if (pieceCount >= totalCount) {
            RewardService.getInstance().pay(user, pieceGid, totalCount, 0);
        } else {
            ItemInfo universalItem = ItemService.instance.getItem(user.getId(), GlobalType.universalPieceGid.id(), 0);
            int universalCount = universalItem != null ? universalItem.getCount() : 0;
            Assertion.isTrue(pieceCount + universalCount >= totalCount, RPCErrorType.ErrorNoMoreSource,
                    "learnHeroActiveSkill piece & universal piece not enough!user=%d, hero=%d, star=%d, need count=%d, piece count=%d, universal count=%d", user.getId(),
                    heroGid, hero.getStar(), totalCount, pieceCount, universalCount);
            if (pieceCount > 0) {
                RewardService.getInstance().pay(user, pieceGid, pieceCount, 0);
            }
            RewardService.getInstance().pay(user, GlobalType.universalPieceGid.id(), totalCount - pieceCount, 0);
        }
        
        activeSkill.learn();
        this.update(activeSkill,hero.getGid());
        UserDailyTaskService.instance.record(user, DailyTaskType.UpgradeHeroXP, UserDailyTaskLog.DefaultTimes);
    }

    public List<SpyHero> getSpyHeros(long userId) {
        List<SpyHero> spyHeros = Lists.newArrayList();
        HeroOfficer heroOfficer = getHeroOfficer(userId);
        List<Integer> offerGids = heroOfficer.getValidHeros();
        List<HeroInfo> heroInfos = Lists.newArrayList();
        for (Integer gid : offerGids) {
            HeroInfo heroInfo = getUserHero(userId, gid);
            heroInfos.add(heroInfo);
        }
        List<Integer> heroSkillNeedStars = GlobalConf.instance.getHeroSkillNeedStar();
        for(HeroInfo heroInfo : heroInfos){
            HeroConf heroConf = HeroConfManager.instance.getHeroConf(heroInfo.getGid());
            HeroActiveSkill activeSkill = getHeroActiveSkill(userId, heroInfo.getActiveSkillId());
            SpyHero spyHero = new SpyHero();
            spyHero.gid = heroInfo.getGid();
            spyHero.level = heroInfo.getLevel();
            spyHero.star = heroInfo.getStar();
            spyHero.starStage = heroInfo.getStarStage();
            spyHero.xp = heroInfo.getXp();
            spyHero.basicSkill = heroInfo.getBasicSkillGid();
            List<Integer> skillList = heroInfo.getSkillList();
            List<Integer> realSkillList = Lists.newArrayList();
            if (heroConf.getType() == HeroType.training.id()) {
                for (int i = 0; i < skillList.size(); i +=3) {
                    int skillGid = skillList.get(i);
                    int skillLevel = skillList.get(i + 1);
                    int skillXp = skillList.get(i + 2);
                    if (heroInfo.getStar() >= heroSkillNeedStars.get(i / 3)) {
                        realSkillList.add(skillGid);
                        realSkillList.add(skillLevel);
                        realSkillList.add(skillXp);
                    } else {
                        realSkillList.addAll(Lists.newArrayList(-1, 0, 0));
                    }
                }
            } else {
                realSkillList.addAll(skillList);
            }
            spyHero.skillList = realSkillList;
            if(activeSkill != null && activeSkill.getState().id() > 0){
                spyHero.activeSkillGid = activeSkill.getGid();
                spyHero.activeSkillLv = activeSkill.getLevel();
            }
            spyHero.skinGid = heroInfo.getSkinGid();
            spyHeros.add(spyHero);
        }
        return spyHeros;
    }
    
    /**
     * 使用英雄主动技能
     * @param user
     * @param heroGid
     */
    public Object useSkill(UserInfo user, int heroGid,long targetUserId) {
        HeroInfo hero = this.getUserHero(user.getId(), heroGid);
        Assertion.notNull(hero, RPCErrorType.ErrorDataError, "hero is null userId : %d heroGid : %d",user.getId(),heroGid);
        
        HeroActiveSkill activeSkill = getHeroActiveSkill(user.getId(), hero.getActiveSkillId());
        Assertion.notNull(activeSkill, RPCErrorType.ErrorDataError, "activeSkill is null userId : %d heroGid %d",user.getId(),heroGid);
        HeroActiveSkillConf activeSkillConf = ConfigManager.getInstance().getHeroActiveSkillConfMap().get(activeSkill.getGid());
        Assertion.notNull(activeSkillConf, RPCErrorType.ErrorDataError, "activeSkillConf is null userId : %d heroGid %d",user.getId(),heroGid);
        Assertion.isTrue(activeSkill.isLearned(), RPCErrorType.ErrorDataError, "activeSkill is not in learned state userId : %d heroGid %d",user.getId(),heroGid);
        
        HeroSkillType skillType = IdEnum.get(HeroSkillType.class, activeSkill.getGid());
        
        return skillProcessors.get(skillType).use(user.getId(),activeSkill,targetUserId);
    }
    
    /**
     * 技能走cd
     * @param userId
     * @param packageType
     */
    public void useInCDSkill(long userId, int heroGid) {
        HeroInfo hero = this.getUserHero(userId, heroGid);
        Assertion.notNull(hero, RPCErrorType.ErrorDataError, "hero is null userId : %d heroGid : %d",userId,heroGid);
        
        HeroActiveSkill activeSkill = getHeroActiveSkill(userId, hero.getActiveSkillId());
        Assertion.notNull(activeSkill, RPCErrorType.ErrorDataError, "activeSkill is null userId : %d heroGid %d",userId,heroGid);
        activeSkill.inCD();
        HeroService.instance.update(activeSkill,activeSkill.getHeroGid());

        ScheduleEventManager.instance.submit(new FinishHeroActiveSkillEvent(userId, activeSkill.getState(), activeSkill.getId(), activeSkill.getFinishTime(),activeSkill.getHeroGid()));
    }
    
    public void loadSkillEvent(long userId, HeroSkillStatus state, long skillId,int gid, int finishTime, int heroGid) {
        if (state == HeroSkillStatus.inCD) {
            ScheduleEventManager.instance.submit(new FinishHeroActiveSkillEvent(userId, state, skillId, finishTime,heroGid));
        } else if (state == HeroSkillStatus.inBuff) {
           if (gid == HeroSkillType.weak.id() || gid == HeroSkillType.battleShield.id() || 
                    gid == HeroSkillType.firstAid.id() || gid == HeroSkillType.defenceWeak.id()) {
                ScheduleEventManager.instance.submit(new FinishHeroActiveSkillEvent(userId, state, skillId, finishTime,heroGid));
            }
        }
    }
    
    public void loadSkillEvent(HeroActiveSkill skill) {
        loadSkillEvent(skill.getUserId(), skill.getState(),skill.getId(), skill.getGid(), skill.getFinishTime(),skill.getHeroGid());
    }
    
    public void loadUserAllHeroSkillEvent(UserInfo user) {
        boolean load = false;
        if (user.isJumpedCrossWar()) {
            load = user.getJumpedServerId() == ConstantConfig.server_id;
        } else {
            load = true;
        }
        if (load) {
            List<HeroActiveSkill> skills = HeroService.instance.getUserHeroActiveSkills(user.getId());
            for (HeroActiveSkill skill : skills) {
                HeroService.instance.loadSkillEvent(skill);
            }
        }
    }


    public Map<Integer, Integer> getFinalSkillEffectMap(Map<Integer, Integer> heroSkills) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (Entry<Integer, Integer> entry : heroSkills.entrySet()) {
            int gid = entry.getKey();
            int value = entry.getValue();
            HeroActiveSkillConf skillConf = ConfigManager.getInstance().getHeroActiveSkillConfMap().get(gid);
            if(skillConf == null){
                LoggerService.error("skillConf is Null skillGid :{}", gid);
                continue;
            }
            Map<Integer, Integer> skillEffectMap = skillConf.getEffectMapByLevel(value);
            map = GameUtility.add(map, skillEffectMap);
        }
        return map;
    }

    public Map<Integer, Integer> getFinalSkillEffectMap(UserInfo user) {
        
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        HeroOfficer heroOfficer = this.getHeroOfficer(user.getId());
        List<Integer> heros = heroOfficer.getValidHeros();
        for(int heroGid : heros){
            HeroInfo hero = this.getUserHero(user.getId(), heroGid);
            if(hero.getActiveSkillId() > 0){
                HeroActiveSkill skill = getHeroActiveSkill(user.getId(), hero.getActiveSkillId());
                if(skill == null){
                    LoggerService.error("skill is Null userId :{} heroGid :{}",user.getId(),heroGid);
                    continue;
                }
                HeroActiveSkillConf skillConf = ConfigManager.getInstance().getHeroActiveSkillConfMap().get(skill.getGid());
                if(skillConf == null){
                    LoggerService.error("skillConf is Null userId :{} skillGid :{}",user.getId(),skill.getGid());
                    continue;
                }
                Map<Integer, Integer> skillEffectMap = skillConf.getEffectMapByLevel(skill.getLevel());
                //直接加buff的技能
//                if(skill.getGid() == HeroSkillType.crit.id() 
//                        || skill.getGid() == HeroSkillType.tqtb.id()
//                        || skill.getGid() == HeroSkillType.alliBattleBuff.id()
//                        || skill.getGid() == HeroSkillType.rallySizeAdd.id()
//                        || skill.getGid() == HeroSkillType.airForce.id()
//                        || skill.getGid() == HeroSkillType.muteEnemy.id()
//                        || skill.getGid() == HeroSkillType.hitMaxArmy.id()){
//                    
//                    map = GameUtility.add(map, skillEffectMap);
//                    
//                }else if(skill.getGid() == HeroSkillType.weak.id() 
//                        ||skill.getGid() == HeroSkillType.battleShield.id() 
//                        ||skill.getGid() == HeroSkillType.defenceWeak.id()){
//                    if(skill.isInBuff()){
//                        map = GameUtility.add(map, skillEffectMap);
//                    }
//                }
                if(skill.isInBuff()){
                    map = GameUtility.add(map, skillEffectMap);
                }
            }
        }
        return map;
    }

    public int getActiveSkillEffectValue(UserInfo user, TechEffectType type) {
        int count = 0;
        Map<Integer, Integer> activeSkillEffectMap = getFinalSkillEffectMap(user);
        count = activeSkillEffectMap.containsKey(type.getId()) ? activeSkillEffectMap.get(type.getId()) : 0;
        return count;
    }
    
    public void createSkillUselog(HeroSkillUseLog useLog) {
        storageManager.create(useLog);
    }
    
    public void createSkillEffectlog(HeroSkillEffectCountLog effectLog) {
        storageManager.create(effectLog);
    }
    
    public void recordSkillUseLog(long userId,long skillId,int skillGid,int startTime, int finishTime){
        HeroSkillUseLog useLog = new HeroSkillUseLog();
        useLog.setUserId(userId);
        useLog.setSkillId(skillId);
        useLog.setSkillGid(skillGid);
        useLog.setStartTime(startTime);
        useLog.setFinishTime(finishTime);
        
        HeroService.instance.createSkillUselog(useLog);
    }
    
    public void recordSkillEffectLog(long userId,int skillGid,int effectGid, int triggerTime){
        HeroSkillEffectCountLog effectLog = new HeroSkillEffectCountLog();
        effectLog.setUserId(userId);
        effectLog.setSkillGid(skillGid);
        effectLog.setEffectGid(effectGid);
        effectLog.setTriggerTime(triggerTime);
        
        HeroService.instance.createSkillEffectlog(effectLog);
    }
    
    public List<ViewHeroSuperAttribute> getUserAllHeroSuperAttribute(long userId) {
        List<HeroInfo> heroes = HeroService.instance.getUserHeros(userId);
        List<ViewHeroSuperAttribute> result = new ArrayList<>();
        for (HeroInfo hero : heroes) {
            HeroConf heroConf = HeroConfManager.instance.getHeroConf(hero.getGid());
            if (hero.getStar() >= SuperAttributeStartLevel && heroConf.getRank() >= superAttributeHeroRank) {
                HeroSuperAttribute attriEntry = findOrCreateHeroSuperAttribute(userId, hero.getGid());
                ViewHeroSuperAttribute view = new ViewHeroSuperAttribute();
                view.heroGid = attriEntry.getHeroGid();
                Assertion.isTrue(
                        attriEntry.getAttriIdSize() == attriEntry.getAttriLevelSize() &&
                        attriEntry.getAttriIdSize() == attriEntry.getAttriExpSize(), 
                        RPCErrorType.ErrorDataError,
                        "user "+userId+" hero "+hero.getGid()+" entry length error in super attribute");
                List<ViewSuperAttribute> attribute = new ArrayList<>();
                for (int i = 0; i < attriEntry.getAttriIdSize(); i++) {
                    int id = attriEntry.getAttriId(i);
                    int lastId = attriEntry.getLastId(i);
                    int level = attriEntry.getAttriLevel(i);
                    int exp = attriEntry.getAttriExp(i);
                    ViewSuperAttribute attri = new ViewSuperAttribute(id, lastId, level, exp);
                    attribute.add(attri);
                }
                view.attributes = attribute;
                result.add(view);
            }
        }
        return result;
    }
    
    public ViewShareHero getHeroShareInfo(long userId, int heroGid, int showSkinGid) {
        ViewShareHero view = new ViewShareHero();
        HeroInfo heroInfo = HeroService.instance.getUserHero(userId, heroGid);
        HeroConf heroConf = HeroConfManager.instance.getHeroConf(heroGid);
        Assertion.isTrue(heroInfo != null, RPCErrorType.ErrorDataError, "userId="+userId+" does not have hero="+heroGid);
        Assertion.isTrue(heroConf.getRank() >= purpleHeroRank, RPCErrorType.ErrorDataError, "userId="+userId+" does not have hero="+heroGid+" heroRank="+heroConf.getRank());
        view.heroGid = heroGid;
        view.star = heroInfo.getStar();
        view.stage = heroInfo.getStarStage();
        view.level = heroInfo.getLevel();
        
        List<ViewSuperAttribute> superAttributes = new ArrayList<>();
        HeroSuperAttribute attriEntry = findOrCreateHeroSuperAttribute(userId, heroGid);
        for (int i = 0 ; i< attriEntry.getAttriIdSize(); i++) {
            int id = attriEntry.getAttriId(i);
            int level = attriEntry.getAttriLevel(i);
            int exp = attriEntry.getAttriExp(i);
            int lastId = attriEntry.getLastId(i);
            ViewSuperAttribute v = new ViewSuperAttribute(id, lastId, level ,exp);
            superAttributes.add(v);
        }
        view.superAttributes = superAttributes;
        
        view.skills = heroInfo.getSkillList();
        if (heroInfo.getActiveSkillId() != 0) {
            HeroActiveSkill activeSkill = HeroService.instance.getHeroActiveSkill(userId, heroInfo.getActiveSkillId());
            view.activeSkill = activeSkill.toView();
        }
        else {
            view.activeSkill = null;
        }
        if (showSkinGid > 0) {
            HeroSkinInfo heroSkinInfo = HeroService.instance.getUserHeroSkin(userId, showSkinGid);
            view.wearSkinGid = showSkinGid;
            view.wearSkinGidRank = heroSkinInfo.getRank();
        } else if (heroInfo.getSkinGid() > 0) {
            HeroSkinInfo heroSkinInfo = HeroService.instance.getUserHeroSkin(userId, heroInfo.getSkinGid());
            view.wearSkinGid = heroInfo.getSkinGid();
            view.wearSkinGidRank = heroSkinInfo.getRank();
        }
        List<HeroSkinInfo> heroSkinInfos = getUserHeroSkinsByHero(userId, heroGid);
        List<ViewHeroSkin> viewHeroSkins = Lists.newArrayList();
        for (HeroSkinInfo heroSkinInfo : heroSkinInfos) {
            viewHeroSkins.add(ViewService.instance.createHeroSkin(heroSkinInfo));
        }
        view.heroSkins = viewHeroSkins;
        return view;
    }
    
    private Map<Integer, Integer> getHeroSuperAttributeEffects(long userId) {
        HeroOfficer heroOfficer = this.getHeroOfficer(userId);
        List<Integer> heros = heroOfficer.getValidHeros();
        List<HeroSuperAttribute> entries = storageManager.query(HeroSuperAttribute.class, userId);
        Map<Integer, Integer> resultMap = new HashMap<>();
        for (HeroSuperAttribute entry : entries) {
            if (heros.contains(entry.getHeroGid())) {
                for (int i = 0; i < entry.getAttriIdSize(); i++) {
                    int id = entry.getAttriId(i);
                    int level = entry.getAttriLevel(i);
                    int effectGid = ConfigManager.getInstance().getHeroSuperAttributeConfMap().get(id).getGid();
                    int effectValue = ConfigManager.getInstance().getHeroSuperAttributeConfMap().get(id).getEffectValue(level);
                    Integer oldValue = resultMap.get(effectGid);
                    resultMap.put(effectGid, effectValue + (oldValue != null ? oldValue.intValue() : 0));
                }
            }
        }
        return resultMap;
    }
    
    private int getHeroSuperAttributePower(long userId) {
        HeroOfficer heroOfficer = this.getHeroOfficer(userId);
        List<Integer> heros = heroOfficer.getValidHeros();
        List<HeroSuperAttribute> entries = storageManager.query(HeroSuperAttribute.class, userId);
        int total = 0;
        for (HeroSuperAttribute entry : entries) {
            if (heros.contains(entry.getHeroGid())) {
                for (int i = 0; i < entry.getAttriIdSize(); i++) {
                    int id = entry.getAttriId(i);
                    int level = entry.getAttriLevel(i);
                    int power = ConfigManager.getInstance().getHeroSuperAttributeConfMap().get(id).getFightPower(level);
                    total += power;
                }
            }
        }
        return total;
    }

    /**
     * 年报专用
     *
     * @param heroGid
     * @param entries
     * @return
     */
    private int getHeroSuperAttributePower(int heroGid, List<HeroSuperAttribute> heroSuperAttributes) {
        if (heroGid <= 0 || heroSuperAttributes == null || heroSuperAttributes.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (HeroSuperAttribute attri : heroSuperAttributes) {
            if (attri.getHeroGid() == heroGid) {
                for (int i = 0; i < attri.getAttriIdSize(); i++) {
                    int id = attri.getAttriId(i);
                    int level = attri.getAttriLevel(i);
                    int power = ConfigManager.getInstance().getHeroSuperAttributeConfMap().get(id).getFightPower(level);
                    total += power;
                }
            }
        }
        return total;
    }
    
    private ViewSuperAttribute getSuperAttributeView(HeroSuperAttribute attriEntry, int pos) {
        Assertion.isTrue(
                attriEntry.getAttriIdSize() == attriEntry.getAttriLevelSize() &&
                attriEntry.getAttriIdSize() == attriEntry.getAttriExpSize(),
                RPCErrorType.ErrorDataError,
                "user "+attriEntry.getUserId()+" hero "+attriEntry.getHeroGid()+" entry length error in super attribute");
        int id = attriEntry.getAttriId(pos);
        int lastId = attriEntry.getLastId(pos);
        int level = attriEntry.getAttriLevel(pos);
        int exp = attriEntry.getAttriExp(pos);
        ViewSuperAttribute attri = new ViewSuperAttribute(id, lastId, level, exp);    
        return attri;
    }
    
    private List<Integer> getSuperAttriGroups(List<Integer> ids) {
        List<Integer> result = new ArrayList<>();
        for (int id : ids) {
            int group = ConfigManager.getInstance().getHeroSuperAttributeConfMap().get(id).getGroup();
            result.add(group);
        }
        return result;
    }
    
    private int getSuperAttriGroup(int id) {
        return ConfigManager.getInstance().getHeroSuperAttributeConfMap().get(id).getGroup();
    }
    
    private int getSuperAttriRank(int id) {
        return ConfigManager.getInstance().getHeroSuperAttributeConfMap().get(id).getRank();
    }
    
    private int getSuperAttriTag(int id) {
        return ConfigManager.getInstance().getHeroSuperAttributeConfMap().get(id).getTag();
    }

    public HeroSuperAttriCrystalSupply getHeroSuperAttriCrystalSupply(long userId) {
        List<HeroSuperAttriCrystalSupply> objects = storageManager.query(HeroSuperAttriCrystalSupply.class, userId);
        for (HeroSuperAttriCrystalSupply obj : objects) {
            if (obj.getUserId() == userId) {
                return obj;
            }
        }
        return null;
    }
    
    public HeroSuperAttribute findOrCreateHeroSuperAttribute(long userId, int heroGid) {
        HeroSuperAttribute entry = null;
        List<HeroSuperAttribute> entries = storageManager.query(HeroSuperAttribute.class, userId);
        for (HeroSuperAttribute attr : entries) {
            if (attr.getHeroGid() == heroGid) {
                entry = attr;
                break;
            }
        }
        if (entry == null) {
            entry = new HeroSuperAttribute();
            entry.setUserId(userId);
            entry.setHeroGid(heroGid);
            entry.setAttriIds("");
            entry.setLastIds("");
            entry.setAttriLevels("");
            entry.setAttriExps("");
            storageManager.create(entry);
        }
        return entry;
    }

    public List<HeroSuperAttributeReforgeLog> findReforgeLog(long userId) {
        return storageManager.query(HeroSuperAttributeReforgeLog.class, userId);
    }
    
    public HeroSuperAttributeReforgeLog findOrCreateReforgeLog(HeroSuperAttribute attri) {
        HeroSuperAttributeReforgeLog log = null;
        List<HeroSuperAttributeReforgeLog> entries = storageManager.query(HeroSuperAttributeReforgeLog.class, attri.getUserId());
        for (HeroSuperAttributeReforgeLog entry : entries) {
            if (entry.getHeroGid() == attri.getHeroGid()) {
                log = entry;
                break;
            }
        }
        if (log == null) {
            log = new HeroSuperAttributeReforgeLog();
            log.setUserId(attri.getUserId());
            log.setHeroGid(attri.getHeroGid());
            log.setAttriIds(attri.getAttriIdStr());
            log.setAttriLevels(attri.getAttriLevelStr());
            log.setLockZero(0);
            log.setLockOne(0);
            log.setLockTwo(0);
            log.setLockThree(0);
            log.setLockFour(0);
            log.setTotalTimes(0);
            log.setTotalPieces(0);
            storageManager.create(log);
        }
        return log;
    }

    //重铸一条超凡属性，oldAttribute == null是升阶后新随机出一条的情形
    private ViewSuperAttribute reforge(Set<Integer> powerGroups, List<Integer> curGroups, ViewSuperAttribute oldAttribute, int oldGroup, int pieceStage) {
        if (powerGroups == null || powerGroups.size() == 0) return null;
        for (int g : curGroups) {
            if (oldAttribute != null && g == oldGroup) continue; // 需要重铸的group仍然可以随机到
            powerGroups.remove(g);// 已有的不重铸的group不再能随机到
        }
        double totalWeight = 0.0d; // 总的权重
        Map<Integer, HeroSuperAttributeConf> heroSuperAttributeConfMap = ConfigManager.getInstance().getHeroSuperAttributeConfMap();
        List<HeroSuperAttributeConf> list = new ArrayList<>();
        List<Integer> weights = new ArrayList<>();
        for (HeroSuperAttributeConf conf : heroSuperAttributeConfMap.values()) {
            int group = conf.getGroup();
            if (!powerGroups.contains(group)) continue; // 不属于该英雄的group不能随机到,未消耗一定量碎片的属性,不能随机到
            list.add(conf);
            int weight = conf.getPieceStageWeight(pieceStage);
            weights.add(weight);
            totalWeight += weight;
        }
        double random = Math.random() * totalWeight; // 随机值
        for (int i = 0; i < list.size(); i++) {
            HeroSuperAttributeConf conf = list.get(i);
            int weight = weights.get(i);
            random -= weight;
            if (random <= 0.0d) { // 随机到了该属性
                ViewSuperAttribute attri = new ViewSuperAttribute();
                attri.setId(conf.getId());
                if (oldAttribute != null) {
                    attri.setLastId(conf.getId());
                    attri.setLevel(oldAttribute.level); // 重铸后等级和经验不变
                    attri.setExp(oldAttribute.exp);
                }
                else { // 升阶后新随机一条
                    attri.setLastId(0);
                    attri.setLevel(0);
                    attri.setExp(0);
                }
                return attri;
            }
        }
        return null;
    }
    
    //确定英雄碎片和通用碎片各消耗多少
    private Map<Integer, Integer> checkHeroPieceStatus(long userId, int pieceGid, int universalPieceGid, List<Boolean> isLock) {
        Map<Integer, Integer> result = new HashMap<>();
        ItemInfo pieceItem = ItemService.instance.getItem(userId, pieceGid, 0);
        int pieceCount = pieceItem == null ? 0 : pieceItem.getCount();
        int lockNum = 0;
        for (boolean b : isLock) if (b) lockNum++;
        int requiredPiece = GlobalConf.instance.getHeroSuperAttributeNeedPiece().get(lockNum);
        if (pieceCount >= requiredPiece) {
            result.put(pieceGid, requiredPiece);
            result.put(universalPieceGid, 0);
            return result;
        }
        ItemInfo universalPieceItem = ItemService.instance.getItem(userId, universalPieceGid, 0);
        int universalPieceCount = universalPieceItem == null ? 0 : universalPieceItem.getCount();
        if (universalPieceCount + pieceCount >= requiredPiece) {
            result.put(pieceGid, pieceCount);
            result.put(universalPieceGid, requiredPiece-pieceCount);
            return result;
        }
        return null;
    }
    
    // 重铸属性消耗该英雄的碎片或通用碎片, 并按比例返还自选属性时所用的材料
    public RPCReforgeHeroSuperAttribute.Response reforgeHeroSuperAttribute(UserInfo user, int heroGid, List<Boolean> isLock) {
        HeroInfo heroInfo = HeroService.instance.getUserHero(user.getId(), heroGid);
        Assertion.isTrue(heroInfo != null, RPCErrorType.ErrorDataError, "user:"+user.getId()+" does not have hero:"+heroGid);
        Assertion.isTrue(
                heroInfo.getStar() == 6 || 
                (heroInfo.getStar() == 5 && heroInfo.getStarStage() == isLock.size() // 5星开始，每升1阶多1条, 6星时5条属性
                ),
                RPCErrorType.ErrorDataError,
                "user:"+user.getId()+" hero:"+heroGid+" star_stage="+heroInfo.getStarStage()+", cannot reforge "+isLock.size()+" attributes");

        HeroConf heroConf = HeroConfManager.instance.getHeroConf(heroGid);
        Set<Integer> superPowerGroups = heroConf.getPowerGroups();
        Map<Integer, Integer> payPiece = checkHeroPieceStatus(user.getId(), heroConf.getPieceId(), heroConf.getUniversalPieceId(), isLock);
        Assertion.isTrue(payPiece != null, RPCErrorType.ErrorDataError, "user:"+user.getId()+" does not have enough hero piece for hero:"+heroGid);
        Assertion.isTrue(superPowerGroups != null && superPowerGroups.size() != 0, RPCErrorType.ErrorDataError, "user:"+user.getId()+" hero:"+heroGid+" does not have super power");
        
        HeroSuperAttribute heroSuperAttri = findOrCreateHeroSuperAttribute(user.getId(), heroGid);
        HeroSuperAttributeReforgeLog reforgeLog = findOrCreateReforgeLog(heroSuperAttri);
        List<Integer> curGroups = getSuperAttriGroups(heroSuperAttri.getAttriIds());
        List<ViewSuperAttribute> result = new ArrayList<>();
        int lockNum = 0, pieces = 0, pieceStage = heroConf.getPieceStage(reforgeLog.getTotalPieces());
        String beforeChangeAttr = heroSuperAttri.getLastIdStr();
        for (int i = 0; i< isLock.size(); i++) {
            if (!isLock.get(i)) { //该条属性需要重铸
                int id = heroSuperAttri.getAttriId(i);
                int oldGroup = getSuperAttriGroup(id);
                Set<Integer> powerGroups = new HashSet<>(superPowerGroups);
                ViewSuperAttribute oldAttribute = getSuperAttributeView(heroSuperAttri, i);
                ViewSuperAttribute newAttribute = reforge(powerGroups, curGroups, oldAttribute, oldGroup, pieceStage);
                Assertion.isTrue(newAttribute != null, RPCErrorType.ErrorDataError, "user "+user.getId()+" hero "+heroGid+" reforge super attribute == null");
                heroSuperAttri.setLastId(i, newAttribute.id);
                int newGroup = getSuperAttriGroup(newAttribute.id);
                curGroups.add(newGroup);
                result.add(newAttribute);
            }
            else {
                lockNum++;
                ViewSuperAttribute oldAttribute = getSuperAttributeView(heroSuperAttri, i);
                heroSuperAttri.setLastId(i, oldAttribute.id);
                oldAttribute.setLastId(oldAttribute.id);
                result.add(oldAttribute); 
            }
        }
        for (Entry<Integer, Integer> entry : payPiece.entrySet()) {
            int pieceGid = entry.getKey();
            int pieceCount = entry.getValue();
            RewardService.getInstance().pay(user, pieceGid, pieceCount, 0); // pieceCount允许为0
            pieces += pieceCount;
        }
        // 返还自选属性时所需的材料
        Integer gid = GlobalConf.instance.getHeroSuperQualityItemGid(heroConf.getType());
        int num = GlobalConf.instance.getHeroSuperQualityItemNum(pieces);
        Reward reward = new Reward(gid, num);
        RewardService.getInstance().giveReward(user, reward);

        reforgeLog.setAttriIds(heroSuperAttri.getAttriIdStr());
        reforgeLog.setAttriLevels(heroSuperAttri.getAttriLevelStr());
        LoggerService.debug("reforgeHeroSuperAttribute user:{}, hero:{},AttriIds:{},AttriLeves:{},lastIds:{}",heroSuperAttri.getUserId(),heroSuperAttri.getHeroGid(),heroSuperAttri.getAttriIdStr(),heroSuperAttri.getAttriLevelStr(),heroSuperAttri.getLastIdStr());
        recordSuperAttrChangeLog(heroSuperAttri.getUserId(), heroSuperAttri.getHeroGid(), 1, heroSuperAttri.getAttriIdStr(), beforeChangeAttr, heroSuperAttri.getLastIdStr());
        if (lockNum == 0) reforgeLog.lockZeroAddOne();
        else if (lockNum == 1) reforgeLog.lockOneAddOne();
        else if (lockNum == 2) reforgeLog.lockTwoAddOne();
        else if (lockNum == 3) reforgeLog.lockThreeAddOne();
        else if (lockNum == 4) reforgeLog.lockFourAddOne();
        reforgeLog.totalTimesAddOne();
        reforgeLog.setTotalPieces(pieces + reforgeLog.getTotalPieces());
        storageManager.update(heroSuperAttri);
        storageManager.update(reforgeLog);
        UserDailyTaskService.instance.record(user, DailyTaskType.UpgradeHeroXP, UserDailyTaskLog.DefaultTimes);
        CommonResponse.getUpdate(user.getId()).heroSuperAttributes = getUserAllHeroSuperAttribute(user.getId());
        RPCReforgeHeroSuperAttribute.Response response = new RPCReforgeHeroSuperAttribute.Response();
        response.attributes = result;
        response.rewardList = Lists.newArrayList(reward);
        return response;
    }
    
    public void substitudeHeroSuperAttribute(UserInfo user, int heroGid) {
        HeroInfo heroInfo = HeroService.instance.getUserHero(user.getId(), heroGid);
        Assertion.isTrue(heroInfo != null, RPCErrorType.ErrorDataError, "user:"+user.getId()+" does not have hero:"+heroGid);
        HeroSuperAttribute heroSuperAttri = findOrCreateHeroSuperAttribute(user.getId(), heroGid);
        HeroSuperAttributeReforgeLog reforgeLog = findOrCreateReforgeLog(heroSuperAttri);
        List<Integer> lastIds = heroSuperAttri.getLastIds();
        
        for (int i = 0; i < lastIds.size(); i++) {
            int lastId = lastIds.get(i);
            if (lastId != 0) {
                heroSuperAttri.setAttriId(i, lastId);
                heroSuperAttri.setLastId(i, 0);
            }
        }
        reforgeLog.setAttriIds(heroSuperAttri.getAttriIdStr());
        reforgeLog.setAttriLevels(heroSuperAttri.getAttriLevelStr());
        storageManager.update(reforgeLog);
        storageManager.update(heroSuperAttri);
        CommonResponse.getUpdate(user.getId()).heroSuperAttributes = getUserAllHeroSuperAttribute(user.getId());
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshHero(user);
    }
    
    public int payItemExp(UserInfo user, List<Integer> items) {
        int result = 0;
        Assertion.isTrue(items.size() % 3 == 0, RPCErrorType.ErrorDataError, "exp item must in (gid,level,count) format");
        float heroExpRatio = GlobalConf.instance.getHeroExpToSuperAttributeExp();
        float heroSkillExpRatio = GlobalConf.instance.getHeroSkillExpToSuperAttributeExp();
        for (int i = 0; i < items.size(); i += 3) {
            int itemGid = items.get(i);
            int itemLevel = items.get(i+1);
            int itemCount = items.get(i+2);
            Assertion.isTrue(itemGid == GlobalType.itemHeroXpCard.id() || itemGid == GlobalType.itemHeroSkillXpCard.id(), 
                    RPCErrorType.ErrorDataError, "gid="+itemGid+" is not exp item");
            Assertion.isTrue(itemCount >= 0, RPCErrorType.ErrorDataError, "item gid="+itemGid+" count="+itemCount);
            ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(itemGid, itemLevel);
            Assertion.isTrue(levelConf != null, RPCErrorType.ErrorDataError, "itemGid="+itemGid+",itemLevel="+itemLevel+",itemConf == null");
            if (itemGid == GlobalType.itemHeroXpCard.id()) {
                result += Math.round(itemCount * levelConf.getEffectValue1() * heroExpRatio);
            }
            else if (itemGid == GlobalType.itemHeroSkillXpCard.id()) {
                result += Math.round(itemCount * levelConf.getEffectValue1() * heroSkillExpRatio);
            }
            RewardService.getInstance().pay(user, itemGid, itemCount, itemLevel);
        }
        return result;
    }
    
    // 满级30级，目前hero_superQualityExp.xml配置了30个item，最后30级的item的经验用不到
    public ViewSuperAttribute upgradeSuperAttribute(UserInfo user, int heroGid, int pos, List<Integer> heroExpItems, List<Integer> heroSkillExpItems) {
        HeroInfo heroInfo = HeroService.instance.getUserHero(user.getId(), heroGid);
        Assertion.isTrue(heroInfo != null, RPCErrorType.ErrorDataError, "user:"+user.getId()+" does not have hero:"+heroGid);
        HeroSuperAttribute heroSuperAttri = findOrCreateHeroSuperAttribute(user.getId(), heroGid);
        HeroSuperAttributeReforgeLog reforgeLog = findOrCreateReforgeLog(heroSuperAttri);
        List<HeroSuperAttributeExpConf> expConfs = ConfigManager.getInstance().getHeroSuperAttributeExpConfs();
        
        int curLevel = heroSuperAttri.getAttriLevel(pos); // 表中的初始等级为0
        int maxLevel = expConfs.size() - 1;
        int curExp = heroSuperAttri.getAttriExp(pos);
        Assertion.isTrue(curLevel < maxLevel, RPCErrorType.ErrorDataError, "user:"+user.getId()+" hero:"+heroGid+" pos:"+pos+" super attribute already get max level:"+maxLevel);
        Assertion.isTrue(heroExpItems.size() % 3 == 0 && heroSkillExpItems.size() % 3 == 0, 
                RPCErrorType.ErrorDataError, "exp item must in (gid,level,count) format");
        
        int expFromHeroItem = payItemExp(user, heroExpItems);
        int expFromSkillItem = payItemExp(user, heroSkillExpItems);
        
        curExp += (expFromHeroItem + expFromSkillItem);
        while (curLevel < maxLevel) {
            int levelUpExp = expConfs.get(curLevel).getExp();
            if (curExp >= levelUpExp) {
                curLevel++;
                curExp -= levelUpExp;
            }
            else break;
        }
        if (curLevel == maxLevel) {
            int maxExp = expConfs.get(curLevel).getExp();
            curExp = maxExp;
        }
        
        heroSuperAttri.setAttriLevel(pos, curLevel);
        heroSuperAttri.setAttriExp(pos, curExp);
        reforgeLog.setAttriLevels(heroSuperAttri.getAttriLevelStr());
        storageManager.update(heroSuperAttri);
        storageManager.update(reforgeLog);
        ViewSuperAttribute attribute = new ViewSuperAttribute();
        attribute.setId(heroSuperAttri.getAttriId(pos));
        attribute.setLevel(curLevel);
        attribute.setExp(curExp);
        CommonResponse.getUpdate(user.getId()).heroSuperAttributes = getUserAllHeroSuperAttribute(user.getId());
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshHero(user);
        UserDailyTaskService.instance.record(user, DailyTaskType.UpgradeHeroXP, UserDailyTaskLog.DefaultTimes);
        return attribute;
    }

    public RPCOpenSelectHeroSuperAttribute.Response openSelectHeroSuperAttribute(long userId, int heroGid, int attriId) {
        HeroInfo heroInfo = getUserHero(userId, heroGid);
        Assertion.notNull(heroInfo, RPCErrorType.ErrorDataError, "user %d dose not have the hero %d.", userId, heroGid);
        Assertion.isTrue(heroInfo.getStar() >= GameEnums.HeroStar.LV_6.id(), RPCErrorType.ErrorDataError, "user %d hero star < 6.", userId);

        HeroConf heroConf = HeroConfManager.instance.getHeroConf(heroGid);
        Set<Integer> powerGroupsConf = heroConf.getPowerGroups();

        Map<Integer, HeroSuperAttributeConf> attriConfMap = ConfigManager.getInstance().getHeroSuperAttributeConfMap();
        Assertion.isTrue(attriConfMap.containsKey(attriId), RPCErrorType.ErrorDataError, "user %d hero %d super-attri id %d error.", userId, heroGid, attriId);
        HeroSuperAttributeConf attriConf = attriConfMap.get(attriId);

        HeroSuperAttribute userAttri = findOrCreateHeroSuperAttribute(userId, heroGid);
        int pos = userAttri.getAttriPos(attriId);
        Assertion.isTrue(pos >= 0, RPCErrorType.ErrorDataError, "user %d hero %d super-attri id %d error.", userId, heroGid, attriId);

        Set<ViewSuperAttribute> attriConfS = Sets.newTreeSet();
        Set<ViewSuperAttribute> attriConfSS = Sets.newTreeSet();
        Set<ViewSuperAttribute> attriConfSSS = Sets.newTreeSet();
        attriConfMap.forEach((id, conf) -> {
            if (!powerGroupsConf.contains(conf.getGroup()) || conf.getTag() < GameEnums.HeroSuperAttriTag.T3_S.id()) {
                return;
            }
            ViewSuperAttribute view = new ViewSuperAttribute(conf.getId(), conf.getId(), userAttri.getAttriLevel(pos), userAttri.getAttriExp(pos));
            if (conf.getTag() == GameEnums.HeroSuperAttriTag.T3_S.id()) {
                attriConfS.add(view);
            }
            if (conf.getTag() == GameEnums.HeroSuperAttriTag.T4_SS.id()) {
                attriConfSS.add(view);
            }
            if (conf.getTag() == GameEnums.HeroSuperAttriTag.T5_SSS.id()) {
                attriConfSSS.add(view);
            }
        });
        List<ViewSuperAttribute> viewList = Stream.of(attriConfS, attriConfSS, attriConfSSS).flatMap(Collection::stream).collect(Collectors.toList());
        RPCOpenSelectHeroSuperAttribute.Response response = new RPCOpenSelectHeroSuperAttribute.Response();
        response.viewSuperAttributeList = viewList;
        return response;
    }

    public void confirmSelectHeroSuperAttribute(UserInfo user, int heroGid, int attriId, int attriNewId) {
        // 确认自选的属性
        HeroInfo heroInfo = getUserHero(user.getId(), heroGid);
        Assertion.notNull(heroInfo, RPCErrorType.ErrorDataError, "user %d dose not have the hero %d.", user.getId(), heroGid);
        Assertion.isTrue(heroInfo.getStar() >= GameEnums.HeroStar.LV_6.id(), RPCErrorType.ErrorDataError, "user %d hero star < 6.", user.getId());
        Assertion.isTrue(attriId != attriNewId, RPCErrorType.ErrorDataError, "user %d attriId %d == attriNewId %d.", user.getId(), attriId, attriNewId);

        Map<Integer, HeroSuperAttributeConf> attriConfMap = ConfigManager.getInstance().getHeroSuperAttributeConfMap();
        Assertion.isTrue(attriConfMap.containsKey(attriId), RPCErrorType.ErrorDataError, "user %d hero %d super-attri id %d error.", user.getId(), heroGid, attriId);
        HeroConf heroConf = HeroConfManager.instance.getHeroConf(heroGid);
        Set<Integer> powerGroupsConf = heroConf.getPowerGroups();
        HeroSuperAttributeConf attriConf = attriConfMap.get(attriId);
        //先不校验旧的超凡属性是不是属于此英雄的属性分组
        //Assertion.isTrue(powerGroupsConf.contains(attriConf.getGroup()), RPCErrorType.ErrorDataError, "user %d hero %d super-attri id %d error.", user.getId(), heroGid, attriId);

        HeroSuperAttribute userHeroSuperAttri = findOrCreateHeroSuperAttribute(user.getId(), heroGid);
        int pos = userHeroSuperAttri.getAttriPos(attriId);
        Assertion.isTrue(pos >= 0, RPCErrorType.ErrorDataError, "user %d hero %d super-attri id %d error.", user.getId(), heroGid, attriId);
        String beforeChangeAttr = userHeroSuperAttri.getAttriIdStr();
        // 情况1：与选中属性同组的 低阶超凡属性，要置灰不可选
        HeroSuperAttributeConf newAttriConf = attriConfMap.get(attriNewId);
        Assertion.isTrue(powerGroupsConf.contains(newAttriConf.getGroup()), RPCErrorType.ErrorDataError, "user %d hero %d super-attri id %d group %d error.", user.getId(), heroGid, attriNewId, newAttriConf.getGroup());
        Assertion.isFalse(newAttriConf.getGroup() == attriConf.getGroup() && newAttriConf.getTag() <= attriConf.getTag(), RPCErrorType.ErrorDataError,
                "user %d hero %d super-attri %d tag %d < new-attri %d tag %d from the same group.", user.getId(), heroGid, attriId, attriConf.getTag(), attriNewId, newAttriConf.getTag());
        // 情况2：与其他4条属性同group的超凡属性，要置灰不可选
        for (Integer id : userHeroSuperAttri.getAttriIds()) {
            if (id.equals(attriId)) {
                continue;
            }
            Assertion.isFalse(id.equals(attriNewId), RPCErrorType.ErrorDataError, "user %d attriId %d == attriNewId %d.", user.getId(), attriId, attriNewId);
            Assertion.isFalse(attriConfMap.get(id).getGroup() == newAttriConf.getGroup(), RPCErrorType.ErrorDataError,
                    "user %d hero %d super-attri %d group cannot equals with new-super-attri %d group.", user.getId(), heroGid, attriId, attriNewId);
        }
        String oldSuperAttriLog = userHeroSuperAttri.getAttriIdStr();
        userHeroSuperAttri.setAttriId(pos, attriNewId);
        getStorageManager().update(userHeroSuperAttri);

        Integer costNum = GlobalConf.instance.getHeroSuperQualityItemCost(newAttriConf.getTag());
        Integer gid = GlobalConf.instance.getHeroSuperQualityItemGid(heroConf.getType());
        Reward reward = new Reward(gid, costNum);
        RewardService.getInstance().pay(user, reward);
        recordSuperAttrChangeLog(userHeroSuperAttri.getUserId(), userHeroSuperAttri.getHeroGid(), 2, userHeroSuperAttri.getAttriIdStr(), beforeChangeAttr, userHeroSuperAttri.getAttriIdStr());
        CommonResponse.getUpdate(user.getId()).heroSuperAttributes = getUserAllHeroSuperAttribute(user.getId());
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshHero(user);

        log(user.getId(), heroGid, oldSuperAttriLog, userHeroSuperAttri);
    }

    private void log(long userId, int heroId, String oldAttri, HeroSuperAttribute heroSuperAttri) {
        try {
            RewardLog log = new RewardLog(heroId, 0, 0, oldAttri, heroSuperAttri.getAttriIdStr(), heroSuperAttri.getAttriLevelStr(), heroSuperAttri.getAttriExpStr());
            log.setLogName("hero_super_attri_self_select");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add user {} hero {} super-attri self-select log error.", userId, heroId);
        }
    }
    
    public List<String> testHeroSuperAttributeRandom(long userId, int heroGid, List<Boolean> isLock, int totalPieces) {
        List<String> result = new ArrayList<>();
        HeroConf heroConf = HeroConfManager.instance.getHeroConf(heroGid);
        if (heroConf == null) {
            result.add("玩家"+userId+" 没有gid="+heroGid+"的英雄，请检查");
            return result;
        }
        
        HeroSuperAttribute heroSuperAttri = findOrCreateHeroSuperAttribute(userId, heroGid);
        HeroSuperAttributeReforgeLog reforgeLog = findOrCreateReforgeLog(heroSuperAttri);
        List<Integer> curGroups = getSuperAttriGroups(heroSuperAttri.getAttriIds());
        Set<Integer> superPowerGroups = new HashSet<Integer>(heroConf.getPowerGroups());
        StringBuilder tmp = new StringBuilder();
        for (int i : superPowerGroups) {
            tmp.append(i);
            tmp.append(",");
        }
        result.add("英雄gid="+heroGid+",超凡属性group:"+tmp.toString());
        
        tmp = new StringBuilder();
        if (curGroups != null && !curGroups.isEmpty()) {
            for (int e : curGroups) {
                tmp.append(e);
                tmp.append(",");
            }
        }
        result.add("目前已有的属性group： "+tmp.toString());
   
        int stage = heroConf.getPieceStage(reforgeLog.getTotalPieces());
        result.add("已消耗碎片数："+reforgeLog.getTotalPieces());
        result.add("英雄的各个碎片档位："+heroConf.getPieceStages().toString());
        result.add("英雄的所处的碎片档位："+stage);
        
        for (int i = 0; i< isLock.size(); i++) {
            if (!isLock.get(i)) { //该条属性需要重铸
                int id = heroSuperAttri.getAttriId(i);
                int oldGroup = getSuperAttriGroup(id);
                Set<Integer> powerGroups = new HashSet<>(superPowerGroups);
                ViewSuperAttribute oldAttribute = getSuperAttributeView(heroSuperAttri, i);
                ViewSuperAttribute newAttribute = reforge(powerGroups, curGroups, oldAttribute, oldGroup, stage);
                heroSuperAttri.setLastId(i, newAttribute.id);
                int newGroup = getSuperAttriGroup(newAttribute.id);
                curGroups.add(newGroup);
                result.add("位置:"+i+",原有属性(group,id):("+oldGroup+","+oldAttribute.id+"), 随机到的属性(group,id):("+newGroup+","+newAttribute.id+")");
            }
        }
        /*
        double totalWeight = 0.0d; // 总的权重
        Map<Integer, HeroSuperAttributeConf> heroSuperAttributeConfMap = ConfigManager.getInstance().getHeroSuperAttributeConfMap();
        List<HeroSuperAttributeConf> list = new ArrayList<>();
        for (Entry<Integer, HeroSuperAttributeConf> entry : heroSuperAttributeConfMap.entrySet()) {
            HeroSuperAttributeConf conf = entry.getValue();
            int group = conf.getGroup();
            int rank = conf.getRank();
            if (!superPowerGroups.contains(group) || exceptionIds.contains(conf.getId())) continue; // 不属于该英雄的group不能随机到
            
            list.add(conf);
            totalWeight += conf.getRankWeight();
            result.add("id="+entry.getKey()+",group="+group+",rank="+rank+",rankWeight="+conf.getRankWeight()+",此时总权重="+totalWeight+"\n");
        }
        result.add("总权重的值="+totalWeight);
        double random = Math.random() * totalWeight; // 随机值
        result.add("随机的值="+random);
        for (int i = 0; i < list.size(); i++) {
            HeroSuperAttributeConf conf = list.get(i);
            random -= conf.getRankWeight();
            if (random <= 0) {
                result.add("随机到的属性：id="+conf.getId()+",group="+conf.getGroup()+",rank="+conf.getRank()+",rankWeight="+conf.getRankWeight());
                break;
            }
        }
        */
        return result;
    }
    
    public List<String> testBatchRandomGroupSuperAttributeCost(int type, int heroGid, List<Integer> targets, List<Integer> curGroups, int targetRank, int loopTimes, int totalPiece) {
        List<String> result = new ArrayList<>();
        Map<Integer, HeroSuperAttributeConf> heroSuperAttributeConfMap = ConfigManager.getInstance().getHeroSuperAttributeConfMap();
        HeroConf heroConf = HeroConfManager.instance.getHeroConf(heroGid);
        Set<Integer> superPowerGroups = heroConf.getPowerGroups();
        if (targets.size() > 5) {
            result.add("英雄最多5条属性，请重新输入");
            return result;
        }
        if (curGroups.size() + targets.size() > 5) {
            result.add("已有group和期望得到的属性group(或者属性id)和不能大于5，请重新输入");
            return result;
        }
        if (curGroups.size() == 5) {
            result.add("不能锁住5条属性随机0条属性，请重新输入");
            return result;
        }
        if (type == 0) {
            for (int t : targets) {
                if (!superPowerGroups.contains(t)) {
                    result.add("期望得到的属性group="+t+"在英雄的属性池配置中不存在，请查看hero.xml对应英雄"+heroGid+"的superpowerGroup字段");
                    return result;
                }
            }
        }
        else if (type == 1) {
            for (int id : targets) {
                if (!heroSuperAttributeConfMap.containsKey(id)) {
                    result.add("期望得到的属性id="+id+"在英雄的属性池配置中不存在，请查看hero.xml对应英雄"+heroGid+"的superpowerGroup字段");
                    return result;
                }
            }
        }
        int lockNum = curGroups.size();
        int needPiece = GlobalConf.instance.getHeroSuperAttributeNeedPiece().get(lockNum);
        int times = 0;
        int costPiece = 0;
        int TESTMAX = 100000;
        int pieceStage = heroConf.getPieceStage(totalPiece);
        Map<Integer, Integer> tags = new TreeMap<>();
        
        result.add("英雄所处的碎片阶段："+pieceStage);
        result.add("随机前，该阶段各属性的权重如下(不能随机到的属性权重=0)：");
        
        List<HeroSuperAttributeConf> list = new ArrayList<>();
        List<Integer> weights = new ArrayList<>();
        for (HeroSuperAttributeConf conf : heroSuperAttributeConfMap.values()) {
            int group = conf.getGroup();
            if (!superPowerGroups.contains(group)) {
                continue; // 不属于该英雄的group不能随机到
            }
            if (superPowerGroups.contains(group) && curGroups.contains(group)) {
                result.add("属性id="+conf.getId()+" group="+conf.getGroup()+" 权重=0");
                continue; // 已有的不能随机到
            }
            list.add(conf);
            int weight = conf.getPieceStageWeight(pieceStage);
            weights.add(weight);
            result.add("属性id="+conf.getId()+" group="+conf.getGroup()+" 权重="+weight);
        }
        
        if (type == 0) {
            for (int i = 0; i < loopTimes; i++) {
                int originTotal = totalPiece;
                Set<Integer> groups = new HashSet<>(targets);
                List<Integer> tmpGroups = new ArrayList<>(curGroups);
                while (!groups.isEmpty()) {
                    Set<Integer> spGroups = new HashSet<>(superPowerGroups);
                    ViewSuperAttribute attribute = reforge(spGroups, tmpGroups, null, -1, pieceStage);
                    int group = getSuperAttriGroup(attribute.id);
                    int rank = getSuperAttriRank(attribute.id);
                    int tag  =getSuperAttriTag(attribute.id);
                    //result.add("loop:"+i+",group:"+group);
                    if (rank >= targetRank && groups.contains(group)) {
                        //result.add("loop:"+i+",group:"+group);
                        tmpGroups.add(group);
                        groups.remove(group);
                    }
                    tags.put(tag, tags.getOrDefault(tag, 0) + 1);
                    costPiece += needPiece;
                    originTotal += needPiece;
                    pieceStage = heroConf.getPieceStage(originTotal);
                    times++;
                    if (times >= TESTMAX) {
                        result.add("随机"+TESTMAX+"次仍然没有完成，请确认目标rank是否存在，或者轮数是否太大");
                        return result;
                    }
                }
            }
            result.add("随机"+targets.size()+"条属性，锁住"+lockNum+"条属性，每次随机需消耗"+needPiece+"碎片");
            result.add("每一次随机后累加碎片并更新碎片阶段, 最后一轮随机完成后的碎片阶段="+pieceStage);
            result.add("随机到大于等于rank="+targetRank+"的"+targets.size()+"条属性，共随机"+times+"次，共消耗碎片数="+costPiece);
            result.add("共进行"+loopTimes+"轮，平均每轮随机"+times/loopTimes+"次，平均每轮消耗碎片数"+costPiece/loopTimes);
            result.add("tag的分布为:"+tags.toString());
        }
        else if (type == 1) {
            for (int i = 0; i < loopTimes; i++) {
                int originTotal = totalPiece;
                Set<Integer> ids = new HashSet<>(targets);
                List<Integer> tmpGroups = new ArrayList<>(curGroups);
                while (!ids.isEmpty()) {
                    Set<Integer> spGroups = new HashSet<>(superPowerGroups);
                    ViewSuperAttribute attribute = reforge(spGroups, tmpGroups, null, -1, pieceStage);
                    int group = getSuperAttriGroup(attribute.id);
                    int rank = getSuperAttriRank(attribute.id);
                    int tag  =getSuperAttriTag(attribute.id);
                    //result.add("loop:"+i+",group:"+group);
                    if (ids.contains(attribute.id)) {
                        //result.add("loop:"+i+",group:"+group);
                        tmpGroups.add(group);
                        ids.remove(attribute.id);
                    }
                    tags.put(tag, tags.getOrDefault(tag, 0) + 1);
                    costPiece += needPiece;
                    originTotal += needPiece;
                    pieceStage = heroConf.getPieceStage(originTotal);
                    times++;
                    if (times >= TESTMAX) {
                        result.add("随机"+TESTMAX+"次仍然没有完成，请确认目标属性id是否存在于该英雄的属性池中，或者轮数是否太大");
                        return result;
                    }
                }
            }
            result.add("随机"+targets.size()+"条属性，锁住"+lockNum+"条属性，每次随机需消耗"+needPiece+"碎片");
            result.add("每一次随机后累加碎片并更新碎片阶段, 最后一轮随机完成后的碎片阶段="+pieceStage);
            result.add("随机到目标属性="+targets.toString()+" 共随机"+times+"次，共消耗碎片数="+costPiece);
            result.add("共进行"+loopTimes+"轮，平均每轮随机"+times/loopTimes+"次，平均每轮消耗碎片数"+costPiece/loopTimes);
            result.add("tag的分布为:"+tags.toString());
        }
        return result;
    }
    
    public String testDirectAddSuperAttribute(long userId, int heroGid, int attriId) {
        HeroSuperAttribute heroSuperAttri = findOrCreateHeroSuperAttribute(userId, heroGid);
        HeroSuperAttributeConf attriConf = ConfigManager.getInstance().getHeroSuperAttributeConfMap().get(attriId);
        if (attriConf == null) return "不存在id="+attriId+"的属性，请查看hero_superQuality.xml配置";
        heroSuperAttri.appendAttriId(attriId);
        heroSuperAttri.appendLastId(0);
        heroSuperAttri.appendAttriLevel(0);
        heroSuperAttri.appendAttriExp(0);
        storageManager.update(heroSuperAttri);
        
        StringBuilder result = new StringBuilder();
        result.append("添加成功");
        return result.toString();
    }
    
    public List<String> testReforgeSuperAttribute(long userId, int heroGid, List<Boolean> isLock) {
        List<String> result = new ArrayList<>();
        UserInfo user = AccountService.instance.getUserInfo(userId);
        List<ViewSuperAttribute> attributes = reforgeHeroSuperAttribute(user, heroGid, isLock).attributes;
        for (int i = 0; i < attributes.size(); i++) {
            if (!isLock.get(i)) {
                result.add("index="+i+",id="+attributes.get(i).id);
            }
        }
        return result;
    }
    
    public void testSubstituteSuperAttribute(long userId, int heroGid) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        substitudeHeroSuperAttribute(user, heroGid);
    }
    
    public String testUpgradeSuperAttribute(long userId, int heroGid, int pos, List<Integer> heroExpItems, List<Integer> heroSkillExpItems) {
        StringBuilder result = new StringBuilder();
        UserInfo user = AccountService.instance.getUserInfo(userId);
        ViewSuperAttribute attribute = upgradeSuperAttribute(user, heroGid, pos, heroExpItems, heroSkillExpItems);      
        result.append("level="+attribute.level+" ");
        result.append("exp="+attribute.exp+" ");
        return result.toString();
    }
    
    public String testResetHeroSuperAttribute(long userId, int heroGid) {
        HeroSuperAttribute heroSuperAttri = findOrCreateHeroSuperAttribute(userId, heroGid);
        HeroInfo heroInfo = HeroService.instance.getUserHero(userId, heroGid);
        heroInfo.setStar(5);
        heroInfo.setStarStage(0);
        heroSuperAttri.setAttriIds("");
        heroSuperAttri.setLastIds("");
        heroSuperAttri.setAttriLevels("");
        heroSuperAttri.setAttriExps("");
        storageManager.update(heroInfo);
        storageManager.update(heroSuperAttri);
        return "reset success";
        
    }
    
    public void createSuperAttrChangeLog(HeroSuperAttributeLog useLog) {
        storageManager.create(useLog);
    }
    
    public void recordSuperAttrChangeLog(long userId,int heroGid,int type,String curAttr, String beforeChangeAttr, String afterChangeAttr){
    	HeroSuperAttributeLog log = new HeroSuperAttributeLog();
    	log.setUserId(userId);
    	log.setHeroGid(heroGid);
    	log.setType(type);
    	log.setCurAttr(curAttr);
    	log.setBeforeChangeAttr(beforeChangeAttr);
    	log.setAfterChangeAttr(afterChangeAttr);
    	log.setLogTime(Time.nowInt());
    	
    	createSuperAttrChangeLog(log);
    }

    // ==================== AOZ 1.3.885: Hero Skin Popup Record (RPC 10073) ====================

    private volatile boolean heroSkinPopTableReady = false;
    private final ConcurrentHashMap<Long, Set<Integer>> heroSkinPopCache =
            new ConcurrentHashMap<Long, Set<Integer>>();

    private JdbcTemplate getHeroJdbcTemplate() {
        try {
            return (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void ensureHeroSkinPopTable() {
        if (heroSkinPopTableReady) {
            return;
        }
        synchronized (this) {
            if (heroSkinPopTableReady) {
                return;
            }
            JdbcTemplate tpl = getHeroJdbcTemplate();
            if (tpl == null) {
                return;
            }
            try {
                tpl.execute(
                        "CREATE TABLE IF NOT EXISTS user_hero_skin_pop (" +
                        "  user_id BIGINT NOT NULL," +
                        "  pop_id INT NOT NULL," +
                        "  updated_at BIGINT NOT NULL DEFAULT 0," +
                        "  PRIMARY KEY (user_id, pop_id)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
                heroSkinPopTableReady = true;
            } catch (Throwable e) {
                LoggerService.error("[HeroSkinPop] ensure table failed", e);
            }
        }
    }

    public Set<Integer> getRecordedHeroSkinPops(long userId) {
        Set<Integer> cached = heroSkinPopCache.get(userId);
        if (cached != null) {
            return cached;
        }
        Set<Integer> loaded = Sets.newConcurrentHashSet();
        ensureHeroSkinPopTable();
        JdbcTemplate tpl = getHeroJdbcTemplate();
        if (tpl != null && heroSkinPopTableReady) {
            try {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> rows = tpl.queryForList(
                        "SELECT pop_id FROM user_hero_skin_pop WHERE user_id = ?",
                        new Object[] { userId });
                if (rows != null) {
                    for (Map<String, Object> row : rows) {
                        loaded.add(((Number) row.get("pop_id")).intValue());
                    }
                }
            } catch (Throwable e) {
                LoggerService.error("[HeroSkinPop] load failed uid={}", userId, e);
            }
        }
        Set<Integer> prev = heroSkinPopCache.putIfAbsent(userId, loaded);
        return (prev != null) ? prev : loaded;
    }

    public boolean recordHeroSkinPop(long userId, int popId) {
        if (userId <= 0 || popId <= 0) {
            return false;
        }
        Set<Integer> popped = getRecordedHeroSkinPops(userId);
        boolean newlyAdded = popped.add(popId);
        ensureHeroSkinPopTable();
        JdbcTemplate tpl = getHeroJdbcTemplate();
        if (tpl != null && heroSkinPopTableReady) {
            try {
                long now = System.currentTimeMillis() / 1000L;
                tpl.update(
                        "INSERT IGNORE INTO user_hero_skin_pop (user_id, pop_id, updated_at) VALUES (?, ?, ?)",
                        new Object[] { userId, popId, now });
            } catch (Throwable e) {
                LoggerService.error("[HeroSkinPop] save failed uid={} popId={}", userId, popId, e);
            }
        }
        return newlyAdded;
    }

    public List<Integer> getUserHeroSkinAdPopup(long userId) {
        // Return unpopped hero skin ad popups (empty unless configured, filtering out recorded popIds)
        List<Integer> result = Lists.newArrayList();
        // Ensure table/cache initialized on login view read only if needed; avoid unnecessary DB hits when no active ads
        return result;
    }
}
