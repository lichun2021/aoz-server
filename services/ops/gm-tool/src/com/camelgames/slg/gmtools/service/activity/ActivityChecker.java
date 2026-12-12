package com.camelgames.slg.gmtools.service.activity;

import org.dom4j.Document;

import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;

public interface ActivityChecker {
    public void check(int groupId, ActivityInfo activity, Document document) throws Exception;
}
