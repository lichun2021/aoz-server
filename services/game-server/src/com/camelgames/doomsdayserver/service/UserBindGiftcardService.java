package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserBindGiftcard;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.tools.Time;

public class UserBindGiftcardService {
    public static UserBindGiftcardService instance;
    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public UserBindGiftcardService() {
        instance = this;
    }

    // The activity database has its own commit boundary. A durable order key enables
    // replay after a crash and a conditional reversal after an explicit game rollback.
    public void debit(com.camelgames.doomsdayserver.bean.PaymentOrder order, String device) {
        com.camelgames.PaymentDelivery.requireExternal();
        long uid=order.getUserId();
        long pk=order.getId();
        int server=com.camelgames.doomsdayserver.configs.ConstantConfig.server_id;
        java.math.BigDecimal amount=new java.math.BigDecimal(Float.toString(order.getAmmount())).setScale(2);
        if (amount.signum()<=0 || device==null || device.isEmpty()) throw new IllegalStateException("Invalid gift debit");
        org.springframework.jdbc.core.JdbcTemplate db=storageManager.getActivityDBTool().getJdbcTemplate();
        org.springframework.transaction.support.TransactionTemplate tx=new org.springframework.transaction.support.TransactionTemplate(
                new org.springframework.jdbc.datasource.DataSourceTransactionManager(db.getDataSource()));
        com.camelgames.doomsdayserver.rpc.RequestContext.onGiftRollback(()->compensate(server,pk,uid));
        tx.execute(status->{
            List<UserBindGiftcard> cards=db.query("SELECT * FROM user_bind_giftcard WHERE user_id=? FOR UPDATE",
                    new Object[]{uid},(org.springframework.jdbc.core.RowMapper)(rs,i)->{
                        UserBindGiftcard c=new UserBindGiftcard();c.processRow(rs);return c;
                    });
            if (cards.size()!=1 || !device.equals(cards.get(0).getDeviceId())) throw new IllegalStateException("Invalid gift owner");
            long start=cards.get(0).getActiveTime();
            if (!Time.isSameWeekUsingMonday(start*Time.Second,Time.nowLong())) throw new IllegalStateException("Expired gift");
            db.update("INSERT INTO opening_gift_debit(server_id,order_pk,user_id,active_time,amount,refunded)"
                    +" VALUES(?,?,?,?,?,1) ON DUPLICATE KEY UPDATE order_pk=order_pk",new Object[]{server,pk,uid,start,amount});
            java.util.Map row=db.queryForMap("SELECT * FROM opening_gift_debit WHERE server_id=? AND order_pk=? FOR UPDATE",
                    new Object[]{server,pk});
            if (((Number)row.get("user_id")).longValue()!=uid || ((Number)row.get("active_time")).longValue()!=start
                    || amount.compareTo((java.math.BigDecimal)row.get("amount"))!=0) throw new IllegalStateException("Gift mismatch");
            if (((Number)row.get("refunded")).intValue()==0) return null;
            if (db.update("UPDATE user_bind_giftcard SET balance=balance-?,cumulative_consume=cumulative_consume+?"
                    +" WHERE user_id=? AND active_time=? AND balance>=?",new Object[]{amount,amount,uid,start,amount})!=1)
                throw new IllegalStateException("Insufficient gift balance");
            db.update("UPDATE opening_gift_debit SET refunded=0 WHERE server_id=? AND order_pk=?",new Object[]{server,pk});
            return null;
        });
    }

    public void compensate(int server,long pk,long uid) {
        org.springframework.jdbc.core.JdbcTemplate game=storageManager.getDbTool().getJdbcTemplate();
        new org.springframework.transaction.support.TransactionTemplate(
                new org.springframework.jdbc.datasource.DataSourceTransactionManager(game.getDataSource())).execute(s->{
            int orderStatus=game.queryForInt("SELECT status FROM payment_order WHERE id=? AND user_id=? FOR UPDATE",new Object[]{pk,uid});
            if (orderStatus==0) {
                storageManager.getActivityDBTool().getJdbcTemplate().update(
                        "UPDATE user_bind_giftcard c JOIN opening_gift_debit d ON c.user_id=d.user_id AND c.active_time=d.active_time"
                        +" SET c.balance=c.balance+d.amount,c.cumulative_consume=c.cumulative_consume-d.amount,d.refunded=1"
                        +" WHERE d.server_id=? AND d.order_pk=? AND d.user_id=? AND d.refunded=0",new Object[]{server,pk,uid});
            }
            return null;
        });
    }

    public void update(UserBindGiftcard card) {
        this.storageManager.getActivityDBTool().update(card);
    }
    
    public UserBindGiftcard findById(long userId) {
        List<UserBindGiftcard> list = this.storageManager.getActivityDBTool().findBy(UserBindGiftcard.class, "user_id",
                userId);
        if (list.size() > 0) {
            return list.get(0);
        }
        return null;
    }
    
    public boolean isGiftcardUser(UserInfo userInfo) {
        UserBindGiftcard card = findById(userInfo.getId());
        if (card == null) {
            return false;
        }
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userInfo.getId());
        return card.getDeviceId().equals(ext.getCurrentDeviceId());
    }
    
    public float getGiftcardBalance(long userId) {
        UserBindGiftcard card = findById(userId);
        if (card == null) {
            return 0;
        }
        return card.getBalance();
    }
    
    public UserBindGiftcard checkWeeklyRefresh(UserBindGiftcard card) {
        if (card.getBalance() > 0 && !Time.isSameWeekUsingMonday(card.getActiveTime() * Time.Second, Time.nowLong())) {
            card.setBalance(0);
            this.storageManager.getActivityDBTool().update(card);
        }
        return card;
    }
}
