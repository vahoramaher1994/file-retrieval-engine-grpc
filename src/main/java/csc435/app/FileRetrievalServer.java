package csc435.app;
import java.util.ArrayList;
public class FileRetrievalServer
{
    public static void main( String[] args )
    {
        // TO-DO change server port to a non-privileged port from args[0]
        if (args.length != 1) {
            System.err.println("Usage: java FileRetrievalServer <port>");
            System.exit(1);
        }

        int serverPort;
        try {
            serverPort = Integer.parseInt(args[0]);
            if (serverPort < 1024 || serverPort > 65535) {
                throw new IllegalArgumentException("Please use a non-privileged port between 1024 and 65535.");
            }
        } catch (NumberFormatException e) {
            System.err.println("Port must be a valid integer.");
            return;
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return;
        }

        IndexStore store = new IndexStore();
        ServerProcessingEngine engine = new ServerProcessingEngine(store);
        ServerAppInterface appInterface = new ServerAppInterface(engine);
        
        // create a thread that runs the gRPC server
        engine.initialize(serverPort);

        // read commands from the user
        appInterface.readCommands();
    }
}
