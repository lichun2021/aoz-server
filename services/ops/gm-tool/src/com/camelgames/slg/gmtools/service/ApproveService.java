package com.camelgames.slg.gmtools.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.bean.approvesubject.ApproveSubject;
import com.camelgames.slg.gmtools.bean.configs.ConstantsSql;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.tools.JsonUtils;

public class ApproveService {
    public static ApproveService instance;
    JdbcTemplate jdbcTemplate;

    List<ApproveSubject> allSubjects;

    public ApproveService() {
        instance = this;
    }

    public void loadApproveWork() {
        allSubjects = new ArrayList<ApproveSubject>();
        jdbcTemplate.query("select id, apply_user, approve_user,apply_time,approve_time,type,working_group_id,status,title,data from approve_subject", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    int applyUserId = rs.getInt("apply_user");
                    int approveUserId = rs.getInt("approve_user");
                    long applyTime = rs.getLong("apply_time");
                    long approveTime = rs.getLong("approve_time");
                    String type = rs.getString("type");
                    int workingGroupId = rs.getInt("working_group_id");
                    int status = rs.getInt("status");
                    String title = rs.getString("title");
                    String data = rs.getString("data");
                    ApproveSubject approveSubject = new ApproveSubject();
                    approveSubject.setId(id);
                    approveSubject.setApplyUserId(applyUserId);
                    approveSubject.setApproveUserId(approveUserId);
                    approveSubject.setApplyTime(applyTime);
                    approveSubject.setApproveTime(approveTime);
                    approveSubject.setType(type);
                    approveSubject.setWorkingGroupId(workingGroupId);
                    approveSubject.setStatus(status);
                    approveSubject.setTitle(title);
                    approveSubject.setDataStr(data);
                    allSubjects.add(approveSubject);
                }
                return allSubjects;
            }
        });
    }
    
    public List<Map> getApproveSubjectViews(int status,long beginTime,long endTime){
       List<Map> views = new ArrayList();
       for(ApproveSubject approveSubject:allSubjects){
           if(approveSubject.getStatus() ==  status && approveSubject.getApplyTime() > beginTime && approveSubject.getApplyTime() < endTime){
               views.add(approveSubject.getData());
           }
       }
       return views;
    }

    public String getMailSubjectJsonById(int applyUserId, long commitTime, String type, int workingGroupId, String title, int status) {
        return "";
    }

    public void createApproveSubject(int applyUserId, long applyTime, String type, int workingGroupId, String title, int status, int detailId) {
        jdbcTemplate.update("insert into approve_subject (`apply_user`, `apply_time`, `type`, `working_group_id`, `status`,  `title`, `detail_id` ) " + "value (?,?,?,?,?,?,?)", new Object[] {
                applyUserId, applyTime, type, workingGroupId, status, title, detailId });
    }

    public int insertApproveSubjectDetail(String type, String subjectJson) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatementInsert = null;
        PreparedStatement preparedStatementQuery = null;
        int index = -1;
        try {
            connection = jdbcTemplate.getDataSource().getConnection();
            connection.setAutoCommit(false);
            String insertSql = "insert into approve_subject_detail (type,data) value (?,?)";
            preparedStatementInsert = connection.prepareStatement(insertSql);
            preparedStatementInsert.setString(1, type);
            preparedStatementInsert.setString(2, subjectJson);
            preparedStatementInsert.executeUpdate();
            preparedStatementQuery = connection.prepareStatement(ConstantsSql.get_last_insert_id);
            ResultSet rs = preparedStatementQuery.executeQuery();
            rs.next();
            index = rs.getInt(1);

        } catch (SQLException e) {
            LoggerService.logError("insert approve subject detail fail", e);
            connection.rollback();
        } finally {
            if (preparedStatementInsert != null) {
                preparedStatementInsert.close();
            }
            if (preparedStatementQuery != null) {
                preparedStatementQuery.close();
            }
            if (connection != null) {
                connection.setAutoCommit(true);
                connection.close();
            }
        }
        return index;
    }

    public  JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public  void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
}
