package com.camelgames.slg.gmtools.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.notication.TickerNotice;

public class TickerNoticeService {

    public static TickerNoticeService instance = new TickerNoticeService();

    public List<TickerNotice> getNoticelist(int groupId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);

        List<TickerNotice> ret = (List<TickerNotice>) jdbc.query("select * from system_ticker_notice", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<TickerNotice> list = new ArrayList<TickerNotice>();
                while (rs.next()) {
                    TickerNotice item = new TickerNotice();
                    item.processRow(rs);
                    list.add(item);
                }
                return list;
            }
        });
        return ret;
    }

    public void addNotice(int groupId, int type, String content, int count, int interval, long startTime, long targetTime, String serverId, String channel) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        jdbc.update("insert system_ticker_notice(`type`, `content`, `count`, `interval`, `start_time`, `target_time`, `server_id`, `channel`) value (?,?,?,?,?,?,?,?)", new Object[] { type, content,
                count, interval, startTime, targetTime, serverId, channel });
    }

    public void updateNotice(int groupId, int id, int type, String content, int count, int interval, long startTime, long targetTime, String serverId, String channel) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        jdbc.update("update system_ticker_notice set `type`=?, `content`=?, `count`=?, `interval`=?, `start_time`=?, `target_time`=?, `server_id`=?, `channel`=? where `id`=?", new Object[] { type,
                content, count, interval, startTime, targetTime, serverId, channel, id });
    }

    public void deleteNotice(int groupId, int id) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        jdbc.update("delete from system_ticker_notice where id=?", new Object[] { id });
    }

}
