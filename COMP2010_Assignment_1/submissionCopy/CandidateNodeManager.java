package election;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public class CandidateNodeManager {
    CandidateNodeList head;
    int[] bannedCandidates; 

    public CandidateNodeManager() {
        this.head = null;
        this.bannedCandidates = null;
    }

    /**
     * Add a candidate to candidate list.
     * @param candidate
     */
    public void addCandidate(Candidate candidate) {
        if(candidate == null) {
            return;        
        } 
        
        if(this.head == null) {
            this.head = new CandidateNodeList(candidate);
            return;
        } 

        CandidateNodeList temp = this.head; // for traversal
        CandidateNodeList append = new CandidateNodeList(candidate); // for appending

        while(temp.getNext() != null) { 
            temp = temp.getNext();
        }

        temp.setNext(append); 
    }

    /**
     * Find and return the candidate in the candidate list with
     * the specified candidateNumber.
     * 
     * If the candidateNumber does not match any stored candidates,
     * then you should return null.
     * @param candidateNumber
     * @return The candidate or null.
     */
    public Candidate findCandidate(int candidateNumber) {
        CandidateNodeList temp = findCandidateNode(candidateNumber);

        if(temp == null) {
            return null;
        } 

        return temp.getCandidate();
    }

    /**
     * Find and return the candidate node list object in the candidate node list with
     * the specified candidateNumber.
     * 
     * If the candidateNumber does not match any stored candidate node list object,
     * then return null.
     * @param candidateNumber
     * @return The correct CandidateNodeList object or null.
     */
    private CandidateNodeList findCandidateNode(int candidateNumber) {
        if((this.head == null) || (this.head.getCandidate() == null)) {
            return null;
        }

        CandidateNodeList temp = this.head;

        while((temp != null) && (temp.getCandidate().getCandidateNumber() != candidateNumber)) {
            temp = temp.getNext();
        } 

        return temp;
    }

    /**
     * Remove the stored candidate with the specified candidateNumber
     * (if any).
     * @param candidateNumber
     */
    public void removeCandidateByNumber(int candidateNumber) {
        if(this.head == null) {
            return;
        }
        
        if(this.head.getCandidate().getCandidateNumber() == candidateNumber) { 
            this.head = this.head.getNext(); 
            return;
        }

        CandidateNodeList temp = this.head; 

        while(temp.getNext() != null) {
            if(temp.getNext().getCandidate().getCandidateNumber() == candidateNumber) {
                temp.setNext(temp.getNext().getNext()); 
                break;
            }
            temp = temp.getNext();
        }
    }

    /**
     * @return the number of candidates in the list.
     */
    public int countCandidates() {
        if(this.head == null) {
        return 0;
        }

        int counter = 0;
        CandidateNodeList temp = this.head;

        while(temp != null) {
            counter++;
            temp = temp.getNext();
        }

        return counter;
    }

    /**
     * Determine if a candidate (specified by candidateNumber)
     * is banned.
     * @param candidateNumber
     * @return true if the candidate is banned, false otherwise.
     */
    public boolean isCandidateBanned(int candidateNumber) {
        if(bannedCandidates == null) { // if list not initialised
            return false;
        }

        for(int i = 0; i < bannedCandidates.length; i++) {
            if(bannedCandidates[i] == candidateNumber) {
                return true;
            }
        }

        return false;
    }

    /**
     * Ban the candidate with the specified candidateNumber.
     * @param candidateNumber
     */
    public void banCandidate(int candidateNumber) {
        if(bannedCandidates != null) {
            for(int i = 0; i < bannedCandidates.length; i++) {
                if(candidateNumber == bannedCandidates[i]) {
                    return; // return early if candidate already banned
                }
            }
        }

        int[] temp;

        // if not initialised: temp = .length of 1, else temp = bannedCandidates.length + 1
        if(bannedCandidates == null) {
            temp = new int[1];
        } else {
            int capacity = bannedCandidates.length + 1;
            temp = new int[capacity];        
            
            for(int i = 0; i < bannedCandidates.length; i++) {
                temp[i] = bannedCandidates[i];
            }
        }
        
        bannedCandidates = temp;
        bannedCandidates[bannedCandidates.length - 1] = candidateNumber; // adding new ID to new empty slot

        // remove all votes for the banned candidate
        CandidateNodeList current = this.head;
        while(current != null) {
            if(current.getCandidate().getCandidateNumber() == candidateNumber){
                while(current.getCandidate().getVotes() > 0){
                    current.getCandidate().removeVote();
                }
            }
            current = current.getNext();
        }
    }

    /**
     * Find and return the candidate with the most votes.
     * @return the candidate with the most votes.
     */
    public Candidate getLeader() {
        if(this.head == null) { // check first (head) node
            return null;
        }

        Candidate currentLeader = this.head.getCandidate();

        if(this.head.getNext() == null) { // check second node
            return currentLeader;
        }

        CandidateNodeList temp = this.head.getNext();

        while(temp != null) {
            if(temp.getCandidate().getVotes() > currentLeader.getVotes()) {
                currentLeader = temp.getCandidate();
            }
            temp = temp.getNext();
        }

        return currentLeader;
    }

    /**
     * Populate the candidate list from the data found in the specified
     * `filePath`. Refer to the files within the data directory to
     * understand its format.
     * @param filePath
     */
    public void readCandidatesFromFile(Path filePath) {
        
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filePath.toString()));

            reader.readLine(); // skip initial header column
            String line = reader.readLine();

            // iterate through file until a populated line is found
            while(line != null && line.trim().isEmpty()) {
                line = reader.readLine();
            }

            if(line == null) {
                reader.close();
                return; // no valid data in file
            }
            
            String[] parts = line.split(",");

            Candidate firstCandidate = new Candidate(parts[1], Integer.parseInt(parts[0]), parts[2]);
            this.head = new CandidateNodeList(firstCandidate);

            while((line = reader.readLine()) != null) {
                while (line != null && line.trim().isEmpty()) {
                    line = reader.readLine();
                }

                if(line == null) {
                    break;
                }
                
                parts = line.split(",");

                Candidate candidate = new Candidate(parts[1], Integer.parseInt(parts[0]), parts[2]);
                CandidateNodeList newNode = new CandidateNodeList(candidate); 
                CandidateNodeList temp = this.head;

                while(temp.getNext() != null) {
                    temp = temp.getNext();
                }

                temp.setNext(newNode);
            }

            reader.close();

        } catch (IOException e) {
            System.out.println("Error reading the file.");
            e.printStackTrace();
        }
    }

    /**
     * Add votes to candidates based on the candidate numbers found in
     * the specified `filePath`.
     * @param filePath
     */
    public void readVotesFromBallot(Path filePath) {
        
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filePath.toString()));
            String line;

            while((line = reader.readLine()) != null) {
                // if empty or whitespace, skip to next iteration
                if(line.trim().isEmpty()) { 
                    continue;
                }
                
                int candidateNumber = Integer.parseInt(line.trim()); 
                CandidateNodeList temp = this.head;

                temp = findCandidateNode(candidateNumber);

                // checking if correct candidate was found
                if(temp != null){
                    temp.getCandidate().addVote();
                }
            }

            reader.close();

        } catch(IOException e) {
            System.out.println("Error reading the file.");
            e.printStackTrace(); 
        }
    }
    
    /**
     * Remove votes from candidates based on the candidate numbers found in
     * the specified `filePath`.
     * @param filePath
     */
    public void discardBallot(Path filePath) {
        
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filePath.toString()));
            String line;

            while((line = reader.readLine()) != null) {
                if(line.trim().isEmpty()) { 
                    continue;
                }
                
                int candidateNumber = Integer.parseInt(line.trim()); 
                CandidateNodeList temp = this.head;

                temp = findCandidateNode(candidateNumber);
                
                if(temp != null){
                    temp.getCandidate().removeVote();
                }
            }

            reader.close();

        } catch(IOException e) {
            System.out.println("Error reading the file.");
            e.printStackTrace(); 
        }
    }

    /**
     * Sort the candidate list in descending order.
     * Note: You must not use arrays, instead sorting the nodes directly in the list.
     */
    public void sortCandidatesByVotes() {
        this.head = mergeSort(this.head);
    }

    private CandidateNodeList mergeSort(CandidateNodeList head) {
        if(head == null || head.getNext() == null){ // base case: list null or only one node.
            return head;
        }

        CandidateNodeList secondHalf = split(head);

        head = mergeSort(head);
        secondHalf = mergeSort(secondHalf);

        return merge(head, secondHalf);
    }

    /**
     * Split the given candidate node list into two halves and return the head (midpoint + 1)
     * of the second half.
     * 
     * The original list is modified to terminate at the midpoint.
     * 
     * @param head - the head of list to split.
     * @return head of second half.
     */
    private CandidateNodeList split(CandidateNodeList head) {
        CandidateNodeList slow = head;
        CandidateNodeList fast = head;

        // find list middle
        while(fast != null && fast.getNext() != null) {
            fast = fast.getNext().getNext();

            if(fast != null) {
                slow = slow.getNext();
            }
        }

        CandidateNodeList secondHalf = slow.getNext();
        slow.setNext(null); // split list
        return secondHalf;
    }

    /**
     * Merge two candidate node lists into a single list, sorted
     * in descending order of votes.
     * 
     * @param firstList
     * @param secondList
     * @return head of the merged, ordered list.
     */
    private CandidateNodeList merge(CandidateNodeList firstList, CandidateNodeList secondList) {
        if(firstList == null) { 
            return secondList; 
        }
        
        if(secondList == null) { 
            return firstList; 
        }

        CandidateNodeList head;
        CandidateNodeList tail;

        // initialising head with highest value
        if(firstList.getCandidate().getVotes() >= secondList.getCandidate().getVotes()) {
            head = firstList;
            firstList = firstList.getNext();
        } else {
            head = secondList;
            secondList = secondList.getNext();
        }

        tail = head;

        while(firstList != null && secondList != null) {
            if(firstList.getCandidate().getVotes() >= secondList.getCandidate().getVotes()) {
                tail.setNext(firstList);
                firstList = firstList.getNext();
                
            } else {
                tail.setNext(secondList);
                secondList = secondList.getNext();
            }

            tail = tail.getNext();
        }
       
        // attach remaining list
        if(firstList == null) {
            tail.setNext(secondList);

        } else {
            tail.setNext(firstList);
        }

        return head;
    }
}