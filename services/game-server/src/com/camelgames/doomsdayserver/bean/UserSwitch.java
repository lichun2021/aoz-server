package com.camelgames.doomsdayserver.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@CacheAnnotation(prefix = "user_s_")
public class UserSwitch extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final int CLOSE = 0;
    public static final int OPEN = 1;
    public static final int NIGHT_CLOSE_SOUND = 2;//夜间关闭声音

    private long userId;

    private Map<Integer, Integer> switches = Maps.newHashMap();

    private List<Integer> untransLanguages = Lists.newArrayList(); // 禁用的翻译

    /**
     * 最后一次推送给客户端的消息通知ID
     */
    private long last;

    private int acceptHelpCount;
    private int acceptHelpTime;
    
    private List<Integer> hideWarTypes = Lists.newArrayList();
    private int farmVertifyCode;
    private int buildVertifyCode;
    /**
     * 客户端是否开通了推送
     */
    private boolean isClientOpenPush;
    
    private List<Integer> assistantList = Lists.newArrayList();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        switches = GameUtility.parseTypeCountStringToMap(rs.getString("switches"));
        this.last = rs.getLong("last");

        String autoTranslateLanguage = rs.getString("auto_languages");
        if (!StringUtil.isNullOrTrimEmpty(autoTranslateLanguage)) {
            untransLanguages = GameUtility.convertStringToList(autoTranslateLanguage, Integer.class);
        }
        this.acceptHelpCount = rs.getInt("ahc");
        this.acceptHelpTime = rs.getInt("aht");
        this.hideWarTypes = GameUtility.convertStringToList(rs.getString("hwt"), Integer.class);
        this.farmVertifyCode = rs.getInt("fvc");
        this.buildVertifyCode = rs.getInt("bvc");
        this.assistantList = GameUtility.convertStringToList(rs.getString("assistant_list"), Integer.class);
        this.isClientOpenPush = rs.getBoolean("is_client_open_push");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "switches", "last", "auto_languages", "ahc", "aht" ,"hwt" , "fvc", "bvc" , "assistant_list","is_client_open_push" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.parseTypeCountMapToString(this.switches), this.last,
                GameUtility.convertListToString(this.untransLanguages), acceptHelpCount, acceptHelpTime ,GameUtility.convertListToString(
                        this.hideWarTypes), this.farmVertifyCode, this.buildVertifyCode, GameUtility.convertListToString(this.assistantList),
                this.isClientOpenPush};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return "user_switch";
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, Integer> getSwitches() {
        return switches;
    }

    public void setSwitches(Map<Integer, Integer> switches) {
        this.switches = switches;
    }

    public List<Integer> getUntransLanguages() {
        return untransLanguages;
    }

    public void setUntransLanguages(List<Integer> untransLanguages) {
        this.untransLanguages = untransLanguages;
    }

    public long getLast() {
        return last;
    }

    public void setLast(long last) {
        this.last = last;
    }

    public Boolean isOpen(int switchId) {
        return this.switches.containsKey(switchId) && this.switches.get(switchId) > 0;
    }
    public Boolean isCloseSoundAtNight(int switchId) {
        return this.switches.containsKey(switchId) && this.switches.get(switchId) == 2;
    }
    public List<GameLanguage> getAutoGameLanguages() {
        List<GameLanguage> list = Lists.newArrayList();
        for (int lan : this.untransLanguages) {
            list.add(IdEnum.get(GameLanguage.class, lan));
        }
        return list;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getAcceptHelpCount() {
        return acceptHelpCount;
    }

    public void setAcceptHelpCount(int acceptHelpCount) {
        this.acceptHelpCount = acceptHelpCount;
    }

    public int getAcceptHelpTime() {
        return acceptHelpTime;
    }

    public void setAcceptHelpTime(int acceptHelpTime) {
        this.acceptHelpTime = acceptHelpTime;
    }
    
    public List<Integer> getHideWarTypes() {
        return hideWarTypes;
    }

    public void setHideWarTypes(List<Integer> hideWarTypes) {
        this.hideWarTypes = hideWarTypes;
    }
    

    public int getFarmVertifyCode() {
        return farmVertifyCode;
    }

    public void setFarmVertifyCode(int farmVertifyCode) {
        this.farmVertifyCode = farmVertifyCode;
    }

    public int getBuildVertifyCode() {
        return buildVertifyCode;
    }

    public void setBuildVertifyCode(int buildVertifyCode) {
        this.buildVertifyCode = buildVertifyCode;
    }

    
    public List<Integer> getAssistantList() {
        return assistantList;
    }

    public void setAssistantList(List<Integer> assistantList) {
        this.assistantList = assistantList;
    }

    public boolean isClientOpenPush() {
        return isClientOpenPush;
    }

    public void setClientOpenPush(boolean clientOpenPush) {
        isClientOpenPush = clientOpenPush;
    }
}
