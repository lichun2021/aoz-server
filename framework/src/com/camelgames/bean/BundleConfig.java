package com.camelgames.bean;

import com.camelgames.messages.view.ViewBundleConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.ServerUtility;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

@CacheAnnotation(prefix = "sso.bundle")
public class BundleConfig extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -829753878462484779L;
    private int id;
    // bundle对应的基础版本号
    private String baseVersion;
    private String bundleUrl;
    private ChannelSet channelSet;
    private String channelSetStr;
    private List<String> countryList;
    private List<String> priorCountryList; //返回结果排序中更优先的国家列表
    private int bundleVersion;
    private List<Integer> serverIds;
    private int bundleGroup;
    private String soundUrl;
    private String videoUrl;
    Object[] oldColumnValue;

    String[] manifestData;
    String[] manifestMD5;
    String[] manifestData_m;

    String[] lz4ManifestData;
    String[] lz4ManifestMD5;
    String[] lz4ManifestData_m;

    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getInt("id");
        baseVersion = rs.getString("base_version");
        bundleUrl = rs.getString("bundle_url");
        bundleVersion = rs.getInt("bundle_version");
        channelSetStr = rs.getString("channel_set");
        channelSet = new ChannelSet(channelSetStr);
        serverIds = ServerUtility.splitAsIntegerList(rs.getString("server_ids"), ",");
        countryList = rs.getString("country_code") == null ? null : Arrays.asList(StringUtils.split(rs.getString("country_code"), ","));
        priorCountryList = rs.getString("prior_country_code") == null ? null : Arrays.asList(StringUtils.split(rs.getString("prior_country_code"), ","));
        bundleGroup = rs.getInt("bundle_group");
        soundUrl = rs.getString("sound_url");
        videoUrl = rs.getString("video_url");
    }

    public String getEntryObjectIdColunm() {
        return "id";
    }

    public String[] getEntryColunms() {
        return new String[] { "id", "base_version", "bundle_url", "bundle_version", "channel_set", "server_ids", "country_code", "prior_country_code",
                "bundle_group", "sound_url", "video_url" };
    }

    public Object[] getEntryColunmValues() {
        return new Object[] { id, baseVersion, this.bundleUrl, this.bundleVersion, channelSetStr, StringUtils.join(serverIds, ","),
                StringUtils.join(countryList, ","), StringUtils.join(priorCountryList, ","), bundleGroup, soundUrl, videoUrl };
    }

    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
    }

    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = (int) id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return "bundle_config";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBaseVersion() {
        return baseVersion;
    }

    public String getBundleUrl() {
        return bundleUrl;
    }

    public void setBundleUrl(String bundleUrl) {
        this.bundleUrl = bundleUrl;
    }

    public void setBaseVersion(String baseVersion) {
        this.baseVersion = baseVersion;
    }

    public String[] getManifestData() {
        return manifestData;
    }

    public String getManifestData(boolean lz4, int bundleType) {
        return lz4 ? this.lz4ManifestData[bundleType] : manifestData[bundleType];
    }

    public void setManifestData(String[] manifestData) {
        this.manifestData = manifestData;
    }
    
    public String[] getManifestData_m() {
        return manifestData_m;
    }

    public String getManifestData_m(boolean lz4, int bundleType) {
        return lz4 ? this.lz4ManifestData_m[bundleType] : manifestData_m[bundleType];
    }

    public void setManifestData_m(String[] manifestData_m) {
        this.manifestData_m = manifestData_m;
    }

    public String[] getManifestMD5() {
        return manifestMD5;
    }

    public String getManifestMD5(boolean lz4, int bundleType) {
        return lz4 ? lz4ManifestMD5[bundleType] : manifestMD5[bundleType];
    }

    public void setManifestMD5(String[] manifestMD5) {
        this.manifestMD5 = manifestMD5;
    }

    public String[] getLz4ManifestData() {
        return lz4ManifestData;
    }

    public void setLz4ManifestData(String[] lz4ManifestData) {
        this.lz4ManifestData = lz4ManifestData;
    }

    public void setLz4ManifestMD5(String[] lz4ManifestMd5) {
        this.lz4ManifestMD5 = lz4ManifestMd5;
    }

    public String[] getLz4ManifestData_m() {
        return lz4ManifestData_m;
    }

    public void setLz4ManifestData_m(String[] lz4ManifestData_m) {
        this.lz4ManifestData_m = lz4ManifestData_m;
    }

    public int getBundleVersion() {
        return bundleVersion;
    }

    public void setBundleVersion(int bundleVersion) {
        this.bundleVersion = bundleVersion;
    }

    public ChannelSet getChannelSet() {
        return channelSet;
    }

    public void setChannelSet(ChannelSet channelSet) {
        this.channelSet = channelSet;
    }

    public String getChannelSetStr() {
        return channelSetStr;
    }

    public void setChannelSetStr(String channelSetStr) {
        this.channelSetStr = channelSetStr;
    }

    public boolean isMatch(String channel) {
        return channelSet.isMatch(channel);
    }

    public ViewBundleConfig toMessage() {
        ViewBundleConfig conf = new ViewBundleConfig();
        conf.id = this.id;
        conf.bundleUrl = this.bundleUrl;
        conf.bundleVersion = this.bundleVersion;
        conf.channelSetStr = this.channelSetStr;
        conf.baseVersion = this.baseVersion;
        conf.serverIds = this.serverIds;
        conf.countries = this.countryList;
        conf.bundleGroup = this.bundleGroup;
        return conf;

    }

    public void fromMessage(ViewBundleConfig conf) {
        this.id = conf.id;
        this.bundleUrl = conf.bundleUrl;
        this.bundleVersion = conf.bundleVersion;
        this.channelSetStr = conf.channelSetStr;
        this.baseVersion = conf.baseVersion;
        this.channelSet = new ChannelSet(channelSetStr);
        this.serverIds = conf.serverIds;
        this.countryList = conf.countries;
    }

    public List<Integer> getServerIds() {
        return serverIds;
    }

    public void setServerIds(List<Integer> serverIds) {
        this.serverIds = serverIds;
    }

    public List<String> getCountryList() {
        return countryList;
    }

    public void setCountryList(List<String> countryList) {
        this.countryList = countryList;
    }

    public static BundleConfig getBundleConfig(List<BundleConfig> bundleList, String channel, String version) {
        BundleConfig maxVersionConfig = null;
        for (BundleConfig config : bundleList) {
            if (config.getServerIds() == null || config.getServerIds().size() == 0) {
                if (config.getCountryList() == null || config.getCountryList().size() == 0) {
                    if (ServerUtility.compare(version, config.getBaseVersion()) >= 0) {
                        if (config.isMatch(channel)) {
                            if (maxVersionConfig == null || ServerUtility.compare(config.getBaseVersion(), maxVersionConfig.getBaseVersion()) >= 0) {
                                maxVersionConfig = config;
                            }
                        }
                    }
                }
            }
        }
        return maxVersionConfig;
    }

    public static BundleConfig getBundleConfig(List<BundleConfig> bundleList, String channel, String version, int serverId) {
        BundleConfig maxVersionConfig = null;
        for (BundleConfig config : bundleList) {
            if (config.getServerIds() != null && config.getServerIds().contains(serverId)) {
                if (ServerUtility.compare(version, config.getBaseVersion()) >= 0) {
                    if (config.isMatch(channel)) {
                        if (maxVersionConfig == null || ServerUtility.compare(config.getBaseVersion(), maxVersionConfig.getBaseVersion()) >= 0) {
                            maxVersionConfig = config;
                        }

                    }
                }
            }
        }
        return maxVersionConfig;
    }

    public static BundleConfig getBundleConfig(List<BundleConfig> bundleList, String channel, String version, String countryCode) {
        BundleConfig maxVersionConfig = null;
        for (BundleConfig config : bundleList) {
            if (config.getCountryList() != null && config.getCountryList().contains(countryCode)) {
                if (ServerUtility.compare(version, config.getBaseVersion()) >= 0) {
                    if (config.isMatch(channel)) {
                        if (maxVersionConfig == null || ServerUtility.compare(config.getBaseVersion(), maxVersionConfig.getBaseVersion()) >= 0) {
                            maxVersionConfig = config;
                        }
                    }
                }
            }
        }
        return maxVersionConfig;
    }

    public int getBundleGroup() {
        return bundleGroup;
    }

    public void setBundleGroup(int bundleGroup) {
        this.bundleGroup = bundleGroup;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public String getSoundUrl() {
        return soundUrl;
    }

    public void setSoundUrl(String soundUrl) {
        this.soundUrl = soundUrl;
    }

    public boolean isPriorCountry(String countryCode) {
        return this.priorCountryList != null && this.priorCountryList.contains(countryCode);
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }
}
