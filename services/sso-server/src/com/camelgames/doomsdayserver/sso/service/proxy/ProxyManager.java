package com.camelgames.doomsdayserver.sso.service.proxy;

import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.io.IOUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.mina.core.filterchain.DefaultIoFilterChainBuilder;
import org.apache.mina.core.future.ConnectFuture;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.ProtocolCodecFilter;
import org.apache.mina.transport.socket.nio.NioProcessor;
import org.apache.mina.transport.socket.nio.NioSocketConnector;

import com.camelgames.doomsdayserver.sso.bean.HostInfo;
import com.camelgames.doomsdayserver.sso.bean.ServerInfo;
import com.camelgames.doomsdayserver.sso.bean.UserAccount;
import com.camelgames.doomsdayserver.sso.service.AccountService;
import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.doomsdayserver.sso.service.ServerManager;
import com.camelgames.doomsdayserver.sso.service.SystemConfigService;
import com.camelgames.storage.RamCache;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class ProxyManager {
    public static ProxyManager instance = new ProxyManager();

    /**
     * 针对国家的全局代理系统
     * 
     * key: hostId
     * 
     * value: (key: countryCode)
     */
    Map<String, Map<String, List<ProxyItem>>> hostProxyMap = new ConcurrentHashMap<String, Map<String, List<ProxyItem>>>();
    /*
     * key: proxy ip+port
     */
    Map<String, ProxyItem> proxyMap = new ConcurrentHashMap<String, ProxyItem>();

    /**
     * 原来的针对单个服务器的代理系统，国家只能统一在syste_config表中配置
     * 
     * key: hostId
     */
    Map<String, ProxyItem> customServerProxyMap = new ConcurrentHashMap<String, ProxyItem>();

    /**
     * 针对大陆地区的备用代理系统
     *
     * 比较古老的设计，现在已经停用
     * key: proxy ip + port
     * 
     */
    @Deprecated
    Map<String, ProxyItem> cnAppaBackupServerProxyMap = new ConcurrentHashMap<String, ProxyItem>();
    /**
     * 大陆地区备用代理系统的ip列表
     * 比较古老的设计，现在已经停用
     */
    @Deprecated
    List<String> cnAppaBackupServerProxyIpList = Collections.synchronizedList(new ArrayList<String>());

    /**
     * 美国地区的代理系统，主要应对t-mobile用户无法访问部分aws服务器的情况
     * 
     * key: proxy ip + port
     */
    Map<String, ProxyItem> usBackupServerProxyMap = new ConcurrentHashMap<String, ProxyItem>();

    /**
     * 针对个人的调试代理系统，测试使用
     * 
     * key: userId
     * 
     * value: (key: countryCode)
     * 
     */
    Map<Long, Map<String, ProxyItem>> personProxyMap = Maps.newConcurrentMap();

    /**
     * key: proxy ip + port
     */
    Map<String, ProxyItem> personProxyDataMap = Maps.newConcurrentMap();

    /**
     * 针对单服务器不同国家的代理支持
     * 
     * key: hostId
     * 
     * value: (key: countryCode)
     */
    Map<String, Map<String, ProxyItem>> customServerCountryProxyMap = Maps.newConcurrentMap();

    /**
     * key: proxy ip + port
     */
    Map<String, ProxyItem> customServerCountryProxyDataMap = Maps.newConcurrentMap();

    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    //用于最老的国内appa代理验证，已经废弃
    @Deprecated
    ScheduledExecutorService appoHttpDNSExecutor = Executors.newScheduledThreadPool(10);

    /**
     * 加速代理检查的线程池
     */
    ScheduledExecutorService proxyCheckExecutor = Executors.newScheduledThreadPool(20);

    //用于最老的国内appa代理验证，已经废弃
    @Deprecated
    RamCache appaIpCache = new RamCache();
    //用于最老的国内appa代理验证，已经废弃
    @Deprecated
    RamCache cnAppaUserLastProxyIpCache = new RamCache();

    //用于最老的国内appa代理验证，已经废弃
    @Deprecated
    RamCache wwyIpCache = new RamCache();
    //用于最老的国内appa代理验证，已经废弃
    @Deprecated
    RamCache cnWwyUserLastProxyIpCache = new RamCache();

    //用于最老的国内appa代理验证，已经废弃
    @Deprecated
    long validHttpDnsTime = Time.nowLong();

    //用于最老的国内appa代理验证，已经废弃
    @Deprecated
    long validWwyHttpDnsTime = Time.nowLong();

    /**
     * 校验proxy连接性用的数据结构
     */
    NioProcessor checkProcessor = new NioProcessor(Executors.newFixedThreadPool(20));
    private long lastLoadProxyTime = 0;

    public void load() {
        final int updateInterval = 60 * 1000;

        executor.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastLoadProxyTime < updateInterval / 2) {
                    return;
                }

                try {
                    LoggerService.debug("load proxy normal start");
                    loadProxy();
                    LoggerService.debug("load proxy normal end");
                } catch (Exception e) {
                    LoggerService.error("loadProxy failed.", e);
                }
                try {
                    LoggerService.debug("load proxy custom start");
                    loadCustomProxy();
                    LoggerService.debug("load proxy custom end");
                } catch (Exception e) {
                    LoggerService.error("loadCustomProxy failed.", e);
                }
                try {
                    LoggerService.debug("load proxy CNAppaBackup start");
                    loadCNAppaBackupProxy();
                    LoggerService.debug("load proxy CNAppaBackup end");
                } catch (Exception e) {
                    LoggerService.error("loadCNAppaBackupProxy failed.", e);
                }
                try {
                    LoggerService.debug("load proxy UsBackup start");
                    loadUSBackupProxy();
                    LoggerService.debug("load proxy UsBackup end");
                } catch (Exception e) {
                    LoggerService.error("loadUSBackupProxy failed.", e);
                }

                try {
                    LoggerService.debug("load proxy person start");
                    loadPersonProxy();
                    LoggerService.debug("load proxy person end");
                } catch (Exception e) {
                    LoggerService.error("load person Proxy failed.", e);
                }

                try {
                    LoggerService.debug("load proxy new custom start");
                    loadCustomCountryProxy();
                    LoggerService.debug("load proxy new custom end");
                } catch (Exception e) {
                    LoggerService.error("load new custom proxy failed.", e);
                }
                lastLoadProxyTime = currentTime;
            }

        }, 0, updateInterval, TimeUnit.MILLISECONDS);
    }

    private void loadPersonProxy() {
        final Map<String, ProxyItem> newProxyMap = new HashMap<String, ProxyItem>();
        final Map<String, ProxyItem> oldProxyMap = new HashMap<String, ProxyItem>(personProxyDataMap);
        final Map<Long, Map<String, ProxyItem>> newPersonProxyMap = Maps.newHashMap();
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<Map<String, Object>> proxyData = dbTool.getJdbcTemplate().queryForList("select user_id, country_code, proxy_ip ,base_port from person_proxy");

        for (Map<String, Object> dataItem : proxyData) {
            String countryCode = (String) dataItem.get("country_code");
            String ip = (String) dataItem.get("proxy_ip");
            int basePort = (Integer) dataItem.get("base_port");
            long userId = (Long) dataItem.get("user_id");
            UserAccount account = AccountService.instance.getUserAccount(userId);
            if (account == null) {
                continue;
            }
            int port = account.getServerId() + basePort;
            String key = getProxyKey(ip, port);
            ProxyItem proxyItem = newProxyMap.get(key);
            if (proxyItem == null) {
                proxyItem = oldProxyMap.remove(key);
                if (proxyItem == null) {
                    proxyItem = new ProxyItem();
                    proxyItem.setIp(ip);
                    proxyItem.setPort(port);
                }
                newProxyMap.put(key, proxyItem);
            }
            if (newPersonProxyMap.containsKey(account.getId())) {
                newPersonProxyMap.get(account.getId()).put(countryCode, proxyItem);
            } else {
                Map<String, ProxyItem> m = Maps.newHashMap();
                m.put(countryCode, proxyItem);
                newPersonProxyMap.put(account.getId(), m);
            }
        }

        for (ProxyItem proxyItem : oldProxyMap.values()) {
            releaseProxy(proxyItem);
        }
        checkTcpProxy(newProxyMap.values());
        this.personProxyDataMap = newProxyMap;
        this.personProxyMap = newPersonProxyMap;
    }

    private void loadCustomCountryProxy() {
        final Map<String, ProxyItem> newProxyMap = new HashMap<String, ProxyItem>();
        final Map<String, ProxyItem> oldProxyMap = new HashMap<String, ProxyItem>(customServerCountryProxyDataMap);
        Map<String, Map<String, ProxyItem>> newCustomServerCountryProxyMap = Maps.newHashMap();

        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<Map<String, Object>> proxyData = dbTool.getJdbcTemplate().queryForList("select host_id, country_code, proxy_ip ,base_port from host_custom_proxy");
        Set<String> validHostId = new HashSet<String>();
        validHostId.addAll(ServerManager.instance.getValidHostExceptAuditMap().keySet());
        validHostId.add("0"); //在host_custom_proxy中增加对审核服的支持，方便CN地区测试

        for (Map<String, Object> dataItem : proxyData) {
            String hostId = (String) dataItem.get("host_id");
            if (!validHostId.contains(hostId)) {
                continue;
            }
            String ip = (String) dataItem.get("proxy_ip");
            String countryCode = (String) dataItem.get("country_code");
            int basePort = (Integer) dataItem.get("base_port");
            int port = basePort + Integer.parseInt(hostId);

            String key = getProxyKey(ip, port);
            ProxyItem proxyItem = newProxyMap.get(key);
            if (proxyItem == null) {
                proxyItem = oldProxyMap.remove(key);
                if (proxyItem == null) {
                    proxyItem = new ProxyItem();
                    proxyItem.setIp(ip);
                    proxyItem.setPort(port);
                }
                newProxyMap.put(key, proxyItem);
            }

            if (newCustomServerCountryProxyMap.containsKey(hostId)) {
                newCustomServerCountryProxyMap.get(hostId).put(countryCode, proxyItem);
            } else {
                Map<String, ProxyItem> m = Maps.newHashMap();
                m.put(countryCode, proxyItem);
                newCustomServerCountryProxyMap.put(hostId, m);
            }
        }

        for (ProxyItem proxyItem : oldProxyMap.values()) {
            releaseProxy(proxyItem);
        }
        checkTcpProxy(newProxyMap.values());
        customServerCountryProxyDataMap = newProxyMap;
        customServerCountryProxyMap = newCustomServerCountryProxyMap;
    }

    private void loadUSBackupProxy() {

        final Map<String, ProxyItem> newProxyMap = new ConcurrentHashMap<String, ProxyItem>();
        final Map<String, ProxyItem> oldProxyMap = new ConcurrentHashMap<String, ProxyItem>(usBackupServerProxyMap);

        String ip = SystemConfigService.instance.getString("us_backup_proxy");
        if (ip != null && !StringUtils.isEmpty(ip)) {
            int basePort = 6000;
            if (ip.indexOf(":") != -1) {
                int k = ip.indexOf(":");
                basePort = Integer.parseInt(ip.substring(k + 1));
                ip = ip.substring(0, k);
            }

            for (HostInfo hostInfo : ServerManager.instance.getValidHostExceptAuditMap().values()) {
                if (StringUtils.isEmpty(ip)) {
                    continue;
                }
                int port = Integer.parseInt(hostInfo.getId()) + basePort;
                String key = getProxyKey(ip, port);

                ProxyItem proxyItem = oldProxyMap.remove(key);
                if (proxyItem == null) {
                    proxyItem = new ProxyItem();
                }
                proxyItem.setIp(ip);
                proxyItem.setPort(port);
                newProxyMap.put(key, proxyItem);
            }
            for (ProxyItem proxyItem : oldProxyMap.values()) {
                releaseProxy(proxyItem);
            }
        }
        usBackupServerProxyMap = newProxyMap;
        checkTcpProxy(newProxyMap.values());
    }

    private String getProxyKey(String ip, int port) {
        return ip + ":" + port;
    }

    private void loadCNAppaBackupProxy() {
        final Map<String, ProxyItem> newProxyMap = new ConcurrentHashMap<String, ProxyItem>();
        final Map<String, ProxyItem> oldProxyMap = new ConcurrentHashMap<String, ProxyItem>(cnAppaBackupServerProxyMap);
        List<String> newIpList = Collections.synchronizedList(new ArrayList<String>());

        String ipString = SystemConfigService.instance.getString("cn_appa_backup_proxy");

        if (!StringUtils.isEmpty(ipString)) {
            for (String ip : ipString.split(",")) {
                newIpList.add(ip);
            }
        }

        for (HostInfo hostInfo : ServerManager.instance.getValidHostExceptAuditMap().values()) {
            for (String ip : newIpList) {
                int port = Integer.parseInt(hostInfo.getId()) + 6000;
                String key = getProxyKey(ip, port);

                ProxyItem proxyItem = oldProxyMap.remove(key);
                if (proxyItem == null) {
                    proxyItem = new ProxyItem();
                }
                proxyItem.setIp(ip);
                proxyItem.setPort(port);
                newProxyMap.put(key, proxyItem);
            }
        }
        for (ProxyItem proxyItem : oldProxyMap.values()) {
            releaseProxy(proxyItem);
        }
        cnAppaBackupServerProxyMap = newProxyMap;
        cnAppaBackupServerProxyIpList = newIpList;
        checkTcpProxy(newProxyMap.values());
    }

    private void loadProxy() {
        final Map<String, Map<String, List<ProxyItem>>> newHostProxyMap = new HashMap<String, Map<String, List<ProxyItem>>>();
        final Map<String, ProxyItem> newProxyMap = new HashMap<String, ProxyItem>();
        final Map<String, ProxyItem> oldProxyMap = new HashMap<String, ProxyItem>(proxyMap);
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");

        List<Map<String, Object>> proxyData = dbTool.getJdbcTemplate().queryForList("select country_code, ip ,base_port from country_proxy");

        for (HostInfo hostInfo : ServerManager.instance.getValidHostExceptAuditMap().values()) {
            Map<String, List<ProxyItem>> map = new HashMap<String, List<ProxyItem>>();
            newHostProxyMap.put(hostInfo.getId(), map);
            for (Map<String, Object> dataItem : proxyData) {
                String countryCode = (String) dataItem.get("country_code");
                String ip = (String) dataItem.get("ip");
                int basePort = (Integer) dataItem.get("base_port");
                int port = basePort + Integer.parseInt(hostInfo.getId());
                String key = getProxyKey(ip, port);
                List<ProxyItem> list = map.get(countryCode);
                if (list == null) {
                    list = new ArrayList<ProxyItem>();
                    map.put(countryCode, list);
                }
                ProxyItem proxyItem = newProxyMap.get(key);
                if (proxyItem == null) {
                    proxyItem = oldProxyMap.remove(key);
                    if (proxyItem == null) {
                        proxyItem = new ProxyItem();
                        proxyItem.setIp(ip);
                        proxyItem.setPort(port);
                    }
                    newProxyMap.put(key, proxyItem);
                }
                list.add(proxyItem);
            }
        }
        for (ProxyItem proxyItem : oldProxyMap.values()) {
            releaseProxy(proxyItem);
        }
        hostProxyMap = newHostProxyMap;
        proxyMap = newProxyMap;
        checkTcpProxy(newProxyMap.values());
    }

    private void checkTcpProxy(Collection<ProxyItem> items) {
        List<Callable<Object>> taskList = Lists.newArrayList();
        for (final ProxyItem item : items) {
            Callable<Object> call = new Callable<Object>() {
                @Override
                public Object call() throws Exception {
                    checkTcpProxy(item);
                    return null;
                }
            };
            taskList.add(call);
        }
        try {
            proxyCheckExecutor.invokeAll(taskList);
        } catch (Exception e) {
            LoggerService.error("check tcp proxy error!", e);
        }
    }

    private void loadCustomProxy() {

        final Map<String, ProxyItem> newProxyMap = new HashMap<String, ProxyItem>();
        final Map<String, ProxyItem> oldProxyMap = new HashMap<String, ProxyItem>(customServerProxyMap);
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");

        List<Map<String, Object>> proxyData = dbTool.getJdbcTemplate().queryForList("select id, proxy_ip ,proxy_tcp_port from host_info");
        Set<String> validHostId = ServerManager.instance.getValidHostExceptAuditMap().keySet();
        for (Map<String, Object> dataItem : proxyData) {
            String hostId = (String) dataItem.get("id");
            if (!validHostId.contains(hostId)) {
                continue;
            }
            String ip = (String) dataItem.get("proxy_ip");
            int port = dataItem.get("proxy_tcp_port") == null ? 0 : (Integer) dataItem.get("proxy_tcp_port");
            if (!StringUtils.isEmpty(ip) && port > 0) {
                ProxyItem proxyItem = oldProxyMap.remove(hostId);
                if (proxyItem == null) {
                    proxyItem = new ProxyItem();
                } else if (!StringUtils.equals(proxyItem.getIp(), ip) || port != proxyItem.getPort()) {
                    releaseProxy(proxyItem);
                }
                proxyItem.setIp(ip);
                proxyItem.setPort(port);
                newProxyMap.put(hostId, proxyItem);
            }
        }

        for (ProxyItem proxyItem : oldProxyMap.values()) {
            releaseProxy(proxyItem);
        }
        checkTcpProxy(newProxyMap.values());
        customServerProxyMap = newProxyMap;
    }

    private void releaseProxy(ProxyItem proxyItem) {
        proxyItem.setProxyIoSession(null);
        if (proxyItem.getProxyConnector() != null) {
            proxyItem.getProxyConnector().dispose();
            proxyItem.setProxyConnector(null);
        }
    }

    private void checkTcpProxy(ProxyItem proxyItem) {
        try {
            if (proxyItem.getProxyIoSession() == null || !proxyItem.getProxyIoSession().isConnected()) {
                releaseProxy(proxyItem);
                connect(proxyItem);
            }
            IoSession ioSession = proxyItem.getProxyIoSession();
            if (ioSession != null && ioSession.isConnected()) {
                ProxyTcpHandler.instance.checkSession(proxyItem);
            }
        } catch (Exception e) {
            LoggerService.error("check proxy host {} port {} failed", proxyItem.getIp(), proxyItem.getPort(), e.getMessage());
            proxyItem.setTcpProxyOk(false);
        }
    }

    private void connect(ProxyItem proxyItem) throws InterruptedException {
        NioSocketConnector connector = new NioSocketConnector(checkProcessor);
        proxyItem.setProxyConnector(connector);
        connector.setConnectTimeoutMillis(5000);
        connector.setHandler(ProxyTcpHandler.instance);
        DefaultIoFilterChainBuilder chain = connector.getFilterChain();
        chain.addLast("codec", new ProtocolCodecFilter(new MessagePackCodecFactory()));
        ConnectFuture cf = connector.connect(new InetSocketAddress(proxyItem.getIp(), proxyItem.getPort()));
        IoSession ioSession = cf.await().getSession();
        proxyItem.setProxyIoSession(ioSession);
    }

    private ProxyItem getCustomCountryProxy(String hostId, String countryCode) {
        Map<String, ProxyItem> m = this.customServerCountryProxyMap.get(hostId);
        if (m == null) {
            return null;
        } else {
            return m.get(countryCode);
        }
    }

    public List<ProxyItem> getHostProxyList(String hostId, String countryCode) {
        if (countryCode == null) {
            return null;
        }
        if (SystemConfigService.instance.getProxyCountry().contains(countryCode)) { // 针对单服务器的代理机制
            if (customServerProxyMap.containsKey(hostId) && customServerProxyMap.get(hostId).isTcpProxyOk()) {
                return Stream.of(customServerProxyMap.get(hostId)).collect(Collectors.toList());
            }
        }

        {
            ProxyItem proxy = getCustomCountryProxy(hostId, countryCode);
            if (proxy != null && proxy.isTcpProxyOk()) {
                return Stream.of(proxy).collect(Collectors.toList());
            }
        }

        if (hostProxyMap.containsKey(hostId)) {
            Map<String, List<ProxyItem>> map = hostProxyMap.get(hostId);
            if (map.containsKey(countryCode)) {
                List<ProxyItem> proxyItems = new ArrayList<ProxyItem>();
                for (ProxyItem item : map.get(countryCode)) {
                    if (item.isTcpProxyOk()) {
                        proxyItems.add(item);
                    }
                }
                return proxyItems;
            }
        }
        return null;
    }
    public ProxyItem getHostProxy(String hostId, String countryCode) {
        List<ProxyItem> items = getHostProxyList(hostId, countryCode);
        if (items == null || items.size() == 0) {
            return null;
        } else {
            if (items.size() > 1){
                Collections.shuffle(items);
            }
            return items.get(0);
        }
    }

    public String checkAndGetAppaCNBackupProxyUrl(UserAccount account, String countryCode, String ip, ProxyItem proxy) {
        String proxyUrl = null;
        if (StringUtils.equals(countryCode, "CN")) {
            String userLastProxyIp = (String) cnAppaUserLastProxyIpCache.get("" + account.getId());
            if (AccountService.instance.isUserLastLoginFailed(account)) {
                if (StringUtils.equals(userLastProxyIp, proxy.getIp())) {
                    LoggerService.debug("found last login failed user {}", account.getId());
                    if (cnAppaBackupServerProxyIpList.size() > 0) {
                        String serverProxyIp = cnAppaBackupServerProxyIpList.get((int) (cnAppaBackupServerProxyIpList.size() * Math.random()));
                        String key = getProxyKey(serverProxyIp, proxy.getPort());
                        ProxyItem backUpProxy = this.cnAppaBackupServerProxyMap.get(key);
                        if (backUpProxy.isTcpProxyOk()) {
                            proxyUrl = backUpProxy.getUrl();
                            cnAppaUserLastProxyIpCache.set("" + account.getId(), backUpProxy.getIp());
                            LoggerService.debug("user {} backup proxy {}", account.getId(), proxyUrl);
                        }
                    }
                }
            } else {
                if (!StringUtils.isEmpty(userLastProxyIp)) {
                    proxyUrl = userLastProxyIp + ":" + proxy.getPort();
                }
            }
        }
        if (proxyUrl == null) {
            proxyUrl = checkAndGetAppaUrl(account, countryCode, ip, proxy);
            cnAppaUserLastProxyIpCache.set("" + account.getId(), proxy.getIp(), Time.Hour);
        }
        return proxyUrl;
    }

    public String checkAndGetWwyCNBackupProxyUrl(UserAccount account, String countryCode, String ip, ProxyItem proxy) {
        String proxyUrl = null;
        if (StringUtils.equals(countryCode, "CN")) {
            String userLastProxyIp = (String) cnWwyUserLastProxyIpCache.get("" + account.getId());
            if (AccountService.instance.isUserLastLoginFailed(account)) {
                if (StringUtils.equals(userLastProxyIp, proxy.getIp())) {
                    LoggerService.debug("found last login failed user {}", account.getId());
                    if (cnAppaBackupServerProxyIpList.size() > 0) {
                        String serverProxyIp = cnAppaBackupServerProxyIpList.get((int) (cnAppaBackupServerProxyIpList.size() * Math.random()));
                        String key = getProxyKey(serverProxyIp, proxy.getPort());
                        ProxyItem backUpProxy = this.cnAppaBackupServerProxyMap.get(key);
                        if (backUpProxy.isTcpProxyOk()) {
                            proxyUrl = backUpProxy.getUrl();
                            cnWwyUserLastProxyIpCache.set("" + account.getId(), backUpProxy.getIp());
                            LoggerService.debug("user {} backup proxy {}", account.getId(), proxyUrl);
                        }
                    }
                }
            } else {
                if (!StringUtils.isEmpty(userLastProxyIp)) {
                    proxyUrl = userLastProxyIp + ":" + proxy.getPort();
                }
            }
        }
        if (proxyUrl == null) {
            proxyUrl = checkAndGetWwyUrl(account, countryCode, ip, proxy);
            cnWwyUserLastProxyIpCache.set("" + account.getId(), proxy.getIp(), Time.Hour);
        }
        return proxyUrl;
    }

    public static String callWithTimeout(String host, String url, int timeout) {
        HttpURLConnection conn = null;
        String request = "http://" + host + (StringUtils.isEmpty(url) ? "" : url);
        int maxTimeout = 15000;
        if (maxTimeout < timeout || timeout == 0) {
            timeout = maxTimeout;
        }
        try {
            conn = (HttpURLConnection) (new URL(request)).openConnection();
            conn.setConnectTimeout(timeout);
            conn.setReadTimeout(timeout);
            conn.setRequestProperty("Content-type", "text/plain;charset=UTF-8");
            conn.setRequestMethod("GET");
            conn.connect();
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                String responseStr = IOUtil.toString(conn.getInputStream(), "utf-8");
                LoggerService.trace("http call successed, url {}, response {}", request, responseStr);
                return responseStr;
            } else {
                LoggerService.trace("http call failed, url {}, code {}", request, responseCode);
            }

        } catch (Exception e) {
            LoggerService.debug("http call failed, url {}, message  {} class type {}", request, e.getMessage(), e.getClass().getName());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        return null;
    }

    public String checkAndGetWwyUrl(UserAccount account, String countryCode, final String ip, ProxyItem proxy) {
        String proxyUrl = null;
        if (StringUtils.equals(countryCode, "CN")) {
            String appaIp = (String) wwyIpCache.get(ip);
            if (appaIp == null) {
                try {
                    final String httpDnsIp = SystemConfigService.instance.getString("wwy_httpdns_server_ip");
                    if (StringUtils.isNotEmpty(httpDnsIp) && validWwyHttpDnsTime < Time.nowLong()) {
                        appaIp = appoHttpDNSExecutor.submit(new Callable<String>() {
                            @Override
                            public String call() throws Exception {
                                String resultStr = callWithTimeout("httpdns.xinsdn.net",
                                        "/httpdns?user=camel&password=eTQBUddIon1d6B8G&host=waocn.wwy.camelgame.cn&clientip=" + ip, 1500);
                                if (StringUtils.isNotEmpty(resultStr)) {
                                    Map map = JsonUtils.fromStringToMap(resultStr);
                                    if (map.containsKey("ips")) {
                                        List<String> ips = (List<String>) map.get("ips");
                                        if (ips != null && ips.size() > 0) {
                                            return ips.get((int) (ips.size() * Math.random()));
                                        }
                                    }
                                }
                                return null;
                            }
                        }).get(2000, TimeUnit.MILLISECONDS);
                    }
                } catch (Exception e) {
                    LoggerService.error("call wwy http dns failed, ip " + ip, e);
                    validWwyHttpDnsTime = Time.nowLong() + 5 * Time.Minute;
                }
            }
            if (appaIp != null) {
                proxyUrl = appaIp + ":" + proxy.getPort();
                wwyIpCache.set(ip, appaIp);
                LoggerService.debug("user {} wwy httpdns proxy {}", account.getId(), proxyUrl);
            }
        }

        if (proxyUrl == null) {
            proxyUrl = proxy.getUrl();
        }
        return proxyUrl;
    }

    public String checkAndGetAppaUrl(UserAccount account, String countryCode, final String ip, ProxyItem proxy) {
        String proxyUrl = null;
        if (StringUtils.equals(countryCode, "CN")) {
            String appaIp = (String) appaIpCache.get(ip);
            if (appaIp == null) {
                try {
                    final String httpDnsIp = SystemConfigService.instance.getString("httpdns_server_ip");
                    if (StringUtils.isNotEmpty(httpDnsIp) && validHttpDnsTime < Time.nowLong()) {
                        appaIp = appoHttpDNSExecutor.submit(new Callable<String>() {
                            @Override
                            public String call() throws Exception {
                                String resultStr = ServerUtility.call(httpDnsIp, "/?ws_domain=waocn.appa.camelgame.cn&ws_ret_type=json&ws_cli_IP=" + ip);
                                if (StringUtils.isNotEmpty(httpDnsIp)) {
                                    Map map = JsonUtils.fromStringToMap(resultStr);
                                    if (map.containsKey("data")) {
                                        if (((Map) map.get("data")).containsKey("waocn.appa.camelgame.cn")) {
                                            List<String> ips = (List<String>) ((Map) ((Map) map.get("data")).get("waocn.appa.camelgame.cn")).get("ips");
                                            if (ips != null && ips.size() > 0) {
                                                return ips.get((int) (ips.size() * Math.random()));
                                            }
                                        }
                                    }
                                }
                                return null;
                            }
                        }).get(2000, TimeUnit.MILLISECONDS);
                    }
                } catch (Exception e) {
                    LoggerService.error("call appa http dns failed, ip " + ip, e);
                    validHttpDnsTime = Time.nowLong() + 5 * Time.Minute;
                }
            }
            if (appaIp != null) {
                proxyUrl = appaIp + ":" + proxy.getPort();
                appaIpCache.set(ip, appaIp);
                LoggerService.debug("user {} appa httpdns proxy {}", account.getId(), proxyUrl);
            }
        }

        if (proxyUrl == null) {
            proxyUrl = proxy.getUrl();
        }
        return proxyUrl;
    }

    public String getUSBackupUrl(ServerInfo serverInfo) {
        String ip = SystemConfigService.instance.getString("us_backup_proxy");
        if (!StringUtils.isEmpty(ip)) {
            int basePort = 6000;
            if (ip.indexOf(":") != -1) {
                int k = ip.indexOf(":");
                basePort = Integer.parseInt(ip.substring(k + 1));
                ip = ip.substring(0, k);
            }
            int port = Integer.parseInt(serverInfo.getHostId()) + basePort;
            String proxyKey = this.getProxyKey(ip, port);
            ProxyItem proxy = this.usBackupServerProxyMap.get(proxyKey);
            if (proxy != null && proxy.isTcpProxyOk()) {
                return proxy.getUrl();
            }
        }
        return null;
    }

    public String checkAndGetUSProxyUrl(UserAccount account, String userIp, String countryCode, ServerInfo serverInfo, boolean ipv6) {
        String proxyUrl = null;
        if (StringUtils.equals(countryCode, "US") || StringUtils.equals(countryCode, "CA") || ipv6) {
            String ip = SystemConfigService.instance.getString("us_backup_proxy");

            if (!StringUtils.isEmpty(ip)) {
                int basePort = 6000;
                if (ip.indexOf(":") != -1) {
                    int k = ip.indexOf(":");
                    basePort = Integer.parseInt(ip.substring(k + 1));
                    ip = ip.substring(0, k);
                }
                int port = Integer.parseInt(serverInfo.getHostId()) + basePort;
                String proxyKey = this.getProxyKey(ip, port);
                ProxyItem proxy = this.usBackupServerProxyMap.get(proxyKey);
                if (proxy != null && proxy.isTcpProxyOk()) {
                    String lastServerUrl = AccountService.instance.getUserLastServerUrl(account.getId());
                    if (account.getLastLoginTime() == 0) {
                        LoggerService.debug("found first login user {}", account.getId());
                        proxyUrl = proxy.getUrl();
                        LoggerService.debug("us user {} first login, use proxy {}", account.getId(), proxyUrl);
                    } else {
                        if (AccountService.instance.isUserLastLoginFailed(account)) {
                            LoggerService.debug("found us last login failed user {}, last url is {}", account.getId(), lastServerUrl);
                            if (StringUtils.equals(lastServerUrl, serverInfo.getHostInfo().getServerUrl())) {
                                proxyUrl = proxy.getUrl();
                                LoggerService.debug("us user {} last server url failed, use proxy {}", account.getId(), proxyUrl);
                            }
                        } else {
                            if (StringUtils.equals(lastServerUrl, proxy.getUrl())) {
                                proxyUrl = proxy.getUrl();
                                LoggerService.debug("us user {} use last successed proxy {}", account.getId(), proxyUrl);
                            } else {
                                boolean tMobile = userIp != null && userIp.startsWith("172.58."); //tmobile的用户默认走代理
                                boolean rogersWireless = userIp != null && userIp.startsWith("72.143."); //CA的rogers wireless的用户默认走代理
                                if (tMobile || rogersWireless || ipv6) {
                                    proxyUrl = proxy.getUrl();
                                    LoggerService.debug("us user {} ip {} use proxy {}", account.getId(), userIp, proxyUrl);
                                }
                            }
                        }
                    }
                }
            }
        }

        return proxyUrl;
    }

    public static boolean ipv6Compatible(String ip) {
        if (!StringUtils.isEmpty(ip)) {
            for (int i = 0; i < ip.length(); ++i) {
                Character c = ip.charAt(i);
                if (c != '.' && c != ':' && (c < '0' || c > '9')) {
                    return true;
                }
            }
            return false;
        } else {
            return false;
        }
    }

    public List<String> getServerUrlList(UserAccount account, String countryCode, ServerInfo serverInfo, boolean ipv6) {
        List<String> serverUrlList = null;
        {
            //针对个人设置的加速代理地址优先级最高，这一种一般是特殊调试用途或者给VIP使用的
            ProxyItem proxy = ProxyManager.instance.getAccountProxy(account.getId(), countryCode);
            if (proxy != null && proxy.isTcpProxyOk()) {
                serverUrlList = Stream.of(proxy.getUrl()).collect(Collectors.toList());
            }
        }

        if (serverUrlList == null) {
            //基于国家/服务器寻找合适的加速代理列表
            List<ProxyItem> proxyList = ProxyManager.instance.getHostProxyList(serverInfo.getHostInfo().getId(), countryCode);
            boolean useTcpProxy = proxyList != null && proxyList.size() > 0;

            if (useTcpProxy && (serverInfo.getId() != 0 || StringUtils.equals(countryCode, "CN"))) { //针对中国的IP,审核服如果有代理就走代理
                serverUrlList = proxyList.stream().map(item -> item.getUrl()).collect(Collectors.toList());
            } else { //没有加速代理直连的场景，根据ipv6的情况决定是否加入USBackupUrl (美国本地的一个使用域名的haproxy)
                String serverUrl = serverInfo.getHostInfo().getServerUrl();
                String proxyUrl = this.getUSBackupUrl(serverInfo);
                serverUrlList = new ArrayList<>();
                if (!ipv6 || ipv6Compatible(serverUrl)) {
                    serverUrlList.add(serverUrl);
                }
                if (proxyUrl != null) {
                    serverUrlList.add(proxyUrl);
                }
            }
        }
        if (serverUrlList.stream().noneMatch(url->ipv6Compatible(url))) {
            String proxyUrl = this.getUSBackupUrl(serverInfo); //强制在serverUrlList中加入一个兼容ipv6的域名
            if (proxyUrl != null) {
                serverUrlList.add(proxyUrl);
            }
        }

        if (serverUrlList.size() == 0) {
            /**
             * 非常特殊的情况，满足如下条件
             * 1. ipv6环境
             * 2. 默认的serverUrl 不兼容ipv6
             * 3. backup的地址不生效
             * 这个时候只能给默认的serverUrl, 希望能够连上
             */
            serverUrlList.add(serverInfo.getHostInfo().getServerUrl());
            LoggerService.error("can not find IPV6 compatible server url, use default!user={}, countryCode={}, server={}, ipv6={}", account.getId(), countryCode, serverInfo.getId(), ipv6);
        }
        return serverUrlList;
    }

    public String getServerUrl(UserAccount account, String countryCode, String ip, ServerInfo serverInfo, boolean ipv6) {
        String serverUrl = serverInfo.getHostInfo().getServerUrl();
        ProxyItem proxy = ProxyManager.instance.getAccountProxy(account.getId(), countryCode);

        if (proxy != null && proxy.isTcpProxyOk()) {
            return proxy.getUrl();
        }

        proxy = ProxyManager.instance.getHostProxy(serverInfo.getHostInfo().getId(), countryCode);
        boolean useTcpProxy = proxy != null && proxy.isTcpProxyOk();

        if (useTcpProxy && (serverInfo.getId() != 0 || StringUtils.equals(countryCode, "CN"))) { //针对中国的IP,审核服如果有代理就走代理
            return proxy.getUrl();
        } else {
            if (StringUtils.equals(countryCode, "US") || StringUtils.equals(countryCode, "CA") || ipv6) { // iOS,ipv6无法使用IP登陆，需要采用域名代理模式
                String proxyUrl = this.checkAndGetUSProxyUrl(account, ip, countryCode, serverInfo, ipv6);
                if (proxyUrl != null) {
                    return proxyUrl;
                }
            }
        }
        return serverUrl;
    }

    private ProxyItem getAccountProxy(long userId, String countryCode) {
        Map<String, ProxyItem> m = personProxyMap.get(userId);
        if (m != null) {
            return m.get(countryCode);
        } else {
            return null;
        }
    }

    public List<String> getErrorProxysInfo() {
        List<String> results = Lists.newArrayList();
        for (ProxyItem item : this.proxyMap.values()) {
            if (!item.isTcpProxyOk()) {
                results.add("country proxy:" + item.toString() + " down");
            }
        }

        for (ProxyItem item : this.customServerCountryProxyDataMap.values()) {
            if (!item.isTcpProxyOk()) {
                results.add("custom server proxy:" + item.toString() + " down");
            }
        }

        for (ProxyItem item : this.personProxyDataMap.values()) {
            if (!item.isTcpProxyOk()) {
                results.add("person proxy:" + item.toString() + " down");
            }
        }

        for (ProxyItem item : this.usBackupServerProxyMap.values()) {
            if (!item.isTcpProxyOk()) {
                results.add("us backup & ipv6 proxy:" + item.toString() + " down");
            }
        }


        return results;
    }
}
