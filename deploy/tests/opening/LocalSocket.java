import java.io.*;
import java.net.*;
import java.util.Properties;
// Java 8 Connector/J transport only. The relay has a fixed working-directory Unix socket.
public class LocalSocket implements com.mysql.jdbc.SocketFactory {
 private Socket s;
 public Socket beforeHandshake(){return s;}
 public Socket afterHandshake(){return s;}
 public Socket connect(String host,int port,Properties opts)throws IOException{
  Process relay=new ProcessBuilder("python3","-u","-c",
   "import os,socket,select\ns=socket.socket(socket.AF_UNIX);s.connect('test.sock')\n"+
   "while True:\n for f in select.select([0,s],[],[])[0]:\n"+
   "  b=os.read(0,65536) if f==0 else s.recv(65536)\n  if not b:quit()\n"+
   "  if f==0:s.sendall(b)\n  else:\n   while b:b=b[os.write(1,b):]\n")
    .redirectError(ProcessBuilder.Redirect.INHERIT).start();
  s=new Socket(){
   public InputStream getInputStream(){return relay.getInputStream();}
   public OutputStream getOutputStream(){return relay.getOutputStream();}
   public void close(){relay.destroy();}
   public boolean isConnected(){return relay.isAlive();}
   public boolean isClosed(){return !relay.isAlive();}
   public InetAddress getInetAddress(){return InetAddress.getLoopbackAddress();}
   public void setSoTimeout(int t){}
   public void setTcpNoDelay(boolean b){}
   public void setKeepAlive(boolean b){}
   public void setSoLinger(boolean b,int v){}
  };
  return s;
 }
}
