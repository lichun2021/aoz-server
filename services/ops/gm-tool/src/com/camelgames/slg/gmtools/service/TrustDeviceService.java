package com.camelgames.slg.gmtools.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.TrustDevice;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.tools.MD5;

public class TrustDeviceService {
    public static TrustDeviceService instance;
    private String trustSalt;

    public TrustDeviceService() {
        instance = this;
    }

    public String getTrustSalt() {
        return trustSalt;
    }

    public void setTrustSalt(String trustSalt) {
        this.trustSalt = trustSalt;
    }

    public static String computePasswordMd5(String password, String salt) {
        StringBuilder sb = new StringBuilder();
        if (password == null) {
            sb.append(salt);
        } else {
            int len = Math.min(password.length(), salt.length());
            for (int i = 0; i < len; ++i) {
                sb.append(password.charAt(i));
                sb.append(salt.charAt(i));
            }
            if (len < password.length()) {
                sb.append(password.substring(len));
            } else if (len < salt.length()) {
                sb.append(salt.substring(len));
            }
        }
        return MD5.Encoder(sb.toString());
    }

    public List<TrustDevice> getTrustDeviceList(int groupId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);

        List<TrustDevice> ret = (List<TrustDevice>) jdbc.query("select * from trust_device", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<TrustDevice> list = new ArrayList<TrustDevice>();
                while (rs.next()) {
                    TrustDevice trustDevice = new TrustDevice();
                    trustDevice.setDeviceId(rs.getString("device_id"));
                    trustDevice.setMd5(rs.getString("md5"));
                    trustDevice.setAuthorizeOperator(rs.getString("authorize_operator"));
                    trustDevice.setAuthorizeOperator(rs.getString("authorize_operator"));
                    list.add(trustDevice);
                }
                return list;
            }
        });
        return ret;
    }

    public void addTrustDevice(int groupId, String deviceId, String password,String operator,String deviceOwner) throws Exception {
        String md5 = computePasswordMd5(password, trustSalt);
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("insert trust_device(device_id, md5, authorize_operator,device_owner ) value(?,?,?,?)", new Object[] { deviceId, md5, operator, deviceOwner});
    }

    public void deleteTrustDevice(int groupId, String deviceId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("delete from trust_device where device_id=?", new Object[] { deviceId });
    }
    
//    public List<Map<String, String>> getUserTrustDeviceList(int groupId,int serverId,long uid) throws Exception{
//        final List<Map<String, String>>result=new ArrayList<Map<String,String>>();
//        JdbcTemplate jdbc = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, serverId);
//        String sql="select o.uid uid,o.date_id dateId,o.device_id deviceId,o.device_model deviceModel,o.login_count count,p.trust_device trustDevice from operate_device_log o left join user_device_pool p on o.device_id=p.trust_device where  uid=? and unix_timestamp(now())-unix_timestamp(CONCAT(date_id,''))<259200";
//        jdbc.query(sql,new Object[]{uid}, new ResultSetExtractor() {
//            @Override
//            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
//                while(rs.next()){
//                    Map<String, String>row=new HashMap<String, String>();
//                    row.put("uid", String.valueOf(rs.getLong("uid")));
//                    row.put("date_id", String.valueOf(rs.getInt("dateId")));
//                    row.put("device_id", rs.getString("deviceId"));
//                    row.put("device_model", rs.getString("deviceModel"));
//                    row.put("login_count", String.valueOf(rs.getInt("count")));
//                    row.put("trustDevice", String.valueOf(rs.getInt("trustDevice")));
//                    result.add(row);
//                }
//                return null;
//            }
//        });
//        
//        for (Map<String, String> map : result) {
//            boolean isTrust=null==map.get("trustDevice")?false:true;
//            map.put("trustDevice", String.valueOf(isTrust));
//        }
//        return result;
//    }
}
