package com.camelgames.doomsdayserver.service.safecode;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserIdfa;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.safecode.UserLoginCodeErr;
import com.camelgames.doomsdayserver.bean.safecode.UserSafeCode;
import com.camelgames.doomsdayserver.bean.safecode.UserSafeCodeLog;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;

public class UserSafeCodeService {

    public static UserSafeCodeService instance;

    protected GameStorageManager storageManager;

    public UserSafeCodeService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserSafeCode safeCode) {
        this.storageManager.create(safeCode);
    }

    public void update(UserSafeCode safeCode) {
        this.storageManager.update(safeCode);
    }

    public void delete(UserSafeCode safeCode) {
        this.storageManager.delete(safeCode);
    }

    public UserSafeCode findSafeCode(long userId) {
        return this.storageManager.getCross(UserSafeCode.class, userId);
    }

    public void processLogin(UserInfo user) {
        UserSafeCode safeCode = this.findSafeCode(user.getId());
        if (safeCode == null) {
            safeCode = new UserSafeCode();
            safeCode.setUserId(user.getId());
            safeCode.setUseSafeCode(false);
            this.create(safeCode);
        }
    }

    public boolean isValidAZ09(String code) {
        String az09Str = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        code = code.trim().toLowerCase();
        if (code.length() != 6) {
            return false;
        }
        Assertion.isTrue(code.length() == 6, RPCErrorType.ErrorDataError, "code size error", code.length());
        for (int idx = 0; idx < code.length(); idx++) {
            char ch = code.charAt(idx);
            if (az09Str.indexOf(ch) < 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * 0,nil:关闭账号锁, 1:开启账号锁 不需要登陆密码 2:开启账号锁,需要登陆密码 3:关闭账号锁, 有密保
     */
    public int getSafeCodeFlag(long userId) {
        UserSafeCode safeCode = this.findSafeCode(userId);
        if (safeCode != null) {
            if (safeCode.isUseSafeCode()) {
                UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
                return safeCode.getSafeDevice().equalsIgnoreCase(ext.getCurrentDeviceId()) ? 1 : 2;
            } else {
                if (safeCode.getSafeCodeId() > 0) {
                    return 3;
                }
            }
        }
        return 0;
    }

    public void onBootstrap() {
        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {

            @Override
            public void exec() {
                int dateId = OperateLogService.instance.getDateId(Time.nowLong() - Time.Day * 2);
                OperateLogService.instance.getStorageManager().getDbTool().getJdbcTemplate().execute("delete from " + UserLoginCodeErr.EntryTableName + " where date_id<" + dateId + " and id>0");
            }

            @Override
            public String getId() {
                return UserSafeCodeService.class.getSimpleName();
            }
        }, Time.Minute * 10, Time.Minute * 10);
    }

    public void createLoginCodeErr(UserLoginCodeErr err) {
        this.storageManager.create(err);
    }

    public void updateLoginCodeErr(UserLoginCodeErr err) {
        this.storageManager.update(err);
    }

    public List<UserLoginCodeErr> findLoginCodeErrs(long userId) {
        return this.storageManager.query(UserLoginCodeErr.class, userId);
    }

    public UserLoginCodeErr findLoginCodeErr(long userId, int dateId, String deviceId) {
        List<UserLoginCodeErr> list = this.findLoginCodeErrs(userId);
        for (UserLoginCodeErr l : list) {
            if (l.getDateId() == dateId && l.getDeviceId().equalsIgnoreCase(deviceId)) {
                return l;
            }
        }
        return null;
    }

    public void addOperateLog(UserSafeCode safeCode, String tagDesc) {
        if (Strings.isNullOrEmpty(tagDesc))
            return;
        UserSafeCodeLog log = new UserSafeCodeLog();
        log.setUserId(safeCode.getUserId());
        log.setTagDesc(tagDesc);
        String tagDevice = AccountExtService.instance.getCurrentDeviceId(safeCode.getUserId());
        if (!Strings.isNullOrEmpty(tagDevice)) {
            log.setTagDevice(tagDevice);
        }
        String tagIp = AccountExtService.instance.getUserIp(safeCode.getUserId());
        if (!Strings.isNullOrEmpty(tagIp)) {
            log.setTagIp(tagIp);
        }
        UserIdfa idfa = AccountService.instance.getUserIdfa(safeCode.getUserId());
        if (idfa != null) {
            if (!Strings.isNullOrEmpty(idfa.getGoogleId())) {
                log.setTagGoogleId(idfa.getGoogleId());
            }
            //aoz记录的就是userIdfa里面的idfa数据
            if (!Strings.isNullOrEmpty(idfa.getIdfa())) {
                log.setTagIdfa(idfa.getIdfa());
            }
        }
        log.setSafeCodeId(safeCode.getSafeCodeId());
        log.setSafeCode(safeCode.getSafeCode());
        log.setLoginCode(safeCode.getLoginCode());
        log.setSafeDevice(safeCode.getSafeDevice());
        this.storageManager.create(log);
    }

}
