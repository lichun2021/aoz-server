package com.camelgames.slg.gmtools.service.activity;

import org.dom4j.Document;
import org.dom4j.Element;

import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;

public class ConsumeActivityChecker  extends ActivityItmebaseChecker{
    @Override
    public void check(int groupId, ActivityInfo activity, Document document) throws Exception {
        Element root = document.getRootElement().element("draw");
        ;
        if (root == null) {         
                throw new Exception("not fount draw table");

        }
        checkItemInOldActId(groupId, activity.id, activity.type, document);

    }
}
