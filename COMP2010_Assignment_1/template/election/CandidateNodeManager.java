package election;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public class CandidateNodeManager {
    CandidateNodeList head;
    int[] bannedCandidates; // instance variables are deferred until they are used - Lazy Initialisation!

    //Lazy initialization is not just about saving memory—it’s about deferring cost, improving performance characteristics, and accurately modelling when data should exist.

    public CandidateNodeManager() {
        this.head = null;
        this.bannedCandidates = null;
    }

    /**
     * Add a candidate to candidate list.
     * @param candidate
     */
    public void addCandidate(Candidate candidate) {
        if(candidate == null){
            return;        
        } 
        
        if(this.head == null) {
            this.head = new CandidateNodeList(candidate);
            return;
        } 

        CandidateNodeList temp = this.head; // for traversal
        CandidateNodeList append = new CandidateNodeList(candidate); //for appending

        while(temp.getNext() != null) { // must stop at 1 before null to create a successful attachment.
            temp = temp.getNext();
        }

        // temp is now in the correct position. 
        // Assign the passed candidate to temp.

        temp.setNext(append); // temp pointer is at the end of global list var. 
        // Setting its "next" to another list instance will also do the same for the global list (which is what we want).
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
        //If the list is null, or the candidate in the list is null, return null.
        if((this.head == null) || (this.head.getCandidate() == null)){
            return null;
        }

        CandidateNodeList temp = this.head;

        //While the candidate number is not equivalent to the candidateNumber passed, traverse list.
        while((temp != null) && (temp.getCandidate().getCandidateNumber() != candidateNumber)){
            temp = temp.getNext();
        } 

        if(temp == null) { // if candidate not found, return null.
            return null;
        }

        return temp.getCandidate(); // return the candidate wrapped in that node.
    }

    /**
     * Remove the stored candidate with the specified candidateNumber
     * (if any).
     * @param candidateNumber
     */
    public void removeCandidateByNumber(int candidateNumber) {
        if(this.head == null){  // head is null - stop
            return;
        }
        
        if(this.head.getCandidate().getCandidateNumber() == candidateNumber){ // if the head is the target...
            this.head = this.head.getNext(); // head.next = head.next.next
            return; // stop after this
        }

        CandidateNodeList temp = this.head; // traversal pointer

        // stop 1 early because our search offset is +1.
        while(temp.getNext() != null){
            // if the node in front of the one we are currently on has the number we are looking for...
            if(temp.getNext().getCandidate().getCandidateNumber() == candidateNumber) {
                temp.setNext(temp.getNext().getNext()); // node.next = node.next.next
                break;
            }
            temp = temp.getNext();
        }
    }

    /**
     * @return the number of candidates in the list.
     */
    public int countCandidates() {
        if(this.head == null){
        return 0;
        }

        // this.head != null. Thus, this.head must have AT LEAST 1 node.
        // so, initialise counter to 1.

        // CORRECTION: actually, because we are incrementing counter each iteration of the while loop, we actually have to start at 0.
        // counting should only start during the loop. Not before!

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
        //Edge case: bannedCandidates[] has no IDs in it yet - i.e., no banned candidates. Therefore the length of bannedCandidates[] is NULL.
        if(bannedCandidates == null) {
            return false;
        }

        for(int i = 0; i < bannedCandidates.length; i++){
            if(bannedCandidates[i] == candidateNumber){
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
        // checking if candidate is already banned
        if(bannedCandidates != null) {
            for(int i = 0; i < bannedCandidates.length; i++){
                if(candidateNumber == bannedCandidates[i]) {
                    return;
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
            
            for(int i = 0; i < temp.length - 1; i++) {
                temp[i] = bannedCandidates[i];
            }
        }
        
        // overwriting bannedCandidates with new array (old values + 1 extra empty slot)
        bannedCandidates = temp;

        // adding new ID to that extra empty slot
        bannedCandidates[bannedCandidates.length - 1] = candidateNumber;

        // extra marks: wipe the banned candidate's votes!
        CandidateNodeList temp2 = this.head;
        while(temp2 != null) {
            if(temp2.getCandidate().getCandidateNumber() == candidateNumber){
                while(temp2.getCandidate().getVotes() > 0){
                    temp2.getCandidate().removeVote();
                }
            }
            temp2 = temp2.getNext();
        }
    }

    /**
     * Find and return the candidate with the most votes.
     * @return
     */
    public Candidate getLeader() {
        if(this.head == null) { // check overall list wrapper
            return null;
        }

        Candidate currentLeader = this.head.getCandidate();

        if(this.head.getNext() == null) { // check SECOND overall list wrapper
            return currentLeader;
        }

        // if we reach this part of the code, the only thing that could happen is that there is a linked list with at least 2 candidates in it. 
        // safe to assign temp pointer to SECOND candidate (to start while loop comparisons).
        // 2 null checks are used because I am playing it conservative. I'm not entirely sure about the structure's invariants because I: 1) didnt design the structure myself, and 2) dont have the time to check.

        CandidateNodeList temp = this.head.getNext();

        while(temp != null){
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
        
        try{
            BufferedReader reader = new BufferedReader(new FileReader(filePath.toString()));

            reader.readLine(); // read initial header column. Do nothing. Skip.
            String line = reader.readLine();

            while(line != null && line.trim().isEmpty()) {
                line = reader.readLine();
            }

            if(line == null) {
                reader.close();
                return; // no valid data in file
            }

            String[] parts = line.split(",");

            Candidate firstCandidate = new Candidate(parts[1], Integer.parseInt(parts[0]), parts[2]);
            this.head = new CandidateNodeList(firstCandidate); // at this point: the list has a node, but .next = null.

            // populate the rest of the list, now that we have one node.
            while((line = reader.readLine()) != null){
                while (line != null && line.trim().isEmpty()) {
                    line = reader.readLine();
                }

                if(line == null) {
                    break;
                }

                parts = line.split(",");

                Candidate candidate = new Candidate(parts[1], Integer.parseInt(parts[0]), parts[2]); // new candidate object.
                CandidateNodeList newNode = new CandidateNodeList(candidate); // new node + assigning new candidate to it.
                CandidateNodeList temp = this.head; // temporary traversal pointer.

                // traverse to end of linked list.
                while(temp.getNext() != null) {
                    temp = temp.getNext();
                }
                temp.setNext(newNode); // attach the .next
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

            //While we still have data. Traverse.
            while((line = reader.readLine()) != null) {
                
                // skip empty or whitespace-only lines and move to next iteration
                if(line.trim().isEmpty()) { 
                    continue;
                }
                
                int candidateNumber = Integer.parseInt(line.trim()); // using .trim to be more robust against potential spacing errors.
                CandidateNodeList temp = this.head;

                //While the candidate number is not equivalent to the line we have read in, traverse list.
                while((temp != null) && (temp.getCandidate().getCandidateNumber() != candidateNumber)){
                    temp = temp.getNext();
                } // once we exit the loop, we are either: at the correct candidate, or did not find the correct candidate.
                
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
    public void discardBallot(Path filePath){
        
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filePath.toString()));
            String line;

            //While we still have data. Traverse.
            while((line = reader.readLine()) != null) {

                // skip empty or whitespace-only lines and move to next iteration
                if(line.trim().isEmpty()) { 
                    continue;
                }
                
                int candidateNumber = Integer.parseInt(line.trim()); // using .trim to be more robust against potential spacing errors.
                CandidateNodeList temp = this.head;

                //While the candidate number is not equivalent to the line we have read in, traverse list.
                while((temp != null) && (temp.getCandidate().getCandidateNumber() != candidateNumber)){
                    temp = temp.getNext();
                } // once we exit the loop, we are either: at the correct candidate, or did not find the correct candidate.
                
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
        this.head = mergeSort(this.head); // this method now acts as a public entry point into the mergeSort algorithm.
    }

    private CandidateNodeList mergeSort(CandidateNodeList head) {
        if(head == null || head.getNext() == null){ // base case: list null or only one node. Recursive functions must operate only on their parameters—not on shared/global state
            return head;
        }

        CandidateNodeList secondHalf = split(head);

        head = mergeSort(head);
        secondHalf = mergeSort(secondHalf);

        // each stack frame is paused, and recurses into its individual pieces.
        // reaching the base case (1 single node) RESUMES the stack frames, and now each of them go through "merge".

        // During descent, execution halts at recursive calls.
        // During unwinding, execution continues past them and reaches merge.

        return merge(head, secondHalf);
    }

    private CandidateNodeList split(CandidateNodeList head){
        CandidateNodeList slow = head;
        CandidateNodeList fast = head;

        // fast/slow pointer method for finding middle of linked list
        while(fast != null && fast.getNext() != null) {
            fast = fast.getNext().getNext();

            if(fast != null) {
                slow = slow.getNext();
            }
        }

        CandidateNodeList secondHalf = slow.getNext();
        slow.setNext(null); // the actual split - now first half is in isolation from second half.
        return secondHalf; // now, the first half is the original list, while the second half is returned by the function.
    }

    private CandidateNodeList merge(CandidateNodeList firstHalf, CandidateNodeList secondHalf) {
        if(firstHalf == null) { return secondHalf; }
        if(secondHalf == null) { return firstHalf; } // im not sure if this is correct... should we really be returning the other list straight away? What about merging that list?

        CandidateNodeList head;
        CandidateNodeList tail;

        //Initialising head with highest value.
        if(firstHalf.getCandidate().getVotes() >= secondHalf.getCandidate().getVotes()) {
            head = firstHalf;
            firstHalf = firstHalf.getNext();
        } else {
            head = secondHalf;
            secondHalf = secondHalf.getNext();
        }

        tail = head;

        // head remains the same the entire time.

        // main merge loop.
        // tail always points to the end of the current working list. Thus, if we add a new node, and THEN increment tail, the tail will then be pointing to that newly added node.

        while(firstHalf != null && secondHalf != null) {
            if(firstHalf.getCandidate().getVotes() >= secondHalf.getCandidate().getVotes()) {
                tail.setNext(firstHalf);
                firstHalf = firstHalf.getNext();
            } else {
                tail.setNext(secondHalf);
                secondHalf = secondHalf.getNext();
            }
            tail = tail.getNext(); // safe to do - we have a "head" variable that always points to the start of the list - thus the list is intact :)
        }
       
        // flush
        if(firstHalf == null) {
            tail.setNext(secondHalf);
        } else {
            tail.setNext(firstHalf);
        }
        return head;
    }
}
