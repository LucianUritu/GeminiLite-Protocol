package gemini_lite.protocol;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class Request {
    private final URI uri;

    public Request(URI uri){
        this.uri = Objects.requireNonNull(uri);
    }

    public URI getUri(){
        return uri;
    }

    @Override
    public String toString(){
        return uri.toString();
    }

    public static String readLine(InputStream input) throws IOException {
        StringBuilder text = new StringBuilder();
        int b;
        int prev = -1;

        while ((b = input.read()) != -1) {
            text.append((char) b);
            if(b == '\n' && prev == '\r'){
                if(text.length() > 2){
                    text.setLength(text.length() - 2); //witohut \r\n
                } else {
                    text.setLength(0);
                }
                return text.toString();
            }
            prev = b;
        }
        return null;
    }  

    public static Request parse(InputStream input) throws IOException {
        String text = readLine(input);
        
        if(text == null || text.isBlank()){
            throw new Exception("request line is null or is missing");
        }
        
        if(text.length() > 1024){
            new Reply(59, "URI too long");
        }
        

        final URI u;

        try {
            u = URI.create(text);
        } catch (IllegalArgumentException e){
            throw new Exception("invalid URI: " + e.getMessage(), e);
        }

        if (u.getScheme() == null || u.getHost() == null){
            throw new Exception("request = URI + HOST");
        }

        return new Request(u);
    }

    public void write(OutputStream output) throws IOException {
        StringBuilder string = new StringBuilder();
        string.append(uri.toString());
        string.append("\r\n");
        byte[] bytes = string.toString().getBytes(StandardCharsets.US_ASCII);
        output.write(bytes);
        output.flush();
    }
}