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
import com.camelgames.slg.gmtools.bean.configs.ConstantsSql;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;

public class RewardService {
    public static RewardService instance;
    private JdbcTemplate jdbcTemplate;

    public RewardService() {
        instance = this;
    }

    public static RewardService getInstance() {
        return instance;
    }

    public static void setInstance(RewardService instance) {
        RewardService.instance = instance;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map> getCustomRewards() {
        List<Map> rewardRecords = (List<Map>) jdbcTemplate.query("select * from custom_reward", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> records = new ArrayList();
                while (rs.next()) {
                    Map record = new HashMap();
                    record.put("id", rs.getInt("id"));
                    record.put("name", rs.getString("name"));
                    record.put("rewards", rs.getString("rewards"));
                    records.add(record);
                }
                return records;
            }
        });
        return rewardRecords;
    }

    public void updateCustomRewards(int id, String name, String rewards) {
        jdbcTemplate.update("update custom_reward set name=?,rewards=? where id=?", new Object[] { name, rewards, id });

    }

    public void deleteCustomReward(int id) {
        jdbcTemplate.update("delete from custom_reward where id=" + id);
    }

    public void createCustomRewards(String name, String rewards) {
        jdbcTemplate.update("insert into custom_reward (name,rewards) values (?,?)", new Object[] { name, rewards });

    }
    
    
    public List<Map> getItemList() {
        return (List<Map>) jdbcTemplate.query("select * from item order by gid", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> infos = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();
                    info.put("gid", rs.getInt("gid"));
                    info.put(GMToolServerProtocol.name, rs.getString("name"));
                    info.put("type", rs.getString("type"));
                    info.put("level", rs.getString("level"));
                    infos.add(info);
                }
                return infos;
            }
        });
    }

    public void createItem(int gid,int type,String name, int level) {
      
            jdbcTemplate.update("insert into item (gid,type,name,level) values(?,?,?,?)", new Object[] { gid,type,name,level });

    }

    public void updateItem(int gid, int type,String name,int level) {
        jdbcTemplate.update("update item set type=?, name=?,level=? where gid=?", new Object[] { type, name,level, gid });

    }

    public void deleteItem(String gids) {

        jdbcTemplate.update("delete from item  where gid in (" + gids + ")", new Object[] {});

    }
    
    //巅峰故障补偿
    public int allianceCompensate(int groupId,long warId) throws Exception{
        JdbcTemplate jdbcWrite = WorkingGroupManager.instance.getAllianceWarDBTemplate(groupId);
        String sql="update cross_alliance_ext set  lose_count= if(lose_count-1>0, lose_count-1, 0), score=score+(select if(new_attack_score-old_attack_score>0, new_attack_score-old_attack_score, old_attack_score-new_attack_score) from alli_battle where id="+warId+")   where id in (  select if(new_attack_score>old_attack_score, defend_alliance_id, attack_alliance_id) from alli_battle where id="+warId+") and id>0";
        return jdbcWrite.update(sql);
    }
}
