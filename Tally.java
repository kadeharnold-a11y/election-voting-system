import java.util.Map;


public class Tally {

    // Fields
    //Initializing the data fields
    private Election election;
     
    private CountingMethod method;

    //Constructors
    public Tally(Election election) {
        this.election = election;
    }

    public Tally(Election election, CountingMethod method){
        this.election = election;
        this.method = method;
    }

    //SETTER FOR CECTION TYPE
    public void setMethod(CountingMethod method) {
        this.method = method;
    }

    //Counting Votes methods
    public Map<Candidate, Integer> countVotes() {
        return method.tally(
            election.getBallots(),
            election.getCandidates()
        );
    }

    //Mothod to get the winner
    public Candidate getWinner() {
        return method.determineWinner(
            election.getBallots(),
            election.getCandidates()
        );
    }

    //Print results
    public void printResults() {

        Map<Candidate, Integer> results = countVotes();

        System.out.println("Election Results");
        System.out.println("--------------------");

        for (Map.Entry<Candidate, Integer> entry : results.entrySet()) {
            System.out.println(
                entry.getKey().getName() + ": " + entry.getValue() + " votes"
            );
        }

        Candidate winner = getWinner();

        if (winner == null) {
            System.out.println("There is no unique winner. The election is tied.");
        } else {
            System.out.println("Winner: " + winner.getName());
        }
    }

}    
