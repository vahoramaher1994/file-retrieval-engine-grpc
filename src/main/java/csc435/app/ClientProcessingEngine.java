package csc435.app;

import csc435.app.FileRetrievalEngineGrpc.FileRetrievalEngineBlockingStub;

import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;

import com.google.protobuf.Empty;
import csc435.app.FileRetrievalEngineGrpc;
import csc435.app.RegisterRep;
import java.util.Map;
import java.io.IOException;
import java.util.HashMap;
import java.util.Scanner;
import java.io.File;
import java.util.ArrayList;

class IndexResult {
    public double executionTime;
    public long totalBytesRead;

    public IndexResult(double executionTime, long totalBytesRead) {
        this.executionTime = executionTime;
        this.totalBytesRead = totalBytesRead;
    }
}

class DocPathFreqPair {
    public String documentPath;
    public long wordFrequency;

    public DocPathFreqPair(String documentPath, long wordFrequency) {
        this.documentPath = documentPath;
        this.wordFrequency = wordFrequency;
    }
}

class SearchResult {
    public double executionTime;
    public ArrayList<DocPathFreqPair> documentFrequencies;

    public SearchResult(double executionTime, ArrayList<DocPathFreqPair> documentFrequencies) {
        this.executionTime = executionTime;
        this.documentFrequencies = documentFrequencies;
    }
}

public class ClientProcessingEngine {
    // TO-DO keep track of the connection
    ManagedChannel channel;
    FileRetrievalEngineBlockingStub stub;
    private long clientID;

    public ClientProcessingEngine() { }

    public IndexResult indexFolder(String folderPath) {
        // TO-DO get the start time
        // TO-DO crawl the folder path and extrac all file paths
        // TO-DO for each file extract all terms/words and count their frequencies
        // TO-DO increment the total number of bytes read
        // TO-DO for each file perform a remote procedure call to the server by calling the gRPC client stub
        // TO-DO get the stop time and calculate the execution time
        // TO-DO return the execution time and the total number of bytes read
        long totalBytes = 0;
        long startTime = System.currentTimeMillis();

        File root = new File(folderPath);
        ArrayList<File> files = new ArrayList<>();
        crawl(root, files);

        for (File file : files) {
        totalBytes += file.length();
        HashMap<String, Long> freqMap = new HashMap<>();

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] tokens = line.split("[^a-zA-Z0-9_-]+");
                for (String token : tokens) {
                    if (token.length() > 3) {
                        token = token.toLowerCase();
                        freqMap.put(token, freqMap.getOrDefault(token, 0L) + 1);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + file.getPath());
            continue;
        }

        IndexReq.Builder reqBuilder = IndexReq.newBuilder()
                .setClientId((int) clientID)
                .setDocumentPath(file.getPath());

        for (Map.Entry<String, Long> entry : freqMap.entrySet()) {
            reqBuilder.putWordFrequencies(entry.getKey(), entry.getValue());
        }

        try {
            IndexRep response = stub.computeIndex(reqBuilder.build());
            if (!response.getAck().equalsIgnoreCase("OK")) {
                System.err.println("Index failed for: " + file.getPath());
            }
        } catch (Exception e) {
            System.err.println("gRPC error for file: " + file.getPath());
        }
        }

        long endTime = System.currentTimeMillis();
        return new IndexResult((endTime - startTime) / 1000.0, totalBytes);
    }

    private void crawl(File current, ArrayList<File> txtFiles) {
    if (current.isDirectory()) {
        File[] children = current.listFiles();
        if (children != null) {
            for (File child : children) {
                crawl(child, txtFiles);
            }
        }
    } else if (current.isFile() && current.getName().endsWith(".txt")) {
        txtFiles.add(current);
    }
    }
    
    public SearchResult search(ArrayList<String> terms) {
        // TO-DO get the start time
        // TO-DO perform a remote procedure call to the server by calling the gRPC client stub
        // TO-DO get the stop time and calculate the execution time
        // TO-DO return the execution time and the top 10 documents and frequencies
    long startTime = System.currentTimeMillis();

    SearchReq request = SearchReq.newBuilder()
        .addAllTerms(terms.stream().map(String::toLowerCase).toList())
        .build();

    SearchRep response = stub.computeSearch(request);

    ArrayList<DocPathFreqPair> results = new ArrayList<>();
    for (DocumentResult docResult : response.getResultsList()) {
        results.add(new DocPathFreqPair(docResult.getDocumentPath(), docResult.getTotalFrequency()));
    }

    long endTime = System.currentTimeMillis();
    return new SearchResult((endTime - startTime) / 1000.0, results);
    }

    public long getInfo() {
        // TO-DO return the client ID

        return clientID;
    }

    public void connect(String serverIP, String serverPort) {
        // TO-DO create communication channel with the gRPC Server
        // TO-DO create gRPC client stub
        // TO-DO perform a remote procedure call to the server by calling the gRPC client stub
        // TO-DO store the client ID
        this.channel = Grpc.newChannelBuilder(
        serverIP + ":" + serverPort,
        InsecureChannelCredentials.create()
        ).build();

        this.stub = FileRetrievalEngineGrpc.newBlockingStub(channel);

        RegisterRep response = stub.register(Empty.newBuilder().build());
        this.clientID = response.getClientId();
    }

    public void disconnect() {
    if (channel != null) {
        channel.shutdown();
    }
}
}
