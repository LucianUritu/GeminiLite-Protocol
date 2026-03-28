package gemini_lite.protocol;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;



public class ProxyRequestHandle {
    public Reply handler(Request request, InputStream clientInput, OutputStream clientOutput) throws IOException{
        URI currentUri = request.getUri();
        while (true){
            String host = currentUri.getHost();
            if (host == null || host.isEmpty()){
                Reply reply = new Reply(43, "Host now known");
                reply.write(clientOutput);
                return reply;
            }

            int port = currentUri.getPort();
            if (port == -1){
                port = 1958;
            }

            try (Socket s = new Socket(host, port)) {
                InputStream input = s.getInputStream();
                OutputStream output = s.getOutputStream();

                Request currentRequest = new Request(currentUri);
                currentRequest.write(output);
                output.flush();

                Reply reply = Reply.parse(input);
                int statusCode = reply.getStatusCode() / 10;

                if(statusCode == 1){
                    reply.write(clientOutput);
                    clientOutput.flush();
                    
                    String clientLine;
                    clientLine = Request.readLine(clientInput);
                    output.write((clientLine + "\r\n").getBytes(StandardCharsets.US_ASCII));
                    output.flush();

                    continue;
                } else if (statusCode == 2){
                    reply.write(clientOutput);
                    input.transferTo(clientOutput);
                    return null;
                } else if (statusCode == 3){
                    String location = reply.getMeta();
                    currentUri = currentUri.resolve(URI.create(location));
                    continue;
                } else if (statusCode == 4){
                    reply.write(clientOutput);
                    input.transferTo(clientOutput);
                    return null;
                }
                
                reply.write(clientOutput);
                input.transferTo(clientOutput);
                return null;
            }
        }
    }
}