import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.apache.commons.csv.CSVFormat;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.ww.csv.validators.CsvValidator;

class CsvValidatorTests {

	@Test
	void testValidateCsvFormatSuccess() throws IOException {
		File f = File.createTempFile("csv_validator", ".csv");
		f.deleteOnExit();
		
		FileWriter writer = new FileWriter(f);
		writer.write("City,Customer Type,Report Date,Monthly Usage (kWh),Demand (kW),Reactive Demand (kVAR)" + System.lineSeparator());
		writer.write("Canton,Residential,August 2023,750,0,0");
		writer.close();
		
		CsvValidator validator = new CsvValidator(f.getAbsolutePath());
		Assertions.assertTrue(validator.validateCsvFormat(CSVFormat.EXCEL));
	}
	
	@Test
	void testValidateCsvFormatFailure_MissingColumn() throws IOException {
		File f = File.createTempFile("csv_validator", ".csv");
		f.deleteOnExit();
		
		FileWriter writer = new FileWriter(f);
		writer.write("City,Report Date,Monthly Usage (kWh),Demand (kW),Reactive Demand (kVAR)" + System.lineSeparator());
		writer.write("Canton,August 2023,750,0,0");
		writer.close();
		
		CsvValidator validator = new CsvValidator(f.getAbsolutePath());
		Assertions.assertFalse(validator.validateCsvFormat(CSVFormat.EXCEL));
	}

	@Test
	void testValidateCsvFormatFailure_NullValue() throws IOException {
		File f = File.createTempFile("csv_validator", ".csv");
		f.deleteOnExit();

		FileWriter writer = new FileWriter(f);
		writer.write("City,Customer Type,Report Date,Monthly Usage (kWh),Demand (kW),Reactive Demand (kVAR)" + System.lineSeparator());
		writer.write(",Residential,August 2023,750,0,0");
		writer.close();

		CsvValidator validator = new CsvValidator(f.getAbsolutePath());
		Assertions.assertFalse(validator.validateCsvFormat(CSVFormat.EXCEL));
	}

	@Test
	void testValidateCsvFormatFailure_InvalidCity() throws IOException {
		File f = File.createTempFile("csv_validator", ".csv");
		f.deleteOnExit();

		FileWriter writer = new FileWriter(f);
		writer.write("City,Customer Type,Report Date,Monthly Usage (kWh),Demand (kW),Reactive Demand (kVAR)" + System.lineSeparator());
		writer.write("Athens,Residential,August 2023,750,0,0");
		writer.close();

		CsvValidator validator = new CsvValidator(f.getAbsolutePath());
		Assertions.assertFalse(validator.validateCsvFormat(CSVFormat.EXCEL));
	}

	@Test
	void testValidateCsvFormatFailure_NonDouble() throws IOException {
		File f = File.createTempFile("csv_validator", ".csv");
		f.deleteOnExit();

		FileWriter writer = new FileWriter(f);
		writer.write("City,Customer Type,Report Date,Monthly Usage (kWh),Demand (kW),Reactive Demand (kVAR)" + System.lineSeparator());
		writer.write("Athens,Residential,August 2023,750,0,a");
		writer.close();

		CsvValidator validator = new CsvValidator(f.getAbsolutePath());
		Assertions.assertFalse(validator.validateCsvFormat(CSVFormat.EXCEL));
	}

}
