package commontools;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import org.apache.commons.lang.StringUtils;
import org.dom4j.DocumentException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



public class FileUtil {
    private final static Logger logger = LoggerFactory.getLogger(FileUtil.class);

    public enum FileOperate {
        File, Directory, FileOrDir
    }


    public static Object copyFileContent;

    public static File[] getSubFiles(String path, String filter) {

        File file = new File(path);
        if (!file.exists()) {
            file.mkdirs();
            logger.error("t print create new version Dir:"+file.getAbsolutePath(), new Exception());
        }
        if (filter != null) {

            return file.listFiles(new NewFileFilter(filter));
        } else {
            return file.listFiles();
        }
    }

    public static File[] getSubFiles(String path, String includeFilter, String excludeFilter) {
        File[] fileList = null;
        File file = new File(path);
        if (!file.exists()) {
            file.mkdirs();
            logger.error("t print create new version Dir:"+file.getAbsolutePath(), new Exception());
        }
        if (!StringUtils.isEmpty(includeFilter)) {

            fileList = file.listFiles(new NewFileFilter(includeFilter));
        } else {
            fileList = file.listFiles();
        }

        if (!StringUtils.isEmpty(excludeFilter)) {
            FileFilter exFileFilter = new NewFileFilter(excludeFilter);
            List<File> list = new ArrayList<File>();
            for (File tfile : fileList) {
                if (!exFileFilter.accept(tfile)) {
                    list.add(tfile);
                }
            }

            fileList = new File[list.size()];
            for (int i = 0; i < list.size(); i++) {
                fileList[i] = list.get(i);
            }
        }
        return fileList;
    }

    public static List<File> searchSubFiles(String path, String filter, boolean includeDir) {
        List<File> list = new ArrayList<File>();
        File file = new File(path);
        if (!file.exists()) {
            return list;
        }
        File[] fileArray = file.listFiles();
        for (File tFile : fileArray) {
            if (includeDir || tFile.isFile()) {
                if (new NewFileFilter(filter).accept(tFile)) {
                    list.add(tFile);
                }
            }
            if (tFile.isDirectory()) {
                list.addAll(searchSubFiles(tFile.getAbsolutePath(), filter, includeDir));

            }
        }
        return list;

    }

    public static File makDir(String path) {
        try {

            File file = new File(path);
            if (!file.exists()) {
                file.mkdirs();
                logger.error("t print create new version Dir:"+file.getAbsolutePath(), new Exception());
            }
            return file;
        } catch (Exception e) {
            return null;
        }

    }

    /**
     * 读取文件到字符串对象
     * 
     * @param filePath
     * @return javax.swing.text.Document
     * @throws IOException
     * @throws DocumentException
     * 
     */
    public static String readFileToString(String filePath) throws IOException {
        StringBuffer buf;
        BufferedReader breader;

        breader = new BufferedReader(new FileReader(filePath));
        buf = new StringBuffer();
        while (breader.ready())
            buf.append((char) breader.read());
        breader.close();

        return buf.toString();

    }

