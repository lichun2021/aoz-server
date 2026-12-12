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
import org.springframework.jdbc.support.rowset.SqlRowSet;

import com.camelgames.slg.gmtools.bean.configs.ConstantsSql;
public class AozOverseasReportService {
    private JdbcTemplate reportJdbc;
    public static AozOverseasReportService instance;
    

    public AozOverseasReportService() {
        instance = this;
    }
    public int markeDailReportConunt(){
        String sqlString ="select count(1) from market_daily_report";
        SqlRowSet s=reportJdbc.queryForRowSet(sqlString);
        int count = 0;
        if(s.next()){
            count  = s.getInt("count(1)");
        }
        return count;
    }
    public List<Map> getSheet1EveryDayCost() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet1_everyCost;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("M", rs.getInt("M"));
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("media_source", rs.getString("media_source"));
                    ret.put("platform", rs.getString("platform"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("lv5", rs.getString("lv5"));
                    ret.put("lv5%", rs.getString("lv5%"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    
    public List<Map> getSheet1EveryDayCostTotal() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet1_everyCostTotal;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("lv5", rs.getString("lv5"));
                    ret.put("lv5Per", rs.getString("lv5Precent"));
                    ret.put("login_count", rs.getString("login_count"));
                    ret.put("lv5Rate", rs.getString("lv5Rate"));
                    ret.put("roi", rs.getString("roi"));
                    ret.put("payPre", rs.getString("payPre"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    
    public List<Map> getSheet1_1EveryDayCostTotal() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet1_1_everyCostTotal;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("lv5", rs.getString("lv5"));
                    ret.put("lv5Per", rs.getString("lv5Precent"));
                    ret.put("login_count", rs.getString("login_count"));
                    ret.put("lv5Rate", rs.getString("lv5Rate"));
                    ret.put("payPre", rs.getString("payPre"));
                    ret.put("roi", rs.getString("roi"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet1EveryDayCostTotalNext() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet1_everyCostNext;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date1", rs.getString("install_date"));
                    ret.put("media_source", rs.getString("media_source"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("install_date", rs.getString("platform"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("lv5", rs.getString("lv5"));
                    ret.put("lv5Per", rs.getString("lv5Per"));
                    ret.put("login_count", rs.getString("login_count"));
                    ret.put("lv5Rate", rs.getString("lv5Rate"));
                    ret.put("roi", rs.getString("roi"));
                    ret.put("payPre", rs.getString("payPre"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    
    public List<Map> getSheet1EveryDayCostTotalNext_faceBook() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.WAOOVERSEAS_QUERY_SHEET1_FACEBOOK;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date1", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("lv5", rs.getString("lv5"));
                    ret.put("lv5Per", rs.getString("lv5Precent"));
                    ret.put("login_count", rs.getString("login_count"));
                    ret.put("lv5Rate", rs.getString("lv5Rate"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet1EveryDayCostTotalNext_faceBook_agency() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.WAOOVERSEAS_QUERY_SHEET1_FACEBOOK_agency;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){//agency
                    Map ret = new HashMap();
                    ret.put("install_date1", rs.getString("install_date"));
                    ret.put("media_source", rs.getString("media_source"));
                    ret.put("agency", rs.getString("agency"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("agency", rs.getString("agency"));
                    ret.put("install_date", rs.getString("agency"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("lv5", rs.getString("lv5"));
                    ret.put("lv5Per", rs.getString("lv5Per"));
                    ret.put("login_count", rs.getString("login_count"));
                    ret.put("lv5Rate", rs.getString("lv5Rate"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet1EveryDayCostTotalNext_faceBook_agency_platform() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.WAOOVERSEAS_QUERY_SHEET1_FACEBOOK_agency_platform;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){//agency
                    Map ret = new HashMap();
                    ret.put("install_date1", rs.getString("install_date"));
                    ret.put("media_source", rs.getString("media_source"));
                    ret.put("agency", rs.getString("agency"));
                    ret.put("platform", rs.getString("platform"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("install_date", rs.getString("platform"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("lv5", rs.getString("lv5"));
                    ret.put("lv5Per", rs.getString("lv5Per"));
                    ret.put("login_count", rs.getString("login_count"));
                    ret.put("lv5Rate", rs.getString("lv5Rate"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    public List<Map> getSheet1EveryDayCostTotalplatform() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet1_everyCostNextTotalPlatform;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date1", rs.getString("install_date"));
                    ret.put("media_source", rs.getString("media_source"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("install_date", rs.getString("platform"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("lv5", rs.getString("lv5"));
                    ret.put("lv5Per", rs.getString("lv5Per"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    
    public List<Map> getSheet1_1_EveryDayCostTotalplatform() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet1_1_everyCostNextTotalPlatform;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date1", rs.getString("install_date"));
                    ret.put("media_source", rs.getString("media_source"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("install_date", rs.getString("platform"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("lv5", rs.getString("lv5"));
                    ret.put("lv5Per", rs.getString("lv5Per"));
                    ret.put("login_count", rs.getString("login_count"));
                    ret.put("lv5Rate", rs.getString("lv5Rate"));
                    ret.put("roi", rs.getString("roi"));
                    ret.put("payPre", rs.getString("payPre"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    
    public List<Map> getSheet1EveryDayCostTotalNextTotal() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet1_everyCostNextTotal;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date1", rs.getString("install_date"));
                    ret.put("install_date", rs.getString("media_source"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("lv5", rs.getString("lv5"));
                    ret.put("lv5Per", rs.getString("lv5Per"));
                    ret.put("login_count", rs.getString("login_count"));
                    ret.put("lv5Rate", rs.getString("lv5Rate"));
                    ret.put("roi", rs.getString("roi"));
                    ret.put("payPre", rs.getString("payPre"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    
    public List<Map> getSheet2Rio() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Roi_day1a", rs.getString("Roi_day1"));
                    ret.put("Roi_day2a", rs.getString("Roi_day2"));
                    ret.put("Roi_day3a", rs.getString("Roi_day3"));
                    ret.put("Roi_day4a", rs.getString("Roi_day4"));
                    ret.put("Roi_day5a", rs.getString("Roi_day5"));
                    ret.put("Roi_day6a", rs.getString("Roi_day6"));
                    ret.put("Roi_day7a", rs.getString("Roi_day7"));
                    ret.put("Roi_day14a", rs.getString("Roi_day14"));
                    ret.put("Roi_day20a", rs.getString("Roi_day20"));
                    ret.put("Roi_day30a", rs.getString("Roi_day30"));
                    ret.put("Roi_day45a", rs.getString("Roi_day45"));
                    ret.put("Roi_day60a", rs.getString("Roi_day60"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet2Rio_Android() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1_Android;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Roi_day1a", rs.getString("Roi_day1"));
                    ret.put("Roi_day2a", rs.getString("Roi_day2"));
                    ret.put("Roi_day3a", rs.getString("Roi_day3"));
                    ret.put("Roi_day4a", rs.getString("Roi_day4"));
                    ret.put("Roi_day5a", rs.getString("Roi_day5"));
                    ret.put("Roi_day6a", rs.getString("Roi_day6"));
                    ret.put("Roi_day7a", rs.getString("Roi_day7"));
                    ret.put("Roi_day14a", rs.getString("Roi_day14"));
                    ret.put("Roi_day20a", rs.getString("Roi_day20"));
                    ret.put("Roi_day30a", rs.getString("Roi_day30"));
                    ret.put("Roi_day45a", rs.getString("Roi_day45"));
                    ret.put("Roi_day60a", rs.getString("Roi_day60"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet2Rio_ios() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1_ios;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Roi_day1a", rs.getString("Roi_day1"));
                    ret.put("Roi_day2a", rs.getString("Roi_day2"));
                    ret.put("Roi_day3a", rs.getString("Roi_day3"));
                    ret.put("Roi_day4a", rs.getString("Roi_day4"));
                    ret.put("Roi_day5a", rs.getString("Roi_day5"));
                    ret.put("Roi_day6a", rs.getString("Roi_day6"));
                    ret.put("Roi_day7a", rs.getString("Roi_day7"));
                    ret.put("Roi_day14a", rs.getString("Roi_day14"));
                    ret.put("Roi_day20a", rs.getString("Roi_day20"));
                    ret.put("Roi_day30a", rs.getString("Roi_day30"));
                    ret.put("Roi_day45a", rs.getString("Roi_day45"));
                    ret.put("Roi_day60a", rs.getString("Roi_day60"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet2Rio_bigger() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1_bigger;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Roi_day1a", rs.getString("Roi_day1"));
                    ret.put("Roi_day2a", rs.getString("Roi_day2"));
                    ret.put("Roi_day3a", rs.getString("Roi_day3"));
                    ret.put("Roi_day4a", rs.getString("Roi_day4"));
                    ret.put("Roi_day5a", rs.getString("Roi_day5"));
                    ret.put("Roi_day6a", rs.getString("Roi_day6"));
                    ret.put("Roi_day7a", rs.getString("Roi_day7"));
                    ret.put("Roi_day14a", rs.getString("Roi_day14"));
                    ret.put("Roi_day20a", rs.getString("Roi_day20"));
                    ret.put("Roi_day30a", rs.getString("Roi_day30"));
                    ret.put("Roi_day45a", rs.getString("Roi_day45"));
                    ret.put("Roi_day60a", rs.getString("Roi_day60"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet2Rio_bigger_Android() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1_bigger_Android;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Roi_day1a", rs.getString("Roi_day1"));
                    ret.put("Roi_day2a", rs.getString("Roi_day2"));
                    ret.put("Roi_day3a", rs.getString("Roi_day3"));
                    ret.put("Roi_day4a", rs.getString("Roi_day4"));
                    ret.put("Roi_day5a", rs.getString("Roi_day5"));
                    ret.put("Roi_day6a", rs.getString("Roi_day6"));
                    ret.put("Roi_day7a", rs.getString("Roi_day7"));
                    ret.put("Roi_day14a", rs.getString("Roi_day14"));
                    ret.put("Roi_day20a", rs.getString("Roi_day20"));
                    ret.put("Roi_day30a", rs.getString("Roi_day30"));
                    ret.put("Roi_day45a", rs.getString("Roi_day45"));
                    ret.put("Roi_day60a", rs.getString("Roi_day60"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet2Rio_bigger_ios() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1_bigger_ios;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Roi_day1a", rs.getString("Roi_day1"));
                    ret.put("Roi_day2a", rs.getString("Roi_day2"));
                    ret.put("Roi_day3a", rs.getString("Roi_day3"));
                    ret.put("Roi_day4a", rs.getString("Roi_day4"));
                    ret.put("Roi_day5a", rs.getString("Roi_day5"));
                    ret.put("Roi_day6a", rs.getString("Roi_day6"));
                    ret.put("Roi_day7a", rs.getString("Roi_day7"));
                    ret.put("Roi_day14a", rs.getString("Roi_day14"));
                    ret.put("Roi_day20a", rs.getString("Roi_day20"));
                    ret.put("Roi_day30a", rs.getString("Roi_day30"));
                    ret.put("Roi_day45a", rs.getString("Roi_day45"));
                    ret.put("Roi_day60a", rs.getString("Roi_day60"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet2Rev() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1_1;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Rev_day1a", rs.getString("Rev_day1"));
                    ret.put("Rev_day2a", rs.getString("Rev_day2"));
                    ret.put("Rev_day3a", rs.getString("Rev_day3"));
                    ret.put("Rev_day4a", rs.getString("Rev_day4"));
                    ret.put("Rev_day5a", rs.getString("Rev_day5"));
                    ret.put("Rev_day6a", rs.getString("Rev_day6"));
                    ret.put("Rev_day7a", rs.getString("Rev_day7"));
                    ret.put("Rev_day14a", rs.getString("Rev_day14"));
                    ret.put("Rev_day20a", rs.getString("Rev_day20"));
                    ret.put("Rev_day30a", rs.getString("Rev_day30"));
                    
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet2Rev_Android() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1_1_Android;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Rev_day1a", rs.getString("Rev_day1"));
                    ret.put("Rev_day2a", rs.getString("Rev_day2"));
                    ret.put("Rev_day3a", rs.getString("Rev_day3"));
                    ret.put("Rev_day4a", rs.getString("Rev_day4"));
                    ret.put("Rev_day5a", rs.getString("Rev_day5"));
                    ret.put("Rev_day6a", rs.getString("Rev_day6"));
                    ret.put("Rev_day7a", rs.getString("Rev_day7"));
                    ret.put("Rev_day14a", rs.getString("Rev_day14"));
                    ret.put("Rev_day20a", rs.getString("Rev_day20"));
                    ret.put("Rev_day30a", rs.getString("Rev_day30"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet2Rev_ios() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1_1_ios;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Rev_day1a", rs.getString("Rev_day1"));
                    ret.put("Rev_day2a", rs.getString("Rev_day2"));
                    ret.put("Rev_day3a", rs.getString("Rev_day3"));
                    ret.put("Rev_day4a", rs.getString("Rev_day4"));
                    ret.put("Rev_day5a", rs.getString("Rev_day5"));
                    ret.put("Rev_day6a", rs.getString("Rev_day6"));
                    ret.put("Rev_day7a", rs.getString("Rev_day7"));
                    ret.put("Rev_day14a", rs.getString("Rev_day14"));
                    ret.put("Rev_day20a", rs.getString("Rev_day20"));
                    ret.put("Rev_day30a", rs.getString("Rev_day30"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    
    
    public List<Map> getSheet2Rev_filtterMed() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1_1_filtterMed;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Rev_day1a", rs.getString("Rev_day1"));
                    ret.put("Rev_day2a", rs.getString("Rev_day2"));
                    ret.put("Rev_day3a", rs.getString("Rev_day3"));
                    ret.put("Rev_day4a", rs.getString("Rev_day4"));
                    ret.put("Rev_day5a", rs.getString("Rev_day5"));
                    ret.put("Rev_day6a", rs.getString("Rev_day6"));
                    ret.put("Rev_day7a", rs.getString("Rev_day7"));
                    ret.put("Rev_day14a", rs.getString("Rev_day14"));
                    ret.put("Rev_day20a", rs.getString("Rev_day20"));
                    ret.put("Rev_day30a", rs.getString("Rev_day30"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet2Rev_filtterMed_Android() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1_1_filtterMed_Android;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Rev_day1a", rs.getString("Rev_day1"));
                    ret.put("Rev_day2a", rs.getString("Rev_day2"));
                    ret.put("Rev_day3a", rs.getString("Rev_day3"));
                    ret.put("Rev_day4a", rs.getString("Rev_day4"));
                    ret.put("Rev_day5a", rs.getString("Rev_day5"));
                    ret.put("Rev_day6a", rs.getString("Rev_day6"));
                    ret.put("Rev_day7a", rs.getString("Rev_day7"));
                    ret.put("Rev_day14a", rs.getString("Rev_day14"));
                    ret.put("Rev_day20a", rs.getString("Rev_day20"));
                    ret.put("Rev_day30a", rs.getString("Rev_day30"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet2Rev_filtterMed_ios() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet2_Rio1_1_filtterMed_ios;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Rev_day1a", rs.getString("Rev_day1"));
                    ret.put("Rev_day2a", rs.getString("Rev_day2"));
                    ret.put("Rev_day3a", rs.getString("Rev_day3"));
                    ret.put("Rev_day4a", rs.getString("Rev_day4"));
                    ret.put("Rev_day5a", rs.getString("Rev_day5"));
                    ret.put("Rev_day6a", rs.getString("Rev_day6"));
                    ret.put("Rev_day7a", rs.getString("Rev_day7"));
                    ret.put("Rev_day14a", rs.getString("Rev_day14"));
                    ret.put("Rev_day20a", rs.getString("Rev_day20"));
                    ret.put("Rev_day30a", rs.getString("Rev_day30"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    
    public List getAlldates(){
        final List<String> result = new ArrayList<String>();
        String sqlString = ConstantsSql.waoOverSeas_query_getAllDate;
        List<String> dates = (List) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                   // Map ret = new HashMap();
                   // ret.put("install_date", rs.getString("install_date"));
                   // result.add(ret);
                    //String date = ;
                    result.add(rs.getString("install_date"));
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet3Rio() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet3_Rio1;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("M", rs.getString("M"));
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("total_cost", rs.getString("total_cost"));
                    ret.put("Rev_day1a", rs.getString("Rev_day1"));
                    ret.put("Rev_day2a", rs.getString("Rev_day2"));
                    ret.put("Rev_day3a", rs.getString("Rev_day3"));
                    ret.put("Rev_day5a", rs.getString("Rev_day5"));
                    ret.put("Rev_day7a", rs.getString("Rev_day7"));
                    ret.put("Rev_day14a", rs.getString("Rev_day14"));
                    ret.put("Rev_day20a", rs.getString("Rev_day20"));
                    ret.put("Rev_day30a", rs.getString("Rev_day30"));
                    result.add(ret);
                }
               
                return null;
            }
        });
        return result;
    }
    public List<Map> getSheet4ChannelCountryInstalls() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet4_channelCountryInstalls;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("country", rs.getString("country"));
                    ret.put("platform", rs.getString("platform"));
                    ret.put("media_source", rs.getString("media_source"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("install_date", rs.getString("install_date"));
                        result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    public List<Map> getSheet4ChannelCountryInstallsTotalCountry() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet4_channelCountryInstallsTotal;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("country", rs.getString("country"));
                    ret.put("installs", rs.getString("installs"));
                    ret.put("install_date", rs.getString("install_date"));
                        result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    public List<String> getSheet4getDates() {
        final List<String> result = new ArrayList<String>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet4_getAlldates;
        List<String> dates = (List<String>) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    /*Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    
                        result.add(ret);
                        */
                    result.add(rs.getString("install_date"));
                    }
                    
                   
                    return null;
                }
            });
        return result;
    }
    public List<Map> getSheet4ChannelCountryInstallsTotal() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.WAOOVERSEAS_QUERY_SHEET4_CHANNELCOUNTRYINSTALLSTOTAL_STRING;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("country", rs.getString("country"));
                    ret.put("platform", rs.getString("platform"));
                    ret.put("media_source", rs.getString("media_source"));
                    ret.put("totalDaySInstalls", rs.getString("totalDaySInstalls"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    public List<Map> getSheet4ChannelCountryInstallsTotalFinsh() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet4_channelCountryInstallsTotalFinsh;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("country", rs.getString("country"));
                    ret.put("installs", rs.getString("SUM(a.installs)"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    public List<Map> getSheet5dataOrigin() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet5_dateOrigin;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("totalInstalls", rs.getString("totalInstalls"));
                    ret.put("platform", rs.getString("t.platform"));
                    ret.put("country_tier", rs.getString("country_tier"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    
    public List<Map> getSheet5dataOriginTotal() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet5_total;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("totalInstalls", rs.getString("totalInstalls"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    
    public List<Map> getSheet5dataOriginResult() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet5_result;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("totalInstalls", rs.getString("totalInstalls"));
                    ret.put("totalInstalls_a", rs.getString("totalInstalls_a"));
                    ret.put("country_tier", rs.getString("country_tier"));
                    ret.put("installsOFP", rs.getString("installsOFP"));
                    ret.put("platform", rs.getString("platform"));
                    ret.put("totalInstalls_b", rs.getString("totalInstalls_b"));
                    ret.put("installsOfPlatform", rs.getString("installsOfPlatform"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    
    public List<String> getSheet5dataOriginResultDates() {
        final List<String> result = new ArrayList<String>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet5_dates;
        List<String> ret = (List) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                  
                    result.add(rs.getString("install_date"));
                    }
                   
                    return null;
                }
            });
        return result;
    }
    
    public List<Map> getSheet5__1Tier() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet5_1Tier;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("totalLv5", rs.getString("totalLv5"));
                    ret.put("country_tier", rs.getString("country_tier"));
                    ret.put("totalLv5Total", rs.getString("totalLv5Total"));
                    ret.put("lv5Pre", rs.getString("lv5Pre"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    public List<Map> getSheet5__1Day() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet5_1Day;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("totalLv5", rs.getString("totalLv5"));
                    ret.put("lv5Pre", rs.getString("lv5Pre"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    public List<Map> getSheet5__1PlatForm() {
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.waoOverseas_query_sheet5_1PlatForm;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("install_date", rs.getString("install_date"));
                    ret.put("totalLv5Day", rs.getString("totalLv5Day"));
                    ret.put("totalLv5Platfrom", rs.getString("totalLv5Platfrom"));
                    ret.put("country_tier", rs.getString("country_tier"));
                    ret.put("platform", rs.getString("platform"));
                    ret.put("lv5Pre", rs.getString("lv5Pre"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    
    /**
     * wao海外日报月份
     * @return
     */
    
    public List<Map> getWaoSeasMonth(){
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.WAOOVERSEAS_QUERY_MOUNTH_STRING;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("media_source1", rs.getString("media_source"));
                    ret.put("partner", rs.getString("partner"));
                    ret.put("platform", rs.getString("platform"));
                    ret.put("utc8_install_ym", rs.getString("utc8_install_ym"));
                    ret.put("m0Pre", rs.getString("m0Pre"));
                    ret.put("m1Pre", rs.getString("m1Pre"));
                    ret.put("m2Pre", rs.getString("m2Pre"));
                    ret.put("m3Pre", rs.getString("m3Pre"));
                    ret.put("m4Pre", rs.getString("m4Pre"));
                    ret.put("m5Pre", rs.getString("m5Pre"));
                    ret.put("m6Pre", rs.getString("m6Pre"));
                    ret.put("m7Pre", rs.getString("m7Pre"));
                    ret.put("m8Pre", rs.getString("m8Pre"));
                    ret.put("m9Pre", rs.getString("m9Pre"));
                    ret.put("m10Pre", rs.getString("m10Pre"));
                    ret.put("media_source", rs.getString("utc8_install_ym"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    } 
    
    public List<Map> getWaoSeasMonthG(){
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.WAOOVERSEAS_QUERY_MOUNTH_STRINGGROUPBY;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("media_source1", rs.getString("media_source"));
                    ret.put("platform", rs.getString("platform"));
                    ret.put("utc8_install_ym", rs.getString("utc8_install_ym"));
                    ret.put("cost", rs.getString("cost"));
                    ret.put("m0Pre", rs.getString("m0Pre"));
                    ret.put("m1Pre", rs.getString("m1Pre"));
                    ret.put("m2Pre", rs.getString("m2Pre"));
                    ret.put("m3Pre", rs.getString("m3Pre"));
                    ret.put("m4Pre", rs.getString("m4Pre"));
                    ret.put("m5Pre", rs.getString("m5Pre"));
                    ret.put("m6Pre", rs.getString("m6Pre"));
                    ret.put("m7Pre", rs.getString("m7Pre"));
                    ret.put("m8Pre", rs.getString("m8Pre"));
                    ret.put("m9Pre", rs.getString("m9Pre"));
                    ret.put("m10Pre", rs.getString("m10Pre"));
                    ret.put("media_source", rs.getString("utc8_install_ym"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    } 
    public List<Map> getWaoSeasMonthTotal(){
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.WAOOVERSEAS_QUERY_MOUNTH_STRING_Total;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("media_source", rs.getString("media_source"));
                    ret.put("cost", rs.getString("cost"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    } 
    
    
    public List<Map> getWaoSeasMonthPlatformTotal(){
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.WAOOVERSEAS_QUERY_MOUNTH_STRING_PLATFORM_Total;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("media_source1", rs.getString("media_source"));
                    ret.put("cost", rs.getString("cost"));
                    ret.put("platform", rs.getString("platform"));
                    ret.put("media_source", rs.getString("platform"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    } 
    public List<Map> getWaoSeasMonthSort(){
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.WAOOVERSEAS_QUERY_MOUNTH_STRINGORDERBY;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("media_source", rs.getString("media_source"));
                    ret.put("platform", rs.getString("platform"));
                    ret.put("utc8_install_ym", rs.getString("utc8_install_ym"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    
    public List<Map> getWaoSeasMonthGSHEET2(){
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.WAOOVERSEAS_QUERY_MOUNTH_STRING_Total_SHEET2;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("media_source", rs.getString("media_source"));
                    ret.put("cost", rs.getString("cost"));
                    ret.put("m0Pre", rs.getString("m0Pre"));
                    ret.put("m1Pre", rs.getString("m1Pre"));
                    ret.put("m2Pre", rs.getString("m2Pre"));
                    ret.put("m3Pre", rs.getString("m3Pre"));
                    ret.put("m4Pre", rs.getString("m4Pre"));
                    ret.put("m5Pre", rs.getString("m5Pre"));
                    ret.put("m6Pre", rs.getString("m6Pre"));
                    ret.put("m7Pre", rs.getString("m7Pre"));
                    ret.put("m8Pre", rs.getString("m8Pre"));
                    ret.put("m9Pre", rs.getString("m9Pre"));
                    ret.put("m10Pre", rs.getString("m10Pre"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    
    public List<Map> getWaoSeasMonthGPSHEET2(){
        final List<Map> result = new ArrayList<Map>();
        String sqlString = ConstantsSql.WAOOVERSEAS_QUERY_MOUNTH_STRING_PLATFORM_Total_SHEET2;
        Map ret = (Map) reportJdbc.query(sqlString, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map ret = new HashMap();
                    ret.put("media_source1", rs.getString("media_source"));
                    ret.put("platform", rs.getString("platform"));
                    ret.put("media_source", rs.getString("platform"));
                    ret.put("cost", rs.getString("cost"));
                    ret.put("m0Pre", rs.getString("m0Pre"));
                    ret.put("m1Pre", rs.getString("m1Pre"));
                    ret.put("m2Pre", rs.getString("m2Pre"));
                    ret.put("m3Pre", rs.getString("m3Pre"));
                    ret.put("m4Pre", rs.getString("m4Pre"));
                    ret.put("m5Pre", rs.getString("m5Pre"));
                    ret.put("m6Pre", rs.getString("m6Pre"));
                    ret.put("m7Pre", rs.getString("m7Pre"));
                    ret.put("m8Pre", rs.getString("m8Pre"));
                    ret.put("m9Pre", rs.getString("m9Pre"));
                    ret.put("m10Pre", rs.getString("m10Pre"));
                    result.add(ret);
                    }
                   
                    return null;
                }
            });
        return result;
    }
    
    public JdbcTemplate getReportJdbc() {
        return reportJdbc;
    }

    public void setReportJdbc(JdbcTemplate reportJdbc) {
        this.reportJdbc = reportJdbc;
    }
}
