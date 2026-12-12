package com.camelgames.slg.gmtools.bean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.alibaba.fastjson.JSON;

public class EamilText {
    private Map result;
    
    private List<String> countryList = new ArrayList<String>();
    private List<String> titileList = new ArrayList<String>();
    private List<String> urlsList = new ArrayList<String>();
    private List<String> contentList = new ArrayList<String>();
 
    
    public List<String> getCountryList() {
        return countryList;
    }
    public void setCountryList(List<String> countryList) {
        this.countryList = countryList;
    }
    public List<String> getTitileList() {
        return titileList;
    }
    public void setTitileList(List<String> titileList) {
        this.titileList = titileList;
    }
    public List<String> getUrlsList() {
        return urlsList;
    }
    public void setUrlsList(List<String> urlsList) {
        this.urlsList = urlsList;
    }
    public List<String> getContentList() {
        return contentList;
    }
    public void setContentList(List<String> contentList) {
        this.contentList = contentList;
    }
    public Map getResult() {
        return result;
    }
    public void setResult(Map result) {
        this.result = result;
    }
    public void putList(String flag,String content){
        if(StringUtils.equals(flag, "country")){
            this.countryList.add(content);
        }else if (StringUtils.equals(flag, "titile")){
            this.titileList.add(content);
        }else if (StringUtils.equals(flag, "urls")){
            this.urlsList.add(content);
        }else {
            this.contentList.add(content); 
        }
    }
    public String jsonResult(){
        return JSON.toJSONString(this.result);
    }
    
}
