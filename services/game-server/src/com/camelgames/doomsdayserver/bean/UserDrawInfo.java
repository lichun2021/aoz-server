package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.DrawType;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.DrawConfManager;
import com.camelgames.doomsdayserver.configs.DrawLuckyConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

@CacheAnnotation(prefix = "udi")
public class UserDrawInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 4452899612289376650L;

    public static final String EntryTableName = "user_draw_info";

    private long userId;
    private long lastRefreshTime;
    private List<Integer> lucky = Lists.newArrayList();
    private LinkedHashMap<Integer, Integer> luckyTake = Maps.newLinkedHashMap();
    private List<Integer> divine = Lists.newArrayList();
    private LinkedHashMap<Integer, Integer> divineTake = Maps.newLinkedHashMap();
    private DrawType drawType = DrawType.Lucky;
    private int divineTimes = 0;
    private int luckyTimes;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.lastRefreshTime = rs.getLong("last_refresh_time");
        this.lucky = GameUtility.convertStringToList(rs.getString("lucky"), Integer.class);
        this.luckyTake = strToLinkedHashMap(rs.getString("lucky_take"));
        this.divine = GameUtility.convertStringToList(rs.getString("divine"), Integer.class);
        this.divineTake = strToLinkedHashMap(rs.getString("divine_take"));
        this.drawType = IdEnum.get(DrawType.class, rs.getInt("draw_type"));
        this.divineTimes = rs.getInt("divine_reset");
        this.luckyTimes = rs.getInt("lucky_reset");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "last_refresh_time", "lucky", "lucky_take", "divine", "divine_take", "draw_type", "divine_reset", "lucky_reset" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.lastRefreshTime, GameUtility.convertListToString(this.lucky), linkedHashMapToStr(this.luckyTake), GameUtility.convertListToString(this.divine),
                linkedHashMapToStr(this.divineTake), this.drawType.id(), this.divineTimes, this.luckyTimes };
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
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getLastRefreshTime() {
        return lastRefreshTime;
    }

    public List<Integer> getLucky() {
        return Lists.newArrayList(lucky);
    }

    public LinkedHashMap<Integer, Integer> getLuckyTake() {
        return Maps.newLinkedHashMap(luckyTake);
    }

    public List<Integer> getDivine() {
        return Lists.newArrayList(divine);
    }

    public LinkedHashMap<Integer, Integer> getDivineTake() {
        return Maps.newLinkedHashMap(divineTake);
    }

    public void setLastRefreshTime(long lastRefreshTime) {
        this.lastRefreshTime = lastRefreshTime;
    }

    public void setLucky(List<Integer> lucky) {
        this.lucky = lucky;
    }

    public void setLuckyTake(LinkedHashMap<Integer, Integer> luckyTake) {
        this.luckyTake = luckyTake;
    }

    public void setDivine(List<Integer> divine) {
        this.divine = divine;
    }

    public void setDivineTake(LinkedHashMap<Integer, Integer> divineTake) {
        this.divineTake = divineTake;
    }

    public DrawType getDrawType() {
        return drawType;
    }

    public void setDrawType(DrawType drawType) {
        this.drawType = drawType;
    }

    public int getDivineTimes() {
        return divineTimes;
    }

    public void setDivineTimes(int divineTimes) {
        this.divineTimes = divineTimes;
    }

    public int getDivineCost() {
        if (this.drawType == DrawType.CostDivine) {
            return (int) Math.pow(2, this.divineTimes);
        }
        return 0;
    }

    public void addDivineTimes() {
        this.divineTimes++;
    }

    public int getDrawTypeId() {
        if (this.drawType == DrawType.FreeDivine || this.drawType == DrawType.CostDivine) {
            return DrawType.FreeDivine.id();
        }
        return this.drawType.id();
    }

    public void refresh() {
        long oldRefreshTime = this.lastRefreshTime;
        int cityLevel = CityService.instance.getCityLevel(this.userId);
        this.lastRefreshTime = Time.nowLong();
        this.lucky = DrawConfManager.refreshDraw(DrawType.Lucky, cityLevel);
        this.luckyTake = Maps.newLinkedHashMap();
        this.divine = DrawConfManager.refreshDraw(DrawType.FreeDivine, cityLevel);
        this.divineTake = Maps.newLinkedHashMap();
        this.drawType = DrawType.Lucky;
        this.divineTimes = 0;

        if (Time.isSameDay(oldRefreshTime, this.lastRefreshTime)) {
            this.luckyTimes++;
        } else {
            this.luckyTimes = 0;
        }
    }

    public void cancelDivine() {
        int cityLevel = CityService.instance.getCityLevel(this.userId);
        this.divine = DrawConfManager.refreshDraw(DrawType.FreeDivine, cityLevel);
        this.divineTake = Maps.newLinkedHashMap();
        this.drawType = DrawType.Lucky;
        this.divineTimes = 0;
    }

    public void addLuckyTake(int pos, int id) {
        this.luckyTake.put(pos, id);
    }

    public void addDivineTake(int pos, int id) {
        this.divineTake.put(pos, id);
    }

    public int hasTakeLucky(int id) {
        return this.luckyTake.containsValue(id) ? 1 : 0;
    }

    public int hasTakeDivine(int id) {
        return this.divineTake.containsValue(id) ? 1 : 0;
    }

    public int getDivineCritRateTotal() {
        int critRate = 0;
        List<Integer> list = Lists.newArrayList(this.divineTake.values());
        for (int index = list.size() - 1; index >= 0; index--) {
            int itemId = list.get(index);
            DrawLuckyConf conf = ConfigManager.getInstance().getDrawDivineConfMap().get(itemId);
            if (GlobalType.isCritRate(conf.getGid())) {
                critRate += GlobalType.getCritRate(conf.getGid());
            } else {
                break;
            }
        }
        return critRate;
    }

    public List<Integer> getDivineLeftItems() {
        Set<Integer> left = Sets.newHashSet();
        left.addAll(this.divine);
        left.removeAll(this.divineTake.values());
        return Lists.newArrayList(left);
    }

    public int getResetCost() {
        if (Time.isSameDay(Time.nowLong(), this.lastRefreshTime))
            return GlobalConf.instance.getDrawLuckResetMojo();
        return 0;
    }

    // 对 LinkedHashMap 序列化反序列化必须保证顺序
    private LinkedHashMap<Integer, Integer> strToLinkedHashMap(String str) {
        LinkedHashMap<Integer, Integer> map = Maps.newLinkedHashMap();
        List<Integer> list = GameUtility.convertStringToList(str, Integer.class);
        for (int index = 0; index < list.size(); index += 2) {
            map.put(list.get(index), list.get(index + 1));
        }
        return map;
    }

    private String linkedHashMapToStr(LinkedHashMap<Integer, Integer> map) {
        List<Integer> list = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            list.add(ent.getKey());
            list.add(ent.getValue());
        }
        return GameUtility.convertListToString(list);
    }

    public int getLuckyTimes() {
        return luckyTimes;
    }

    public UserDrawInfo setLuckyTimes(int luckyTimes) {
        this.luckyTimes = luckyTimes;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}