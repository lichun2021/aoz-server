package com.camelgames.tools;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import org.apache.log4j.Appender;
import org.apache.log4j.Category;
import org.apache.log4j.DailyRollingFileAppender;
import org.apache.log4j.Logger;
import org.apache.log4j.RollingFileAppender;
import org.apache.log4j.spi.LoggerRepository;


public class LoggerClear {
    private static List<String> LOG_NAMES_LIST;

    public void startClear() {
        new ClearTask().start();
    }

    /**
     * 删除过时的日志文件
     * **/
    private int removeLogFile(int shelfLife) {
        if (LOG_NAMES_LIST == null) {
            LOG_NAMES_LIST = new ArrayList<String>();
            Enumeration en = Logger.getRootLogger().getAllAppenders();
            findLogger(en);
            LoggerRepository lr = Logger.getRootLogger().getLoggerRepository();
            Enumeration cen = lr.getCurrentCategories();
            while (cen.hasMoreElements()) {
                Category c = (Category) cen.nextElement();
                en = c.getAllAppenders();
                findLogger(en);
            }

        }

        return removeFileByTime(LOG_NAMES_LIST, "log", shelfLife);

    }

    private void findLogger(Enumeration en) {
        while (en.hasMoreElements()) {
            Appender appender = null;
            appender = (Appender) en.nextElement();
            if (appender instanceof RollingFileAppender) {
                String name = ((RollingFileAppender) appender).getFile();
                if (name.contains("\\")) {
                    name = name.replaceAll("\\\\", "/");
                }
                String dir = "./";
                if (name.indexOf("/") >= 0) {
                    dir = name.substring(0, name.lastIndexOf("/") + 1);
                }
                boolean exists = false;
                for (String dirname : LOG_NAMES_LIST) {
                    if (dirname.equals(dir)) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    LOG_NAMES_LIST.add(dir);
                }
            } else if (appender instanceof DailyRollingFileAppender) {
                String name = ((DailyRollingFileAppender) appender).getFile();
                String dir = "./";
                if (name.contains("\\")) {
                    name = name.replaceAll("\\\\", "/");
                }
                if (name.indexOf("/") >= 0) {
                    dir = name.substring(0, name.lastIndexOf("/") + 1);
                }
                boolean exists = false;
                for (String dirname : LOG_NAMES_LIST) {
                    if (dirname.equals(dir)) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    LOG_NAMES_LIST.add(dir);
                }
            }
        }
    }

    private int removeFileByTime(List<String> dirList, String keyWord, int shelfLife) {

        int fileCount = 0;
        File temp = null;
        File logDir = null;
        File[] list = null;
        if (dirList == null || dirList.size() <= 0) {
            return fileCount;
        }
        List<String> subDirList = new ArrayList<String>();
        for (String dirname : dirList) {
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
                        if (keyWord != null && !keyWord.trim().equals("")) {
                            if (thisFileName.contains(keyWord)) {
                                isDelete = true;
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
        fileCount = fileCount + removeFileByTime(subDirList, keyWord, shelfLife);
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
                     * Calendar calendar = Calendar.getInstance(); int time =
                     * calendar.get(Calendar.HOUR_OF_DAY);
                     * 
                     * if(time>2 ){ return; }
                     */

                    int ShelfLifeInt = 7;
                    try {
                        FileConfig config = (FileConfig) ApplicationBeanFactory.getBean("systemConfig");
                        String days = config.getProperty("log_backup_days");
                        ShelfLifeInt = Integer.parseInt(days);
                    } catch (Exception e) {

                    }
                    int count = removeLogFile(ShelfLifeInt);
                    System.out.println("remove log file count(" + count + ")");
                    // LoggerService.debug("remove log file count({})", count);
                } catch (Exception e) {
                    LoggerService.debug("clear log file error.", e);
                }
            }
        };

        public void run() {
            Timer timer = new Timer();
            timer.schedule(task, 30 * 60 * 1000, 12 * 60 * 60 * 1000);

        }
    }

}
