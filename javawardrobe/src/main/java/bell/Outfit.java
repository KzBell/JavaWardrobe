package bell;

public class Outfit {

    private String name;
    private int shirtID;
    private int pantID;
    
    //for making new clothing items
    public Outfit(String name, int shirtID, int pantID){
        this.name = name;
        this.shirtID = shirtID;
        this.pantID = pantID;
    }

    public String getName(){
        return name;
    }

    public int getShirtID(){
        return shirtID;
    }

    public int getPantID(){
        return pantID;
    }
}
