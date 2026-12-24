import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class Sandbox extends Application {

	private Pane pane;
	private Scene scene;
	
	// Field to track number of button presses
    private int count = 0;
	
	@Override // Override the start method in the Application class
    public void start(Stage primaryStage) {
		// TODO #1 - instantiate the pane to be the parent
	    pane = new Pane();
		// TODO #2 - instantiate the scene with pane as the parent and 		
		//           a size of 1000x800
	    scene = new Scene(pane, 1000, 800);
		// TODO #3- You are going to create a variety of shapes with different attributes...
	    Circle c = new Circle(500, 400, 100);
        c.setStroke(Color.ALICEBLUE);
        c.setFill(Color.LIGHTBLUE);

        Rectangle r = new Rectangle(200, 200, 100, 90);
        r.setStroke(Color.GREEN);
        r.setFill(Color.LIGHTGREEN);

        Line l = new Line(150, 100, 150, 200);
        l.setStroke(Color.BLACK);
        l.setStrokeWidth(10);

        Ellipse el = new Ellipse(700, 150, 70, 40);
        el.setStroke(Color.SADDLEBROWN);
        el.setFill(Color.RED);

        Text t = new Text(400, 100, "Welcome to the Sandbox!");
        t.setFill(Color.DARKORANGE);
        t.setFont(Font.font("Verdana", FontWeight.BOLD, FontPosture.ITALIC, 30));
	    
		// TODO #4 - add the children to the pane....		
        pane.getChildren().addAll(c, r, l, el, t);
        
		// TODO #5 - How about a couple of buttons??? remember to add them to the pane!
        Button btnPressMe = new Button("Press Me");
        btnPressMe.setLayoutX(500);
        btnPressMe.setLayoutY(600);
        
        Button btnMoveCircle = new Button("Move Circle");
        btnMoveCircle.setLayoutX(100);
        btnMoveCircle.setLayoutY(600);

        Button btnChangeColor = new Button("Change Colors");
        btnChangeColor.setLayoutX(250);
        btnChangeColor.setLayoutY(600);
        
        Button btnDeleteFirst = new Button("Delete First");
        btnDeleteFirst.setLayoutX(700);
        btnDeleteFirst.setLayoutY(600);

        pane.getChildren().addAll(btnPressMe, btnMoveCircle, btnChangeColor, btnDeleteFirst);
        
		// TODO #6 - Let's make these buttons useful by defining event handlers using
		//           the setOnAction method().
        btnPressMe.setOnAction(e -> incButtonCount());

        btnDeleteFirst.setOnAction(eh -> {
            if (!pane.getChildren().isEmpty()) {
                for (int i = 0; i < pane.getChildren().size(); i++) {
                    if (!(pane.getChildren().get(i) instanceof Button)) {
                        pane.getChildren().remove(i);
                        break;
                    }
                }
            }
        });


		primaryStage.setTitle("JavaFX Sandbox"); // Set the stage title
		primaryStage.setScene(scene); // Place the scene in the stage
		primaryStage.show(); // Display the stage
  }
	
	// Method to increment the button press count
    private void incButtonCount() {
        System.out.println("Press Me button has been pressed " + (++count) + " times");
    }
  
  public static void main(String[] args) { 
    launch(args);
  }
}

