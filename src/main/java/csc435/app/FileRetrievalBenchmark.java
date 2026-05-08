package csc435.app;

import java.util.ArrayList;

class BenchmarkWorker implements Runnable {
    // TO-DO declare a ClientProcessingEngine
    private final String serverIP;
    private final String serverPort;
    private final String datasetPath;
    private ClientProcessingEngine engine;
    private IndexResult indexResult;

    public BenchmarkWorker(String serverIP, String serverPort, String datasetPath) {
        this.serverIP = serverIP;
        this.serverPort = serverPort;
        this.datasetPath = datasetPath;
    }

    @Override
    public void run() {
        // TO-DO create a ClientProcessinEngine
        // TO-DO connect the ClientProcessingEngine to the server
        // TO-DO index the dataset
        try {
            engine = new ClientProcessingEngine();
            engine.connect(serverIP, serverPort);
            indexResult = engine.indexFolder(datasetPath);
        } catch (Exception e) {
            System.err.println("Worker error: " + e.getMessage());
        }

    }

    public void search() {
        // TO-DO perform search operations on the ClientProcessingEngine
        // TO-DO print the results and performance
    String[] queries = {
            "the",
            "mother",
            "father",
            "mother AND father",
            "baby",
            "mother AND father AND baby"
        };

        for (String query : queries) {
            System.out.println("Searching search " + query);

            ArrayList<String> terms = new ArrayList<>();
            for (String token : query.split("\\s+")) {
                if (!token.equalsIgnoreCase("AND")) {
                    terms.add(token);
                }
            }

            SearchResult result = engine.search(terms);
            System.out.printf("Search completed in %.2f seconds\n", result.executionTime);
            System.out.printf("Search results (top 10 out of %d):\n", result.documentFrequencies.size());

            for (DocPathFreqPair pair : result.documentFrequencies) {
                String fullPath = pair.documentPath;
                String clientNum = extractClientNum(fullPath);
                String relativePath = extractRelativePath(fullPath);
                System.out.printf("* client %s:%s:%d\n", clientNum, relativePath, pair.wordFrequency);
            }
        }
    }
    private String extractClientNum(String path) {
        int idx = path.indexOf("/client_");
        if (idx != -1) {
            int endIdx = path.indexOf("/", idx + 8);
            if (endIdx != -1) {
                return path.substring(idx + 8, endIdx);
            }
        }
        return "1";
    }

    private String extractRelativePath(String path) {
        int idx = path.indexOf("/client_");
        if (idx != -1) {
            int endIdx = path.indexOf("/", idx + 8);
            if (endIdx != -1) {
                return path.substring(endIdx + 1);
            }
        }
        return path;
    }


    public void disconnect() {
        // TO-DO disconnect the ClientProcessingEngine from the server
        if (engine != null) {
            engine.disconnect();
        }

    }
     public IndexResult getIndexResult() {
        return indexResult;
    }

}

public class FileRetrievalBenchmark {
    public static void main(String[] args)
    {
        //String serverIP;
        //String serverPort;
        //int numberOfClients;
        //ArrayList<String> clientsDatasetPath;

        // TO-DO extract the arguments from args
        // TO-DO measure the execution start time
        // TO-DO create and start benchmark worker threads equal to the number of clients
        // TO-DO join the benchmark worker threads
        // TO-DO measure the execution stop time and print the performance
        // TO-DO run search queries on the first client (benchmark worker thread number 1)
        // TO-DO disconnect all clients (all benchmakr worker threads)
        if (args.length < 4) {
            System.err.println("Usage: java FileRetrievalBenchmark <serverIP> <serverPort> <numClients> <dataset1> ... <datasetN>");
            System.exit(1);
        }

        String serverIP = args[0];
        String serverPort = args[1];
        int numClients = Integer.parseInt(args[2]);

        if (args.length != 3 + numClients) {
            System.err.println("Incorrect number of dataset paths provided.");
            System.exit(1);
        }

        ArrayList<BenchmarkWorker> workers = new ArrayList<>();
        ArrayList<Thread> threads = new ArrayList<>();

        for (int i = 0; i < numClients; i++) {
            BenchmarkWorker worker = new BenchmarkWorker(serverIP, serverPort, args[3 + i]);
            workers.add(worker);
            Thread t = new Thread(worker);
            threads.add(t);
        }

        long startTime = System.currentTimeMillis();

        for (Thread t : threads) {
            t.start();
        }

        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        long endTime = System.currentTimeMillis();
        double totalTime = (endTime - startTime) / 1000.0;

        long totalBytes = 0;
        for (BenchmarkWorker worker : workers) {
            IndexResult result = worker.getIndexResult();
            if (result != null) {
                totalBytes += result.totalBytesRead;
            }
        }

        System.out.printf("Completed indexing %d bytes of data\n", totalBytes);
        System.out.printf("Completed indexing in %.3f seconds\n", totalTime);

        // Perform search queries using first client
        if (!workers.isEmpty()) {
            workers.get(0).search();
        }

        // Disconnect all clients
        for (BenchmarkWorker worker : workers) {
            worker.disconnect();
        }

    }
}