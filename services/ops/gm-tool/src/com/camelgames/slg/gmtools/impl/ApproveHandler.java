package com.camelgames.slg.gmtools.impl;

import java.util.List;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.service.ApproveService;

@RPCAnnotation
public class ApproveHandler {

    @RPCMethodAnnotation(name = "get_need_approve_subject", params = "status;startTime;endTime")
    public List getApproveSubject(int status, long startTime, long endTime) {
        return ApproveService.instance.getApproveSubjectViews(status, startTime, endTime);
    }
}
