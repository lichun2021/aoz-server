package com.camelgames.activityserver.service;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.activityserver.GameError;
import com.camelgames.activityserver.bean.ActivationCode;
import com.camelgames.activityserver.bean.UserAccount;
import com.camelgames.activityserver.bean.UserActivationCode;
import com.camelgames.activityserver.configs.ActivationCodeTypeConf;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.LoggerService;

public class ActivationCodeService {
    public static ActivationCodeService instance;
    JdbcDBTool dbTool;

    public ActivationCodeService() {
        instance = this;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public boolean checkCodeValid(String code) {
        String regex = "^[a-zA-Z0-9]+$";
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(code);
        return m.find();
    }

    public void updateCode(ActivationCode codeBean) {
        dbTool.update(codeBean);
    }

    public ActivationCode getCode(String code) {
        List<ActivationCode> list = dbTool.findBy(ActivationCode.class, new String[] { "code" }, new Object[] { code });
        if (list == null || list.size() == 0) {
            return null;
        }
        return list.get(0);
    }

    public UserActivationCode getUserCode(long uid, ActivationCodeTypeConf codeConf) {
        List<UserActivationCode> list = dbTool.findBy(UserActivationCode.class, new String[] { "user_id", "serise" }, new Object[] { uid, codeConf.getSerise() });
        UserActivationCode retCode = null;
        if (list == null || list.size() == 0) {
            retCode = new UserActivationCode();
            retCode.setCodeType(codeConf.getCodeType());
            retCode.setSerise(codeConf.getSerise());
            retCode.setUserId(uid);
            retCode.setCount(0);
            dbTool.save(retCode);
        } else {
            retCode = list.get(0);
        }
        return retCode;
    }

    public void addUserCodeCount(UserActivationCode userCode, ActivationCode codeBean) {
        userCode.incrCount();
        userCode.setTime(System.currentTimeMillis());
        userCode.setCode(codeBean.getCode());
        dbTool.update(userCode);

    }

    public void useCode(ActivationCode codeBean) {
        codeBean.useCode();
        dbTool.update(codeBean);
    }

    public UserAccount getUserAccount(long userId) {
        UserAccount userAccount = (UserAccount) dbTool.getJdbcTemplate().query("select * from superking_sso.user_account where id=?", new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public UserAccount extractData(ResultSet rs) throws SQLException, DataAccessException {
                UserAccount user = null;
                if (rs.next()) {
                    user = new UserAccount();
                    user.processRow(rs);
                }
                return user;
            }
        });
        return userAccount;
    }
    /**
     * 插入电话号码，返回礼包码
     * */
    public String exchangeIOSGiftCode(String tel){
    	LoggerService.debug("=========>dbTool_calss:"+dbTool.getClass().getProtectionDomain());
    	String code=getIosGiftCode();
    	if(code==null){throw new GameError(2,"礼包码已经领完");}
    	int i=insertCodeAndCode(code, tel);
    	if(i!=1){throw new GameError(3,"该号码已经被使用");}
    	return code;
    }
    /**
     * 返回一个礼包码
     * */
    public String getIosGiftCode(){
    	LoggerService.debug("============>..............");
    	
    	String sql="select * from activity.activation_code where status=1 and code_type=205 and code not in (select code from activity.giftCode_phone) limit 1";
    	return (String)dbTool.getJdbcTemplate().query(sql, new ResultSetExtractor() {
			@Override
			public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
				if(rs.next()){
					return rs.getString("code");
				}
				return null;
			}
		});
    }
    
    /**
     * 插入礼包码及电话号码
     * @param code
     * 			礼包码
     * @param tel
     * 			手机号码
     * */
    public int insertCodeAndCode(final String code,final String tel){
    	String sql="insert into activity.giftCode_phone(code,tel) values(?,?)";
    	return dbTool.getJdbcTemplate().update(sql, new PreparedStatementSetter(){
			@Override
			public void setValues(PreparedStatement ps) throws SQLException {
				ps.setString(1, code);
				ps.setString(2, tel);
			}
    	});
    }
     
    
    
}
