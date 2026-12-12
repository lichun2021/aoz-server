package com.camelgames.doomsdayserver.payment.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ChannelOrderCheckConfig {
    static public enum ChannelOrderCheckType{
     check_google_sandbox  
        
    }
    long id;
    String type;
    String paymentChannel;     
    long startId;
    
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.type = rs.getString("type");
        this.paymentChannel = rs.getString("payment_channel");
        this.startId=rs.getLong("start_id");         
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

   

    public long getStartId() {
        return startId;
    }

    public void setStartId(long startId) {
        this.startId = startId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    


}
