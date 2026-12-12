package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;

public class SystemPushNotificationConf {
    private long id;
    private NoticeType type;
    private String name;
    private long beginTime;
    private long endTime;
    private List<String> targetChannels;
    private List<String> targetCountry;
    private List<String> subChannels;
    private List<SystemNotificationL10nConf> l10nList = new ArrayList<SystemNotificationL10nConf>();
    private int registDay;

    public void processRow(ResultSet rs) throws Exception {
        this.id = rs.getLong("id");
        this.type = IdEnum.get(NoticeType.class, rs.getInt("type"));
        this.beginTime = rs.getLong("begin_time");
        this.endTime = rs.getLong("end_time");
        this.name = rs.getString("name");
        String targetChannelStr = rs.getString("target_channel");
        initTargetChannels(targetChannelStr);
        String targetCountryStr = rs.getString("target_country");
        initTargetCountry(targetCountryStr);
        String subChannelStr = rs.getString("sub_channel");
        this.initSubChannels(subChannelStr);
        this.registDay = rs.getInt("regist_day");
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(long beginTime) {
        this.beginTime = beginTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public NoticeType getType() {
        return type;
    }

    public void setType(NoticeType type) {
        this.type = type;
    }

    public void initTargetChannels(String targetChannelStr) {
        targetChannels = new ArrayList<String>();
        if (!StringUtils.isEmpty(targetChannelStr)) {
            String[] targetChannelArray = targetChannelStr.split(",");
            for (String channel : targetChannelArray) {
                targetChannels.add(channel);
            }
        }
    }

    public void initTargetCountry(String targetCountryStr) {
        targetCountry = new ArrayList<String>();
        if (!StringUtils.isEmpty(targetCountryStr)) {
            String[] targetCountryArray = targetCountryStr.split(",");
            for (String channel : targetCountryArray) {
                targetCountry.add(channel);
            }
        }
    }

    public void initSubChannels(String subChannelStr) {
        this.subChannels = new ArrayList<String>();
        if (!StringUtils.isEmpty(subChannelStr)) {
            String[] targetChannelArray = subChannelStr.split(",");
            for (String channel : targetChannelArray) {
                subChannels.add(channel);
            }
        }
    }

    public List<SystemNotificationL10nConf> getL10nList() {
        return l10nList;
    }

    public void setL10nList(List<SystemNotificationL10nConf> l10nList) {
        this.l10nList = l10nList;
    }

    public int getRegistDay() {
        return registDay;
    }

    public void setRegistDay(int registDay) {
        this.registDay = registDay;
    }

    public boolean isOneDayLossPush() {
        return type == NoticeType.CallBackOnedayLose;
    }

    public boolean isThreeDayLossPush() {
        return type  == NoticeType.CallBackThreedayLose;
    }

    public boolean isOtherDayLossPush() {
        return type ==NoticeType.CallBackOtherdayLose;
    }

    public boolean isCustomPush() {
        return type == NoticeType.Custom;
    }

    public List<String> getSubChannels() {
        return subChannels;
    }

    public boolean isChannelMatch(String channel) {
        if (this.targetChannels.size() > 0) {
            if (channel != null && this.targetChannels.contains(channel)) {
                return true;
            } else {
                return false;
            }
        } else {
            return true;
        }

    }

    public boolean isContryMatch(String country) {
        if (this.targetCountry.size() > 0) {
            if (country != null && this.targetCountry.contains(country)) {
                return true;
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    public boolean isSubChannelMatch(String subChannel) {
        if (this.subChannels.size() > 0) {
            if (subChannel != null && this.subChannels.contains(subChannel)) {
                return true;
            } else {
                return false;
            }
        } else {
            return true;
        }

    }

    public static class SystemNotificationL10nConf {

        private long id;
        private long pushId;
        private GameLanguage language;
        private String title;
        private String content;

        public void processRow(ResultSet rs) throws Exception {
            this.id = rs.getLong("id");
            this.pushId = rs.getLong("push_id");
            this.language = getLanage(rs.getString("language_code"));
            this.title = rs.getString("title");
            this.content = rs.getString("content");
        }

        public long getId() {
            return id;
        }

        public GameLanguage getLanguage() {
            return language;
        }

        public String getTitle() {
            return title;
        }

        public long getPushId() {
            return pushId;
        }

        private GameLanguage getLanage(String languageCode) {
            if (languageCode == null) {
                return GameLanguage.en_US;
            }
            if (StringUtils.equals(languageCode, "en")) {
                return GameLanguage.en_US;
            } else if (StringUtils.equals(languageCode.toLowerCase(), "ja_jp")) {
                return GameLanguage.jp_JP;
            } else {
                for (GameLanguage lan : GameLanguage.values()) {
                    if (StringUtils.equals(lan.toString(), languageCode)) {
                        return lan;
                    }
                }
            }
            return GameLanguage.en_US;
        }

        public String getContent() {
            if (content != null) {
                return content.replaceAll("\\r", "\n").replaceAll("\\n", "\n");
            }
            return content;
        }

    }

    public SystemNotificationL10nConf getL10nConfByLanguage(GameLanguage language) {
        if (l10nList == null || l10nList.size() == 0) {
            return null;
        }
        for (SystemNotificationL10nConf conf : l10nList) {
            if (conf.getLanguage() == language) {
                return conf;
            }
        }

        for (SystemNotificationL10nConf conf : l10nList) {
            if (conf.getLanguage() == GameLanguage.en_US) {
                return conf;
            }
        }
        return l10nList.get(0);
    }

    public SystemNotificationL10nConf getL10nNullConfByLanguage(GameLanguage language) {
        if (l10nList == null || l10nList.size() == 0) {
            return null;
        }
        for (SystemNotificationL10nConf conf : l10nList) {
            if (conf.getLanguage() == language) {
                return conf;
            }
        }
        return null;
    }
}
