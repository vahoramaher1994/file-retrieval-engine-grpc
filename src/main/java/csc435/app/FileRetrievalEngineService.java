package csc435.app;

import io.grpc.stub.StreamObserver;
import java.util.Map;
import java.util.HashMap;
import java.io.IOException;
import java.util.ArrayList;
public class FileRetrievalEngineService extends FileRetrievalEngineGrpc.FileRetrievalEngineImplBase {
    private IndexStore store;
    // TO-DO keep track of the client IDs
    
    public FileRetrievalEngineService(IndexStore store) {
        this.store = store;
    }

    @Override
    public void register(com.google.protobuf.Empty request, StreamObserver<RegisterRep> responseObserver) {
        responseObserver.onNext(doRegister());
        responseObserver.onCompleted();
    }

    @Override
    public void computeIndex(IndexReq request, StreamObserver<IndexRep> responseObserver) {
        responseObserver.onNext(doIndex(request));
        responseObserver.onCompleted();
    }

    @Override
    public void computeSearch(SearchReq request, StreamObserver<SearchRep> responseObserver) {
        responseObserver.onNext(doSearch(request));
        responseObserver.onCompleted();
    }

    private int nextClientId = 1;

    private synchronized RegisterRep doRegister() 
    // TO-DO generate a client ID
     //return the client ID as a RegisterRep reply
    {
    int assignedId = nextClientId++;
    return RegisterRep.newBuilder()
                      .setClientId(assignedId)
                      .build();
    }   

    private IndexRep doIndex(IndexReq request) {
    // TO-DO update global index with temporary index received from the request
    // TO-DO send an OK message as the reply
    String documentPath = request.getDocumentPath();
    int clientId = request.getClientId();
        HashMap<String, Long> wordFrequencies = new HashMap<>(request.getWordFrequenciesMap());

    long documentNumber = store.putDocument(documentPath);

    store.updateIndex(documentNumber, wordFrequencies);

    return IndexRep.newBuilder().setAck("OK").build();
    }

    private SearchRep doSearch(SearchReq request) {
        // TO-DO do lookup over the global index given the search term from the request
        // TO-DO send the results as the reply message

        //Get search terms
    var terms = request.getTermsList();
    if (terms.isEmpty()) {
        return SearchRep.newBuilder().build(); // Empty reply
    }

    // AND intersection + frequency sum
    HashMap<Long, Long> resultMap = new HashMap<>();

    for (int i = 0; i < terms.size(); i++) {
        var term = terms.get(i).toLowerCase();
        var docFreqList = store.lookupIndex(term);
        HashMap<Long, Long> currentMap = new HashMap<>();
        for (DocFreqPair pair : docFreqList) {
            currentMap.put(pair.documentNumber, pair.wordFrequency);
        }

        if (i == 0) {
            resultMap.putAll(currentMap);
        } else {
            resultMap.keySet().removeIf(docId -> !currentMap.containsKey(docId));
            for (Long docId : new ArrayList<>(resultMap.keySet())) {
                resultMap.put(docId, resultMap.get(docId) + currentMap.get(docId));
            }
        }
    }

    //top 10 sorted DocumentResult 
    var sortedResults = resultMap.entrySet().stream()
        .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
        .limit(10)
        .map(entry -> DocumentResult.newBuilder()
            .setDocumentPath(store.getDocument(entry.getKey()))
            .setTotalFrequency(entry.getValue())
            .build())
        .toList();

    return SearchRep.newBuilder().addAllResults(sortedResults).build();
}

}
