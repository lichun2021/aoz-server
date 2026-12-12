package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "broadcast_m")
public class BroadcastMail extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -3956108278448719123L;
    protected long id;
    private long adminId = ConstantConfig.default_admin_id;
    protected MailType mailType;
    protected int sendTime = Time.nowInt();
    protected long titleId;
    protected long contentId;
    protected List<Integer> reward = Lists.newArrayList();
    private String upgradeUrlStr;
    private Map<String, UpdateObject> upgradeUrls;
    private List<String> targetChannels;
    private List<String> targetCountry;
    protected long systemMailId;

    private int start;
    private int end;
    private String levelRewards;
    List<UserLevelRewardObj> levelRewardlist = null;
    private Map<String, String> linkUrls;
    private long activityId;
    private int registDay;
    private boolean forever;
    private List<String> subChannels;
    private String photoBanner = "";
    private String photoContent = "";
    private int cityMinLevel = -1;
    private int cityMaxLevel = 999;
    private Map<String, String> extData = new HashMap<String, String>();

    public static transient String EntryTableName = "broadcast_mail";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.adminId = rs.getLong("admin_id");
        this.mailType = IdEnum.get(MailType.class, rs.getInt("mail_type"));
        this.sendTime = rs.getInt("send_time");
        this.titleId = rs.getLong("title");
        this.contentId = rs.getLong("content");
        this.start = rs.getInt("start_time");
        this.end = rs.getInt("end_time");
        upgradeUrlStr = rs.getString("upgrade_url");
        initUpdateUrls(upgradeUrlStr);
        String targetChannelStr = rs.getString("target_channel");
        initTargetChannels(targetChannelStr);
        String targetCountryStr = rs.getString("target_country");
        initTargetCountry(targetCountryStr);
        this.systemMailId = rs.getLong("sys_mail_id");
        levelRewards = rs.getString("level_reward");
        String linkStr = rs.getString("link_urls");
        this.activityId = rs.getLong("activity_id");
        this.initLinkUrls(linkStr);
        this.registDay = rs.getInt("regist_day");
        this.forever = rs.getBoolean("forever");
        String subChannelStr = rs.getString("sub_channel");
        this.initSubChannels(subChannelStr);
        photoBanner = rs.getString("photo_banner");
        photoContent = rs.getString("photo_content");
        cityMinLevel = rs.getInt("castle_lv1");
        cityMaxLevel = rs.getInt("castle_lv2");
        String extDataStr = rs.getString("ext_data");
        this.extData = StringUtils.isEmpty(extDataStr) ? new HashMap<String, String>() : JsonUtils.fromStringToMap(extDataStr);
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "admin_id", "mail_type", "send_time", "title", "content", "start_time", "end_time", "sys_mail_id", "level_reward", "upgrade_url", "link_urls", "target_channel",
                "target_country", "activity_id", "regist_day", "forever", "sub_channel", "photo_banner", "photo_content", "castle_lv1", "castle_lv2", "ext_data" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.adminId, this.mailType.id(), this.sendTime, this.titleId, this.contentId, this.start, this.end, systemMailId, levelRewards, upgradeUrlStr,
                JsonUtils.toString(this.linkUrls), StringUtils.join(this.targetChannels, ","), StringUtils.join(this.targetCountry, ","), activityId, registDay,
                forever, StringUtils.join(this.subChannels, ","), photoBanner, photoContent, cityMinLevel, cityMaxLevel, JsonUtils.toString(extData) };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void initUpdateUrls(String urlStr) {
        upgradeUrls = new HashMap<String, UpdateObject>();
        if (!StringUtils.isEmpty(urlStr)) {
            List<Map<String, String>> updateUrlMap = (List<Map<String, String>>) JsonUtils.fromStringToList(urlStr);
            for (Map map : updateUrlMap) {
                UpdateObject uObj = new UpdateObject();
                uObj.channel = (String) map.get("channel");
                uObj.url = (String) map.get("url");
                uObj.version = (String) map.get("version");
                upgradeUrls.put(uObj.channel, uObj);
            }
        }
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

    public void initLinkUrls(String linkUrlStr) {
        linkUrls = new HashMap<String, String>();
        if (!StringUtils.isEmpty(linkUrlStr)) {
            Map<String, String> map = JsonUtils.fromStringToMap(linkUrlStr);
            if (map != null) {
                for (String contry : map.keySet()) {
                    linkUrls.put(contry, map.get(contry));
                }
            }
        }
    }

    public void initLinkUrls(Map<String, String> linkUrlMap) {
        linkUrls = new HashMap<String, String>();
        linkUrls.putAll(linkUrlMap);
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getEnd() {
        return end;
    }

    public void setEnd(int end) {
        this.end = end;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public MailType getMailType() {
        return mailType;
    }

    public void setMailType(MailType mailType) {
        this.mailType = mailType;
    }

    public int getSendTime() {
        return sendTime;
    }

    public void setSendTime(int sendTime) {
        this.sendTime = sendTime;
    }

    public long getTitleId() {
        return titleId;
    }

    public void setTitleId(long titleId) {
        this.titleId = titleId;
    }

    public long getContentId() {
        return contentId;
    }

    public void setContentId(long contentId) {
        this.contentId = contentId;
    }

    public void setReward(List<Integer> reward) {
        this.reward = reward;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public Object[] getOldColumnValue() {
        return null;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {

    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "admin_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.adminId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;

    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public boolean isValid() {
        return Time.nowInt() >= this.start && Time.nowInt() <= this.end;
    }

    public boolean canRemove() {
        return Time.nowInt() - this.end > 7 * 24 * 3600;
    }

    public long getSystemMailId() {
        return systemMailId;
    }

    public boolean isSystemMailId() {
        return systemMailId > 0;
    }

    public void setSystemMailId(long systemMailId) {
        this.systemMailId = systemMailId;
    }

    public boolean isSystemMail() {
        return this.systemMailId > 0;
    }

    public boolean isClientUpgradeUrl() {
        if (upgradeUrls == null) {
            this.initUpdateUrls(this.upgradeUrlStr);
        }
        return this.upgradeUrls.size() > 0;

    }

    public UpdateObject getClientUpgradeUrl(String channel) {
        if (upgradeUrls == null) {
            this.initUpdateUrls(this.upgradeUrlStr);
        }
        if (this.upgradeUrls.containsKey(channel)) {
            return upgradeUrls.get(channel);
        }
        return null;
    }

    public String getLevelRewards() {
        return levelRewards;
    }

    public void setLevelRewards(String levelRewards) {
        this.levelRewards = levelRewards;
    }

    private List<UserLevelRewardObj> getUserLevelRewardsList() {
        if (levelRewardlist == null) {
            List<UserLevelRewardObj> rList = Lists.newArrayList();
            try {
                if (!StringUtils.isEmpty(levelRewards)) {
                    String[] lStr = levelRewards.split(";");
                    for (int i = 0; i < lStr.length / 2; i++) {
                        String[] levelArray = lStr[i * 2].split(",");
                        List<Reward> tList = RewardUtil.from(lStr[i * 2 + 1]);
                        List<Reward> newList = new ArrayList<Reward>();
                        for (Reward rew : tList) {
                            newList.add(new Reward(rew.getId(), rew.getLevel() > 0 ? rew.getLevel() - 1 : rew.getLevel(), rew.getCount()));
                        }
                        UserLevelRewardObj vo = new UserLevelRewardObj();
                        vo.minLevel = ConfUtil.getDataLevel(Integer.parseInt(levelArray[0]));
                        vo.maxLevel = ConfUtil.getDataLevel(Integer.parseInt(levelArray[1]));
                        vo.rewards = RewardUtil.toList(newList);
                        rList.add(vo);
                    }
                }
            } catch (Exception e) {
                LoggerService.error("System mail get level reward error, sys mail id=" + this.systemMailId, e);
            }
            levelRewardlist = rList;
        }
        return levelRewardlist;
    }

    public List<String> getTargetChannels() {
        return targetChannels;
    }

    public void setTargetChannels(List<String> targetChannels) {
        this.targetChannels = targetChannels;
    }

    public List<String> getTargetCountry() {
        return targetCountry;
    }

    public void setTargetCountry(List<String> targetCountry) {
        this.targetCountry = targetCountry;
    }

    public Map<String, String> getLinkUrls() {
        return linkUrls;
    }

    public void setLinkUrls(Map<String, String> linkUrls) {
        this.linkUrls = linkUrls;
    }

    public String getlinkUrl(String languageName) {
        if (linkUrls.containsKey(languageName)) {
            return this.linkUrls.get(languageName);
        } else if (linkUrls.containsKey(GameLanguage.en_US.name())) {
            return this.linkUrls.get(GameLanguage.en_US.name());
        }
        else {
            for (GameLanguage lan : GameLanguage.values()) {
                if (linkUrls.containsKey(lan.name())) {
                    return this.linkUrls.get(lan.name());
                }
            }
            return null;
        }
    }

    public List<Integer> getReward(int level) {

        if (StringUtils.isEmpty(levelRewards) && !this.reward.isEmpty()) {
            return this.reward;
        }
        List<UserLevelRewardObj> levelRewards = getUserLevelRewardsList();
        for (UserLevelRewardObj levelReward : levelRewards) {
            if (levelReward.isMatch(level)) {
                return levelReward.rewards;
            }
        }
        return new ArrayList<Integer>();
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

    public String getUpgradeUrlStr() {
        return upgradeUrlStr;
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
    public void setUpgradeUrlStr(String upgradeUrlStr) {
        this.upgradeUrlStr = upgradeUrlStr;
        initUpdateUrls(upgradeUrlStr);
    }

    class UserLevelRewardObj {
        public int minLevel;
        public int maxLevel;
        public List<Integer> rewards;

        public boolean isMatch(int level) {
            return level >= minLevel && level <= maxLevel;
        }
    }

    public class UpdateObject {
        public String url;
        public String version;
        public String channel;

    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public void initSubChannels(String subChannelStr) {
        this.subChannels = new ArrayList<String>();
        if (!StringUtils.isEmpty(subChannelStr)) {
            String[] targetChannelArray = subChannelStr.split(",");
            for (String channel : targetChannelArray) {
                subChannels.add(channel);
            }
        }
    }

    public List<String> getSubChannels() {
        return subChannels;
    }

    public void setSubChannels(List<String> subChannels) {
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
    
    public Map<String, String> getExtData() {
        return extData;
    }

    public void setExtData(Map<String, String> extData) {
        this.extData = extData;
    }

}
