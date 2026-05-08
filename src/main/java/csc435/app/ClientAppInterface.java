package csc435.app;

import java.lang.System;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.io.IOException;
public class ClientAppInterface {
    private ClientProcessingEngine engine;

    public ClientAppInterface(ClientProcessingEngine engine) {
        this.engine = engine;

        // TO-DO implement constructor
        // keep track of the connection with the client
    }

    public void readCommands() {
        // TO-DO implement the read commands method
        Scanner sc = new Scanner(System.in);
        String command;
        
        while (true) {
            System.out.print("> ");
            
            // read from command line
            command = sc.nextLine().trim();

            // if the command is quit, terminate the program       
            if (command.equalsIgnoreCase("quit")) {
                break;
            }

            // if the command begins with connect, connect to the given server
                // TO-DO implement index operation
                // call the connect method from the server side engine
                if (command.startsWith("connect ")) {
                String[] tokens = command.split("\\s+");
                if (tokens.length != 3) {
                    System.out.println("Usage: connect <serverIP> <port>");
                    continue;
                }
                String serverIP = tokens[1];
                String serverPort = tokens[2];
                engine.connect(serverIP, serverPort);
                System.out.println("Connection successful!");
                continue;
            }


            // if the command begins with get_info, print the client ID
            //if (command.length() >= 7 && command.substring(0, 8).compareTo("get_info") == 0) {
                // TO-DO parse command cand call getInfo on the processing engine
                // TO-DO print the client ID
                if (command.equalsIgnoreCase("get_info")) {
                long clientID = engine.getInfo();
                System.out.println("Client ID: " + clientID);
                continue;
            }
            
            // if the command begins with index, index the files from the specified directory
            //if (command.length() >= 5 && command.substring(0, 5).compareTo("index") == 0) {
                // TO-DO implement index operation
                // call the index method on the serve side engine and pass the folder to be indexed
                if (command.startsWith("index ")) {
                String folderPath = command.substring(6).trim();
                IndexResult result = engine.indexFolder(folderPath);
                System.out.printf("Completed indexing %d bytes of data\n", result.totalBytesRead);
                System.out.printf("Completed indexing in %.3f seconds\n", result.executionTime);
                continue;
            }

            

            // if the command begins with search, search for files that matches the query
            //if (command.length() >= 6 && command.substring(0, 6).compareTo("search") == 0) {
                // TO-DO implement index operation
                // extract the terms and call the server side engine method to search the terms for files
                
            // search command
            if (command.startsWith("search ")) {
                String query = command.substring(7).trim();
                if (query.isEmpty()) {
                    System.out.println("Please provide one or more search terms.");
                    continue;
                }

                String[] tokens = query.split("\\s+");
                ArrayList<String> terms = new ArrayList<>();
                for (String token : tokens) {
                    if (!token.equalsIgnoreCase("AND")) {
                        terms.add(token);
                    }
                }

                if (terms.isEmpty()) {
                    System.out.println("No valid search terms.");
                    continue;
                }

                SearchResult result = engine.search(terms);
                System.out.printf("Search completed in %.2f seconds\n", result.executionTime);

                if (result.documentFrequencies.isEmpty()) {
                    System.out.println("Search results (top 10 out of 0):");
                } else {
                    System.out.printf("Search results (top 10 out of %d):\n", result.documentFrequencies.size());
                    for (DocPathFreqPair pair : result.documentFrequencies) {
                        String fullPath = pair.documentPath;
                        String clientNum = extractClientNum(fullPath);
                        String relativePath = extractRelativePath(fullPath);
                        System.out.printf("* client %s:%s:%d\n", clientNum, relativePath, pair.wordFrequency);
                    }
                }
                continue;
            }

            System.out.println("unrecognized command!");
        }

        sc.close();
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

}
