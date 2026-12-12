package com.camelgames.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggerService {

    static private Logger log = LoggerFactory.getLogger("com.camelgames.framework");

    public static void debug(String string, Object... params) {
        log.debug(string, params);
    }

    public static void trace(String string, Object... params) {
        log.trace(string, params);
    }

    public static void info(String string, Object... params) {
        log.info(string, params);
    }

    public static void error(String string, Object... params) {
        log.error(string, params);
    }

    public static void error(String string, Exception exception) {
        log.error(string, exception);
    }

    public static void performanceLog(String string, Object... params) {
        log.trace(string, params);
    }

    public static void logUpdateSql(String string, Object... params) {
        log.info(string, params);
    }
}
