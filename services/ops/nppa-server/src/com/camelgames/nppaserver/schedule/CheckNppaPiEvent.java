package com.camelgames.nppaserver.schedule;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.camelgames.doomsdayserver.nppa.bean.NppaPi;
import com.camelgames.doomsdayserver.nppa.util.NppaHttp;
import com.camelgames.doomsdayserver.nppa.util.NppaUtil;
import com.camelgames.nppaserver.service.LoggerService;
import com.camelgames.nppaserver.service.NppaService;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;

public class CheckNppaPiEvent extends NppaScheduleEvent {

    private static final int MAX_QPS = 100 / 10;

    @Override
    public void exec() {
        List<NppaPi> piList = NppaService.instance.findPi(MAX_QPS);
        for (NppaPi pi : piList) {
            String ai = NppaUtil.genAccountId(pi.getUserId());
            String resp = "";
            try {
                resp = NppaHttp.sendCheckIdCard(ai, pi.getName(), pi.getNumber());
            } catch (Exception e) {
                e.printStackTrace();
            }
            Matcher m = Pattern.compile("pi\":\".*?}").matcher(resp);
            if (m.find()) {
                String piStr = m.group().replace("pi\":\"", "").replace("\"}", "");
                pi.setPi(piStr);
                if (!Strings.isNullOrEmpty(piStr)) {
                    pi.setPiStatus(0);
                }
            }
            pi.setPiTime(Time.getDateId(Time.nowLong() + Time.Day * 2));
            LoggerService.debug("CheckIdCard userId={}, name={}, card={}, pi={}, resp={}", pi.getUserId(), pi.getName(), pi.getNumber(), pi.getPi(), resp);
            NppaService.instance.updatePi(pi);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
