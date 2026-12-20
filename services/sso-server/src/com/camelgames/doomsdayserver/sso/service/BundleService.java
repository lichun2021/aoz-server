package com.camelgames.doomsdayserver.sso.service;

import com.camelgames.Assertion;
import com.camelgames.bean.BundleConfig;
import com.camelgames.bean.CBundleConfig;
import com.camelgames.bean.TaiqiBundleConfig;
import com.camelgames.doomsdayserver.sso.bean.PCBundleUrl;
import com.camelgames.doomsdayserver.sso.bean.ServerInfo;
import com.camelgames.doomsdayserver.sso.bean.UpgradeConfig;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCGetCBundleUrl;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCGetServerList;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCTaiqiSelectServer;
import com.camelgames.messages.view.ViewBundleConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.MD5;
import com.camelgames.tools.ServerUtility;
import com.google.common.collect.Maps;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class BundleService {
    public static BundleService instance;
    JdbcDBTool dbTool;

    /**
     * 按照baseVersion从大到小排列
     */
    private List<BundleConfig> bundleList = new ArrayList<BundleConfig>();
    private Map<Integer, List<BundleConfig>> bundleGroupMap = new HashMap<Integer, List<BundleConfig>>();
    private Map<Integer, List<ViewBundleConfig>> viewBundleConfGroupMap = new HashMap<Integer, List<ViewBundleConfig>>();

    private Map<Integer, List<CBundleConfig>> cBundleGroupMap = new HashMap<>();

    List<UpgradeConfig> upgradeConfigs = new ArrayList<UpgradeConfig>();
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    private List<TaiqiBundleConfig> taiqiBundleList = new ArrayList<TaiqiBundleConfig>();
    private Map<Integer, List<TaiqiBundleConfig>> taiqiBundleGroupMap = new HashMap<Integer, List<TaiqiBundleConfig>>();
    
    /*
     * key: userId
     * value: 玩家单独设置的countryCode, 会根据这个countryCode为玩家下发bundle
     */
    private Map<Long, String> personBundleCountryConfig = new ConcurrentHashMap<Long, String>();

    private Map<String, PCBundleUrl> pcBundleUrl = Maps.newHashMap();

    /**
     * key: url
     * byte []: content
     * 临时的url对应内容缓存表
     */
    private ConcurrentHashMap<String,Optional<byte[]>> urlContentCacheMap = new ConcurrentHashMap<>();

    public BundleService() {
        instance = this;
    }

    public class ReloadBundleConfigTask implements Runnable {
        @Override
        public void run() {
            reloadAllBundle();
        }
    }

    public void init() {
        reloadAllBundle();
        executor.scheduleWithFixedDelay(new ReloadBundleConfigTask(), 2, 1, TimeUnit.MINUTES);
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public synchronized  void reloadAllBundle() {
        try {
            //这个cache当前设计主要用于减少每次刷新时候的重复载入，未来也许可以基于CDN的特点做更长期的优化
            //只不过也要考虑和非CDN系统的兼容，例如测试环境
            urlContentCacheMap.clear();
            LoggerService.debug("load server and check status, start reloadBundleConfig");
            reloadBundleConfig();
            LoggerService.debug("load server and check status, start reloadCBundleConfig");
            reloadCBundleConfig();
            LoggerService.debug("load server and check status, start reloadTaiqiBundleConfig");
            reloadTaiqiBundleConfig();
            LoggerService.debug("load server and check status, start reloadPersonBundleCountryConfig");
            reloadPersonbundleCountryConfig();
            LoggerService.debug("load server and check status, start reloadPCBundlerUrlConfig");
            reloadPCBundlerUrlConfig();
        } catch (Exception e) {
            LoggerService.error("reload checksum error!", e);
        }
    }
    public void reloadPCBundlerUrlConfig() {
        final Map<String, PCBundleUrl> map = Maps.newHashMap();
        dbTool.getJdbcTemplate().query("select * from pc_bundle_url", new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    String url = rs.getString("url");
                    String region = rs.getString("region");
                    long size = rs.getLong("size");
                    PCBundleUrl pbu = new PCBundleUrl(region, url, size);
                    map.put(region, pbu);
                }
                return null;
            }
        });
        this.pcBundleUrl = map;
    }

    public void reloadPersonbundleCountryConfig() {
        final Map<Long, String> m = new ConcurrentHashMap<Long, String>();
        dbTool.getJdbcTemplate().query("select * from person_bundle_config", new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    long userId = rs.getLong("user_id");
                    String countryCode = rs.getString("country_code");
                    m.put(userId, countryCode);
                }
                return null;
            }
        });
        this.personBundleCountryConfig = m;
    }

    public void reloadCBundleConfig() {
        List<CBundleConfig> newBundleList = dbTool.findAll(CBundleConfig.class);
        Map<Integer, List<CBundleConfig>> newbundleGroupMap = new HashMap<Integer, List<CBundleConfig>>();
        for (CBundleConfig bundleConfig : newBundleList) {
            List<CBundleConfig> subList = newbundleGroupMap.get(bundleConfig.getBundleGroup());
            if (subList == null) {
                subList = new ArrayList<CBundleConfig>();
                newbundleGroupMap.put(bundleConfig.getBundleGroup(), subList);
            }
            subList.add(bundleConfig);
        }
        this.cBundleGroupMap = newbundleGroupMap;
    }

    public void reloadBundleConfig() {
        List<UpgradeConfig> upgrades = dbTool.findAll(UpgradeConfig.class);
        this.upgradeConfigs = upgrades;

        List<BundleConfig> newBundleList = dbTool.findAll(BundleConfig.class);
        Map<Integer, List<BundleConfig>> newbundleGroupMap = new HashMap<Integer, List<BundleConfig>>();
        Map<Integer, List<ViewBundleConfig>> newViewBundleMap = new HashMap<Integer, List<ViewBundleConfig>>();
        Collections.sort(newBundleList, new Comparator<BundleConfig>() {
            @Override
            public int compare(BundleConfig o1, BundleConfig o2) {
                return ServerUtility.compare(o1.getBaseVersion(), o2.getBaseVersion());
            }
        });
        for (BundleConfig bundleConfig : newBundleList) {
            List<ViewBundleConfig> viewList = newViewBundleMap.get(bundleConfig.getBundleGroup());
            if (viewList == null) {
                viewList = new ArrayList<ViewBundleConfig>();
                newViewBundleMap.put(bundleConfig.getBundleGroup(), viewList);
            }
            viewList.add(bundleConfig.toMessage());
            LoggerService.debug("load server and check status, start loadBundleManifest, url=" + bundleConfig.getBundleUrl());

            String[] oldManifestData = getManifestData(bundleConfig.getId());
            String[] manifestData = getChecksumFileContent(bundleConfig, "manifest_");
            
            String[] manifestData_m = getChecksumFileContent(bundleConfig, "manifest_m");
            if (oldManifestData != null && oldManifestData.length == manifestData.length) {
                for (int i = 0; i < manifestData.length; i++) {
                    if (StringUtils.isEmpty(manifestData[i])) { //单点去取bundle数据的时候因为网络原因可能为空(例如单点服务器在美国，url在大陆)，这个时候用上一次成功记录去代替
                        manifestData[i] = oldManifestData[i];
                    }
                }
            }
            bundleConfig.setManifestData(manifestData);
            
            bundleConfig.setManifestData_m(manifestData_m);
            
            String[] md5 = new String[manifestData.length];
            bundleConfig.setManifestMD5(md5);
            for (int i = 0; i < manifestData.length; i++) {
                if (manifestData[i] != null) {
                    md5[i] = MD5.Encoder(manifestData[i]);
                }
            }

            String[] oldLz4ManifestData = getLz4ManifestData(bundleConfig.getId());
            String[] lz4ManifestData = getChecksumLZ4FileContent(bundleConfig, "manifest_");
            String[] lz4ManifestData_m = getChecksumLZ4FileContent(bundleConfig, "manifest_m");
            if (oldLz4ManifestData != null && oldLz4ManifestData.length == lz4ManifestData.length) {
                for (int i = 0; i < lz4ManifestData.length; i++) {
                    if (StringUtils.isEmpty(lz4ManifestData[i])) {
                        lz4ManifestData[i] = oldLz4ManifestData[i];
                    }
                }
            }

            String[] lz4Md5 = new String[lz4ManifestData.length];
            for (int i = 0; i < lz4ManifestData.length; i++) {
                if (lz4ManifestData[i] != null) {
                    lz4Md5[i] = MD5.Encoder(lz4ManifestData[i]);
                }
            }

            bundleConfig.setLz4ManifestData(lz4ManifestData);
            bundleConfig.setLz4ManifestData_m(lz4ManifestData_m);
            bundleConfig.setLz4ManifestMD5(lz4Md5);

            List<BundleConfig> subList = newbundleGroupMap.get(bundleConfig.getBundleGroup());
            if (subList == null) {
                subList = new ArrayList<BundleConfig>();
                newbundleGroupMap.put(bundleConfig.getBundleGroup(), subList);
            }
            subList.add(bundleConfig);
        }
        this.viewBundleConfGroupMap = newViewBundleMap;
        bundleGroupMap = newbundleGroupMap;
        this.bundleList = newBundleList;
    }

    public void reloadTaiqiBundleConfig() {
        List<TaiqiBundleConfig> newBundleList = dbTool.findAll(TaiqiBundleConfig.class);
        Map<Integer, List<TaiqiBundleConfig>> newbundleGroupMap = new HashMap<Integer, List<TaiqiBundleConfig>>();
        Map<Integer, List<ViewBundleConfig>> newViewBundleMap = new HashMap<Integer, List<ViewBundleConfig>>();
        Collections.sort(newBundleList, new Comparator<TaiqiBundleConfig>() {
            @Override
            public int compare(TaiqiBundleConfig o1, TaiqiBundleConfig o2) {
                return ServerUtility.compare(o1.getBaseVersion(), o2.getBaseVersion());
            }
        });
        for (TaiqiBundleConfig bundleConfig : newBundleList) {
            List<ViewBundleConfig> viewList = newViewBundleMap.get(bundleConfig.getBundleGroup());
            if (viewList == null) {
                viewList = new ArrayList<ViewBundleConfig>();
                newViewBundleMap.put(bundleConfig.getBundleGroup(), viewList);
            }
            viewList.add(bundleConfig.toMessage());

            String[] oldManifestData = getTaiqiManifestData(bundleConfig.getId());
            String[] manifestData = getTaiqiChecksumFileContent(bundleConfig, "manifest_");
            
            String[] manifestData_m = getTaiqiChecksumFileContent(bundleConfig, "manifest_m");
            if (oldManifestData != null && oldManifestData.length == manifestData.length) {
                for (int i = 0; i < manifestData.length; i++) {
                    if (StringUtils.isEmpty(manifestData[i])) {
                        manifestData[i] = oldManifestData[i];
                    }
                }
            }
            bundleConfig.setManifestData(manifestData);
            
            bundleConfig.setManifestData_m(manifestData_m);
            
            String[] md5 = new String[manifestData.length];
            bundleConfig.setManifestMD5(md5);
            for (int i = 0; i < manifestData.length; i++) {
                if (manifestData[i] != null) {
                    md5[i] = MD5.Encoder(manifestData[i]);
                }
            }

            String[] oldLz4ManifestData = getTaiqiLz4ManifestData(bundleConfig.getId());
            String[] lz4ManifestData = getTaiqiChecksumLZ4FileContent(bundleConfig, "manifest_");
            String[] lz4ManifestData_m = getTaiqiChecksumLZ4FileContent(bundleConfig, "manifest_m");
            if (oldLz4ManifestData != null && oldLz4ManifestData.length == lz4ManifestData.length) {
                for (int i = 0; i < lz4ManifestData.length; i++) {
                    if (StringUtils.isEmpty(lz4ManifestData[i])) {
                        lz4ManifestData[i] = oldLz4ManifestData[i];
                    }
                }
            }

            String[] lz4Md5 = new String[lz4ManifestData.length];
            for (int i = 0; i < lz4ManifestData.length; i++) {
                if (lz4ManifestData[i] != null) {
                    lz4Md5[i] = MD5.Encoder(lz4ManifestData[i]);
                }
            }

            bundleConfig.setLz4ManifestData(lz4ManifestData);
            bundleConfig.setLz4ManifestData_m(lz4ManifestData_m);
            bundleConfig.setLz4ManifestMD5(lz4Md5);

            List<TaiqiBundleConfig> subList = newbundleGroupMap.get(bundleConfig.getBundleGroup());
            if (subList == null) {
                subList = new ArrayList<TaiqiBundleConfig>();
                newbundleGroupMap.put(bundleConfig.getBundleGroup(), subList);
            }
            subList.add(bundleConfig);
        }
        this.viewBundleConfGroupMap.putAll(newViewBundleMap);
        taiqiBundleGroupMap = newbundleGroupMap;
        this.taiqiBundleList = newBundleList;
    }
    
    private String[] getTaiqiManifestData(int bundleId) {
        for (TaiqiBundleConfig bundle : taiqiBundleList) {
            if (bundle.getId() == bundleId) {
                return bundle.getManifestData();
            }
        }
        return null;
    }

    private String[] getManifestData(int bundleId) {
        for (BundleConfig bundle : bundleList) {
            if (bundle.getId() == bundleId) {
                return bundle.getManifestData();
            }
        }
        return null;
    }
    
    private String[] getTaiqiLz4ManifestData(int bundleId) {
        for (TaiqiBundleConfig bundle : taiqiBundleList) {
            if (bundle.getId() == bundleId) {
                return bundle.getLz4ManifestData();
            }
        }
        return null;
    }

    private String[] getLz4ManifestData(int bundleId) {
        for (BundleConfig bundle : bundleList) {
            if (bundle.getId() == bundleId) {
                return bundle.getLz4ManifestData();
            }
        }
        return null;
    }

    private static String[] BUNDLETYPENAME = new String[] { "ios", "android", "webplayer" };

    private String[] getChecksumLZ4FileContent(BundleConfig bundleConfig, String fileName) {
        String baseUrl = bundleConfig.getBundleUrl();
        String[] result = new String[3];
        for (int i = 0; i < 3; ++i) {
            if (!baseUrl.endsWith("/")) {
                baseUrl += "/";
            }
            String fileUrl = baseUrl + BUNDLETYPENAME[i] + "/lz4/" + fileName;
            try {
                byte[] fileContent = getUrlContentWithCache(fileUrl);
                if (fileContent != null) {
                    result[i] = Base64.encodeBase64String(fileContent);
                }
            } catch (Exception e) {
                if (!BUNDLETYPENAME[i].equals("webplayer")) {
                    LoggerService.error("load bundle config fileUrl " + fileUrl + " bundletype " + i + " error ", e.getMessage());
                }
            }
        }
        return result;
    }

    private byte [] getUrlContentWithCache(String fileUrl) {
        try {
            if (this.urlContentCacheMap.containsKey(fileUrl)) {
                return urlContentCacheMap.get(fileUrl).orElse(null);
            }
            String fetchUrl = fileUrl.replaceFirst("^http://[^/]+:8088/", "http://127.0.0.1:8088/");
            byte [] fileContent = ServerUtility.getUrlContent(fetchUrl);
            this.urlContentCacheMap.put(fileUrl, Optional.ofNullable(fileContent));
            return fileContent;
        } catch (Exception e) {
            LoggerService.error("load bundle config fileUrl " + fileUrl + " from cache error!", e.getMessage());
            return null;
        }
    }

    private String[] getChecksumFileContent(BundleConfig bundleConfig, String fileName) {
        String baseUrl = bundleConfig.getBundleUrl();
        String[] result = new String[3];
        for (int i = 0; i < 3; ++i) {
            if (!baseUrl.endsWith("/")) {
                baseUrl += "/";
            }
            String fileUrl = baseUrl + BUNDLETYPENAME[i] + "/" + fileName;
            try {
                byte[] fileContent = getUrlContentWithCache(fileUrl);
                if (fileContent == null) {
                    if (bundleConfig.getManifestData() != null) {
                        result[i] = bundleConfig.getManifestData()[i];
                    }
                } else {
                    result[i] = Base64.encodeBase64String(fileContent);
                }
            } catch (Exception e) {
                if (!BUNDLETYPENAME[i].equals("webplayer")) {
                    LoggerService.error("load bundle config fileUrl " + fileUrl + " bundletype " + i + " error ", e.getMessage());
                }
            }
        }
        return result;
    }

    private String[] getTaiqiChecksumLZ4FileContent(TaiqiBundleConfig bundleConfig, String fileName) {
        String baseUrl = bundleConfig.getBundleUrl();
        String[] result = new String[3];
        for (int i = 0; i < 3; ++i) {
            if (!baseUrl.endsWith("/")) {
                baseUrl += "/";
            }
            String fileUrl = baseUrl + BUNDLETYPENAME[i] + "/lz4_spinenew/" + fileName;
            try {
                byte[] fileContent = getUrlContentWithCache(fileUrl);
                if (fileContent == null) {
                    if (bundleConfig.getManifestData() != null) {
                        result[i] = bundleConfig.getManifestData()[i];
                    }
                } else {
                    result[i] = Base64.encodeBase64String(fileContent);
                }
            } catch (Exception e) {
                if (!BUNDLETYPENAME[i].equals("webplayer")) {
                    LoggerService.error("load bundle config fileUrl " + fileUrl + " bundletype " + i + " error ", e.getMessage());
                }
            }
        }
        return result;
    }

    private String[] getTaiqiChecksumFileContent(TaiqiBundleConfig bundleConfig, String fileName) {
        String baseUrl = bundleConfig.getBundleUrl();
        String[] result = new String[3];
        for (int i = 0; i < 3; ++i) {
            if (!baseUrl.endsWith("/")) {
                baseUrl += "/";
            }
            String fileUrl = baseUrl + BUNDLETYPENAME[i] + "/" + fileName;
            try {
                byte[] fileContent = getUrlContentWithCache(fileUrl);
                if (fileContent == null) {
                    //                    LoggerService.error("get checksum " + fileUrl + " error!");
                    if (bundleConfig.getManifestData() != null) {
                        result[i] = bundleConfig.getManifestData()[i];
                    }
                } else {
                    result[i] = Base64.encodeBase64String(fileContent);
                }
            } catch (Exception e) {
                if (!BUNDLETYPENAME[i].equals("webplayer")) {
                    LoggerService.error("load bundle config fileUrl " + fileUrl + " bundletype " + i + " error ", e.getMessage());
                }
            }
        }
        return result;
    }
    
    public void updateBundleConfig(BundleConfig conf) {
        dbTool.update(conf);
    }

    public BundleConfig getBundleConfig(int id) {
        for (BundleConfig config : bundleList) {
            if (config.getId() == id) {
                return config;
            }
        }
        return null;
    }

    // public UpgradeConfig getUpgradeConfig(String channel) {
    // return upgradeConfigMap.get(channel);
    // }
    public UpgradeConfig getUpgradeConfig(String channel, int language, String clientVersion, String countryCode) {
        UpgradeConfig mastUpgradeConf = null;
        UpgradeConfig upgradeConf = null;
        for (UpgradeConfig conf : this.upgradeConfigs) {
            if (StringUtils.equals(channel, conf.getChannel()) && conf.isContainsLanguage(language) && conf.isContainsCountryCode(countryCode)) {
                if (conf.getStatus(clientVersion) == UpgradeConfig.MUST_UPGRADE) {
                    mastUpgradeConf = conf;
                } else if (conf.getStatus(clientVersion) == UpgradeConfig.NEED_UPGRADE) {
                    upgradeConf = conf;
                }
            }
        }

        if (mastUpgradeConf != null) {
            return mastUpgradeConf;
        } else if (upgradeConf != null) {
            return upgradeConf;
        } else {
            return null;
        }
    }

    public List<BundleConfig> getBundleListByGroupId(int group) {
        return this.bundleGroupMap.get(group);
    }

    public List<ViewBundleConfig> getBundleMessageList(int serverId) {
        ServerInfo server = ServerManager.instance.getServerInfo(serverId);
        List<ViewBundleConfig> bundleMessageList = this.viewBundleConfGroupMap.get(server.getBundleGroup());
        if (bundleMessageList == null) {
            bundleMessageList = new ArrayList<ViewBundleConfig>();
        }
        List<ViewBundleConfig> ret = new ArrayList<ViewBundleConfig>();
        for (ViewBundleConfig conf : bundleMessageList) {
            if (conf.serverIds != null && conf.serverIds.size() > 0 && !conf.serverIds.contains(serverId)) {
                continue;
            }
            ret.add(conf);
        }
        return ret;
    }

    private List<BundleConfig> sortBundleConfigList(List<BundleConfig> bundles) {
        Collections.sort(bundles, new Comparator<BundleConfig>() {
            public int compare(BundleConfig c1, BundleConfig c2) {
                return c1.getId() - c2.getId();
            }
        });
        return bundles;
    }

    private List<BundleConfig> getBundleConfigList(List<BundleConfig> bundleList, String channel, String version, int serverId) {
        List<BundleConfig> bundles = new ArrayList<>();
        BundleConfig maxVersionConfig = null;
        for (BundleConfig config : bundleList) {
            if (config.getServerIds() != null && config.getServerIds().contains(serverId)) {
                if (ServerUtility.compare(version, config.getBaseVersion()) >= 0) {
                    if (config.isMatch(channel)) {
                        if (maxVersionConfig == null || ServerUtility.compare(config.getBaseVersion(), maxVersionConfig.getBaseVersion()) > 0) {
                            maxVersionConfig = config;
                            bundles.clear();
                            bundles.add(config);
                        } else if (ServerUtility.compare(config.getBaseVersion(), maxVersionConfig.getBaseVersion()) == 0) {
                            bundles.add(config);
                        }

                    }
                }
            }
        }
        return sortBundleConfigList(bundles);
    }

    private List<BundleConfig> getBundleConfigList(List<BundleConfig> bundleList, String channel, String version, String countryCode) {
        BundleConfig maxVersionConfig = null;
        List<BundleConfig> bundles = new ArrayList<>();
        for (BundleConfig config : bundleList) {
            if (config.getCountryList() != null && config.getCountryList().contains(countryCode)) {
                if (ServerUtility.compare(version, config.getBaseVersion()) >= 0) {
                    if (config.isMatch(channel)) {
                        if (maxVersionConfig == null || ServerUtility.compare(config.getBaseVersion(), maxVersionConfig.getBaseVersion()) > 0) {
                            maxVersionConfig = config;
                            bundles.clear();
                            bundles.add(config);
                        } else if (ServerUtility.compare(config.getBaseVersion(), maxVersionConfig.getBaseVersion()) == 0) {
                            bundles.add(config);
                        }
                    }
                }
            }
        }
        return sortBundleConfigList(bundles);
    }

    private List<BundleConfig> getBundleConfigList(List<BundleConfig> bundleList, String channel, String version) {
        BundleConfig maxVersionConfig = null;
        List<BundleConfig> bundles = new ArrayList<>();
        for (BundleConfig config : bundleList) {
            if (config.getServerIds() == null || config.getServerIds().size() == 0) {
                if (config.getCountryList() == null || config.getCountryList().size() == 0) {
                    if (ServerUtility.compare(version, config.getBaseVersion()) >= 0) {
                        if (config.isMatch(channel)) {
                            if (maxVersionConfig == null || ServerUtility.compare(config.getBaseVersion(), maxVersionConfig.getBaseVersion()) > 0) {
                                maxVersionConfig = config;
                                bundles.clear();
                                bundles.add(config);
                            } else if (ServerUtility.compare(config.getBaseVersion(), maxVersionConfig.getBaseVersion()) == 0) {
                                bundles.add(config);
                            }
                        }
                    }
                }
            }
        }
        return sortBundleConfigList(bundles);
    }

    public void addCBundleConfig(RPCGetCBundleUrl.Response response, Long accountId, int serverId, String channel, String countryCode, String version) {
        LoggerService.debug("addCBundleConfig debug, accountId={}, serverId={}, channel={}, countryCode={}", accountId, serverId, channel, countryCode);
        if (accountId != null) {
            String personCountryCode = this.personBundleCountryConfig.get(accountId);
            if (personCountryCode != null) {
                LoggerService.debug("addCBundleConfig debug, use personCountryCode, accountId={}, ipCountryCode={}, personCountryCode={}", accountId,
                        countryCode, personCountryCode);
                countryCode = personCountryCode;
            }
        }
        ServerInfo server = ServerManager.instance.getServerInfo(serverId);
        List<CBundleConfig> subBundleList = this.cBundleGroupMap.get(server.getBundleGroup());
        List<CBundleConfig> bundles = subBundleList.stream().filter(c -> c.isMatch(channel)).collect(Collectors.toList());
        if (StringUtils.isNotEmpty(countryCode)) {
            final String sortCountryCode = countryCode;
            Collections.sort(bundles, new Comparator<CBundleConfig>() {
                @Override
                public int compare(CBundleConfig o1, CBundleConfig o2) {
                    if (o1.isPriorCountry(sortCountryCode) && !o2.isPriorCountry(sortCountryCode)) {
                        return -1;
                    } else if (!o1.isPriorCountry(sortCountryCode) && o2.isPriorCountry(sortCountryCode)) {
                        return 1;
                    }
                    return Long.compare(o1.getId(), o2.getId());
                }
            });
        }
        if (bundles.size() > 0) {
            response.bundleUrlList = new ArrayList<>();
        }

        for (CBundleConfig conf : bundles) {
            if (ServerUtility.compare(version, conf.getPreviewVersion()) >= 0) {
                response.bundleUrlList.add(conf.getPreviewBundleUrl());
            } else {
                response.bundleUrlList.add(conf.getBundleUrl());
            }

        }
    }

    public void addBundleConfig(RPCGetServerList.Response response, long accountId, int serverId, String channel, String clientVersion, String manifestDataMD5, int bundleType,
            String countryCode, boolean lz4, boolean nomfd) {
        LoggerService.debug(
                "addBundleConfig debug, accountId={}, serverId={}, channel={}, clientVersion={}, manifestDataMD5={}, bundleType={}, countryCode={}, lz4={}",
                accountId, serverId, channel, clientVersion, manifestDataMD5, bundleType, countryCode, lz4);
        {
            String personCountryCode = this.personBundleCountryConfig.get(accountId);
            if (personCountryCode != null) {
                LoggerService.debug("addBundleConfig debug, use personCountryCode, accountId={}, ipCountryCode={}, personCountryCode={}", accountId,
                        countryCode, personCountryCode);
                countryCode = personCountryCode;
            }
        }
        ServerInfo server = ServerManager.instance.getServerInfo(serverId);
        List<BundleConfig> subBundleList = this.bundleGroupMap.get(server.getBundleGroup());
        List<BundleConfig> bundleConfs = getBundleConfigList(subBundleList, channel, clientVersion, serverId); // 更新维护，专为1服使用
        if (bundleConfs.size() == 0 && StringUtils.isNotEmpty(countryCode)) {
            bundleConfs = getBundleConfigList(subBundleList, channel, clientVersion, countryCode);
        }
        if (bundleConfs.size() == 0) {
            bundleConfs = getBundleConfigList(subBundleList, channel, clientVersion);
        }
        Assertion.isTrue(bundleConfs.size() > 0, "get bundleConfig error!accountId=%d,serverId=%d,channel=%s,clientVersion=%s", accountId, serverId, channel, clientVersion);
        {
            final String sortCountryCode = countryCode;
            Collections.sort(bundleConfs, new Comparator<BundleConfig>() {
                @Override
                public int compare(BundleConfig o1, BundleConfig o2) {
                    if (o1.isPriorCountry(sortCountryCode) && !o2.isPriorCountry(sortCountryCode)) {
                        return -1;
                    } else if (!o1.isPriorCountry(sortCountryCode) && o2.isPriorCountry(sortCountryCode)) {
                        return 1;
                    }
                    return Long.compare(o1.getId(), o2.getId());
                }
            });
        }

        BundleConfig bundleConf = bundleConfs.get(0);
        try {
            if (!nomfd) {
                if (!StringUtils.equals(manifestDataMD5, bundleConf.getManifestMD5(lz4, bundleType))) {
                    response.bundleManifestData = bundleConf.getManifestData(lz4, bundleType);
                }
                response.bundleManifestData_m = bundleConf.getManifestData_m(lz4, bundleType);
                response.bundleManifestDataMd5 = bundleConf.getManifestMD5(lz4, bundleType);
            }
        } catch (Exception e) {
            LoggerService.error("manifest error!", e);
        }
        response.bundleUrl = bundleConf.getBundleUrl();
        response.downloadSoundHttpUrl = bundleConf.getSoundUrl();
        response.downloadVideoHttpUrl = bundleConf.getVideoUrl();
        response.bundleUrlList = new ArrayList<>();
        response.downloadSoundHttpUrlList = new ArrayList<>();
        response.downloadVideoHttpUrlList = new ArrayList<>();
        for (BundleConfig conf : bundleConfs) {
            response.bundleUrlList.add(conf.getBundleUrl());
            response.downloadSoundHttpUrlList.add(conf.getSoundUrl());
            response.downloadVideoHttpUrlList.add(conf.getVideoUrl());
        }
    }
    
    public void addTaiqiBundleConfig(RPCTaiqiSelectServer.Response response, int serverId, String channel, String clientVersion, String manifestDataMD5,
            int bundleType, String countryCode, String channelTaiqi, boolean lz4) {
        LoggerService.debug(
                "addBunldeConfig debug, serverId={}, channel={}, clientVersion={}, manifestDataMD5={}, bundleType={}, countryCode={}, channelTaiqi={}, lz4={}",
                serverId, channel, clientVersion, manifestDataMD5, bundleType, countryCode, channelTaiqi, lz4);
        ServerInfo server = ServerManager.instance.getServerInfo(serverId);
        
        List<TaiqiBundleConfig> subTaiqiBundleList = this.taiqiBundleGroupMap.get(server.getBundleGroup());
        //基于泰奇的子渠道 + serverId 去taiqi_bundle_config寻找配置
        TaiqiBundleConfig taiqiBundleConf = TaiqiBundleConfig.getBundleConfig(subTaiqiBundleList, channelTaiqi, clientVersion, serverId);
        if(taiqiBundleConf == null  && StringUtils.isNotEmpty(countryCode)) {
            //基于泰奇的子渠道 忽略 serverId 去taiqi_bundle_config寻找配置            
        	taiqiBundleConf = TaiqiBundleConfig.getBundleConfig(subTaiqiBundleList, channelTaiqi, clientVersion);
        }

        if (taiqiBundleConf == null) {
            //基于原有的channel + serverId 去taiqi_bundle_config寻找配置            
            taiqiBundleConf = TaiqiBundleConfig.getBundleConfig(subTaiqiBundleList, channel, clientVersion, serverId);
        }

        if (taiqiBundleConf == null && StringUtils.isNotEmpty(countryCode)) {
            //基于原有的channel 忽略 serverId 去taiqi_bundle_config寻找配置            
            taiqiBundleConf = TaiqiBundleConfig.getBundleConfig(subTaiqiBundleList, channel, clientVersion);
        }

        if (taiqiBundleConf != null) {
            response.bundleUrl = taiqiBundleConf.getBundleUrl();
            try {
                if (!StringUtils.equals(manifestDataMD5, taiqiBundleConf.getManifestMD5(lz4, bundleType))) {
                    response.bundleManifestData = taiqiBundleConf.getManifestData(lz4, bundleType);
                }
                response.bundleManifestData_m = taiqiBundleConf.getManifestData_m(lz4, bundleType);
            } catch (Exception e) {
                LoggerService.error("manifest error!", e);
            }
            LoggerService.debug("addBunldeConfig debug, bundleUrl={}, getFromTaiqiBundleConf", taiqiBundleConf.getBundleUrl());
            return;
        }

        //回到原来的逻辑，去bundle_config表去寻找配置
        List<BundleConfig> subBundleList = this.bundleGroupMap.get(server.getBundleGroup());
        BundleConfig bundleConf = BundleConfig.getBundleConfig(subBundleList, channel, clientVersion, serverId);
        if (bundleConf == null && StringUtils.isNotEmpty(countryCode)) {
            bundleConf = BundleConfig.getBundleConfig(subBundleList, channel, clientVersion, countryCode);
        }
        if (bundleConf == null) {
            bundleConf = BundleConfig.getBundleConfig(subBundleList, channel, clientVersion);
        }
        try {
            if (!StringUtils.equals(manifestDataMD5, bundleConf.getManifestMD5(lz4, bundleType))) {
                response.bundleManifestData = bundleConf.getManifestData(lz4, bundleType);
            }
            response.bundleManifestData_m = bundleConf.getManifestData_m(lz4, bundleType);
        } catch (Exception e) {
            LoggerService.error("manifest error!", e);
        }
        response.bundleUrl = bundleConf.getBundleUrl();
        LoggerService.debug("addBunldeConfig debug, bundleUrl={}", bundleConf.getBundleUrl());
    }

    public PCBundleUrl getPCBundleUrl(String region) {
        return this.pcBundleUrl.get(region);
    }
}

//
