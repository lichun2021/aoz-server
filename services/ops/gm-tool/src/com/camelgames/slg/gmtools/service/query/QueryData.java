package com.camelgames.slg.gmtools.service.query;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;

public class QueryData implements Serializable{
 
    private static final long serialVersionUID = 9004701122895910754L;
    public List<String> colNames;
    public List<List<String>> dataSet;

    public Map getMapData() {
        Map ret = new HashMap();
        ret.put(GMToolServerProtocol.data, dataSet);
        ret.put(GMToolServerProtocol.column, colNames);
        return ret;
    }

    public List<List<String>> getDataSet() {
        return dataSet;
    }

    public String getvalue(int row, String colName) {
       return getvalue(row, colName,null);

    }

    public String getvalue(int row, String colName, String defaultValue) {
        if (dataSet.size() < row + 1) {
            return defaultValue;
        }
        String value = null;
        List<String> values = dataSet.get(row);
        for (int i = 0; i < colNames.size(); i++) {
            if (StringUtils.equals(colName, colNames.get(i)) && values.size() > i) {
                value = values.get(i);
                break;
            }
        }
        if (StringUtils.isEmpty(value)) {
            value = defaultValue;
        }
        return value;

    }

    public List<Map<String, String>> getMapList() {
        List<Map<String, String>> resultList = new ArrayList<Map<String, String>>();
        if (dataSet == null) {
            return resultList;
        }
        for (int i = 0; i < dataSet.size(); i++) {
            Map<String, String> map = new HashMap<String, String>();
            for (int j = 0; j < colNames.size(); j++) {
                if (dataSet.get(i).size() > j) {
                    map.put(colNames.get(j), dataSet.get(i).get(j));
                } else {
                    map.put(colNames.get(j), "");
                }
            }
            resultList.add(map);

        }
        return resultList;

    }

    public int size() {
        return dataSet == null ? 0 : dataSet.size();
    }
}
