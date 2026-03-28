package gemini_lite;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.URI;

import gemini_lite.engine.Engine;
import gemini_lite.protocol.Request;


public class Client {

    public Client(){
        
    }
    public static void main(String[] args) throws Throwable{
        if (args.length < 1){
            System.exit(0);
        }
        
        String url = args[0];
        int returnCode = fetch(url);
        System.exit(returnCode);
    }

    public static int fetch(String initialUrl) throws Throwable {
        String currentUrl = initialUrl;

        while (true){
            URI uri;    
            try {
                uri = URI.create(currentUrl);
            } catch (IllegalArgumentException e){
                System.err.println("Invalid URL: " + currentUrl);
                return 1;
            }

            String host = uri.getHost();
            if (host == null){
                System.err.println("Missing Host");
                return 1;
            }

            int port = uri.getPort();
            if (port == -1){
                port = 1958;
            }

            try (Socket socket = new Socket(host, port)){
                InputStream i = socket.getInputStream();
                OutputStream o = socket.getOutputStream();
                
                Request request = new Request(uri);
                request.write(o);

                Engine engine = new Engine();
                int res = engine.processState(i, o);
                
                return res;
            }
            
        }
    }
}
