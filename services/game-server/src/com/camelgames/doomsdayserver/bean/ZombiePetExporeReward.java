package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewZombiePetExploreReward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "zombie_p_e_r")
public class ZombiePetExporeReward extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -912692132505788301L;

    public static final String EntryTableName = "zombie_pet_explore_reward";

    private long id;
    private long userId;
    private int gid;
    private int petGid;
    private int quality;
    private int exploreTime;//探索需要时间
    private List<Reward> exploreRewards;//奖励

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.petGid = rs.getInt("pet_gid");
        this.quality = rs.getInt("quality");
        this.exploreTime = rs.getInt("explore_time");
        this.exploreRewards = RewardUtil.from(rs.getString("explore_rewards"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id","gid", "pet_gid", "quality", "explore_time", "explore_rewards"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.gid,this.petGid, this.quality, this.exploreTime , RewardUtil.to(this.exploreRewards)};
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
        return EntryTableName;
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
        return this.id;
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

    public List<Reward> getExploreRewards() {
        return exploreRewards;
    }

    public void setExploreRewards(List<Reward> exploreRewards) {
        this.exploreRewards = exploreRewards;
    }
    
    public int getQuality() {
        return quality;
    }

    public void setQuality(int quality) {
        this.quality = quality;
    }
    
    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }
    
    public int getPetGid() {
        return petGid;
    }

    public void setPetGid(int petGid) {
        this.petGid = petGid;
    }
    
    public int getExploreTime() {
        return exploreTime;
    }

    public void setExploreTime(int exploreTime) {
        this.exploreTime = exploreTime;
    }
    
    public ViewZombiePetExploreReward toView(){
        ViewZombiePetExploreReward view = new ViewZombiePetExploreReward();
        view.id = this.id;
        view.gid = this.gid;
        view.quality = this.quality;
        view.rewards = this.exploreRewards;
        view.time = this.exploreTime;
        
        return view;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
}