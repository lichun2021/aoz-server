package com.camelgames.doomsdayserver.trans;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.AbortPolicy;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.google.api.GoogleAPI;

public class TranslateManager {

    public static TranslateManager instance = new TranslateManager();
    boolean valid = true;
    final int max_life_point = 10;
    int lifePoint = max_life_point;

    long lastInvalidTime = 0;
    ExecutorService executor;
    com.google.api.translate.Translate ggTranslator = com.google.api.translate.Translate.DEFAULT;
    long transBytes = 0;
    long lastUpdateTransBytesTime = 0;

    private TranslateManager() {

    }

    public void onBootstrap() {
        // 初始化

        boolean validConf = false;
        if (!StringUtil.isNullOrTrimEmpty(ConstantConfig.google_trans_referrer) && !StringUtil.isNullOrTrimEmpty(ConstantConfig.google_trans_key)) {
            GoogleAPI.setHttpReferrer(ConstantConfig.google_trans_referrer);
            GoogleAPI.setKey(ConstantConfig.google_trans_key);
            validConf = true;
        }

        if (!StringUtil.isNullOrTrimEmpty(ConstantConfig.microsoft_trans_client_id) && !StringUtil.isNullOrTrimEmpty(ConstantConfig.microsoft_trans_client_secret)) {
            com.memetix.mst.translate.Translate.setClientId(ConstantConfig.microsoft_trans_client_id);
            com.memetix.mst.translate.Translate.setClientSecret(ConstantConfig.microsoft_trans_client_secret);
            validConf = true;
        }
        executor = new ThreadPoolExecutor(Bootstrap.getTranslateThreadCount(), Bootstrap.getTranslateThreadCount(), 60L, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(1000), new AbortPolicy());
        GameStorageManager.getInstance().getDbTool().getJdbcTemplate().query("select long_value1 from system_conf where name='trans_bytes'", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    transBytes = rs.getLong("long_value1");
                } else {
                    GameStorageManager.getInstance().getMysqlStorageProvider().getDbTool().getJdbcTemplate().update("insert into system_conf (server_id, name, long_value1) value(?,?,?)",
                            new Object[] { ConstantConfig.server_id, "trans_bytes", 0 });
                }
                return null;
            }
        });
        Assertion.isTrue(validConf, "translate config error");
    }

    public void submit(TranslateEvent event) {
        RequestContext.addTransEvent(event);
    }

    public void updateTransBytes(int bytes) {
        transBytes += bytes;
        if (Time.nowLong() - lastUpdateTransBytesTime > 15 * 60 * 1000) {
            GameStorageManager.getInstance().getDbTool().getJdbcTemplate().update("update system_conf set long_value1 = ? where name = 'trans_bytes' and id>0", new Object[] { transBytes });
            lastUpdateTransBytesTime = Time.nowLong();
        }
    }

    public String doTranslate(String text, GameLanguage from, GameLanguage to) {
        if (!valid) {
            if (Time.nowLong() - lastInvalidTime > 15 * 60 * 1000) {
                valid = true;
                lifePoint = max_life_point;
            } else {
                return null;
            }
        }
        try {
            if (StringUtils.isEmpty(text)) {
                return text;
            } else {
                if (ConstantConfig.use_google_trans) {
                    // return ggTranslator.execute(text, from.google(),
                    // to.google());
                    return GoogleUrlTranslator.translate(text, from, to);
                } else {
                    return com.memetix.mst.translate.Translate.execute(text, from.microsoft(), to.microsoft());
                }
            }
        } catch (Exception exp) {
            lifePoint--;
            if (lifePoint < 0) {
                valid = false;
                lastInvalidTime = Time.nowLong();
            }
            LoggerService.error("tran", exp);
            return null;
        }

    }

    public void submitOnCommit(TranslateEvent event) {
        executor.submit(event);
    }

    public boolean isValid() {
        return valid;
    }

    public static void main(String[] argv) {
        try {
            String result = GoogleUrlTranslator
                    .translate(
                            "hello world, \n fuck you \n cómo el \n *+- Erbärmlicher Dreck Als Neuling hat man nicht den Hauch einer Chance sich aufzubauen. Man hat kein Schild was einen für ein paar Tage schützt um erstmal stärker zu werden. Ich wurde sofort nach spielstart angegriffen. Und das hat sich die ganze Zeit hingezogen. Nicht empfehlenswert. Habe es wieder deinstalliert. \n 中国人",
                            GameLanguage.en_US, GameLanguage.zh_CN);
            System.out.println(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
