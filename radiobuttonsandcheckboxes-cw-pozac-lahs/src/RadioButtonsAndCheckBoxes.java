import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

// TODO: Auto-generated Javadoc
/**
 * The Class RadioButtonsAndCheckBoxes.
 */
public class RadioButtonsAndCheckBoxes extends Application {
	
	/** The main. */
	private BorderPane main;
	
	/** The pane. */
	private Pane pane;
	
	/** The scene. */
	private Scene scene;

	/**
	 * Start.
	 *
	 * @param primaryStage the primary stage
	 */
	@Override // Override the start method in the Application class
	public void start(Stage primaryStage) {

		// Part 1 - Complete TODO's 1-4

		// TODO #1 instantiate the BorderPane and Pane (ie, create the objects)
		// set pane in the Center section of main;
		main = new BorderPane();
		pane = new Pane();
		main.setCenter(pane);
		// TODO #2 - create the scene with the BorderPane main as the parent and a size
		// of 1000x800
		scene = new Scene(main, 1000, 800);

		// TODO #3
		// Create three RadioButtons - label them red, green and blue
		// Create a VBox and place the 3 RadioButtons in the VBox, and add the VBox to
		// the Left section of main.
		RadioButton redBtn = new RadioButton("Red");
		RadioButton greenBtn = new RadioButton("Green");
		RadioButton blueBtn = new RadioButton("Blue");
		VBox btnBox = new VBox();
		btnBox.getChildren().addAll(redBtn, greenBtn, blueBtn);
		main.setLeft(btnBox);
		// TODO #4
		// Create a Text shape - with whatever text you want, and place it in pane (not
		// main!) at (100,200)...
		// Set the text font to Tahoma - Bold - 24 points...
		// Write setOnAction for the RadioButtons to update the text fill color IF the
		// button is selected...
		Text t = new Text("Hello World!!!");
		pane.getChildren().add(t);
		t.relocate(100, 200);
		t.setFont(Font.font("Tahoma", FontWeight.BOLD, 24));
		redBtn.setOnAction(e -> t.setFill(Color.RED));
		greenBtn.setOnAction(e -> t.setFill(Color.GREEN));
		blueBtn.setOnAction(e -> t.setFill(Color.BLUE));
		// Part2 - implement 1-hot selection... per instructions...
		// TODO #5
		// Create a ToggleGroup, add radio Buttons to group. Notice the difference in
		// behavior
		ToggleGroup tg = new ToggleGroup();
		redBtn.setToggleGroup(tg);
		greenBtn.setToggleGroup(tg);
		blueBtn.setToggleGroup(tg);

		tg.selectToggle(redBtn);
		t.setFill(Color.RED);

		// Part3 - implement Check boxes...
		// TODO #6
		// Create a circle, rectangle and ellipse. Customize and specify x,y location.
		// Add the shapes to the pane and run...
		Circle circle = new Circle(150, 400, 50, Color.ORANGE);
		Rectangle rect = new Rectangle(300, 350, 120, 100);
		rect.setFill(Color.CORNFLOWERBLUE);
		Ellipse ellipse = new Ellipse(550, 400, 80, 50);
		ellipse.setFill(Color.LIGHTGREEN);
		pane.getChildren().addAll(circle, rect, ellipse);

		// TODO #7 - create a VBox to hold a checkbox for each shape and place it in the
		// right section of main...
		VBox cbBox = new VBox(10);
        main.setRight(cbBox);

		// TODO #8 - create a checkbox for each shape above and setSelected(true) to
		// match the current state...
		// add the checkbox to the VBox....
        CheckBox cbCircle = new CheckBox("Show Circle");
        CheckBox cbRect = new CheckBox("Show Rectangle");
        CheckBox cbEllipse = new CheckBox("Show Ellipse");
        cbCircle.setSelected(true);
        cbRect.setSelected(true);
        cbEllipse.setSelected(true);
        cbBox.getChildren().addAll(cbCircle, cbRect, cbEllipse);
        
		// TODO #9 - write the handler to control the visibility (setVisible()) of each
		// shape
		// based upon the Selected state of the corresponding checkbox...
        cbCircle.setOnAction(e -> circle.setVisible(cbCircle.isSelected()));
        cbRect.setOnAction(e -> rect.setVisible(cbRect.isSelected()));
        cbEllipse.setOnAction(e -> ellipse.setVisible(cbEllipse.isSelected()));

		primaryStage.setTitle("JavaFX RadioButtons and Checkboxes"); // Set the stage title
		primaryStage.setScene(scene); // Place the scene in the stage
		primaryStage.show(); // Display the stage
	}

	/**
	 * The main method.
	 *
	 * @param args the arguments
	 */
	public static void main(String[] args) {
		launch(args);
	}
}
