package com.camelgames.doomsdayserver.merge.service;

import java.lang.reflect.Field;
import java.util.List;

import com.camelgames.doomsdayserver.bean.UserData;
import com.camelgames.storage.EntryObject;
import com.google.common.collect.Lists;

public class ExportDataService {

    
public List<Class<? extends EntryObject>> getExportClass(){
    
    UserData userData = new UserData();
    List<Class<? extends EntryObject>> classList = Lists.newArrayList();
    
    
    return classList;
}

public static void main(String[] args){
    Class clazz = UserData.class;

    Field[] fields = clazz.getDeclaredFields();
    for (Field field : fields) {

        System.out.println(field.getType());

    }
    
}
}
