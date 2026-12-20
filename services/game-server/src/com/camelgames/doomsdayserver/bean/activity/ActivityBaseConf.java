package com.camelgames.doomsdayserver.bean.activity;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.Element;

import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;

public class ActivityBaseConf {
    private static final String titleTextId = "1";
    private static final String descTextId = "2";
    public static final String contentTextId = "3";
    private static final String extraText1Id = "4";
    private static final String extraText2Id = "5";
    private static final String titleTextId2 = "title";
    private static final String descTextId2 = "desc";
    private static final String contentTextId2 = "content";
    private static final String urlTextId = "url";
    private static final String noticeTitle = "notice_title";
    private static final String noticeContent = "notice_content";
    public static final int validTime = 60;
    private Long id;
    private String name;
    private ActivityType type;
    private int beginTime; // 活动开始时间点, 2015/10/1 00:00:00 秒
    private int endTime; // 活动结束时间点, 2015/10/31 24:00:00 秒
    private ActivityStatus status; // 活动审核状态
    private int lastChangeTime;
    private int previewTime;// 活动开启前预览的时间段
    private int endviewTime;// 活动结束后显示的时间段
    // public long endValidTime;// 活动结束后显示的时间段
    private boolean enable = false;
    private boolean isNotice;
    private Document xml;
    private int index;
    private String backGround;
    private String backGround1;
    private String backGround2;
    private String icon;
    private String banner;
    private boolean visible;
    private boolean recommend;
    private int recommendBeginTime;
    private int recommendEndTime;
    private int theme;
    private String rewardvalue;

	/**
     * 开服后第N天开始持续M天
     */
    private boolean isOpenActivity; // true:开服活动
    private int openStartDay; // N
    private int openValidDay; // M

    protected Map<String, Map<GameLanguage, String>> l10nTextMap = Maps.newHashMap();

    public static class ActivityTypeException extends RuntimeException {
        public ActivityTypeException(String string) {
            super(string);
        }
        private static final long serialVersionUID = -6345266641528546368L;
    }

    public void processRow(ResultSet rs) throws Exception {
        this.id = rs.getLong("id");
        int activityType = rs.getInt("type");
        if (IdEnum.tryGet(ActivityType.class, activityType) == null) {
            throw new ActivityTypeException("can not find activityType=" + activityType);
        }
        this.type = IdEnum.get(ActivityType.class, rs.getInt("type"));
        this.name = rs.getString("name");
        this.beginTime = (int) (rs.getLong("begin_time") / 1000);
        this.endTime = (int) (rs.getLong("end_time") / 1000);
        this.status = IdEnum.get(ActivityStatus.class, rs.getInt("status"));
        this.lastChangeTime = (int) (rs.getLong("last_change_time") / 1000);
        this.previewTime = (int) (rs.getLong("preview_time") / 1000);
        this.endviewTime = (int) (rs.getLong("endview_time") / 1000);
        this.recommend = rs.getBoolean("recommend");
        this.recommendBeginTime = (int) (rs.getLong("recommend_begin_time") / 1000);
        this.recommendEndTime = (int) (rs.getLong("recommend_end_time") / 1000);

        Integer enableValue = rs.getInt("enable");
        if (enableValue != null) {
            this.enable = enableValue == 1 ? true : false;
        }
        this.index = rs.getInt("ind");
        this.isNotice = rs.getInt("is_notice") == 1 ? true : false;
        this.visible = (Boolean) rs.getBoolean("visible");
    }

    public void initBaseImage() {
        backGround = "";
        icon = "";
        banner = "";
        rewardvalue = "";
        theme = 0;
        
        Element root = this.xml.getRootElement().element("base_image");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        if (childElements.size() > 0) {
            Row row = new Row(childElements.get(0));
            backGround = row.getString("bg");
            backGround1 = row.getString("bg1", "");
            backGround2 = row.getString("bg2", "");
            icon = row.getString("icon");
            banner = row.getString("banner", "");
            rewardvalue = row.getString("rewardvalue", "");
            theme = row.getInt("theme", 0);
            this.isOpenActivity = row.getInt("is_open_server", 0) > 0;
            if (this.isOpenActivity) {
                this.openStartDay = row.getInt("open_start_day");
                this.openValidDay = row.getInt("open_act_valid_day");
            }

        }
    }

    /** Restore the immutable configuration captured when a period was opened. */
    public static ActivityBaseConf snapshot(long id, ActivityType type, int start, int end, String xml) {
        if (id <= 0 || start >= end || xml == null) throw new IllegalArgumentException("Missing activity period");
        ActivityBaseConf result = new ActivityBaseConf();
        result.id = id;
        result.type = type;
        result.beginTime = start;
        result.endTime = end;
        result.enable = true;
        result.status = ActivityStatus.Valid;
        result.visible = true;
        try {
            result.setXml(org.dom4j.DocumentHelper.parseText(xml));
            result.initBaseInfo();
        } catch (org.dom4j.DocumentException ex) {
            throw new IllegalArgumentException("Invalid activity snapshot", ex);
        }
        return result;
    }

