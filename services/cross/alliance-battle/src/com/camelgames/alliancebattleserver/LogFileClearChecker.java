package com.camelgames.alliancebattleserver;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import com.camelgames.Assertion;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.FileConfig;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class LogFileClearChecker {
    static private List<String> checkDir;
    static private List<String> checkFileApp;
    static private List<String> valid_app = Lists.newArrayList("log", ".request");

    public void startClear(List<String> dirList, List<String> fileApps) {
        checkDir = dirList;
        checkFileApp = fileApps;

        for (String app : fileApps) {
            Assertion.isTrue(valid_app.contains(app), "clear log app invalid %s, valid:%s", app, JsonUtils.toString(valid_app));
        }

        new ClearTask().start();
    }

    /**
     * 删除过时的日志文件
     * **/

    private int removeFileByTime(List<String> checkDirList, int shelfLife) {

        int fileCount = 0;
        File temp = null;
        File logDir = null;
        File[] list = null;
        if (checkDirList == null || checkDirList.size() <= 0) {
            return fileCount;
        }
        List<String> subDirList = new ArrayList<String>();
        for (String dirname : checkDirList) {
            temp = new File(dirname);
            if (temp.exists()) {
                logDir = new File(temp.getAbsolutePath());
                list = logDir.listFiles();
                for (File file : list) {
                    String thisFileName = file.getName();
                    if (file.isDirectory()) {
                        subDirList.add(file.getPath());
                        continue;
                    } else {
                        boolean isDelete = false;
                        if (checkFileApp != null) {
                            for (String app : checkFileApp) {
                                if (thisFileName.contains(app.trim())) {
                                    isDelete = true;
                                    break;
                                }

                            }
                        } else {
                            isDelete = true;
                        }

                        if (isDelete && file.lastModified() < getDayBeforeThisDay(new Date(), 0 - Math.abs(shelfLife)).getTime()) {

                            fileCount = fileCount + 1;
                            file.delete();
                        }
                    }
                }

            }
        }
        subDirList = null;
        fileCount = fileCount + removeFileByTime(subDirList, shelfLife);
        return fileCount;

    }

    private Date getDayBeforeThisDay(Date date, int days) {

        GregorianCalendar gc = (GregorianCalendar) Calendar.getInstance();
        gc.setTime(date);
        gc.add(Calendar.DATE, days);
        return gc.getTime();
    }

    private class ClearTask extends Thread {

        TimerTask task = new TimerTask() {
            public void run() {
                try {
                    /*
                     * Calendar calendar = Calendar.getInstance(); int time = calendar.get(Calendar.HOUR_OF_DAY);
                     * 
                     * if(time>2 ){ return; }
                     */

                    // 每周6 ,周日 ,周1 不能执行
                    List<Integer> weekDay = Lists.newArrayList(Calendar.MONDAY, Calendar.SATURDAY, Calendar.SUNDAY);
                    int currentWeekIndex = Time.calendar(Time.nowLong()).get(Calendar.DAY_OF_WEEK);
                    if (weekDay.contains(currentWeekIndex)) {
                        return;
                    }

                    int ShelfLifeInt = 14;
                    try {
                        FileConfig config = (FileConfig) ApplicationBeanFactory.getBean("systemConfig");
                        String days = config.getProperty("file_log_backup_days");
                        ShelfLifeInt = Integer.parseInt(days);
                    } catch (Exception e) {

                    }
                    int count = removeFileByTime(checkDir, ShelfLifeInt);
                    System.out.println("remove log file count(" + count + ")");
                    // LoggerService.debug("remove log file count({})", count);
                } catch (Exception e) {
                    LoggerService.debug("clear log file error.", e);
                }
            }
        };

        public void run() {
            Timer timer = new Timer();
            timer.schedule(task, 0, 12 * 60 * 60 * 1000);

        }
    }

}
