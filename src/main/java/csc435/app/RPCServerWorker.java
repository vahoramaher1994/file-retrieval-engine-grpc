package csc435.app;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
public class RPCServerWorker implements Runnable {
    private IndexStore store;
    // TO-DO keep track of the gRPC Server object
    private Server grpcServer;
    private final int port;
    public RPCServerWorker(IndexStore store, int port) {
        this.store = store;
        this.port = port;
    }

    @Override
    public void run() {
        // TO-DO build the gRPC Server
        // TO-DO register the FileRetrievalEngineService service with the gRPC Server
        // TO-DO start the gRPC Server
        try {
           
        grpcServer = Grpc.newServerBuilderForPort(port, InsecureServerCredentials.create())
        .addService(new FileRetrievalEngineService(store))
        .build()
        .start();

            System.out.println("gRPC Server started on port " + port);
            System.out.print("> ");
            grpcServer.awaitTermination();
        } catch (Exception e) {
            System.err.println("gRPC Server failed: " + e.getMessage());
            System.out.print("> ");
        }
    }

    public void shutdown() {
        // TO-DO shutdown the gRPC server
        // TO-DO wait for the gRPC server to shutdown
         if (grpcServer != null) {
            grpcServer.shutdown();
            try {
                grpcServer.awaitTermination();
            } catch (InterruptedException e) {
                System.err.println("gRPC shutdown interrupted");
            }
        }
    }
}