    public void initBaseInfo() {
        initTextInfo();
        initBaseImage();
    }

    protected void initTextInfo() {
        l10nTextMap.clear();
        if (this.xml == null) {
            return;
        }
        Element root = this.xml.getRootElement().element("text");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String textId = row.getCellByName("id").getString();
            if (StringUtils.isEmpty(textId)) {
                continue;
            }
            Map<GameLanguage, String> map = new HashMap<GameLanguage, String>();
            for (GameLanguage lan : GameLanguage.values()) {
                map.put(lan, row.getCellByName(lan.toString()).getString());
            }
            // 兼容运营配置使用pl作为波兰语的情况
            if (row.getString("pl") != null) {
                map.put(GameLanguage.po, row.getString("pl"));
            }
            l10nTextMap.put(textId, map);
        }
    }

    public int showTimePoint() {
        return this.getBeginTime() - previewTime;
    }

    public int endShowTimePoint() {
        return this.getEndTime() + endviewTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ActivityType getType() {
        return type;
    }

    public void setType(ActivityType type) {
        this.type = type;
    }

    public int getBeginTime() {
        if (this.isOpenServerActivityIncurrentServer()) {
            return (int) ((Time.startOfDay(ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second) + openStartDay * Time.DailyTime * Time.Second)
                    / Time.Second);
        } else {
            return beginTime;
        }
    }

    public int getEndTime() {
        if (this.isOpenServerActivityIncurrentServer()) {
            return this.getBeginTime() + openValidDay * Time.DailyTime;
        } else {
            return endTime;
        }
    }

    public ActivityStatus getStatus() {
        return status;
    }

    public boolean isNotice() {
        return isNotice;
    }

    public int getLastChangeTime() {
        return lastChangeTime;
    }

    public int getPreviewTime() {
        return previewTime;
    }

    public int getEndviewTime() {
        return endviewTime;
    }

    public Document getXml() {
        return xml;
    }

    public void setXml(Document xml) {
        this.xml = xml;
    }

    public int getIndex() {
        return index;
    }

    public boolean isEnable() {
        return enable;
    }

    /**
     * 在指定的时间内进行统计是合法的
     */
    public boolean isValid() {
        return Time.nowInt() >= this.getBeginTime() && Time.nowInt() <= this.getEndTime();
    }

    /**
     * 当前活动是否处于结束
     */
    public boolean isFinished() {
        return Time.nowInt() >= this.getEndTime();
    }

    /**
     * 当前活动是否处于可见周期内
     */
    public boolean isViewValid() {
        return Time.nowInt() >= this.getBeginTime() - previewTime && Time.nowInt() <= this.getEndTime() + endviewTime;
    }

    public Map<String, Map<GameLanguage, String>> getl10nMap() {
        return l10nTextMap;
    }

    public Map<GameLanguage, String> getl10nMap(String textId) {
        return l10nTextMap.get(textId);
    }

    public String getl10nText(String textId, GameLanguage language, Object... values) {
        if (!this.l10nTextMap.containsKey(textId)) {
            return null;
        }
        Map<GameLanguage, String> map = this.l10nTextMap.get(textId);
        String value = map.get(language);
        if (value == null) {
            value = map.get(GameLanguage.en_US);
        }
        return getString(value, values);
    }

    public String getl10nTextNull(String textId, GameLanguage language, Object... values) {
        if (!this.l10nTextMap.containsKey(textId)) {
            return null;
        }
        Map<GameLanguage, String> map = this.l10nTextMap.get(textId);
        String value = map.get(language);
        return getString(value, values);
    }

    private String getString(String str, Object... params) {
        if (str == null) {
            return null;
        }
        if (params.length > 0) {
            String tmpString = str;
            for (int i = 0; i < params.length; i++) {
                try {
                    tmpString = tmpString.replaceAll("\\{" + i + "\\}", params[i] == null ? "" : Matcher.quoteReplacement(params[i].toString()));
                } catch (Exception e) {
                    LoggerService.error("activity base replace text error source=" + str + " target=" + i + " tarseStr=" + params[i], e);
                }
            }
            return tmpString;
        } else {
            return str;
        }
    }

    public String getTitle(GameLanguage language) {
        String title = getl10nText(titleTextId, language);
        if (title == null) {
            title = getl10nText(titleTextId2, language);
        }
        return title;
    }

    public String getDesc(GameLanguage language) {
        String desc = getl10nText(descTextId, language);
        if (desc == null) {
            desc = getl10nText(descTextId2, language);
        }
        return desc;
    }

    public String getExtraText1(GameLanguage language) {
        return getl10nText(extraText1Id, language);
    }

    public String getExtraText2(GameLanguage language) {
        return getl10nText(extraText2Id, language);
    }

    public String getContent(GameLanguage language) {
        String content = getl10nText(contentTextId, language);
        if (content == null) {
            content = getl10nText(contentTextId2, language);
        }
        return content;
    }

    public String getContente2(GameLanguage language) {
        String content = getl10nText(contentTextId2, language);
        return content;
    }

    public String getLinkUrl(GameLanguage language) {
        return getl10nText(urlTextId, language);
    }

    public String getBackGround() {
        return backGround;
    }

    public String getBackGround1() {
        return backGround1;
    }

    public String getBackGround2() {
        return backGround2;
    }

    public String getIcon() {
        return icon;
    }
    
    public String getRewardvalue() {
		return rewardvalue;
	}

    public String getBanner() {
    	return banner;
    }
    
    public int getTheme() {
        return theme;
    }
    
    public boolean isExhibition(GameLanguage language) {
        if (isEnable() && status == ActivityStatus.Valid && isViewValid()) {
            if (!StringUtils.isEmpty(icon) && !StringUtils.isEmpty(getTitle(language)) && !StringUtils.isEmpty(getDesc(language))) {
                return true;
            }
            if (this.type != ActivityType.itemLotto && this.type != ActivityType.itemExchange && this.type != ActivityType.FestivalOrnament) { //这两个活动比较特殊，设置就没有这些东西
                if (StringUtils.isEmpty(icon)) {
                    LoggerService.error("activity " + this.id + " name " + this.name + " icon is null!", new RuntimeException());
                } else if (StringUtils.isEmpty(getTitle(language))) {
                    LoggerService.error("activity " + this.id + " name " + this.name + " language " + language.toString() + " title is null!",
                            new RuntimeException());
                } else if (StringUtils.isEmpty(getDesc(language))) {
                    LoggerService.error("activity " + this.id + " name " + this.name + " language " + language.toString() + " desc is null!",
                            new RuntimeException());
                }
            }
        }
        return false;
    }

    public boolean isVisible() {
        return visible;
    }

    private ActivityExhibitionItem createExhibitonItem(GameLanguage language) {
        String desc = getDesc(language);
        String title = getTitle(language);
        ActivityExhibitionItem item = new ActivityExhibitionItem();
        item.background = backGround;
        item.icon = icon;
        item.id = id;
        item.startTime = this.getBeginTime();
        item.endTime = this.getEndTime();
        item.desc = desc;
        item.title = title;
        item.type = type.id();
        item.banner = banner;
        if (this.recommend) {
            item.recommend = isRecommend();
        }
        item.actTheme = theme;
        return item;
    }

    public ActivityExhibitionItem toExhibitonItem(GameLanguage language) {
        if (isExhibition(language)) {
            return createExhibitonItem(language);
        } else if (language != GameLanguage.en_US) {
            if (isExhibition(GameLanguage.en_US)) {
                return createExhibitonItem(GameLanguage.en_US);                
            }
        }
        return null;
    }

    private String getActivityTimes() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return "(" + format.format(new Date(this.getBeginTime() * 1000l)) + "- " + format.format(new Date(this.getEndTime() * 1000l)) + ")";
    }

    public String getNoticeTitle(GameLanguage language) {

        return getl10nText(noticeTitle, language, this.getTitle(language), getActivityTimes());
    }

    public String getNoticeContent(GameLanguage language) {
        return getl10nText(noticeContent, language, this.getTitle(language), getActivityTimes());
    }

    public boolean isSendSysMail() {
        Map<GameLanguage, String> titleMap = l10nTextMap.get(noticeTitle);
        Map<GameLanguage, String> contentMap = l10nTextMap.get(noticeContent);
        if (titleMap != null && contentMap != null && titleMap.size() > 0 && contentMap.size() > 0) {
            return true;
        }
        return false;
    }
    
    public boolean getRecommend() {
        return recommend;
    }

    public boolean isRecommend() {
        if (this.recommend) {
            int now = Time.nowInt();
            if (now > this.recommendBeginTime && now < this.recommendEndTime) {
                return true;
            }
        }
        return false;
    }
    
    public String getContent3(String textId, GameLanguage lan) {
        if (!this.l10nTextMap.containsKey(textId)) {
            return "";
        }
        Map<GameLanguage, String> titleMap = l10nTextMap.get(textId);
        if(titleMap == null){
            return "";
        }
        String value = titleMap.get(lan);
        if (value == null) {
            value = titleMap.get(GameLanguage.en_US);
        }
        return value;
    }

    // 设置开服时间是开服活动的必须条件
    public boolean isOpenServerActivityIncurrentServer() {
        return ActivityConfManager.instance != null && ActivityConfManager.instance.getServerLoopOpenTime() > 0 && isOpenActivity && openValidDay > 0
                && openStartDay >= 0 && ActivityType.isOpenServerActivity(type);
    }

    public void setPreviewTime(int previewTime) {
        this.previewTime = previewTime;
    }

    public void setEndviewTime(int endviewTime) {
        this.endviewTime = endviewTime;
    }

}
