package election;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.file.Path;
import java.nio.file.Paths;

public class CandidateNodeManagerTest {
    private static Candidate[] candidates;

    private CandidateNodeManager manager;

    @Before
    public void setUp() {
        manager = new CandidateNodeManager();

        candidates = new Candidate[] {
            new Candidate("Alice", 1, "Party A"),
            new Candidate("Tom", 2, "Party B"),
            new Candidate("Jane", 10, "Party C"),
            new Candidate("Alice", 11, "Party A"),
            new Candidate("Celine", 12, "Party 1"),
            new Candidate("Ryan", 15, "Party 2"),
            new Candidate("Ellie", 14, "Party 3"),
            new Candidate("Edward", 29, "Party 4"),
            new Candidate("Ivan", 13, "Party M"),
            new Candidate("Chase", 16, "Party S"),
            new Candidate("Daniel", 17, "Party E"),
            new Candidate("Zara", 18, "Party L"),
        };
    }

    @Test
    public void testAddCandidate() {
        manager.addCandidate(null);
        assertNull(manager.head);

        manager.addCandidate(candidates[0]);
        
        assertNotNull(manager.head);
        assertEquals("Alice", manager.head.getCandidate().getName());
        assertEquals(1, manager.head.getCandidate().getCandidateNumber());
        assertEquals("Party A", manager.head.getCandidate().getPartyName());
        assertNull(manager.head.getNext());
        
        manager.addCandidate(candidates[1]);
        
        assertNotNull(manager.head);
        assertEquals("Alice", manager.head.getCandidate().getName());
        assertNotNull(manager.head.getNext());
        assertEquals("Alice", manager.head.getCandidate().getName());
        assertEquals("Tom", manager.head.getNext().getCandidate().getName());
        assertEquals(2, manager.head.getNext().getCandidate().getCandidateNumber());
        assertEquals("Party B", manager.head.getNext().getCandidate().getPartyName());
        
        manager.addCandidate(candidates[2]);
        
        assertNotNull(manager.head);
        assertEquals("Alice", manager.head.getCandidate().getName());
        assertNotNull(manager.head.getNext());
        assertEquals("Tom", manager.head.getNext().getCandidate().getName());
        assertNotNull(manager.head.getNext().getNext());

        assertEquals("Jane", manager.head.getNext().getNext().getCandidate().getName());
        assertEquals(10, manager.head.getNext().getNext().getCandidate().getCandidateNumber());
        assertEquals("Party C", manager.head.getNext().getNext().getCandidate().getPartyName());
    }

    @Test
    public void testFindCandidate() {
        assertNull(manager.findCandidate(candidates[0].getCandidateNumber()));
        
        manager.addCandidate(candidates[0]);
        assertEquals(candidates[0], manager.findCandidate(candidates[0].getCandidateNumber()));
        
        manager.addCandidate(candidates[1]);
        manager.addCandidate(candidates[2]);
        manager.addCandidate(candidates[3]);
        manager.addCandidate(candidates[4]);
        // skipping 5
        manager.addCandidate(candidates[6]);
        manager.addCandidate(candidates[7]);
        manager.addCandidate(candidates[8]);
        manager.addCandidate(candidates[9]);
        manager.addCandidate(candidates[10]);
        manager.addCandidate(candidates[11]);
        
        assertEquals(candidates[0], manager.findCandidate(candidates[0].getCandidateNumber()));
        assertEquals(candidates[2], manager.findCandidate(candidates[2].getCandidateNumber()));
        assertEquals(candidates[4], manager.findCandidate(candidates[4].getCandidateNumber()));
        assertNull(manager.findCandidate(candidates[5].getCandidateNumber()));
        assertEquals(candidates[6], manager.findCandidate(candidates[6].getCandidateNumber()));
        assertEquals(candidates[11], manager.findCandidate(candidates[11].getCandidateNumber()));
    }

