package com.camelgames.doomsdayserver.payment.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

public class RefundConfig {
        long id;
        String paymentChannel;     
        long refundStartTime;
        
        public void processRow(ResultSet rs) throws SQLException {
            this.id = rs.getLong("id");
            this.paymentChannel = rs.getString("payment_channel");
            this.refundStartTime=rs.getLong("refund_start_time");         
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getPaymentChannel() {
            return paymentChannel;
        }

        public void setPaymentChannel(String paymentChannel) {
            this.paymentChannel = paymentChannel;
        }

        public long getRefundStartTime() {
            return refundStartTime;
        }

        public void setRefundStartTime(long refundStartTime) {
            this.refundStartTime = refundStartTime;
        }


}
