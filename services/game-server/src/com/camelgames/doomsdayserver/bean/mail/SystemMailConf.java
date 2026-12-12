package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.tools.Time;

public class SystemMailConf {

    private int id;
    private List<Integer> serverList;
    private int beginTime;
    private int endTime;
    private long[] recieverIdArr;
    private boolean isPop;
    private String updateUrls;
    private String levelRewards;
    private String targetChannels;
    private String targetCountry;
    private String subChannels;
    private List<SystemMailL10nConf> l10nList = new ArrayList<SystemMailL10nConf>();
    private int registDay;
    private boolean forever;
    private String photoBanner;
    private String photoContent;
    private int cityMinLevel;
    private int cityMaxLevel;
    private MailType mailType = MailType.SysAnno;

    public SystemMailConf() {

    }

    public SystemMailConf(ResultSet rs) throws SQLException {
        processRow(rs);
    }

    private void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.beginTime = (int) (rs.getLong("begin_time") / 1000);
        this.endTime = (int) (rs.getLong("end_time") / 1000);
        updateUrls = rs.getString("upgrade_url");
        this.targetChannels = rs.getString("target_channel");
        this.targetCountry = rs.getString("target_country");
        String serverIdStr = rs.getString("server_id");
        if (serverIdStr != null && serverIdStr.length() > 0) {
            serverList = GameUtility.convertStringArrayToIntegerList(serverIdStr.split(","));
        } else {
            serverList = new ArrayList<Integer>();
        }
        String recieverIds = rs.getString("receiver_id");
        if (recieverIds != null) {
            String[] arr = recieverIds.trim().split(";");
            recieverIdArr = new long[arr.length];
            for (int i = 0; i < arr.length; i++) {
                recieverIdArr[i] = Integer.parseInt(arr[i]);
            }
        }

        isPop = rs.getInt("is_popup") == 1;
        levelRewards = rs.getString("level_reward");
        this.registDay = rs.getInt("regist_day");
        forever = rs.getInt("is_valid") == 1;
        this.subChannels = rs.getString("sub_channel");
        
        photoBanner = rs.getString("photo_banner");
        photoContent = rs.getString("photo_content");
        cityMinLevel = rs.getInt("castle_lv1");
        cityMaxLevel = rs.getInt("castle_lv2");
        
        int type = rs.getInt("type");
        if (type > 0) {
            this.mailType = IdEnum.get(MailType.class, type);
        }
    }

    public int getId() {
        return id;
    }

    public boolean hasServerId(int serverId) {
        return serverList.contains(serverId);
    }

    public int getBeginTime() {
        return beginTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public long[] getRecieverIdArr() {
        return recieverIdArr;
    }

    public boolean isPop() {
        return isPop;
    }

    // 不应设置为public 外层不能直接修改 mail的 l10nList
    public void setL10nList(List<SystemMailL10nConf> l10nList) {
        this.l10nList = l10nList;
    }

    public List<SystemMailL10nConf> getL10nList() {
        return l10nList;
    }

    public boolean isValid() {
        return beginTime <= Time.nowInt() && Time.nowInt() <= endTime;
    }

    public SystemMailL10nConf getL10nConfByLanguage(GameLanguage language) {
        if (l10nList == null || l10nList.size() == 0) {
            return null;
        }
        for (SystemMailL10nConf conf : l10nList) {
            if (conf.getLanguage() == language) {
                return conf;
            }
        }

        for (SystemMailL10nConf conf : l10nList) {
            if (conf.getLanguage() == GameLanguage.en_US) {
                return conf;
            }
        }
        return l10nList.get(0);
    }

    public SystemMailL10nConf getL10nNullConfByLanguage(GameLanguage language) {
        if (l10nList == null || l10nList.size() == 0) {
            return null;
        }
        for (SystemMailL10nConf conf : l10nList) {
            if (conf.getLanguage() == language) {
                return conf;
            }
        }
        return null;
    }

    public boolean isClientUpgradeMail() {
        if (StringUtils.isEmpty(updateUrls)) {
            return true;
        } else {
            return false;
        }
    }

    public String getLevelRewards() {
        return levelRewards;
    }

    public void setLevelRewards(String levelRewards) {
        this.levelRewards = levelRewards;
    }

    public String getTargetChannels() {
        return targetChannels;
    }

    public void setTargetChannels(String targetChannels) {
        this.targetChannels = targetChannels;
    }

    public String getTargetCountry() {
        return targetCountry;
    }

    public void setTargetCountry(String targetCountry) {
        this.targetCountry = targetCountry;
    }

    public List<Integer> getServerList() {
        return serverList;
    }

    public void setServerList(List<Integer> serverList) {
        this.serverList = serverList;
    }

    public String getUpdateUrls() {
        return updateUrls;
    }

    public void setUpdateUrls(String updateUrls) {
        this.updateUrls = updateUrls;
    }

    public int getRegistDay() {
        return registDay;
    }

    public void setRegistDay(int registDay) {
        this.registDay = registDay;
    }

    public boolean isForever() {
        return forever;
    }

    public void setForever(boolean forever) {
        this.forever = forever;
    }

    public String getSubChannels() {
        return subChannels;
    }

    public void setSubChannels(String subChannels) {
        this.subChannels = subChannels;
    }
    
    public String getPhotoBanner() {
        return photoBanner;
    }
    
    public void setPhotoBanner(String b) {
        photoBanner = b;
    }
    
    public String getPhotoContent() {
        return photoContent;
    }
    
    public void setPhotoContent(String c) {
        photoContent = c;
    }
    
    public int getCityMinLevel() {
        return cityMinLevel;
    }
    
    public void setCityMinLevel(int m) {
        cityMinLevel = m;
    }
    
    public int getCityMaxLevel() {
        return cityMaxLevel;
    }
    
    public void setCityMaxLevel(int m) {
        cityMaxLevel = m;
    }
    
    public MailType getMailType() {
        return mailType;
    }

}
