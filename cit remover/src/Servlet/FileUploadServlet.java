package Servlet;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import java.nio.file.StandardCopyOption;

import cit.RemoveRefAndCit1;

@WebServlet("/uploadServlet")
@MultipartConfig
public class FileUploadServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Directory for original uploads
    private static final String UPLOAD_DIR = "D:\\Sync\\SpiralShare_Folder\\CleanFolder\\SpiralUp";
    
    // Directory to save the processed XML file
    private static final String PROCESSED_XML_DIR = "D:\\Sync\\SpiralShare_Folder\\CleanFolder\\SpiralUp-Xml";
    
    // Path to the executable for converting XML to DOCX
    private static final String XML_TO_DOCX_EXE = "D:\\Sync\\SpiralShare_Folder\\CleanFolder\\XmlDocApp.exe";
    
    // Path to the new executable that runs after copying
    private static final String AUTO_DOC_XML_EXE = "D:\\Sync\\SpiralShare_Folder\\Cit Ce\\FOR AUTO FILE TAKEN\\DocXmlApp.exe";

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get the uploaded file from the form
        Part filePart = request.getPart("file");
        String fileName = filePart.getSubmittedFileName();
        String filePath = UPLOAD_DIR + File.separator + fileName;

        // Save the file to the upload directory
        filePart.write(filePath);
        
        // Create a copy of the uploaded file in the CE folder
        File originalFile = new File(filePath);
        File copyLocation = new File("D:\\Sync\\SpiralShare_Folder\\Cit Ce\\FOR AUTO FILE TAKEN\\SpiralUp" + File.separator + fileName);

        // Copy the file
        Files.copy(originalFile.toPath(), copyLocation.toPath(), StandardCopyOption.REPLACE_EXISTING);

        // Run the external executable located in the FOR AUTO FILE TAKEN folder after copying the file
        runAutoDocXmlApp(copyLocation.getAbsolutePath());

        // Convert DOCX to XML using DocXmlApp.exe
        runDocXmlApp(filePath);

        // Process the generated XML file using RemoveRefAndCit1 class
        String xmlFilePath = filePath.replace(".docx", ".xml");
        RemoveRefAndCit1.processFile(xmlFilePath);

        // Save the processed XML file to the SpiralUp-Xml directory
        File processedXmlFile = new File(xmlFilePath);
        String processedXmlSavePath = PROCESSED_XML_DIR + File.separator + processedXmlFile.getName();
        File destinationFile = new File(processedXmlSavePath);

        // Generate a unique filename if the file already exists
        int count = 1;
        while (destinationFile.exists()) {
            String newFileName = processedXmlFile.getName().replace(".xml", "") + "_" + count + ".xml";
            destinationFile = new File(PROCESSED_XML_DIR + File.separator + newFileName);
            count++;
        }

        // Move the processed XML file
        Files.move(processedXmlFile.toPath(), destinationFile.toPath());

        // Convert the processed XML to DOCX using XmlDocApp.exe
        runXmlToDocxApp(destinationFile.getAbsolutePath());

        // Prepare the DOCX file for download
        String docxFilePath = destinationFile.getAbsolutePath().replace(".xml", ".docx");
        File docxFile = new File(docxFilePath);

        if (docxFile.exists()) {
            // Set content type and initiate download
            response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName.replace(".docx", "_processed.docx"));
            Files.copy(docxFile.toPath(), response.getOutputStream());
            response.getOutputStream().flush();
        } else {
            // Handle file not found error
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Processed DOCX file not found.");
        }
    }

    // Method to run the external application to convert DOCX to XML
    private void runDocXmlApp(String docxFilePath) {
        try {
            String command = "D:\\Sync\\SpiralShare_Folder\\CleanFolder\\DocXmlApp.exe " + docxFilePath;
            Process process = Runtime.getRuntime().exec(command);
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to run the external application to convert XML to DOCX
    private void runXmlToDocxApp(String xmlFilePath) {
        try {
            String command = XML_TO_DOCX_EXE + " " + xmlFilePath;
            Process process = Runtime.getRuntime().exec(command);
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to run the executable in the Cit Ce folder after copying the file
    private void runAutoDocXmlApp(String filePath) {
        try {
            String command = AUTO_DOC_XML_EXE + " " + filePath;
            Process process = Runtime.getRuntime().exec(command);
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
