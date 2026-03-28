package gemini_lite.engine;

import gemini_lite.protocol.Reply;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import gemini_lite.protocol.Exception;


public class Engine {
    
    public Engine(){

    }

    public int processState(InputStream i, OutputStream o) throws IOException, InterruptedException{
        Reply reply;
        try {
            reply = Reply.parse(i);
        } catch (Exception e){
            return 1;
        }

        int code = reply.getStatusCode();
        String meta = reply.getMeta();
        
        if (meta == null){
            meta = "";
        }

        int classCode = code / 10;

        while(classCode == 1){

            if (meta.isEmpty()){
                return 1;
            }

            String userLine = readLine(i);
            
            if (userLine == null){
                userLine = "";
            }

            o.write(userLine.getBytes(StandardCharsets.US_ASCII));
            o.write('\r');
            o.write('\n');
            o.flush();

            reply = Reply.parse(i);
            code = reply.getStatusCode();
            meta = reply.getMeta();

            if (meta == null){
                meta = "";
            }

            classCode = code / 10;
        } 
        
        if (classCode == 2){ 
            if (meta.isEmpty()){
                return 1;
            }

            byte[] arr = new byte[4096];
            int character;
            while ((character = i.read(arr)) != -1){
                System.out.write(arr, 0, character);
            }
            System.out.flush();
            return 0;
            
        } else if (classCode == 3){
            if (meta.isEmpty()){
                return 1;
            }
            
            String redirectUrl = meta;
            if (redirectUrl.isBlank()){
                return 1;
            }
            System.out.println("Redirect to: " + redirectUrl);
            return 2;
        } else if (classCode == 4){
            int waitSeconds = 1;
            
            if (code == 44){
                try {
                    waitSeconds = Integer.parseInt(meta.trim());
                } catch (NumberFormatException e){
                    waitSeconds = 1;
                }
            }
            System.err.println("Temporary failure. Retrying!");
            Thread.sleep(waitSeconds * 1000L);

            return 1;
        } else {
            System.err.println("Not known status code");
            return 1;
        }
    }

    private static String readLine(InputStream i) throws IOException{
        if (i == null){
            return null;
        }

        StringBuilder sb = new StringBuilder();
        int character;
        while ((character = i.read()) != -1){
            if (character == '\r'){
                continue;
            }
            if (character == '\n'){
                break;
            }
            sb.append((char) character);
        }

        return sb.toString();
    }
}
