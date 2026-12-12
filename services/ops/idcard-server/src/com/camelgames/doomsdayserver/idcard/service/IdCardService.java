package com.camelgames.doomsdayserver.idcard.service;

import com.camelgames.Assertion;
import com.camelgames.config.VNBindConf;
import com.camelgames.doomsdayserver.idcard.AESCipher;
import com.camelgames.doomsdayserver.idcard.Bootstrap;
import com.camelgames.doomsdayserver.idcard.IdentityCheckUtil;
import com.camelgames.doomsdayserver.idcard.bean.IDCardOnline;
import com.camelgames.doomsdayserver.idcard.bean.IdentityAuth;
import com.camelgames.doomsdayserver.idcard.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.idcard.schedule.ScheduleEventManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.FileConfig;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class IdCardService {

    public static IdCardService instance;
    public static final IDCardOnline idcardOnline = new IDCardOnline();
    private JdbcDBTool dbTool;
    ExecutorService service;
    final static DateFormat tsdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private ConcurrentLinkedQueue<Map<String, String>> createLogs = new ConcurrentLinkedQueue<>();
    private ConcurrentLinkedQueue<Map<String, String>> loginLogs = new ConcurrentLinkedQueue<>();
    private static final int LOG_BATCH_COUNT = 500;

    private static ConcurrentHashMap<String, Integer> reqTimeMap = new ConcurrentHashMap<>();

    private static ConcurrentHashMap<String, AuthCache> authCaches = new ConcurrentHashMap<>();

    public static class AuthCache {
        String name;
        String num;
        int lastCheckTime;
        boolean result;
    }

    private void resetCache() {
        List<String> removeKey = new ArrayList<>();
        for (Entry<String, AuthCache> entry : authCaches.entrySet()) {
            AuthCache cache = entry.getValue();
            if (Time.nowInt() - cache.lastCheckTime > SystemConfigService.instance.getCheckCacheTime()) {
                removeKey.add(entry.getKey());
            }
        }
        removeKey.forEach(k -> {
            authCaches.remove(k);
        });
    }

    public IdCardService() {
        instance = this;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public void createUserBindIDCard(IdentityAuth bind) {
        this.dbTool.save(bind);
    }

    public void updateUserBindIDCard(IdentityAuth bind) {
        this.dbTool.update(bind);
    }

    public IdentityAuth getIdCardCheckPass(String game, long userId, String channel, String loginDeviceId) {
        List<IdentityAuth> list = this.dbTool.queryList("select * from " + IdentityAuth.EntryTableName + " where (device_id='" + loginDeviceId + "' or user_id=" + userId + ") and game='" + game + "'",
                IdentityAuth.class, new Object[] {});
        if (list.size() > 0) {
            for (IdentityAuth bindCard : list) {
                if (bindCard.getUserId() == userId) {
                    return bindCard;
                }
            }
            return list.get(0);
        }
        return null;
    }

    public List<IdentityAuth> queryUserIdCard(String game, String cardNumber) {
        return this.dbTool.queryList("select * from " + IdentityAuth.EntryTableName + " where num='" + cardNumber + "' or num='" + AESCipher.encrypt(cardNumber) +
                "' and game='" + game + "'", IdentityAuth.class, new Object[] {});
    }

    public IdentityAuth getUserBindCard(String game, long userId) {
        List<IdentityAuth> list = this.dbTool.queryList("select * from " + IdentityAuth.EntryTableName + " where user_id=" + userId + " and game='" + game + "'", IdentityAuth.class, new Object[] {});
        if (list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    public IdentityAuth bindUserIdCard(long userId, String name, String cardNumber, String loginDeviceId, int bindServerId, String game) {
        Assertion.isTrue(IdentityCheckUtil.isValidatedAllIdcard(cardNumber), RPCErrorType.ErrorIdCardNumberErr, "user {} bind idcard invalid", userId);
        Assertion.isTrue(userId > 0, RPCErrorType.ErrorDataError, "user {} idcard must be great 10000", userId);
        Assertion.isTrue(IdentityCheckUtil.is18Age(cardNumber), RPCErrorType.ErrorIdCardAgeError, "user {} idcard must be great 10000", userId);
        Assertion.isTrue(name.length() > 0, RPCErrorType.ErrorIdCardNumberErr, "user {} name must be great not empty", userId);


        /**
         * CREATE TABLE `identity_auth_ban` ( `id` bigint(20) NOT NULL
         * AUTO_INCREMENT, `user_id` bigint(20) NOT NULL, `name` varchar(45)
         * DEFAULT NULL, `num` varchar(100) DEFAULT NULL, PRIMARY KEY (`id`),
         * KEY `user_id` (`user_id`), KEY `name` (`name`), KEY `num` (`num`) )
         * ENGINE=InnoDB AUTO_INCREMENT=84 DEFAULT CHARSET=utf8;
         * 
         */
        int banCount = this.dbTool.getJdbcTemplate().queryForInt("select count(1) from identity_auth_ban where user_id=" + userId + " or name='" + name + "' or num='" + cardNumber + "'");
        Assertion.isTrue(banCount == 0, RPCErrorType.ErrorIdCardAgeError, "user {} identity_auth_ban error", userId);

        reqTimeMap.compute(cardNumber, (k, v) -> {
            if (v != null) {
                Assertion.isTrue(v + SystemConfigService.instance.getIdNumberCheckInterval() <= Time.nowInt(),
                        RPCErrorType.ErrorFrequentOperation, "cardNumber %s request frequent!", cardNumber);
            }
            return Time.nowInt();
        });
        
        ReqManager.addReq(userId, name, cardNumber);

        IdentityAuth bind = this.getUserBindCard(game, userId);
        if (bind != null) {
            if (!Time.isSameDay(bind.getRefreshTime(), Time.nowLong())) {
                bind.setRefreshTime(Time.nowLong());
                bind.setBindCount(0);
                this.updateUserBindIDCard(bind);
            }
            Assertion.isTrue(bind.getBindCount() < 3, RPCErrorType.ErrorIdCardDailyLimit, "user {} bind idcard count limit", userId);
        }

        List<IdentityAuth> identityList = queryUserIdCard(game, cardNumber);
        {
         // 一个身份证号一个服只能绑定三个游戏账号的限制
            int count = 0;
            for (IdentityAuth l : identityList) {
                if (bindServerId == l.getBindServerId()) {
                    count++;
                }
            }
            Assertion.isTrue(count < 3, RPCErrorType.ErrorIdCardInUsed, "user {} bind idcard must less than 3 in one realm");
        }

//        for (IdentityAuth l : identityList) {
//            if (loginDeviceId.equalsIgnoreCase(l.getDeviceId()) && (l.isEncoded() && AESCipher.decrypt(l.getName()).equalsIgnoreCase(name)) || (!l.isEncoded() && l.getName().equalsIgnoreCase(name))) {
//                return l;
//            }
//        }

        String pi = NppaHttp.getPi(game, userId, name, cardNumber, bindServerId);
        LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}", game, userId, name, cardNumber, bindServerId, pi);
        boolean succ = !pi.isEmpty();
        String key = name + cardNumber;
        AuthCache cache = null;
        if (SystemConfigService.instance.isOpenCacheCheck()) {
            LoggerService.debug("IdCardService bindUserIdCard is open cache check");
            if (authCaches.containsKey(key)) {
                AuthCache c = authCaches.get(key);
                if (c.lastCheckTime + SystemConfigService.instance.getCheckCacheTime() > Time.nowInt()) {
                    cache = c;
                }
            }
        }
        if (cache != null) {
            succ = cache.result;
            LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, cache={}", game, userId, name, cardNumber, bindServerId, pi, succ);
        } else {
            if (pi.isEmpty()) {
                int idCardCheck = SystemConfigService.instance.getIdcardCheck();
                if (idCardCheck == 0) {
                    succ = true;
                } else if (idCardCheck == 1) { // 只用京东万象
                    succ = checkIdCardFromService(userId, name, cardNumber);
                    LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, wanxiang={}", game, userId, name, cardNumber, bindServerId, pi, succ);
                } else if (idCardCheck == 2) { // 只用阿里云
                    succ = AliYunIdCardService.checkIdCardFromService(userId, name, cardNumber);
                    LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, aliyun  ={}", game, userId, name, cardNumber, bindServerId, pi, succ);
                } else if (idCardCheck == 3) { // 先京东万象,后阿里云
                    succ = checkIdCardFromService(userId, name, cardNumber);
                    LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, wanxiang={}", game, userId, name, cardNumber, bindServerId, pi, succ);

                    if (!succ) {
                        succ = AliYunIdCardService.checkIdCardFromService(userId, name, cardNumber);
                        LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, aliyun  ={}", game, userId, name, cardNumber, bindServerId, pi, succ);
                    }
                } else if (idCardCheck == 4) { // 先阿里云,后京东万象
                    succ = AliYunIdCardService.checkIdCardFromService(userId, name, cardNumber);
                    LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, aliyun  ={}", game, userId, name, cardNumber, bindServerId, pi, succ);

                    if (!succ) {
                        succ = checkIdCardFromService(userId, name, cardNumber);
                        LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, wanxiang={}", game, userId, name, cardNumber, bindServerId, pi, succ);
                    }
                } else if (idCardCheck == 5) { // 只是用D阿里云 D阿里云20230331版本添加 相对便宜的一个验证
                    succ = AliYun2IdCardService.checkIdCardFromServiceByAPPCode(userId, name, cardNumber);
                    LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, aliyun2 ={}", game, userId, name, cardNumber, bindServerId, pi, succ);

                } else if (idCardCheck == 6) { // 先C阿里云 后D阿里云
                    succ = AliYunIdCardService.checkIdCardFromService(userId, name, cardNumber);
                    LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, aliyun={}", game, userId, name, cardNumber, bindServerId, pi, succ);

                    if (!succ) {
                        succ = AliYun2IdCardService.checkIdCardFromServiceByAPPCode(userId, name, cardNumber);
                        LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, aliyun2={}", game, userId, name, cardNumber, bindServerId, pi, succ);
                    }

                } else if (idCardCheck == 7) { // 先D阿里云 后C阿里云
                    succ = AliYun2IdCardService.checkIdCardFromServiceByAPPCode(userId, name, cardNumber);
                    LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, aliyun2 ={}", game, userId, name, cardNumber, bindServerId, pi, succ);
                    if (!succ) {
                        succ = AliYunIdCardService.checkIdCardFromService(userId, name, cardNumber);
                        LoggerService.debug("game={}, userId={}, name={}, card={}, bindServerId={}, pi={}, aliyun={}", game, userId, name, cardNumber, bindServerId, pi, succ);
                    }
                }
                if (SystemConfigService.instance.isOpenCacheCheck()) {
                    cache = new AuthCache();
                    cache.name = name;
                    cache.num = cardNumber;
                    cache.result = succ;
                    cache.lastCheckTime = Time.nowInt();
                    authCaches.put(key, cache);
                }
            }
        }

        if (succ) {
            if (bind == null) {
                bind = new IdentityAuth();
                bind.setEncode(true);
                bind.setUserId(userId);
                bind.setName(AESCipher.encrypt(name));
                bind.setGame(game);
                bind.setNumber(AESCipher.encrypt(cardNumber));
                bind.setDeviceId(loginDeviceId);
                bind.setPi(pi);
                bind.setBindServerId(bindServerId);
                bind.setBindCount(bind.getBindCount() + 1);
                this.createUserBindIDCard(bind);
            } else {
                bind.setEncode(true);
                bind.setUserId(userId);
                bind.setName(AESCipher.encrypt(name));
                bind.setNumber(AESCipher.encrypt(cardNumber));
                bind.setDeviceId(loginDeviceId);
                bind.setPi(pi);
                bind.setBindServerId(bindServerId);
                bind.setBindCount(bind.getBindCount() + 1);
                this.updateUserBindIDCard(bind);
            }
            return bind;
        } else {
            LoggerService.error("IdCardService.bindUserIdCard wanxiang check error! game={}, userId={}, name={}, card={}, bindServerId={}, pi={}", 
                    game, userId, name, cardNumber, bindServerId, pi);
            throw RPCExceptions.error(RPCErrorType.ErrorIdCardNameNotMatch);
        }
    }

    public boolean checkIdCardFromService(long userId, String name, String cardNumber) {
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
            } finally {
                idcardOnline.checkResult(resultMap);
            }
            return false;
        }
        return true;
    }

    public void start() {
        service = Executors.newSingleThreadExecutor();
        service.submit(new Runnable() {
            @Override
            public void run() {
                execute();
            }
        });

        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {
            @Override
            public void exec() {
                if (Bootstrap.isStarted()) {
                    resetCache();
                }
            }
        }, Time.Day, Time.Day);
    }
    
    public void execute() {
        while (true) {
            try {
                if (!Bootstrap.isStarted()) {
                    Thread.sleep(Time.Second);
                    continue;
                }
                if (createLogs.isEmpty() && loginLogs.isEmpty()) {
                    Thread.sleep(Time.Second);
                    continue;
                }
                if (!createLogs.isEmpty()) {
                    LoggerService.debug("send create log start");
                    List<Map<String, String>> datas = Lists.newArrayList();
                    int size = Math.min(LOG_BATCH_COUNT, createLogs.size());
                    for (int i = 0; i < size; i++) {
                        datas.add(createLogs.poll());
                    }
                    String data = JsonUtils.toString(datas);
                    LoggerService.debug("send create log data {}", data);
                    String resp = VNBindHttp.send(convertJsonString("reg", "add", data));
                    Map rMap = JsonUtils.fromStringToMap(resp);
                    String msg = String.valueOf(rMap.get("msg"));
                    if (!msg.equals("ok")) {
                        LoggerService.error("vn create log error! msg : {}", msg);
                    }
                    LoggerService.debug("send create log end");
                }
                if (!loginLogs.isEmpty()) {
                    LoggerService.debug("send login log start");
                    List<Map<String, String>> datas = Lists.newArrayList();
                    int size = Math.min(LOG_BATCH_COUNT, loginLogs.size());
                    for (int i = 0; i < size; i++) {
                        datas.add(loginLogs.poll());
                    }
                    String data = JsonUtils.toString(datas);
                    LoggerService.debug("send login log data {}", data);
                    String resp = VNBindHttp.send(convertJsonString("login", "add", data));
                    Map rMap = JsonUtils.fromStringToMap(resp);
                    String msg = String.valueOf(rMap.get("msg"));
                    if (!msg.equals("ok")) {
                        LoggerService.error("vn login log error! msg : {}", msg);
                    }
                }
            } catch (Exception e) {
                LoggerService.error("IdCardService error!", e);
            }
        }
    }
    
    private static String convertJsonString(String action, String type, String data) {
        Map<String, String> content = Maps.newHashMap();
        content.put("action", action);
        content.put("type", type);
        content.put("data", data);
        return JsonUtils.toString(content);
    }
    
    public void vnCreateLog(long userId, String mail, String phone, String ip, String appid, String appname) {
        Map<String, String> dataMap = Maps.newHashMap();
        dataMap.put("userid", String.valueOf(userId));
        dataMap.put("mail", mail);
        dataMap.put("phone", phone);
        dataMap.put("ip", ip);
        dataMap.put("regtime", tsdf.format(new Date()));
        dataMap.put("appid", appid != null ? appid : VNBindConf.APP_ID);
        dataMap.put("appname", appname != null ? appname : VNBindConf.APP_NAME);
        createLogs.add(dataMap);
    }
    
    public void vnLoginLog(long userId, String ip, String appid, String appname) {
        Map<String, String> dataMap = Maps.newHashMap();
        dataMap.put("userid", String.valueOf(userId));
        dataMap.put("ip", ip);
        dataMap.put("logintime", tsdf.format(new Date()));
        dataMap.put("appid", appid != null ? appid : VNBindConf.APP_ID);
        dataMap.put("appname", appname != null ? appname : VNBindConf.APP_NAME);
        loginLogs.add(dataMap);
    }
    
    public boolean vnBind(long userId, String name, String cid, String ip, String appid, String appname, String birthday, String sex, 
            String phone, String issuingTime, String issuingArea, String email, String address) {
        Map<String, String> dataMap = Maps.newHashMap();
        dataMap.put("userid", String.valueOf(userId));
        dataMap.put("name", name);
        dataMap.put("cid", cid);
        dataMap.put("ip", ip);
        dataMap.put("time", tsdf.format(new Date()));
        dataMap.put("appid", appid != null ? appid : VNBindConf.APP_ID);
        dataMap.put("appname", appname != null ? appname : VNBindConf.APP_NAME);
        dataMap.put("birthday", birthday != null ? birthday : "");
        dataMap.put("sex", sex != null ? sex : "");
        dataMap.put("phone", phone != null ? phone : "");
        dataMap.put("issuingTime", issuingTime != null ? issuingTime : "");
        dataMap.put("issuingArea", issuingArea != null ? issuingArea : "");
        dataMap.put("email", email != null ? email : "");
        dataMap.put("address", address != null ? address : "");
        List<Map<String, String>> datas = Lists.newArrayList();
        datas.add(dataMap);
        try {
            String data = JsonUtils.toString(datas);
            long time = Time.nowLong();
            String resp = VNBindHttp.send(convertJsonString("realname", "add", data));
            LoggerService.debug("vn bind url process time : " + (Time.nowLong() - time));
            Map rMap = JsonUtils.fromStringToMap(resp);
            String msg = String.valueOf(rMap.get("msg"));
            if (!msg.equals("ok")) {
                LoggerService.error("vn vn bind error! {} resp {}", data, msg);
                return false;
            } else {
                LoggerService.debug("IdCardService vn bind succ {}", data);
                return true;
            }
        } catch (Exception e) {
            LoggerService.error("IdCardService vn bind error!", e);
        }
        return false;
    }
    
    
    public static void main(String[] args) throws Exception {
        Map<String, String> dataMap = Maps.newHashMap();
        dataMap.put("userid", "1");
        dataMap.put("name", "test");
        dataMap.put("cid", "123456");
        dataMap.put("ip", "127.0.0.1");
        dataMap.put("time", tsdf.format(new Date()));
        dataMap.put("appid", VNBindConf.APP_ID);
        dataMap.put("appname", VNBindConf.APP_NAME);
        dataMap.put("birthday", "");
        dataMap.put("sex", "");
        dataMap.put("phone", "");
        dataMap.put("issuingTime", "");
        dataMap.put("issuingArea", "");
        dataMap.put("email", "");
        dataMap.put("address", "");
        
//        String data = "";
//        for (Entry<String, String> entry : dataMap.entrySet()) {
//            data = data + "\\\"" + entry.getKey() + "\\\":\\\"" + entry.getValue() + "\\\",";
//        }
//        data = "{" + data.substring(0, data.length() - 1) + "}";
        
        List<Map> datas = Lists.newArrayList();
        datas.add(dataMap);
        Map<String, String> dataMap2 = Maps.newHashMap();
        dataMap2.put("userid", "2");
        dataMap2.put("name", "test2");
        dataMap2.put("cid", "1234567");
        dataMap2.put("ip", "127.0.0.1");
        dataMap2.put("time", tsdf.format(new Date()));
        dataMap2.put("appid", VNBindConf.APP_ID);
        dataMap2.put("appname", VNBindConf.APP_NAME);
        dataMap2.put("birthday", "");
        dataMap2.put("sex", "");
        dataMap2.put("phone", "");
        dataMap2.put("issuingTime", "");
        dataMap2.put("issuingArea", "");
        dataMap2.put("email", "");
        dataMap2.put("address", "");
        datas.add(dataMap2);
        String resp = VNBindHttp.send(convertJsonString("realname", "add", JsonUtils.toString(datas)));
        System.out.print(resp);
    }
}
