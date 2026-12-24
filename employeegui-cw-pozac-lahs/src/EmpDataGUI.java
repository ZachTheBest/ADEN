
/**
 * 
 */

import javafx.application.Application;
import javafx.collections.FXCollections;
//import javafx.geometry.Insets;
//import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// TODO: Auto-generated Javadoc
/**
 * The Class EmpDataGUI.
 *
 * @author Scott
 */
public class EmpDataGUI extends Application {
	
	/** The main. */
	private BorderPane main = new BorderPane();
	
	/** The grid. */
	private GridPane grid = new GridPane();
	
	/** The controller. */
	private ListController controller = new ListController();
	// TODO #1:
	// create private TextField variables for Name, SSN, Salary and Years
	/** The years field. */
	// so that they can be accessed directly by methods inside this class.
	private TextField firstNameField, lastNameField, ssnField, ageField, pronounsField, salaryField, yearsField;
    
    /** The p stage. */
    private Stage pStage; // saved primary stage for scene switching

	
	/** The scroll. */
	private ScrollPane scroll = new ScrollPane();
	
	/** The dept group. */
	private ToggleGroup deptGroup = new ToggleGroup();
	
	/** The scene. */
	Scene scene;

	/**
	 * Start.
	 *
	 * @param primaryStage the primary stage
	 */
	@Override
	public void start(Stage primaryStage) {
		
		pStage = primaryStage;
		
		scene = new Scene(main, 400, 500);

		// TODO #2:
		// create Labels for Name, SSN, Salary and Years
		Label fnL = new Label("First Name:");
        Label lnL = new Label("Last Name:");
        Label ssnL = new Label("SSN:");
        Label ageL = new Label("Age:");
        Label pronL = new Label("Pronouns:");
        Label salaryL = new Label("Salary:");
        Label yearsL = new Label("Years:");
        Label depL = new Label("Dept:");
		Label employeeDataL = new Label("EMPLOYEE DATA ENTRY");

		// TODO #3
		// instantiate (new) TextFields (already declared above) for Name, SSN, Salary
		// and Years
		firstNameField = new TextField();
        lastNameField = new TextField();
        ssnField = new TextField();
        ageField = new TextField();
        pronounsField = new TextField();
        salaryField = new TextField();
        yearsField = new TextField();
        
        //Menu for which department
        RadioButton engBtn = new RadioButton("Engineering");
		RadioButton markBtn = new RadioButton("Marketing/Sales");
		RadioButton manuBtn = new RadioButton("Manufacturing");
		RadioButton finBtn = new RadioButton("Finance");
		RadioButton hrBtn = new RadioButton("Human Resources");
		RadioButton csBtn = new RadioButton("Customer Support");
		RadioButton manaBtn = new RadioButton("Management");
		engBtn.setSelected(true);
		VBox btnBox = new VBox();
		btnBox.getChildren().addAll(engBtn, markBtn, manuBtn, finBtn, hrBtn, csBtn, manaBtn);
		engBtn.setToggleGroup(deptGroup);
		markBtn.setToggleGroup(deptGroup);
		manuBtn.setToggleGroup(deptGroup);
		finBtn.setToggleGroup(deptGroup);
		hrBtn.setToggleGroup(deptGroup);
		csBtn.setToggleGroup(deptGroup);
		manaBtn.setToggleGroup(deptGroup);
        
		// TODO #4
		// Create Add Employee Button, and write the setOnAction handler to call the
		// controller
		// to add the new Employee data
		Button employee = new Button("Add Employee");
		employee.setOnAction(e -> {
			String fname = firstNameField.getText();
            String lname = lastNameField.getText();
            String ssn = ssnField.getText();
            String age = ageField.getText();
            String pron = pronounsField.getText();
            String salary = salaryField.getText();
            String years = yearsField.getText();
            String dept = ((RadioButton) deptGroup.getSelectedToggle()).getText();

            String result = controller.addEmployee(fname, lname, ssn, age, pron, salary, years, dept);
            if (!result.isEmpty()) {
                Alert alert = new Alert(AlertType.WARNING);
                alert.setHeaderText("Add Employee Failed");
                alert.setContentText(result);
                alert.showAndWait();
            } else {
                // success: clear fields and reset dept to default
                firstNameField.clear();
                lastNameField.clear();
                ssnField.clear();
                ageField.clear();
                pronounsField.clear();
                salaryField.clear();
                yearsField.clear();
                engBtn.setSelected(true);
            }
		});

		// View Employees button
		Button viewEmployees = new Button("View Employees");
		viewEmployees.setOnAction(e -> {
			buildAndShowViewScene();
		});

		// Back button
		Button back = new Button("Back");
		back.setOnAction(e -> {
			primaryStage.setScene(scene);
		});

		// Save DB button
		Button dbSave = new Button("Save Employee DB");
		dbSave.setOnAction(e -> {
			controller.saveEmployeeDB();
		});

		// TODO #5
		// add all the labels, textfields and button to gridpane main. refer to the
		// slide
		// for ordering...
		grid.add(fnL, 0, 0);
		grid.add(firstNameField, 1, 0);
		grid.add(lnL, 0, 1);
		grid.add(lastNameField, 1, 1);
		grid.add(ssnL, 0, 2);
		grid.add(ssnField, 1, 2);
		grid.add(ageL, 0, 3);
		grid.add(ageField, 1, 3);
		grid.add(pronL, 0, 4);
		grid.add(pronounsField, 1, 4);
		grid.add(salaryL, 0, 5);
        grid.add(salaryField, 1, 5);
        grid.add(yearsL, 0, 6);
        grid.add(yearsField, 1, 6);
        grid.add(depL, 0, 7);
		grid.add(btnBox, 1, 7);
		
		
		
		grid.add(employee, 0, 8);

		// Add view employee button to main screen
		grid.add(viewEmployees, 1, 8);
		grid.add(dbSave, 2, 8);
		
		HBox bottomBox = new HBox(10, employee, viewEmployees, dbSave);
        
		// Add Label, List, and bottom buttons
		main.setTop(employeeDataL);
		main.setCenter(grid);
		main.setBottom(bottomBox);

		primaryStage.setTitle("Employees");
		primaryStage.setScene(scene);
		primaryStage.show();
	}

