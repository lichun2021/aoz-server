package com.camelgames.slg.gmtools.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.Notice;

public class NoticeService {
    public static NoticeService instance = new NoticeService();

    public List<Notice> getNoticelist(int groupId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);

        List<Notice> ret = (List<Notice>) jdbc.query("select * from notice", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Notice> list = new ArrayList<Notice>();
                while (rs.next()) {
                    Notice item = new Notice();
                    item.setId(rs.getInt("id"));
                    item.setStatus(rs.getString("status"));
                    item.setTitle(rs.getString("title"));
                    item.setContent(rs.getString("content"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setChannelName(rs.getString("channel"));
                    item.setLabel(rs.getString("label"));
                    item.setZoneIdString(rs.getString("zone_ids"));
                    item.setMinVersion(rs.getString("min_version"));
                    item.setMaxVersion(rs.getString("max_version"));
                    list.add(item);
                }
                return list;
            }
        });
        return ret;
    }

    public void addNotice(int groupId, int status, String title, String content, int order, String channelName, String label, String zoneIdString,String minVersion,String maxVersion) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("insert notice(status, title, content, order_id, channel, label, zone_ids,min_version,max_version) value(?,?,?,?,?,?,?,?,?)", new Object[] { status, title, content, order, channelName, label, zoneIdString, minVersion, maxVersion});
    }

    public void updateNotice(int groupId, int id, int status, String title, String content, int order, String channelName, String label, String zoneIdString,String minVersion,String maxVersion) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("update notice set status=?, title=?, content=?, order_id=?, channel=?, label=?, zone_ids=?,min_version=?,max_version=? where id=?", new Object[] { status, title, content, order, channelName, label,
                zoneIdString, minVersion, maxVersion, id });
    }

    public void deleteNotice(int groupId, int id) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("delete from notice where id=?", new Object[] { id });
    }

}
