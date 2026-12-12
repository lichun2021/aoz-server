package com.camelgames.doomsdayserver.service;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AnniversaryReport;
import com.camelgames.doomsdayserver.GameEnums.HeroType;
import com.camelgames.doomsdayserver.GameEnums.TitanStatus;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.DecorateBuilding;
import com.camelgames.doomsdayserver.bean.DecorateItem;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TitanSkin;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerRecord;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryAnnals;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleFlagUser;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfoExpedition;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfoMerge;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.EquipConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HeroConf;
import com.camelgames.doomsdayserver.configs.HeroConfManager;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryAnnalsConf;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryAnnalsConf.AnnalsItemConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagSeason;
import com.camelgames.doomsdayserver.legendwar.LegendWarDbToolManager;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAnnalsItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEquip;
import com.camelgames.doomsdayserver.royalwar.RoyalWarDbToolManager;
import com.camelgames.doomsdayserver.service.activity.common.FourthAnniversaryAnnalsActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDbToolManager;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWarUserScore;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDbToolManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDbToolManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class FourthAnniversaryAnnalsActivityService {

    public static FourthAnniversaryAnnalsActivityService instance;
    private GameStorageManager storageManager;

    public FourthAnniversaryAnnalsActivityService() {
        instance = this;
    }

    public void onBootstrap() {

    }

    /**
     * 1）每日首次登录提示叹号红点，点击一次活动入口icon后消失；
     * 2）看完年报后分享按钮上有红点，同时活动入口icon提示红点，点击一次分享按钮后红点消失；
     * @param user
     * @return
     */
    public List<Long> getTips(UserInfo user) {
        FourthAnniversaryAnnalsConf actConf = FourthAnniversaryAnnalsActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return Lists.newArrayList();
        }
        Map<Integer, UserFourthAnniversaryAnnals> userAnnalsMap = getUserForthAnniversaryAnnals(user.getId(), actConf.id());
        if (userAnnalsMap.isEmpty()) {
            // 未生成年报
            return Lists.newArrayList();
        }
        UserFourthAnniversaryAct userAct = FourthAnniversaryActivityService.instance.getUserForthAnniversaryAct(user.getId(), actConf.id());
        if (userAct != null && userAct.getShareAnnals() > 0) {
            // 已分享年报，不用展示红点
            return Lists.newArrayList();
        }
        return Lists.newArrayList(actConf.id(), 1L);
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserFourthAnniversaryAnnals userFourthAnniversaryAnnals) {
        this.storageManager.create(userFourthAnniversaryAnnals);
    }

    public void delete(UserFourthAnniversaryAnnals userFourthAnniversaryAnnals) {
        this.storageManager.delete(userFourthAnniversaryAnnals);
    }

    public Map<Integer, UserFourthAnniversaryAnnals> getUserForthAnniversaryAnnals(long userId, long aid) {
        List<UserFourthAnniversaryAnnals> objectList = this.storageManager.query(UserFourthAnniversaryAnnals.class, userId);
        Map<Integer, UserFourthAnniversaryAnnals> repoMap = Maps.newHashMap();
        for (UserFourthAnniversaryAnnals userAct : objectList) {
            if (userAct.getActivityId() == aid) {
                repoMap.put(userAct.getRepoId(), userAct);
            }
        }
        return repoMap;
    }

    public Map<Integer, UserFourthAnniversaryAnnals> getUserForthAnniversaryAnnals(UserInfo user, FourthAnniversaryAnnalsConf actConf) {
        Map<Integer, UserFourthAnniversaryAnnals> userAnnalsMap = getUserForthAnniversaryAnnals(user.getId(), actConf.id());
        if (!userAnnalsMap.isEmpty()) {
            return userAnnalsMap;
        }
        Map<Integer, AnnalsItem> annalsItemMap = null;
        if (day(user) >= actConf.getUserCreateDay()) {
            annalsItemMap = generateAnnals(user, actConf);
        } else {
            annalsItemMap = generateDefaultAnnals(user, actConf);
        }
        if (annalsItemMap == null) {
            return userAnnalsMap;
        }
        for (AnnalsItem item : annalsItemMap.values()) {
            UserFourthAnniversaryAnnals annals = new UserFourthAnniversaryAnnals();
            annals.setUserId(user.getId());
            annals.setActivityId(actConf.id());
            annals.setRepoId(item.getId());
            annals.setTextIdSuffix(item.getTextIdSuffix() + "");
            annals.setVars(item.getVars());
            annals.setExt(item.getExt());
            create(annals);
            userAnnalsMap.put(item.getId(), annals);
        }
        return userAnnalsMap;
    }

    public void update(UserFourthAnniversaryAnnals userFourthAnniversaryAnnals) {
        this.storageManager.update(userFourthAnniversaryAnnals);
    }

    // 用于测试数据
    public boolean testResetAnnals(UserInfo user, FourthAnniversaryAnnalsConf actConf) {
        Map<Integer, AnnalsItem> annalsItemMap = generateAnnals(user, actConf);
        if (annalsItemMap == null || annalsItemMap.isEmpty()) {
            return false;
        }
        Map<Integer, UserFourthAnniversaryAnnals> userAnnalsMap = getUserForthAnniversaryAnnals(user.getId(), actConf.id());
        for (AnnalsItem item : annalsItemMap.values()) {
            UserFourthAnniversaryAnnals annals = userAnnalsMap.get(item.getId());
            if (annals == null) {
                annals = new UserFourthAnniversaryAnnals();
                annals.setUserId(user.getId());
                annals.setActivityId(actConf.id());
                annals.setRepoId(item.getId());
                annals.setTextIdSuffix(item.getTextIdSuffix() + "");
                annals.testClearVars();
                annals.setVars(item.getVars());
                annals.setExt(item.getExt());
                create(annals);
            } else {
                annals.setTextIdSuffix(item.getTextIdSuffix() + "");
                annals.testClearVars();
                annals.setVars(item.getVars());
                annals.setExt(item.getExt());
                update(annals);
            }
        }
        UserFourthAnniversaryAct userAct = FourthAnniversaryActivityService.instance.getUserForthAnniversaryAct(user.getId(), actConf.id());
        if (userAct != null) {
            userAct.setShareAnnals(0);
            FourthAnniversaryActivityService.instance.update(userAct);
        }
        LoggerService.debug("user {} aid {} test reset annals.", user.getId(), actConf.id());
        return true;
    }

    /**
     * 不满足生成年报条件的玩家
     */
    public Map<Integer, AnnalsItem> generateDefaultAnnals(UserInfo user, FourthAnniversaryAnnalsConf actConf) {
        Map<Integer, AnnalsItem> itemMap = Maps.newHashMap();
        actConf.getAnnalsItemConfList().forEach(conf -> {
            switch (IdEnum.get(AnniversaryReport.class, conf.getId())) {
                case Thanks: { itemMap.put(conf.getId(), thanks(user, conf)); break; }
                case None: { itemMap.put(conf.getId(), none(conf)); break; }
            }
        });
        return itemMap;
    }

    /**
     * 生成完整年报数据
     */
    public Map<Integer, AnnalsItem> generateAnnals(UserInfo user, FourthAnniversaryAnnalsConf actConf) {
        Map<Integer, AnnalsItem> itemMap = Maps.newHashMap();
        actConf.getAnnalsItemConfList().forEach( conf -> {
            switch (IdEnum.get(AnniversaryReport.class, conf.getId())) {
                case Start: { itemMap.put(conf.getId(), start(user, conf)); break; }
                case Record: { itemMap.put(conf.getId(), record(user, conf)); break; }
                case Attack: { itemMap.put(conf.getId(), attack(user, conf)); break; }
                case Hero: { itemMap.put(conf.getId(), hero(user, conf)); break; }
                case Titan: { itemMap.put(conf.getId(), titan(user, conf)); break; }
                case Device: { itemMap.put(conf.getId(), device(user, conf)); break; }
                case Island: { itemMap.put(conf.getId(), island(user, conf)); break; }
                case Alliance: { itemMap.put(conf.getId(), alliance(user, conf)); break; }
                case AlliBattle: { itemMap.put(conf.getId(), alliBattle(user, conf)); break; }
                case President: { itemMap.put(conf.getId(), president(user, conf)); break; }
                case Expedition: { itemMap.put(conf.getId(), expedition(user, conf)); break; }
                case LegendWar: { itemMap.put(conf.getId(), legendWar(user, conf)); break; }
                case SpaceWar: { itemMap.put(conf.getId(), spaceWar(user, conf)); break; }
                case Thanks: { itemMap.put(conf.getId(), thanks(user, conf)); break; }
                case Fighter: { itemMap.put(conf.getId(), fighter(user, conf)); break; }
                case ValleyWar: { itemMap.put(conf.getId(), valleyWar(user, conf)); break; }
                case ThreeKingdom: { itemMap.put(conf.getId(), threeKingdom(user, conf)); break; }
                case RoyalWar: { itemMap.put(conf.getId(), royalWar(user, conf)); break; }
                default: {
                    LoggerService.debug("user {} annals type {} not deal.", user.getId(), conf.getId());
                    break;
                }
            }
        });
        return itemMap;
    }

    private AnnalsItem start(UserInfo user, AnnalsItemConf conf) {
        String time = new SimpleDateFormat("MM/dd/yyyy").format(new Date(user.getCreateTime() * Time.Second));
        String name = user.getName();
        return new AnnalsItem(conf.getId(), 2, time, name, day(user));
    }

    private AnnalsItem record(UserInfo user, AnnalsItemConf conf) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        int cityLevel = worldUser == null ? 1 : worldUser.getCityLevel() + 1;
        UserPowerRecord userPowerRecord = UserStatisticService.instance.getPowerRecordByUid(user.getId());
        int maxPower = userPowerRecord == null ? 0 : userPowerRecord.getPower();
        return new AnnalsItem(conf.getId(), 2, cityLevel, maxPower);
    }

    private AnnalsItem attack(UserInfo user, AnnalsItemConf conf) {
        AnnalsItem item = null;
        UserBattleStatistic userBattleStat = UserStatisticService.instance.getBattleStatByUid(user.getId());
        if (userBattleStat != null && userBattleStat.getKillCount() > 0 && userBattleStat.getAttackWin() > 0) {
            item = new AnnalsItem(conf.getId(), 2, userBattleStat.getKillCount(), userBattleStat.getAttackWin());
        } else {
            item = new AnnalsItem(conf.getId(), 3);
        }
        return item;
    }

    private AnnalsItem hero(UserInfo user, AnnalsItemConf conf) {
        Map<Integer, Integer> allHeroPower = HeroService.instance.getAllHeroPower(user);
        Map<Integer, List<Map.Entry<Integer, Integer>>> groupByPower = allHeroPower.entrySet().stream().collect(Collectors.groupingBy(Map.Entry::getValue));
        Integer maxPower = groupByPower.keySet().stream().max(Comparator.comparingInt(Integer::intValue)).get();
        Set<Integer> heroGidSet = Sets.newTreeSet();
        groupByPower.get(maxPower).forEach(entry -> { heroGidSet.add(entry.getKey()); });
        ArrayList<Integer> heroGidList = Lists.newArrayList(heroGidSet);
        int maxPowerHeroGid = heroGidList.get(0);
        for (Integer heroGid : heroGidList) {
            HeroConf heroConf = HeroConfManager.instance.getHeroConf(heroGid);
            if (heroConf.getType() == HeroType.fight.id()) {
                maxPowerHeroGid = heroGid;
                break;
            }
        }
        for (Integer heroGid : heroGidList) {
            HeroConf heroConf = HeroConfManager.instance.getHeroConf(heroGid);
            if (heroConf.getType() == HeroType.training.id()) {
                maxPowerHeroGid = heroGid;
                break;
            }
        }
        //int maxPowerHeroGid = allHeroPower.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
        return new AnnalsItem(conf.getId(), 2, maxPowerHeroGid);
    }

    private AnnalsItem titan(UserInfo user, AnnalsItemConf conf) {
        AnnalsItem item = null;
        List<Titan> titans = TitanService.instance.getTitans(user.getId()).stream().filter(titan -> titan.getStatus() == TitanStatus.active).collect(Collectors.toList());
        if (titans.size() == 1) {
            // 一个泰坦
            Titan titan = titans.get(0);
            TitanSkin titanSkin = TitanService.instance.getTitanSkinsByGid(user.getId(), titan.getWearSkin());
            String advance = titan.getAdvanceStage() + "," + titan.getAdvanceLevel();
            if (titanSkin != null) {
                item = new AnnalsItem(conf.getId(), 3, titan.getName(), advance, titanSkin.getLevel(), titanSkin.getGid());
            } else {
                item = new AnnalsItem(conf.getId(), 5, titan.getName(), advance);
            }
            if (StringUtils.isBlank(titan.getName())) {
                item.setExt0(titan.getType());
            }
        } else if (titans.size() == 2) {
            // 两个泰坦
            List<TitanSkin> titanSkins = TitanService.instance.getTitanSkins(user.getId());
            Map<Integer, List<TitanSkin>> titanSkinsMap = Maps.newHashMap();
            for (TitanSkin titanSkin : titanSkins) {
                // 兼容多个皮肤
                List<TitanSkin> skinList = titanSkinsMap.computeIfAbsent(titanSkin.getTitanType(), v -> Lists.newArrayList());
                skinList.add(titanSkin);
            }
            int titanType;
            if (titanSkinsMap.size() == 1) {
                // 优先有皮肤的
                titanType = Lists.newArrayList(titanSkinsMap.keySet()).get(0);
            } else {
                // 都有或者都没有皮肤，优先战力高的
                int power1 = TitanService.instance.getTitanPower(titans.get(0));
                int power2 = TitanService.instance.getTitanPower(titans.get(1));
                if (power1 == power2) {
                    // 战力相同，优先女皇
                    titanType = WarriorType.Empress.id();
                } else {
                    titanType = power1 >= power2 ? titans.get(0).getType() : titans.get(1).getType();
                }
            }
            TitanSkin titanSkin = null;
            List<TitanSkin> skins = titanSkinsMap.get(titanType);
            if (skins != null && !skins.isEmpty()) {
                titanSkin = skins.stream().sorted(Comparator.comparingInt(TitanSkin::getLevel).thenComparingInt(TitanSkin::getGid).reversed()).collect(Collectors.toList()).get(0);
            }
            Titan titan = titans.stream().filter(t -> t.getType() == titanType).findFirst().get();
            String advance = titan.getAdvanceStage() + "," + titan.getAdvanceLevel();
            if (titanSkin != null) {
                item = new AnnalsItem(conf.getId(), 2, titans.get(0).getName(), titans.get(1).getName(), titan.getName(), advance, titanSkin.getLevel(), titanSkin.getGid());
            } else {
                item = new AnnalsItem(conf.getId(), 4, titans.get(0).getName(), titans.get(1).getName(), titan.getName(), advance);
            }
            if (StringUtils.isBlank(titans.get(0).getName())) {
                item.setExt0(titans.get(0).getType());
            }
            if (StringUtils.isBlank(titans.get(1).getName())) {
                item.setExt1(titans.get(1).getType());
            }
            if (StringUtils.isBlank(titan.getName())) {
                item.setExt2(titan.getType());
            }
        } else {
            //LoggerService.debug("user {} titan not active.", user.getId());
            item = new AnnalsItem(conf.getId(), 6);
        }
        return item;
    }

    public long day(UserInfo user) {
        return Math.max(0, (Time.nowLong() - user.getCreateTime() * Time.Second) / Time.Day);
    }

    private AnnalsItem device(UserInfo user, AnnalsItemConf conf) {
        List<ViewEquip> equips = EquipService.instance.getEquips(user.getId());
        if (equips.isEmpty()) {
            return new AnnalsItem(conf.getId(), 3);
        }
        for (ViewEquip equip : equips) {
            EquipConf.EquipLevelConf equipLevelConf = ConfigManager.getInstance().getEquipConfMap().get(equip.gid).getEquipLevelConf(equip.rank);
            equip.power = equipLevelConf.getFightPower();
            equip.level = equipLevelConf.getMinLvl();
        }
        Collections.sort(equips, new Comparator<ViewEquip>() {
            @Override
            public int compare(ViewEquip o1, ViewEquip o2) {
                if (o2.level.equals(o1.level)) {
                    if (o2.rank.equals(o1.rank)) {
                        return Integer.compare(o2.power, o1.power);
                    }
                    return Integer.compare(o2.rank, o1.rank);
                }
                return Integer.compare(o2.level, o1.level);
            }
        });
        return new AnnalsItem(conf.getId(), 2, equips.get(0).rank, equips.get(0).gid, equips.get(0).level + 1);
    }

    private AnnalsItem island(UserInfo user, AnnalsItemConf conf) {
        List<DecorateItem> decorateItems = DecorateService.instance.getDecorateItems(user.getId());
        List<DecorateBuilding> buildings = DecorateService.instance.getDecorateBuildings(user.getId());
        if (decorateItems.isEmpty() && buildings.isEmpty()) {
            return new AnnalsItem(conf.getId(), 3);
        }
        int decorateLuxury = DecorateService.instance.getDecorateLuxury(user.getId());
        Set<Integer> decoGidSet = Sets.newHashSet();
        decoGidSet.addAll(buildings.stream().map(DecorateBuilding::getGid).collect(Collectors.toSet()));
        decoGidSet.addAll(decorateItems.stream().map(DecorateItem::getGid).collect(Collectors.toSet()));
        return new AnnalsItem(conf.getId(), 2, decoGidSet.size(), decorateLuxury);
    }

    private AnnalsItem alliance(UserInfo user, AnnalsItemConf conf) {
        boolean noAlliance = false;
        if (!user.hasAlliance()) {
            noAlliance = true;
        }
        AllianceInfo alli = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        if (alli == null) {
            noAlliance = true;
        }
        AllianceMember mem = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        if (mem == null) {
            noAlliance = true;
        }
        if (noAlliance) {
            return new AnnalsItem(conf.getId(), 3);
        }
        String alliName = "(" + alli.getShortName() + ")" + alli.getName();
        long createDay = Math.max(1, (Time.nowLong() - mem.getJoinTime() * Time.Second) / Time.Day);
        return new AnnalsItem(conf.getId(), 2, alliName, createDay);
    }

    private AnnalsItem alliBattle(UserInfo user, AnnalsItemConf conf) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByUserId(user.getId());
        if (dbTool != null) {
            int count = dbTool.getJdbcTemplate().queryForInt("select count(1) from " + AlliBattleFlagUser.EntryTableName + " where user_id=" + user.getId());
            if (count > 0) {
                return new AnnalsItem(conf.getId(), 2, count);
            }
        }
        return new AnnalsItem(conf.getId(), 3);
    }

    private AnnalsItem president(UserInfo user, AnnalsItemConf conf) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByUserId(user.getId());
        List<KingdomInfo> l1 = dbTool.queryList("select * from " + KingdomInfo.EntryTableName + " where king_id=" + user.getId(), KingdomInfo.class, new Object[] {});
        List<KingdomInfoMerge> l2 = dbTool.queryList("select * from " + KingdomInfoMerge.EntryTableName + " where king_id=" + user.getId(), KingdomInfoMerge.class, new Object[] {});
        List<KingdomInfoExpedition> l3 = dbTool.queryList("select * from " + KingdomInfoExpedition.EntryTableName + " where king_id=" + user.getId(), KingdomInfoExpedition.class, new Object[] {});
        int count = l1.size() + l2.size() + l3.size();
        if (count > 0) {
            return new AnnalsItem(conf.getId(), 2, count);
        }
        return new AnnalsItem(conf.getId(), 3);
    }

    private AnnalsItem expedition(UserInfo user, AnnalsItemConf conf) {
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        String sql = "SELECT DISTINCT (s.season_idx) FROM " + ExpeditionWar.EntryTableName + " w, " + ExpeditionWarFlagSeason.EntryTableName + " s" +
                " WHERE s.server_id = " + user.getFromServerId() +
                " AND w.war_status = " + ExpeditionWarStatus.Finish.id() +
                " AND s.season_idx = w.season_idx;";
        List<Map> seasons = dbTool.getList(sql, new Object[] {});
        if (seasons.isEmpty()) {
            return new AnnalsItem(conf.getId(), 3);
        }
        List<Long> idxList = Lists.newArrayList();
        for (Map row : seasons) {
            idxList.add(((Number) row.get("season_idx")).longValue());
        }
        String sql2 = "SELECT season_idx, server_id, SUM(war_score) AS s FROM expedition_war_flag_server" +
                " WHERE season_idx IN (" + GameUtility.convertListToString(idxList) + ")" +
                " GROUP BY season_idx, server_id" +
                " ORDER BY season_idx, s DESC";
        List<Map> rows = dbTool.getList(sql2, new Object[] {});
        List<Integer> orders = Lists.newArrayList();
        for (long seasonIdx : idxList) {
            List<Integer> list = Lists.newArrayList();
            for (Map row : rows) {
                if (((Number) row.get("season_idx")).intValue() == seasonIdx) {
                    list.add(((Number) row.get("server_id")).intValue());
                }
            }
            orders.add(list.indexOf(user.getFromServerId()));
        }
        return new AnnalsItem(conf.getId(), 2, seasons.size(), (GameUtility.min(orders) + 1));
    }

    private AnnalsItem legendWar(UserInfo user, AnnalsItemConf conf) {
        JdbcDBTool dbTool = LegendWarDbToolManager.instance.getReadDbTool();
        String sql = "SELECT COUNT(1) FROM " + LegendWarFlagUser.EntryTableName + " WHERE user_id = " + user.getId();
        int c0 = dbTool.getJdbcTemplate().queryForInt(sql);
        if (c0 > 0) {
            String sql2 = "SELECT GREATEST(score1, score2, score3, score4) AS score FROM legend_war_flag_user"
                    + " WHERE user_id = " + user.getId() + " ORDER BY score DESC LIMIT 1";
            List<Map> rows = dbTool.getList(sql2, new Object[] {});
            if (!rows.isEmpty()) {
                long score = ((Number) rows.get(0).get("score")).longValue();
                return new AnnalsItem(conf.getId(), 2, c0, score);
            }
        }
        return new AnnalsItem(conf.getId(), 3);
    }

    private AnnalsItem spaceWar(UserInfo user, AnnalsItemConf conf) {
        JdbcDBTool dbTool = SpaceWarDbToolManager.instance.getReadDbTool();
        if (dbTool != null) {
            int c0 = dbTool.getJdbcTemplate().queryForInt("SELECT COUNT(1) FROM " + SpaceWarUserScore.EntryTableName + " WHERE user_id =" + user.getId());
            long c1 = dbTool.getJdbcTemplate().queryForLong("SELECT SUM(score) FROM " + SpaceWarUserScore.EntryTableName + " WHERE user_id =" + user.getId());
            if (c0 > 0 && c1 > 0) {
                return new AnnalsItem(conf.getId(), 2, c0, c1);
            }
        }
        return new AnnalsItem(conf.getId(), 3);
    }

    private AnnalsItem thanks(UserInfo user, AnnalsItemConf conf) {
        return new AnnalsItem(conf.getId(), 2, day(user));
    }

    private AnnalsItem fighter(UserInfo user, AnnalsItemConf conf) {
        List<Fighter> fighters = FighterService.instance.getFighters(user.getId());
        if (fighters.isEmpty()) {
            return new AnnalsItem(conf.getId(), 3);
        }
        Optional<Fighter> fighter = fighters.stream()
                .sorted(Comparator.comparing(Fighter::getAdvance)
                        .thenComparing(Fighter::getAdvanceNum)
                        .thenComparing(Fighter::getLevel)
                        .thenComparing(Fighter::getXp).reversed())
                .findFirst();
        if (!fighter.isPresent()) {
            return new AnnalsItem(conf.getId(), 3);
        }
        String name = fighter.get().getName();
        if (StringUtils.isBlank(name)) {
            name = "";
        }
        return new AnnalsItem(conf.getId(), 2, name, fighter.get().getAdvance(), fighter.get().getAdvanceNum(), fighter.get().getLevel());
    }

    // 个人排名TOP1000
    private AnnalsItem valleyWar(UserInfo user, AnnalsItemConf conf) {
        JdbcDBTool dbTool = ValleyWarDbToolManager.instance.getReadDbTool();
        String sql = "SELECT `count`, `rank`, `grade` FROM annals_valley_war WHERE user_id = ? LIMIT ?";
        List<Map> rows = dbTool.getList(sql, new Object[] {user.getId(), 1});
        if (rows == null || rows.isEmpty()) {
            return new AnnalsItem(conf.getId(), 8);
        }
        int count = ((Number) rows.get(0).get("count")).intValue();
        int rank = ((Number) rows.get(0).get("rank")).intValue();
        // 1:小组赛 2:32强 3:16强 4:8强 5:4强 6:亚军 7:冠军
        int grade = ((Number) rows.get(0).get("grade")).intValue();
        String gradeName = "0";
        if (grade == 7) {
            gradeName = "1";
        } else if (grade == 6) {
            gradeName = "2";
        } else if (grade == 5) {
            gradeName = "4";
        } else if (grade == 4) {
            gradeName = "8";
        } else if (grade == 3) {
            gradeName = "16";
        } else if (grade == 2) {
            gradeName = "32";
        }
        if (count > 0 && rank > 0 && rank <= 1000 && grade > 5) {
            return new AnnalsItem(conf.getId(), 2, count, gradeName, rank);
        }
        if (count > 0 && (rank <= 0 || rank > 1000) && grade > 5) {
            return new AnnalsItem(conf.getId(), 3, count, gradeName);
        }
        if (count > 0 && rank > 0 && rank <= 1000 && grade > 1) {
            return new AnnalsItem(conf.getId(), 4, count, gradeName, rank);
        }
        if (count > 0 && (rank <= 0 || rank > 1000) && grade > 1) {
            return new AnnalsItem(conf.getId(), 5, count, gradeName);
        }
        if (count > 0 && rank > 0 && rank <= 1000 && grade <= 1) {
            return new AnnalsItem(conf.getId(), 6, count, rank);
        }
        if (count > 0 && (rank <= 0 || rank > 1000) && grade <= 1) {
            return new AnnalsItem(conf.getId(), 7, count);
        }
        return new AnnalsItem(conf.getId(), 8);
    }

    // 个人排名TOP1000
    private AnnalsItem threeKingdom(UserInfo user, AnnalsItemConf conf) {
        JdbcDBTool dbTool = ThreeKingdomDbToolManager.instance.getReadDbTool();
        String sql = "SELECT `count`, `rank`, `grade` FROM annals_three_kingdom_war WHERE user_id = ? LIMIT ?";
        List<Map> rows = dbTool.getList(sql, new Object[] {user.getId(), 1});
        if (rows == null || rows.isEmpty()) {
            return new AnnalsItem(conf.getId(), 6);
        }
        int count = ((Number) rows.get(0).get("count")).intValue();
        int rank = ((Number) rows.get(0).get("rank")).intValue();
        // 星级 0是没有进入循环赛 3-9是循环赛的星级
        int star = ((Number) rows.get(0).get("grade")).intValue();
        int honorBuildingGid = 0;
        if (star == 9) {
            honorBuildingGid = GlobalType.mapAllianceHonourTkGolden.id();
        } else if (star == 8) {
            honorBuildingGid = GlobalType.mapAllianceHonourTkSilver.id();
        } else if (star == 7 || star == 6) {
            honorBuildingGid = GlobalType.mapAllianceHonourTkBronze.id();
        }
        if (count > 0 && rank > 0 && rank <= 1000 && star >= 6) {
            return new AnnalsItem(conf.getId(), 2, count, honorBuildingGid, rank);
        }
        if (count > 0 && (rank <= 0 || rank > 1000) && star >= 6) {
            return new AnnalsItem(conf.getId(), 3, count, honorBuildingGid);
        }
        if (count > 0 && rank > 0 && rank <= 1000 && star < 6) {
            return new AnnalsItem(conf.getId(), 4, count, rank);
        }
        if (count > 0) {
            return new AnnalsItem(conf.getId(), 5, count);
        }
        return new AnnalsItem(conf.getId(), 6);
    }

    // 个人排名TOP500
    private AnnalsItem royalWar(UserInfo user, AnnalsItemConf conf) {
        JdbcDBTool dbTool = RoyalWarDbToolManager.instance.getReadDbTool();
        String sql = "SELECT `count`, `score`, `rank` FROM annals_royal_war WHERE user_id = ? LIMIT ?";
        List<Map> rows = dbTool.getList(sql, new Object[] {user.getId(), 1});
        if (rows == null || rows.isEmpty()) {
            return new AnnalsItem(conf.getId(), 4);
        }
        int count = ((Number) rows.get(0).get("count")).intValue();
        int score = ((Number) rows.get(0).get("score")).intValue();
        int rank = ((Number) rows.get(0).get("rank")).intValue();
        if (count > 0 && score > 0 && rank > 0 && rank <= 500) {
            return new AnnalsItem(conf.getId(), 2, count, score, rank);
        }
        if (count > 0 && score > 0) {
            return new AnnalsItem(conf.getId(), 3, count, score);
        }
        return new AnnalsItem(conf.getId(), 4);
    }

    private AnnalsItem none(AnnalsItemConf noneItemConf) {
        return new AnnalsItem(noneItemConf.getId(), 0);
    }

    public static class AnnalsItem {

        private final int id;
        private final int textIdSuffix;
        private final Object[] vars;
        private Object ext0;
        private Object ext1;
        private Object ext2;

        public AnnalsItem(int id, int textIdSuffix, Object...vars) {
            this.id = id;
            this.textIdSuffix = textIdSuffix;
            this.vars = vars;
        }

        public ViewAnnalsItem toView() {
            ViewAnnalsItem view = new ViewAnnalsItem();
            view.id = id;
            if (vars.length > 0) {
                view.v0 = vars[0].toString();
            }
            if (vars.length > 1) {
                view.v1 = vars[1].toString();
            }
            if (vars.length > 2) {
                view.v2 = vars[2].toString();
            }
            if (vars.length > 3) {
                view.v3 = vars[3].toString();
            }
            if (vars.length > 4) {
                view.v4 = vars[4].toString();
            }
            return view;
        }

        @Override
        public String toString() {
            return "AnnalsItem{" +
                    "id=" + id +
                    ", vars=" + Arrays.toString(vars) +
                    '}';
        }

        public int getId() {
            return id;
        }

        public int getTextIdSuffix() {
            return textIdSuffix;
        }

        public Object[] getVars() {
            return vars;
        }

        public String v(int idx) {
            return vars == null || vars.length == 0 ? "" : vars[idx].toString();
        }

        public String[] getExt() {
            String[] arr = new String[3];
            if (this.ext0 != null && this.ext0.toString().length() > 0) {
                arr[0] = this.ext0.toString();
            }
            if (this.ext1 != null && this.ext1.toString().length() > 0) {
                arr[1] = this.ext1.toString();
            }
            if (this.ext2 != null && this.ext2.toString().length() > 0) {
                arr[2] = this.ext2.toString();
            }
            return arr;
        }

        public Object getExt0() {
            return ext0;
        }

        public void setExt0(Object ext0) {
            this.ext0 = ext0;
        }

        public Object getExt1() {
            return ext1;
        }

        public void setExt1(Object ext1) {
            this.ext1 = ext1;
        }

        public Object getExt2() {
            return ext2;
        }

        public void setExt2(Object ext2) {
            this.ext2 = ext2;
        }
    }
}
