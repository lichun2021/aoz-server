package com.camelgames.slg.gmtools.bean;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.slg.gmtools.log.LoggerService;
import com.simba.athena.shaded.fasterxml.jackson.annotation.JsonTypeInfo.Id;



public class ReportItemRunFinshed {
    private List<Integer> reportIds;
    private Map<Integer,Boolean> runFishedbyTime;
    private Map<String, Boolean>  tableRunFished;
    private List<Map<Integer,Boolean>> runFishedbyTimes;
    
   
        
    public List<Integer> getReportIds() {
        return reportIds;
    }
    public void setReportIds(List<Integer> reportIds) {
        this.reportIds = reportIds;
    }
    public Map<Integer, Boolean> getRunFishedbyTime() {
        return runFishedbyTime;
    }
    public void setRunFishedbyTime(Map<Integer, Boolean> runFishedbyTime) {
        this.runFishedbyTime = runFishedbyTime;
    }
    public Map<String, Boolean> getTableRunFished() {
        return tableRunFished;
    }
    public void setTableRunFished(Map<String, Boolean> tableRunFished) {
        this.tableRunFished = tableRunFished;
    }
    public List<Map<Integer, Boolean>> getRunFishedbyTimes() {
        return runFishedbyTimes;
    }
    public void setRunFishedbyTimes(List<Map<Integer, Boolean>> runFishedbyTimes) {
        this.runFishedbyTimes = runFishedbyTimes;
    }
    public Map<Integer, Boolean> getRunByTime(int id,boolean result){
        runFishedbyTime.put(id, result);
        return this.runFishedbyTime ;
        
    }
    public boolean checkAllReportsRunFinshed(Map<String,Object> map){
        int falseI = 0;
        for(Entry<String, Object> entry : map.entrySet()){
            boolean value = (Boolean) entry.getValue();
            if(value == true){
            }else {
                falseI ++;
                LoggerService.debug("快照id" + entry.getKey() +"没有运行完");
            }
        }
        if(falseI != 0){
            return false;
        }
        return true;
    }
}
