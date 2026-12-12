package commontools;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.Resource;

import org.apache.commons.collections.CollectionUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import sun.swing.StringUIClientPropertyKey;

import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.superkingserver.utils.StringUtil;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Table;
import com.simba.athena.shaded.apache.commons.codec.binary.StringUtils;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "file:web/WEB-INF/spring_aws.xml" })
public class TestAoz {
    private static final int report_basic_everday_summarizing16 = 10242;// 在线时长用户数分布
    private static final int report_basic_everday_summarizing20 = 10295;

    @Autowired
    public CustomQueryService customQueryService;
    @Autowired
    public WorkingGroupManager workingGroupManager;
    @Autowired
    public CustomQueryConfigManager customQueryConfigManager;

    @Test
    public void test() throws Exception {
        String serverid = ReportCommon.getServerAllIds();
        Map map = customQueryService.query(report_basic_everday_summarizing16, serverid, new HashMap(), false);
        Map mapUidTal = customQueryService.query(report_basic_everday_summarizing20, serverid, new HashMap(), false);
        List<Map> listUidTalSum = (List<Map>) ReportCommon.sumAllServersToDate(mapUidTal, "date_id", "server_id");
        List<Map> result = (List<Map>) ReportCommon.getMapformat(map);
        List<Map> resultMost = Lists.newArrayList();
        List<String> date = Lists.newArrayList();
        List<List> dataList = (List) map.get("data");
        List<String> colunm = (List<String>) map.get("column");
        Map<String, List<List>> dataMerege = Maps.newHashMap();
        for (Map map2 : result) {
            String dateId = (String) map2.get("date_id");
            if (!date.contains(dateId)) {
                date.add(dateId);
            }
        }
        for(String dateNeed : date){
            List<List> dataTemp = Lists.newArrayList();
            for(List list : dataList){
                String dateString = (String) list.get(1);
                if(StringUtils.equals(dateNeed, dateString)){
                    dataTemp.add(list);
                }
            }
            dataMerege.put(dateNeed, dataTemp);
        }
        
       
        
        
        
        
        
      
        for (String dateIdString : date) {
            Map resultMostMap = new LinkedHashMap();
            for (Map map4 : result) {
                String dateMap = (String) map4.get("date_id");
                if (dateIdString.equals(dateMap)) {
                    
                    
                    int user30min = Integer.valueOf((String) map4.get("30min"));
                    int user30min_1h = Integer.valueOf((String) map4.get("30min-1h"));
                    int user1h_3h = Integer.valueOf((String) map4.get("1h-3h"));
                    int user3h_5h = Integer.valueOf((String) map4.get("3h-5h"));
                    int user5h_7h = Integer.valueOf((String) map4.get("5h-7h"));
                    int user7h_10h = Integer.valueOf((String) map4.get("7h-10h"));
                    int user10h_20h = Integer.valueOf((String) map4.get("10h-20h"));
                    int userOver20h = Integer.valueOf((String) map4.get("20h+"));
                    
                    
                    
                    
                    int user30minMap = (Integer) (resultMostMap.get("user30min") == null ? 0 : resultMostMap.get("user30min"));
                    int user30min_1hMap = (Integer) (resultMostMap.get("user30min_1h") == null ? 0 : resultMostMap.get("user30min_1h"));
                    int user1h_3hMap = (Integer) (resultMostMap.get("user1h_3h") == null ? 0 : resultMostMap.get("user1h_3h"));
                    int user3h_5hMap = (Integer) (resultMostMap.get("user3h_5h") == null ? 0 : resultMostMap.get("user3h_5h"));
                    int user5h_7hMap = (Integer) (resultMostMap.get("user5h_7h") == null ? 0 : resultMostMap.get("user5h_7h"));
                    int user7h_10hMap = (Integer) (resultMostMap.get("user7h_10h") == null ? 0 : resultMostMap.get("user7h_10h"));
                    int user10h_20hMap = (Integer) (resultMostMap.get("user10h_20h") == null ? 0 : resultMostMap.get("user10h_20h"));
                    int userOver20hMap = (Integer) (resultMostMap.get("userOver20h") == null ? 0 : resultMostMap.get("userOver20h"));
                    resultMostMap.put("date_id", dateMap);
                    resultMostMap.put("user30min", user30minMap += user30min);
                    resultMostMap.put("user30min_1h", user30min_1hMap += user30min_1h);
                    resultMostMap.put("user1h_3h", user1h_3hMap += user1h_3h);
                    resultMostMap.put("user3h_5h", user3h_5hMap += user3h_5h);
                    resultMostMap.put("user5h_7h", user5h_7hMap += user5h_7h);
                    resultMostMap.put("user7h_10h", user7h_10hMap += user7h_10h);
                    resultMostMap.put("user10h_20h", user10h_20hMap += user10h_20h);
                    resultMostMap.put("userOver20h", userOver20hMap += userOver20h);
                }
            }
            resultMost.add(resultMostMap);
        }
        System.out.println(resultMost.toString());
        for (Map<String, Object> map2 : resultMost) {
            String data2 = (String) map2.get("date_id");
            for (Map map3 : listUidTalSum) {
                String data3 = (String) map3.get("date_id");
                // int uid_total = (Long) (map3.get("uid_total"));
                int uid_total = Integer.parseInt(String.valueOf((map3.get("uid_total"))));
                if (data2.equals(data3)) {
                    for (Entry<String, Object> entry : map2.entrySet()) {
                        String key = entry.getKey();
                        if (!key.contains("date_id")) {
                            int value = (Integer) entry.getValue();
                            double resultPre = Double.valueOf(value) / Double.valueOf(uid_total);
                            map2.put(key, ReportCommon.getNumberPrecent((String.valueOf(resultPre))));
                        }

                    }
                }
            }
        }

    }
}
