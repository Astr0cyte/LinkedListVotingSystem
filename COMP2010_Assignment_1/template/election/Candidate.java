/**
 * -------------------------------------
 * DO NOT MODIFY
 * MODIFY ONLY CandidateNodeManager.java
 * -------------------------------------
 */

package election;

public class Candidate {
    private String name;
    private int candidateNumber;
    private String partyName;
    private int votes;

    public Candidate(String name, int candidateNumber, String partyName) {
        this.name = name;
        this.candidateNumber = candidateNumber;
        this.partyName = partyName;
        this.votes = 0;
    }

    public int getVotes() {
        return votes;
    }

    public void addVote() {
        votes++;
    }

    public void removeVote() {
        if (votes > 0) {
            votes--;
        }
    }

    public String getName() {
        return name;
    }

    public int getCandidateNumber() {
        return candidateNumber;
    }

    public String getPartyName() {
        return partyName;
    }
}
