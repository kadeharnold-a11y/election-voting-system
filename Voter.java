public class Voter{
    private final String voterId;
    private final String name;
    private final String email;
    private final String password;

    public Voter( String voterId, String name, String email, String password){
        if(voterId == null||voterId.isEmpty()){
            throw new IllegalArgumentException("Voter Id must not be empty");
        }
        if(name == null||name.isEmpty()){
            throw new IllegalArgumentException("Name must not be empty");
        }
        if(email == null||email.isEmpty()){
            throw new IllegalArgumentException("Email must not be empty");
        }
        if(password == null||password.isEmpty()){
            throw new IllegalArgumentException("Password must not be empty");
        }
        this.voterId = voterId;
        this.name = name;
        this.email = email;
        this.password = password;
    }
    public String getVoterId(){
        return voterId;
    }
    public String getName(){
        return name;
    }
    public boolean checkPassword(String pw){
        return password.equals(pw);
    }
}
