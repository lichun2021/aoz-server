package com.camelgames.slg.gmtools.thread;

import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.MailService;

public class CheckScheduleTimeMailEvent extends TransactionScheduleEvent {

    public CheckScheduleTimeMailEvent() {

    }

    @Override
    public Object exec() {

        try {
            LoggerService.debug("CheckScheduleTimeMailEvent start "+Constants.isMainManager());

            if (Constants.isMainManager()) {

                LoggerService.debug("CheckScheduleTimeMail start");
                MailService.instance.checkAndSendScheduleTimeMail();
                LoggerService.debug("CheckScheduleTimeMail end");

            }
           
        } catch (Exception e) {
            lastError = e;
            LoggerService.logError("end CheckScheduleTimeMail error......", e);
        } finally {

        }
        try {
            if (Constants.isMainManager()) {

                LoggerService.debug("checkAndSendIntervalMail start");
                MailService.instance.checkAndSendIntervalMail();
                LoggerService.debug("checkAndSendIntervalMail end");

            }
        } catch (Exception e) {
            lastError = e;
            LoggerService.logError("end checkAndSendIntervalMail error......", e);
        } finally {
            LoggerService.debug("end checkAndSendIntervalMail finish......");
        }
        try {
            if (Constants.isMainManager()) {

                LoggerService.debug("checkAndSendIntervalUserMail start");
                MailService.instance.checkAndSendUserScheduleTimeMail();
                LoggerService.debug("checkAndSendIntervalUserMail end");

            }
        } catch (Exception e) {
            lastError = e;
            LoggerService.logError("end checkAndSendIntervalUserMail error......", e);
        } finally {

        }
        return null;

    }

    public String getName() {
        return "CheckScheduleTimeMailEvent";
    }

}
