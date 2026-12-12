package com.camelgames.bean;

import com.camelgames.messages.view.ViewBundleConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

@CacheAnnotation(prefix = "sso.c_bundle")
public class CBundleConfig extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -829753878462484779L;
    private int id;
    private String bundleUrl;
    private ChannelSet channelSet;
    private String channelSetStr;
    private int bundleGroup;
    private String previewVersion;
    private String previewBundleUrl;
    private List<String> priorCountryList; //返回结果排序中更优先的国家列表
    Object[] oldColumnValue;

    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getInt("id");
        bundleUrl = rs.getString("bundle_url");
        channelSetStr = rs.getString("channel_set");
        channelSet = new ChannelSet(channelSetStr);
        priorCountryList = rs.getString("prior_country_code") == null ? null : Arrays.asList(StringUtils.split(rs.getString("prior_country_code"), ","));
        bundleGroup = rs.getInt("bundle_group");
        previewVersion = rs.getString("preview_version");
        previewBundleUrl = rs.getString("preview_bundle_url");
    }

    public String getEntryObjectIdColunm() {
        return "id";
    }

    public String[] getEntryColunms() {
        return new String[] { "id", "bundle_url", "channel_set", "prior_country_code", "bundle_group", "preview_version", "preview_bundle_url" };
    }

    public Object[] getEntryColunmValues() {
        return new Object[] { id, this.bundleUrl, channelSetStr, StringUtils.join(priorCountryList, ","), bundleGroup, previewVersion, previewBundleUrl };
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
        return "c_bundle_config";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBundleUrl() {
        return bundleUrl;
    }

    public void setBundleUrl(String bundleUrl) {
        this.bundleUrl = bundleUrl;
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

    public List<String> getPriorCountryList() {
        return priorCountryList;
    }

    public void setPriorCountryList(List<String> priorCountryList) {
        this.priorCountryList = priorCountryList;
    }

    public boolean isPriorCountry(String countryCode) {
        return this.priorCountryList != null && this.priorCountryList.contains(countryCode);
    }

    public String getPreviewVersion() {
        return previewVersion;
    }

    public void setPreviewVersion(String previewVersion) {
        this.previewVersion = previewVersion;
    }

    public String getPreviewBundleUrl() {
        return previewBundleUrl;
    }

    public void setPreviewBundleUrl(String previewBundleUrl) {
        this.previewBundleUrl = previewBundleUrl;
    }

    public ViewBundleConfig toMessage() {
        ViewBundleConfig conf = new ViewBundleConfig();
        conf.id = this.id;
        conf.bundleUrl = this.bundleUrl;
        conf.channelSetStr = this.channelSetStr;
        return conf;
    }

    public boolean isMatch(String channel) {
        return channelSet.isMatch(channel);
    }

    public int getBundleGroup() {
        return bundleGroup;
    }

    public void setBundleGroup(int bundleGroup) {
        this.bundleGroup = bundleGroup;
    }
}