    @Test
    public void testRemoveCandidateByNumber() {
        manager.addCandidate(candidates[0]);
        manager.addCandidate(candidates[1]);
        
        manager.removeCandidateByNumber(1);
        assertEquals("Tom", manager.head.getCandidate().getName());
        assertNull(manager.head.getNext());
        
        manager.removeCandidateByNumber(12345);
        assertEquals("Tom", manager.head.getCandidate().getName());
        
        manager.removeCandidateByNumber(2);
        assertNull(manager.head);  // No candidates remain

        manager.addCandidate(candidates[4]);
        manager.addCandidate(candidates[5]);
        manager.addCandidate(candidates[6]);
        manager.addCandidate(candidates[7]);

        manager.removeCandidateByNumber(11);
        assertEquals("Celine", manager.head.getCandidate().getName());
        assertEquals("Edward", manager.head.getNext().getNext().getNext().getCandidate().getName());

        manager.removeCandidateByNumber(14);
        assertEquals("Celine", manager.head.getCandidate().getName());
        assertEquals("Party 1", manager.head.getCandidate().getPartyName());
        assertEquals(12, manager.head.getCandidate().getCandidateNumber());
        assertEquals("Ryan", manager.head.getNext().getCandidate().getName());
        assertEquals("Party 2", manager.head.getNext().getCandidate().getPartyName());
        assertEquals(15, manager.head.getNext().getCandidate().getCandidateNumber());
        assertEquals("Edward", manager.head.getNext().getNext().getCandidate().getName());
        assertEquals("Party 4", manager.head.getNext().getNext().getCandidate().getPartyName());
        assertEquals(29, manager.head.getNext().getNext().getCandidate().getCandidateNumber());
        assertNull(manager.head.getNext().getNext().getNext());
        
        manager.removeCandidateByNumber(29);
        assertEquals("Celine", manager.head.getCandidate().getName());
        assertEquals("Party 1", manager.head.getCandidate().getPartyName());
        assertEquals(12, manager.head.getCandidate().getCandidateNumber());
        assertEquals("Ryan", manager.head.getNext().getCandidate().getName());
        assertEquals("Party 2", manager.head.getNext().getCandidate().getPartyName());
        assertEquals(15, manager.head.getNext().getCandidate().getCandidateNumber());
        assertNull(manager.head.getNext().getNext());
    }

    @Test
    public void testCountCandidates() {
        assertEquals(0, manager.countCandidates());
        
        manager.addCandidate(candidates[5]);
        assertEquals(1, manager.countCandidates());
        
        manager.addCandidate(candidates[6]);
        assertEquals(2, manager.countCandidates());
        
        manager.addCandidate(candidates[7]);
        manager.addCandidate(candidates[8]);
        manager.addCandidate(candidates[9]);
        assertEquals(5, manager.countCandidates());
        
        manager.addCandidate(candidates[10]);
        manager.addCandidate(candidates[11]);
        assertEquals(7, manager.countCandidates());
    }

    @Test
    public void testIsCandidateBanned() {
        assertFalse(manager.isCandidateBanned(1));

        manager.banCandidate(1);
        assertTrue(manager.isCandidateBanned(1));
        assertFalse(manager.isCandidateBanned(2));
        
        manager.banCandidate(3);
        manager.banCandidate(4);
        manager.banCandidate(5);
        manager.banCandidate(8);
        
        assertTrue(manager.isCandidateBanned(1));
        assertFalse(manager.isCandidateBanned(2));
        assertTrue(manager.isCandidateBanned(3));
        assertTrue(manager.isCandidateBanned(4));
        assertTrue(manager.isCandidateBanned(5));
        assertFalse(manager.isCandidateBanned(6));
        assertFalse(manager.isCandidateBanned(7));
        assertTrue(manager.isCandidateBanned(8));
        assertFalse(manager.isCandidateBanned(9));
    }

