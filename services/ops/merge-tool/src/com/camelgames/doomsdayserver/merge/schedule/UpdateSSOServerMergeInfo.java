package com.camelgames.doomsdayserver.merge.schedule;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.storage.mysql.JdbcDBTool;

public class UpdateSSOServerMergeInfo extends TransactionScheduleCallEvent{
    MergeParams params;
    JdbcDBTool ssoJdbc;
    Exception exception;
    List<Object[]> batchList = new ArrayList<Object[]>();
    List<AllianceInfo> changeAlliance;

    public UpdateSSOServerMergeInfo( final MergeParams params,List<AllianceInfo> changeAlliance,final JdbcDBTool ssoJdbc) {
        this.params = params;
        this.ssoJdbc = ssoJdbc;
        this.registJdbcTool(ssoJdbc);
        this.changeAlliance = changeAlliance;
    }
    @Override
    public Object exec() {
        if(params.sourceResource.getServerId()>0){
            ssoJdbc.getJdbcTemplate().update("update user_account set server_id="+params.targetResource.getServerId()+" where server_id="+params.sourceResource.getServerId());
            ssoJdbc.getJdbcTemplate().update("update alliance set server_id="+params.targetResource.getServerId()+" where server_id="+params.sourceResource.getServerId());

        }
        
        if(changeAlliance!= null && changeAlliance.size()>0){
            for(AllianceInfo alliance:changeAlliance){
                ssoJdbc.getJdbcTemplate().update("update alliance set name="+alliance.getName()+",short_name='"+alliance.getShortName()+"' where id="+alliance.getId());
            }
            
        }
            
//        String ssoSql = "select id,name,short_name from alliance ";
//        final List<AllianceInfo> allianceList = new ArrayList<AllianceInfo>();
//        params.targetResource.getJdbcTool().getJdbcTemplate().query(ssoSql, new RowCallbackHandler() {
//            @Override
//            public void processRow(ResultSet rs) throws SQLException {
//                AllianceInfo  alliance = new AllianceInfo();
//                alliance.setId(rs.getLong("id"));
//                alliance.setName(rs.getString("name"));
//                alliance.setShortName(rs.getString("short_name"));
//                allianceList.add(alliance);
//            }
//        });
//        for(AllianceInfo alliance:allianceList){
//            AllianceInfo oldAlliance =(AllianceInfo)ssoJdbc.getJdbcTemplate().query("select id,name,short_name from alliance  where id=?", new Object[] {alliance.getId()}, new ResultSetExtractor() {
//                @Override
//                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
//                   
//                    if (rs.next()) {
//                        AllianceInfo  alliance = new AllianceInfo();
//                        alliance.setId(rs.getLong("id"));
//                        alliance.setName(rs.getString("name"));
//                        alliance.setShortName(rs.getString("short_name"));
//                        return alliance;
//                    }
//                    return null;
//                }
//            });
//          if(!StringUtils.equals(oldAlliance.getName(),alliance.getName()) || !StringUtils.equals(oldAlliance.getShortName(), alliance.getShortName())){
//              ssoJdbc.getJdbcTemplate().update("update alliance set name="+alliance.getName()+",short_name='"+alliance.getShortName()+"' where id="+alliance.getId());
//          }
//        }
        
      return null;
    }

    @Override
    public String getName() {
        
        return "UpdateSSOServerMergeInfo";
    }

}
