package com.camelgames.storage;

import java.util.Map;

public interface NosqlObject {
    public void fromMap(Map<String, Object> map);

    public Map<String, Object> toMap();

    public String[] getNoSqlOwnerFields();
}
