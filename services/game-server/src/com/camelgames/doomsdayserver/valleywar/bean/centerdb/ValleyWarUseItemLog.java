package com.camelgames.doomsdayserver.valleywar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "valley_war_use_item_log")
public class ValleyWarUseItemLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "valley_war_use_item_log";

    private long id;
    private long userId;
    private long warId;
    private int fdate;
    private int count67240257;

    private int count67240260;

    private int count67240263;

    private int count67240264;

    private int count67240265;

    private int count67240266;

    private int count67240269;

    private int count67240272;

    private int count67240273;

    private int count67240274;

    private int count67240275;

    private int count67240276;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.fdate = rs.getInt("fdate");
        this.count67240257 = rs.getInt("count67240257");
        this.count67240260 = rs.getInt("count67240260");
        this.count67240263 = rs.getInt("count67240263");
        this.count67240264 = rs.getInt("count67240264");
        this.count67240265 = rs.getInt("count67240265");
        this.count67240266 = rs.getInt("count67240266");
        this.count67240269 = rs.getInt("count67240269");
        this.count67240272 = rs.getInt("count67240272");
        this.count67240273 = rs.getInt("count67240273");
        this.count67240274 = rs.getInt("count67240274");
        this.count67240275 = rs.getInt("count67240275");
        this.count67240276 = rs.getInt("count67240276");

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "fdate", "count67240257", "count67240260", "count67240263", "count67240264", "count67240265", "count67240266", "count67240269",
                "count67240272", "count67240273", "count67240274", "count67240275", "count67240276" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.fdate, count67240257, count67240260, count67240263, count67240264, count67240265, count67240266, count67240269, count67240272,
                count67240273, count67240274, count67240275, count67240276 };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public int getDate() {
        return fdate;
    }

    public long getWarId() {
        return warId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public ValleyWarUseItemLog(long userId, long warId, int itemId, int count, int date) {
        // pvpItem1(67240257), pvpItem2(67240260), pvpItem3(67240263),
        // pvpItem4(67240264), pvpItem5(67240265), pvpItem6(67240266),
        // pvpItem7(67240269), pvpItem8(67240272), pvpItem9(67240274),
        // halo(67240273), // 光环光环范围内据点发生的战斗中，我方部队的攻击力提升$0%；本据点被攻破后，光环失效
        // circuitous(67240275), // 迂回 跳过当前据点，直接进攻下个据点
        // contaminated(67240276), // 污染 去除一个敌方的光环
    	
    	
    	
//        switch (GlobalType.get(itemId)) {
//        case pvpItem1:
//            count67240257 = count;
//            break;
//        case pvpItem2:
//            count67240260 = count;
//            break;
//        case pvpItem3:
//            count67240263 = count;
//            break;
//        case pvpItem4:
//            count67240264 = count;
//            break;
//        case pvpItem5:
//            count67240265 = count;
//            break;
//        case pvpItem6:
//            count67240266 = count;
//            break;
//        case pvpItem7:
//            count67240269 = count;
//            break;
//        case pvpItem8:
//            count67240272 = count;
//            break;
//        case pvpItem9:
//            count67240274 = count;
//            break;
//        case halo:
//            count67240273 = count;
//            break;
//        case circuitous:
//            count67240275 = count;
//            break;
//        case contaminated:
//            count67240276 = count;
//            break;
//        default:
//            break;
//        }
//
//        this.userId = userId;
//        this.warId = warId;
//        this.fdate = date;
    }

    public void addItemCount(int itemId, int count) {
//        switch (GlobalType.get(itemId)) {
//        case pvpItem1:
//            count67240257 += count;
//            break;
//        case pvpItem2:
//            count67240260 += count;
//            break;
//        case pvpItem3:
//            count67240263 += count;
//            break;
//        case pvpItem4:
//            count67240264 += count;
//            break;
//        case pvpItem5:
//            count67240265 += count;
//            break;
//        case pvpItem6:
//            count67240266 += count;
//            break;
//        case pvpItem7:
//            count67240269 += count;
//            break;
//        case pvpItem8:
//            count67240272 += count;
//            break;
//        case pvpItem9:
//            count67240274 += count;
//            break;
//        case halo:
//            count67240273 += count;
//            break;
//        case circuitous:
//            count67240275 += count;
//            break;
//        case contaminated:
//            count67240276 += count;
//            break;
//        default:
//            break;
//        }
    }

    public int getItemCount(int itemId) {
        int count = 0;
//        switch (GlobalType.get(itemId)) {
//        case pvpItem1:
//            count = count67240257;
//            break;
//        case pvpItem2:
//            count = count67240260;
//            break;
//        case pvpItem3:
//            count = count67240263;
//            break;
//        case pvpItem4:
//            count = count67240264;
//            break;
//        case pvpItem5:
//            count = count67240265;
//            break;
//        case pvpItem6:
//            count = count67240266;
//            break;
//        case pvpItem7:
//            count = count67240269;
//            break;
//        case pvpItem8:
//            count = count67240272;
//            break;
//        case pvpItem9:
//            count = count67240274;
//            break;
//        case halo:
//            count = count67240273;
//            break;
//        case circuitous:
//            count = count67240275;
//            break;
//        case contaminated:
//            count = count67240276;
//            break;
//        default:
//            break;
//        }
        return count;

    }

    public ValleyWarUseItemLog() {

    }

}