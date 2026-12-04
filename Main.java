    //import java.util.ArrayList;
    import java.util.Arrays;
    //import java.util.List;

public class Main {


    public static void main(String[] args) {


        // Create the election
        Election election = new Election(
            "Student Government Election",
            "President"
        );

            // Create candidates
        Candidate candidate1 = new Candidate(
            "C001", "Ama Mensah", "President",
            "Improve student welfare"
        );

        Candidate candidate2 = new Candidate(
            "C002", "Kwame Asante", "President",
            "Promote academic excellence"
        );

        Candidate candidate3 = new Candidate(
            "C003", "Akosua Boateng", "President",
            "Strengthen student representation"
        );

        // Register candidates in the election
        election.registerCandidate(candidate1);
        election.registerCandidate(candidate2);
        election.registerCandidate(candidate3);


            

            // Create voters
        Voter voter1 = new Voter("V001", "John Mensah", "john@email.com", "pass123");

        Voter voter2 = new Voter("V002", "Mary Asante", "mary@email.com", "pass456");

        Voter voter3 = new Voter("V003", "Peter Owusu", "peter@email.com", "pass789");

        // Register voters
        election.registerVoter(voter1);
        election.registerVoter(voter2);
        election.registerVoter(voter3);  

        // Create voting portal
        VotingPortal portal = new VotingPortal(election);
        election.openVoting();


                // Voter 1 logs in and votes
        if (portal.login("V001", "pass123")) {
            Ballot ballot1 = new Ballot(
                "B001",
                Arrays.asList(candidate1, candidate2, candidate3)
            );

            portal.castVote(ballot1);
            portal.logout();
        }

        // Voter 2 logs in and votes
        if (portal.login("V002", "pass456")) {
            Ballot ballot2 = new Ballot(
                "B002",
                Arrays.asList(candidate2, candidate3, candidate1)
            );

            portal.castVote(ballot2);
            portal.logout();
        }

        // Voter 3 logs in and votes
        if (portal.login("V003", "pass789")) {
            Ballot ballot3 = new Ballot(
                "B003",
                Arrays.asList(candidate3, candidate2, candidate1)
            );

            portal.castVote(ballot3);
            portal.logout();
        }
       

        //Close the voting process
        election.closeVoting();


                          //implementing first past the post voting system

                // Create Tally
        Tally tally = new Tally(election);

        // Select First Past The Post
        tally.setMethod(new FirstPastThePost());

        // Display results
        System.out.println("\nFIRST PAST THE POST RESULTS");
        tally.printResults();

                          //implementing ranked choice voting system

        // Select Ranked Choice
        tally.setMethod(new RankedChoice());

        // Display results
        System.out.println("\nRANKED CHOICE RESULTS");
        tally.printResults();



    }  

}