    @Test
    public void testGetLeader() {
        Candidate c1 = candidates[8];
        c1.addVote();
        c1.addVote();

        Candidate c2 = candidates[9];
        c2.addVote();
        c2.addVote();
        c2.addVote();
        c2.addVote();
        c2.addVote();

        Candidate c3 = candidates[10];
        c3.addVote();
        c3.addVote();
        c3.addVote();

        Candidate c4 = candidates[11];
        c4.addVote();
        c4.addVote();
        c4.addVote();

        manager.addCandidate(c1);
        manager.addCandidate(candidates[0]);
        manager.addCandidate(candidates[1]);
        manager.addCandidate(c2);
        manager.addCandidate(candidates[2]);
        manager.addCandidate(candidates[3]);
        manager.addCandidate(candidates[4]);
        manager.addCandidate(c3);
        manager.addCandidate(candidates[5]);
        manager.addCandidate(c4);
        manager.addCandidate(candidates[6]);
        manager.addCandidate(candidates[7]);

        assertEquals(c2, manager.getLeader());
        
        c1.addVote();
        c1.addVote();
        c1.addVote();
        c1.addVote();
        c1.addVote();  // 7 votes
        assertEquals(c1, manager.getLeader());

        c2.addVote();
        c2.addVote();
        c2.addVote();  // 8 votes

        c3.addVote();
        c3.addVote();
        c3.addVote();
        c3.addVote();
        c3.addVote();
        c3.addVote();  // 9 votes

        c4.addVote();
        c4.addVote();
        c4.addVote();
        c4.addVote();
        c4.addVote();
        c4.addVote();
        c4.addVote();  // 10 votes

        assertEquals(c4, manager.getLeader());
    }

    @Test
    public void testGetLeaderWithBans() {
        Candidate c1 = candidates[5];
        Candidate c2 = candidates[6];
        Candidate c3 = candidates[7];
        Candidate c4 = candidates[8];

        manager.addCandidate(c1);
        manager.addCandidate(c2);
        manager.addCandidate(c3);
        manager.addCandidate(c4);

        c1.addVote();
        c1.addVote();
        c1.addVote();
        c1.addVote();
        c1.addVote();
        c1.addVote();

        c2.addVote();
        c2.addVote();

        c3.addVote();
        c3.addVote();
        c3.addVote();

        c4.addVote();
        c4.addVote();
        c4.addVote();
        c4.addVote();

        assertEquals(c1, manager.getLeader());
        
        manager.banCandidate(c1.getCandidateNumber());
        assertEquals(c4, manager.getLeader());
        
        manager.banCandidate(c4.getCandidateNumber());
        assertEquals(c3, manager.getLeader());
    }
    
    @Test
    public void testReadCandidatesFromFile() {
        Path path = Paths.get("data", "small_district", "candidates.csv");
        manager.readCandidatesFromFile(path);

        assertEquals(15, manager.countCandidates());
    }

    @Test
    public void testReadVotesFromSingleBallot() {
        Path candidatesPath = Paths.get("data", "small_district", "candidates.csv");
        Path ballotPath = Paths.get("data", "small_district", "ballot 1.txt");

        manager.readCandidatesFromFile(candidatesPath);
        manager.readVotesFromBallot(ballotPath);

        Candidate candidate = manager.findCandidate(13613);
        assertNotNull(candidate);
        assertEquals(4, candidate.getVotes());

        candidate = manager.findCandidate(15147);
        assertNotNull(candidate);
        assertEquals(4, candidate.getVotes());

        candidate = manager.findCandidate(23123);
        assertNotNull(candidate);
        assertEquals(5, candidate.getVotes());

        candidate = manager.findCandidate(12666);
        assertNotNull(candidate);
        assertEquals(6, candidate.getVotes());

        candidate = manager.findCandidate(12345);
        assertNotNull(candidate);
        assertEquals(2, candidate.getVotes());

        candidate = manager.findCandidate(12123);
        assertNotNull(candidate);
        assertEquals(3, candidate.getVotes());

        candidate = manager.findCandidate(13456);
        assertNotNull(candidate);
        assertEquals(4, candidate.getVotes());

        candidate = manager.findCandidate(15123);
        assertNotNull(candidate);
        assertEquals(4, candidate.getVotes());

        candidate = manager.findCandidate(23456);
        assertNotNull(candidate);
        assertEquals(2, candidate.getVotes());

        candidate = manager.findCandidate(15620);
        assertNotNull(candidate);
        assertEquals(5, candidate.getVotes());

        candidate = manager.findCandidate(15615);
        assertNotNull(candidate);
        assertEquals(3, candidate.getVotes());

        candidate = manager.findCandidate(15640);
        assertNotNull(candidate);
        assertEquals(2, candidate.getVotes());

        candidate = manager.findCandidate(12472);
        assertNotNull(candidate);
        assertEquals(1, candidate.getVotes());

        candidate = manager.findCandidate(13789);
        assertNotNull(candidate);
        assertEquals(1, candidate.getVotes());

        candidate = manager.findCandidate(15666);
        assertNotNull(candidate);
        assertEquals(4, candidate.getVotes());
    }

