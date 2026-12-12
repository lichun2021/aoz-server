package com.camelgames.doomsdayserver.threekingdom.bean.gamedb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom.HuntTreasureExchangeDataMessage;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "tk_hurt_tr_user")
public class TkHuntTreasureUser extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_hunt_treasure_user";

    private long id;
    private long userId;
    private long actId;
    private List<Integer> itemDatas;//cellId, number,cellId, number...没翻开时默认配置次序,开始时为0(尚未翻开,客户端有道具的情况可以发送cellId,发送翻开格子命令)和number数(已经开始物品,显示)
    private List<Integer> exchangeDatas;//gid, num,gid, num...使用兑换道具id和兑换次数
    private int exchangeNum;//当前用户打开格子次数
    private int isOpen;//是不是开启了探宝
    private int keyNum;//玩家当前钥匙数
    private int buiedNum;//购买探宝次数,大于0表示不能再购买

    private int isSendAll;//1:已经完成;0:未完成

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.actId = rs.getLong("act_id");
        this.exchangeNum = rs.getInt("exchange_num");
        this.itemDatas = GameUtility.convertStringToList(rs.getString("item_datas"), Integer.class);
        this.exchangeDatas = GameUtility.convertStringToList(rs.getString("exchange_datas"), Integer.class);
        this.isOpen = rs.getInt("is_open");
        this.keyNum = rs.getInt("key_num");
        this.buiedNum = rs.getInt("buied_num");
        this.isSendAll = rs.getInt("is_send_all");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "act_id", "item_datas","exchange_datas", "exchange_num" , "is_open", "Key_num","buied_num", "is_send_all"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, actId,     GameUtility.convertListToString(itemDatas),GameUtility.convertListToString(exchangeDatas), exchangeNum, isOpen ,keyNum, buiedNum, isSendAll};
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
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public List<Integer> getItemDatas() {
        return itemDatas;
    }

    public void setItemDatas(List<Integer> itemDatas) {
        this.itemDatas = itemDatas;
    }

    public int getExchangeNum() {
        return exchangeNum;
    }

    public void setExchangeNum(int exchangeNum) {
        this.exchangeNum = exchangeNum;
    }

    public int getIsOpen() {
        return isOpen;
    }

    public void setIsOpen(int isOpen) {
        this.isOpen = isOpen;
    }

    public List<Integer> getExchangeDatas() {
        return exchangeDatas;
    }

    public void setExchangeDatas(List<Integer> exchangeDatas) {
        this.exchangeDatas = exchangeDatas;
    }

    public int getKeyNum() {
        return keyNum;
    }

    public int getBuiedNum() {
        return buiedNum;
    }

    public void setBuiedNum(int buiedNum) {
        this.buiedNum = buiedNum;
    }

    public int getIsSendAll() {
        return isSendAll;
    }

    public void setIsSendAll(int isSendAll) {
        this.isSendAll = isSendAll;
    }

    public void setKeyNum(int keyNum) {
        this.keyNum = keyNum;
    }

    public List<HuntTreasureExchangeDataMessage> getExchangeMessage(ThreeKingdomActivityConf conf){
        List<HuntTreasureExchangeDataMessage> msgList = Lists.newArrayList();

        int confIdx = 1;
        for(int i = 0;i<this.getExchangeDatas().size();i+=2){
            HuntTreasureExchangeDataMessage huntTreasureExchangeDataMessage = new HuntTreasureExchangeDataMessage();
            ThreeKingdomActivityConf.HuntTreasureExchangeItemConf huntTreasureExchangeItemConf = conf.getHuntTreasureExchangeConfMap().get(confIdx);
            huntTreasureExchangeDataMessage.number = huntTreasureExchangeItemConf.getNumber();
            huntTreasureExchangeDataMessage.exchangeGet = huntTreasureExchangeItemConf.getExchangeGet();
            huntTreasureExchangeDataMessage.exchangeItemId = huntTreasureExchangeItemConf.getExchangeItemId();
            huntTreasureExchangeDataMessage.exchangeNumber = huntTreasureExchangeItemConf.getExchangeNumber();
            huntTreasureExchangeDataMessage.exchangeLimit = huntTreasureExchangeItemConf.getExchangeLimit();
            huntTreasureExchangeDataMessage.userNum = this.getExchangeDatas().get(i+1);
            msgList.add(huntTreasureExchangeDataMessage);
            confIdx++;

        }
        return msgList;
    }
}
