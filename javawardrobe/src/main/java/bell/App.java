package bell;

import java.util.ArrayList;


//Javafx imports
import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;


public class App extends Application
{
    private FileManager fileManager = new FileManager();

    

    //Needed Global Variables
    private HBox clothesDisplay;
    private VBox clothesSelection;
    private HBox outfitView;

    private VBox shirtBox;
    private VBox pantBox;
    private ClothingItem activeShirt = null;
    private ClothingItem activePant = null;

    private IntegerProperty clothesCount = new SimpleIntegerProperty(0);
    private IntegerProperty outfitCount = new SimpleIntegerProperty(0);




    @Override
    public void start(Stage primaryStage){
        FileManager.initializeDataBase();

        /*
        * ----------------------------------------JavaFx Parts
        */

        // Tabpanel stuff
        TabPane tabPane = new TabPane();

        //create tabs
        Tab clothesTab = new Tab("Create Clothes");
        Tab outfitTab = new Tab("Create Outfit");
        Tab wardrobeTab = new Tab("View Wardrobe");

        clothesTab.setClosable(false);
        outfitTab.setClosable(false);
        wardrobeTab.setClosable(false);

        //create Content for each tab
        VBox clothesContent = createClothesView();
        HBox outfitsContent = createOutfitView();
        VBox wardrobeContent = createWardrobeView();

        clothesTab.setContent(clothesContent);
        outfitTab.setContent(outfitsContent);
        wardrobeTab.setContent(wardrobeContent);


        tabPane.getTabs().addAll(clothesTab, outfitTab, wardrobeTab);
        
        loadItemsFromFile();
        
        //create scene and show
        Scene scene = new Scene(tabPane, 400, 400, Color.GREEN);
        primaryStage.setTitle("Java Wardrobe");
        primaryStage.setScene(scene);
        primaryStage.show();
    }


    /*
    * --------------------------Helper Functions
    */

    private void loadItemsFromFile() {
        ArrayList<ClothingItem> items = fileManager.loadItems();
        ArrayList<Outfit> outfits = fileManager.loadOutfits();

        clothesCount.set(0);
        outfitCount.set(0);

        for(ClothingItem item: items){
            clothesCount.set(clothesCount.get() + 1);

            Button button = createButton(item);
            VBox box = createBox(item, button);
            
            clothesDisplay.getChildren().add(box);
            clothesSelection.getChildren().add(button);
        }

        for(Outfit outfit: outfits){
            

            ClothingItem shirt = fileManager.loadItemID(outfit.getShirtID());
            ClothingItem pant = fileManager.loadItemID(outfit.getPantID());

            if(shirt != null && pant != null){
                outfitCount.set(outfitCount.get() + 1);
                VBox box = createFullOutfit(outfit.getName(), shirt, pant);
                outfitView.getChildren().add(box);
            }
  
        }

    }
    public VBox createBox(ClothingItem item, Button associatedButton){
        Label boxLabel = new Label(item.getType() + " id: " + item.getId());
        boxLabel.setStyle("-fx-text-fill: white;");

        //Delete Button
        Button deleteButton = new Button("X");
        deleteButton.setStyle("-fx-background-color: red; -fx-border-color: black; -fx-border-width: 2;");
        deleteButton.setPrefSize(15, 15);

        //BorderPane
        BorderPane boxLayout = new BorderPane();
        boxLayout.setTop(boxLabel);
        boxLayout.setBottom(deleteButton);
        BorderPane.setAlignment(deleteButton, Pos.BOTTOM_RIGHT);
        boxLayout.setPrefSize(100,100);

        //Full Vbox
        VBox box = new VBox();
        box.setPrefSize(100,100);
        box.setStyle("-fx-background-color: "+ item.getColor() + "; -fx-border-color: black; -fx-border-width: 2;");
        box.getChildren().add(boxLayout);

        deleteButton.setOnAction(e -> {
            fileManager.clearItem(item.getId());
            clothesDisplay.getChildren().remove(box);
            clothesSelection.getChildren().remove(associatedButton);

            clothesCount.set(clothesCount.get()-1);
        });
        return box;
    }

