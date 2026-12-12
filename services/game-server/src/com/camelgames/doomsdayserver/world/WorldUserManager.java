package com.camelgames.doomsdayserver.world;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerProtocol;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Pet;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TitanSkin;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserAntiBotCaptcha;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserPopularityNew;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.UserPveInfo;
import com.camelgames.doomsdayserver.bean.UserVip;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFlagService;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AntiBotCaptchaService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PopularityManager;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserVipService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import org.apache.commons.lang.StringUtils;
import org.apache.mina.core.session.IoSession;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class WorldUserManager extends WorldEntityProcessor<WorldUser> {
    private ConcurrentHashMap<Long, WorldUser> users = new ConcurrentHashMap<Long, WorldUser>();

    private Set<Long> onlineUserIds = ConcurrentHashMap.newKeySet();
    private Set<Long> onlineLocalUserIds = ConcurrentHashMap.newKeySet();
    private Set<Long> localUserIds = ConcurrentHashMap.newKeySet();

    private WorldUser getUser(long id, boolean readOnly) {
        if (id == UserInfo.ADMIN_USER || id == UserInfo.NO_USER || id == UserInfo.NPC_USER) {
            return null;
        }
        WorldUser user = WorldEntityManager.instance.getEntity(WorldUser.class, id);
        if (user == null) {
            return null;
        }
        return user.begin(readOnly);
    }

    public WorldUser getUserRead(long id) {
        return getUser(id, true);
    }

    public WorldUser getUserWrite(long id) {
        return getUser(id, false);
    }

    public WorldUser loadWorldUser(long userId) {
        WorldUser worldUser = null;
        try {
            UserInfo userInfo = AccountService.instance.getUserInfo(userId);
            if (userInfo != null) {
                worldUser = new WorldUser();
                worldUser.setId(userId);
                worldUser.create();
                fillData(worldUser);
                if (userInfo.isLocalUser()) {
                    WorldUserManager.getInstance().addLocalUser(userId);
                    LoggerService.debug("add worlduser localUserIds, user={}", userId);
                }
            }
        } catch (Exception e) {
            LoggerService.error("load user " + userId + "error ", e);
        }
        return worldUser;
    }

    public WorldUser createWorldUser(long userId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        long nodeId = WorldMapRegionManager.instance.getNewCityNodeId();
        userInfo.setCityNodeId(nodeId);
        MapNodeManager.getInstance().createCityNode(nodeId, userId, 0, false, false, true);

        WorldUser worldUser = new WorldUser();
        worldUser.setId(userId);
        worldUser.create();
        AccountService.instance.update(userInfo);
        return worldUser;
    }

    @Override
    public void add(WorldUser t) {
        users.put(t.getId(), t);
    }

    @Override
    public void update(WorldUser t) {
        t.getSource().copyFrom(t);
    }

    @Override
    public void delete(WorldUser t) {
        users.remove(t.getId());
        onlineUserIds.remove(t.getId());
        onlineLocalUserIds.remove(t.getId());
        localUserIds.remove(t.getId());
        LoggerService.debug("remove worlduser localUserIds, user={}", t.getId());
    }

    @Override
    public WorldUser get(long id) {
        WorldUser worldUser = this.users.get(id);
        if (worldUser == null) {
            worldUser = loadWorldUser(id);
        }
        return worldUser;
    }

    public void fillData(WorldUser user) {
        UserInfo userInfo = AccountService.instance.getUserInfo(user.getId());
        UserPowerStatistic power = UserStatisticService.instance.getPowerStatByUid(user.getId());
        
        user.setName(userInfo.getName());
        user.setAllianceId(userInfo.getAllianceId());
        user.setCreateTime(userInfo.getCreateTime());
        user.setPower(power.getPower());
        user.setCityNodeId(userInfo.getCityNodeId());
        if (userInfo.getLastSyncTime() > user.getLastSyncTime()) {
            user.setLastSyncTime(userInfo.getLastSyncTime());
        }
        user.setLanguage(userInfo.getLanguage());
        user.setLevel(userInfo.getLevel());
        user.setVip(UserVipService.instance.getVipLevel(user.getId()));
        user.setXp(userInfo.getXp());
        user.setBuildingPower(power.getBuilding());

        UserIcon userIcon = UserIconService.instance.findUserIcon(user.getId());
        user.setCustomIcon(userIcon.getCustomIcon());
        user.setSystemIcon(userIcon.getSystemIcon());

        UserBattleStatistic battleStatistic = UserStatisticService.instance.getBattleStatByUid(user.getId());
        user.setKillCount(battleStatistic.getKillCount());

        user.setSignature(AccountExtService.instance.getSignature(user.getId()));
        user.setMilitaryLevel(user.getMilitaryLevel());
        user.setMilitaryXp(user.getMilitaryXp());
        user.setInCaptcha(AntiBotCaptchaService.instance.isInCaptcha(user.getId()));

        user.setChatEffect(0);
        user.setCityEffect(0);
        user.setCityDecorationEffect(0);
        user.setTitleEffect(0);
        user.setMarchEffect(0);
        user.setFireworkEffect(0);
        int iconBox = userIcon.getIconBox();
        user.setWeakCityBuff(null);
        user.setDefendWeakCityBuff(null);
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        for (CityBuff buff : buffs) {
            if (GlobalType.isChatSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                user.setChatEffect(buff.getGid());
            }
            if (GlobalType.isCitySkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                user.setCityEffect(buff.getGid());
            }
            if (GlobalType.isCityDecoration(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                user.setCityDecorationEffect(buff.getGid());
            }
            if (buff.getGid() == GlobalType.itemVipActive.id() && buff.isTakeEffect()) {
                user.setVipExpireTime(buff.getExpireTime());
            }
            if (GlobalType.isIconBoxSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                iconBox = buff.getGid();
            }
            if (GlobalType.isTitleSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                user.setTitleEffect(buff.getGid());
            }
            if (GlobalType.isMarchSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                user.setMarchEffect(buff.getGid());
            }

            if(buff.getGid() == GlobalType.weak.id() && buff.isTakeEffect()){
                user.setWeakCityBuff(ViewService.instance.createViewCityBuff2(buff));
            }
            if(buff.getGid() == GlobalType.defenceWeak.id() && buff.isTakeEffect()){
                user.setDefendWeakCityBuff(ViewService.instance.createViewCityBuff2(buff));
            }
            if (GlobalType.isFireworkSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                user.setFireworkEffect(buff.getGid());
            }
        }
        user.setFromServerId(userInfo.getFromServerId());
        user.setJumpedCrossWar(userInfo.isJumpedCrossWar());
        user.setJumpedServerId(userInfo.getJumpedServerId());
        user.setJoinCrossWar(CrossKingdomWarFlagService.instance.isJoinCrossWar(userInfo.getId()));
        user.setJumpedCityNodeId(userInfo.getJumpedCityNodeId());
        
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        if (ext == null || ext.getLegendWarId() == 0) {
            user.setLegendWar(0);
            user.setLegendWarX(0);
            user.setLegendWarY(0);
        } else {
            user.setLegendWar(ext.getLegendWarId());
            user.setLegendWarX(ext.getLegendWarX());
            user.setLegendWarY(ext.getLegendWarY());
        }
        
        if (ext == null || ext.getExpeditionWarId() == 0) {
            user.setExpeditionWarId(0);
            user.setExpeditionWarX(0);
            user.setExpeditionWarY(0);
        } else {
            user.setExpeditionWarId(ext.getExpeditionWarId());
            user.setExpeditionWarX(ext.getExpeditionWarX());
            user.setExpeditionWarY(ext.getExpeditionWarY());
        }
        if (ext == null || ext.getRoyalWarId() == 0 || !ext.isJoinRoyalWar()) {
            user.setRoyalWarId(0);
            user.setRoyalBattleField(0);
            user.setRoyalWarX(0);
            user.setRoyalWarY(0);
            user.setJoinRoyalWar(false);
        } else {
            user.setRoyalWarId(ext.getRoyalWarId());
            user.setRoyalBattleField(ext.getRoyalBattleField());
            user.setRoyalWarX(ext.getRoyalWarX());
            user.setRoyalWarY(ext.getRoyalWarY());
            user.setJoinRoyalWar(ext.isJoinRoyalWar());
        }
        if (ext == null || ext.getSurvivalWarId() == 0) {
            user.setSurvivalWarId(0);
            user.setSurvivalAlliNodeId(0);
        } else {
        	user.setSurvivalWarId(ext.getSurvivalWarId());
            user.setSurvivalAlliNodeId(ext.getSurvivalAlliNodeId());
        }
        
        if (ext != null) {
            user.setLoginIp(ext.getIp());
        }

        Building build = CityService.instance.getBuilding(userInfo, GlobalType.cityMajorCity.id());
        if (build == null) {
            user.setCityLevel(0);
        } else {
            user.setCityLevel(build.getLevel());
        }
        user.setRealX(userInfo.getRealX());
        user.setRealY(userInfo.getRealY());
        user.setIconBox(iconBox);
        user.setLastDailyRefreshTime(Time.nowLong());
        
        user.setLoginChannel(userInfo.getLoginChannel());
        user.setPi(userInfo.getPi());
        user.setDi("");
        if (ext != null && !StringUtil.isNullOrTrimEmpty(ext.getCurrentDeviceId())) {
            user.setDi(ext.getCurrentDeviceId());
        }
        UserPveInfo pveInfo = NpcService.instance.getUserPveInfo(userInfo);
        if (pveInfo == null) {
            user.setMonsterLevel(-1);
        } else {
            user.setMonsterLevel(pveInfo.getMonsterLevel());
        }
        user.setTitanSkinInfo(TitanService.instance.getTitanSkinBattleInfo(user.getId()));
        user.setDestroyIosState(userInfo.getDestroyIosState());
        UserPopularityNew popularity = PopularityService.instance.getCurrYearUserPopularityNew(user.getId());
        if(popularity != null) {
//            user.setSeasonId(PopularityManager.instance.getSeasonId(Time.nowLong()));
            user.setSeasonMthPopularity(PopularityService.instance.getUserSeasonMthPopularity(userInfo));
            user.setSeasonPopularity(PopularityService.instance.getUserSeasonPopularity(userInfo));
            user.setAnnualPopularity(popularity.getAnnualPopularity());
            user.setPopularityCD(popularity.getCd());
        }
    }

    public void refreshUser(long userId) {
        WorldUser user = getUserWrite(userId);
        fillData(user);
        LoggerService.debug("WorldUserManager.refreshUsser , id={}, allianceId = {}, context={}", userId, user != null ? user.getAllianceId() : 0,
                RequestContext.getCurrentContextName());
        user.update();
    }

    public Set<Long> getAllUserIds() {
        return Collections.unmodifiableSet(this.users.keySet());
    }

    public boolean isLocalUser(long userId) {
        return localUserIds.contains(userId);
    }

    public GameLanguage getLanguage(long userId) {
        WorldUser worldUser = this.users.get(userId);
        return worldUser != null ? worldUser.getLanguage() : GameLanguage.en_US;
    }

    private static final ConcurrentHashMap<Long, Long> CreateSessionTimeMap = new ConcurrentHashMap<Long, Long>();

    public void setOnline(long userId, IoSession session, boolean checkNewSession) {
        if (session != null) {
            WorldUser player = getUserWrite(userId);
            if (player.getSession() != session) {
                if (player.isLocalUser() && checkNewSession && ValveManager.instance.isOpenCheckSession()) {
                    // 利用ConcurrentHashMap的锁,解决首次向map里塞数据时并发问题,导致玩家可以执行两次相同的rpc
                    // Some attempted update operations on this map by other
                    // threads may be blocked while computation is in progress
                    CreateSessionTimeMap.compute(userId, (k, v) -> {
                        if (v != null) {
                            Assertion.isTrue(v + Time.Second <= Time.nowLong(), RPCErrorType.ErrorDataError, "user {} token create too much, maybe script", player.getId());
                        }
                        return Time.nowLong();
                    });

                }
                player.setOnline(session);
                player.update();
                if (player.isLocalUser()) {
                    session.setAttribute(ServerProtocol.key, userId);
                    onlineLocalUserIds.add(userId);
                }
                onlineUserIds.add(userId);
                LoggerService.debug("user {} online session {} localuser {}", userId, session.getId(), player.isLocalUser());
            }
        }
    }

    public boolean isOnline(long userId) {
        return onlineUserIds.contains(userId);

    }

    public void setOffline(long userId) {
        WorldUser user = getUserWrite(userId);

        IoSession session = user.getSession();
        user.setOffline();
        BattleService.instance.unwatchAllBattle(user.getId());
        user.update();
        onlineUserIds.remove(userId);
        onlineLocalUserIds.remove(userId);
        AlliBattleDataManager.instance.setAlliBattleOffline(userId);
        if (session == null) {
            LoggerService.debug("user {} offline no old session", new Object[] { userId });
        } else {
            LoggerService.debug("user {} offline session {}", new Object[] { userId, session.getId() });
        }
    }

    public List<Long> getAllOnlineUserIdList() {
        return Lists.newArrayList(onlineUserIds);
    }

    public List<Long> getAllOnlineLocalUserIdList() {
        return Lists.newArrayList(onlineLocalUserIds);
    }

    public long getAllianceId(long userId) {
        if (userId != UserInfo.ADMIN_USER && userId != UserInfo.NO_USER && userId != UserInfo.NPC_USER) {
            WorldUser w = getUserRead(userId);
            if (w != null)
                return w.getAllianceId();
        }
        return AllianceInfo.NO_ALLIANCE;
    }

    public boolean isInCaptcha(long id) {
        if (ConstantConfig.enable_captcha) {
            if (users.containsKey(id)) {
                WorldUser user = get(id);
                return user.isInCaptcha();
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public static WorldUserManager getInstance() {
        return WorldEntityManager.instance.getProcessor(WorldUser.class);
    }

    public void addLocalUser(long userId) {
        this.localUserIds.add(userId);
    }

    public void loadLocalUserIds() {
        List<Long> userIdList = GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList("select id from user_info", Long.class);
        for (Long userId : userIdList) {
            addLocalUser(userId);
        }
        // 优化服务器额外加载预加载本服部队所属玩家的WorldUser信息
        if (ValveManager.instance.isOptLoadUser()) {
            loadLocalTroopUserIds();
        }
    }

    /**
     * 启动时加载所有本服部队的WorldUser,逻辑与fillData中的方法保持一致
     */
    private void loadLocalTroopUserIds() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        // 
        List<Long> troopUserIds = dbTool.getJdbcTemplate().queryForList("select distinct user_id from " + TroopInfo.EntryName, Long.class);
        LoggerService.debug("testGetTime troopUserIds:{}", troopUserIds.size());
        if (troopUserIds.isEmpty()) {
            return;
        }
        long begin = Time.nowLong();
        String troopUserStr = GameUtility.convertListToString(troopUserIds);
        // UserInfo
        Map<Long, UserInfo> userMap = Maps.newHashMap();
        {
            List<UserInfo> list = dbTool.queryList("select * from " + UserInfo.EntryTableName + " where id in (" + troopUserStr + ")", UserInfo.class, new Object[] {});
            for (UserInfo userInfo : list) {
                userInfo.setFromServerId(ConstantConfig.server_id);
                userMap.put(userInfo.getId(), userInfo);
            }
        }
        // 战力
        Map<Long, Map> powerMap = Maps.newHashMap();
        {
            List<Map> list = dbTool.getList(
                    "select user_id as u, troop+building+academy_tech+defence+equip+pure+pet+badge+hero+zombie_gene+decorate as t, building as b from "
                            + UserPowerStatistic.EntryTableName + " where user_id in (" + troopUserStr + ")", new Object[] {});
            for (Map l : list) {
                powerMap.put(((Number) l.get("u")).longValue(), l);
            }
        }
        // VIP
        Map<Long, Map> vipMap = Maps.newHashMap();
        {
            List<Map> list = dbTool.getList("select user_id as u, level as l from " + UserVip.EntryTableName + " where user_id in (" + troopUserStr
                    + ")", new Object[] {});
            for (Map l : list) {
                vipMap.put(((Number) l.get("u")).longValue(), l);
            }
        }
        // 头像 头像框
        Map<Long, Map> iconMap = Maps.newHashMap();
        {
            List<Map> list = dbTool.getList("select user_id as u, sys_icon as s, cus_icon as c, icon_box as i from " + UserIcon.EntryTableName + " where user_id in (" + troopUserStr + ")",
                    new Object[] {});
            for (Map l : list) {
                iconMap.put(((Number) l.get("u")).longValue(), l);
            }
        }
        // 战斗统计信息
        Map<Long, Long> killMap = Maps.newHashMap();
        {
            List<Map> list = dbTool.getList("select user_id as u, kill_count as k from " + UserBattleStatistic.EntryTableName + " where user_id in (" + troopUserStr + ")", new Object[] {});
            for (Map l : list) {
                killMap.put(((Number) l.get("u")).longValue(), ((Number) l.get("k")).longValue());
            }
        }
        // UserInfoExt
        Map<Long, UserInfoExt> extMap = Maps.newHashMap();
        {
            List<UserInfoExt> list = dbTool.queryList("select * from " + UserInfoExt.EntryTableName + " where id in (" + troopUserStr + ")", UserInfoExt.class, new Object[] {});
            for (UserInfoExt l : list) {
                extMap.put(l.getId(), l);
            }
        }
        // 主城等级
        Map<Long, Integer> cityLvlMap = Maps.newHashMap();
        {
            List<Map> rows = dbTool.getList("select user_id as u, gid as g, level as l from " + Building.EntryTableName + " where user_id in (" + troopUserStr + ") and gid =?", new Object[] { GlobalType.cityMajorCity.id() });
            for (Map row : rows) {
                long uid = ((Number) row.get("u")).longValue();
                int gid = ((Number) row.get("g")).intValue();
                int lvl = ((Number) row.get("l")).intValue();
                if (gid == GlobalType.cityMajorCity.id()) {
                    cityLvlMap.put(uid, lvl);
                }
            }
        }

        Multimap<Long, CityBuff> buffMap = ArrayListMultimap.create();
        {
            List<CityBuff> cityBuffs = dbTool.queryList("select * from " + CityBuff.EntryTableName + " where user_id in (" + troopUserStr + ")", CityBuff.class, new Object[] {});
            for (CityBuff cityBuff : cityBuffs) {
                buffMap.put(cityBuff.getUserId(), cityBuff);
            }
        }
        // 泰坦皮肤
        Map<Long, List<Integer>> titanMap = Maps.newHashMap();
        {
            List<Map> rows = dbTool.getList("select user_id, type, wear_skin from " + new Titan().getEntryTableName() + " where user_id in (" + troopUserStr + ")", new Object[] {});
            for (Map row : rows) {
                titanMap.computeIfAbsent(((Number) row.get("user_id")).longValue(), v -> Lists.newArrayList())
                        .addAll(
                                Arrays.asList(
                                        ((Number) (row.get("type") == null ? 0 : row.get("type"))).intValue(),
                                        ((Number) (row.get("wear_skin") == null ? 0 : row.get("wear_skin"))).intValue()
                                )
                        );
            }
        }
        //
        // Multimap<Long, TitanSkin> petSkinMap = ArrayListMultimap.create();
        // {
        //     List<TitanSkin> list = dbTool.queryList("select * from " + new TitanSkin().getEntryTableName() + " where user_id in (" + troopUserStr + ")", TitanSkin.class, new Object[] {});
        //     for (TitanSkin l : list) {
        //         petSkinMap.put(l.getUserId(), l);
        //     }
        // }
        //
        Map<Long, Boolean> antiBotCaptchaMap = Maps.newHashMap();
        {
            String sql = "SELECT user_id , captcha_token FROM " + UserAntiBotCaptcha.EntryTableName + " WHERE user_id IN(" + troopUserStr + ")";
            List<Map> rows = dbTool.getList(sql, new Object[] {});
            for (Map row : rows) {
                long userId = ((Number) row.get("user_id")).longValue();
                boolean isInCaptcha = row.get("captcha_token") != null && !StringUtils.isEmpty(row.get("captcha_token").toString());
                antiBotCaptchaMap.put(userId, isInCaptcha);
            }
        }
        //
        Map<Long, Integer> pveInfoMap = Maps.newHashMap();
        {
            String sql = "SELECT user_id, monster_level FROM " + UserPveInfo.EntryTableName + " WHERE user_id IN(" + troopUserStr + ")";
            List<Map> rows = dbTool.getList(sql, new Object[] {});
            for (Map row : rows) {
                long userId = ((Number) row.get("user_id")).longValue();
                int monsterLevel = ((Number) row.get("monster_level")).intValue();
                pveInfoMap.put(userId, monsterLevel);
            }
        }
        Map<Long, UserPopularityNew> userPopularityNewMap = Maps.newHashMap();
        {
            String sql = "SELECT * FROM " + UserPopularityNew.EntryTableName + " WHERE user_id IN(" + troopUserStr + ") AND year_id = ?";
            int yearId = PopularityManager.instance.getYearId(Time.nowLong());
            List<UserPopularityNew> rows = dbTool.queryList(sql, UserPopularityNew.class, new Object[] {yearId});
            for (UserPopularityNew row : rows) {
                userPopularityNewMap.put(row.getUserId(), row);
            }
        }

        for (long userId : troopUserIds) {
            UserInfo userInfo = userMap.get(userId);
            if (userInfo == null) {
                continue;
            }
            WorldUser worldUser = new WorldUser();
            worldUser.setId(userId);
            worldUser.setName(userInfo.getName());
            worldUser.setAllianceId(userInfo.getAllianceId());
            worldUser.setCreateTime(userInfo.getCreateTime());
            worldUser.setPower(powerMap.containsKey(userId) ? ((Number) powerMap.get(userId).get("t")).intValue() : 0);
            worldUser.setCityNodeId(userInfo.getCityNodeId());
            worldUser.setLastSyncTime(userInfo.getLastSyncTime());
            worldUser.setLanguage(userInfo.getLanguage());
            worldUser.setLevel(userInfo.getLevel());
            worldUser.setVip(vipMap.containsKey(userId) ? ((Number) vipMap.get(userId).get("l")).intValue() : UserVip.NOT_OPEN);
            worldUser.setXp(userInfo.getXp());
            worldUser.setBuildingPower(powerMap.containsKey(userId) ? ((Number) powerMap.get(userId).get("b")).intValue() : 0);

            worldUser.setCustomIcon(iconMap.containsKey(userId) ? ((Number) iconMap.get(userId).get("c")).longValue() : UserIcon.NO_ICON);
            worldUser.setSystemIcon(iconMap.containsKey(userId) ? ((Number) iconMap.get(userId).get("s")).longValue() : UserIcon.SYS_ICON);

            worldUser.setKillCount(killMap.containsKey(userId) ? killMap.get(userId) : 0);

            worldUser.setSignature(extMap.containsKey(userId) ? extMap.get(userId).getSignature() : UserInfoExt.DefaultSignature);
            worldUser.setMilitaryLevel(userInfo.getMilitaryLevel());
            worldUser.setMilitaryXp(userInfo.getMilitaryXp());
            worldUser.setInCaptcha(antiBotCaptchaMap.getOrDefault(userId, false));

            worldUser.setChatEffect(0);
            worldUser.setCityEffect(0);
            worldUser.setCityDecorationEffect(0);
            worldUser.setTitleEffect(0);
            worldUser.setMarchEffect(0);
            worldUser.setFireworkEffect(0);
            int iconBox = iconMap.containsKey(userId) ? ((Number) iconMap.get(userId).get("i")).intValue() : 0;
            worldUser.setWeakCityBuff(null);
            worldUser.setDefendWeakCityBuff(null);
            Collection<CityBuff> buffs = buffMap.get(userId);
            for (CityBuff buff : buffs) {
                if (GlobalType.isChatSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                    worldUser.setChatEffect(buff.getGid());
                }
                if (GlobalType.isCitySkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                    worldUser.setCityEffect(buff.getGid());
                }
                if (GlobalType.isCityDecoration(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                    worldUser.setCityDecorationEffect(buff.getGid());
                }
                if (buff.getGid() == GlobalType.itemVipActive.id() && buff.isTakeEffect()) {
                    worldUser.setVipExpireTime(buff.getExpireTime());
                }
                if (GlobalType.isIconBoxSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                    iconBox = buff.getGid();
                }
                if (GlobalType.isTitleSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                    worldUser.setTitleEffect(buff.getGid());
                }
                if (GlobalType.isMarchSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                    worldUser.setMarchEffect(buff.getGid());
                }

                if (buff.getGid() == GlobalType.weak.id() && buff.isTakeEffect()) {
                    worldUser.setWeakCityBuff(ViewService.instance.createViewCityBuff2(buff));
                }
                if (buff.getGid() == GlobalType.defenceWeak.id() && buff.isTakeEffect()) {
                    worldUser.setDefendWeakCityBuff(ViewService.instance.createViewCityBuff2(buff));
                }
                if (GlobalType.isFireworkSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                    worldUser.setFireworkEffect(buff.getGid());
                }
            }
            worldUser.setFromServerId(userInfo.getFromServerId());
            worldUser.setJumpedCrossWar(userInfo.isJumpedCrossWar());
            worldUser.setJumpedServerId(userInfo.getJumpedServerId());
            worldUser.setJoinCrossWar(CrossKingdomWarFlagService.instance.isJoinCrossWar(userInfo.getId()));
            worldUser.setJumpedCityNodeId(userInfo.getJumpedCityNodeId());

            UserInfoExt ext = extMap.get(userId);
            if (ext == null || ext.getLegendWarId() == 0) {
                worldUser.setLegendWar(0);
                worldUser.setLegendWarX(0);
                worldUser.setLegendWarY(0);
            } else {
                worldUser.setLegendWar(ext.getLegendWarId());
                worldUser.setLegendWarX(ext.getLegendWarX());
                worldUser.setLegendWarY(ext.getLegendWarY());
            }

            if (ext == null || ext.getExpeditionWarId() == 0) {
                worldUser.setExpeditionWarId(0);
                worldUser.setExpeditionWarX(0);
                worldUser.setExpeditionWarY(0);
            } else {
                worldUser.setExpeditionWarId(ext.getExpeditionWarId());
                worldUser.setExpeditionWarX(ext.getExpeditionWarX());
                worldUser.setExpeditionWarY(ext.getExpeditionWarY());
            }
            if (ext == null || ext.getRoyalWarId() == 0 || !ext.isJoinRoyalWar()) {
                worldUser.setRoyalWarId(0);
                worldUser.setRoyalBattleField(0);
                worldUser.setRoyalWarX(0);
                worldUser.setRoyalWarY(0);
                worldUser.setJoinRoyalWar(false);
            } else {
                worldUser.setRoyalWarId(ext.getRoyalWarId());
                worldUser.setRoyalBattleField(ext.getRoyalBattleField());
                worldUser.setRoyalWarX(ext.getRoyalWarX());
                worldUser.setRoyalWarY(ext.getRoyalWarY());
                worldUser.setJoinRoyalWar(ext.isJoinRoyalWar());
            }
            if (ext == null || ext.getSurvivalWarId() == 0) {
                worldUser.setSurvivalWarId(0);
                worldUser.setSurvivalAlliNodeId(0);
            } else {
                worldUser.setSurvivalWarId(ext.getSurvivalWarId());
                worldUser.setSurvivalAlliNodeId(ext.getSurvivalAlliNodeId());
            }

            if (ext != null) {
                worldUser.setLoginIp(ext.getIp());
            }

            worldUser.setCityLevel(cityLvlMap.getOrDefault(userId, 0));
            worldUser.setRealX(userInfo.getRealX());
            worldUser.setRealY(userInfo.getRealY());
            worldUser.setIconBox(iconBox);
            worldUser.setLastDailyRefreshTime(Time.nowLong());

            worldUser.setLoginChannel(userInfo.getLoginChannel());
            worldUser.setPi(userInfo.getPi());
            worldUser.setDi("");
            if (ext != null && !StringUtil.isNullOrTrimEmpty(ext.getCurrentDeviceId())) {
                worldUser.setDi(ext.getCurrentDeviceId());
            }
            worldUser.setMonsterLevel(pveInfoMap.getOrDefault(userId, -1));
            worldUser.setTitanSkinInfo(titanMap.getOrDefault(userId, Lists.newArrayList()));
            worldUser.setDestroyIosState(userInfo.getDestroyIosState());
            UserPopularityNew popularity = userPopularityNewMap.get(userId);
            if (popularity != null) {
                worldUser.setSeasonMthPopularity(PopularityService.instance.getUserSeasonMthPopularity(userInfo));
                worldUser.setSeasonPopularity(PopularityService.instance.getUserSeasonPopularity(userInfo));
                worldUser.setAnnualPopularity(popularity.getAnnualPopularity());
                worldUser.setPopularityCD(popularity.getCd());
            }
            worldUser.create();
        }
        LoggerService.debug("loadLocalTroopUser. user count={} cost {}ms", troopUserIds.size(), Time.nowLong() - begin);
    }

    public List<Long> getAllLocalUsers() {
        return Lists.newArrayList(this.localUserIds);
    }

    public boolean exists(long userId) {
        return this.users.containsKey(userId);
    }
    
    public boolean hasBattleTroop(long... userIds) {
        List<Long> nodeIds = Lists.newArrayList();
        for (long uid : userIds) {
            UserInfo user = AccountService.instance.getUserInfo(uid);
            nodeIds.add(user.getCityNodeId());
        }
        MapNodeManager.getInstance().lockNodes(nodeIds.toArray(new Long[0]));
        for (long uid : userIds) {
            List<TroopInfo> troops = TroopService.instance.getTroopInfoList(uid);
            for (TroopInfo troop : troops) {
                if (troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack)
                    return true;
            }
        }
        return false;
    }

    public boolean hasTroops(long... userIds) {
        List<Long> nodeIds = Lists.newArrayList();
        for (long uid : userIds) {
            UserInfo user = AccountService.instance.getUserInfo(uid);
            nodeIds.add(user.getCityNodeId());
        }
        MapNodeManager.getInstance().lockNodes(nodeIds.toArray(new Long[0]));
        for (long uid : userIds) {
            List<TroopInfo> troops = TroopService.instance.getTroopInfoList(uid);
            if (troops != null && troops.size() > 0) {
                return true;
            }
        }
        return false;
    }

    public boolean isActiveUser(long userId) {
        WorldUser memberUser = WorldUserManager.getInstance().getUserRead(userId);
        return memberUser != null && memberUser.getLastSyncTime() * 1000L + 14L * Time.Day >= Time.nowLong();
    }

    public WorldUser getCrossForwardOptimizeUser(long userId) {
        return this.users.get(userId);
    }

    /**
     * 返回在线的WorldUser中联盟推荐使用的玩家相关信息
     * 
     * 注意一下算法需要便利所有的WorldUser，所以没用用getUserRead避免内存复制
     * 
     * @param minSyncTime
     * @return
     * 
     *         key: userId
     * 
     *         value: allianceId
     */
    public Map<Long, Long> getOnlineUserAllianceMap(int minSyncTime) {
        Map<Long, Long> m = new HashMap<Long, Long>();
        for (WorldUser user : this.users.values()) {
            if (user.hasAlliance() && user.getLastSyncTime() > minSyncTime && user.isLocalUser()) {
                m.put(user.getId(), user.getAllianceId());
            }
        }
        return m;
    }

    public void processLogin(UserInfo user) {
        if (user.isLocalUser() && !this.isLocalUser(user.getId())) {
            LoggerService.debug("find local user not in memory!user={}", user.getId());
            /*
             * 考虑场景
             * 
             * x从服A跳到服B，删除了服A内存里面的WorldUser和LocalUser
             * 
             * 因为某些操作（例如排行榜），服A又载入了x的WorldUser
             * 
             * 当x从B跳回A的时候，因为内存里面已经有了WorldUser，不会触发加入LocalUser操作
             * 
             * 所以需要在登录的时候做检查，增加一个主动刷新机制
             */
            this.refreshUser(user.getId());
            this.addLocalUser(user.getId());
        }
    }

    /**
     * 获取玩家登录IP，为了加速性能去掉了中间层的拷贝操作
     * 
     * @param userId
     * @return
     */
    public String getLoginIp(long userId) {
        WorldUser user = this.users.get(userId);
        return user != null ? user.getLoginIp() : null;
    }
}
