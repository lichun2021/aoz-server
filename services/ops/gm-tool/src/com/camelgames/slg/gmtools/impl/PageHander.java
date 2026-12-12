package com.camelgames.slg.gmtools.impl;

import java.util.HashMap;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.impl.opmonitor.OperationMontorHandler;
import com.camelgames.tools.TextTemplateWrapper;

@RPCAnnotation
public class PageHander {
    private static TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
    static{
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
    }
    
    @RPCMethodAnnotation(name="view.seasData",auth=true)
    public String getSeasData(){
        return transform("seasData/seasData.html");
    }
    
    /**
     * 各种服务
     * @param fileName
     * @return 
     * @return
     * @throws Exception 
     */
    @RPCMethodAnnotation(name = "view.Allservers" , auth=true)
    public String getAllServers() throws Exception  {
        return new OperationMontorHandler().monitor(703, "attack_resource", null, null);      
    }
    /**
     * 市场监控
     * @return
     * @throws Exception
     */
    @RPCMethodAnnotation(name = "view.MarketDayReport" , auth=true)
    public String getMarketDayReport() throws Exception  {
        return transform("report/marketDayReport.html");
    }
    
    /**
     * 商务国际投放投放 
     * @return
     * @throws Exception
     */
    @RPCMethodAnnotation(name = "view.interBusiness.BusinessMain" , auth=true)
    public String inlandBusinessPutIn() throws Exception  {
        return transform("inLandBusiness/inlandBusinessPutIn.html");
    }
    /**
     * 代充监控
     * @param fileName
     * @return
     */
    @RPCMethodAnnotation(name = "viw.proxyPayMon" , auth=true)
    public String proxyPayMonitoring() throws Exception  {
        return transform("proxyPayMon/proxyPayMon.html");
    }
    /**
     * 上传文件直接插入excell
     * @param fileName
     * @return
     */
    @RPCMethodAnnotation(name = "view.AccountCheckingMon" , auth=true)
    public String upfile() throws Exception  {
        return transform("fileUp/upExcell.html");
    }
    /**
     * 权限管理-页面管理
     * @param fileName
     * @return
     */
    @RPCMethodAnnotation(name = "view.authorizeview.PageEditView" , auth=true)
    public String pageManager() throws Exception  {
        return transform("authorityManager/pageManager.html");
    }
    /**
     * 权限管理-角色管理
     * @param fileName
     * @return
     */
    @RPCMethodAnnotation(name = "view.authorizeview.RoleEditView" , auth=true)
    public String roleManager() throws Exception  {
        return transform("authorityManager/roleManager.html");
    }
    
    /**
     * 活动相关-服务器去活动
     * @param fileName
     * @return
     */
   /* @RPCMethodAnnotation(name = "view.ServerDislodgeActivityView" , auth=true)
    public String actServerDelteAct() throws Exception  {
        return transform("activity/actServerDelteAct.html");
    }*/
    
    /**
     * wao海外花费导入
     * @param fileName
     * @return
     */
    @RPCMethodAnnotation(name = "view.waoOverseasCostImport" , auth=true)
    public String waoOverseasCostImpor() throws Exception  {
        return transform("fileUp/waoOverseasCostImport.html");
    }
    private String transform(String fileName){
        return templateWrapper.transform(fileName, new HashMap<String, Object>());
    }
    
}
