package com.camelgames.doomsdayserver.bean.chat;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "a_m_sp_p")
public class AllianceMarchSpeedPackage extends EntryObject implements SqlObject {
    long id;
    long userId;
    long allianceId;
    long finishTime;
    long chatId;
    int packageGid;
    int packageLevel;
    int leftCount;
    List<Long> data;//userId gid lv count time
    String message;
    boolean invalid;
    protected transient Object[] oldColumnValue;

    private static final long serialVersionUID = -8234257369271487637L;

    public static String EntryTableName = "alliance_marchspeed_package";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        finishTime = rs.getLong("finish_time");
        allianceId = rs.getLong("alliance_id");
        try {
            message = URLDecoder.decode(rs.getString("message"), "utf8");
        } catch (Exception e) {
            message = rs.getString("message");
        }
        chatId = rs.getInt("chat_id");
        packageGid = rs.getInt("package_gid");
        packageLevel = rs.getInt("package_level");
        leftCount = rs.getInt("left_count");
        data = GameUtility.convertStringToList(rs.getString("data"), Long.class);
        invalid = rs.getBoolean("invalid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "finish_time", "alliance_id", "message", "chat_id", "package_gid", "package_level","left_count", "data", "invalid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String decodeMessage = null;
        try {
            decodeMessage = URLEncoder.encode(message, "utf8");
        } catch (Exception e) {
            decodeMessage = message;
        }
        return new Object[] { id, userId, finishTime, allianceId, decodeMessage, chatId, packageGid, packageLevel, leftCount, GameUtility.convertListToString(data), invalid };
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
        return new String[] { "alliance_id" };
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
        return new long[] { allianceId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public List<Long> getData() {
        return Collections.unmodifiableList(data);
    }

    public void setData(List<Long> data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        try {
            this.message = URLDecoder.decode(URLEncoder.encode(message, "utf8").replaceAll("%EF%B8%8F", ""), "utf8");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    
    public int getPackageGid() {
        return packageGid;
    }

    public void setPackageGid(int packageGid) {
        this.packageGid = packageGid;
    }
    
    public int getPackageLevel() {
        return packageLevel;
    }

    public void setPackageLevel(int packageLevel) {
        this.packageLevel = packageLevel;
    }

    public void setLeftCount(int leftCount) {
        this.leftCount = leftCount;
    }
    
    public int getLeftCount() {
       return this.leftCount;
    }
    

    public boolean hasGot(long userId) {
        if(data == null || data.size() == 0)
            return false;
        for (int i = 0; i < data.size() / 5; i++) {
            if (data.get(i * 5) == userId) {
                return true;
            }
        }
        return false;
    }

    public int getTotalCount() {
        ItemLevelConf lvlConf = ItemConfManager.getInstance().getItemLevelConf(this.packageGid, this.packageLevel);
        return lvlConf.getEffectValue1();
    }



    public boolean hasLeft() {
       return leftCount > 0;
    }

    public boolean isExpire() {
        return this.getFinishTime() < Time.nowInt();
    }

    public long getChatId() {
        return chatId;
    }

    public void setChatId(long chatId) {
        this.chatId = chatId;
    }

    public boolean isInvalid() {
        return invalid;
    }

    public void setInvalid(boolean invalid) {
        this.invalid = invalid;
    }
    
    /**
     * 领取加速礼包红包的时候随机奖励
     * @return
     */
    public Reward randomReward() {

        ItemLevelConf lvlConf = ItemConfManager.getInstance().getItemLevelConf(this.packageGid, this.packageLevel);

        RandomElementFactory<Reward> randoms = new RandomElementFactory<Reward>();

        List<Integer> list = GameUtility.convertStringToList(lvlConf.getEffectValue2().replace(";", ","), Integer.class);
        for (int index = 0; index < list.size(); index += 4) {
            Reward reward = new Reward(list.get(index), ConfUtil.getDataLevel(list.get(index + 1)), list.get(index + 2));
            int probs = list.get(index + 3);
            randoms.add(reward, probs);
        }
        Reward reward = randoms.get();

        return reward;
    }

    public void addData(long userId, Reward reward,int time) {
        if(data == null){
            data = Lists.newArrayList();
        }
        data.add(userId);
        data.add((long)reward.getId());
        data.add((long)reward.getLevel());
        data.add((long)reward.getCount());
        data.add((long)time);
    }
}
