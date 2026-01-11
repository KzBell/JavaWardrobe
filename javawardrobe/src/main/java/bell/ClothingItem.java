package bell;

public class ClothingItem {
    private static int nextId = 1;

    private int id;
    private String type;
    private String color;
    
    //for making new clothing items
    public ClothingItem(String type, String color){
        this.id = nextId++;
        this.type = type;
        this.color = color;
    }

    //For when you have an existing clothing item saved
    public ClothingItem(String type, String color, int id){
        this.id = id;
        this.type = type;
        this.color = color;

        //make sure we dont get duplicate ids
        if(id == nextId){
            nextId = id + 1;
        }
    }
    
    public int getId(){
        return id;
    }

    public String getType(){
        return type;
    }

    public String getColor(){
        return color;
    }

    public void setType(String type){
        this.type = type;
    }

    public void setColor(String color){
        this.color = color;
    }
}
