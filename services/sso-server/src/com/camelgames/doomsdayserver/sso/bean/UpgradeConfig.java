package com.camelgames.doomsdayserver.sso.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "sso.upgrade")
public class UpgradeConfig extends EntryObject implements SqlObject {
    public final static int MUST_UPGRADE = -1;
    public final static int NEED_UPGRADE = 1;
    public final static int NORMAL = 0;
    public final static String DEFAULT_CHANNEL = "default";

    private static final long serialVersionUID = -170114953933415885L;
    private int id;
    private String minVersion;
    private String currentVersion;
    private String url;
    private String channel;
    private List<Integer> languages;
    private List<String> countryCodeList;
    Object[] oldColumnValue;

    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getInt("id");
        minVersion = rs.getString("min_version");
        currentVersion = rs.getString("current_version");
        url = rs.getString("url");
        channel = rs.getString("channel");
        List<Integer> list = new ArrayList<Integer>();
        String str = rs.getString("language");
        if (!StringUtils.isEmpty(str)) {
            String[] array = str.split(",");
            for (String lan : array) {
                if (!StringUtils.isEmpty(lan)) {
                    list.add(Integer.parseInt(lan));
                }
            }
        }
        languages = list;
        
        countryCodeList = new ArrayList<>();
        {
            String countryCodeStr = rs.getString("country_code");
            if (!StringUtils.isEmpty(countryCodeStr)) {
                for (String countryCode : countryCodeStr.split(",")) {
                    countryCodeList.add(countryCode);
                }
            }
        }
    }

    public String getEntryObjectIdColunm() {
        return "id";
    }

    public String[] getEntryColunms() {
        return new String[] { "id", "min_version", "current_version", "url", "channel", "language", "country_code" };
    }

    public Object[] getEntryColunmValues() {
        return new Object[] { id, minVersion, currentVersion, url, channel, StringUtils.join(languages, ","), StringUtils.join(countryCodeList, ",") };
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
        return true;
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
        return "upgrade_config";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMinVersion() {
        return minVersion;
    }

    public String getCurrentVersion() {
        return currentVersion;
    }

    public String getUrl() {
        return url;
    }

    public List<Integer> getLanguages() {
        return languages;
    }

    public void setLanguages(List<Integer> languages) {
        this.languages = languages;
    }

    public boolean isContainsLanguage(int language) {
        return languages.size() == 0 || languages.contains(language);
    }

    public boolean isContainsCountryCode(String countryCode) {
        return this.countryCodeList.size() == 0 || countryCodeList.contains(countryCode);
    }

    public String getChannel() {
        return StringUtils.isEmpty(channel) ? DEFAULT_CHANNEL : channel;
    }

    public static int compare(String v1, String v2) {
        boolean empty1 = StringUtils.isEmpty(v1);
        boolean empty2 = StringUtils.isEmpty(v2);
        if (empty1 || empty2) { // 空字符串的版本号低于有内容的版本号，在针对zone的baseVersion排序的时候有用
            if (empty1 && empty2) {
                return 0;
            } else if (empty1) {
                return -1;
            } else {
                return 1;
            }
        }
        String[] parts1 = v1.split("\\.");
        String[] parts2 = v2.split("\\.");
        for (int i = 0; i < Math.min(parts1.length, parts2.length); ++i) {
            int value1 = Integer.parseInt(parts1[i]);
            int value2 = Integer.parseInt(parts2[i]);
            if (value1 < value2) {
                return -1;
            } else if (value1 > value2) {
                return 1;
            }
        }
        if (parts1.length < parts2.length) {
            return -1;
        } else if (parts1.length > parts2.length) {
            return 1;
        }
        return 0;
    }

    public int getStatus(String version) {
        if (StringUtils.isEmpty(version)) {
            return MUST_UPGRADE;
        } else {
            if (compare(version, this.minVersion) < 0) {
                return MUST_UPGRADE;
            } else if (compare(version, this.currentVersion) < 0) {
                return NEED_UPGRADE;
            } else {
                return NORMAL;
            }
        }
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public String toString() {
        return "minVersion:" + minVersion != null ? minVersion : "null" 
                + ", currentVersion:" + currentVersion != null ? currentVersion : "null"
                + ", url:" + url != null ? url : "null"
                + ", channel:" + channel != null ? channel : "null"
                + ", languages:" + languages != null ? languages.toString() : "[]"
                + ", countryCodeList:" + countryCodeList != null ? countryCodeList.toString() : "[]";
    }
}
