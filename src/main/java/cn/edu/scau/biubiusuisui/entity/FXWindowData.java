package cn.edu.scau.biubiusuisui.entity;

import java.util.HashMap;
import java.util.Map;

public class FXWindowData {
    private static final Map<String, Map<String, Object>> dataStore = new HashMap<>();

    private FXWindowData() {
    }

    public static void putData(String windowName, String key, Object value) {
        dataStore.computeIfAbsent(windowName, k -> new HashMap<>()).put(key, value);
    }

    public static void putAllData(String windowName, Map<String, Object> data) {
        if (data != null && !data.isEmpty()) {
            dataStore.computeIfAbsent(windowName, k -> new HashMap<>()).putAll(data);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T getData(String windowName, String key) {
        Map<String, Object> data = dataStore.get(windowName);
        if (data != null) {
            return (T) data.get(key);
        }
        return null;
    }

    public static Map<String, Object> getAllData(String windowName) {
        return dataStore.getOrDefault(windowName, new HashMap<>());
    }

    public static void clearData(String windowName) {
        dataStore.remove(windowName);
    }

    public static boolean hasData(String windowName) {
        return dataStore.containsKey(windowName) && !dataStore.get(windowName).isEmpty();
    }
}
