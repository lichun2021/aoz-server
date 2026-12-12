package com.camelgames.slg.gmtools.bean.approvesubject;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;

public class ApproveSubject {
    public static final String type_mail = "mail";
    public static final String type_broadcast = "broadcast";
    public static final String type_activity = "activity";

    public static final int status_waiting = 0;
    public static final int status_approval = 1;
    public static final int status_disapproval = 2;

    protected int id;
    protected int applyUserId;
    protected int approveUserId;
    protected long applyTime;
    protected long approveTime;
    protected String type;
    protected int workingGroupId;
    protected String title;
    protected int status;
    protected String dataStr;
    protected int detailId;

    public Map getData() {
        Map data = new HashMap();
        data.put(GMToolServerProtocol.id, id);
        data.put(GMToolServerProtocol.apply_user, applyUserId);
        data.put(GMToolServerProtocol.approve_user, approveUserId);
        data.put(GMToolServerProtocol.apply_time, applyTime);
        data.put(GMToolServerProtocol.type, type);
        data.put(GMToolServerProtocol.group_id, workingGroupId);
        data.put(GMToolServerProtocol.title, title);
        data.put(GMToolServerProtocol.status, status);
        data.put(GMToolServerProtocol.data, dataStr);
        data.put(GMToolServerProtocol.detail_id, detailId);
        return data;

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getApplyUserId() {
        return applyUserId;
    }

    public void setApplyUserId(int applyUserId) {
        this.applyUserId = applyUserId;
    }

    public int getApproveUserId() {
        return approveUserId;
    }

    public void setApproveUserId(int approveUserId) {
        this.approveUserId = approveUserId;
    }

    public long getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(long applyTime) {
        this.applyTime = applyTime;
    }

    public long getApproveTime() {
        return approveTime;
    }

    public void setApproveTime(long approveTime) {
        this.approveTime = approveTime;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getWorkingGroupId() {
        return workingGroupId;
    }

    public void setWorkingGroupId(int workingGroupId) {
        this.workingGroupId = workingGroupId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getDataStr() {
        return dataStr;
    }

    public void setDataStr(String dataStr) {
        this.dataStr = dataStr;
    }

    public int getDetailId() {
        return detailId;
    }

    public void setDetailId(int detailId) {
        this.detailId = detailId;
    }
}
