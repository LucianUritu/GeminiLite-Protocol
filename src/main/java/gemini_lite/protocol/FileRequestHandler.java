package gemini_lite.protocol;


import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.List;

public class FileRequestHandler {
    
    private final File root;
    private final List<String> indexFiles;
    private File fileToSend;

    public FileRequestHandler(File root, List<String> indexFiles)  {
        this.root = root;
        this.indexFiles = indexFiles;
    }

    public File getFileToSend(){
        return fileToSend;
    }

    public Reply handle(Request request) {
        try{
            URI uri = request.getUri();
            String path = uri.getPath();

            if(path == null){
                path = "/";
            }

            File target = new File(root, path.substring(1)); 
            String rootPath = root.getCanonicalPath();
            String targetPath = target.getCanonicalPath();

            if (targetPath.startsWith(rootPath) == false){
                System.err.println("target path does not start with root path");
                return new Reply(51, "Not Found");
            }

            if(target.exists() == false){
                System.err.println("target does not exist");
                return new Reply(51, "Not Found");
            }

            fileToSend = null;

            if(target.isDirectory()){
                for (String index : indexFiles){
                    File indexFile = new File(target, index);
                    if (indexFile.exists()){
                        if (indexFile.isFile()){
                            if(indexFile.canRead()){
                                fileToSend = indexFile;
                                return new Reply(20, getMediaType(fileToSend));
                            }
                        }
                    }
                }
            } else {
                if (target.isFile()){
                    if(target.canRead()){
                        fileToSend = target;
                        return new Reply(20, getMediaType(fileToSend));
                    }
                }
            }
            System.err.println("error, status code 51");
            return new Reply(51, "Not Found");
        } catch (IOException e){
            System.err.println("error, status code 50: " + e.getMessage());
            return new Reply(50, "Invalid");
        }
    }

    private static String getMediaType(File f){
        String name = f.getName();
        String nameToLowerCases = name.toLowerCase();

        if(nameToLowerCases.endsWith(".gmi")){
            return "text/gemini";
        } else if(nameToLowerCases.endsWith(".txt")){
            return "text/plain";
        } else {
            return "application/octet-stream";
        }
    }
}
