package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "u_b_phone")
public class UserBindPhone extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -2031031554148364015L;
    private static final String entryTableName = "user_bind_phone";
    private long userId;
    private String phone;
    private String bindDeviceId; // 一旦设定不能改变
    private String verifiedDeviceId;// 每验证一次就改变一次
    // 0上次,1本次
    private String[] verificationCode = new String[2]; // 成功验证后,要清空
    private long lastSendCodeTime;
    private List<String> bindPhoneList;
    private int totalSendCount = 0;

    transient private Object[] oldColumnValue = null;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.phone = rs.getString("phone");
        this.bindDeviceId = rs.getString("bind_device_id");
        this.verifiedDeviceId = rs.getString("verified_device_id");
        String codeStr = rs.getString("verification_code");
        if (!StringUtils.isEmpty(codeStr)) {
            initVerificationCodeArr(codeStr);
        } else {
            verificationCode = new String[2];
        }
        this.lastSendCodeTime = rs.getLong("last_send_code_time");
        String str = rs.getString("bind_phones");
        if (!StringUtils.isEmpty(str)) {
            this.bindPhoneList = new ArrayList<String>(Arrays.asList(str.split(",")));
        }
        this.totalSendCount = rs.getInt("total_send_count");
    }

    private void initVerificationCodeArr(String codeStr) {
        String[] arr = codeStr.trim().split(",");
        verificationCode = new String[2];
        for (int index = 0; index < arr.length; index++) {
            if (index > 1) {
                break;
            }
            if (arr[index] != null) {
                arr[index] = arr[index].trim();
            }

            if (StringUtils.isEmpty(arr[index])) {
                verificationCode[index] = null;
            } else {
                verificationCode[index] = arr[index];
            }
        }
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "phone", "bind_device_id", "verified_device_id", "verification_code", "last_send_code_time", "bind_phones", "total_send_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, phone, bindDeviceId, verifiedDeviceId, StringUtils.join(verificationCode, ","), lastSendCodeTime, StringUtils.join(bindPhoneList, ","), totalSendCount };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;

    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;

    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return entryTableName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
        addPhone(phone);
    }

    public long getLastSendVerificationCodeTime() {
        return lastSendCodeTime;
    }

    // 会保存最近两次验证码 ,防止短信延迟发送2条用户不知道发送哪一个
    public void addVerificationCode(String randomCode) {
        if (verificationCode[0] == null) {
            verificationCode[0] = randomCode;
        } else {
            if (verificationCode[1] != null) {
                verificationCode[0] = verificationCode[1];
                verificationCode[1] = randomCode;
            } else {
                verificationCode[1] = randomCode;
            }
        }

    }

    public void setLastSendVerificationCodeTime(long nowLong) {
        if (!Time.isSameDay(lastSendCodeTime, Time.nowLong())) {
            this.totalSendCount = 0;
        }
        this.lastSendCodeTime = nowLong;
    }

    public void addPhone(String phone2) {
        if (bindPhoneList == null) {
            bindPhoneList = new ArrayList<String>();
        }
        if (bindPhoneList.size() > 5) {
            bindPhoneList.remove(0);
        }
        if (!bindPhoneList.contains(phone2)) {
            bindPhoneList.add(phone2);
        }
    }

    public int getBindPhoneCount() {
        if (bindPhoneList == null) {
            return 0;
        } else {
            return bindPhoneList.size();
        }
    }

    public String getVerificationCode() {
        if (verificationCode[0] == null) {
            return null;
        } else {
            if (verificationCode[1] != null) {
                return verificationCode[1];
            } else {
                return verificationCode[0];
            }
        }
    }

    public String getBindDeviceId() {
        return bindDeviceId;
    }

    public void setBindDeviceId(String bindDeviceId) {
        this.bindDeviceId = bindDeviceId;
    }

    public void clearBindDeviceId() {
        this.bindDeviceId = "";
    }

    public String getVerifiedDeviceId() {
        return verifiedDeviceId;
    }

    public long getUserId() {
        return userId;
    }

    public void clearVerificationCode() {
        verificationCode[0] = null;
        verificationCode[1] = null;

    }

    public boolean hasVerificationCode(String checkCode) {
        if (checkCode == null || StringUtils.isEmpty(checkCode.trim())) {
            return false;
        }

        checkCode = checkCode.trim();
        if (verificationCode != null) {
            for (String str : verificationCode) {
                if (checkCode.equalsIgnoreCase(str)) {
                    return true;
                }
            }
            return false;
        } else {
            return false;
        }
    }

    public void setVerifiedDevice(String currentDeviceId) {
        this.verifiedDeviceId = currentDeviceId;
    }

    public void clearVerfiedPhone() {
        this.verifiedDeviceId = "";
    }

    public void setUserId(long userId2) {
        this.userId = userId2;
    }

    public void increaseSendCount() {
        this.totalSendCount = getTotalSendCount() + 1;
    }

    public int getTotalSendCount() {
        if (Time.isSameDay(lastSendCodeTime, Time.nowLong())) {
            return totalSendCount;
        } else {
            return 0;
        }
    }

    public String getCodeStr() {
        return JsonUtils.toString(verificationCode);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
