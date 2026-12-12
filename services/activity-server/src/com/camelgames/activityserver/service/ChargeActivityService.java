package com.camelgames.activityserver.service;

import java.util.List;

import com.camelgames.activityserver.bean.ChargeMobileRecord;
import com.camelgames.storage.mysql.JdbcDBTool;

public class ChargeActivityService {
    public static ChargeActivityService instance;
    JdbcDBTool dbTool;

    public ChargeActivityService() {
        instance = this;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public ChargeMobileRecord findMobileRecord(long userId, int activityId, int subtype) {
        List<ChargeMobileRecord> list = dbTool.getList("select * from charge_mobile_record where user_id=? and activity_id=? and sub_type=?", 
                new Object[]{userId, activityId, subtype}, ChargeMobileRecord.class);
        return list.size() > 0 ? list.get(0) : null;
    }
    
    public void updateMobileRecordStatus(long id, int status) {
        ChargeMobileRecord record = dbTool.get(ChargeMobileRecord.class, id);
        if (record == null) {
            LoggerService.logError("can not find charge mobile record!id=" + id, new RuntimeException());
        } else {
            record.setStatus(status);
            dbTool.update(record);
        }
    }    

}
