import java.util.ArrayList;
import java.util.List;

public class Ballot{
    private final String ballotId;
    private final List<Candidate> rankedChoices;

    public Ballot(String ballotId, List<Candidate> rankedChoices){
        if(ballotId == null||ballotId.isEmpty()){
            throw new IllegalArgumentException("Ballot ID must not be empty");
        }
        if(rankedChoices == null){
            throw new IllegalArgumentException("Choices must not be null");
        }
        this.ballotId = ballotId;
        this.rankedChoices = new ArrayList<>(rankedChoices);
    }
    public String getBallot(){
        return ballotId;
    }
    public Candidate getFirstChoice(){
        if(rankedChoices.isEmpty()){
            return null;
        }
        return rankedChoices.get(0);
    }
    public List<Candidate> getRankedCandidates(){
        return new ArrayList<>(rankedChoices);
    }
}
