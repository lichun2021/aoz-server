package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.GameEnums.TaskStatus;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * 任务状态
 */
public class ViewTask extends MessageBase implements ArrayView {

    /**
     * 任务ID
     */
    @MessageField(name = "id")
    public int id;

    /**
     * 任务完成进度
     */
    @MessageField(name = "pr")
    public int progress;

    /**
     * 任务完成、奖励领取状态
     */
    @MessageField(name = "st")
    public TaskStatus status;

    /**
     * 任务线
     */
    @MessageField(name = "tl")
    public int line;

    @Override
    public Object getUniqueKey() {
        return id;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + id;
        result = prime * result + line;
        result = prime * result + progress;
        result = prime * result + ((status == null) ? 0 : status.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        ViewTask other = (ViewTask) obj;
        if (id != other.id)
            return false;
        if (line != other.line)
            return false;
        if (progress != other.progress)
            return false;
        if (status != other.status)
            return false;
        return true;
    }

}
