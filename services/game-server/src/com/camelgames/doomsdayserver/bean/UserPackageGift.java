package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPackageGift;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "user_pg_")
public class UserPackageGift extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365214393629396471L;

    public static final String EntryTableName = "user_package_gift";
    
    private long id;
    private long userId;
    private long sendUserId;
    private int sendAction;//发放行为
    private long sendTime;//发放时间
    private long rewardTime;//领取时间
    private List<Integer> rewards = Lists.newArrayList();
    private int anonymous;
    private int rewarded;// 0 未领取 1 领取过
    private String packageName;//如果是购买礼包显示礼包名称
    private int layer;//层数（品质）
  
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.sendUserId = rs.getLong("send_userid");
        this.sendAction = rs.getInt("send_action");
        this.sendTime = rs.getLong("send_time");
        this.rewardTime = rs.getLong("reward_time");
        this.rewards = GameUtility.convertStringToList(rs.getString("rewards"), Integer.class) ;
        this.anonymous = rs.getInt("anonymous");
        this.rewarded = rs.getInt("rewarded");
        this.packageName = rs.getString("package_name");
        this.layer = rs.getInt("layer");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {"id",  "user_id",  "send_userid", "send_action","send_time","reward_time" ,"rewards","anonymous","rewarded","package_name","layer"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {this.id, this.userId,this.sendUserId, this.sendAction ,this.sendTime,this.rewardTime, GameUtility.convertListToString(this.rewards),this.anonymous,this.rewarded,this.packageName,this.layer};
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

    public void setId(long id) {
        this.id = id;
    }


    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }
    
    public long getSendUserId() {
        return sendUserId;
    }

    public void setSendUserId(long sendUserId) {
        this.sendUserId = sendUserId;
    }

    public int getSendAction() {
        return sendAction;
    }

    public void setSendAction(int sendAction) {
        this.sendAction = sendAction;
    }

    public long getSendTime() {
        return sendTime;
    }

    public void setSendTime(long sendTime) {
        this.sendTime = sendTime;
    }
    
    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

    public List<Integer> getRewards() {
        return rewards;
    }

    public void setRewards(List<Integer> rewards) {
        this.rewards = rewards;
    }
    
    public int getAnonymous() {
        return anonymous;
    }

    public void setAnonymous(int anonymous) {
        this.anonymous = anonymous;
    }
    
    public int getRewarded() {
        return rewarded;
    }

    public void setRewarded(int rewarded) {
        this.rewarded = rewarded;
    }
    
    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }
    
    public int getLayer() {
        return layer;
    }

    public void setLayer(int layer) {
        this.layer = layer;
    }


    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    public ViewPackageGift toViewGift(boolean outOfDateFlag, long remainSeconds) {

        ViewPackageGift viewPackageGift = new ViewPackageGift();
        ViewUserSimple sendUserSimple = ViewService.instance.createSimplestUserInfoView(sendUserId);
        viewPackageGift.sendUser = sendUserSimple;

        viewPackageGift.id = this.id;
        viewPackageGift.sendAction = this.sendAction;
        viewPackageGift.sendTime = this.sendTime;
        viewPackageGift.rewardTime = this.rewardTime;
        viewPackageGift.anonymousSendGift = this.anonymous;
        viewPackageGift.packageName = this.packageName;
        viewPackageGift.rewards = RewardUtil.fromList(this.rewards);
        viewPackageGift.layer = this.layer;
        viewPackageGift.outOfDateFlag = outOfDateFlag;
        viewPackageGift.expirationDurationSeconds = remainSeconds;
        return viewPackageGift;
    }

}
