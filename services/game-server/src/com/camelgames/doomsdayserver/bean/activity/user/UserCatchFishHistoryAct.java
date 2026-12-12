package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.noviceguidance.UserNoviceGuidanceStatusData;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.CatchFishLevelConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.FishConf;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;

@CacheAnnotation(prefix = "u_c_fish_h_a")
public class UserCatchFishHistoryAct extends EntryObject implements SqlObject {

    public static final String EntryTableName = "user_catch_fish_act_history";
    private static final long serialVersionUID = -4284277102055746349L;

    private long userId;
    // 捕鱼的记录
    private Map<Integer, Integer> fishCollectionMap = Maps.newHashMap();

    protected transient Object[] oldColumnsValues;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.fishCollectionMap = GameUtility.convertListStringToMap(rs.getString("fish_collection"));
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] {userId};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "user_id", "fish_collection"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                userId,
                GameUtility.convertIntMapToStr(fishCollectionMap)
        };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnsValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnsValues = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] {"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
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

    public Map<Integer, Integer> getFishCollectionMap() {
        return fishCollectionMap;
    }

    public void setFishCollectionMap(Map<Integer, Integer> fishCollectionMap) {
        this.fishCollectionMap = fishCollectionMap;
    }

    public void addFishMap(Map<Integer, Integer> fishGidMap) {
        fishGidMap.forEach((gid, num) -> {
            this.fishCollectionMap.merge(gid, num, Integer::sum);
        });
    }
}