	// don't worry about this yet - part of part2
	
	/**
	 * Builds the and show view scene.
	 */
	private void buildAndShowViewScene() {
		BorderPane viewPane = new BorderPane();
		Label topLabel = new Label("EMPLOYEE DATA");
		viewPane.setTop(topLabel);
		
		
		String[] empDataStr = controller.getEmployeeDataStr();
		ListView<String> lv = new ListView<>(FXCollections.observableArrayList(empDataStr));
		lv.setPrefWidth(400);
		scroll.setContent(lv);
        scroll.setFitToWidth(true);
        viewPane.setCenter(scroll);
		
        Button backBtn = new Button("Back");
        Button sortName = new Button("Sort by Name");
        Button sortID = new Button("Sort by ID");
        Button sortSalary = new Button("Sort by Salary");
        HBox bottom = new HBox(8, backBtn, sortName, sortID, sortSalary);
        viewPane.setBottom(bottom);

        Scene scene2 = new Scene(viewPane, 400, 500);
        
        // handlers
        backBtn.setOnAction(ev -> {pStage.setScene(scene);});

        sortName.setOnAction(ev -> {
        	controller.sortByName();
        	buildAndShowViewScene();
        });

        sortID.setOnAction(ev -> {
        	controller.sortByID();
        	buildAndShowViewScene();
        });

        sortSalary.setOnAction(ev -> {
        	controller.sortBySalary(); 
        	buildAndShowViewScene();
        });

        // Show the new scene (reconstructed each time)
        pStage.setScene(scene2);
	}

	/**
	 * The main method.
	 *
	 * @param args the arguments
	 */
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Application.launch(args);
	}

};
