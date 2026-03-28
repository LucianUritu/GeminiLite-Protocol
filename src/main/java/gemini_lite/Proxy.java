package gemini_lite;


import java.io.IOException;
import java.net.ServerSocket;
import gemini_lite.protocol.ProxyRequestHandle;
public class Proxy {
    public static void main(String[] args) throws IOException {
        if (args.length != 1){
            return;
        }

        int port = Integer.parseInt(args[0]);
        
        if (port == -1){
            port = 1958;
        }
        ProxyRequestHandle handler = new ProxyRequestHandle();
        try (ServerSocket serverSocket = new ServerSocket(port)){
            Server server = new Server(port, handler, serverSocket);
            server.startPorxy();
        }
    }
}