    public static boolean WriteStringToFile(String str, String filePath, String encode) {
        OutputStreamWriter osw = null;
        FileOutputStream fos = null;
        BufferedWriter out = null;
        try {

            fos = new FileOutputStream(filePath);
            osw = new OutputStreamWriter(fos, encode);

            out = new BufferedWriter(osw);
            out.write(str);

            return true;
        } catch (Exception e) {
            logger.error("save request data failed！ ", e);
            return false;
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (Exception e) {
                }

            }

            if (fos != null) {
                try {
                    fos.close();
                } catch (Exception e) {
                }

            }
            if (osw != null) {
                try {
                    osw.close();
                } catch (Exception e) {
                }

            }

        }

    }

    public static boolean delete(File file) {

        try {
            if (file.exists()) {
                if (file.isDirectory()) {
                    for (File subFile : file.listFiles()) {
                        if (!delete(subFile)) {
                            return false;
                        }
                    }
                    return file.delete();
                } else {
                    return file.delete();
                }

            } else {
                throw new FileNotFoundException(file.getAbsolutePath() + " 文件不存在！");
            }

        } catch (Exception e) {
            logger.error("delete file error.", e);
            return false;
        }

    }

    public static class NewFileFilter implements FileFilter {
        String[] filterList = null;

        public NewFileFilter(String filterStr) {
            if (filterStr != null && filterStr.length() > 0) {
                filterList = filterStr.split(";");
            }
        }

        public boolean accept(File file) {
        	 String tmp = file.getName().toLowerCase();
             if (filterList != null) {
                 for (String fs : filterList) {                	 
                     String t = fs.toLowerCase().replaceAll("\\.", "\\\\.").replaceAll("\\*", "[\\\\S|\\\\s]*");
                     String name = tmp.replaceAll("\\.", "\\\\.");
                     if (StringTool.regExfind(name, "^"+t+"$")) {
                         return true;
                     }

                 }
                 return false;
             }
             return true;
         }
    };

    public static File saveFile(FileInputStream fr, String FilePath, boolean isCover) throws IOException {
        File file = new File(FilePath);
        if (file.exists() && !isCover) {
            throw new IOException("file " + FilePath + " is exists.");
        }
        FileOutputStream fw = null;
        FileChannel fIChan, fOChan;
        int i;
        long fSize;
        try {
            fw = new FileOutputStream(FilePath);
            do {
                i = fr.read();
                if (i != -1)
                    fw.write(i);
            } while (i != -1);

        } finally {
            try {
                fw.close();
            } catch (Exception e) {
            }

        }
        file = new File(FilePath);
        return file;
    }

    public static byte[] getBytesFromFile(File file) {
        byte[] ret = null;
        try {
            if (file == null) {
                // log.error("helper:the file is null!");
                return null;
            }
            FileInputStream in = new FileInputStream(file);
            ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
            byte[] b = new byte[4096];
            int n;
            while ((n = in.read(b)) != -1) {
                out.write(b, 0, n);
            }
            in.close();
            out.close();
            ret = out.toByteArray();
        } catch (IOException e) {
            // log.error("helper:get bytes from file process error!");
            e.printStackTrace();
        }
        return ret;
    }

    /**
     * 把字节数组保存为一个文件
     * 
     * @param b
     * @param outputFile
     * @return
     * @throws IOException
     */
    public static File writeBytesToFile(byte[] b, String outputFile) throws IOException {
        File ret = null;
        BufferedOutputStream stream = null;
        try {
            ret = new File(outputFile);
            FileOutputStream fstream = new FileOutputStream(ret);
            stream = new BufferedOutputStream(fstream);
            stream.write(b);
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException e) {
                    logger.debug("helper:get file from byte process error!", e);

                }
            }
        }
        return ret;
    }

    public static void MoveFile(String sourceFilePath, String targetFilePath) {
        File file = new File(sourceFilePath);
        File targetParent = new File(targetFilePath).getParentFile();

        if (file.exists()) {
            if (!targetParent.exists()) {
                targetParent.mkdirs();
                logger.error("t print create new version Dir:"+targetParent.getAbsolutePath(), new Exception());
            }
            file.renameTo(new File(targetFilePath));
        }

    }

    public static void deleteFile(String FilePath) throws IOException {
        File file = new File(FilePath);
        if (file.exists()) {
            file.delete();
        }

    }
    public static String joinFilePath(String... paths) {
    	 String newPath = "";
         boolean isFirst=true;
         for (int i = 0; i < paths.length; i++) {
             if (!StringUtils.isEmpty(paths[i])) {                
                 String path = paths[i];
                 if (path == null) {
                     continue;
                 }
                 path = path.replaceAll("\\\\", "/");
                 if (!isFirst && path.startsWith("/")) {
                     path = path.substring(1);
                 }
                 if (path.endsWith("/")) {
                     path = path.substring(0, path.length() - 1);
                 }
                 if (newPath.length() > 0) {
                     newPath = newPath + "/";
                 }
                 if (path.length() > 0) {
                     newPath = newPath + path;
                 }
                 isFirst=false;
             }
         }
         return newPath;
       // return  formatFilePath(new File(newPath).getPath());
    }
   /* public static String joinFilePath(String... paths) {
        String newPath = "";
        boolean isFirst=true;
        for (int i = 0; i < paths.length; i++) {
            if (!StringUtils.isEmpty(paths[i])) {                
                String path = paths[i];
                if (path == null) {
                    continue;
                }
                path = path.replaceAll("\\\\", "/");
                if (!isFirst && path.startsWith("/")) {
                    path = path.substring(1);
                }
                if (path.endsWith("/")) {
                    path = path.substring(0, path.length() - 1);
                }
                if (newPath.length() > 0) {
                    newPath = newPath + "/";
                }
                if (path.length() > 0) {
                    newPath = newPath + path;
                }
                isFirst=false;
            }
        }
        return newPath;
    }*/

    public static String formatFilePath(String path) {
    	path = path.replaceAll("\\\\", "/");
      /*  while(path.contains("//")){
        	path = path.replace("//", "/");
        }*/
        return path;
    }

    public static String getFileName(String path) {
        String tPath = formatFilePath(path);
        if(tPath.lastIndexOf("/")<0){
            return path;
        }
        return tPath.substring(tPath.lastIndexOf("/")+1, tPath.length());
    }

    public static String trimLeftFilePath(String path) {
        if (path == null) {
            return null;
        }
        String tPath = formatFilePath(path);
        while (tPath.startsWith("/")) {
            tPath = tPath.substring(1);
        }
        return tPath;
    }

    public static String trimRightFilePath(String path) {
        if (path == null) {
            return null;
        }
        String tPath = formatFilePath(path);
        while (tPath.endsWith("/")) {
            tPath = tPath.substring(0, tPath.length() - 1);
        }
        return tPath;

    }

    public static String getParentPath(String path) {
        if (path == null) {
            return null;
        }
        if (formatFilePath(path).equals("/")) {
            return path;
        }
        File file = new File(path);
        String tPath = file.getParent();
        if (tPath == null) {
            return "";
        }
        tPath = formatFilePath(tPath);
        while (tPath.length() > 1 && tPath.endsWith("/")) {
            tPath = tPath.substring(0, tPath.length() - 1);
        }
        return tPath;

    }

    public static String trimFilePath(String path) {
        return trimRightFilePath(trimLeftFilePath(path));

    }

    public static String getsubPath(String filePath, String parentPath) {
        if (StringUtils.isEmpty(parentPath)) {
            return filePath;
        }
        if (filePath == null) {
            return null;
        }

        String pPath = formatFilePath(new File(parentPath).getPath());
        String fPath = formatFilePath(new File(filePath).getPath());
        if (fPath.startsWith(pPath)) {

            return trimFilePath(fPath.substring(pPath.length()));
        } else if (fPath.contains(pPath)) {
            return trimFilePath(fPath.substring(fPath.indexOf(pPath) + pPath.length(), fPath.length()));
        } else {
            return null;
        }

    }

    public static String getsubPath(File file, File parentFile) {
        if (parentFile == null || !parentFile.exists()) {
            return file.getAbsolutePath();
        }
        if (file == null || !file.exists()) {
            return null;
        }
        return getsubPath(file.getAbsoluteFile(), parentFile.getAbsoluteFile());
    }

    public static void copyFileContent(String sourceFile, String targetFile, boolean append) throws IOException {
        copyFileContent(new File(sourceFile), new File(targetFile), append);

    }

    public static void copyFileContent(File sourceFile, File targetFile, boolean append) throws IOException {
        if (!targetFile.getParentFile().exists()) {
            targetFile.getParentFile().mkdirs();
        
        }
        int length = 2097152;
        FileInputStream in = null;
        FileOutputStream out = null;
        try {
            in = new FileInputStream(sourceFile);
            out = new FileOutputStream(targetFile, append);
            byte[] buffer = new byte[length];
            while (true) {
                int ins = in.read(buffer);
                if (ins == -1) {
                    out.flush();
                    break;
                } else {
                    out.write(buffer, 0, ins);
                    out.flush();
                }
            }
        } finally {
            try {
                in.close();

            } catch (Exception e) {
            }
            try {
                out.close();

            } catch (Exception e) {
            }

        }
    }

    /**
     * 复制文件(如果目标文件夹存在，则只拷贝子文件，如果不存在会新建一个文件夹)
     * 
     * @param sourcePath
     *            源文件夹
     * @param targetPath
     *            目标文件夹
     * @param expression
     *            过滤文件表达式
     * @param filterMode
     *            true 包含 false 排除
     * @param startDate
     *            Date 开始时间
     * @param endDate
     *            Date 结束时间
     * @param totalCount
     *            int 文件总个数
     * @param copyCount
     *            int 当前复制的个数
     * @param operator
     *            ProgressOperator 进度条更新对象
     * **/
    public static void copyFile(String sourcePath, String targetPath, String expression, boolean filterMode, Date startDate, Date endDate) throws IOException {

        File fs = new File(sourcePath);
        if(!fs.exists()){
        	return ;
        }
        File fr = new File(targetPath);
        if (fs.isDirectory()) {
            if (expression != null) {
                String excludeStr = StringTool.regExReplaceAll(expression, "\\*+", "\\\\S+");
                if (StringTool.regExfind(fs.getName(), excludeStr) != filterMode) {               
                        return;
                }
            }
            File[] listFileS = fs.listFiles();
            for (int i = 0; i < listFileS.length; i++) {
                File file = listFileS[i];
                String sPath = sourcePath + File.separator + file.getName();
                String rPath = targetPath + File.separator + file.getName();
                copyFile(sPath, rPath, expression, filterMode, startDate, endDate);

            }

        } else {
            boolean timeisOk = true;
            if (startDate != null && startDate.after(new Date(new File(sourcePath).lastModified()))) {
                timeisOk = false;

            }
            if (endDate != null && endDate.before(new Date(new File(sourcePath).lastModified()))) {
                timeisOk = false;

            }
            if (timeisOk) {
                if (expression != null) {
                    String excludeStr = StringTool.regExReplaceAll(expression, "\\*+", "\\\\S+");
                    if (StringTool.regExfind(fs.getName(), excludeStr) == filterMode) {
                        copyFileContent(new File(sourcePath), new File(targetPath), false);

                    }
                } else {
                    copyFileContent(new File(sourcePath), new File(targetPath), false);
                }
            }
        }

    }

  
    public static String formateDirName(String name){
    	return name.replaceAll(" ", "_").replaceAll("/", "_").replaceAll("\\\\", "_");
    }
    
	public static void javaZip(String zipFileName, File inputFile,String cosBase,String exclude) throws Exception {
		System.out.println("压缩中...");
		ZipOutputStream out = new ZipOutputStream(new FileOutputStream(zipFileName));
		BufferedOutputStream bo = new BufferedOutputStream(out);
		String base=cosBase;
		if(base == null){
			base = inputFile.getName();
		}
		javaZip(out, inputFile, base , bo, exclude);
		bo.flush();
		bo.close();
		out.close(); // 输出流关闭
		System.out.println("压缩完成");
	}

	private static void javaZip(ZipOutputStream out, File f, String base, BufferedOutputStream bo, String exclude) throws Exception { // 方法重载
		if (f.isDirectory()) {
			File[] fl = f.listFiles();
			
			if (fl.length == 0) {
				out.putNextEntry(new ZipEntry(base + "/")); // 创建zip压缩进入点base
				System.out.println(base + "/");
			}
			for (int i = 0; i < fl.length; i++) {
				if(exclude.contains(fl[i].getName())){
					continue;
				}
				javaZip(out, fl[i], base + "/" + fl[i].getName(), bo,exclude); // 递归遍历子文件夹
			}

		} else {
			out.putNextEntry(new ZipEntry(base)); // 创建zip压缩进入点base
			System.out.println(base);
			FileInputStream in = new FileInputStream(f);
			BufferedInputStream bi = new BufferedInputStream(in);
			int b;
			while ((b = bi.read()) != -1) {
				bo.write(b); // 将字节流写入当前zip目录
			}
			bo.flush();
			bi.close();
			in.close(); // 输入流关闭
		}
	}

	public static void javaUnZip(String zipFile,String targetDir) throws Exception {			       
		            ZipInputStream Zin=new ZipInputStream(new FileInputStream(zipFile));//输入源zip路径   
		            BufferedInputStream Bin=new BufferedInputStream(Zin);  
		          
		            File Fout=null;  
		            ZipEntry entry; 
		            
		                while((entry = Zin.getNextEntry())!=null){  
		                	logger.debug("un zip  package:"+entry.getName()+" to "+ targetDir);
		                    Fout=new File(targetDir,entry.getName());  
		                    if(!Fout.exists()){  
		                        (new File(Fout.getParent())).mkdirs();  
		                    }  
		                    FileOutputStream out=new FileOutputStream(Fout);  
		                    BufferedOutputStream Bout=new BufferedOutputStream(out);  
		                    int b;  
		                    while((b=Bin.read())!=-1){  
		                        Bout.write(b);  
		                    }  
		                    Bout.close();  
		                    out.close();  
		                    System.out.println(Fout+" zip success");      
		                }  
		                Bin.close();  
		                Zin.close(); 		       
	}
	
	  
    public static void main(String[] args) {
    	try {
    		//File[] list=FileUtil.getSubFiles("C:\\Users\\liuhaiming\\Desktop\\test", null, "*.*");
    		//System.out.println(list.length);
    		
			//FileUtil.javaZip("D:\\workspace\\flex\\tttt.zip",new File("D:\\workspace\\flex\\CamelGame_AutoDeploy"),"data",".svn");
    		FileUtil.javaUnZip("D:\\workspace\\flex\\tmp\\gameServer_1.0.0.2.zip","D:\\workspace\\flex\\tmp\\gameServer_1.0.0.2");
    	//	FileUtil.javaZipAdd(new File("D:\\workspace\\flex\\tmp\\tttt.zip"), "aaaa.txt", "ssssss");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
}
