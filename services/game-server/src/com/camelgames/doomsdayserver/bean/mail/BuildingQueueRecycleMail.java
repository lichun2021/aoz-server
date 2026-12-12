package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuildingQueueRecycle;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_building_queue_recycle")
public class BuildingQueueRecycleMail  extends MailBasic {
    
    private static final long serialVersionUID = 9117313408402297075L;
    
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    
    public static transient String EntryTableName = "mail_building_queue_recycle";
    
    static {
        ValidateTypes.add(MailType.BuildingQueueRecycle);
    }

    private int recycleQueueTime;
    private int mojo;

    public BuildingQueueRecycleMail() {

    }
    

    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.recycleQueueTime = rs.getInt("recycle_queue_time");
        this.mojo = rs.getInt("mojo");
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward",
                "recycle_queue_time", "mojo" };
    }
    
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                recycleQueueTime, mojo };
    }
    
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    @Override
    public MessageBase getExtData() {
        ViewBuildingQueueRecycle view = new ViewBuildingQueueRecycle();
        view.mojo = this.mojo;
        view.recycleQueueTime = recycleQueueTime;
        return view;
    }


    public int getRecycleQueueTime() {
        return recycleQueueTime;
    }

    public void setRecycleQueueTime(int recycleQueueTime) {
        this.recycleQueueTime = recycleQueueTime;
    }

    public int getMojo() {
        return mojo;
    }

    public void setMojo(int mojo) {
        this.mojo = mojo;
    }

}