    public Button createButton(ClothingItem item){
        Label buttonLabel = new Label(item.getType() + " id: " + item.getId());
        buttonLabel.setStyle("-fx-text-fill: white;");

        //BorderPane
        BorderPane buttonLayout = new BorderPane();
        buttonLayout.setTop(buttonLabel);
        buttonLayout.setPrefSize(100,100);

        //Full Vbox
        Button button = new Button();
        button.setPrefSize(100,100);
        button.setStyle("-fx-background-color: "+ item.getColor() + "; -fx-border-color: black; -fx-border-width: 2;");
        button.setGraphic(buttonLayout);

        button.setOnAction(e-> {
            if(item.getType().equals("Shirt")){
                activeShirt = item;
                updateOutfitBox(shirtBox, item);
            } else {
                activePant = item;
                updateOutfitBox(pantBox, item);
            }
        });

        return button;
    }

    public VBox createOutfitBox(){
        Label boxLabel = new Label("Please select a cothing option");
        boxLabel.setStyle("-fx-text-fill: black;");

        //BorderPane
        BorderPane boxLayout = new BorderPane();
        boxLayout.setTop(boxLabel);
        boxLayout.setPrefSize(100,100);

        //Full Vbox
        VBox box = new VBox();
        box.setPrefSize(100,100);
        box.setMaxSize(100, 100);
        box.setStyle("-fx-background-color: white; -fx-border-color: black; -fx-border-width: 2;");
        box.getChildren().add(boxLayout);

        return box;
    }

    public VBox updateOutfitBox(VBox box, ClothingItem item){
        Label boxLabel = new Label(item.getType() + " id: " + item.getId());
        boxLabel.setStyle("-fx-text-fill: white;");

        //BorderPane
        BorderPane boxLayout = new BorderPane();
        boxLayout.setTop(boxLabel);
        boxLayout.setPrefSize(100,100);

        //Full Vbox
        box.getChildren().clear();
        box.getChildren().add(boxLayout);
        box.setStyle("-fx-background-color: "+ item.getColor() + "; -fx-border-color: black; -fx-border-width: 2;");
        

        return box;
    }

    public VBox createFullOutfit(String name, ClothingItem shirt, ClothingItem pant){
        VBox box = new VBox(5);

        box.setPrefSize(120, 250);
        box.setStyle("-fx-border-color: black; -fx-border-width: 2; -fx-padding: 5;");

        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-weight: bold;");

        VBox shirtBox = createOutfitBox();
        VBox pantBox = createOutfitBox();

        shirtBox = updateOutfitBox(shirtBox, shirt);
        pantBox = updateOutfitBox(pantBox, pant);

        Button deleteButton = new Button("X");
        deleteButton.setStyle("-fx-background-color: red; -fx-border-color: black; -fx-border-width: 2;");
        deleteButton.setPrefSize(15, 15);

        deleteButton.setOnAction(e -> {
            fileManager.clearOutfit(name);
            outfitView.getChildren().remove(box);

            outfitCount.set(outfitCount.get()-1);
        });

        box.getChildren().addAll(nameLabel, shirtBox, pantBox, deleteButton);

        return box;
    }

