import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import myfileio.MyFileIO;

// TODO: Auto-generated Javadoc
/**
 * The Class ListController.
 */
public class ListController {
	
	/** The employees. */
	private ArrayList<Employee> employees;
	
	/** The Constant DEBUG. */
	private static final boolean DEBUG = true;
	
	/** The Constant SSN_PATTERN. */
	private static final Pattern SSN_PATTERN = Pattern.compile("^\\d{3}-\\d{2}-\\d{4}$");
	
	private static final int TOKEN_LENGTH = 9;

	/**
	 * Instantiates a new list controller.
	 */
	public ListController() {
		// Reset Employee static ID counter
        Employee.resetStaticID();
		employees = new ArrayList<Employee>();
		initializeEmployeeDB();
	}

	/**
	 * Adds the employee.
	 *
	 * @param fname the fname
	 * @param lname the lname
	 * @param SSN the ssn
	 * @param ageStr the age str
	 * @param pronouns the pronouns
	 * @param salaryStr the salary str
	 * @param yearsStr the years str
	 * @param dept the dept
	 * @return the string
	 */
	String addEmployee(String fname, String lname, String SSN, String ageStr,
            String pronouns, String salaryStr, String yearsStr, String dept) {
		// TODO #6
		// controller needs to convert the numeric string data -
		// use Integer.parseInt() or Double.parseDouble() for ints and doubles
		// years should be int, salary should be a double....
		// Then, add the new employee to the employees list!
		// for initial demo and debugging, set DEBUG to true;
		if (blankSect(fname, lname, SSN, ageStr, salaryStr, yearsStr, dept)) return "Required field is empty";
		
		String result = SSNChecker(SSN);
        if(!result.equals("")) return result;

        // Parse numeric values safely
        int age, years;
        double salary;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException ex) {
            return "Age must be an integer";
        }

        try {
            years = Integer.parseInt(yearsStr);
        } catch (NumberFormatException ex) {
            return "Years must be an integer";
        }

        try {
            salary = Double.parseDouble(salaryStr);
        } catch (NumberFormatException ex) {
            return "Salary must be a number";
        }

        // Business rules
        if (age < 16) return "Employee must be at least 16 years old";
        
        if(age > 70) System.out.println("Caution. Past max age of 70.");
        
        // Flag anomalies between age and years of experience: just print to console
        if (years > age - 16) return "Warning: Years of experience does not match with age for SSN " + SSN;

        // Minimum salary check
        if (salary < 31200.0) return "Salary must be at least $31,200";

        // All good — create and add
        Employee emp = new Employee(fname, lname, SSN, age, pronouns, salary, years, dept);
        employees.add(emp);

        if (DEBUG) System.out.println("Added employee: " + emp);

