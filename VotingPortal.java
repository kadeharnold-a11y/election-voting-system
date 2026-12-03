public class VotingPortal{
    private final Election election;
    private Voter currentVoter;
    
    public VotingPortal(Election election){
        this.election = election;
        this.currentVoter = null;
    }
    public boolean login(String id, String pw){
        Voter voter = election.getVoter(id);
        if(voter == null||!voter.checkPassword(pw)){
            System.out.println("Invalid login. Please check your voter ID and password.");
            return false;
        }
        currentVoter = voter;
        return true;
    }
    public boolean castVote(Ballot b){
    if(currentVoter == null){
        System.out.println("Please log in before Voting.");
        return false;
    }
    boolean accepted = election.submitBallot(currentVoter.getVoterId(),b);
    if(!accepted) {
        System.out.println("Your vote has not been accepted.");
    }
    return accepted;
    }
    public void logout(){
        currentVoter = null;
    }
}