    @Test
    public void testReadVotesFromTwoSmallBallots() {
        Path candidatesPath = Paths.get("data", "small_district", "candidates.csv");
        Path ballotPath1 = Paths.get("data", "small_district", "ballot 1.txt");
        Path ballotPath2 = Paths.get("data", "small_district", "ballot 2.txt");

        manager.readCandidatesFromFile(candidatesPath);
        manager.readVotesFromBallot(ballotPath1);
        manager.readVotesFromBallot(ballotPath2);

        Candidate candidate = manager.findCandidate(13613);
        assertNotNull(candidate);
        assertEquals(5, candidate.getVotes());

        candidate = manager.findCandidate(15147);
        assertNotNull(candidate);
        assertEquals(6, candidate.getVotes());

        candidate = manager.findCandidate(23123);
        assertNotNull(candidate);
        assertEquals(8, candidate.getVotes());

        candidate = manager.findCandidate(12666);
        assertNotNull(candidate);
        assertEquals(11, candidate.getVotes());

        candidate = manager.findCandidate(12345);
        assertNotNull(candidate);
        assertEquals(6, candidate.getVotes());

        candidate = manager.findCandidate(12123);
        assertNotNull(candidate);
        assertEquals(11, candidate.getVotes());

        candidate = manager.findCandidate(13456);
        assertNotNull(candidate);
        assertEquals(7, candidate.getVotes());

        candidate = manager.findCandidate(15123);
        assertNotNull(candidate);
        assertEquals(7, candidate.getVotes());

        candidate = manager.findCandidate(23456);
        assertNotNull(candidate);
        assertEquals(3, candidate.getVotes());

        candidate = manager.findCandidate(15620);
        assertNotNull(candidate);
        assertEquals(7, candidate.getVotes());

        candidate = manager.findCandidate(15615);
        assertNotNull(candidate);
        assertEquals(7, candidate.getVotes());

        candidate = manager.findCandidate(15640);
        assertNotNull(candidate);
        assertEquals(5, candidate.getVotes());

        candidate = manager.findCandidate(12472);
        assertNotNull(candidate);
        assertEquals(7, candidate.getVotes());

        candidate = manager.findCandidate(13789);
        assertNotNull(candidate);
        assertEquals(4, candidate.getVotes());

        candidate = manager.findCandidate(15666);
        assertNotNull(candidate);
        assertEquals(6, candidate.getVotes());

        manager.sortCandidatesByVotes();
        Candidate leader = manager.getLeader();
        assertNotNull(leader);
        assertEquals(11, leader.getVotes());

        manager.removeCandidateByNumber(12123);
        candidate = manager.findCandidate(12123);
        assertNull(candidate);

        manager.removeCandidateByNumber(12666);
        candidate = manager.findCandidate(12666);
        assertNull(candidate);

        manager.removeCandidateByNumber(12472);
        candidate = manager.findCandidate(12472);
        assertNull(candidate);

        manager.sortCandidatesByVotes();
        leader = manager.getLeader();
        assertNotNull(leader);
        assertEquals(23123, leader.getCandidateNumber());

        manager.discardBallot(ballotPath2);
        candidate = manager.findCandidate(12472);
        assertNull(candidate);
        candidate = manager.findCandidate(15147);
        assertEquals(4, candidate.getVotes());

        manager.removeCandidateByNumber(15147);
        manager.readVotesFromBallot(ballotPath2);
        candidate = manager.findCandidate(15147);
        assertNull(candidate);

        manager.sortCandidatesByVotes();
        leader = manager.getLeader();
        assertNotNull(leader);
        assertEquals(23123, leader.getCandidateNumber());
    }

