package gemini_lite.protocol;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class Reply {
    private final int statusCode;
    private final String meta;

    public Reply(int statusCode, String meta){
        this.statusCode = statusCode;
        this.meta = Objects.requireNonNull(meta);
    }

    public int getStatusCode(){
        return statusCode;
    }

    public String getMeta(){
        return meta;
    }
    
    @Override
    public String toString(){
        return (statusCode + " " + meta);
    }

    

    public static Reply parse(InputStream input) throws IOException {
        String text = Request.readLine(input);
        
        if (text == null || text.length() < 2){
            throw new Exception("too short status line or is missing");
        }

        String codeStr = text.substring(0, 2);
        int code;
        try {
            code = Integer.parseInt(codeStr); 
        } catch (NumberFormatException e){
            throw new Exception("invalid status code: " + codeStr, e);
        }

        String meta = "";
        if (text.length() == 2){
            meta = "";
        } else {
            if (text.charAt(2) != ' '){
                throw new Exception("Wrong format. Missing space");
            }
            meta = text.length() > 3 ? text.substring(3) : "";
        }

        return new Reply(code, meta);
    }

    public void write(OutputStream output) throws IOException {
        String text = (statusCode + " " + meta);
        output.write(text.getBytes(StandardCharsets.US_ASCII));
        output.write('\r');
        output.write('\n');
        output.flush();
    }
}
