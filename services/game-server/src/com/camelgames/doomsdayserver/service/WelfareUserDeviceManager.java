package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class WelfareUserDeviceManager {
    public static WelfareUserDeviceManager instance = new WelfareUserDeviceManager();
    
    private Map<Long, String> welfareUserDevice = Maps.newHashMap(); 
    
    public void onBootstrap() {
        loadFromUserWelfareDevice();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                loadFromUserWelfareDevice();
            }

            @Override
            public String getId() {
                return "WelfareUserDeviceManager";
            }
        }, Time.Second * 30, Time.Second * 5);

    }
    
    public void loadFromUserWelfareDevice() {
        try {
            Map<Long, String> newWelfareUserDevice = Maps.newHashMap();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            List<Map> result = dbTool.getList("select * from user_gm_welfare_device", new Object[] {});
            for(Map rowMap : result) {
                long userId = ((Number)rowMap.get("id")).longValue();
                String device = rowMap.get("device_id").toString();
                newWelfareUserDevice.put(userId, device);
            }
            
            welfareUserDevice = newWelfareUserDevice;
        } catch (Exception exp) {
            LoggerService.error("load userWelfareDevice error");
        }
    }
    
    public void checkWelfareUserDeviceVaild(long userId, String device) {
        String welfareDevice = welfareUserDevice.get(userId);
        if(StringUtils.isEmpty(welfareDevice)) {
            return;
        }
        
        if(StringUtils.equals(welfareDevice, device)) {
            return;
        }
        
        Assertion.isTrue(false, RPCErrorType.ErrorWelfareUserDeviceChange, "userId %d welfareDevice %s changed curDevice %s ", userId, welfareDevice, device);
    }
}
