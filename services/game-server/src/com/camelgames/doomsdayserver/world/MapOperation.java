package com.camelgames.doomsdayserver.world;

public class MapOperation<T, V> {
    public static enum MapOperationType {
        add, remove, update
    }

    public MapOperationType type;
    public T key;
    public V value;

    public MapOperation(MapOperationType type, T key, V value) {
        this.type = type;
        this.key = key;
        this.value = value;
    }

    public void execute(MapOperator<T, V> operator) {
        switch (type) {
        case add:
        case update:
            operator.getMap().put(key, value);
            break;
        case remove:
            operator.getMap().remove(key);
            break;
        }
    }

    @Override
    public String toString() {
        String keyStr = key.toString();
        String valueStr = "";
        if (value instanceof Long[]) {
            valueStr += "[";
            for (Long vv : (Long[]) value) {
                valueStr += vv + " ";
            }
            valueStr += "]";
        }
        return String.format("(type=%s key=%s value=%s)", type, keyStr, valueStr);
    }

}
