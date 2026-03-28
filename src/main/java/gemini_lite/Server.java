package gemini_lite;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

import gemini_lite.protocol.FileRequestHandler;
import gemini_lite.protocol.ProxyRequestHandle;
import gemini_lite.protocol.Reply;
import gemini_lite.protocol.Request;

public class Server {

    private final int port;
    private ProxyRequestHandle handler;
    private ServerSocket serverSocket;

    public Server(int port, ProxyRequestHandle handler, ServerSocket serverSocket) throws IOException{
        this.port = port;
        this.handler = handler;
        this.serverSocket = serverSocket;
    }

    public Server(int port, ServerSocket serverSocket){
        this.port = port;
        this.serverSocket = serverSocket;
    }

    public ServerSocket getServerSocket(){
        return serverSocket;
    }
    public static void main(String[] args) {
        
        if (args.length < 1){
            return;
        }
        
        File root = new File(args[0]);
        
        if (!root.exists()){
            return;
        }
        if (!root.isDirectory()){
            return;
        }
        int port = 1958;
        List<String> indexFiles = List.of("index.gmi");

        FileRequestHandler fileHandler = new FileRequestHandler(root, indexFiles);
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket client = serverSocket.accept();
                clientHandler(client, fileHandler, root);
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private static void clientHandler(Socket client, FileRequestHandler fileHandler, File root){
        try (Socket socket = client; InputStream i = socket.getInputStream(); OutputStream o = socket.getOutputStream()){
            Request request = Request.parse(i);
            
            Reply reply = fileHandler.handle(request);
            reply.write(o);

            int statusCode = reply.getStatusCode() / 10;
            if (statusCode == 2){
                File file = fileHandler.getFileToSend();
                if (file != null){
                    FileInputStream fis = new FileInputStream(file);
                    fis.transferTo(o);
                    o.flush();
                    fis.close();
                }
            }
        } catch (IOException e){
            System.err.println("Connection Error");
        }
    }

    public void startPorxy() throws IOException {
        try (ServerSocket serverSocket = this.serverSocket){
            while (true){
                Socket client = serverSocket.accept();
                try (Socket socket = client; InputStream in = socket.getInputStream(); OutputStream out = socket.getOutputStream()){
                    Request request = Request.parse(in);
                    handler.handler(request, in, out);
                } catch (Throwable e){
                    Reply reply = new Reply(43, "Proxy Error");
                    reply.write(client.getOutputStream());
                }
            }
        }
    }
}
