package com.camelgames.tools;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class FileConfig {
    Properties properties = new Properties();

    String configFileName;

    static FileConfig instance;

    static public FileConfig getInstance() {
        return instance;
    }

    public String getConfigFileName() {
        return configFileName;
    }

    public void setConfigFileName(String configFileName) {
        this.configFileName = configFileName;
    }

    public void init() {
        this.load();
        instance = this;
    }

    /**
     * load properties from property file
     */
    public void load() {
    	InputStream inputStream = null;
        try {
            inputStream = this.getClass().getClassLoader().getResourceAsStream(configFileName);
            properties.load(inputStream);

        } catch (Exception e) {
            loadFS();
        } finally {
        	if (inputStream != null) {
				try {
					inputStream.close();   
				} catch (Exception e) {
				}    	
        	}
        }
    }

    public void loadFS() {
    	FileReader reader = null;
        try {
			reader = new FileReader(new File(configFileName));
            properties.load(reader);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } finally {
        	if (reader != null) {
        		try {
        			reader.close();
        		} catch (Exception e) {
        		}
        	}
        }
    }

    /**
     * save properties to property file
     */
    synchronized public void save() {
    	FileOutputStream fos = null;
        try {
            File file = new File(this.getClass().getClassLoader().getResource(configFileName).getPath());
            fos = new FileOutputStream(file);
            properties.store(fos, null);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException();
        } finally {
        	try {
        		if (fos != null) {
        			fos.close();
        		}
        	} catch (Exception e) {
        		
        	}
        }
    }

    /**
     * after setting, you can call save() to write the changing to config file.
     * 
     * if value = null, remove the property if value = "", set the property to a
     * string with zero length.
     * 
     * @param key
     * @param value
     */
    public void setProperty(String key, String value) {
        properties.setProperty(key, value);
    }

    /**
     * get Property
     * 
     * @param key
     * @return
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * get a copied map of all properties
     * 
     * @return
     */
    @SuppressWarnings("unchecked")
    public Map<String, String> getAll() {
        Map ret = new HashMap();
        ret.putAll(properties);
        return ret;
    }
}
