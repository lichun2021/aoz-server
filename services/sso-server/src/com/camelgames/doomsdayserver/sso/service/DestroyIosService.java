package com.camelgames.doomsdayserver.sso.service;

import com.camelgames.doomsdayserver.sso.bean.DestroyIosLeaveLog;
import com.camelgames.tools.Time;

public class DestroyIosService {
    public static DestroyIosService instance = new DestroyIosService();

    public void createLeaveLog(long destroyUserId) {
        DestroyIosLeaveLog log = DestroyIosService.instance.getLeaveLog(destroyUserId);
        if (log == null) {
            log = new DestroyIosLeaveLog();
            log.setDestroyUserId(destroyUserId);
            log.setDestroyTime(Time.nowLong());
            AccountService.instance.getDbTool().save(log);
        }
    }

    public DestroyIosLeaveLog getLeaveLog(long userId) {
        return AccountService.instance.getDbTool().get(DestroyIosLeaveLog.class, userId);
    }

    public boolean isLeave(long userId) {
        return this.getLeaveLog(userId) != null;
    }
}
