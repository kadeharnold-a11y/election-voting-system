
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Election {

    private final String title;
    private final String position;
    private boolean open;

    private final List<Candidate> candidates;
    private final List<Voter> voters;
    private final Set<String> votedIds;
    private final List<Ballot> ballots;

    public Election(String title, String position) {

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Election title must not be empty");
        }

        if (position == null || position.trim().isEmpty()) {
            throw new IllegalArgumentException("Election position must not be empty");
        }

        this.title = title;
        this.position = position;
        this.open = false;

        this.candidates = new ArrayList<>();
        this.voters = new ArrayList<>();
        this.votedIds = new HashSet<>();
        this.ballots = new ArrayList<>();
    }

    public void registerVoter(Voter voter) {

        if (voter == null) {
            throw new IllegalArgumentException("Voter must not be null");
        }

        if (getVoter(voter.getVoterId()) != null) {
            System.out.println("Voter already registered.");
            return;
        }

        voters.add(voter);
    }

    public void registerCandidate(Candidate candidate) {

        if (candidate == null) {
            throw new IllegalArgumentException("Candidate must not be null");
        }

        if (!position.equals(candidate.getPosition())) {
            System.out.println("Candidate is running for a different position.");
            return;
        }

        if (candidates.contains(candidate)) {
            System.out.println("Candidate already registered.");
            return;
        }

        candidates.add(candidate);
    }

    public void openVoting() {
        open = true;
    }

    public void closeVoting() {
        open = false;
    }

    public boolean submitBallot(String voterId, Ballot ballot) {

        if (!open) {
            System.out.println("Voting is closed.");
            return false;
        }

        if (ballot == null) {
            System.out.println("Ballot must not be null.");
            return false;
        }

        if (voterId == null || getVoter(voterId) == null) {
            System.out.println("This voter is not registered.");
            return false;
        }

        if (votedIds.contains(voterId)) {
            System.out.println("This voter has already voted.");
            return false;
        }

        List<Candidate> choices = ballot.getRankedCandidates();

        if (choices.isEmpty()) {
            System.out.println("Ballot must contain at least one choice.");
            return false;
        }

        // Check that all selected candidates are registered
        for (Candidate choice : choices) {

            if (choice == null || !candidates.contains(choice)) {
                System.out.println("Ballot contains a candidate not registered in this election.");
                return false;
            }
        }

        // checks that no candidate appears more than once
        for (int i = 0; i < choices.size(); i++) {

            for (int j = i + 1; j < choices.size(); j++) {

                if (choices.get(i).equals(choices.get(j))) {
                    System.out.println("Ballot contains the same candidate more than once.");
                    return false;
                }
            }
        }

        // Record the accepted ballot and voter
        ballots.add(ballot);
        votedIds.add(voterId);

        return true;
    }

    public boolean hasVoted(String voterId) {
        return votedIds.contains(voterId);
    }

    public Voter getVoter(String voterId) {

        for (Voter voter : voters) {

            if (voter.getVoterId().equals(voterId)) {
                return voter;
            }
        }

        return null;
    }

    public List<Candidate> getCandidates() {
        return new ArrayList<>(candidates);
    }

    public List<Ballot> getBallots() {
        return new ArrayList<>(ballots);
    }

    public String getTitle() {
        return title;
    }

    public String getPosition() {
        return position;
    }

    public boolean isOpen() {
        return open;
    }
}
