import java.util.List;
import java.util.Map;
import java.util.HashMap;


public class FirstPastThePost implements CountingMethod {


    // Method 1: tally()
    // METHOD 1: Count the first-choice votes

    @Override
    public Map<Candidate, Integer> tally(
            List<Ballot> ballots,
            List<Candidate> candidates) {

        Map<Candidate, Integer> counts = new HashMap<>();

        // Give every candidate an initial count of zero
        for (Candidate candidate : candidates) {
            counts.put(candidate, 0);
        }

        // Count each ballot's first-choice vote
        for (Ballot ballot : ballots) {
            Candidate first = ballot.getFirstChoice();

            if (first != null) {
                int currentVotes = counts.getOrDefault(first, 0);
                counts.put(first, currentVotes + 1);
            }
        }

        return counts;
    }
    

   

    // Method 2: determineWinner()
    // METHOD 2: Determine the winner
    @Override
    public Candidate determineWinner(
            List<Ballot> ballots,
            List<Candidate> candidates) {

        Map<Candidate, Integer> counts = tally(ballots, candidates);

        Candidate winner = null;
        int highestVotes = -1;
        boolean tie = false;

        for (Map.Entry<Candidate, Integer> entry : counts.entrySet()) {

            int votes = entry.getValue();

            if (votes > highestVotes) {
                highestVotes = votes;
                winner = entry.getKey();
                tie = false;
            } 
            else if (votes == highestVotes) {
                tie = true;
            }
        }

        if (tie) {
            return null;
        }

        return winner;
    }

    // Method 3: getName()
    // METHOD 3: Return the name of the counting method
    @Override
    public String getName() {
        return "First Past The Post";
    }

}
