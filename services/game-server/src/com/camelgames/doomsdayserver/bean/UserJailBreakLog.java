package com.camelgames.doomsdayserver.bean;

import com.camelgames.messages.view.ViewUserJailBreakLog;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "user_jail_break_log_")
public class UserJailBreakLog extends EntryObject implements SqlObject {
    public static final String EntryTableName = "user_jail_break_log";

    private static final long serialVersionUID = 2985260406700963428L;
    private long id;
    private long userId;
    private int gid;
    private long createTime;
    private String sourceOrderId = "";
    private String gameOrderId = "";
    private String receipt = "";
    private String productId = "";
    private int serverId;
    private String uuidStr = "";
    private boolean syncState = false;

    private String original_purchase_date = "";
    private String quantity = "";
    private String original_purchase_date_pst = "";
    private String product_id = "";
    private String purchase_date_ms = "";
    private String purchase_date = "";
    private String original_transaction_id = "";
    private String in_app_ownership_type = "";
    private String unique_identifier = "";
    private String original_purchase_date_ms = "";
    private String transaction_id = "";
    private String unique_vendor_identifier = "";
    private String version_external_identifier = "";
    private String item_id = "";
    private String app_item_id = "";
    private String purchase_date_pst = "";
    private String bvrs = "";
    private String is_trial_period = "";
    private String bid = "";
    private String is_in_intro_offer_period = "";
    private String deviceId;
    private String uuid;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        gid = rs.getInt("gid");
        createTime = rs.getLong("create_time");
        sourceOrderId = rs.getString("source_order_id");
        gameOrderId = rs.getString("game_order_id");
        receipt = rs.getString("receipt");
        productId = rs.getString("product_id");
        serverId = rs.getInt("server_id");
        uuidStr = rs.getString("uuid_str");
        syncState = rs.getBoolean("sync_state");

        original_purchase_date = rs.getString("original_purchase_date");
        quantity = rs.getString("quantity");
        original_purchase_date_pst = rs.getString("original_purchase_date_pst");
        purchase_date_ms = rs.getString("purchase_date_ms");
        purchase_date = rs.getString("purchase_date");
        original_transaction_id = rs.getString("original_transaction_id");
        in_app_ownership_type = rs.getString("in_app_ownership_type");
        unique_identifier = rs.getString("unique_identifier");
        original_purchase_date_ms = rs.getString("original_purchase_date_ms");
        transaction_id = rs.getString("transaction_id");
        unique_vendor_identifier = rs.getString("unique_vendor_identifier");
        version_external_identifier = rs.getString("version_external_identifier");
        item_id = rs.getString("item_id");
        app_item_id = rs.getString("app_item_id");
        purchase_date_pst = rs.getString("purchase_date_pst");
        bvrs = rs.getString("bvrs");
        is_trial_period = rs.getString("is_trial_period");
        bid = rs.getString("bid");
        is_in_intro_offer_period = rs.getString("is_in_intro_offer_period");
        deviceId = rs.getString("device_id");
        uuid = rs.getString("uuid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "create_time", "source_order_id", "game_order_id", "receipt", "product_id", "server_id", "uuid_str", "sync_state", "original_purchase_date",
                "quantity", "original_purchase_date_pst", "purchase_date_ms", "purchase_date", "original_transaction_id", "in_app_ownership_type", "unique_identifier", "original_purchase_date_ms",
                "transaction_id", "unique_vendor_identifier", "version_external_identifier", "item_id", "app_item_id", "purchase_date_pst", "bvrs", "is_trial_period", "bid",
                "is_in_intro_offer_period", "device_id", "uuid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid, createTime, sourceOrderId, gameOrderId, receipt, productId, serverId, uuidStr, syncState, original_purchase_date, quantity, original_purchase_date_pst,
                purchase_date_ms, purchase_date, original_transaction_id, in_app_ownership_type, unique_identifier, original_purchase_date_ms, transaction_id, unique_vendor_identifier,
                version_external_identifier, item_id, app_item_id, purchase_date_pst, bvrs, is_trial_period, bid, is_in_intro_offer_period, this.deviceId, uuid };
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
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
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

    public String getReceipt() {
        return receipt;
    }

