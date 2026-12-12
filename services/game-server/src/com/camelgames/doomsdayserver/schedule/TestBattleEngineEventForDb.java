package com.camelgames.doomsdayserver.schedule;

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

/**
 * 检查战斗引擎的事件
 * 
 * @author ocean
 *
 */
public class TestBattleEngineEventForDb extends ScheduleEvent {

    public static TestBattleEngineEventForDb currentInstance = null;

    private long startTime;
    private long endTime;
    private boolean finish;
    private boolean findProblem;
    private int currentProcessCount; //当前处理数目
    private int maxCount; //数据库取记录上限
    private int totalProcessCount; //数据库实际记录条数上限
    private String fileName;
    private String errorMsg;


    public TestBattleEngineEventForDb(int maxCount) {
        super(0);
        this.maxCount = maxCount;
        this.finish = false;
        findProblem = false;
    }

    public String getStatusString() {
        if (!finish) {
            return "任务正在执行,已经运行:" + (Time.nowLong() - startTime) + "毫秒!总任务数:" + totalProcessCount + " 已经完成任务:" + currentProcessCount + " 日志文件:" + fileName;
        } else {
            StringBuilder sb = new StringBuilder("任务已经结束!运行时间:").append(endTime - startTime).append("毫秒!总任务数:").append(totalProcessCount);
            if (findProblem) {
                sb.append("发现问题，错误描述是:").append(errorMsg);
            } else {
                sb.append("没有发现问题！").append("日志文件:").append(fileName);
            }
            return sb.toString();
        }
    }

    @Override
    public void exec() {
        currentInstance = this;
        startTime = System.currentTimeMillis();
        this.fileName = "test_db_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date(startTime)) + ".txt";
        errorMsg = null;
        try {
            clearFile(fileName);
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<BattleReport> reports = dbTool.getList("select * from battle_report order by id desc limit " + maxCount, new Object[] {}, BattleReport.class);
            this.totalProcessCount = reports.size();
            this.currentProcessCount = 0;
            for (BattleReport r : reports) {
                try {
                    RPCBattleFight.Request battleRequest = TestHandler.transferBase64BattleData(Base64.getEncoder().encodeToString(r.getData()));
                    long s1 = Time.nowLong();
                    RPCBattleFight.Response luaBattleResponse = null;
                    try {
                        luaBattleResponse = BattleService.instance.getEngineWrapper().processFightRequest(battleRequest);
                    } catch (Exception e) {
                        LoggerService.error("process battle error!", e);
                        errorMsg = "Lua版本战斗计算失败!id=" + r.getId();
                        this.findProblem = true;
                        break;
                    }

                    long s2 = Time.nowLong();
                    RPCBattleFight.Response javaBattleResponse = null;
                    try {
                        javaBattleResponse = JavaBattleEngineWrapper.processFightRequest(battleRequest);
                    } catch (Exception e) {
                        LoggerService.error("process battle java engine version error!", e);
                        this.findProblem = true;
                        this.errorMsg = "Java版本战斗计算失败!" + r.getId();
                        break;
                    }
                    long s3 = Time.nowLong();

                    String result = TestHandler.compareBattleResult(luaBattleResponse, javaBattleResponse);
                    if (result != null) {
                        this.errorMsg = "发现不同!id=" + r.getId();
                        this.findProblem = true;
                        break;
                    }
                    appendLineToFile(this.fileName, r.getId() + "\t" + (s2 - s1) + "\t" + (s3 - s2));

                } catch (Exception e) {
                    LoggerService.error("处理出现异常", e);
                    this.errorMsg = "处理的时候出现异常!id=" + r.getId();
                    this.findProblem = true;
                    break;
                }
                this.currentProcessCount++;
            }
        } catch (Exception e) {
            LoggerService.error("处理出现异常", e);
            this.errorMsg = "出现异常，请检查日志";
            this.findProblem = true;
        }
        this.finish = true;
        this.endTime = Time.nowLong();
        if (this.errorMsg != null) {
            try {
                appendLineToFile(this.fileName, this.errorMsg);
            } catch (Exception e) {
                LoggerService.error("记录文件出现异常", e);
            }
        }
    }

    public boolean isFinish() {
        return finish;
    }

    private void clearFile(String fileName) throws IOException {
        FileWriter fw = new FileWriter(fileName);
        fw.close();
    }

    private void appendLineToFile(String fileName, String line) throws IOException {
        FileWriter fw = new FileWriter(fileName, true);
        fw.write(line + "\n");
        fw.flush();
        fw.close();
    }

}
