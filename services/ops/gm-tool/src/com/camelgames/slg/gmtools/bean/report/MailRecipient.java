package com.camelgames.slg.gmtools.bean.report;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang.StringUtils;

public class MailRecipient {
    private int resourceId;
    private String recipient;
    private String cc;
    
    public int getResourceId() {
        return resourceId;
    }
    public void setResourceId(int resourceId) {
        this.resourceId = resourceId;
    }
    public String getRecipient() {
        return recipient;
    }
    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }
    public String getCc() {
        return cc;
    }
    public void setCc(String cc) {
        this.cc = cc;
    }
    
    public static MailRecipient parseSingle(ResultSet rs) throws SQLException{
        if(rs.next()){
            MailRecipient recipient=new MailRecipient();
            recipient.setResourceId(rs.getInt("resource_id"));
            recipient.setRecipient(rs.getString("recipient"));
            recipient.setCc(rs.getString("cc"));
            return recipient;
        }
        return null;
    }
}
