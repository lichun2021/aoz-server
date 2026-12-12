package com.camelgames.robot.util;

import akka.actor.typed.ActorSystem;
import akka.actor.typed.javadsl.ActorContext;

public class LogTool {
    public static void log(ActorContext context, String format, Object... objs) {
        log(context.getLog(), format, objs);
    }

    public static void log(ActorSystem sys, String format, Object... objs) {
        log(sys.log(), format, objs);
    }

    private static void log(org.slf4j.Logger logger, String format, Object... objs) {
        String msg = "";
        try {
            for (int i = 0; i < objs.length; i++) {
                if (format.contains("{}")) {
                    format = format.replaceFirst("\\{\\}", String.valueOf(objs[i]));
                }
            }
            msg = format;
        } catch (Exception e) {
            msg = "error " + format;
        }
        logger.info(msg);
    }
}
