package com.camelgames.slg.gmtools.thread;

import java.io.IOException;
import java.net.URLDecoder;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig.QueryServerType;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.query.QueryData;
import commontools.CSVUtil;

public class CustomSqlQueryEvent    extends ScheduleCallEvent {      
        String sql;
        QueryData queryData = null;
        int serverId;
       Integer date =0;
        List<Integer> dateList;
        public CustomSqlQueryEvent(int serverId,int date, String sql) {          
            this.serverId = serverId;
            this.sql = sql;
            this.date = date;
        }

        @Override
        public Object exec() {
            try {
                LoggerService.debug("query  start from server=" + serverId+"_"+date);
                long startquery = System.currentTimeMillis();
                final List<String> colNames = new ArrayList<String>();
                final List<List<String>> dataSet = new ArrayList<List<String>>();
                sql = sql.replaceAll("@@date", String.valueOf(date));
                JdbcTemplate jdbcTemplate = CustomQueryService.instance.getJdbcTemplate(QueryServerType.log, serverId); 
                jdbcTemplate.query(sql, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        ResultSetMetaData metaData = rs.getMetaData();
                        int colLen = metaData.getColumnCount();
                        for (int i = 1; i <= colLen; i++) {
                            colNames.add(metaData.getColumnLabel(i));
                        }
                        while (rs.next()) {
                            List<String> row = new ArrayList<String>();
                            for (int i = 1; i <= colLen; i++) {
                                String value =rs.getString(i) == null ? "" : rs.getString(i) ;
                                if(i==4){
                                    try{
                                        if(value.lastIndexOf("%")>value.length()-3){
                                            value =  value.substring(0, value.lastIndexOf("%"));
                                        }
                                        value = URLDecoder.decode(value,"utf-8");
                                        }catch(Exception e){
                                        //    LoggerService.logError("parse topic chat  url decode error. encode text=" ,e);
                                        }
                                }
                                row.add(value);
                            }
                            dataSet.add(row);
                        }
                        return dataSet;
                    }
                });
                QueryData rData = new QueryData();
                rData.colNames = colNames;
                rData.dataSet = dataSet;
                LoggerService.debug("query success server={} date {}size={}  time={}",  serverId, date,
                        rData.dataSet.size(), System.currentTimeMillis() - startquery);
                writeQueryDataToFile(serverId, rData);
                LoggerService.debug("query success write server={} date {}size={}  time={}",  serverId, date,
                        rData.dataSet.size(), System.currentTimeMillis() - startquery);
                return true;
            } catch (Exception e) {
                lastError = e;
                LoggerService.logError("query error server="+serverId+" date="+date, e);
            }
            return false;

        }
         
        public String writeQueryDataToFile(int serverId, QueryData data) throws IOException{
            String fileName = serverId+"_message.csv";
          //  String fileName = "message_data.csv";
            String filePath = Constants.getFileDownloadPath()+"/" +fileName;
            
            String[] title = data.colNames.toArray(new String[]{});
            CSVUtil.appandListToCSVFile( filePath, title, data.getDataSet(), ",");
            return fileName;
            
        }
        

        public String getName() {
                return serverId+ sql;

        }

}
