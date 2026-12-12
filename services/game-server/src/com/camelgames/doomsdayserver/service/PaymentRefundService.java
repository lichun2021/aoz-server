package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.PaymentRefund;
import com.google.common.collect.Lists;

public class PaymentRefundService {

    public static PaymentRefundService instance = new PaymentRefundService();

    public GameStorageManager getStorageManager() {
        return AccountService.instance.getStorageManager();
    }

    public void createRefund(PaymentRefund refund) {
        this.getStorageManager().create(refund);
    }

    public void updateRefund(PaymentRefund refund) {
        this.getStorageManager().update(refund);
    }

    public List<PaymentRefund> findRefundList(long userId) {
        return this.getStorageManager().query(PaymentRefund.class, userId);
    }

    public List<PaymentRefund> findRefundList(long userId, String sourceOrderId) {
        List<PaymentRefund> ret = Lists.newArrayList();
        List<PaymentRefund> list = this.findRefundList(userId);
        for (PaymentRefund l : list) {
            if (l.isSameOrder(sourceOrderId)) {
                ret.add(l);
            }
        }
        return ret;
    }

    public PaymentRefund findRefund(long userId, String sourceOrderId, int gid, int lvl) {
        List<PaymentRefund> list = this.findRefundList(userId);
        for (PaymentRefund l : list) {
            if (l.isSameOrder(sourceOrderId) && l.getGid() == gid && l.getLvl() == lvl) {
                return l;
            }
        }
        return null;
    }

    public boolean hasRefunded(long userId, String sourceOrderId) {
        List<PaymentRefund> list = this.findRefundList(userId);
        for (PaymentRefund l : list) {
            if (l.isSameOrder(sourceOrderId)) {
                return true;
            }
        }
        return false;
    }

    public PaymentRecord findRefundRecord(long userId, String sourceOrderId) {
        List<PaymentRecord> list = this.getStorageManager().getDbTool().queryList("select * from " + PaymentRecord.EntryTableName + " where user_id=" + userId + " and source_order_id='"
                + sourceOrderId + "'", PaymentRecord.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

}
