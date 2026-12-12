package com.camelgames.doomsdayserver.merge.record;

import com.camelgames.doomsdayserver.merge.bean.TableObject;



public class TableRecord extends ClassRecord {

    public TableObject tableObj;
   
    public String toString() {
        return tableObj.tableName + ",clearKey:" + clearKey ;
    }
    public String getClassName(){
        return tableObj.tableName;
    }
    

}
