package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.view.ViewSuccessRecordFlameRefund;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * 支付成功的记录，这个对象不需要使用cache
 * 
 * @author zhang hua
 * 
 */
@CacheAnnotation(prefix = "pay_r")
public class PaymentRecord extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 6405652364220615515L;
    
    public static final String EntryTableName = "payment_record";
    long id;

    private long userId;
    String paymentChannel; // 充值渠道
    String sourceOrderId; // 充值渠道生成的orderid
    String gameOrderId; // 自己游戏生成的orderid, 苹果appstore/google checkout没有这一项
    String source; //
    int gid;
    float currencyAmmount;
    int mojo;
    int freeMojo;
    long orderCreateTime;
    long createTime;
    long packageActivityId;
    int serverId;
    List<Reward> packageRewards;
    boolean redeemOrder = false;
    transient Object[] oldColumnValue;
    int itemMojo;
    int type;
    private int cityLevel;
    private int userLevel;
    private String groupId;
    private String actName = "";
    private String ip;
    private String deviceId;
    private int luckyCoins;
    private int freeLuckyCoins;
    private int aozCoins;
    private int freeAOZCoins;
    private int gmAOZCoins;
    private String displayCurrency = "";
    private String localCurrencyType = "";
    private float localCurrencyAmount;
    /**
     * 买代币支付项, currency_ammount=usd, currency_ammount_new=usd, aoz_coins>0,
     * free_aoz_coins>=0
     *
     * 代币买支付项, currency_ammount=0, currency_ammount_new=usd, aoz_coins<0,
     * free_aoz_coins<=0
     *
     * 福利代币买支付项, currency_ammount=0, currency_ammount_new=usd, aoz_coins<0,
     * free_aoz_coins<=0, 中心库free_mojo=-3, payment_order.status=-3
     */
    private float currencyAmmountNew;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        gid = rs.getInt("gid");
        userId = rs.getLong("user_id");
        paymentChannel = rs.getString("payment_channel");
        source = rs.getString("source");
        sourceOrderId = rs.getString("source_order_id");
        gameOrderId = rs.getString("game_order_id");
        currencyAmmount = rs.getFloat("currency_ammount");
        mojo = rs.getInt("mojo");
        freeMojo = rs.getInt("free_mojo");
        createTime = rs.getLong("create_time");
        orderCreateTime = rs.getLong("order_create_time");
        packageActivityId = rs.getLong("package_activity");
        packageRewards = RewardUtil.from(rs.getString("package_rewards"));
        serverId = rs.getInt("server_id");
        redeemOrder = rs.getBoolean("redeem");
        itemMojo = rs.getInt("item_mojo");
        type = rs.getInt("type");
        this.cityLevel = rs.getInt("city_level");
        this.userLevel = rs.getInt("user_level");
        this.groupId = rs.getString("group_id");
        this.actName = rs.getString("act_name");
        this.ip = rs.getString("ip");
        this.deviceId = rs.getString("device_id");
        this.luckyCoins = rs.getInt("lucky_coins");
        this.freeLuckyCoins = rs.getInt("free_lucky_coins");
        this.aozCoins = rs.getInt("flame");
        this.freeAOZCoins = rs.getInt("free_flame");
        this.gmAOZCoins = rs.getInt("gm_flame");
        this.displayCurrency = rs.getString("display_currency");
        this.currencyAmmountNew = rs.getFloat("currency_ammount_new");
        localCurrencyType = rs.getString("local_currency_type");
        localCurrencyAmount = rs.getFloat("local_currency_amount");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "payment_channel", "source_order_id", "game_order_id", "currency_ammount", "mojo", "free_mojo", "create_time", "package_activity",
                "order_create_time", "package_rewards", "source", "server_id", "redeem", "item_mojo", "type", "city_level", "user_level", "group_id",
                "act_name", "ip", "device_id", "lucky_coins", "free_lucky_coins", "flame", "free_flame", "gm_flame", "display_currency", "currency_ammount_new",
                "local_currency_type", "local_currency_amount"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid, paymentChannel, sourceOrderId, gameOrderId, currencyAmmount, mojo, freeMojo, createTime, packageActivityId, orderCreateTime, RewardUtil.to(
                        packageRewards),
                source, serverId, redeemOrder, itemMojo, type, this.cityLevel, this.userLevel, this.groupId, this.actName, this.ip, this.deviceId, luckyCoins, freeLuckyCoins, aozCoins, 
                freeAOZCoins, gmAOZCoins, displayCurrency, currencyAmmountNew, localCurrencyType, localCurrencyAmount };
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
        return new String[] { "id" };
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public void setPaymentChannel(String paymentChannel) {
        this.paymentChannel = paymentChannel;
    }

    public String getSourceOrderId() {
        return sourceOrderId;
    }

    public void setSourceOrderId(String sourceOrderId) {
        this.sourceOrderId = sourceOrderId;
    }

    public String getGameOrderId() {
        return gameOrderId;
    }

    public void setGameOrderId(String gameOrderId) {
        this.gameOrderId = gameOrderId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public float getCurrencyAmmount() {
        return currencyAmmount;
    }

    public int getMojo() {
        return mojo;
    }

    public void setMojo(int mojo) {
        this.mojo = mojo;
    }

    public int getFreeMojo() {
        return freeMojo;
    }

    public void setFreeMojo(int freeMojo) {
        this.freeMojo = freeMojo;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getPackageActivityId() {
        return packageActivityId;
    }

    public void setPackageActivityId(long packageActivityId) {
        this.packageActivityId = packageActivityId;
    }

    public long getOrderCreateTime() {
        return orderCreateTime;
    }

    public List<Reward> getPackageRewards() {
        return packageRewards;
    }

    public void setPackageRewards(List<Reward> packageRewards) {
        this.packageRewards = packageRewards;
    }

    public void setOrderCreateTime(long orderCreateTime) {
        this.orderCreateTime = orderCreateTime;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public boolean isRedeemOrder() {
        return redeemOrder;
    }

    public void setRedeemOrder(boolean redeemOrder) {
        this.redeemOrder = redeemOrder;
    }

    public int getItemMojo() {
        return itemMojo;
    }

    public void setItemMojo(int itemMojo) {
        this.itemMojo = itemMojo;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

    public int getUserLevel() {
        return userLevel;
    }

    public void setUserLevel(int userLevel) {
        this.userLevel = userLevel;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getActName() {
        return actName;
    }

    public void setActName(String actName) {
        this.actName = actName;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public int getLuckyCoins() {
        return luckyCoins;
    }
    
    public void setLuckyCoins(int c) {
        this.luckyCoins = c;
    }
    
    public int getFreeLuckyCoins() {
        return freeLuckyCoins;
    }
    
    public void setFreeLuckyCoins(int c) {
        this.freeLuckyCoins = c;
    }

    public int getAozCoins() {
        return aozCoins;
    }

    public void setAozCoins(int aozCoins) {
        this.aozCoins = aozCoins;
    }
    
    public int getFreeAOZCoin() {
        return freeAOZCoins;
    }

    public void setFreeAOZCoin(int freeAOZCoins) {
        this.freeAOZCoins = freeAOZCoins;
    }

    public int getGmAOZCoin() {
        return gmAOZCoins;
    }

    public void setGmAOZCoin(int gmAOZCoins) {
        this.gmAOZCoins = gmAOZCoins;
    }

    public String getDisplayCurrency() {
        return displayCurrency;
    }

    public void setDisplayCurrency(String displayCurrency) {
        this.displayCurrency = displayCurrency;
    }

    public float getCurrencyAmmountNew() {
        return currencyAmmountNew;
    }

    public void setCurrencyAmmount(float currencyAmmount) {
        this.currencyAmmount = currencyAmmount;
    }

    public void setCurrencyAmmountNew(float currencyAmmountNew) {
        this.currencyAmmountNew = currencyAmmountNew;
    }

    public String getLocalCurrencyType() {
        return localCurrencyType;
    }

    public void setLocalCurrencyType(String localCurrencyType) {
        this.localCurrencyType = localCurrencyType;
    }

    public float getLocalCurrencyAmount() {
        return localCurrencyAmount;
    }

    public void setLocalCurrencyAmount(float localCurrencyAmount) {
        this.localCurrencyAmount = localCurrencyAmount;
    }

    public ViewSuccessRecordFlameRefund toViewSuccessRecordFlameRefund(UserInfo user, long refundTime, Integer realCost) {
        ViewSuccessRecordFlameRefund view = new ViewSuccessRecordFlameRefund();
        view.userId = user.getId();
        view.serverId = user.getFromServerId();
        view.gameOrderId = this.gameOrderId;
        view.sourceOrderId = this.sourceOrderId;
        view.orderCreateTime = this.createTime;
        view.orderRefundTime = refundTime;
        if (realCost != null) {
            view.flame = Math.abs(realCost);
        } else {
            view.flame = Math.abs(this.aozCoins + this.freeAOZCoins + this.gmAOZCoins);
        }
        view.amountNew = this.currencyAmmountNew;
        return view;
    }

    public static class PaymentRecordOptimize {

        private int gid;
        private float currencyAmmount;
        private long packageActivityId;
        private long createTime;
        private int type;
        private float currencyAmmountNew;
        private String groupId = "";

        public int getGid() {
            return gid;
        }

        public float getCurrencyAmmount() {
            return currencyAmmount;
        }

        public long getPackageActivityId() {
            return packageActivityId;
        }

        public long getCreateTime() {
            return createTime;
        }

        public int getType() {
            return type;
        }

        public float getCurrencyAmmountNew() {
            return currencyAmmountNew;
        }

        public String getGroupId() {
            return groupId;
        }

        public static PaymentRecordOptimize of(Map row) {
            PaymentRecordOptimize l = new PaymentRecordOptimize();
            l.gid = ((Number) row.get("gid")).intValue();
            l.currencyAmmount = 0;
            if (row.get("currency_ammount") != null) {
                l.currencyAmmount = ((Number) row.get("currency_ammount")).floatValue();
            }
            l.packageActivityId = ((Number) row.get("package_activity")).longValue();
            l.createTime = ((Number) row.get("create_time")).longValue();
            l.type = ((Number) row.get("type")).intValue();
            l.currencyAmmountNew = 0;
            if (row.get("currency_ammount_new") != null) {
                l.currencyAmmountNew = ((Number) row.get("currency_ammount_new")).floatValue();
            }
            Object groupId = row.getOrDefault("group_id", "");
            l.groupId = groupId == null ? "" : groupId.toString();
            return l;
        }

    }

}