package com.camelgames.doomsdayserver.merge.service.modifier;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.RowCallbackHandler;

import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.doomsdayserver.merge.service.MergeServiceManager;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.JsonUtils;

public class AllianceModifier extends EntryModifier {
    MergeParams params;
    Set<String> sourceAllianceNameSet = new HashSet<String>();
    Set<String> sourceAllianceShortNameSet = new HashSet<String>();
    Set<String> targetAllianceNameSet = new HashSet<String>();
    Set<String> targetAllianceShortNameSet = new HashSet<String>();
    private List<Long> allianceIdList = new ArrayList<Long>();
    private  List<AllianceInfo> updateAlliance = new ArrayList<AllianceInfo>();
    private Map<Long, Integer> allianceServerMap =null;
    public List<Long> getAllianceIds(int start, int count) {
        if (this.allianceIdList.size() < start + count) {
            return allianceIdList.subList(start, allianceIdList.size());
        } else {
            return allianceIdList.subList(start, start + count);
        }
    }

    @Override
    public EntryObject before(EntryObject entry) {
        if(entry ==null){
            return null;
        }
        
        if (entry instanceof AllianceInfo) {
            return beforeAlliance((AllianceInfo) entry);
        } 
        return entry;
    }

    @Override
    public void after(EntryObject entry) {
      
    }


    public void addAllianceId(long allianceId) {
        if (!allianceIdList.contains(allianceId)) {
            allianceIdList.add(allianceId);
        }

    }

    public List<Long> getAllianceList() {
        return allianceIdList;
    }

   public int getAllianceCount(){
       return allianceIdList.size();
   }

    private AllianceInfo beforeAlliance(AllianceInfo alliance) {
        String allianceName = alliance.getName();
        boolean isChange  = false;
        if (this.targetAllianceNameSet.contains(allianceName)) {
            for (int i = 1; i < 100; i++) {
                allianceName = allianceName + "_" + i;
                if (!this.targetAllianceNameSet.contains(allianceName) && !this.sourceAllianceNameSet.contains(allianceName)) {
                    break;
                }
            }
        }
        if (!StringUtils.equals(alliance.getName(), allianceName)) {
            alliance.setName(allianceName);
            LoggerService.debug("change alliance name {} to {}", alliance.getName(), allianceName);
            isChange = true;
        }
       
        
        String shortName = alliance.getShortName();
        if (this.targetAllianceShortNameSet.contains(shortName)) {
            for (int i = 1; i < 100; i++) {
                shortName = shortName + "_" + i;
                if (!this.targetAllianceShortNameSet.contains(shortName) && !this.sourceAllianceShortNameSet.contains(shortName)) {
                    break;
                }
            }
        }
        if (!StringUtils.equals(alliance.getShortName(), shortName)) {
            alliance.setShortName(shortName);
            LoggerService.debug("change alliance short name {} to {}", alliance.getShortName(), shortName);
            isChange = true;
        }
       
        
        if(isChange){
            updateAlliance.add(alliance);
        }
        return alliance;
    }

    public List<AllianceInfo> getUpdateAlliance() {
        return updateAlliance;
    }

    @Override
    public void init(MergeParams params) {
        this.params=params;
        LoggerService.debug("load merge alliance, all alliance start");
        String allianceSql = "select id,name,short_name from alliance ";
        params.sourceResource.getJdbcTool().getJdbcTemplate().query(allianceSql, new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                addAllianceId(rs.getLong("id"));
                String name= rs.getString("name");
                if(!StringUtils.isEmpty(name)){
                    sourceAllianceNameSet.add(name);
                }
               String shortName= rs.getString("short_name");
                if(!StringUtils.isEmpty(shortName)){
                    sourceAllianceShortNameSet.add(shortName);
                }
            }
        });
        LoggerService.debug("load merge alliance, all alliance " + this.allianceIdList.size() + "  " + JsonUtils.toString(allianceIdList));
        params.targetResource.getJdbcTool().getJdbcTemplate().query(allianceSql, new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
               
               
                String name= rs.getString("name");
                if(!StringUtils.isEmpty(name)){
                    targetAllianceNameSet.add(name);
                }
               String shortName= rs.getString("short_name");
                if(!StringUtils.isEmpty(shortName)){
                    targetAllianceShortNameSet.add(shortName);
                }
            }
        });  
        
        allianceServerMap = MergeServiceManager.instance.getSSOAllianceServerMap(this.allianceIdList);
        List<Long> notMergeAllianceIds = getIntargetServerAlliances();
        LoggerService.debug("load merge alliance, not merge size= " + notMergeAllianceIds.size() + "   " + JsonUtils.toString(notMergeAllianceIds));
        allianceIdList.removeAll(notMergeAllianceIds);
        LoggerService.debug("load merge alliance, merge size=" + allianceIdList.size() + " set size=" + allianceIdList.size() + "  list =" + JsonUtils.toString(allianceIdList));
        LoggerService.debug("load merge alliance end");
        
    }
    public List<Long> getIntargetServerAlliances() {
        List<Long> aids = new ArrayList<Long>();
        for (Entry<Long, Integer> entry : this.allianceServerMap.entrySet()) {
            if (entry.getValue() == params.targetResource.getServerId()) {
                aids.add(entry.getKey());
            }
        }
        return aids;

    }
   
}
