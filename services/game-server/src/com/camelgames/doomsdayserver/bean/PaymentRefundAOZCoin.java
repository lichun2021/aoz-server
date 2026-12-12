package com.camelgames.doomsdayserver.bean;

import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "payment_refund_aoz_coin_", merge = true, transfer = true)
public class PaymentRefundAOZCoin extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "payment_refund_flame";

    private static TypeReference<List<PaymentRefundOrder>> ORDER_TYPE = new TypeReference<List<PaymentRefundOrder>>() {
    };
    private static TypeReference<List<PaymentRefundDetail>> DETAIL_TYPE = new TypeReference<List<PaymentRefundDetail>>() {
    };

    private long id;
    private long userId;
    private String sourceOrderId; // 充值渠道生成的orderid
    private long refundTime;
    private String paymentChannel = ""; // 充值渠道
    private long createTime = Time.nowLong();
    private List<PaymentRefundOrder> orderInfo = Lists.newArrayList();
    private List<PaymentRefundDetail> detailInfo = Lists.newArrayList();

    private long extraGoogle;
    private long extraMojo;
    private long extraFreeMojo;
    private long extraFood;
    private long extraOil;
    private long extraIron;
    private long extraRareearth;
    private int refundAOZCoin;
    private int refundFreeAOZCoin;
    private int refundGmAOZCoin;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.sourceOrderId = rs.getString("source_order_id");
        this.refundTime = rs.getLong("refund_time");
        this.paymentChannel = rs.getString("payment_channel");
        this.createTime = rs.getLong("create_time");
        this.orderInfo = JSON.parseObject(rs.getString("order_info"), ORDER_TYPE);
        this.detailInfo = JSON.parseObject(rs.getString("detail_info"), DETAIL_TYPE);
        this.extraGoogle = rs.getLong("extra_google");
        this.extraMojo = rs.getLong("extra_mojo");
        this.extraFreeMojo = rs.getLong("extra_free_mojo");
        this.extraFood = rs.getLong("extra_food");
        this.extraOil = rs.getLong("extra_oil");
        this.extraIron = rs.getLong("extra_iron");
        this.extraRareearth = rs.getLong("extra_rareearth");
        this.refundAOZCoin = rs.getInt("refund_flame");
        this.refundFreeAOZCoin = rs.getInt("refund_free_flame");
        this.refundGmAOZCoin = rs.getInt("refund_gm_flame");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        List<String> ret = Lists.newArrayList();
        ret.add("id");
        ret.add("user_id");
        ret.add("source_order_id");
        ret.add("refund_time");
        ret.add("payment_channel");
        ret.add("create_time");
        ret.add("order_info");
        ret.add("detail_info");
        ret.add("extra_google");
        ret.add("extra_mojo");
        ret.add("extra_free_mojo");
        ret.add("extra_food");
        ret.add("extra_oil");
        ret.add("extra_iron");
        ret.add("extra_rareearth");
        ret.add("refund_flame");
        ret.add("refund_free_flame");
        ret.add("refund_gm_flame");
        return ret.toArray(new String[0]);
    }

    @Override
    public Object[] getEntryColunmValues() {
        List<Object> ret = Lists.newArrayList();
        ret.add(this.id);
        ret.add(this.userId);
        ret.add(this.sourceOrderId);
        ret.add(this.refundTime);
        ret.add(this.paymentChannel);
        ret.add(this.createTime);
        ret.add(JSON.toJSONString(this.orderInfo));
        ret.add(JSON.toJSONString(this.detailInfo));
        ret.add(this.extraGoogle);
        ret.add(this.extraMojo);
        ret.add(this.extraFreeMojo);
        ret.add(this.extraFood);
        ret.add(this.extraOil);
        ret.add(this.extraIron);
        ret.add(this.extraRareearth);
        ret.add(this.refundAOZCoin);
        ret.add(this.refundFreeAOZCoin);
        ret.add(this.refundGmAOZCoin);
        return ret.toArray(new Object[0]);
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
        return id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public String getSourceOrderId() {
        return sourceOrderId;
    }

    public void setSourceOrderId(String sourceOrderId) {
        this.sourceOrderId = sourceOrderId;
    }

    public long getRefundTime() {
        return refundTime;
    }

    public void setRefundTime(long refundTime) {
        this.refundTime = refundTime;
    }

    public boolean isSameOrder(String sourceOrderId) {
        return this.sourceOrderId.equalsIgnoreCase(sourceOrderId);
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public long getCreateTime() {
        return createTime;
    }

    public List<PaymentRefundOrder> getOrderInfo() {
        return orderInfo;
    }

    public List<PaymentRefundDetail> getDetailInfo() {
        return detailInfo;
    }

    public void setPaymentChannel(String paymentChannel) {
        this.paymentChannel = paymentChannel;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public void setOrderInfo(List<PaymentRefundOrder> orderInfo) {
        this.orderInfo = orderInfo;
    }

    public void setDetailInfo(List<PaymentRefundDetail> detailInfo) {
        this.detailInfo = detailInfo;
    }

    public long getExtraGoogle() {
        return extraGoogle;
    }

    public long getExtraMojo() {
        return extraMojo;
    }

    public long getExtraFreeMojo() {
        return extraFreeMojo;
    }

    public long getExtraFood() {
        return extraFood;
    }

    public long getExtraIron() {
        return extraIron;
    }

    public void setExtraGoogle(long extraGoogle) {
        this.extraGoogle = extraGoogle;
    }

    public void setExtraMojo(long extraMojo) {
        this.extraMojo = extraMojo;
    }

    public void setExtraFreeMojo(long extraFreeMojo) {
        this.extraFreeMojo = extraFreeMojo;
    }

    public void setExtraFood(long extraFood) {
        this.extraFood = extraFood;
    }

    public void setExtraIron(long extraIron) {
        this.extraIron = extraIron;
    }

    public long getExtraOil() {
        return extraOil;
    }

    public void setExtraOil(long extraOil) {
        this.extraOil = extraOil;
    }

    public long getExtraRareearth() {
        return extraRareearth;
    }

    public void setExtraRareearth(long extraRareearth) {
        this.extraRareearth = extraRareearth;
    }

    public int getRefundAOZCoin() {
        return refundAOZCoin;
    }

    public void setRefundAOZCoin(int refundAOZCoin) {
        this.refundAOZCoin = refundAOZCoin;
    }

    public int getRefundFreeAOZCoin() {
        return refundFreeAOZCoin;
    }

    public void setRefundFreeAOZCoin(int refundFreeAOZCoin) {
        this.refundFreeAOZCoin = refundFreeAOZCoin;
    }

    public int getRefundGmAOZCoin() {
        return refundGmAOZCoin;
    }

    public void setRefundGmAOZCoin(int refundGmAOZCoin) {
        this.refundGmAOZCoin = refundGmAOZCoin;
    }

    public void setExtra(GlobalType gt, long subVal) {
        if (gt == GlobalType.mojo) {
            this.extraMojo = subVal;
        } else if (gt == GlobalType.freeMojo) {
            this.extraFreeMojo = subVal;
        } else if (gt == GlobalType.food) {
            this.extraFood = subVal;
        } else if (gt == GlobalType.oil) {
            this.extraOil = subVal;
        } else if (gt == GlobalType.rareEarth) {
            this.extraRareearth = subVal;
        } else if (gt == GlobalType.iron) {
            this.extraIron = subVal;
        }
    }

    public static class PaymentRefundOrder implements Serializable {

        private static final long serialVersionUID = 1L;

        @JSONField(name = "g")
        private String gameOrderId;

        @JSONField(name = "s")
        private String sourceOrderId;

        public String getGameOrderId() {
            return gameOrderId;
        }

        public void setGameOrderId(String gameOrderId) {
            this.gameOrderId = gameOrderId;
        }

        public String getSourceOrderId() {
            return sourceOrderId;
        }

        public void setSourceOrderId(String sourceOrderId) {
            this.sourceOrderId = sourceOrderId;
        }

    }

    public static class PaymentRefundDetail implements Serializable {

        private static final long serialVersionUID = 1L;

        @JSONField(name = "g")
        private int gid;
        @JSONField(name = "l")
        private int lvl;
        @JSONField(name = "o_c")
        private long oldCnt; // 扣除之前的数量
        @JSONField(name = "n_c")
        private long newCnt; // 扣除之后的数量
        @JSONField(name = "n_s_c")
        private long needSubCnt; // 需要扣除的数量
        @JSONField(name = "r_s_c")
        private long realSubCnt; // 实际扣除的数量

        public int getGid() {
            return gid;
        }

        public int getLvl() {
            return lvl;
        }

        public long getOldCnt() {
            return oldCnt;
        }

        public long getNewCnt() {
            return newCnt;
        }

        public long getNeedSubCnt() {
            return needSubCnt;
        }

        public long getRealSubCnt() {
            return realSubCnt;
        }

        public void setGid(int gid) {
            this.gid = gid;
        }

        public void setLvl(int lvl) {
            this.lvl = lvl;
        }

        public void setOldCnt(long oldCnt) {
            this.oldCnt = oldCnt;
        }

        public void setNewCnt(long newCnt) {
            this.newCnt = newCnt;
        }

        public void setNeedSubCnt(long needSubCnt) {
            this.needSubCnt = needSubCnt;
        }

        public void setRealSubCnt(long realSubCnt) {
            this.realSubCnt = realSubCnt;
        }

    }

    public PaymentRefundDetail getDetail(int gid, int lvl) {
        Optional<PaymentRefundDetail> o = this.detailInfo.stream().filter(l -> l.getGid() == gid && l.getLvl() == lvl).findAny();
        return o.isPresent() ? o.get() : null;
    }

}
