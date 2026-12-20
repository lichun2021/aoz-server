package com.camelgames.doomsdayserver.gameplay13885;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;

/** All reservations use the same connection as the user's GameMysqlProvider batch. */
public final class OpeningEventLedger {
    private OpeningEventLedger() {}

    public static JdbcTemplate transaction(long userId) {
        GameStorageManager storage = GameStorageManager.getInstance();
        JdbcDBTool tool = storage.getDbToolByUserId(userId);
        JdbcTemplate db = tool.getJdbcTemplate();
        if (tool != storage.getDbTool() || !TransactionSynchronizationManager.hasResource(db.getDataSource())) {
            throw new IllegalStateException("Opening rewards require a local user transaction");
        }
        return db;
    }

    public static void bind(PaymentOrder order, long period) {
        transaction(order.getUserId()).update(
                "INSERT INTO opening_event_order(order_pk,user_id,activity_id,gid) VALUES (?,?,?,?)",
                new Object[] {order.getId(), order.getUserId(), period, order.getGid()});
    }

    public static void settle(PaymentOrder order, long period, long paidAt) {
        int rows = transaction(order.getUserId()).update(
                "UPDATE opening_event_order SET paid_at=? WHERE order_pk=? AND user_id=? AND activity_id=? AND gid=? AND paid_at IS NULL",
                new Object[] {paidAt, order.getId(), order.getUserId(), period, order.getGid()});
        Assertion.isTrue(rows == 1, RPCErrorType.ErrorDataError, "Invalid or settled opening order");
    }

    public static void reserve(long userId, long period, String kind, int tier) {
        int rows = transaction(userId).update(
                "INSERT INTO opening_event_claim(user_id,activity_id,reward_kind,tier) VALUES(?,?,?,?)",
                new Object[] {userId, period, kind, tier});
        Assertion.isTrue(rows == 1, RPCErrorType.ErrorDataError, "Reward already reserved");
    }
}
