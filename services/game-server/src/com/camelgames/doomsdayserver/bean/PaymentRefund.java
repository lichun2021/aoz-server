package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "payment_refund_")
public class PaymentRefund extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "payment_refund";

    private long id;
    private long userId;
    private String sourceOrderId; // 充值渠道生成的orderid
    private long refundTime;
    private int gid;
    private int lvl;
    private long oldCnt; // 扣除之前的数量
    private long newCnt; // 扣除之后的数量
    private long needSubCnt; // 需要扣除的数量
    private long realSubCnt; // 实际扣除的数量
    private long createTime = Time.nowLong();
    private float currencyAmmount;
    private long extraMojo;
    private long extraFreeMojo;
    private long extraFood;
    private long extraOil;
	private long extraIron;
    private long extraRareEarth;
    private String paymentChannel = ""; // 充值渠道

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.sourceOrderId = rs.getString("source_order_id");
        this.refundTime = rs.getLong("refund_time");
        this.gid = rs.getInt("gid");
        this.lvl = rs.getInt("lvl");
        this.oldCnt = rs.getLong("old_cnt");
        this.newCnt = rs.getLong("new_cnt");
        this.needSubCnt = rs.getLong("need_sub_cnt");
        this.realSubCnt = rs.getLong("real_sub_cnt");
        this.createTime = rs.getLong("create_time");
        this.currencyAmmount = rs.getFloat("currency_ammount");
        this.extraMojo = rs.getLong("extra_mojo");
        this.extraFreeMojo = rs.getLong("extra_free_mojo");
        this.extraFood = rs.getLong("extra_food");
        this.extraOil = rs.getLong("extra_oil");
        this.extraIron = rs.getLong("extra_iron");
        this.extraRareEarth = rs.getLong("extra_rareearth");
        this.paymentChannel = rs.getString("payment_channel");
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
        ret.add("gid");
        ret.add("lvl");
        ret.add("old_cnt");
        ret.add("new_cnt");
        ret.add("need_sub_cnt");
        ret.add("real_sub_cnt");
        ret.add("create_time");
        ret.add("currency_ammount");
        ret.add("extra_mojo");
        ret.add("extra_free_mojo");
        ret.add("extra_food");
        ret.add("extra_oil");
        ret.add("extra_iron");
        ret.add("extra_rareearth");
        ret.add("payment_channel");
        return ret.toArray(new String[0]);
    }

    @Override
    public Object[] getEntryColunmValues() {
        List<Object> ret = Lists.newArrayList();
        ret.add(this.id);
        ret.add(this.userId);
        ret.add(this.sourceOrderId);
        ret.add(this.refundTime);
        ret.add(this.gid);
        ret.add(this.lvl);
        ret.add(this.oldCnt);
        ret.add(this.newCnt);
        ret.add(this.needSubCnt);
        ret.add(this.realSubCnt);
        ret.add(this.createTime);
        ret.add(this.currencyAmmount);
        ret.add(this.extraMojo);
        ret.add(this.extraFreeMojo);
        ret.add(this.extraFood);
        ret.add(this.extraOil);
        ret.add(this.extraIron);
        ret.add(this.extraRareEarth);
        ret.add(this.paymentChannel);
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

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLvl() {
        return lvl;
    }

    public void setLvl(int lvl) {
        this.lvl = lvl;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getOldCnt() {
        return oldCnt;
    }

    public void setOldCnt(long oldCnt) {
        this.oldCnt = oldCnt;
    }

    public long getNewCnt() {
        return newCnt;
    }

    public void setNewCnt(long newCnt) {
        this.newCnt = newCnt;
    }

    public long getSubCnt() {
        return realSubCnt;
    }

    public void setSubCnt(long subCnt) {
        this.realSubCnt = subCnt;
    }

    public long getNeedSubCnt() {
        return needSubCnt;
    }

    public void setNeedSubCnt(long needSubCnt) {
        this.needSubCnt = needSubCnt;
    }

    public long getRealSubCnt() {
        return realSubCnt;
    }

    public void setRealSubCnt(long realSubCnt) {
        this.realSubCnt = realSubCnt;
    }

    public float getCurrencyAmmount() {
        return currencyAmmount;
    }

    public void setCurrencyAmmount(float currencyAmmount) {
        this.currencyAmmount = currencyAmmount;
    }

    public boolean isSameOrder(String sourceOrderId) {
        return this.sourceOrderId.equalsIgnoreCase(sourceOrderId);
    }

    public long getExtraMojo() {
        return extraMojo;
    }

    public void setExtraMojo(long extraMojo) {
        this.extraMojo = extraMojo;
    }

    public long getExtraFreeMojo() {
        return extraFreeMojo;
    }

    public void setExtraFreeMojo(long extraFreeMojo) {
        this.extraFreeMojo = extraFreeMojo;
    }

    public long getExtraFood() {
        return extraFood;
    }

    public void setExtraFood(long extraFood) {
        this.extraFood = extraFood;
    }

    public long getExtraIron() {
        return extraIron;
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

	public long getExtraRareEarth() {
		return extraRareEarth;
	}

	public void setExtraRareEarth(long extraRareEarth) {
		this.extraRareEarth = extraRareEarth;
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
            this.extraRareEarth = subVal;
        } else if (gt == GlobalType.iron) {
            this.extraIron = subVal;
        }
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public void setPaymentChannel(String paymentChannel) {
        this.paymentChannel = paymentChannel;
    }

}