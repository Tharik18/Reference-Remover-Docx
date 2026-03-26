
package Servlet;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet("/uploadFile")
@MultipartConfig/*(fileSizeThreshold = 1024 * 1024 * 10,    // 10 MB
                 maxFileSize = 1024 * 1024 * 50,         // 50 MB
                 maxRequestSize = 1024 * 1024 * 100) */    // 100 MB
public class SpellCheckServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Handle file upload
        Part filePart = request.getPart("file");
        String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
        String filePath = "D:/UploadedFiles/" + fileName;

        // Save the file to the server
        File fileToSave = new File(filePath);
        try (InputStream fileContent = filePart.getInputStream()) {
            Files.copy(fileContent, fileToSave.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        // Spell check processing
        String correctedFilePath = processSpellCheck(fileToSave);

        // Set up download for the corrected file
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setHeader("Content-Disposition", "attachment; filename=" + new File(correctedFilePath).getName());
        try (FileInputStream fis = new FileInputStream(correctedFilePath);
             OutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
        }
    }

    // Process spell check logic
    private String processSpellCheck(File docxFile) throws IOException {
        // Step 1: Extract text from the DOCX file (using Apache POI)
        String text = extractTextFromDocx(docxFile);

        // Step 2: Call the spell check API (use a mock method for now)
        String spellCheckedText = callSpellCheckAPI(text);

        // Step 3: Write the corrected text back to DOCX
        String correctedFilePath = "D:/CorrectedFiles/corrected_" + docxFile.getName();
        writeTextToDocx(spellCheckedText, correctedFilePath);

        return correctedFilePath;
    }

    // Mock method for calling spell check API
    private String callSpellCheckAPI(String text) {
        // Replace this with actual API call logic
        // Example: HTTP request to a spell-checking service
        return text.replaceAll("mistkae", "mistake"); // Simulating correction
    }

    // Extract text from DOCX file (Apache POI code needed here)
    private String extractTextFromDocx(File docxFile) throws IOException {
        // Using Apache POI or any other library to extract text from .docx
        // Simulating extracted text for the example:
        return "This is a sample text with a mistkae.";  // Simulate extracted text
    }

    // Write corrected text back into a DOCX file (Apache POI code needed here)
    private void writeTextToDocx(String text, String filePath) throws IOException {
        // Using Apache POI to write the corrected text back to a new DOCX file
        // Simulate writing a corrected file for the example:
        Files.write(Paths.get(filePath), text.getBytes(StandardCharsets.UTF_8));
    }
}
