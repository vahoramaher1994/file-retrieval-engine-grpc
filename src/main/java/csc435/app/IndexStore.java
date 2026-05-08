package csc435.app;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

// Data structure that stores a document number and the number of time a word/term appears in the document
class DocFreqPair {
    public long documentNumber;
    public long wordFrequency;

    public DocFreqPair(long documentNumber, long wordFrequency) {
        this.documentNumber = documentNumber;
        this.wordFrequency = wordFrequency;
    }
}

public class IndexStore {
    // TO-DO declare data structure that keeps track of the DocumentMap
    // TO-DO declare data structures that keeps track of the TermInvertedIndex
    // TO-DO declare two locks, one for the DocumentMap and one for the TermInvertedIndex
    
    private final HashMap<String, Long> pathToId = new HashMap<>();
    private final HashMap<Long, String> idToPath = new HashMap<>();
    private long documentCounter = 0;
    
    private final HashMap<String, HashMap<Long, Long>> termInvertedIndex = new HashMap<>();
    private final ReentrantLock docMapLock = new ReentrantLock();
    private final ReentrantLock indexLock = new ReentrantLock();

    public IndexStore() {
        // TO-DO initialize the DocumentMap and TermInvertedIndex members
    }

    public long putDocument(String documentPath) {
        
        // TO-DO assign a unique number to the document path and return the number
        // IMPORTANT! you need to make sure that only one thread at a time can access this method
        docMapLock.lock();
        try {
            if (pathToId.containsKey(documentPath)) {
                return pathToId.get(documentPath);
            }
            long docId = documentCounter++;
            pathToId.put(documentPath, docId);
            idToPath.put(docId, documentPath);
            return docId;
        } finally {
            docMapLock.unlock();
        }
    }

    public String getDocument(long documentNumber) {
       
        // TO-DO retrieve the document path that has the given document number
        docMapLock.lock();
        try {
            return idToPath.getOrDefault(documentNumber, "");
        } finally {
            docMapLock.unlock();
        }
    }

    public void updateIndex(long documentNumber, HashMap<String, Long> wordFrequencies) {
        // TO-DO update the TermInvertedIndex with the word frequencies of the specified document
        // IMPORTANT! you need to make sure that only one thread at a time can access this method
        indexLock.lock();
        try {
            for (String term : wordFrequencies.keySet()) {
                long freq = wordFrequencies.get(term);
                termInvertedIndex.putIfAbsent(term, new HashMap<>());
                termInvertedIndex.get(term).put(documentNumber, freq);
            }
        } finally {
            indexLock.unlock();
        }
    }


    public ArrayList<DocFreqPair> lookupIndex(String term) {
        ArrayList<DocFreqPair> results = new ArrayList<>();
        // TO-DO return the document and frequency pairs for the specified term
        indexLock.lock();
        try {
            HashMap<Long, Long> docMap = termInvertedIndex.getOrDefault(term, new HashMap<>());
            for (Map.Entry<Long, Long> entry : docMap.entrySet()) {
                results.add(new DocFreqPair(entry.getKey(), entry.getValue()));
            }
        } finally {
            indexLock.unlock();
        }
        return results;
    }
}


