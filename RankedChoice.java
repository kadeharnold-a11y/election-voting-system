import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RankedChoice implements CountingMethod {

    @Override
    public Map<Candidate, Integer> tally(List<Ballot> ballots, List<Candidate> candidates) {
        List<Candidate> remaining = new ArrayList<>(candidates);   // copy, so the caller's list is safe
        Map<Candidate, Integer> counts = countRound(ballots, remaining);

        // Keep going while nobody has a majority and some ballots still count
        while (findMajority(counts) == null && sumOf(counts) > 0) {
            eliminateLowest(remaining, counts);
            counts = countRound(ballots, remaining);
        }
        return counts;                                              // counts from the deciding round
    }

    @Override
    public Candidate determineWinner(List<Ballot> ballots, List<Candidate> candidates) {
        return findMajority(tally(ballots, candidates));            // null if there is no winner
    }

    @Override
    public String getName() {
        return "Ranked Choice";
    }

    // Counts each ballot for its highest choice that is still in the race
    private Map<Candidate, Integer> countRound(List<Ballot> ballots, List<Candidate> remaining) {
        Map<Candidate, Integer> counts = new HashMap<>();
        for (Candidate c : remaining) {
            counts.put(c, 0);
        }
        for (Ballot ballot : ballots) {
            Candidate choice = highestRemainingChoice(ballot, remaining);
            if (choice != null) {                                   // null means the ballot is exhausted
                counts.put(choice, counts.getOrDefault(choice, 0) + 1);
            }
        }
        return counts;
    }

    private Candidate highestRemainingChoice(Ballot ballot, List<Candidate> remaining) {
        for (Candidate c : ballot.getRankedCandidates()) {
            if (remaining.contains(c)) {                            // contains() uses Candidate.equals()
                return c;
            }
        }
        return null;
    }

    // Returns the candidate with more than half of the counted ballots, or null
    private Candidate findMajority(Map<Candidate, Integer> counts) {
        int total = sumOf(counts);
        for (Map.Entry<Candidate, Integer> entry : counts.entrySet()) {
            if (entry.getValue() * 2 > total) {
                return entry.getKey();
            }
        }
        return null;
    }

    private int sumOf(Map<Candidate, Integer> counts) {
        int total = 0;
        for (int votes : counts.values()) {
            total += votes;
        }
        return total;
    }

    // Removes the lowest candidate. On a tie, the one earlier in the list is removed.
    private void eliminateLowest(List<Candidate> remaining, Map<Candidate, Integer> counts) {
        Candidate lowest = remaining.get(0);
        for (Candidate c : remaining) {
            if (counts.get(c) < counts.get(lowest)) {               // strict <, so the earlier candidate keeps the spot
                lowest = c;
            }
        }
        remaining.remove(lowest);                                   // Candidate is not an int, so this removes the object
    }
}