    public VBox createClothesView(){
        //Total box that will be returned by the function
        VBox box = new VBox();

        //Basic elements
        Label promptLabel = new Label("Enter a Color:");
        Label resultLabel = new Label();
        Label clothesLabel = new Label("Clothes: ");

        Label totalClothes = new Label();
        totalClothes.textProperty().bind(
            Bindings.format("%d/5 total Clothes", clothesCount)
        );

        TextField textField = new TextField();
        Region spacer = new Region();
        Button submitButton = new Button("Submit");
       
        
        //Set toggle buttons
        ToggleGroup listGroup = new ToggleGroup();
        ToggleButton shirtButton = new ToggleButton("Shirt");
        ToggleButton pantButton = new ToggleButton("Pant");
        shirtButton.setToggleGroup(listGroup);
        pantButton.setToggleGroup(listGroup);
        shirtButton.setSelected(true);

        // Layout
        HBox typeSelector = new HBox(10, shirtButton, pantButton);
        HBox textSpaced = new HBox(textField, spacer);
        VBox clothesOptions = new VBox(10, typeSelector, promptLabel, textSpaced, submitButton, totalClothes, resultLabel, clothesLabel);
        clothesDisplay = new HBox(10);
        VBox completedLayout = new VBox(10, clothesOptions, clothesDisplay);
        box.getChildren().add(completedLayout);
        box.setPadding(new Insets(20));

        /*
        * -Clothes-Buttons-
        */

        //Submit button takes in the entry from the Type selection and
        //The color selection and then adds the information to the SQL
        //Database as well as creating an actual clothes object on
        //the current screen
        submitButton.setOnAction(e-> {
            String color = textField.getText();
            //Make sure inputs arent empty
            if(color.isEmpty()){
                resultLabel.setText("Please enter Something");
            } 
            else {
                clothesCount.set(clothesCount.get() + 1);

                resultLabel.setText("You entered, " + color + "!");
                String selectedType;

                //Check which type from radio buttons
                if(shirtButton.isSelected() == true){
                    selectedType = "Shirt";
                } else {
                    selectedType = "Pant";
                }

                //Create Object
                ClothingItem clothes = new ClothingItem(selectedType, color);

                //save to file
                fileManager.saveClothingItem(clothes);
                
                //Display Object
                Button button = createButton(clothes);
                VBox Vbox = createBox(clothes, button);
                
                clothesDisplay.getChildren().add(Vbox);
                clothesSelection.getChildren().add(button);
                
                textField.clear();           
            }      
        });

        return box;
    }

    public HBox createOutfitView(){
        HBox box = new HBox(10);

        Label outfitLabel = new Label("Enter name of Outfit:");
        Label resultLabel = new Label();
        Label maxOutfits = new Label();
        maxOutfits.textProperty().bind(
            Bindings.format("%d/3 Total Outfits", outfitCount)
        );

        TextField textField = new TextField();
        Button submitButton = new Button("Submit");


        //create the shirt box, create the pants box
        shirtBox = createOutfitBox();
        pantBox = createOutfitBox();



        VBox pickerSide = new VBox(10, outfitLabel, textField, maxOutfits, shirtBox, pantBox, submitButton, resultLabel);
        clothesSelection = new VBox(10);

        //Center the children
        clothesSelection.setAlignment(Pos.CENTER);

        // Makes it so its split 50/50
        HBox.setHgrow(pickerSide, Priority.ALWAYS);
        HBox.setHgrow(clothesSelection, Priority.ALWAYS);

        box.getChildren().addAll(pickerSide, clothesSelection);
        box.setPadding(new Insets(20));

        submitButton.setOnAction(e-> {
            String outfitName = textField.getText();

            if(outfitName.isEmpty()){
                resultLabel.setText("Please enter an outfit name");
                return;
            }

            if(activeShirt != null && activePant != null){
                outfitCount.set(outfitCount.get() + 1);

                //save outfit
                fileManager.saveOutfit(outfitName, activeShirt.getId(), activePant.getId());

                VBox outfit = createFullOutfit(outfitName, activeShirt, activePant);
                outfitView.getChildren().add(outfit);

                resultLabel.setText("Outfit Created");
            } else {
                resultLabel.setText("Please select both a shirt and a pant");
            }

            textField.clear();
        });

        return box;
    }

    public VBox createWardrobeView(){
        VBox box = new VBox(10);

        //Create a view with
        //Outfit name
        //Shirt
        //Pant
        //Delete button

        outfitView = new HBox(10);

        box.getChildren().add(outfitView);
        box.setPadding(new Insets(20));

        return box;
    }

    public static void main( String[] args )
    {
        launch(args);
    }
}
