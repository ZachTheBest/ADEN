package myfileio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
* The Class MyFileIO.
*/
public class MyFileIO {
	
	/**
	 * Returns the File descriptor (Handle) for the given path.
	 * If filename is null, return null
	 *
	 * @param filename  the filename, including relative or absolute path
	 * @return  File object which contains information about the file
	 */
	public File getFileHandle (String filename) {
		if (filename == null) return null;
		return (new File(filename));
	}
	
	/**
	 * Creates an empty file, if it is safe to do so
	 * Pre-checks to be performed
	 *  1) check for an empty filename
	 *  2) check if the file exists 
	 *  If these checks occur, the file will not be created.
	 *  Otherwise, returns the result of the File createNewFile() method
	 *  This of course means that you need to get the File handle!
	 *  
	 *  Errors are not expected (given 1 and 2), but it is possible that
	 *  this method will generate an IOException or SecurityException.
	 *  Both should be caught here: the catch should print out a message
	 *  to the console indicating that the error occurred, and then 
	 *  call e.printStackTrace();
	 *
	 * @param filename the filename
	 * @return true, if successful
	 */
	public boolean createEmptyFile(String filename) {
	    File fh = getFileHandle(filename);
	    boolean status = false;
	    if (fh == null) return status;
	    if ("".equals(filename) || fh.exists())
	    	return status; 
	    try {
	    	status = fh.createNewFile();
	    }
	    catch (IOException e) {
	    	System.out.println("An IOException occurred.");
	    	e.printStackTrace();
	    }
	    catch (SecurityException e) {
	    	System.out.println("A Security Exception occurred.");
	    	e.printStackTrace();
	    }
	    return status;
	}
	
	/**
	 * Delete file.  Uses the File delete() method to delete a file
	 * Pre-checks:
	 * 1) the filename must not be empty
	 * 2) file must exist
	 * 3) file must actually be a file
	 * If these conditions are not met, the delete() should not be attempted
	 * 
	 *  Errors are not expected, but it is possible that
	 *  this method will generate a SecurityException.
	 *  This should be caught here: the catch should print out a message
	 *  to the console indicating that the error occurred, and then 
	 *  call e.printStackTrace();
	 *
	 * @param filename the filename
	 * @return true, if successful
	 */
	public boolean deleteFile(String filename) {
	    File fh = getFileHandle(filename);
	    boolean status = false;
	    if (fh == null) return status;
	    if ("".equals(filename) || !fh.exists() || !fh.isFile())
	    	return status; 
	    try {
	    	status = fh.delete();
	    }
	    catch (SecurityException e) {
	    	System.out.println("A Security Exception occurred.");
	    	e.printStackTrace();
	    }
	    return status;	
	}	

	/**
	 * This method checks information about the file handle 
	 * to determine if it is safe to read or write the file,
	 * based upon the requested access type.
	 * 
	 * If the name of the file is empty, return the appropriate
	 * error code - this does NOT depend upon the value of read
	 * 
	 * Conditions to read the file:
	 *   a) file exists
	 *   b) file is indeed a file
	 *   c) file has data
	 *   d) file has read access
	 *   
	 * Conditions to write the file:
	 *   a) file does not exist 
	 *   b) file exists, is writable, and is a file. Note that in this
	 *      case, you should should return WRITE_EXISTS to indicate
	 *      that the file can be written but does already exist.
	 *      
	 * If the conditions are not met, you should return the correct failure
	 * status. 
	 *
	 * @param file is the File descriptor. 
	 * @param read if true, perform the read checks; if false,
	 *        perform the write checks
	 * @return the results of the status checks. These are the
	 *        constants defined at the top of the file.
	 */
	public FileStatus checkFileStatus(File file, boolean read) {
		if ("".equals(file.getName())) 
			return FileStatus.EMPTY_NAME;
		if (read) {
			if (!file.exists())
				return FileStatus.FILE_DOES_NOT_EXIST;
			if (!file.isFile())
				return FileStatus.NOT_A_FILE;
			if (file.length() == 0)
				return FileStatus.ZERO_LENGTH_FILE;
			if (!file.canRead()) 
				return FileStatus.NO_READ_ACCESS;
		} else {
			if (file.exists()) {
				if (!file.canWrite()) 
					return FileStatus.NO_WRITE_ACCESS;
				return (file.isFile() ? FileStatus.WRITE_EXISTS : FileStatus.NOT_A_FILE);
			}
		}
		return FileStatus.FILE_OK;
	}
	
