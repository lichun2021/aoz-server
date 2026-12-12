package com.camelgames.doomsdayserver.schedule;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.tools.FileUtils;
import com.camelgames.tools.Time;

/**
 * 检查战斗引擎的事件
 * 
 * @author ocean
 *
 */
public class TestBattleEngineEventForFile extends ScheduleEvent {

    public static TestBattleEngineEventForFile currentInstance = null;

    private long startTime;
    private long endTime;
    private boolean finish;
    private boolean findProblem;
    private int currentProcessCount; //当前处理数目
    private int totalProcessCount; //需要处理的实际条数
    private String outputFileName = null;
    private String errorMsg;
    private String searchPath;


    public TestBattleEngineEventForFile(String searchPath) {
        super(0);
        this.finish = false;
        findProblem = false;
        this.searchPath = searchPath;
    }

    public TestBattleEngineEventForFile(String searchPath, String outputFileName) {
        super(0);
        this.finish = false;
        findProblem = false;
        this.searchPath = searchPath;
        this.outputFileName = outputFileName;
    }

    public String getStatusString() {
        if (!finish) {
            return "任务正在执行,已经运行:" + (Time.nowLong() - startTime) + "毫秒!总任务数:" + totalProcessCount + " 已经完成任务:" + currentProcessCount + " 日志文件:" + outputFileName;
        } else {
            StringBuilder sb = new StringBuilder("任务已经结束!运行时间:").append(endTime - startTime).append("毫秒!总任务数:").append(totalProcessCount);
            if (findProblem) {
                sb.append("发现问题，错误描述是:").append(errorMsg);
            } else {
                sb.append("没有发现问题！").append("日志文件:").append(outputFileName);
            }
            return sb.toString();
        }
    }

    private void doStatFileCount() {
        this.totalProcessCount = doStatFileCount(new File(this.searchPath));
    }

    private int doStatFileCount(File path) {
        File[] files = path.listFiles();
        int c = 0;
        for (File f : files) {
            if (!f.isDirectory() && f.getName().endsWith(".request")) {
                c++;
            }
        }
        for (File f : files) {
            if (f.isDirectory()) {
                c += doStatFileCount(f);
            }
        }
        return c;
    }

    private void doComparePath(File path) {
        File[] files = path.listFiles();

        for (File f : files) {
            if (f.isDirectory()) {
                doComparePath(f);
            }
        }
        
        for (File f: files) {
            if (!f.isDirectory() && f.getName().endsWith(".request")) {
                doCompareFile(f);
                if (this.findProblem) {
                    break;
                }
            }
        }
    }

    private void doCompareFile(File f) {
        try {
            String s = FileUtils.readAllText(f.getAbsolutePath());
            RPCBattleFight.Request battleRequest = TestHandler.transferBase64FileRequest(s);
            long s1 = Time.nowLong();
            RPCBattleFight.Response luaBattleResponse = null;
            try {
                luaBattleResponse = BattleService.instance.getEngineWrapper().processFightRequest(battleRequest);
            } catch (Exception e) {
                LoggerService.error("process battle error!", e);
                errorMsg = "Lua版本战斗计算失败!id=" + f.getAbsolutePath();
                this.findProblem = true;
                return;
            }
            long s2 = Time.nowLong();
            RPCBattleFight.Response javaBattleResponse = null;
            try {
                javaBattleResponse = JavaBattleEngineWrapper.processFightRequest(battleRequest);
            } catch (Exception e) {
                LoggerService.error("process battle java engine version error!", e);
                this.findProblem = true;
                this.errorMsg = "Java版本战斗计算失败!" + f.getAbsolutePath();

                return;
            }
            long s3 = Time.nowLong();

            String result = TestHandler.compareBattleResult(luaBattleResponse, javaBattleResponse);
            if (result != null) {
                this.errorMsg = "发现不同!id=" + f.getAbsolutePath();
                this.findProblem = true;
                return;
            }
            appendLineToFile(this.outputFileName, f.getAbsolutePath() + "\t" + (s2 - s1) + "\t" + (s3 - s2));
        } catch (Exception e) {
            LoggerService.error("process exception!", e);
            this.errorMsg = "出现异常，请检查日志";
            this.findProblem = true;
        }
        
        this.currentProcessCount++;
    }

    @Override
    public void exec() {
        currentInstance = this;
        startTime = System.currentTimeMillis();
        if (this.outputFileName == null) {
            this.outputFileName = "test_file_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date(startTime)) + ".txt";
        }
        errorMsg = null;
        try {
            clearFile(this.outputFileName);
            doStatFileCount();
            doComparePath(new File(this.searchPath));
        } catch (Exception e) {
            LoggerService.error("处理出现异常", e);
            this.errorMsg = "出现异常，请检查日志";
            this.findProblem = true;
        }
        this.finish = true;
        this.endTime = Time.nowLong();
        try {
            if (this.errorMsg != null) {
                appendLineToFile(this.outputFileName, this.errorMsg);
                appendLineToFile(this.outputFileName, "failed!");
            } else {
                appendLineToFile(this.outputFileName, "success finished!process count=" + this.currentProcessCount);
            }
        } catch (Exception e) {
            LoggerService.error("记录文件出现异常", e);
        }
    }

    public boolean isFinish() {
        return finish;
    }

    private void appendLineToFile(String fileName, String line) throws IOException {
        FileWriter fw = new FileWriter(fileName, true);
        fw.write(line + "\n");
        fw.flush();
        fw.close();
    }

    private void clearFile(String fileName) throws IOException {
        FileWriter fw = new FileWriter(fileName);
        fw.close();
    }

}
