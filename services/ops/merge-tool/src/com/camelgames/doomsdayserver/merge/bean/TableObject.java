package com.camelgames.doomsdayserver.merge.bean;

import org.apache.commons.lang.StringUtils;

public class TableObject {
 public String tableName;
 public String idColumn;
 public String[] ownerIds;
 public String transUserTable;
 public String transUserIdName;
 public boolean isOwnerColumn(String name){
     if(ownerIds==null){
         return false;
     }else{
         for(String ownerName:ownerIds){
             if(StringUtils.equals(ownerName, name)){
                 return true;
             }
         }
         return false;
     }
 }
}