    @Test
    public void testReadVotesFromAllSmallBallots() {
        Path candidatesPath = Paths.get("data", "small_district", "candidates.csv");
        Path ballotPath1 = Paths.get("data", "small_district", "ballot 1.txt");
        Path ballotPath2 = Paths.get("data", "small_district", "ballot 2.txt");
        Path ballotPath3 = Paths.get("data", "small_district", "ballot 3.txt");
        Path ballotPath4 = Paths.get("data", "small_district", "ballot 4.txt");
        Path ballotPath5 = Paths.get("data", "small_district", "ballot 5.txt");

        manager.readCandidatesFromFile(candidatesPath);
        manager.readVotesFromBallot(ballotPath1);
        manager.readVotesFromBallot(ballotPath2);
        manager.readVotesFromBallot(ballotPath3);
        manager.readVotesFromBallot(ballotPath4);
        manager.readVotesFromBallot(ballotPath5);

        Candidate candidate = manager.findCandidate(15147);
        assertNotNull(candidate);
        assertEquals(12, candidate.getVotes());

        candidate = manager.findCandidate(13613);
        assertNotNull(candidate);
        assertEquals(17, candidate.getVotes());

        candidate = manager.findCandidate(23123);
        assertNotNull(candidate);
        assertEquals(19, candidate.getVotes());

        candidate = manager.findCandidate(12666);
        assertNotNull(candidate);
        assertEquals(26, candidate.getVotes());

        candidate = manager.findCandidate(12345);
        assertNotNull(candidate);
        assertEquals(11, candidate.getVotes());

        candidate = manager.findCandidate(12123);
        assertNotNull(candidate);
        assertEquals(20, candidate.getVotes());

        candidate = manager.findCandidate(13456);
        assertNotNull(candidate);
        assertEquals(15, candidate.getVotes());

        candidate = manager.findCandidate(15123);
        assertNotNull(candidate);
        assertEquals(17, candidate.getVotes());

        candidate = manager.findCandidate(23456);
        assertNotNull(candidate);
        assertEquals(12, candidate.getVotes());

        candidate = manager.findCandidate(15620);
        assertNotNull(candidate);
        assertEquals(23, candidate.getVotes());

        candidate = manager.findCandidate(15615);
        assertNotNull(candidate);
        assertEquals(16, candidate.getVotes());

        candidate = manager.findCandidate(15640);
        assertNotNull(candidate);
        assertEquals(18, candidate.getVotes());

        candidate = manager.findCandidate(12472);
        assertNotNull(candidate);
        assertEquals(14, candidate.getVotes());

        candidate = manager.findCandidate(15666);
        assertNotNull(candidate);
        assertEquals(15, candidate.getVotes());

        candidate = manager.findCandidate(13789);
        assertNotNull(candidate);
        assertEquals(15, candidate.getVotes());

        manager.sortCandidatesByVotes();
        Candidate leader = manager.getLeader();
        assertNotNull(leader);
        assertEquals(26, leader.getVotes());
        assertEquals(12666, leader.getCandidateNumber());
    }

    @Test
    public void testSortCandidatesByVotes() {
        Candidate c1 = candidates[0];
        Candidate c2 = candidates[1];
        Candidate c3 = candidates[2];
        Candidate c4 = candidates[3];
        Candidate c5 = candidates[4];

        manager.addCandidate(c1);
        manager.addCandidate(c2);
        manager.addCandidate(c3);
        manager.addCandidate(c4);
        manager.addCandidate(c5);

        c1.addVote();
        c1.addVote();
        c1.addVote();
        c1.addVote();
        c1.addVote();

        c2.addVote();
        c2.addVote();
        c2.addVote();

        c3.addVote();
        c3.addVote();
        c3.addVote();
        c3.addVote();

        c4.addVote();

        c5.addVote();
        c5.addVote();

        manager.sortCandidatesByVotes();
        assertEquals(c1, manager.head.getCandidate());
        assertEquals(c3, manager.head.getNext().getCandidate());
        assertEquals(c2, manager.head.getNext().getNext().getCandidate());
        assertEquals(c5, manager.head.getNext().getNext().getNext().getCandidate());
        assertEquals(c4, manager.head.getNext().getNext().getNext().getNext().getCandidate());
    }
}
