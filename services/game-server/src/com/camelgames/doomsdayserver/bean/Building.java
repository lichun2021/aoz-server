package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.BuildQueueType;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "b")
public class Building extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060526L;

    public static final String EntryTableName = "user_building";

    long id;
    long userId;
    int gid;
    int level;
    BuildingStatus status;
    int finishTime;// upgrade or destory finishing time
    int buildPosition;
    boolean canRequestHelp;
    List<BuildingProduction> prodList = new ArrayList<BuildingProduction>();
    BuildQueueType buildQueue;
    List<BuildingProduction> unHarvestList = Lists.newArrayList(); // 如果是红土地，表示所有未收货的材料;如果是灵魂熔炉，表示原材料和装备
    String[] incrementColunmNames = null;
    transient Object[] oldColumnValue;
    
    private int historyFlag; // 是否记录历史建造消耗 0:未记录, 1:记录
    private List<Integer> historyCost = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.status = IdEnum.get(BuildingStatus.class, rs.getInt("status"));
        this.finishTime = rs.getInt("finish_time");
        this.buildPosition = rs.getInt("build_position");
        this.canRequestHelp = rs.getBoolean("can_help");
        String prodStr = rs.getString("prods");
        if (!StringUtils.isEmpty(prodStr)) {
            prodList.clear();
            List<Integer> list = GameUtility.convertStringArrayToIntegerList(prodStr.split(","));
            for (int i = 0; i < list.size() / 2; i++) {
                prodList.add(new BuildingProduction(list.get(i * 2), list.get(i * 2 + 1)));
            }
        }
        buildQueue = IdEnum.get(BuildQueueType.class, rs.getInt("build_queue"));
        String unharvestStr = rs.getString("unharvests");
        if (!StringUtils.isEmpty(unharvestStr)) {
            this.unHarvestList.clear();
            List<Integer> list = GameUtility.convertStringArrayToIntegerList(unharvestStr.split(","));
            for (int i = 0; i < list.size() / 2; i++) {
                this.unHarvestList.add(new BuildingProduction(list.get(i * 2), list.get(i * 2 + 1)));
            }
        }
        
        this.historyFlag = rs.getInt("history_flag");
        this.historyCost = GameUtility.convertStringToList(rs.getString("history_cost"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "level", "status", "finish_time", "prods", "build_position", "can_help", "build_queue", "unharvests" , "history_flag", "history_cost" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid, level, status.id(), finishTime, StringUtils.join(prodList, ","), buildPosition, canRequestHelp, this.buildQueue.id(),
                StringUtils.join(unHarvestList, ",") , this.historyFlag, GameUtility.convertListToString(this.historyCost) };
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
        return incrementColunmNames;
    }

    public void setFinishTimeIncreaseColumn() {
        incrementColunmNames = new String[] { "finish_time" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;

    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public Building() {
        userId = -1;
        gid = -1;
        level = 0;
        status = GameEnums.BuildingStatus.construct;
        finishTime = 0;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public BuildingStatus getStatus() {
        return status;
    }

    public void setStatus(BuildingStatus status) {
        this.status = status;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public boolean isProducing() {
        return status == GameEnums.BuildingStatus.producing;
    }

    public boolean isDemolishing() {
        return status == GameEnums.BuildingStatus.demolishing;
    }

    public boolean isUpgrade() {
        return status == GameEnums.BuildingStatus.upgrading;
    }

    public boolean isIdle() {
        return status == GameEnums.BuildingStatus.idle;
    }

    public boolean isContruct() {
        return status == GameEnums.BuildingStatus.construct;
    }

    public boolean isHarvest() {
        return status == GameEnums.BuildingStatus.harvest;
    }

    public boolean canHarvest() {
        return isHarvest() || isIdle(); //资源矿idle也能收获
    }

    public int getBuildPosition() {
        return buildPosition;
    }

    public void setBuildPosition(int buildPosition) {
        this.buildPosition = buildPosition;
    }

    public int getTimeLeft() {
        if (isContruct() || isUpgrade() || isProducing() || isDemolishing()) {
            int left = finishTime - Time.nowInt();
            return left > 0 ? left : 0;
        } else if (isIdle() && (GlobalType.isCityResourceBuilding(gid) || GlobalType.isCityMagicCrystalOre(gid))) {
            int left = Time.nowInt() - finishTime;
            return left;
        } else {
            return 0;
        }
    }

    public void addProduction(int productionGid, int addCount) {
        prodList.add(new BuildingProduction(productionGid, addCount));
    }

    public List<BuildingProduction> getProduction() {
        return Collections.unmodifiableList(prodList);
    }

    public List<Integer> getProductionData() {
        List<Integer> data = new ArrayList<Integer>();
        for (BuildingProduction production : prodList) {
            data.add(production.getProductionType());
            data.add(production.getProductionCount());
        }
        return data;
    }

    public void clearProduction() {
        prodList.clear();
    }

    public boolean isCanRequestHelp() {
        return canRequestHelp;
    }

    public void setCanRequestHelp(boolean canRequestHelp) {
        this.canRequestHelp = canRequestHelp;
    }

    public BuildQueueType getBuildQueue() {
        return buildQueue;
    }

    public void setBuildQueue(BuildQueueType buildQueue) {
        this.buildQueue = buildQueue;
    }

    public List<BuildingProduction> getUnHarvestList() {
        return Collections.unmodifiableList(unHarvestList);
    }

    public void setUnHarvestList(List<BuildingProduction> unHarvestList) {
        this.unHarvestList = unHarvestList;
    }

    public void addUnHarvest(int productionGid, int addCount) {
        this.unHarvestList.add(new BuildingProduction(productionGid, addCount));
    }

    public List<Integer> getUnharvestData() {
        List<Integer> data = new ArrayList<Integer>();
        for (BuildingProduction production : unHarvestList) {
            data.add(production.getProductionType());
            data.add(production.getProductionCount());
        }
        return data;
    }

    public void clearUnharvest() {
        unHarvestList.clear();
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    public int getHistoryFlag() {
        return historyFlag;
    }

    public List<Integer> getHistoryCost() {
        return historyCost;
    }

    public void setHistoryFlag(int historyFlag) {
        this.historyFlag = historyFlag;
    }

    public void setHistoryCost(List<Integer> historyCost) {
        this.historyCost = historyCost;
    }

    public void addHistoryRewards(List<Reward> rwds) {
        List<Reward> his = RewardUtil.fromList(this.historyCost);
        his = RewardUtil.combine(his, rwds);
        this.historyCost = RewardUtil.toList(his);
    }
}