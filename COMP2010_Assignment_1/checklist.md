# Function implementation checklist.

[x] addCandidate();
[x] findCandidate();
[x] removeCandidateByNumber();
[x] countCandidates();
[x] isCandidateBanned();
[x] banCandidate();
[x] getLeader();
[x] readCandidatesFromFile();
[x] readVotesFromBallot();
[x] discardBallot();
[x] sortCandidatesByVotes();


# sortCandidatesByVotes() stack overflow bug fixed!

- Lesson: Recursive functions must operate only on their parameters—not on shared/global state.

- It turns out I was writing: 

    private CandidateNodeList mergeSort(CandidateNodeList head) {
        if(this.head == null || this.head.getNext() == null){ 
                return head;
            }

        ... ... ...

    }

- Instead of writing: 

    private CandidateNodeList mergeSort(CandidateNodeList head) {
            if(head == null || head.getNext() == null){ 
                    return head;
                }

            ... ... ...

    }

- `I was calling "this.head" instead of "head"` for the base case check.
- This means, each time the function recursed, it was checking against the global list head, which never decreases in size. 
- Thus, this led to infinite recursion and `this simple mistake was the cause of my stack overflow error!`

# Further improvements to protect against further unseen edge cases.

- What if the file that is read by my "reader" methods has empty lines? Is empty completely?
    - This is about creating guardrails to ensure data integrity.

- What if a banned candidate is called to be banned again?

- Make null assumptions about the Candidate class consistent across the class file.

[x] Safe file handling. Protected against empty/whitespace lines in the .txt and .csv file reader methods.
[x] Avoid re-running code if candidate is already banned.
[~] Consistently make my null checks. Not completed, not that important.