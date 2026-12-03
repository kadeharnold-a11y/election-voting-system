public class Candidate{
    private final String candidateId;
    private final String name;
    private final String position;
    private final String manifesto;

    public Candidate( String candidateId, String name, String position, String manifesto){
        if(candidateId == null||candidateId.isEmpty()){
            throw new IllegalArgumentException("Candidate Id must not be empty");
        }
        if(name == null||name.isEmpty()){
            throw new IllegalArgumentException("Name must not be empty");
        }
        this.candidateId = candidateId;
        this.name = name;
        this.position = position;
        this.manifesto = manifesto;
    }
    public String getCandidateId(){
        return candidateId;
    
    }
    public String getName(){
        return name;
    }
    public String getPosition(){
        return position;
    }
    public String getManifesto(){
        return manifesto;
    }
    @Override
    public boolean equals(Object o){
        if (this == o){
            return true;
        }
        if(!(o instanceof Candidate)){
            return false;
        }
        Candidate other = (Candidate)o;
        return candidateId.equals(other.candidateId);
    }
    @Override
    public int hashCode() {
        return candidateId.hashCode();
    }
    @Override
    public String toString(){
        return name + "(" +position+")";
    }
}