    public void setReceipt(String receipt) {
        this.receipt = receipt;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public String getUuidStr() {
        return uuidStr;
    }

    public void setUuidStr(String uuidStr) {
        this.uuidStr = uuidStr;
    }

    public boolean isSyncState() {
        return syncState;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setSyncState(boolean syncState) {
        this.syncState = syncState;
    }

    public String getOriginal_purchase_date() {
        return original_purchase_date;
    }

    public void setOriginal_purchase_date(String original_purchase_date) {
        this.original_purchase_date = original_purchase_date;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getOriginal_purchase_date_pst() {
        return original_purchase_date_pst;
    }

    public void setOriginal_purchase_date_pst(String original_purchase_date_pst) {
        this.original_purchase_date_pst = original_purchase_date_pst;
    }

    public String getProduct_id() {
        return product_id;
    }

    public void setProduct_id(String product_id) {
        this.product_id = product_id;
    }

    public String getPurchase_date_ms() {
        return purchase_date_ms;
    }

    public void setPurchase_date_ms(String purchase_date_ms) {
        this.purchase_date_ms = purchase_date_ms;
    }

    public String getPurchase_date() {
        return purchase_date;
    }

    public void setPurchase_date(String purchase_date) {
        this.purchase_date = purchase_date;
    }

    public String getOriginal_transaction_id() {
        return original_transaction_id;
    }

    public void setOriginal_transaction_id(String original_transaction_id) {
        this.original_transaction_id = original_transaction_id;
    }

    public String getIn_app_ownership_type() {
        return in_app_ownership_type;
    }

    public void setIn_app_ownership_type(String in_app_ownership_type) {
        this.in_app_ownership_type = in_app_ownership_type;
    }

    public String getUnique_identifier() {
        return unique_identifier;
    }

    public void setUnique_identifier(String unique_identifier) {
        this.unique_identifier = unique_identifier;
    }

    public String getOriginal_purchase_date_ms() {
        return original_purchase_date_ms;
    }

    public void setOriginal_purchase_date_ms(String original_purchase_date_ms) {
        this.original_purchase_date_ms = original_purchase_date_ms;
    }

    public String getTransaction_id() {
        return transaction_id;
    }

    public void setTransaction_id(String transaction_id) {
        this.transaction_id = transaction_id;
    }

    public String getUnique_vendor_identifier() {
        return unique_vendor_identifier;
    }

    public void setUnique_vendor_identifier(String unique_vendor_identifier) {
        this.unique_vendor_identifier = unique_vendor_identifier;
    }

    public String getVersion_external_identifier() {
        return version_external_identifier;
    }

    public void setVersion_external_identifier(String version_external_identifier) {
        this.version_external_identifier = version_external_identifier;
    }

    public String getItem_id() {
        return item_id;
    }

    public void setItem_id(String item_id) {
        this.item_id = item_id;
    }

    public String getApp_item_id() {
        return app_item_id;
    }

    public void setApp_item_id(String app_item_id) {
        this.app_item_id = app_item_id;
    }

    public String getPurchase_date_pst() {
        return purchase_date_pst;
    }

    public void setPurchase_date_pst(String purchase_date_pst) {
        this.purchase_date_pst = purchase_date_pst;
    }

    public String getBvrs() {
        return bvrs;
    }

    public void setBvrs(String bvrs) {
        this.bvrs = bvrs;
    }

    public String getIs_trial_period() {
        return is_trial_period;
    }

    public void setIs_trial_period(String is_trial_period) {
        this.is_trial_period = is_trial_period;
    }

    public String getBid() {
        return bid;
    }

    public void setBid(String bid) {
        this.bid = bid;
    }

    public String getIs_in_intro_offer_period() {
        return is_in_intro_offer_period;
    }

    public void setIs_in_intro_offer_period(String is_in_intro_offer_period) {
        this.is_in_intro_offer_period = is_in_intro_offer_period;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public ViewUserJailBreakLog toView() {
        ViewUserJailBreakLog view = new ViewUserJailBreakLog();
        view.userId = this.userId;
        view.gid = this.gid;
        view.createTime = this.createTime;
        view.sourceOrderId = this.sourceOrderId;
        view.gameOrderId = this.gameOrderId;
        view.receipt = this.receipt;
        view.productId = this.productId;
        view.serverId = this.serverId;
        view.uuidStr = this.uuidStr;
        view.original_purchase_date = this.original_purchase_date;
        view.quantity = this.quantity;
        view.original_purchase_date_pst = this.original_purchase_date_pst;
        view.product_id = this.product_id;
        view.purchase_date_ms = this.purchase_date_ms;
        view.purchase_date = this.purchase_date;
        view.original_transaction_id = this.original_transaction_id;
        view.in_app_ownership_type = this.in_app_ownership_type;
        view.unique_identifier = this.unique_identifier;
        view.original_purchase_date_ms = this.original_purchase_date_ms;
        view.transaction_id = this.transaction_id;
        view.unique_vendor_identifier = this.unique_vendor_identifier;
        view.version_external_identifier = this.version_external_identifier;
        view.item_id = this.item_id;
        view.app_item_id = this.app_item_id;
        view.purchase_date_pst = this.purchase_date_pst;
        view.bvrs = this.bvrs;
        view.is_trial_period = this.is_trial_period;
        view.bid = this.bid;
        view.is_in_intro_offer_period = this.is_in_intro_offer_period;
        view.deviceId = this.deviceId;
        view.uuid = this.uuid;
        return view;
    }
}
