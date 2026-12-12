package com.camelgames.slg.gmtools.service.activity;

import org.dom4j.Document;
import org.dom4j.Element;

import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.superkingserver.configs.Sheet;

public class CycleGroupActivityChecher implements ActivityChecker {

    @Override
    public void check(int groupId, ActivityInfo activity, Document document) throws Exception {
        Element root = document.getRootElement().element("text");
        
        if(root == null){
            throw new Exception("not fount text table");
        }
        root = document.getRootElement().element("task");
        if(root == null){
            throw new Exception("not fount task table");
        }
        root = document.getRootElement().element("task_rule");
        if(root == null){
            throw new Exception("not fount task_rule table");
        }
        root = document.getRootElement().element("rank");
        if(root == null){
            throw new Exception("not fount rank table");
        }
        root = document.getRootElement().element("point");
        if(root == null){
            throw new Exception("not fount point table");
        }
        root = document.getRootElement().element("group_task");
        if(root == null){
            throw new Exception("not fount group_task table");
        }
        root = document.getRootElement().element("run_cycles");
        if(root == null){
            throw new Exception("not fount run_cycles table");
        }
        root = document.getRootElement().element("open_time");
        if(root == null){
            throw new Exception("not fount open_time table");
        }
        root = document.getRootElement().element("total_rank");
        if(root == null){
            throw new Exception("not fount total_rank table");
        }
      
    }

}