	/**
	 * Open a FileReader object for this File handle. 
	 * 
	 * Any exceptions should be caught here, but should NOT
	 * terminate - just return a null pointer.
	 *
	 * @param file the file handle
	 * @return FileReader object if successful, otherwise null
	 */
	public FileReader openFileReader(File file) {
		FileReader fr = null;
		try {
			fr = new FileReader(file);
		}
		catch (FileNotFoundException e) {
			System.out.println("ERROR - Did not find file for reading!!");
		}
		return fr;
	}
	
	/**
	 * Open FileWriter object for this File handle. 
	 * 
	 * Any exceptions should be caught here, but should NOT
	 * terminate - just return a null pointer.
	 *
	 * @param file the file handle
	 * @return FileWriter object if successful, otherwise null
	 */
	public FileWriter openFileWriter(File file) {
		FileWriter fw = null;
		try {
			fw = new FileWriter(file);
		}
		catch (IOException e) {
			System.out.println("IO Exception error - could not open file for writing!!");
		}
		return fw;
	}
	
	/**
	 * Open BufferedReader object for this File handle. 
	 *
	 * @param file the file handle
	 * @return BufferedReader object if successful, otherwise null
	 */
	public BufferedReader openBufferedReader(File file) {
		BufferedReader br = null;
		FileReader fr = openFileReader(file);
		if (fr != null)
			br = new BufferedReader(fr);
		return br;
	}
	
	/**
	 * Open BufferedWriter object for this File handle. 
	 *
	 * @param file the file handle
	 * @return BufferedWriter object if successful, otherwise null
	 */
	public BufferedWriter openBufferedWriter(File file) {
		BufferedWriter bw = null;
		FileWriter fw = openFileWriter(file);
		if (fw != null)
			bw = new BufferedWriter(fw);
		return bw;
	}
	
	/**
	 * Close file. 
	 *  Catches IOException if it occurs - output an error message, then 
	 *  e.printStackTrace
	 *
	 * @param fr the FileReader object
	 */
	public void closeFile(FileReader fr) {
		try {
			fr.close();
		}
		catch (IOException e) {
			System.out.println("Attempt to close FileReader failed");
			e.printStackTrace();
		}
	}
	
	/**
	 * Flush and Close file. 
	 *  Catches IOException if it occurs - output an error message, then 
	 *  e.printStackTrace
	 *
	 * @param fw the FileWriter object
	 */
	public void closeFile(FileWriter fw) {
		try {
			fw.flush();
			fw.close();
		}
		catch (IOException e) {
			System.out.println("Attempt to flush and close FileWriter failed");
			e.printStackTrace();
		}

	}

	/**
	 * Close file. 
	 *  Catches IOException if it occurs - output an error message, then 
	 *  e.printStackTrace
	 *
	 * @param br the BufferedReader object
	 */
	public void closeFile(BufferedReader br) {
		try {
			br.close();
		}
		catch (IOException e) {
			System.out.println("Attempt to close BufferedReader failed");
			e.printStackTrace();
		}
	}

	/**
	 * Flush and Close file. 
	 *  Catches IOException if it occurs - output an error message, then 
	 *  e.printStackTrace
	 *
	 * @param bw the BufferedWriter object
	 */
	public void closeFile(BufferedWriter bw) {
		try {
			bw.flush();
			bw.close();
		}
		catch (IOException e) {
			System.out.println("Attempt to flush and close BufferedWriter failed");
			e.printStackTrace();
		}
	}

}
