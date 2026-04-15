/**
 * -------------------------------------
 * DO NOT MODIFY
 * MODIFY ONLY CandidateNodeManager.java
 * -------------------------------------
 */

package election;

public class CandidateNodeList {
    private Candidate candidate;
    private CandidateNodeList next;

    public CandidateNodeList(Candidate candidate) {
        this.candidate = candidate;
        this.next = null;
    }

    public Candidate getCandidate() {
        return this.candidate;
    }

    public void setCandidate(Candidate candidate) {
        this.candidate = candidate;
    }

    public CandidateNodeList getNext() {
        return next;
    }

    public void setNext(CandidateNodeList next) {
        this.next = next;
    }
    
}