        return "";
	}
	
	/**
	 * Blank sect.
	 *
	 * @param fname the fname
	 * @param lname the lname
	 * @param SSN the ssn
	 * @param ageStr the age str
	 * @param salaryStr the salary str
	 * @param yearsStr the years str
	 * @param dept the dept
	 * @return true, if successful
	 */
	private boolean blankSect(String fname, String lname, String SSN, String ageStr, String salaryStr, 
			String yearsStr, String dept) {
		return isEmpty(fname) || isEmpty(lname) || isEmpty(SSN) || isEmpty(ageStr) 
				|| isEmpty(salaryStr) || isEmpty(yearsStr) || isEmpty(dept);
	}
	
	/**
	 * Helper method for SSN Checker.
	 *
	 * @param SSN the ssn
	 * @return the string
	 */
	private String SSNChecker(String SSN) {
		// SSN format
        Matcher m = SSN_PATTERN.matcher(SSN);
        if (!m.matches()) return "Invalid SSN format";

        // Duplicate SSN check
        for (Employee e : employees) {
            if (e.getSSN().equals(SSN)) return "Duplicate SSN";
        }
		return "";
	}
	
	/**
	 * Checks if is empty.
	 *
	 * @param s the s
	 * @return true, if is empty
	 */
    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

	/**
	 * Gets the employee data str.
	 *
	 * @return the employee data str
	 */
	public String[] getEmployeeDataStr() {
		// temporary placeholder for compilation reasons - will remove later...
		String[] temp = new String[employees.size()];
		for (int i = 0; i < employees.size(); i++) {
			temp[i] = employees.get(i).toString();
		}
		return (temp);

	}

	/**
	 * Save employee DB.
	 */
	void saveEmployeeDB() {
		MyFileIO a = new MyFileIO();
		String filename = "empDB.dat";

		sortByID();
		
		// Create/overwrite file
		a.createEmptyFile(filename);
		BufferedWriter bw = a.openBufferedWriter(a.getFileHandle(filename));

		try {
			for (Employee emp : employees) {
				// |,| separator between fields
				String salaryStr = emp.getFixedPointSalary();
				String line = emp.getEmpID() + "|,|" + emp.getFirstName() + "|,|" + emp.getLastName() + "|,|" + emp.getSSN() + "|,|" + emp.getAge() + "|,|" + emp.getPronouns() + "|,|" + salaryStr + "|,|" + emp.getYears() + "|,|" + emp.getDept() + "\n";
				bw.write(line);
			}
		} catch (IOException ex) {
			System.out.println("Fatal error writing to file!");
			ex.printStackTrace();
		} finally {
			a.closeFile(bw);
		}

		if (DEBUG)
			System.out.println("Employee database saved to " + filename);
	}
	
	/**
	 * Initialize employee DB.
	 */
	private void initializeEmployeeDB() {
        MyFileIO a = new MyFileIO();
        String filename = "empDB.dat";
        BufferedReader br = a.openBufferedReader(a.getFileHandle(filename));
        if (br == null) return;

        try {
            String line;
            while ((line = br.readLine()) != null) {
                // split with pattern "\\|,\\|"
                String[] tokens = line.split("\\|,\\|");
                if (tokens.length >= TOKEN_LENGTH) {
                    addEmployee(tokens[1], tokens[2], tokens[3], tokens[4], tokens[5], tokens[6], tokens[7], tokens[8]);
                }
            }
        } catch (IOException e) {
            System.out.println("Fatal error reading from file!");
            e.printStackTrace();
        } finally {
            a.closeFile(br);
        }

        if (DEBUG) System.out.println("Employee database restored from " + filename);
    }
	
	// Sorting helpers and comparators

    /**
	 * Sort by ID.
	 */
	void sortByID() {
        Collections.sort(employees, new ByID());
    }

    /**
     * Sort by name.
     */
    void sortByName() {
        Collections.sort(employees, new ByName());
    }

    /**
     * Sort by salary.
     */
    void sortBySalary() {
        Collections.sort(employees, new BySalary());
    }
    
    // comparators
    /**
     * The Class ByID.
     */
    private class ByID implements Comparator<Employee> {
        
        /**
         * Compare.
         *
         * @param o1 the o 1
         * @param o2 the o 2
         * @return the int
         */
        public int compare(Employee o1, Employee o2) {
            return Integer.compare(o1.getEmpID(), o2.getEmpID());
        }
    }

    /**
     * The Class ByName.
     */
    private class ByName implements Comparator<Employee> {
        
        /**
         * Compare.
         *
         * @param o1 the o 1
         * @param o2 the o 2
         * @return the int
         */
        public int compare(Employee o1, Employee o2) {
            int lastCmp = o1.getLastName().compareToIgnoreCase(o2.getLastName());
            if (lastCmp != 0) return lastCmp;
            return o1.getFirstName().compareToIgnoreCase(o2.getFirstName());
        }
    }

    /**
     * The Class BySalary.
     */
    private class BySalary implements Comparator<Employee> {
        
        /**
         * Compare.
         *
         * @param o1 the o 1
         * @param o2 the o 2
         * @return the int
         */
        public int compare(Employee o1, Employee o2) {
            return Double.compare(o1.getSalary(), o2.getSalary());
        }
    }
    
    // utility
    /**
     * Gets the num employees.
     *
     * @return the num employees
     */
    public int getNumEmployees() {
        return employees.size();
    }
    
    // for testing/debugging
    /**
     * Gets the employees.
     *
     * @return the employees
     */
    public ArrayList<Employee> getEmployees() {
        return employees;
    }
    
    // reset method required by spec (delegates to Employee.resetStaticID())
    /**
     * Reset static ID.
     */
    void resetStaticID() {
        Employee.resetStaticID();
        employees.clear();
    }
}
