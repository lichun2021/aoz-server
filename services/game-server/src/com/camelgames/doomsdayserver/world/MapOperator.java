package com.camelgames.doomsdayserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.world.MapOperation.MapOperationType;

public class MapOperator<T, V> {
    private Map<T, V> map;
    private List<MapOperation<T, V>> operations = new ArrayList<MapOperation<T, V>>();
    private boolean copied;

    public MapOperator(Map<T, V> map) {
        setMap(map);
    }

    public MapOperator() {
    }

    public Map<T, V> getMap() {
        return map;
    }

    public void setMap(Map<T, V> map) {
        this.map = map;
        copied = false;
    }

    public void put(T key, V value) {
        checkCOW();
        if (!exists(key)) {
            map.put(key, value);
            addOperation(new MapOperation(MapOperationType.add, key, value));
        }
    }

    public void update(T key, V value) {
        checkCOW();
        if (exists(key)) {
            map.put(key, value);
            addOperation(new MapOperation(MapOperationType.update, key, value));
        }
    }

    private void checkCOW() {
        if (!copied) {
            try {
                map = new ConcurrentHashMap<T, V>(map);
                copied = true;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void remove(T key) {
        checkCOW();
        if (exists(key)) {
            addOperation(new MapOperation(MapOperationType.remove, key, map.remove(key)));
        }
    }

    public Map<T, V> get() {
        return Collections.unmodifiableMap(map);
    }

    public boolean exists(T key) {
        return map.containsKey(key);
    }

    public void addOperation(MapOperation operation) {
        //如果当前操作是add， 检查之前有没有remove如果有就认为没有操作发生
        if (operation.type == MapOperation.MapOperationType.add) {
            boolean exist = false;
            for (int i = operations.size() - 1; i >= 0; i--) {
                MapOperation op = operations.get(i);
                if (op.type == MapOperationType.remove && op.key.equals(operation.key)) {
                    operations.remove(i);
                    exist = true;
                }
            }
            if (exist) {
                return;
            }
        }
        operations.add(operation);
    }

    public List<MapOperation<T, V>> getOperations() {
        return operations;
    }

    @Override
    public String toString() {
        if (this.map == null || this.operations == null) {
            return "empty";
        } else if (this.map.size() == 0 && this.operations.size() == 0) {
            return "empty";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("map={");
        for (Entry<T, V> entry : this.map.entrySet()) {
            sb.append(entry.getKey().toString() + "=");
            if (entry.getValue() instanceof Long[]) {
                sb.append("[");
                for (Long vv : (Long[]) entry.getValue()) {
                    sb.append(vv).append(",");
                }
                sb.append("]");
            }
            sb.append(",");
        }
        sb.append("}");
        sb.append("\n");
        sb.append("operations=" + this.operations.toString());
        return sb.toString().replace(",]", "]");
    }

}
