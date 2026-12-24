package myfileio;

// TODO: Auto-generated Javadoc
/**
 * The Enum FileStatus - used to convey the results of MyFileIO.checkFileStatus()
 */
public enum FileStatus {
	
	/** Indicates that the file is okay for the read or write operation. */
	FILE_OK,
	
	/** Indicates that the file name is empty */
	EMPTY_NAME,
	
	/** Indicates that the requested file is not a file (probably a directory) */
	NOT_A_FILE,
	
	/** Indicates that the requested file does not exist. */
	FILE_DOES_NOT_EXIST,
	
	/** Indicates that the file has no data. */
	ZERO_LENGTH_FILE,
	
	/** Indicates that the file exists but cannot be read. */
	NO_READ_ACCESS,
	
	/** Indicates that the file exists but cannot be written. */
	NO_WRITE_ACCESS,
	
	/** Indicates that the file to be written already exists. */
	WRITE_EXISTS
}
