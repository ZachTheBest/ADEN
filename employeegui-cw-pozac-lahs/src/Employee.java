
// TODO: Auto-generated Javadoc
/**
 * The Class Employee.
 */
public class Employee {
	
	/** The emp ID. */
	private int empID;
	
	/** The first name. */
	private String firstName;
	
	/** The last name. */
	private String lastName;
	
	/** The ssn. */
	private String SSN;
	
	/** The age. */
	private int age;
	
	/** The pronouns. */
	private String pronouns;
	
	/** The salary. */
	private double salary;
	
	/** The years. */
	private int years;
	
	/** The dept. */
	private String dept;

	/** The last assigned ID. */
	private static int lastAssignedID = 0;

	/**
	 * Instantiates a new employee.
	 *
	 * @param firstName the first name
	 * @param lastName the last name
	 * @param SSN the ssn
	 * @param age the age
	 * @param pronouns the pronouns
	 * @param salary the salary
	 * @param years the years
	 * @param dept the dept
	 */
	public Employee(String firstName, String lastName, String SSN, int age, String pronouns, double salary, int years,
			String dept) {
		this.empID = ++lastAssignedID;
		this.firstName = firstName;
		this.lastName = lastName;
		this.SSN = SSN;
		this.age = age;
		this.pronouns = pronouns == null ? "" : pronouns;
		this.salary = salary;
		this.years = years;
		this.dept = dept == null ? "" : dept;
	}

/**
 * Gets the emp ID.
 *
 * @return the emp ID
 */
// getters and setters
	public int getEmpID() {
		return empID;
	}

	/**
	 * Gets the first name.
	 *
	 * @return the first name
	 */
	public String getFirstName() {
		return firstName;
	}

	/**
	 * Sets the first name.
	 *
	 * @param firstName the new first name
	 */
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	/**
	 * Gets the last name.
	 *
	 * @return the last name
	 */
	public String getLastName() {
		return lastName;
	}

	/**
	 * Sets the last name.
	 *
	 * @param lastName the new last name
	 */
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	/**
	 * Gets the ssn.
	 *
	 * @return the ssn
	 */
	public String getSSN() {
		return SSN;
	}

	/**
	 * Sets the ssn.
	 *
	 * @param sSN the new ssn
	 */
	public void setSSN(String sSN) {
		SSN = sSN;
	}

	/**
	 * Gets the age.
	 *
	 * @return the age
	 */
	public int getAge() {
		return age;
	}

	/**
	 * Sets the age.
	 *
	 * @param age the new age
	 */
	public void setAge(int age) {
		this.age = age;
	}

	/**
	 * Gets the pronouns.
	 *
	 * @return the pronouns
	 */
	public String getPronouns() {
		return pronouns;
	}

	/**
	 * Sets the pronouns.
	 *
	 * @param pronouns the new pronouns
	 */
	public void setPronouns(String pronouns) {
		this.pronouns = pronouns;
	}

	/**
	 * Gets the salary.
	 *
	 * @return the salary
	 */
	public double getSalary() {
		return salary;
	}

	/**
	 * Sets the salary.
	 *
	 * @param salary the new salary
	 */
	public void setSalary(double salary) {
		this.salary = salary;
	}

	/**
	 * Gets the years.
	 *
	 * @return the years
	 */
	public int getYears() {
		return years;
	}

	/**
	 * Sets the years.
	 *
	 * @param years the new years
	 */
	public void setYears(int years) {
		this.years = years;
	}

	/**
	 * Gets the dept.
	 *
	 * @return the dept
	 */
	public String getDept() {
		return dept;
	}

	/**
	 * Sets the dept.
	 *
	 * @param dept the new dept
	 */
	public void setDept(String dept) {
		this.dept = dept;
	}
	
	/**
	 * Reset the static ID counter to zero. Package-level access as required by the
	 * assignment.
	 */
	static void resetStaticID() {
		lastAssignedID = 0;
	}

	/**
	 * Returns the salary as a fixed point string (with two decimal places).
	 * This eliminates the problems where large floating point numbers get
	 * converted to scientific notation when writing to a file, to the console, or
	 * as part of a string to be displayed in the view. Updated the toString() method
	 * to call this to get the Salary.
	 *
	 * @return the fixed point salary
	 */
	public String getFixedPointSalary() {
		return String.format(String.format("%.2f",((long) (salary*100)/100.0)));
	}


	/**
	 * To string.
	 *
	 * @return the string
	 */
	public String toString( ) {
			String str = String.format("%-8s\t","Name:")+firstName+" "+lastName;
			str += (!pronouns.isEmpty()) ? " ("+pronouns+")\n" : "\n";
			str = str +    String.format("%-8s\t", "SSN")+String.format("%-16s\t",SSN );
			str = str +    String.format("%-16s\t","Employee ID:")+empID+"\n";
			str = str +    String.format("%-8s\t","Age:")+String.format("%-16d\t\t",
					age)+String.format("%-20s\t","Years Exp:")+years+"\n";
			if(dept.equals("Finance")) {
				str = str +    String.format("%-8s\t","Dept:")+String.format("%-16s\t\t",dept);
			} else {
				str = str +    String.format("%-8s\t","Dept:")+String.format("%-16s\t",dept);		
			}
			str = str +    String.format("%-20s\t\t","Salary:")+ getFixedPointSalary();
			return(str);
	}
}
