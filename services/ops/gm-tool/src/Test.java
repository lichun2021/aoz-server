import static org.junit.Assert.*;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

import javax.xml.bind.DatatypeConverter;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.storage.Entry;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;

import commontools.FileUtil;
import commontools.ReportCommon;
import commontools.StringTool;
public class Test {
    public static void main(String[] args) throws IOException, ParseException {
//        for(int i = 281;i<=300;i++){
//            String sql  = "INSERT INTO `activity`.`server_bind_email` (`server_id`, `bind_email`) VALUES ('"+i+"','172.31.29.164:9301');";
//            System.out.println(sql);
//        }
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("1,2,4,5,");
        stringBuilder.append("7,4,54,46");
        String string = "";
        System.out.println(stringBuilder.substring(stringBuilder.toString().length()-1,stringBuilder.toString().length()));
        if(",".equals(stringBuilder.substring(stringBuilder.toString().length()-1,stringBuilder.toString().length()))){
            string =  stringBuilder.substring(0,stringBuilder.toString().length()-1);
        }else{
            string =stringBuilder.toString();
        }
        System.err.println(string);
        
        
     }
    
   
}

