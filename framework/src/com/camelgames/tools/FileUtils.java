package com.camelgames.tools;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.Flushable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
 



public final class FileUtils {
    private static Logger LOGGER = Logger.getLogger(FileUtils.class);
    
    public static final String LINE_SEPARATOR="\r\n";
    
    private FileUtils() {
        
    }
    
    private static void flush(Flushable flushable) {
		try {
			if(flushable != null)
				flushable.flush();
		} catch (IOException e) {
			e.printStackTrace();
		}
    }
    
    private static void close(Closeable closeable) {
    	if(closeable == null) {
    		return;
    	}
    	try {
    		closeable.close();
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    }
    
    
    /**
     * Writes all lines to specified file
     * @param fileName
     * @param lines
     * @param enc
     */
    public static void writeAllLines(final String fileName, String[] lines, Charset enc) {
    	OutputStreamWriter fileOut = null;
    	FileOutputStream fout = null;
    	BufferedWriter writer = null;
        try {
            fout = new FileOutputStream(fileName);
            fileOut = new OutputStreamWriter(fout, enc);
            writer = new BufferedWriter(fileOut);
            for(String str : lines) {
                writer.write(str);
                writer.write(LINE_SEPARATOR);
            }
        } catch(Exception e) {
            LOGGER.error("write file " + fileName + " failed.", e);
        } finally {
        	flush(writer);
        	close(fileOut);
        	close(fout);
        }
    }
    
    /**
     * Writes all lines to specified file, using default charset.
     * @param fileName
     * @param lines
     */
    public static void writeAllLines(final String fileName, String[] lines) {
        writeAllLines(fileName, lines, Charset.defaultCharset());
    }
    /**
     * Write text to specified file
     * @param fileName
     * @param text
     * @param enc
     */
    public static void writeAllText(String fileName, String text, Charset enc) {
    	FileOutputStream fout = null;
    	OutputStreamWriter fileOut = null;
    	BufferedWriter writer = null;
        try {
            fout = new FileOutputStream(fileName);
            fileOut = new OutputStreamWriter(fout, enc);
            writer = new BufferedWriter(fileOut);            
            writer.write(text);
        } catch(Exception e) {
            LOGGER.error("write file " + fileName + " failed.", e);
        } finally {
        	flush(writer);
        	close(fileOut);
        	close(fout);
        }
    }
    /**
     * Write text to specified file
     * @param fileName
     * @param text
     */
    public static void writeAllText(String fileName, String text) {
    	writeAllText(fileName, text, Charset.defaultCharset());
    }
    
    
    
    /**
     * Reads all lines from specified file
     * @param fileName
     * @param dec
     * @return
     */
    public static String[] readAllLines(final String fileName, Charset dec) {
        
        File file=new File(fileName);
        if(!file.exists())
            return null;
        
        
        ArrayList<String> lines=new ArrayList<String>();
        FileInputStream fin = null;
        InputStreamReader fileIn = null;
        BufferedReader infm = null;
        try {
            fin = new FileInputStream(fileName);

            fileIn = new InputStreamReader(fin, dec);
            infm = new BufferedReader(fileIn);

            String line;
            while ((line = infm.readLine()) != null) {
                lines.add(line);
            }
        } catch (Exception e) {
            LOGGER.error("read file " + fileName + " failed.", e);
        } finally {
        	close(infm);
        	close(fileIn);
        	close(fin);
        }


        return lines.toArray(new String[lines.size()]);
    }
    
    
    /**
     * Reads all lines from specified file, using default charset
     * @param fileName
     * @return
     */
    public static String[] readAllLines(final String fileName) {
        return readAllLines(fileName, Charset.defaultCharset());
    }
    

    /**
     * Reads all text from specified file
     * @param fileName
     * @param dec
     * @return the text from the specified file.
     */
    public static String readAllText(final String fileName, Charset dec) {
        StringBuilder ret=new StringBuilder();
        FileInputStream fin = null;
        InputStreamReader fileIn = null;
        BufferedReader infm = null;
        try {
            fin = new FileInputStream(fileName);
            fileIn = new InputStreamReader(fin, dec);
            infm = new BufferedReader(fileIn);

            String line;
            while ((line = infm.readLine()) != null) {
                ret.append(line);
                ret.append(LINE_SEPARATOR);
            }
        } catch (Exception e) {
            LOGGER.error("read file " + fileName + " failed.", e);
        } finally {
        	close(infm);
        	close(fileIn);
        	close(fin);
        }
        return ret.toString();
    }
    
    /**
     * Reads all text from specified file
     * @param fileName which file to be read.
     * @return the text from the specified file.
     */
    public static String readAllText(final String fileName) {
        return readAllText(fileName, Charset.defaultCharset());
    }


    /**
     * Delete specified file.
     * @param fileName which file to be deleted.
     */
	public static void deleteFile(String fileName) {
		File file = new File(fileName);
		try {
			if(file.exists()) {
				file.delete();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	/**
	 * Check whether the file exists
	 * @param fileName which file to be checked.
	 * @return
	 */
	public static boolean exists(String fileName) {
		File file = new File(fileName);
		return file.exists();
	}


	/**
	 * Gets the extension name of a file name
	 * @param pathname
	 * @return
	 */
	public static String getExtension(File pathname) {
		if(pathname == null) {
			return null;
		}
		return getExtension(pathname.getName());
	}
	
	/**
	 * Gets the extension name of a file
	 */
    public static String getExtension(String fileName) {
    	if(fileName == null) {
    		return null;
    	}
    	if(fileName.length() == 0) {
    		return "";
    	}
    	
    	int pos = Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\'));
    	int pos2 = fileName.indexOf('.', pos + 1);
    	if(pos2 == -1) {
    		return "";
    	}
    	String ext = fileName.substring(pos2);
    	return ext;
    }

    /**
     * Extract the file name from the path
     * @param fileName
     * @return
     */
	public static String extractFileName(String path) {
		//illegal argument
		if(StringUtils.isEmpty(path)) {
			return path;
		}
		int p = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
		if(p == -1) {
			//it is already the file name.
			return path;
		}
		String ret = path.substring(p + 1);
		return ret;
	}

}
