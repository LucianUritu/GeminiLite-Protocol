package gemini_lite.protocol;

import java.io.IOException;

public class Exception extends IOException {
    public Exception(String message){
        super(message);
    }
    public Exception(String message, Throwable cause){
        super(message, cause);
    }
}
