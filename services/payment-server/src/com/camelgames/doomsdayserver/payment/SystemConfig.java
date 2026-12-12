package com.camelgames.doomsdayserver.payment;

import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

public class SystemConfig {
	static private Map<String, Properties> properties = new HashMap<String, Properties>();
	static private Map<String, String> propertiesFileMap = null;
	static public ReentrantLock configLock = new ReentrantLock();

	public Map<String, Properties> getProperties() {
		return properties;
	}

	public void setProperties(Map<String, String> properties) throws Exception {
		configLock.lock();
		try {

			propertiesFileMap = properties;
			Set<String> keys = properties.keySet();
			Properties prop = null;
			for (String key : keys) {
				prop = new Properties();
				prop.load(new FileInputStream(properties.get(key)));
				SystemConfig.properties.put(key, prop);
			}
		}catch(Exception e){
		    System.out.println("load config  error....");
		    e.printStackTrace();
		} finally {
			configLock.unlock();
		}
		
	}

	static public Properties getProperties(String propName) {
	    if(propName==null){
            return null;
        }
	    return properties.get(propName);
	}

	static public String getPropertiesValue(String propName, String key) {
	     if(propName==null||key==null){
	         return null;
	     }
		if (properties.containsKey(propName)) {
			return properties.get(propName).getProperty(key);
		}
		return null;
	}

	public void reload() throws Exception {
		setProperties(propertiesFileMap);
	}

}
