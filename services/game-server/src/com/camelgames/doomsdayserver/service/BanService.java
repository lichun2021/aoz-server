package com.camelgames.doomsdayserver.service;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BanChatType;
import com.camelgames.doomsdayserver.GameEnums.BanUserOperationType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GeoIp;
import com.camelgames.doomsdayserver.bean.BanUser;
import com.camelgames.doomsdayserver.bean.GlobalBanUser;
import com.camelgames.doomsdayserver.bean.SystemBanUser;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.rpc.RPCAction;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BanService {

    public static BanService instance;

    protected GameStorageManager storageManager;
    List<GlobalBanUser> globalBanList = new ArrayList<GlobalBanUser>();
    List<String> banSimCountryCodeList = new ArrayList<String>();

    final List<RPCAction> ignoreBanAction = Lists.newArrayList(RPCAction.login, RPCAction.createNewUser, RPCAction.getChAuthKey,
            RPCAction.getInviteList, RPCAction.relogin, RPCAction.unbinkChannel, RPCAction.sync, RPCAction.bindPhone,
            RPCAction.updateIosApn, RPCAction.updateGcmToken, RPCAction.updateUserIdfa, RPCAction.commitClientError,
            RPCAction.updateBanSim, RPCAction.updateAccount, RPCAction.createNewUser, RPCAction.getRecommendServer, RPCAction.doSafeCodeOp,
            RPCAction.updateGetuiToken);

    public BanService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(BanUser t) {
        this.storageManager.create(t);
    }

    public void delete(BanUser t) {
        this.storageManager.delete(t);
    }

    public void update(BanUser t) {
        this.storageManager.update(t);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    public List<BanUser> findBanUserList(long userId) {
        return this.storageManager.query(BanUser.class, userId);
    }

    public BanUser findBanUser(long userId, long banUserId) {
        List<BanUser> list = findBanUserList(userId);
        for (BanUser l : list) {
            if (l.getBanUserId() == banUserId) {
                return l;
            }
        }
        return null;
    }

    public List<Long> getBlackList(long userId) {
        List<Long> list = Lists.newArrayList();
        List<BanUser> banList = BanService.instance.findByOwnerId(BanUser.class, userId);
        for (BanUser ban : banList) {
            list.add(ban.getBanUserId());
        }
        return list;
    }

    public boolean inBlackList(long userId1, long userId2) {
        return getBlackList(userId1).contains(userId2);
    }

    public void ban(long userId, List<Long> blackList, List<Long> whiteList) {
        List<BanUser> banList = BanService.instance.findByOwnerId(BanUser.class, userId);

        Map<Long, BanUser> banMaps = Maps.newHashMap();
        for (BanUser ban : banList)
            banMaps.put(ban.getBanUserId(), ban);

        // 加入黑名单
        for (long uid : blackList) {
            if (banMaps.containsKey(uid))
                continue;
            BanUser ban = new BanUser();
            ban.setUserId(userId);
            ban.setBanUserId(uid);

            BanService.instance.create(ban);
        }
        // 解除黑名单
        for (long uid : whiteList) {
            BanUser ban = banMaps.get(uid);
            if (ban != null)
                BanService.instance.delete(ban);
        }
    }

    public void create(SystemBanUser t) {
        this.storageManager.create(t);
    }

    public void delete(SystemBanUser t) {
        this.storageManager.delete(t);
    }

    public void update(SystemBanUser t) {
        this.storageManager.update(t);
    }

    public List<SystemBanUser> getUserSystemBan(long userId) {
        return this.storageManager.query(SystemBanUser.class, userId);
    }

    public void SystemBanChat(long userId, int time, BanChatType chatType) {
        BanUserOperationType type = BanUserOperationType.banchat;
        List<SystemBanUser> list = getUserSystemBan(userId);
        for (SystemBanUser ban : list) {
            if (ban.getBanType() == type) {
                ban.setEndTime(time);
                ban.setChatType(chatType);
                this.update(ban);
                return;
            }
        }
        SystemBanUser banUser = new SystemBanUser();
        banUser.setBanType(type);
        banUser.setEndTime(time);
        banUser.setUserId(userId);
        banUser.setChatType(chatType);
        this.create(banUser);
    }

    public void SystemUnBanChat(long userId, int time) {
        List<SystemBanUser> list = getUserSystemBan(userId);
        for (SystemBanUser ban : list) {
            if (ban.getBanType() == BanUserOperationType.banchat) {
                this.delete(ban);
            }
        }

    }

    public boolean isBanUserId(long userId) {
        GlobalBanUser banUser = getBanUser(userId);
        if (banUser != null && (banUser.getEndTime() > Time.nowInt() || banUser.getEndTime() == 0)) {
            return true;
        } else {
            return false;
        }
    }

    public GlobalBanUser getBanUser(long userId) {
        try {
            for (GlobalBanUser banUser : globalBanList) {
                if (banUser.getBanType() == BanUserOperationType.banuser) {
                    if (banUser.getUserId() == userId) {
                        return banUser;
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.debug("check is banUser id error.", e);
        }
        return null;
    }

    public GlobalBanUser getBanUserByDeviceOrIp(String deviceId, String ip) {
        for (GlobalBanUser banUser : globalBanList) {
            if (banUser.getBanType() == BanUserOperationType.banuser) {
                if (!StringUtils.isEmpty(ip) && banUser.isBanIp(ip)) {
                    LoggerService.debug("chech ip={} is ban", ip);
                    return banUser;
                }
                if (!StringUtils.isEmpty(deviceId) && banUser.isBanDeviceId(deviceId)) {
                    LoggerService.debug("chech deviceId={} is ban", deviceId);
                    return banUser;
                }
            }
        }

        return null;
    }

    public boolean isSystemBanChat(UserInfo user, BanChatType chatType) {
        if (user == null) {
            return true;
        }
        for (GlobalBanUser banUser : globalBanList) {
            if (banUser.isBanChat(user, chatType)) {
                return true;
            }
        }
        List<SystemBanUser> list = getUserSystemBan(user.getId());
        for (SystemBanUser ban : list) {
            if (ban.getBanType() == BanUserOperationType.banchat) {
                if (ban.getChatType() == BanChatType.All || ban.getChatType() == chatType) {
                    if (ban.getEndTime() > Time.nowInt() || ban.getEndTime() == 0) {
                        return true;
                    } else {
                        this.delete(ban);
                        return false;
                    }
                }
            }
        }
        return false;

    }

    public SystemBanUser findBanChat(long userId) {
        List<SystemBanUser> list = getUserSystemBan(userId);
        for (SystemBanUser ban : list) {
            if (ban.getBanType() == BanUserOperationType.banchat) {
                return ban;
            }
        }
        return null;
    }

    public boolean isBanChatForver(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        for (GlobalBanUser ban : globalBanList) {
            if (ban.isBanChatForver(user)) {
                return true;
            }
        }
        SystemBanUser sysBan = BanService.instance.findBanChat(userId);
        return sysBan != null && sysBan.getChatType() == BanChatType.All && sysBan.getEndTime() == 0;
    }

    public int getBanChatEndTime(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        for (GlobalBanUser ban : globalBanList) {
            if (ban.isBanChat(user)) {
                return ban.getEndTime();
            }
        }
        SystemBanUser sysBan = BanService.instance.findBanChat(userId);
        return sysBan != null ? sysBan.getEndTime() : 0;
    }

    public BanChatType getBanChatType(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        for (GlobalBanUser ban : globalBanList) {
            if (ban.isBanChat(user)) {
                return ban.getChatType();
            }
        }
        SystemBanUser sysBan = BanService.instance.findBanChat(userId);
        return sysBan != null ? sysBan.getChatType() : BanChatType.none;
    }

    @SuppressWarnings("unchecked")
    public void loadAllBanUser() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        String sql = "select * from ban_user where ip is not null or device_id is not null or server_id = ?";
        List<GlobalBanUser> list = (List<GlobalBanUser>) dbTool.getJdbcTemplate().query(sql, new Object[] { ConstantConfig.server_id }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<GlobalBanUser> resList = Lists.newArrayList();
                while (rs.next()) {
                    GlobalBanUser banUser = new GlobalBanUser();
                    banUser.processRow(rs);
                    resList.add(banUser);
                }
                return resList;
            }
        });
        globalBanList = list;
        LoggerService.debug("load all ban_user success count={}", globalBanList.size());
    }

    public void loadAllBanSimCountry() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        String sql = "select * from ban_sim_country ";
        List<String> list = (List<String>) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<String> resList = Lists.newArrayList();
                while (rs.next()) {
                    String countryCode = rs.getString("country_code");
                    resList.add(countryCode);
                }
                return resList;
            }
        });
        banSimCountryCodeList = list;
        LoggerService.debug("load all ban_sim_country success count={}", banSimCountryCodeList.size());
    }

    public boolean banSim(UserInfo user) {
        String ip = AccountExtService.instance.getUserIp(user.getId());
        for (String code : banSimCountryCodeList) {
            if (code.equalsIgnoreCase("ALL")) {
                return true;
            }
            if (StringUtils.equalsIgnoreCase(code, user.getCountryCode()) || GeoIp.instance.isFromCountry(ip, code)) {
                return true;
            }
        }

        //        if (AccountService.instance.isCNUser(user.getId())) {
        //            return true;
        //        }
        //        String[] codes = new String[] { "CN", "TW", "HK", "KR", "VN" };
        //        for (String code : codes) {
        //            if (StringUtils.equalsIgnoreCase(code, user.getCountryCode()) || GeoIp.instance.isFromCountry(ip, code)) {
        //                return true;
        //            }
        //        }
        return false;
    }

    public List<GlobalBanUser> getGlobalBanList() {
        return globalBanList;
    }

    public List<Long> getBanUserIdList() {
        List<Long> ids = new ArrayList<Long>();
        for (GlobalBanUser user : globalBanList) {
            if (user.getBanType() == BanUserOperationType.banuser && (user.getEndTime() > Time.nowInt() || user.getEndTime() == 0)) {
                ids.add(user.getUserId());
            }
        }
        return ids;
    }
    
    public List<Long> getForeverBanUserIdList(){
    	 List<Long> ids = new ArrayList<Long>();
         for (GlobalBanUser user : globalBanList) {
             if (user.getBanType() == BanUserOperationType.banuser && user.getEndTime() == 0) {
                 ids.add(user.getUserId());
             }
         }
         return ids;
    }

    public void setGlobalBanList(List<GlobalBanUser> globalBanList) {
        this.globalBanList = globalBanList;
    }

    public boolean isIgnoreAction(int actionId) {
        RPCAction action = IdEnum.get(RPCAction.class, actionId);
        return this.ignoreBanAction.contains(action);
    }

    public void addGlobalBanForBot(long userId, String userName, int serverId) {
        String banName = "扫描地图自动封禁_" + userName;
        addGlobalBanForBot(userId, serverId, banName);
    }

    public void addGlobalBanForBot(long userId, int serverId, String reason) {
        if (this.isBanUserId(userId)) {
            LoggerService.debug("BanService.addGlobalBanForBot user {} is already ban!", userId);
        } else {
            GlobalBanUser banUser = new GlobalBanUser();
            banUser.setUserId(userId);
            banUser.setBanType(BanUserOperationType.banuser);
            banUser.setEndTime(0);
            int time = Time.nowInt();
            int banChatType = -1;
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            dbTool.getJdbcTemplate().update(
                    "INSERT INTO `ban_user` (`user_id`, `ban_type`, `end_time`, `name`, `server_id`, `ban_chat_type`, `time`) VALUES (?,?, ?, ?, ?, ?, ?)",
                    new Object[] { userId, banUser.getBanType().id(), banUser.getEndTime(), reason, serverId, banChatType, time });
            synchronized (this.globalBanList) {
                this.globalBanList.add(banUser);
            }
        }
    }
}
