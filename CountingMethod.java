import java.util.List;
import java.util.Map;

public interface CountingMethod {
    Map<Candidate, Integer> tally(List<Ballot> ballots, List<Candidate> candidates);
    Candidate determineWinner(List<Ballot> ballots, List<Candidate> candidates);
    String getName();
}
