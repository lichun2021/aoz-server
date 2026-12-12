package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.AchieveRank;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.UserTaskProcessType;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.UserAchieve;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserTask;
import com.camelgames.doomsdayserver.bean.mail.AchieveMail;
import com.camelgames.doomsdayserver.configs.AchieveConf;
import com.camelgames.doomsdayserver.configs.AchieveIconConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.UserTaskConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAchieve;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAchieveIcon;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewIconBox;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.ShowUserAchieveEvent;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class UserAchieveService {

    public static UserAchieveService instance;

    private GameStorageManager storageManager;

    public UserAchieveService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserAchieve ach) {
        this.storageManager.create(ach);
    }

    public void update(UserAchieve ach) {
        this.storageManager.update(ach);
    }

    public void delete(UserAchieve ach) {
        this.storageManager.delete(ach);
    }

    public List<UserAchieve> findAchieves(long userId) {
        return this.storageManager.query(UserAchieve.class, userId);
    }

    public UserAchieve findAchieve(long userId, AchieveCate cate) {
        List<UserAchieve> list = this.findAchieves(userId);
        for (UserAchieve l : list) {
            if (l.getCate() == cate) {
                return l;
            }
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        initAch(user.getId());
        changeAch(user.getId(), 30);

        recordAch(user.getId(), AchieveCate.AccLogin, null, null, null);
    }

    /**
     * 不同类型的成就初始化取数据的地方不同,特复杂
     */
    private void initAch(long userId) {
        Map<Integer, AchieveConf> map = ConfigManager.getInstance().getAchieveConfMap();
        for (AchieveConf conf : map.values()) {
            UserAchieve ach = this.findAchieve(userId, conf.cate());
            if (ach == null) {
                Map<AchieveRank, Long> currentValueMap = Maps.newHashMap();
                long target = 0;
                switch (conf.cate()) {
                case UpgradeCity: {
                    target = CityService.instance.getCityLevel(userId) + 1;
                }
                    break;
                case UpgradeVip: {
                    target = UserVipService.instance.getVipLevel(userId) + 1;
                }
                    break;
                case FarmRes: {
                    target = 0;
                    List<UserTask> tasks = UserTaskService.instance.findByOwnerId(UserTask.class, userId);
                    for (UserTask task : tasks) {
                        if (UserTaskProcessType.FarmFood == UserTaskConfManager.instance.getUserTaskProcessType(task.getLine())) {
                            target += GlobalConf.instance.getResChangeRateMap().get(GlobalType.food.id()) * (long) task.getTarget();
                        } else if (UserTaskProcessType.FarmOil == UserTaskConfManager.instance.getUserTaskProcessType(task.getLine())) {
                            target += GlobalConf.instance.getResChangeRateMap().get(GlobalType.oil.id()) * (long) task.getTarget();
                        } else if (UserTaskProcessType.FarmIron == UserTaskConfManager.instance.getUserTaskProcessType(task.getLine())) {
                            target += GlobalConf.instance.getResChangeRateMap().get(GlobalType.iron.id()) * (long) task.getTarget();
                        } else if (UserTaskProcessType.FarmRareEarth == UserTaskConfManager.instance.getUserTaskProcessType(task.getLine())) {
                            target += GlobalConf.instance.getResChangeRateMap().get(GlobalType.rareEarth.id()) * (long) task.getTarget();
                        }
                    }
                }
                    break;
                case KillSoldier: {
                    UserBattleStatistic ubs = UserStatisticService.instance.getBattleStatByUid(userId);
                    target = ubs == null ? 0 : ubs.getKillCount();
                }
                    break;
                case AccLogin: {
                    UserInfo user = AccountService.instance.getUserInfo(userId);
                    target = (Time.nowLong() - user.getCreateTime() * Time.Second) / Time.Day;
                }
                    break;
                case ResearchAcademy: {
                    target = AcademyTechService.instance.getAcademyTotalLevel(userId);
                }
                    break;
                case AttackCityWin: {
                    List<UserTask> tasks = UserTaskService.instance.findByOwnerId(UserTask.class, userId);
                    for (UserTask task : tasks) {
                        if (UserTaskProcessType.AttackCityWin == UserTaskConfManager.instance.getUserTaskProcessType(task.getLine())) {
                            target += task.getTarget();
                        }
                    }
                }
                    break;
                case KillMonster: {
                    target = 0;
                    List<UserTask> tasks = UserTaskService.instance.findByOwnerId(UserTask.class, userId);
                    for (UserTask task : tasks) {
                        if (UserTaskProcessType.AttackNpcWin == UserTaskConfManager.instance.getUserTaskProcessType(task.getLine())) {
                            target += task.getTarget();
                        }
                    }
                }
                    break;
                case RecruitSoldier: {
                    target = 0;
                    List<UserTask> tasks = UserTaskService.instance.findByOwnerId(UserTask.class, userId);
                    for (UserTask task : tasks) {
                        if (UserTaskProcessType.TotalRecruitInfantry == UserTaskConfManager.instance.getUserTaskProcessType(task.getLine())) {
                            target += task.getTarget();
                        } else if (UserTaskProcessType.TotalRecruitCavalry == UserTaskConfManager.instance.getUserTaskProcessType(task.getLine())) {
                            target += task.getTarget();
                        } else if (UserTaskProcessType.TotalRecruitArcher == UserTaskConfManager.instance.getUserTaskProcessType(task.getLine())) {
                            target += task.getTarget();
                        }
                    }
                }
                    break;
                case RobRes: {

                }
                    break;
//                case RallyKillSoldier: {
//
//                }
//                    break;
                    
                case HaveHeroCount:{
                    List<HeroInfo> heroList = HeroService.instance.getUserHeros(userId);
                    target = heroList.size();
                }
                    break;
                case Have5StarHeroCount:{
                    target = 0;
                    List<HeroInfo> heroList = HeroService.instance.getUserHeros(userId);
                    for (HeroInfo heroInfo : heroList) {
                        if(heroInfo.getStar() >= 5){
                            target ++;
                        }
                    }
                }
                    break;
//                case SynthEquip: { // 装备特殊
//                    for (AchieveRank rank : AchieveRank.values()) {
//                        currentValueMap.put(rank, 0l);
//                    }
//                    List<EquipInfo> equips = EquipService.instance.findByOwnerId(userId);
//                    for (EquipInfo equip : equips) {
//                        for (AchieveRank rank : AchieveRank.values()) {
//                            if (equip.getLevel() >= rank.id() - 1) {
//                                currentValueMap.put(rank, currentValueMap.get(rank) + equip.getCount());
//                            }
//                        }
//                    }
//                }
//                    break;
                default:
                    break;
                }
                if (currentValueMap.size() == 0) {
                    for (AchieveRank rank : AchieveRank.values()) {
                        currentValueMap.put(rank, target);
                    }
                }

                ach = new UserAchieve();
                ach.setUserId(userId);
                ach.setCate(conf.cate());
                for (AchieveRank rank : AchieveRank.values()) {
                    ach.setCurrent(rank, currentValueMap.get(rank));
                }
                Map<AchieveRank, Long> targetValueMap = Maps.newHashMap();
                switch (ach.getCate()) {
//                case SynthEquip:
//                    for (AchieveRank rank : AchieveRank.values()) {
//                        targetValueMap.put(rank, (long) conf.getParam1());
//                    }
//                    break;
                default:
                    for (AchieveRank rank : AchieveRank.values()) {
                        targetValueMap.put(rank, conf.getTarget(rank));
                    }
                    break;
                }
                for (AchieveRank rank : AchieveRank.values()) {
                    ach.setTarget(rank, targetValueMap.get(rank));
                }
                if (conf.getTag() == 1) {
                    for (AchieveRank rank : AchieveRank.values()) {
                        ach.setTargetCount(rank, conf.getTargetCount(rank));
                    }
                }
                this.create(ach);
            }
        }
    }

    private void changeAch(long userId, int delay) {
        List<UserAchieve> achs = this.findAchieves(userId);
        for (UserAchieve ach : achs) {
            AchieveConf conf = ConfigManager.getInstance().getAchieveConf(ach.getCate().id());
            Map<AchieveRank, AchieveRank> curNext = Maps.newLinkedHashMap();
            curNext.put(AchieveRank.One, AchieveRank.Two);
            curNext.put(AchieveRank.Two, AchieveRank.Three);
            curNext.put(AchieveRank.Three, AchieveRank.Four);
            curNext.put(AchieveRank.Four, AchieveRank.Five);
            for (Entry<AchieveRank, AchieveRank> ent : curNext.entrySet()) {
                AchieveRank cur = ent.getKey();
                AchieveRank next = ent.getValue();
                if (cur != ach.getRank())
                    continue;
                if (conf.getTag() == 1) {
                    if (ach.getCurrentCount(ach.getRank()) >= ach.getTargetCount(ach.getRank())) {
                        ach.setRank(next);
                    }
                } else if (conf.getTag() == 0) {
                    if (ach.getCurrent(ach.getRank()) >= ach.getTarget(ach.getRank())) {
                        ach.setRank(next);
                    }
                }
            }
            int oldStarCount = ach.getStarCount();
            if (!ach.isReward1() && AchieveRank.One.id() < ach.getRank().id()) {
                this.sendMail(ach, AchieveRank.One);
                ach.setReward(AchieveRank.One);
            }
            if (!ach.isReward2() && AchieveRank.Two.id() < ach.getRank().id()) {
                this.sendMail(ach, AchieveRank.Two);
                ach.setReward(AchieveRank.Two);
            }
            if (!ach.isReward3() && AchieveRank.Three.id() < ach.getRank().id()) {
                this.sendMail(ach, AchieveRank.Three);
                ach.setReward(AchieveRank.Three);
            }
            if (!ach.isReward4() && AchieveRank.Four.id() < ach.getRank().id()) {
                this.sendMail(ach, AchieveRank.Four);
                ach.setReward(AchieveRank.Four);
            }
            if (ach.getRank() == AchieveRank.Five) {
                if (conf.getTag() == 1) {
                    if (!ach.isReward5() && ach.getCurrentCount(AchieveRank.Five) >= ach.getTargetCount(AchieveRank.Five)) {
                        this.sendMail(ach, ach.getRank());
                        ach.setReward(AchieveRank.Five);
                    }
                } else if (conf.getTag() == 0) {
                    if (!ach.isReward5() && ach.getCurrent(AchieveRank.Five) >= ach.getTarget(AchieveRank.Five)) {
                        this.sendMail(ach, ach.getRank());
                        ach.setReward(AchieveRank.Five);
                    }
                }
            }
            int newStarCount = ach.getStarCount();
            if (oldStarCount < newStarCount) {
                AchieveIconConf iconConf = ConfigManager.getInstance().getAchieveIconConfMap().get(ach.getCate().id());
                if (iconConf != null && oldStarCount < iconConf.getStar() && iconConf.getStar() <= newStarCount) {
                    UserIconService.instance.addIconBoxTip(userId, ach.getCate().id());
                }
            }
            this.update(ach);
        }
        ScheduleEventManager.instance.submit(new ShowUserAchieveEvent(userId, Time.Second * delay));
    }

    public void recordAch(long userId, AchieveCate cate, Integer value1, Integer value2, Map<Integer, Integer> map) {
        int delay = 0;
        List<Integer> res = Lists.newArrayList(GlobalType.food.id(), GlobalType.oil.id(), GlobalType.iron.id(), GlobalType.rareEarth.id());
        UserAchieve ach = this.findAchieve(userId, cate);
        if (ach == null)
            return;

        if (cate == AchieveCate.UpgradeCity) {
            long cur = CityService.instance.getCityLevel(userId) + 1;
            for (AchieveRank rank : AchieveRank.values()) {
                ach.setCurrent(rank, cur);
            }
        } else if (cate == AchieveCate.UpgradeVip) {
            int cur = UserVipService.instance.getVipLevel(userId) + 1;
            for (AchieveRank rank : AchieveRank.values()) {
                ach.setCurrent(rank, cur);
            }
        } else if (cate == AchieveCate.FarmRes || cate == AchieveCate.RobRes) {
            long add = 0;
            if (value1 != null && value2 != null && res.contains(value1)) {
                add += GlobalConf.instance.getResChangeRateMap().get(value1) * value2;
            }
            if (map != null) {
                for (int gid : map.keySet()) {
                    if (res.contains(gid)) {
                        add += GlobalConf.instance.getResChangeRateMap().get(gid) * map.get(gid);
                    }
                }
            }
            if (add > 0) {
                for (AchieveRank rank : AchieveRank.values()) {
                    ach.addCurrent(rank, add);
                }
            }
        } 
//        else if (cate == AchieveCate.SynthEquip) {
//            for (AchieveRank rank : AchieveRank.values()) {
//                if (rank.id() - 1 <= value1) {
//                    ach.addCurrent(rank, value2);
//                }
//            }
//        } 
        else if (cate == AchieveCate.KillSoldier) {
            long add = 0;
            for (Entry<Integer,Integer> entry : map.entrySet()) {
                add += entry.getValue();
            }
            for (AchieveRank rank : AchieveRank.values()) {
                ach.addCurrent(rank, add);
            }
        } else if (cate == AchieveCate.RecruitSoldier) {
            long add = WarriorConfManager.getInstance().getWarriorPopulation(map);
            for (AchieveRank rank : AchieveRank.values()) {
                ach.addCurrent(rank, add);
            }
        } else if (cate == AchieveCate.AccLogin) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            long cur = (Time.nowLong() - user.getCreateTime() * Time.Second) / Time.Day;
            for (AchieveRank rank : AchieveRank.values()) {
                ach.setCurrent(rank, cur);
            }
            delay = 30;
        } else if (cate == AchieveCate.ResearchAcademy) {
            long cur = AcademyTechService.instance.getAcademyTotalLevel(userId);
            for (AchieveRank rank : AchieveRank.values()) {
                ach.setCurrent(rank, cur);
            }
        } else if (cate == AchieveCate.KillMonster || cate == AchieveCate.AttackCityWin) {
            for (AchieveRank rank : AchieveRank.values()) {
                ach.addCurrent(rank, 1);
            }
        }else if(cate == AchieveCate.HaveHeroCount || cate == AchieveCate.Have5StarHeroCount){
            for (AchieveRank rank : AchieveRank.values()) {
                ach.addCurrent(rank, 1);
            }
        }else if(cate == AchieveCate.GodOfRwWar || cate == AchieveCate.GodOfExWar || cate == AchieveCate.GodOfGVG ||
            cate == AchieveCate.GodOfScWar || cate == AchieveCate.GodOfTkWar || cate == AchieveCate.GodOfSpWar ||
            cate == AchieveCate.SilverGodOfRwWar || cate == AchieveCate.SilverGodOfExWar || cate == AchieveCate.SilverGodOfGVG ||
            cate == AchieveCate.SilverGodOfScWar || cate == AchieveCate.SilverGodOfTkWar || cate == AchieveCate.SilverGodOfSpWar) {
            for (AchieveRank rank : AchieveRank.values()) {
                ach.addCurrentCount(rank, value1);
            }
        } else if (cate == AchieveCate.GoldIsland || cate == AchieveCate.SilverIsland) {
            for (AchieveRank rank : AchieveRank.values()) {
                if (ach.getCurrent(rank) < value1) {
                    ach.setCurrent(rank, value1);
                }
            }
            if (ach.getCate() == AchieveCate.SilverIsland && ach.getStarCount() == AchieveRank.Five.id() && ach.isWear()) {
                ach.setWear(false);
                UserAchieve gach = findAchieve(ach.getUserId(), AchieveCate.GoldIsland);
                if (gach != null) {
                    gach.setWear(true);
                    update(gach);
                }
            }
        } else if (cate == AchieveCate.SilverGodOfSuWar) {
            for (AchieveRank rank : AchieveRank.values()) {
                ach.addCurrentScore(rank, value1);
            }
        } else if (cate == AchieveCate.GodOfSuWar) {
            for (AchieveRank rank : AchieveRank.values()) {
                ach.addSurvivalScore(rank, value1, value2);
            }
        }
        this.update(ach);
        changeAch(userId, delay);
        String params1 = value1 != null ? String.valueOf(value1) : "";
        String params2 = value2 != null ? String.valueOf(value2) : "";
        addAchieveLog(userId, String.valueOf(cate.id()), params1, params2);
    }

    private void addAchieveLog(long userId, String cate, String value1, String value2) {
        try {
            RewardLog log = new RewardLog(0, 0, cate, value1, value2);
            log.setLogName("record_achieve");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add record_achieve log error");
        }
    }

    private void sendMail(UserAchieve ach, AchieveRank rank) {
        AchieveConf conf = ConfigManager.getInstance().getAchieveConfMap().get(ach.getCate().id());
        AchieveMail mail = new AchieveMail();
        mail.setUserId(ach.getUserId());
        mail.setReceiver(ach.getUserId());
        mail.setMailType(MailType.Achieve);
        mail.setReward(RewardUtil.toList(conf.getReward(rank)));
        mail.setGid(ach.getCate().id());
        mail.setStar(rank.id());
        MailService.instance.createRewardMail(mail);
    }

    public ViewAchieve createViewAchieve(UserAchieve ach, boolean onlyStar) {
        ViewAchieve view = null;
        AchieveConf conf = ConfigManager.getInstance().getAchieveConfMap().get(ach.getCate().id());
        int serverDay = Time.getDaysToNow(ActivityConfManager.instance.getServerLoopOpenTime());
        if (conf != null) {
            if (onlyStar) {
                if (ach.isWear()) {
                    view = new ViewAchieve();
                    view.gid = ach.getCate().id();
                    view.star = ach.getStarCount();
                    view.rank = conf.getRank();
                }
            } else {
                view = new ViewAchieve();
                view.gid = ach.getCate().id();
                view.rank = conf.getRank();
                view.tag = conf.getTag();
                view.wearStar = conf.getWearStar();
                view.star = ach.getStarCount();
                view.type = conf.getType();
                view.cur = Math.min(ach.getCurrent(ach.getRank()), ach.getTarget(ach.getRank()));
                if (conf.getParam1() > 0) {
                    view.max = (long) conf.getParam1();
                } else {
                    view.max = conf.getTarget(ach.getRank());
                }
                view.param = conf.getTarget(ach.getRank());
                view.curCount = ach.getCurrentCount(ach.getRank());
                view.tarCount = ach.getTargetCount(ach.getRank());
                view.rewards = conf.getReward(ach.getRank());
                view.wear = ach.isWear() ? 1 : 0;
                view.show = conf.getShowDay() <= serverDay;
            }
        }
        return view;
    }

    public List<ViewAchieve> createAchieveViewList(long userId, boolean onlyStar) {
        List<ViewAchieve> views = Lists.newArrayList();
        List<UserAchieve> achs = this.findAchieves(userId);
        for (UserAchieve ach : achs) {
            ViewAchieve view = this.createViewAchieve(ach, onlyStar);
            if (view != null) {
                views.add(view);
            }
        }
        Collections.sort(views, new Comparator<ViewAchieve>() {
            @Override
            public int compare(ViewAchieve o1, ViewAchieve o2) {
                return Integer.compare(o1.gid, o2.gid);
            }
        });
        return views;
    }

    public List<ViewAchieveIcon> createIconViewList(long userId) {
        List<ViewAchieveIcon> list = Lists.newArrayList();
        for (AchieveIconConf conf : ConfigManager.getInstance().getAchieveIconConfMap().values()) {
            UserAchieve achieve = this.findAchieve(userId, conf.cate());

            ViewAchieveIcon view = new ViewAchieveIcon();
            view.gid = conf.getGid();
            view.star = conf.getStar();
            view.icon = conf.getIcon();
            view.unlock = achieve.getStarCount() >= conf.getStar() ? 1 : 0;
            list.add(view);
        }
        return list;
    }

    public List<ViewIconBox> getIconBoxs(long userId) {
        WorldUserManager.getInstance().refreshUser(userId);

        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);

        int iconBox = wu.getIconBox();
        List<ViewIconBox> list = Lists.newArrayList();
        for (AchieveIconConf conf : ConfigManager.getInstance().getAchieveIconConfMap().values()) {
            ViewIconBox view = new ViewIconBox();
            view.type = conf.getType();
            view.iconBox = conf.getIcon();
            if (conf.getType() == 1) {
                view.unlock = 1;
            } else if (conf.getType() == 2) {
                UserAchieve achieve = UserAchieveService.instance.findAchieve(userId, conf.cate());
                view.unlock = achieve.getStarCount() >= conf.getStar() ? 1 : 0;
                view.gid = conf.getGid();
                view.star = conf.getStar();
                AchieveConf ac = ConfigManager.getInstance().getAchieveConfMap().get(achieve.getCate().id());
                view.cur = Math.min(achieve.getCurrent(achieve.getRank()), achieve.getTarget(achieve.getRank()));
                if (ac.getParam1() > 0) {
                    view.max = (long) ac.getParam1();
                } else {
                    view.max = ac.getMaxTarget();
                }
            } else {
                continue;
            }
            if (iconBox == conf.getIcon()) {
                view.use = 1;
            }
            list.add(view);
        }
        List<Integer> allBuffGids = GlobalType.getAllIconBoxSkin();
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        List<Integer> myIconBoxes = ItemService.instance.getMyIconBoxGids(userId);
        for (CityBuff buff : buffs) {
            if (GlobalType.isIconBoxSkin(buff.getGid())) {
                allBuffGids.remove(new Integer(buff.getGid()));
                ViewIconBox view = new ViewIconBox();
                view.gid = buff.getGid();
                view.star = 0;
                view.unlock = 1;
                view.type = 3;
                view.use = buff.isDefaultSkin() ? 1 : 0;
                view.expireTime = buff.isPermanentSkin() ? -1 : buff.getExpireTimeInt();
                view.iconBox = buff.getGid();
                list.add(view);
            }
        }
        UserIcon userIcon = UserIconService.instance.findUserIcon(userId);
        for (int remainGid : allBuffGids) {
            ViewIconBox view = new ViewIconBox();
            view.gid = remainGid;
            view.star = 0;
            view.unlock = 0;
            view.type = 3;
            view.use = 0;
            view.expireTime = 0;
            view.iconBox = remainGid;
            list.add(view);
        }
        if (userIcon != null) {
            for (ViewIconBox view : list) {
                if (userIcon.hasTip(view.gid)) {
                    view.hasTip = true;
                }
            }
        }
        return list;
    }


    //    public void clearIconBoxTip(long userId) {
    //        UserIcon icon = UserIconService.instance.findById(userId);
    //        if (icon != null) {
    //            List<ViewIconBox> list = this.getIconBoxs(userId);
    //            for (ViewIconBox b : list) {
    //                if (b.unlock == 1 && !icon.hasTip(b.iconBox)) {
    //                    icon.addTip(b.iconBox);
    //                    UserIconService.instance.update(icon);
    //                }
    //            }
    //        }
    //        CommonResponse.getUpdate(userId).iconBoxTip = this.getIconBoxTip(userId);
    //    }

}
