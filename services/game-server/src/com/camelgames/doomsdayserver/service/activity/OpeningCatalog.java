package com.camelgames.doomsdayserver.service.activity;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenFundActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf;
import com.camelgames.doomsdayserver.configs.Sheet;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.HotSaleManager.HotSaleConf;

/** Built from one SQL result. No mutation after volatile publication. */
public final class OpeningCatalog {
    final ConcurrentHashMap<Long,ActivityBaseConf> all;
    private final List<AcClActivityConf> links = new ArrayList<>();
    private final List<SuperCycleActivityConf> cycles = new ArrayList<>();
    private final List<OpenFundActivityConf> funds = new ArrayList<>();
    private final List<HotSaleConf> items = new ArrayList<>();
    private final Map<Long,ActivityBaseConf> sales = new HashMap<>();

    OpeningCatalog(ConcurrentHashMap<Long,ActivityBaseConf> all) { this.all = all; }
    public List<AcClActivityConf> links() { return Collections.unmodifiableList(links); }
    public List<SuperCycleActivityConf> cycles() { return Collections.unmodifiableList(cycles); }
    public List<OpenFundActivityConf> funds() { return Collections.unmodifiableList(funds); }
    public List<HotSaleConf> items() { return Collections.unmodifiableList(items); }
    public Map<Long,ActivityBaseConf> sales() { return Collections.unmodifiableMap(sales); }

    public static boolean samePeriod(ActivityBaseConf a,ActivityBaseConf b) {
        return a!=null && b!=null && a.getId().equals(b.getId()) && a.getType()==b.getType()
                && a.getBeginTime()==b.getBeginTime() && a.getEndTime()==b.getEndTime();
    }

    public static boolean sameVersion(ActivityBaseConf a,ActivityBaseConf b) {
        return samePeriod(a,b) && a.getXml()!=null && b.getXml()!=null && a.getXml().asXML().equals(b.getXml().asXML());
    }

    static boolean managed(ActivityType type) {
        return type == ActivityType.HotSale || type == ActivityType.OpenFund ||
                type == ActivityType.SuperCycle || type == ActivityType.ConnectLineForActCollections;
    }

    void add(ActivityBaseConf base) {
        if (all.containsKey(base.getId())) throw new IllegalArgumentException("Duplicate activity mapping");
        switch (base.getType()) {
        case OpenFund: funds.add(new OpenFundActivityConf(base)); break;
        case ConnectLineForActCollections: links.add(new AcClActivityConf(base)); break;
        case SuperCycle: cycles.add(new SuperCycleActivityConf(base)); break;
        case HotSale:
            Set<Integer> ids = new HashSet<>();
            List<HotSaleConf> group = new ArrayList<>();
            for (Row row : Sheet.create(base.getXml().getRootElement().element("shop")).rows) {
                HotSaleConf item = new HotSaleConf(base.getId(),base.getEndTime(),row);
                if (!ids.add(item.getItemId())) throw new IllegalArgumentException("Duplicate sale item");
                group.add(item);
            }
            sales.put(base.getId(),base);
            items.addAll(group);
            break;
        default: throw new IllegalArgumentException("Unexpected activity type");
        }
        all.put(base.getId(),base);
    }
}
