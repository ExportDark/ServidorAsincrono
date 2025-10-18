package servidorasincrono.ServidorMulti;

import java.io.IOException;
import java.net.Socket;
import servidorasincrono.ClienteMulti.ParaMandar;
import servidorasincrono.ClienteMulti.ParaRecibir;

public class ClienteMulti{
    public static void main(String[] args) throws IOException {
        Socket s = new Socket("localhost",8080);
        ParaMandar paraMandar = new ParaMandar(s);
        Thread hiloParaMandar = new Thread(paraMandar);
        hiloParaMandar.start();
        
        ParaRecibir paraRecibir = new ParaRecibir(s);
        Thread hiloParaRecibir = new Thread(paraRecibir);
        hiloParaRecibir.start();
    }
}
