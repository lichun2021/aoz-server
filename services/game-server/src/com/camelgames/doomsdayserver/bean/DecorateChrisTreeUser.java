package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.camelgames.doomsdayserver.configs.DecorateChrisTreeActivityConf;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import org.apache.commons.lang.StringUtils;

@CacheAnnotation(prefix = "decorate_chris_tree_user")
public class DecorateChrisTreeUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "decorate_chris_tree_user";

    private long id;

    private long userId;

    private long activityId;

    private int score;

    private List<Reward> haveBuyShop = Lists.newArrayList();

    private int refShopTime;

    private List<Reward> haveBuyExShop = Lists.newArrayList();

    private String haveBuyExShops;

    private int lastUpdateTimeInt;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("act_id");
        this.score = rs.getInt("score");
        this.haveBuyShop = RewardUtil.from(rs.getString("have_buy_shop"));
        this.refShopTime = rs.getInt("ref_shop_time");
        this.haveBuyExShop = RewardUtil.from(rs.getString("have_buy_ex_shop"));
        this.lastUpdateTimeInt = rs.getInt("last_update_time_int");
        this.haveBuyExShops = rs.getString("have_buy_ex_shops");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "act_id", "score", "have_buy_shop", "ref_shop_time", "have_buy_ex_shop", "last_update_time_int", "have_buy_ex_shops"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.activityId, this.score, RewardUtil.to(this.haveBuyShop), this.refShopTime, RewardUtil.to(this.haveBuyExShop), this.lastUpdateTimeInt,
                this.haveBuyExShops};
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
        return new String[]{"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{userId};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public List<Reward> getHaveBuyShop() {
        return haveBuyShop;
    }

    public void setHaveBuyShop(List<Reward> haveBuyShop) {
        this.haveBuyShop = haveBuyShop;
    }

    public int getRefShopTime() {
        return refShopTime;
    }

    public void setRefShopTime(int refShopTime) {
        this.refShopTime = refShopTime;
    }

    public List<Reward> getHaveBuyExShop() {
        return haveBuyExShop;
    }

    public String getHaveBuyExShops() {
        return haveBuyExShops;
    }

    public void setHaveBuyExShops(String haveBuyExShops) {
        this.haveBuyExShops = haveBuyExShops;
    }

    public void setHaveBuyExShop(List<Reward> haveBuyExShop) {
        this.haveBuyExShop = haveBuyExShop;
    }

    public int getLastUpdateTimeInt() {
        return lastUpdateTimeInt;
    }

    public void setLastUpdateTimeInt(int lastUpdateTimeInt) {
        this.lastUpdateTimeInt = lastUpdateTimeInt;
    }

    public Map<Integer, Reward> getHaveBuyShopItemMap() {
        Map<Integer, Reward> map = new HashMap<>();
        for (Reward reward : haveBuyShop) {
            map.put(reward.getId(), reward);
        }
        return map;
    }

    public Map<Integer, List<Reward>> getShopGoodsMap(DecorateChrisTreeActivityConf conf) {


        String[] shopGoodsArr = haveBuyExShops!=null?haveBuyExShops.split(";",4):new String[]{};
        Map<Integer, List<Reward>> shopGoodsMap = Maps.newTreeMap();
        int size = conf.getPageShowList().size();
        for (int i = 0; i < size; i++) {
            int pageShowId = conf.getPageShowList().get(i);
            List<Reward> pageGoods = null;
            if (shopGoodsArr.length > i ) {
                pageGoods = RewardUtil.from(StringUtils.trim(shopGoodsArr[i]));
            } else {
                pageGoods = Lists.newArrayList();
            }

            shopGoodsMap.put(pageShowId, pageGoods);
        }
        return shopGoodsMap;

    }

    public static void main(String[] args) {
        System.out.println("67240368,0,1;;;".split(";",4).length);
        List<String> strs = Arrays.stream("67240368,0,1;;;".split(";",4)).collect(Collectors.toList());
        strs.forEach(s-> System.out.println("str="+s));
        System.out.println(StringUtils.split("67240368,0,1; ; ; ", ";").length);
    }

    public String genStrShopEx(Map<Integer, List<Reward>> shopGoodsMap){
        String finalShopExStr = "";
        List<String> strList = Lists.newArrayList();
        for(Map.Entry<Integer,List<Reward>> e :shopGoodsMap.entrySet()){
            strList.add(RewardUtil.convertListToStr(e.getValue()));
        }
        finalShopExStr = String.join(";", strList);

        return finalShopExStr;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
