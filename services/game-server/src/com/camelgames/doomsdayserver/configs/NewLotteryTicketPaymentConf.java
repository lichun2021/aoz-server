package com.camelgames.doomsdayserver.configs;

public class NewLotteryTicketPaymentConf extends PaymentConf {
    private int ticket;
    private int firstTimeTicket;
    private String icon;
    private int visible;
    private int eventId;
    private int dailyCount;
    
    public NewLotteryTicketPaymentConf() {}
    
    public NewLotteryTicketPaymentConf(Row row, int index) {
        super(row, index);
        ticket = row.getCellByName("ticket").getInt();
        firstTimeTicket = row.getCellByName("firstTimeTicket").getInt();
        icon = row.getCellByName("icon").getString();
        visible = row.getCellByName("visible").getInt();
        eventId = row.getCellByName("event_id").getInt(0);
        dailyCount = row.getCellByName("daily_cout").getInt();
    }
    
    public int getTicket() {
        return ticket;
    }
    
    public int getFirstTimeTicket() {
        return firstTimeTicket;
    }
    
    public String getIcon() {
        return icon;
    }
    
    public int getVisible() {
        return visible;
    }
    
    public int getEventId() {
        return eventId;
    }
    
    public int getDailyCount() {
        return dailyCount;
    }
}
