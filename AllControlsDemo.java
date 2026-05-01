import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class AllControlsDemo extends Application {

    @Override
    public void start(Stage stage) {

        // Labels
        Label nameLabel = new Label("Name:");
        Label passLabel = new Label("Password:");
        Label genderLabel = new Label("Gender:");
        Label hobbyLabel = new Label("Hobbies:");
        Label countryLabel = new Label("Country:");

        // TextFields
        TextField nameField = new TextField();
        PasswordField passField = new PasswordField();

        // RadioButtons
        RadioButton male = new RadioButton("Male");
        RadioButton female = new RadioButton("Female");
        ToggleGroup group = new ToggleGroup();
        male.setToggleGroup(group);
        female.setToggleGroup(group);

        // CheckBoxes
        CheckBox sports = new CheckBox("Sports");
        CheckBox music = new CheckBox("Music");

        // ComboBox
        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll("India", "USA", "UK");

        // Button
        Button btn = new Button("Submit");

        // Result Label
        Label result = new Label();

        // Event Handling
        btn.setOnAction(e -> {
            String name = nameField.getText();
            String gender = male.isSelected() ? "Male" :
                            female.isSelected() ? "Female" : "Not selected";

            String hobbies = "";
            if (sports.isSelected()) hobbies += "Sports ";
            if (music.isSelected()) hobbies += "Music ";

            String country = combo.getValue();

            result.setText("Name: " + name +
                    "\nGender: " + gender +
                    "\nHobbies: " + hobbies +
                    "\nCountry: " + country);
        });

        // Layout
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setVgap(10);
        grid.setHgap(10);

        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(passLabel, 0, 1);
        grid.add(passField, 1, 1);

        grid.add(genderLabel, 0, 2);
        grid.add(male, 1, 2);
        grid.add(female, 2, 2);

        grid.add(hobbyLabel, 0, 3);
        grid.add(sports, 1, 3);
        grid.add(music, 2, 3);

        grid.add(countryLabel, 0, 4);
        grid.add(combo, 1, 4);

        grid.add(btn, 1, 5);
        grid.add(result, 1, 6);

        // Scene
        Scene scene = new Scene(grid, 400, 350);

        stage.setTitle("JavaFX All Controls Demo");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}