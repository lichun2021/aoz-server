package com.camelgames.doomsdayserver.sso.service;

import com.camelgames.Assertion;
import com.camelgames.ChannelUtil;
import com.camelgames.doomsdayserver.sso.Bootstrap;
import com.camelgames.doomsdayserver.sso.ConstantConfig;
import com.camelgames.doomsdayserver.sso.bean.AllianceInfo;
import com.camelgames.doomsdayserver.sso.bean.CBundleError;
import com.camelgames.doomsdayserver.sso.bean.ChannelGroupConfig;
import com.camelgames.doomsdayserver.sso.bean.DouyinUserSms;
import com.camelgames.doomsdayserver.sso.bean.FbBindChannel;
import com.camelgames.doomsdayserver.sso.bean.IDCardOnline;
import com.camelgames.doomsdayserver.sso.bean.IPV6User;
import com.camelgames.doomsdayserver.sso.bean.InheritBindIdCard;
import com.camelgames.doomsdayserver.sso.bean.MergeRealmSms;
import com.camelgames.doomsdayserver.sso.bean.NewlyIncreasedUser;
import com.camelgames.doomsdayserver.sso.bean.PushToken;
import com.camelgames.doomsdayserver.sso.bean.SSOCreateUser;
import com.camelgames.doomsdayserver.sso.bean.ServerInfo;
import com.camelgames.doomsdayserver.sso.bean.UserAccessSSO;
import com.camelgames.doomsdayserver.sso.bean.UserAccount;
import com.camelgames.doomsdayserver.sso.bean.UserAccountSms;
import com.camelgames.doomsdayserver.sso.bean.UserBindChannel;
import com.camelgames.doomsdayserver.sso.bean.UserBindIdCard;
import com.camelgames.doomsdayserver.sso.bean.UserBindVNIdCard;
import com.camelgames.doomsdayserver.sso.bean.UserCleanLuaTable;
import com.camelgames.doomsdayserver.sso.bean.UserGamePoint;
import com.camelgames.doomsdayserver.sso.bean.UserIncreasedChannel;
import com.camelgames.doomsdayserver.sso.bean.UserPCToken;
import com.camelgames.messages.view.ViewBindChannel;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.RamCache;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.FileConfig;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.camelgames.tools.checkout.Base64;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.io.IOUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class AccountService {
    JdbcDBTool dbTool;
    public static AccountService instance;
    long taiqiLoginApiCheckTime = 0;
    long taiqiLoginApiInvalidTime = 0;
    AtomicInteger taiqiLoginApiErrorCount = new AtomicInteger(0);
    Map<Long, Long> lastGetServerListTimeMap = new ConcurrentHashMap<Long, Long>();
    String currentTaiqiRemoteUrl;
    RamCache userLastServerUrlCache = new RamCache();
    public static final IDCardOnline idcardOnline = new IDCardOnline();
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    public AccountService() {
        instance = this;
    }

    public class RemoveExpireSmsTask implements Runnable {

        @Override
        public void run() {
            if (!Bootstrap.isStarted()) {
                return;
            }
            deleteExpireDouyinUserSms();
        }
    }

    public void init() {
        executor.scheduleWithFixedDelay(new RemoveExpireSmsTask(), 1, 5, TimeUnit.MINUTES);
    }

    public UserAccount getUserAccountByAuthKey(String authKey) {
        List<UserAccount> result = dbTool.findBy(UserAccount.class, "auth_key", authKey);
        if (result.size() > 0) {
            return result.get(0);
        } else {
            return null;
        }
    }

    public UserAccount getUserAccountByUserName(String userName) {
        List<UserAccount> result = dbTool.findBy(UserAccount.class, "name", userName);
        if (result.size() > 0) {
            return result.get(0);
        } else {
            return null;
        }
    }

    public UserAccount getUserAccountByTaiqiUserId(String taiqiUserId) {
        List<UserAccount> result = dbTool.queryList("select a.* from user_account a, taiqi_user b where a.id = b.user_id and b.taiqi_user_id = ?", UserAccount.class, new Object[] { taiqiUserId });
        if (result.size() > 0) {
            return result.get(0);
        } else {
            return null;
        }
    }

    @Deprecated
    public Map<Integer,UserAccount> getUserAccountListByTaiqiUserId(String taiqiUserId) {
        List<UserAccount> result = new ArrayList<UserAccount>();
        result = dbTool.queryList("select u.* from user_account u where u.id in (select t.user_id from taiqi_user_chn t where t.taiqi_user_id = ?);", UserAccount.class, new Object[] { taiqiUserId });
        Map<Integer,UserAccount> userAcoountMap = Maps.newHashMap();
        for(UserAccount userAccount:result){
            userAcoountMap.put(userAccount.getServerId(), userAccount);
        }
        return userAcoountMap;
    }
    
    /**
     * 返回玩家Map, key是玩家本服或者第一次合服时候的服务器ID，这个只在泰奇服才有意义
     * 
     * @param taiqiUserId
     * @return
     */
    public Map<Integer, UserAccount> getTaiqiOriginalServerUserMap(String taiqiUserId) {
        List<UserAccount> result = new ArrayList<UserAccount>();
        result = dbTool.queryList("select u.* from user_account u where u.id in (select t.user_id from taiqi_user_chn t where t.taiqi_user_id = ?);",
                UserAccount.class, new Object[] { taiqiUserId });
        if (result.size() == 0) {
            return new HashMap<>();
        }

        final Map<Long, Integer> userServerMap = Maps.newHashMap();
        List<Long> userIdList = Lists.newArrayList();
        for (UserAccount u: result) {
            userIdList.add(u.getId());
        }
        dbTool.getJdbcTemplate().query("select user_id,from_server_id from user_merge_history where user_id in (" + StringUtils.join(userIdList, ",") + ") order by merge_time", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    long userId = rs.getLong("user_id");
                    int fromServerId = rs.getInt("from_server_id");
                            if (!userServerMap.containsKey(userId)) { //只看最老的一条记录
                                userServerMap.put(userId, fromServerId);
                    }
                }
                return null;
            }
                });
        
        Map<Integer, UserAccount> userAccountMap = Maps.newHashMap();
        for (UserAccount u: result) {
            Integer originalServerId = userServerMap.get(u.getId());
            int serverId = originalServerId == null?u.getServerId(): originalServerId.intValue();
            userAccountMap.put(serverId, u);
        }
        return userAccountMap;
    }

    public boolean isBlockName(String userName) {
        int count = dbTool.getJdbcTemplate().queryForInt("select count(1) from block_name where name = ? ", new Object[] { userName });
        return count > 0;
    }

    public int getUserAccountCountByDeviceId(String deviceId) {
        List<UserAccount> result = dbTool.findBy(UserAccount.class, "device_id", deviceId);
        return result.size();
    }

    public int findDeviceDma(String deviceId) {
        if (StringUtils.isEmpty(deviceId)) {
            return -1;
        }
        return (int) dbTool.getJdbcTemplate().query("select is_agree from device_dma where device_id=?", new Object[] { deviceId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                int isAgree = -1;
                while (rs.next()) {
                    isAgree = rs.getInt("is_agree");
                }
                return isAgree;
            }
        });
    }

    public UserAccount getUserAccountByDeviceId(String deviceId, String requestChannel) {
        if (WhitelistService.instance.isBadIdfa(deviceId)) {
            return null;
        }

        List<UserAccount> result = dbTool.findBy(UserAccount.class, "device_id", deviceId);
        Collections.sort(result, new Comparator<UserAccount>() {
            public int compare(UserAccount a, UserAccount b) {
                if (a.getLastLoginTime() > b.getLastLoginTime()) {
                    return -1;
                } else if (a.getLastLoginTime() < b.getLastLoginTime()) {
                    return 1;
                } else {
                    return 0;
                }
            }
        });
        boolean isRequestCNGoogleClient = ChannelUtil.isCNGoogleClient(requestChannel);
        for (UserAccount account : result) {
            boolean isUserCNGoogleClient = ChannelUtil.isCNGoogleClient(account.getChannel());
            if (isRequestCNGoogleClient == isUserCNGoogleClient) { //大陆的包无法通过deviceId找非大陆的用户，非大陆包也无法通过deviceId找大陆的用户
                return account;
            }
        }
        return null;
    }

    public List<UserAccount> getUserAccountsByDeviceId(String deviceId) {
        List<UserAccount> result = dbTool.findBy(UserAccount.class, "device_id", deviceId);
        return result;
    }

    public List<ViewUserSimple> searchUser(String keyword, int startNum) {
        List<ViewUserSimple> result = (List<ViewUserSimple>) dbTool.getJdbcTemplate().query(
                "select a.id, a.name, a.server_id, b.short_name, a.system_icon, a.custom_icon, a.alliance_id from user_account a, alliance_info b where a.alliance_id = b.id and a.name like '"
                        + keyword.replaceAll(" ", "") + "%' limit " + startNum + ",10", new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<ViewUserSimple> ret = new ArrayList<ViewUserSimple>();
                        while (rs.next()) {
                            ViewUserSimple info = new ViewUserSimple();
                            info.allianceShortName = rs.getString("short_name");
                            info.icon = rs.getLong("system_icon");
                            info.customIcon = rs.getLong("custom_icon");
                            info.icon = rs.getLong("system_icon");
                            info.id = rs.getLong("id");
                            info.name = rs.getString("name");
                            info.allianceId = rs.getLong("alliance_id");
                            info.serverId = rs.getInt("server_id");
                        }
                        return ret;
                    }
                });
        return result;
    }

    public ViewUserSimple createUserView(UserAccount account) {
        ViewUserSimple view = new ViewUserSimple();
        view.id = account.getId();
        view.name = account.getName();
        if (account.hasAlliance()) {
            AllianceInfo allianceInfo = AccountService.instance.getAlliance(account.getAllianceId());
            if (allianceInfo != null) {
                view.allianceId = account.getAllianceId();
                view.allianceShortName = allianceInfo.getShortName();
            }
        }
        view.channel = account.getChannel();
        view.icon = account.getSystemIcon();
        view.customIcon = account.getCustomIcon();
        view.cityLevel = account.getCityLevel();
        view.serverId = account.getServerId();
        view.bindChannels = getBindChannelsView(account.getId());
        //更新时新老版本兼容
        if (view.bindChannels.size() > 0) {
            view.bindChannel = view.bindChannels.get(0).channel;
            view.channelUId = view.bindChannels.get(0).channelUserId;
        }

        return view;
    }

    public UserAccount getUserAccount(long userId) {
        return dbTool.get(UserAccount.class, userId);
    }

    public boolean uniqueName(String name) {
        List<UserAccount> users = dbTool.findBy(UserAccount.class, new String[] { "name" }, new Object[] { name });
        return users.size() == 0;
    }

    public boolean isCNDefaultName(int serverId, String channel) {
        return StringUtils.equals(channel, "camel_banshu");
    }
    
    public boolean isCNClient(String channel){
        return isCNGoogleClient(channel) || isCNIOSClient(channel) || StringUtils.equals(channel, "camel_banshu"); //不直接用isBanShuClient的原因是因为版署函数包括了camel_google_dev,历史遗留的一些问题
    }

    public boolean isCNIOSClient(String channel) {
        return ChannelUtil.isCNIOSClient(channel);
    }

    public boolean isCNGoogleClient(String channel) {
        return ChannelUtil.isCNGoogleClient(channel);
    }

    public UserAccount createAccount(int serverId, String deviceId, String channel, String ip) {
        UserAccount account = new UserAccount();
        String authKey = UUID.randomUUID().toString();
        account.setAuthKey(authKey);
        account.setServerId(serverId);
        account.setChannel(channel);
        account.setRegisterDeviceId(deviceId);
        account.setRegisterChannel(channel);
        account.setRegisterTime(Time.nowLong());
        String ipCountry = GeoIp.instance.getCountryCode(ip);
        if (ipCountry == null) {
            ipCountry = "UNKNOWN";
        }
        account.setRegisterIpCountry(ipCountry);
        account.setRegisterIp(ip);
        dbTool.save(account);
        String defaultName = isCNClient(channel) ? "指挥官" + account.getId() : ServerUtility.createDefaultUserName(account.getId());
        account.setName(defaultName);
        dbTool.update(account);
        this.saveUserIncreasedChannel(account.getId(), channel);
        this.saveUserAccountExt(account.getId());
        return account;
    }

    private void saveUserAccountExt(long id) {
        try {
            dbTool.getJdbcTemplate().update("INSERT INTO `user_account_ext` (`user_id`, `level2_timestamp`, `level2_costtime`, "+
                    "`level3_timestamp`, `level3_costtime`, `level4_timestamp`, `level4_costtime`, `level5_timestamp`, `level5_costtime`,"+
                    " `level6_timestamp`, `level6_costtime`, `level7_timestamp`, `level7_costtime`, `level8_timestamp`, `level8_costtime`,"+
                    " `level9_timestamp`, `level9_costtime`, `level10_timestamp`, `level10_costtime`) "+
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?,?);",
                    new Object[] { id, 0, 0, 0, 0 , 0, 0 , 0, 0, 0, 0, 0, 0, 0 , 0, 0 , 0, 0, 0});
        } catch (Exception e) {
            LoggerService.error("save user account ext error!", e);
        }

    }

    public AllianceInfo getAlliance(long allianceId) {
        return dbTool.get(AllianceInfo.class, allianceId);
    }

    public AllianceInfo createAlliance(int serverId, String shortName) {
        AllianceInfo allianceInfo = new AllianceInfo();
        allianceInfo.setServerId(serverId);
        allianceInfo.setShortName(shortName);
        dbTool.save(allianceInfo);
        return allianceInfo;
    }

    public void createCBundleError(String ip, String channel, String deviceId, String deviceModel, String clientVersion, String errorText, Integer type, String logUserId) {
        CBundleError error = new CBundleError();
        int timestamp = Time.nowInt();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateString = sdf.format(new Date(timestamp * Time.Second));
        error.setIp(ip);
        String countryCode = GeoIp.instance.getCountryCode(ip);
        error.setCountryCode(countryCode);
        error.setChannel(channel);
        error.setDeviceId(deviceId);
        error.setDeviceModel(deviceModel);
        error.setClientVersion(clientVersion);
        error.setErrorText(errorText);
        error.setTimestamp(timestamp);
        error.setDateId(dateString);
        error.setType(type != null ? type : 0);
        error.setLogUserId(Strings.isNullOrEmpty(logUserId) ? 0: Long.valueOf(logUserId));
        dbTool.save(error);
    }

    public void updateAlliance(long allianceId, String shortName) {
        AllianceInfo allianceInfo = dbTool.get(AllianceInfo.class, allianceId);
        allianceInfo.setShortName(shortName);
        dbTool.update(allianceInfo);
    }

    public void updateAccount(UserAccount account) {
        dbTool.update(account);
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public void exchangeAuth(long id, long id2) {
        UserAccount account1 = AccountService.instance.getUserAccount(id);
        UserAccount account2 = AccountService.instance.getUserAccount(id2);
        dbTool.getJdbcTemplate().update("update user_account set auth_key = ? where id = ?", new Object[] { UUID.randomUUID().toString(), id2 });
        dbTool.getJdbcTemplate().update("update user_account set auth_key = ? where id = ?", new Object[] { account2.getAuthKey(), id });
        dbTool.getJdbcTemplate().update("update user_account set auth_key = ? where id = ?", new Object[] { account1.getAuthKey(), id2 });
    }

    @SuppressWarnings("unchecked")
    public boolean isReviewPop(String deviceId) {
        boolean reviewPop = false;
        List<Boolean> reviews = (List<Boolean>) dbTool.getJdbcTemplate().query(String.format("select review_pop from user_account where device_id='%s';", deviceId), new Object[] {},
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException {
                        List<Boolean> list = Lists.newArrayList();
                        while (rs.next()) {
                            list.add(rs.getBoolean("review_pop"));
                        }
                        return list;
                    }
                });
        for (boolean review : reviews) {
            reviewPop = review ? review : reviewPop;
        }
        return reviewPop;
    }

    public void updateReviewPop(long userId) {
        dbTool.getJdbcTemplate().update("update user_account set review_pop=1 where id=" + userId, new Object[] {});
    }

    public UserAccount getUserAccountByIdfa(String idfa, String requestChannel) {
    	if (WhitelistService.instance.isBadIdfa(idfa)) {
            return null;
        }
        if (ChannelUtil.equalsChannel(ChannelUtil.camel_ios_cn, requestChannel)) { //中文包关掉根据iOS IDFA的用户找回
            return null;
        }
        Long userId = (Long) dbTool.getJdbcTemplate().query("select user_id from user_idfa where idfa = ? ", new Object[] { idfa }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getLong("user_id");
                } else {
                    return null;
                }
            }
        });
        if (userId != null) {
            return this.getUserAccount(userId);
        } else {
            return null;
        }
    }

    public boolean hasDeviceDMA(String deviceId) {
        if (deviceId == null) {
            return false;
        }
        String sql = "select count(*) from device_dma where device_id=?";
        int count = this.dbTool.getJdbcTemplate().queryForInt(sql, new Object[] { deviceId });
        return count > 0;
    }

    public UserAccount getUserAccountByOaid(String oaid, String requestChannel) {
        if (!ChannelUtil.equalsChannel(ChannelUtil.camel_google_cn_tiktok, requestChannel)) {
            return null;
        }
        Long userId = (Long) dbTool.getJdbcTemplate().query("select user_id from user_oaid where oaid = ? ", new Object[] { oaid }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getLong("user_id");
                } else {
                    return null;
                }
            }
        });
        if (userId != null) {
            return this.getUserAccount(userId);
        } else {
            return null;
        }
    }

    public String getUserAccountIdfa(long userId) {
        String userIdfa = (String) dbTool.getJdbcTemplate().query("select idfa from user_idfa where user_id= ? ", new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getString("idfa");
                } else {
                    return null;
                }
            }
        });
        return userIdfa;
    }

    public List<UserAccount> getUserAccountsByIdfa(String idfa) {
        List<UserAccount> users = (List<UserAccount>) dbTool.getJdbcTemplate().query("select user_id from user_idfa where idfa = ? ", new Object[] { idfa }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<UserAccount> users = new ArrayList<UserAccount>();
                while (rs.next()) {
                    UserAccount account = getUserAccount(rs.getLong("user_id"));
                    if (account != null) {
                        users.add(account);
                    }
                }
                return users;
            }
        });
        return users;
    }

    public void updateDeviceDMA(String deviceId, boolean agree) {
        if (StringUtils.isEmpty(deviceId)) {
            return;
        }
        if (hasDeviceDMA(deviceId)) {
            dbTool.getJdbcTemplate().update("update device_dma set is_agree=? where device_id=?", new Object[] { agree ? 1 : 0, deviceId });
        } else {
            dbTool.getJdbcTemplate().update("insert device_dma (device_id, is_agree) value(?,?)", new Object[] { deviceId, agree ? 1 : 0 });
        }
    }

    public void updateIdfa(long userId, String idfa) {
        String userIdfa = (String) dbTool.getJdbcTemplate().query("select idfa from user_idfa where user_id= ? ", new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getString("idfa");
                } else {
                    return null;
                }
            }
        });

        if (!StringUtils.isEmpty(idfa) && !StringUtils.equals(userIdfa, idfa)) {
            if (StringUtils.isEmpty(userIdfa)) {
                dbTool.getJdbcTemplate().update("insert user_idfa (user_id, idfa) value(?,?)", new Object[] { userId, idfa });
            } else {
                dbTool.getJdbcTemplate().update("update user_idfa set idfa=? where user_id=?", new Object[] { idfa, userId });
            }
        }
    }

    public void updateOaid(long userId, String oaid) {
        String userOaid = (String) dbTool.getJdbcTemplate().query("select oaid from user_oaid where user_id= ? ", new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getString("oaid");
                } else {
                    return null;
                }
            }
        });

        if (!StringUtils.isEmpty(oaid) && !StringUtils.equals(userOaid, oaid)) {
            if (StringUtils.isEmpty(userOaid)) {
                dbTool.getJdbcTemplate().update("insert user_idfa (user_id, oaid) value(?,?)", new Object[] { userId, oaid });
            } else {
                dbTool.getJdbcTemplate().update("update user_idfa set oaid=? where user_id=?", new Object[] { oaid, userId });
            }
        }
    }

    public static void main(String[] argv) throws Exception {
        try {
            String taiqiUserId = "";
            String channelAction = "test";
            String otherUserId = "10001f0:41:c8:7c:ea:2999001251130428";
            String token = "abc01f0:41:c8:7c:ea:2999001251130428";
            String extInfo = "_#f0:41:c8:7c:ea:2999001251130428";
            String channelId = "10000";

            String cpId = "45";
            String appId = "1000172";
            
            String remoteUrl = "http://testweb.taiqigame.com/upay_sdk/";
            remoteUrl += "channel/" + channelAction + "/checkLogin";
            URL url = new URL(remoteUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setDoOutput(true);
            int timeout = 2000 + (1000 * (3 - Math.min(2, 5)));
            conn.setConnectTimeout(timeout);
            conn.setReadTimeout(timeout);
            conn.setRequestProperty("Connection", "close");
            conn.setRequestMethod("POST");
            String params = String.format("userId=%s&token=%s&cpId=%s&appId=%s&channelId=%s&extInfo=%s", URLEncoder.encode(otherUserId, "utf-8"), URLEncoder.encode(token, "utf-8"), URLEncoder.encode(
                    cpId, "utf-8"), URLEncoder.encode(appId, "utf-8"), URLEncoder.encode(channelId, "utf-8"), URLEncoder.encode(extInfo, "utf-8"));
            LoggerService.debug("taiqi login, to taiqi server param:" + params + " timeout:" + timeout);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.connect();
            OutputStream out = conn.getOutputStream();
            IOUtil.copy(params.getBytes(StandardCharsets.UTF_8), out);
            out.close();
            InputStream is = conn.getInputStream();
            byte[] buff = IOUtil.toByteArray(is);
            is.close();
            conn.disconnect();
            String resp = new String(buff, StandardCharsets.UTF_8);
            LoggerService.debug(String.format("taiqi login request, url=%s, param=%s", remoteUrl, params));
            Map map = JsonUtils.fromStringToMap(resp);
            String respCode = (String) map.get("respCode");
            if ("200".equals(respCode)) {
                taiqiUserId =  map.get("userId").toString();
            } 
        } catch (SocketTimeoutException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
        }
    }
    public String getTaiqiUserId(String taiqiTokenData) {
        String taiqiLoginUrl="";
        long logtimeout = 0;
    	try {
            synchronized (this) {
                long currentTime = Time.nowLong() / (5 * Time.Minute);
                if (currentTime != taiqiLoginApiCheckTime) {
                    taiqiLoginApiCheckTime = currentTime;
                    taiqiLoginApiErrorCount.set(0);
                    LoggerService.debug("reset taiqi login error counter");
                }
                int currentError = taiqiLoginApiErrorCount.get();
                LoggerService.debug("current " + currentError + " taiqi login error.");
                if (currentError > Bootstrap.getMaxRequestThreadCount() / 2) {
                    taiqiLoginApiErrorCount.set(0);
                    taiqiLoginApiInvalidTime = Time.nowLong() + Time.Second * 5;
                    changeCurrentTaiqiRemoteUrl();
                }
                if (taiqiLoginApiInvalidTime > Time.nowLong()) {
                    throw new RuntimeException("too many taiqi login error, " + currentError);
                }
            }
            String taiqiToken = new String(Base64.decode(taiqiTokenData), StandardCharsets.UTF_8);
            Map data = JsonUtils.fromStringToMap(taiqiToken);
            String channelAction = data.get("cat").toString();
            String otherUserId = data.get("uid").toString();
            String token = data.get("utk").toString();
            String extInfo = data.get("cei").toString();
            String channelId = data.get("cid").toString();

            String cpId = ConstantConfig.taiqi_cpid;
            String appId = ConstantConfig.taiqi_appid;
            if (this.currentTaiqiRemoteUrl == null) {
                changeCurrentTaiqiRemoteUrl();
            }
            String remoteUrl = this.currentTaiqiRemoteUrl;
            if (!remoteUrl.endsWith("/")) {
                remoteUrl += "/";
            }
            remoteUrl += "channel/" + channelAction + "/checkLogin";
            URL url = new URL(remoteUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setDoOutput(true);
            int timeout = 2000 + (1000 * (3 - Math.min(2, taiqiLoginApiErrorCount.get() / 5)));
            logtimeout = timeout;
            conn.setConnectTimeout(timeout);
            conn.setReadTimeout(timeout);
            conn.setRequestProperty("Connection", "close");
            conn.setRequestMethod("POST");
            String params = String.format("userId=%s&token=%s&cpId=%s&appId=%s&channelId=%s&extInfo=%s", URLEncoder.encode(otherUserId, "utf-8"), URLEncoder.encode(token, "utf-8"), URLEncoder.encode(
                    cpId, "utf-8"), URLEncoder.encode(appId, "utf-8"), URLEncoder.encode(channelId, "utf-8"), URLEncoder.encode(extInfo, "utf-8"));
            LoggerService.debug("taiqi login, to taiqi server param:" + params + " timeout:" + timeout);
            taiqiLoginUrl= url +"?"+ params + "&" + timeout + "=" + timeout;
            
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            long startTime = System.currentTimeMillis();
            conn.connect();
            LoggerService.debug("taiqi login connect time{} url={} ",System.currentTimeMillis()-startTime, taiqiLoginUrl);
            OutputStream out = conn.getOutputStream();
            IOUtil.copy(params.getBytes(StandardCharsets.UTF_8), out);
            out.close();
            InputStream is = conn.getInputStream();
            byte[] buff = IOUtil.toByteArray(is);
            is.close();
            conn.disconnect();
            String response = new String(buff, StandardCharsets.UTF_8);
            LoggerService.debug(String.format("taiqi login request, url=%s, param=%s", remoteUrl, params));
            LoggerService.debug(String.format("taiqi login response,token=%s, response=%s  time=%d", taiqiTokenData, response, System.currentTimeMillis() - startTime));
            Map map = JsonUtils.fromStringToMap(response);
            String respCode = (String) map.get("respCode");
            if ("200".equals(respCode)) {
                return map.get("userId").toString();
            } else {
                LoggerService.error(String.format("taiqi login response error! response=%s", response));
                return null;
            }
        } catch (SocketTimeoutException e) {
            taiqiLoginApiErrorCount.incrementAndGet();
            LoggerService.error("taiqi login timeout, count={}  timeout={} token data={} url={}",taiqiLoginApiErrorCount.get(),logtimeout, taiqiTokenData, taiqiLoginUrl);
            throw new RuntimeException(e);
        } catch (Exception e) {
            LoggerService.error("taiqi login error, count={}  timeout={} token data={} url={} e={}",taiqiLoginApiErrorCount.get(),logtimeout, taiqiTokenData, taiqiLoginUrl,e.getMessage());
            throw new RuntimeException(e);
        } finally {
        }
    }

    private void changeCurrentTaiqiRemoteUrl() {
        String remoteUrlStr = SystemConfigService.instance.getString("taiqi_remote_url");
        if (remoteUrlStr == null) {
            this.currentTaiqiRemoteUrl = ConstantConfig.taiqi_url_prefix;
        } else {
            String[] remoteUrls = remoteUrlStr.split(",");
            boolean found = false;
            for (int i = 0; i < remoteUrls.length; i++) {
                if (StringUtils.equals(remoteUrls[i], this.currentTaiqiRemoteUrl)) {
                    if (i == remoteUrls.length - 1) {
                        this.currentTaiqiRemoteUrl = remoteUrls[0];
                    } else {
                        this.currentTaiqiRemoteUrl = remoteUrls[i + 1];
                    }
                    found = true;
                }
            }
            if (!found) {
                if (remoteUrls.length > 0) {
                    this.currentTaiqiRemoteUrl = remoteUrls[0];
                } else {
                    this.currentTaiqiRemoteUrl = ConstantConfig.taiqi_url_prefix;
                }
            }
        }
        LoggerService.debug("current taiqi remote url {}", this.currentTaiqiRemoteUrl);
    }

    public void removeTaiqiUser(String taiqiUserId, Long userId) {
        if (taiqiUserId != null) {
            dbTool.getJdbcTemplate().update("delete from taiqi_user where taiqi_user_id = ?", new Object[] { taiqiUserId });
        }
        if (userId != null) {
            dbTool.getJdbcTemplate().update("delete from taiqi_user where user_id = ?", new Object[] { userId });
        }
    }

    public void createTaiqiUser(long id, String taiqiUserId) {
        dbTool.getJdbcTemplate().update("insert taiqi_user (user_id, taiqi_user_id) value(?,?)", new Object[] { id, taiqiUserId });
    }

    public void createTaiqiUserNew(long id, String taiqiUserId) {
        dbTool.getJdbcTemplate().update("insert taiqi_user_chn (user_id, taiqi_user_id) value(?,?)", new Object[] { id, taiqiUserId });
    }
    
    public void exchangeTaiqiUser(long oldUserId, long newUserId) {
        dbTool.getJdbcTemplate().update("update taiqi_user a,taiqi_user b set  a.user_id = ? where a.taiqi_user_id =b.taiqi_user_id and b.user_id=?", new Object[] { newUserId, oldUserId });
    }

    public void setLastGetServerListTime(long userId) {
        this.lastGetServerListTimeMap.put(userId, Time.nowLong());
    }

    public long getLastGetServerListTime(long userId) {
        return lastGetServerListTimeMap.containsKey(userId) ? lastGetServerListTimeMap.get(userId) : 0;
    }

    public boolean isBlockTaiqiSubChannelLogin(String channel, String subChannel) {
        String blockTaiqiSubChannel = SystemConfigService.instance.getString("block_taiqi_sub_channel_login");
        if (blockTaiqiSubChannel != null) {
            return StringUtils.equals(channel, "camel_google_taiqi") && StringUtils.startsWith(subChannel, "taiqi-") && blockTaiqiSubChannel.contains(subChannel);
        }
        return false;
    }

    public boolean isBlockTaiqiSubChannelRegister(String channel, String subChannel) {
        String blockTaiqiSubChannel = SystemConfigService.instance.getString("block_taiqi_sub_channel_register");
        if (blockTaiqiSubChannel != null) {
            return StringUtils.equals(channel, "camel_google_taiqi") && StringUtils.startsWith(subChannel, "taiqi-") && blockTaiqiSubChannel.contains(subChannel);
        }
        return false;
    }

    public void setUserLastServerUrl(long userId, String serverUrl) {
        userLastServerUrlCache.set("" + userId, serverUrl, Time.Hour * 24);
    }

    public String getUserLastServerUrl(long userId) {
        return (String) userLastServerUrlCache.get("" + userId);
    }

    public boolean isUserLastLoginFailed(UserAccount account) {
        long lastGetServerListTime = AccountService.instance.getLastGetServerListTime(account.getId());
        return account.getLastLoginTime() < lastGetServerListTime;
    }

    public UserGamePoint getUserPoint(long ownerId, String pointValue) {
        List<UserGamePoint> list = this.dbTool.findBy(UserGamePoint.class, "user_id", ownerId);
        for (UserGamePoint point : list) {
            if (StringUtils.equals(point.getValue(), pointValue)) {
                return point;
            }
        }
        return null;
    }

    public void createUserPoint(long ownerId, String pointValue) {
        UserGamePoint point = new UserGamePoint();
        point.setUserId(ownerId);
        point.setTime(Time.nowInt());
        point.setValue(pointValue);
        this.dbTool.save(point);
    }

    public void checkAndSetUserPoint(long ownerId, String pointValue) {
        UserGamePoint point = getUserPoint(ownerId, pointValue);
        if (point == null) {
            this.createUserPoint(ownerId, pointValue);
        }
    }

    public void createUserBindIDCard(UserBindIdCard bind) {
        this.dbTool.save(bind);
    }

    private List<UserBindIdCard> queryUserBindIDCardByUserInfo(UserAccount user) {
        List<UserBindIdCard> list = this.dbTool.queryList("select * from user_bind_idcard where device_id=? or device_id=? or user_id=?", UserBindIdCard.class, new Object[] {
                user.getRegisterDeviceId(), user.getLoginDeviceId(), user.getId() });
        return list;
    }

    /**
     * 针对账号的实名认证，每个账号都要认证
     * @param userId
     * @return
     */
    private List<UserBindIdCard> queryUserBindIDCardByUserId(long userId) {
        List<UserBindIdCard> list = this.dbTool.queryList("select * from user_bind_idcard where user_id=?", UserBindIdCard.class, new Object[] {userId });
        return list;
    }
    
    public int getIdCardCheckPass(UserAccount user) {
        if (!user.isCN()) {
            return UserBindIdCard.status_none;
        }
        List<UserBindIdCard> list = new ArrayList<UserBindIdCard>();
        if(user.isBanShu()){
            list = queryUserBindIDCardByUserId(user.getId());
        }else{
            list = queryUserBindIDCardByUserInfo(user);
        }
        if (list.size() > 0) {
            for (UserBindIdCard bindCard : list) {
                if (bindCard.getUserId() == user.getId()) {
                    return bindCard.getPassStatus();
                }
            }
            return list.get(0).getPassStatus();
        }
        return UserBindIdCard.status_none;
    }

    public List<UserBindIdCard> queryUserIdCard(String cardNumber) {
        List<UserBindIdCard> list = this.dbTool.queryList("select * from user_bind_idcard where num=?", UserBindIdCard.class, new Object[] { cardNumber });
        return list;
    }

    public UserBindIdCard getUserBindCard(long ownerId) {
        List<UserBindIdCard> list = this.dbTool.findBy(UserBindIdCard.class, "user_id", ownerId);
        if (list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    public int bindUserIdCard(long userId, String name, String cardNumber) {
        UserAccount user = this.getUserAccount(userId);
        List<UserBindIdCard> identityList = queryUserIdCard(cardNumber);
        boolean isSame = false;
        for (UserBindIdCard bind : identityList) {
            UserAccount tua = this.getUserAccount(bind.getUserId());
            if (tua.getRegisterDeviceId() == bind.getDeviceId() || tua.getLoginDeviceId() == bind.getDeviceId()) {
                return bind.getPassStatus();
            }
            if (tua.getServerId() == user.getServerId()) {
                isSame = true;
            }
        }

        if (isSame) {
            throw RPCExceptions.error(RPCErrorType.ErrorIdCardInUsed);
        }
        if (checkIdCardFromService(userId, name, cardNumber)) {
            UserBindIdCard bind = new UserBindIdCard();
            bind.setUserId(userId);
            bind.setName(name);
            bind.setNumber(cardNumber);
            bind.setDeviceId(user.getLoginDeviceId());
            this.createUserBindIDCard(bind);
            return bind.getPassStatus();
        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorIdCardNameNotMatch);
        }

    }

    public static String checkidCardLastError = "";

    public boolean checkIdCardFromService(long userId, String name, String cardNumber) {
        if (!SystemConfigService.instance.isOpenIdCardCheck()) {
            return true;
        }
        if (name.trim().equals("") || name.trim().length() == 1 || name.trim().length() > 10) {
            return false;
        }
        FileConfig config = (FileConfig) ApplicationBeanFactory.getBean("systemConfig");
        String url = config.getProperty("idcard_check_url");
        String appId = config.getProperty("idcard_check_app_key");
        if (!StringUtils.isEmpty(url)) {
            Map resultMap = null;
            try {
                String result = ServerUtility.callWithHttpsTimeout(url, "?cardNo=" + cardNumber + "&realName=" + name + "&appkey=" + appId, null, 0);
                LoggerService.debug("user=" + userId + " check identity from jd url=" + (url + "?cardNo=" + cardNumber + "&realName=" + name + "&appkey=" + appId) + " result=" + result);
                 resultMap = JsonUtils.fromStringToMap(result);
                if (resultMap == null) {
                    LoggerService.error("user=" + userId + " check identity from jd error. result is null url=" + (url + "?cardNo=" + cardNumber + "&realName=" + name + "&appkey=" + appId));
                } else if (resultMap.containsKey("code") && StringUtils.equals((String) resultMap.get("code"), "10000")) {
                    if (resultMap.containsKey("result")) {
                        Map dataMap = (Map) resultMap.get("result");
                        if (dataMap.containsKey("result")) {
                            Map resultDataMap = (Map) dataMap.get("result");
                            if (resultDataMap != null && resultDataMap.containsKey("isok")) {
                                return (Boolean) resultDataMap.get("isok");
                            } else if (resultDataMap != null && resultDataMap.containsKey("error_code")) {
                                int innerErrorCode = Integer.parseInt(resultDataMap.get("error_code").toString());
                                if (innerErrorCode > 0) {
                                    // "reason":"NoExistERROR","error_code":206501
                                    if (innerErrorCode == 206501) {
                                    } else {
                                        // "reason":"appKey按需剩余请求次数为零","error_code":10022
                                    }

                                }
                            }
                        }
                    }
                } else {
                    LoggerService.error("user=" + userId + " check identity from jd error. url=" + (url + "?cardNo=" + cardNumber + "&realName=" + name + "&appkey=" + appId) + " result:" + result);
                }
            } catch (Exception e) {
                LoggerService.error("user=" + userId + " check identity from jd error. url=" + (url + "?cardNo=" + cardNumber + "&realName=" + name + "&appkey=" + appId), e);
                resultMap = null;
            }finally {
                idcardOnline.checkResult(resultMap);
            }
            return false;
        }
        return true;
    }

    public PushToken getPushToken(long userId) {
        return this.dbTool.get(PushToken.class, userId);
    }

    public void createPushToken(PushToken pushToken) {
        this.dbTool.save(pushToken);
    }

    public void updatePushToken(PushToken pushToken) {
        this.dbTool.update(pushToken);
    }

    /*************************************************************************
     * 
     * bindChannel
     * 
     *************************************************************************/
    public void checkBindChannel(UserAccount account) {
        List<UserBindChannel> list = getBindChannel(account.getId());
        Map<String, UserBindChannel> map = new HashMap<String, UserBindChannel>();
        for (UserBindChannel userBindChannel : list) {
            if (map.containsKey(userBindChannel.getChannel())) {
                if (userBindChannel.getId() < map.get(userBindChannel.getChannel()).getId()) {
                    map.put(userBindChannel.getChannel(), userBindChannel);
                }
            } else {
                map.put(userBindChannel.getChannel(), userBindChannel);
            }
        }

        for (UserBindChannel userBindChannel : list) {
            if (map.containsKey(userBindChannel.getChannel())) {
                if (userBindChannel.getId() != map.get(userBindChannel.getChannel()).getId()) {
                    this.removeBindChannel(userBindChannel);
                }
            }
        }

    }

    public void createUserBindChannel(long uid, String channel, String channelUserId) {
        UserBindChannel bindChannel = new UserBindChannel();
        bindChannel.setUserId(uid);
        bindChannel.setChannel(channel);
        bindChannel.setChannelUid(channelUserId);
        dbTool.save(bindChannel);
    }

    private void removeBindChannel(UserBindChannel bindChannel) {
        LoggerService.debug("remove bindchannel:" + bindChannel.getChannel() + " cid=" + bindChannel.getChannelUid());
        dbTool.delete(bindChannel);
    }

    private List<UserBindChannel> getBindChannel(long uid) {
        @SuppressWarnings("unchecked")
        List<UserBindChannel> bindChannels = (List<UserBindChannel>) dbTool.getJdbcTemplate().query(
                "select * from " + UserBindChannel.getEntryObjectTableName(UserBindChannel.class) + " where user_id=?", new Object[] { uid },
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<UserBindChannel> bindChannels = Lists.newArrayList();
                        while (rs.next()) {
                            UserBindChannel channel = new UserBindChannel();
                            channel.processRow(rs);
                            bindChannels.add(channel);

                        }
                        return bindChannels;
                    }
                });

        return bindChannels;
    }

    public UserBindChannel getBindChannel(long uid, String channel) {
        List<UserBindChannel> list = getBindChannel(uid);
        for (UserBindChannel bindChannel : list) {
            if (StringUtils.equals(bindChannel.getChannel(), channel)) {
                return bindChannel;
            }
        }
        return null;
    }

    public List<ViewBindChannel> getBindChannelsView(long uid) {
        List<UserBindChannel> bindChannels = getBindChannel(uid);
        List<ViewBindChannel> list = new ArrayList<ViewBindChannel>();
        for (UserBindChannel channel : bindChannels) {
            ViewBindChannel view = new ViewBindChannel();
            view.channel = channel.getChannel();
            view.channelUserId = channel.getChannelUid();
            list.add(view);
        }
        return list;
    }

    public void bindChannel(UserAccount account, String channel, String channelId) {
        Assertion.isTrue(!StringUtils.isEmpty(channel) && !StringUtils.isEmpty(channelId), "bind failed!channel or channleId is null! channel=%s, channelId=%s",
                channel, channelId);
        List<UserBindChannel> list = getBindChannel(account.getId());
        for (UserBindChannel bindChannel : list) {
            Assertion.isFalse(StringUtils.equalsIgnoreCase(bindChannel.getChannel(), channel), RPCErrorType.ErrorChannelUserIsBind,
                    "bind failed is binded %d %s %s", account.getId(), channel, channelId);

        }
        createUserBindChannel(account.getId(), channel, channelId);
    }

    public void unbindChannel(UserAccount account, String channel) {
        List<UserBindChannel> list = getBindChannel(account.getId());
        for (UserBindChannel bindChannel : list) {
            if (StringUtils.equals(bindChannel.getChannel(), channel)) {
                removeBindChannel(bindChannel);
            }
        }
    }

    public List<UserBindChannel> getBindChannelUser(String channel, String channelUserId) {
        @SuppressWarnings("unchecked")
        List<UserBindChannel> bindChannels = (List<UserBindChannel>) dbTool.getJdbcTemplate().query(
                "select * from " + UserBindChannel.getEntryObjectTableName(UserBindChannel.class) + " where channel=? and ch_uid=?",
                new Object[]{channel, channelUserId}, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<UserBindChannel> bindChannels = Lists.newArrayList();
                        while (rs.next()) {
                            UserBindChannel channel = new UserBindChannel();
                            channel.processRow(rs);
                            bindChannels.add(channel);
                        }
                        return bindChannels;
                    }
                });
        return bindChannels;
    }
    
    public FbBindChannel getFbBindChannel(String appId, String channelUserId) {
        List<FbBindChannel> lst = dbTool.findBy(FbBindChannel.class, new String[] { "app_id", "ch_uid" }, new Object[] { appId, channelUserId });
        if (lst != null && lst.size() > 0) {
            return lst.get(0);
        }
        return null;
    }
    
    public void createFbBindChannel(String appId, String channelUserId) {
        FbBindChannel channel = new FbBindChannel();
        channel.setAppId(appId);
        channel.setChannelUid(channelUserId);
        dbTool.save(channel);
    }

    public List<UserBindChannel> getBindChannelUser(String channel, String channelUserId, Integer serverId) {
        List<UserBindChannel> bindChannels = getBindChannelUser(channel, channelUserId);
        if (serverId != null) {
            for (int i = 0; i < bindChannels.size(); i++) {
                UserAccount account = this.getUserAccount(bindChannels.get(i).getUserId());
                if (serverId != account.getServerId()) {
                    bindChannels.remove(i);
                    i--;
                }
            }
        }
        return bindChannels;
    }

    public List<UserAccount> searchUserByChannelFromAccount(String channel, String channelUId) {
        if (StringUtils.isEmpty(channel) || StringUtils.isEmpty(channelUId)) {
            return new ArrayList<UserAccount>();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("select * from user_account where bind_channel =? and ch_uid=?");
        Object[] params = new Object[] { channel, channelUId };

        List<UserAccount> ret = (List<UserAccount>) dbTool.getJdbcTemplate().query(sb.toString(), params, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException {
                List<UserAccount> list = new ArrayList<UserAccount>();
                while (rs.next()) {
                    UserAccount ua = new UserAccount();
                    ua.processRow(rs);
                    list.add(ua);
                }
                return list;
            }
        });
        return ret;
    }

    public boolean isUserCleanLuaTable(long userId, int serverId) {
        UserCleanLuaTable user = this.dbTool.get(UserCleanLuaTable.class, userId);
        if (user != null) {
            return true;
        }
        if (SystemConfigService.instance.isCleanLuaTableServer(serverId)) {
            return true;
        }
        return SystemConfigService.instance.isCleanLuaTable();
    }

    public void updateIPV6User(long userId, boolean ipv6) {
        if (ipv6) {
            IPV6User user = this.dbTool.get(IPV6User.class, userId);
            if (user == null) {
                user = new IPV6User();
                user.setUserId(userId);
                dbTool.save(user);
            }
        }
    }

    public void saveNewlyIncreasedUser(long userId, String registerChannel) {
        NewlyIncreasedUser newUser = new NewlyIncreasedUser();
        newUser.setUserId(userId);
        newUser.setRegisterChannel(registerChannel);
        newUser.setRegisterTime(Time.nowLong());
        dbTool.save(newUser);
    }

    public void updateNewlyIncreasedUser(long userId, long timeNow) {
        NewlyIncreasedUser newUser = this.dbTool.get(NewlyIncreasedUser.class, userId);
        if (newUser != null && newUser.getGsCreateTime() == 0) {
            newUser.setGsCreateTime(timeNow);
            dbTool.update(newUser);
        }
    }
    
    public void saveSSOCreateUser(long userId, int ssoServerId, long ssoUserId) {
        SSOCreateUser first = this.findSSOCreateUser(ssoUserId);
        SSOCreateUser log = new SSOCreateUser();
        log.setUserId(userId);
        log.setSsoServerId(first == null ? ssoServerId : first.getSsoServerId());
        log.setSsoUserId(first == null ? ssoUserId : first.getSsoUserId());
        log.setSsoUserId2(ssoUserId);
        log.setLastupdatetime(Time.nowInt());
        dbTool.save(log);
    }

    public void updateSSOCreateUser(UserAccount account, String channel, String channelUserId) {
        int N = 5;
        if (account.getRegisterTime() + N * Time.Day < Time.nowLong()) {
            return;
        }
        if (Strings.isNullOrEmpty(channelUserId) || Strings.isNullOrEmpty(channel)) {
            return;
        }
        List<UserBindChannel> bindUidsAll = AccountService.instance.getBindChannelUser(channel, channelUserId);
        List<UserBindChannel> bindUidsOther = new ArrayList<UserBindChannel>();
        for (UserBindChannel bindUid : bindUidsAll) {
            if (bindUid.getUserId() != account.getId()) {
                bindUidsOther.add(bindUid);
            }
        }
        if (bindUidsOther.isEmpty()) {
            return;
        }
        Collections.sort(bindUidsOther, new Comparator<UserBindChannel>() {
            @Override
            public int compare(UserBindChannel o1, UserBindChannel o2) {
                return Long.compare(o1.getUserId(), o2.getUserId());
            }
        });
        UserAccount minBindUser = AccountService.instance.getUserAccount(bindUidsOther.get(0).getUserId());
        if (minBindUser == null) {
            return;
        }

        boolean isCell = channel.equalsIgnoreCase("cell");

        SSOCreateUser ssoUser = AccountService.instance.findSSOCreateUser(account.getId());
        if (ssoUser == null) { // 判断sso_create_user里是否有该用户数据:否
            ssoUser = new SSOCreateUser();
            ssoUser.setUserId(account.getId());
            ssoUser.setSsoServerId(minBindUser.getServerId());
            ssoUser.setSsoUserId(minBindUser.getId());
            ssoUser.setSsoUserId2(minBindUser.getId());
            ssoUser.setLastupdatetime(Time.nowInt());

            // 下面这两行和流程图处理不一致
            ssoUser.setIsascribed(1);
            if (isCell) {
                ssoUser.setIsPhoneBind(1);
            }
            dbTool.save(ssoUser);
        } else {// 判断sso_create_user里是否有该用户数据:是
            if (ssoUser.getIsascribed() == 0) { // 判断isascribed是否为1:否
                ssoUser.setIsascribed(1);
                if (isCell) {
                    ssoUser.setIsPhoneBind(1);
                }
                ssoUser.setLastupdatetime(Time.nowInt());
                dbTool.update(ssoUser);
            } else {// 判断isascribed是否为1:是
                if (ssoUser.getIsPhoneBind() == 0) { // 判断isPhoneBind是否为1:否
                    ssoUser.setSsoUserId(minBindUser.getId());
                    if (isCell) {
                        ssoUser.setIsPhoneBind(1);
                    }
                    ssoUser.setLastupdatetime(Time.nowInt());
                    dbTool.update(ssoUser);
                } else {
                    if (isCell) {
                        ssoUser.setSsoUserId(minBindUser.getId());
                        ssoUser.setLastupdatetime(Time.nowInt());
                        dbTool.update(ssoUser);
                    }
                }
            }
        }
    }

    public SSOCreateUser findSSOCreateUser(long userId) {
        return this.dbTool.get(SSOCreateUser.class, userId);
    }

    public void saveUserIncreasedChannel(long userId, String registerChannel) {
        UserIncreasedChannel user = new UserIncreasedChannel();
        user.setUserId(userId);
        user.setRegisterTime(Time.nowLong());
        if (!Strings.isNullOrEmpty(registerChannel)) {
            user.setRegisterChannel(registerChannel);
        }
        this.dbTool.save(user);
    }

    public void updateUserIncreaseChannel(long userId, String loginChannel) {
        UserIncreasedChannel user = this.dbTool.get(UserIncreasedChannel.class, userId);
        if (user != null && user.getGsTime() == 0) {
            user.setGsTime(Time.nowLong());
            if (!Strings.isNullOrEmpty(loginChannel)) {
                user.setGsChannel(loginChannel);
            }
            this.dbTool.update(user);
        }
    }

    public List<Integer> getMergeServerStatus() {
        List<Integer> list = Lists.newArrayList();
        List<Map> rows = this.dbTool.getList("select id from server_info_merge", new Object[] {});
        for (Map row : rows) {
            list.add(((Number) row.get("id")).intValue());
        }
        return list;
    }

    public void updateAccountLevel5Time(long id, long registerTime, long nowLong) {
        long costTime = nowLong - registerTime;
        try {
            dbTool.getJdbcTemplate().update(
                    "UPDATE `user_account_ext` SET `level5_timestamp` = ?, `level5_costtime` = ? WHERE (`user_id` = ? and level5_timestamp=0)",
                    new Object[] { nowLong, costTime, id });
        } catch (Exception e) {
            LoggerService.error("update account level5 error!", e);
        }
    }
    
    public void updateAccountLevelAndTime(long id, int level, long registerTime, long nowLong) {
        long costTime = nowLong - registerTime;
        String sql = "";
        switch (level) {
        case 1:
            sql = "UPDATE `user_account_ext` SET `level2_timestamp` = ?, `level2_costtime` = ? WHERE (`user_id` = ? and level2_timestamp=0)";
            break;
        case 2:
            sql = "UPDATE `user_account_ext` SET `level3_timestamp` = ?, `level3_costtime` = ? WHERE (`user_id` = ? and level3_timestamp=0)";
            break;
        case 3:
            sql = "UPDATE `user_account_ext` SET `level4_timestamp` = ?, `level4_costtime` = ? WHERE (`user_id` = ? and level4_timestamp=0)";
            break;
        case 4:
            sql = "UPDATE `user_account_ext` SET `level5_timestamp` = ?, `level5_costtime` = ? WHERE (`user_id` = ? and level5_timestamp=0)";
            break;
        case 5:
            sql = "UPDATE `user_account_ext` SET `level6_timestamp` = ?, `level6_costtime` = ? WHERE (`user_id` = ? and level6_timestamp=0)";
            break;
        case 6:
            sql = "UPDATE `user_account_ext` SET `level7_timestamp` = ?, `level7_costtime` = ? WHERE (`user_id` = ? and level7_timestamp=0)";
            break;
        case 7:
            sql = "UPDATE `user_account_ext` SET `level8_timestamp` = ?, `level8_costtime` = ? WHERE (`user_id` = ? and level8_timestamp=0)";
            break;
        case 8:
            sql = "UPDATE `user_account_ext` SET `level9_timestamp` = ?, `level9_costtime` = ? WHERE (`user_id` = ? and level9_timestamp=0)";
            break;
        case 9:
            sql = "UPDATE `user_account_ext` SET `level10_timestamp` = ?, `level10_costtime` = ? WHERE (`user_id` = ? and level10_timestamp=0)";
            break;
        default:
            break;
        }
        if(!sql.equals("")){
            try {
                dbTool.getJdbcTemplate().update(sql,new Object[] { nowLong, costTime, id });
            } catch (Exception e) {
                LoggerService.error("update account level error!", e);
            }
        }
    }

    public List<String> queryTaiqiZizhiMsg(String channelAid) {
        if (channelAid == null) {
            return null;
        }
        List<Map> rows = this.dbTool.getList("select channel_msg from taiqi_zizhi_msg where channel_aid= ?", new Object[] { channelAid });
        if (rows.size() == 0) {
            return null;
        } else {
            String s = rows.get(0).get("channel_msg").toString();
            String[] ss = s.split("<br>");
            List<String> list = Lists.newArrayList();
            for (String line : s.split("<br>")) {
                list.add(line);
            }
            return list;
        }
    }
    
    public void createInheritBindIdCard(long oldUserId, long newUserId, Integer inheritStatus, String inheritPi) {
        if (inheritStatus == null) {
            return;
        }
        InheritBindIdCard h = new InheritBindIdCard();
        h.setUserId(newUserId);
        h.setInheritUserId(oldUserId);
        h.setInheritStatus(inheritStatus);
        h.setInheritPi(inheritPi);
        this.dbTool.save(h);
    }

    public InheritBindIdCard getInheritBindIdCard(long userId) {
        return this.dbTool.get(InheritBindIdCard.class, userId);
    }

    public UserBindVNIdCard findByAuthKey(String authKey) {
        List<UserBindVNIdCard> cards = this.dbTool.findBy(UserBindVNIdCard.class, "auth_key", authKey);
        if (cards != null && cards.size() > 0) {
            return cards.get(0);
        }
        return null;
    }
    
    public UserBindVNIdCard findByName(String name) {
        return this.dbTool.findUniqueBy(UserBindVNIdCard.class, "name", name);
    }

    public void createVNBanshuIdCard(UserBindVNIdCard info) {
        this.dbTool.save(info);
    }

    public void updateVNBanshuIdCard(UserBindVNIdCard info) {
        this.dbTool.update(info);
    }

    public void createSms(UserAccountSms sms) {
        this.dbTool.save(sms);
    }

    public void updateSms(UserAccountSms sms) {
        this.dbTool.update(sms);
    }

    public UserAccountSms findSms(long userId) {
        return this.dbTool.get(UserAccountSms.class, userId);
    }

    public void createMergeRealmSms(MergeRealmSms sms) {
        this.dbTool.save(sms);
    }

    public List<MergeRealmSms> findMergeRealmSmsList(long userId) {
        return this.dbTool.queryList("select * from " + MergeRealmSms.EntryTableName + " where user_id=" + userId, MergeRealmSms.class, new Object[]{});
    }

    public void createDouyinUserSms(DouyinUserSms sms) {
        this.dbTool.save(sms);
    }

    public List<DouyinUserSms> findDouyinUserSmsList(String phone) {
        return this.dbTool.queryList("select * from " + DouyinUserSms.EntryTableName + " where phone='" + phone + "'", DouyinUserSms.class, new Object[] {});
    }

    public void deleteExpireDouyinUserSms() {
        List<DouyinUserSms> list = this.dbTool.queryList("select * from " + DouyinUserSms.EntryTableName + " where create_time<=" + (Time.nowLong() - Time.Day * 2) + " limit 100",
                DouyinUserSms.class, new Object[] {});
        int count = 0;
        for (DouyinUserSms l : list) {
            if (l.getExpireTime() < Time.nowLong()) {
                this.dbTool.delete(l);
                count++;
            }
        }
        LoggerService.debug("delete expire douyin user sms item count {}", count);
    }

    public void updateUserAccessSSO(long userId) {
        UserAccessSSO ext = this.dbTool.get(UserAccessSSO.class, userId);
        if (ext == null) {
            ext = new UserAccessSSO();
            ext.setId(userId);
            ext.setAccessTime(Time.nowInt());
            this.dbTool.save(ext);
        } else {
            ext.setAccessTime(Time.nowInt());
            this.dbTool.update(ext);
        }
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }


    public void addUserPCToken(long userId, String channel, String idToken) {
        long expireTime = Time.nowLong() + 5 * Time.Minute;

        List<UserPCToken> tokens = this.dbTool.queryList("select * from " + UserPCToken.EntryTableName + " where user_id=" + userId, UserPCToken.class, new Object[] {});
        UserPCToken token = null;
        for (UserPCToken l : tokens) {
            if (l.getChannel().equalsIgnoreCase(channel)) {
                token = l;
                break;
            }
        }
        if (token == null) {
            token = new UserPCToken();
            token.setUserId(userId);
            token.setChannel(channel);
            token.setToken(idToken);
            token.setExpireTime(expireTime);
            this.dbTool.save(token);
        } else {
            token.setToken(idToken);
            token.setExpireTime(expireTime);
            this.dbTool.update(token);
        }
    }

    public String getUserPCToken(long userId, String channel) {
        List<UserPCToken> tokens = this.dbTool.queryList("select * from " + UserPCToken.EntryTableName + " where user_id=" + userId, UserPCToken.class, new Object[] {});
        UserPCToken token = null;
        for (UserPCToken l : tokens) {
            if (l.getChannel().equalsIgnoreCase(channel)) {
                token = l;
                break;
            }
        }
        String idToken = "";
        if (token != null && Time.nowLong() - token.getExpireTime() <= 5 * Time.Minute) {
            idToken = token.getToken();
            token.setExpireTime(0);
            this.dbTool.update(token);
        }
        return idToken;
    }

    /**
     * 临时处理网页支付获取用户信息的所属地区
     * 0=国际服，1=国服，2=泰奇服
     * */
    public int getUserServerGroup(UserAccount userAccount){
        ServerInfo server = ServerManager.instance.getServerInfo(userAccount.getServerId());
        if(userAccount.getRegisterChannel() != null ) {
            //泰奇算CN用户
            if (userAccount.getRegisterChannel().contains("taiqi")) {
                return 1;
            }
            //越南算国际服
            if (userAccount.getRegisterChannel().contains("_vn")) {
                return 0;
            }
            //server 或渠道推算有一个是CN就算CN用户
//            ChannelGroupConfig channelGroup = ServerManager.instance.getGroupConfig(userAccount.getRegisterChannel(), userAccount.getCountryCode());
//            if (channelGroup != null) {
//                if(server.getGroupId() == 1 || channelGroup.getGroup() == 1)
//                    return 1;
//            }
            ChannelGroupConfig channelGroup = ServerManager.instance.getGroupConfig(userAccount.getChannel(), userAccount.getCountryCode());
            if (channelGroup != null && channelGroup.getGroup() == 1) {
                return 1;
            }
        }
        //最后取server的类型
        return server.getGroupId();
    }

    public boolean isPaidUser(long userId) {
        String sql = "SELECT count(*) as cnt FROM `uni-payment`.payment_order where user_id =? and status = 3 and notified =1;";
        int count = this.dbTool.getJdbcTemplate().queryForInt(sql, new Object[] { userId });
        return count > 0;
    }

    private static final char[] CHARS = new char[] { 'F', 'L', 'G', 'W', '5', 'X', 'C', '3', '9', 'Z', 'M', '6', '7',
            'Y', 'R', 'T', '2', 'H', 'S', '8', 'D', 'V', 'E', 'J', '4', 'K', 'Q', 'P', 'U', 'A', 'N', 'B' };

    /*
     * userId的一个映射,基于userId不同生成的不同的邀请码
     * userId 范围 1 - 11452834602
     * num 范围 1234564 - 32的7次方-1
     *
     * 单点和网页支付使用的是同一个邀请码算法，如果修改需要一并修改
     */
    public String generateInvitationCode(long userId) {
        long[] array = new long[8];
        long num = userId * 3 + 1234561;
        array[0] = num;
        for (int i = 0; i < 7; i++) {
            array[i + 1] = array[i] / 32;
            array[i] = (array[i] + i * array[0]) % 32;
        }
        array[7] = (array[0] + array[1] + array[2] + array[3] + array[4] + array[5] + array[6]) * 3 % 32;

        StringBuilder buffer = new StringBuilder();
        Arrays.stream(array).boxed().map(Long::intValue).map(t -> CHARS[t]).forEach(buffer::append);
        return buffer.toString();
    }

    public Long fromInvitationCode(String code) {
        if (code.length() != 8) {
            return null;
        }
        long[] array = new long[8];
        for (int i = 0; i < 8; i++) {
            char c = code.charAt(i);
            int index = findIndex(c);
            if (index == -1) {
                return null;
            }
            array[i] = index;
        }
        long check = (array[0] + array[1] + array[2] + array[3] + array[4] + array[5] + array[6]) * 3 % 32;
        if (check != array[7]) {
            return null;
        }
        long[] digit = new long[8];
        for (int i = 8 - 2; i >= 0; i--) {
            digit[i] = (array[i] - array[0] * i + 32 * i) % 32;
        }
        long num = 0;
        for (int i = 8 - 2; i >= 0; i--) {
            num += digit[i];
            num *= (i > 0 ? 32 : 1);
        }
        return (num - 1234561) / 3;
    }

    private int findIndex(char c) {
        for (int i = 0; i < 32; i++) {
            if (CHARS[i] == c) {
                return i;
            }
        }
        return -1;
    }
}

