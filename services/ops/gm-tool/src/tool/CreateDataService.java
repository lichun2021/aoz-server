package tool;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import com.camelgames.slg.gmtools.bean.DataSourceImpl;

public class CreateDataService {
    private static JdbcTemplate jdbcTemplate;
    static{
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static void write(int queryId,String data) throws Exception{
        if(getJdbcTemplate().update("insert into gmtool_data(queryid,data) values(?,?)", new Object[]{queryId,data})<1){
            throw new Exception("数据插入出错");
        };
    }
    public static String read(int queryId){
        return (String)getJdbcTemplate().query("select data from gmtool_data where queryid=? order by id desc limit 1", new Object[]{queryId}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()){
                    return rs.getString("data");
                }
                return null;
            }
        });
    }
    
    private static JdbcTemplate getJdbcTemplate(){
        String url="jdbc:mysql://127.0.0.1:3306/test_data?useSSL=false&useUnicode=true&characterEncoding=utf-8";
        String user="bcf";
        String password="root";
        Connection con=null;
        try {
            con = DriverManager.getConnection(url,user, password);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        DataSource dataSource=new DataSourceImpl(con);
        return new JdbcTemplate(dataSource);
    }
}
