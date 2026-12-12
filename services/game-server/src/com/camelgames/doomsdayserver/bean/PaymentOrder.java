package com.camelgames.doomsdayserver.bean;

import com.camelgames.AOZCoinBuyType;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.PaymentConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 * 
 * @author zhang hua 非苹果/google checkout 渠道设计的表 主要是用来生成orderId订单号
 *         方便运营来查询玩家投诉的充值未到账情况
 */
@CacheAnnotation(prefix = "p_order")
public class PaymentOrder extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 2985260406700963428L;
    private long id;
    private long userId;
    // 价格的gid标识
    private int gid;
    private String orderId;
    private String paymentChannel;
    /**
     * 0: 创建时候初始化状态
     * 
     * 2： 支付成功状态
     * 
     * 3： 支付成功，并且是沙盒状态
     * 
     * 4： 同一个礼包，被多次购买状态（正常情况下只能购买一次)
     * 
     * 1:
     * 这个状态是属于0和2之间的中间状态，需要结合具体的情况来看，一般，如果这边订单在payment库的success_record里面存在的话，那么可以认为这笔订单是有效的
     * 后面我会想想怎么处理这个问题
     * 
     */
    private int status;
    private long createTime;
    private PaymentType paymentType;
    private String sourceOrderId;
    private String source;
    private float ammount;
    private String displayCurrency = "";
    private String localCurrencyType = "";
    private float localCurrencyAmount;
    transient Object[] oldColumnValue;
    private boolean redeemOrder = false;
    private String actName = "";
    private String gameUUID;
    // 本次订单里黑五连线的页面id, 避免本页购买的礼包记录到下一页
    private int connectLinePage;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        gid = rs.getInt("gid");
        orderId = rs.getString("order_id");
        paymentChannel = rs.getString("payment_channel");
        status = rs.getInt("status");
        createTime = rs.getLong("create_time");
        paymentType = IdEnum.get(PaymentType.class, rs.getInt("payment_type"));
        sourceOrderId = rs.getString("source_order_id");
        source = rs.getString("source");
        ammount = rs.getFloat("ammount");
        redeemOrder = rs.getBoolean("redeem");
        this.actName = rs.getString("act_name");
        this.displayCurrency = rs.getString("display_currency");
        this.localCurrencyType = rs.getString("local_currency_type");
        this.localCurrencyAmount = rs.getFloat("local_currency_amount");
        this.gameUUID = rs.getString("game_uuid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "order_id", "payment_channel", "status", "create_time", "payment_type", "source_order_id", "source",
                "ammount", "redeem", "act_name", "display_currency", "local_currency_type", "local_currency_amount", "game_uuid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.gid, this.orderId, this.paymentChannel, this.status, this.createTime, this.paymentType.id(),
                sourceOrderId, source, ammount, redeemOrder, this.actName, this.displayCurrency, localCurrencyType, localCurrencyAmount, gameUUID };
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
        return new String[] { "id" };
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
        return new long[] { this.id };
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
        return "payment_order";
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

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public String getConfKey() {
        return PaymentConf.getConfKey(gid, paymentChannel);
    }

    public void setPaymentChannel(String channel) {
        this.paymentChannel = channel;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(PaymentType paymentType) {
        this.paymentType = paymentType;
    }

    public String getSourceOrderId() {
        return sourceOrderId;
    }

    public void setSourceOrderId(String sourceOrderId) {
        this.sourceOrderId = sourceOrderId;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public float getAmmount() {
        return ammount;
    }

    public void setAmmount(float ammount) {
        this.ammount = ammount;
    }

    public boolean isRedeemOrder() {
        return redeemOrder;
    }

    public void setRedeemOrder(boolean redeemOrder) {
        this.redeemOrder = redeemOrder;
    }

    public String getActName() {
        return actName;
    }

    public void setActName(String actName) {
        this.actName = actName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    private Map<GlobalType, Integer> oldAOZCoinMap = Maps.newHashMap();
    private AOZCoinBuyType coinBuy;
    
    public Map<GlobalType, Integer> getOldAOZCoinMap() {
        return oldAOZCoinMap;
    }

    public void setOldAOZCoinMap(Map<GlobalType, Integer> oldAOZCoinMap) {
        this.oldAOZCoinMap = oldAOZCoinMap;
    }

    public AOZCoinBuyType getCoinBuy() {
        return coinBuy;
    }

    public void setCoinBuy(AOZCoinBuyType coinBuy) {
        this.coinBuy = coinBuy;
    }

    public Double recordAmount;

    public Double getRecordAmount() {
        return recordAmount;
    }

    public void setRecordAmount(Double recordAmount) {
        this.recordAmount = recordAmount;
    }

    public String getDisplayCurrency() {
        return displayCurrency;
    }

    public void setDisplayCurrency(String displayCurrency) {
        this.displayCurrency = displayCurrency;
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

    public String getGameUUID() {
        return gameUUID;
    }

    public void setGameUUID(String gameUUID) {
        this.gameUUID = gameUUID;
    }

    public int getConnectLinePage() {
        return connectLinePage;
    }

    public void setConnectLinePage(int connectLinePage) {
        this.connectLinePage = connectLinePage;
    }
}
