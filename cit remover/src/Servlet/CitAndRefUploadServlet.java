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

import cit.PasteRef;

@WebServlet("/PasteFilesServlet")
@MultipartConfig
public class CitAndRefUploadServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Directories for file uploads and XML storage
    private static final String UPLOAD_DIR = "D:\\Sync\\SpiralShare_Folder\\CleanFolder1\\SpiralUp";
    private static final String XML_SAVE_DIR = "D:\\Sync\\SpiralShare_Folder\\CleanFolder1\\SpiralUp-Xml";
    private static final String ORIGINAL_FILE_DIR = "D:\\Sync\\SpiralShare_Folder\\Cit Ce\\FOR AUTO FILE TAKEN\\SpiralUp"; // Directory for original files

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get the uploaded modified file
        Part modifiedFilePart = request.getPart("modifiedFile");
        String modifiedFileName = modifiedFilePart.getSubmittedFileName();
        String modifiedFilePath = UPLOAD_DIR + File.separator + modifiedFileName;

        // Save the modified file
        modifiedFilePart.write(modifiedFilePath);

        // Extract the portion of the modified file name before the first underscore (_)
        String baseFileName = modifiedFileName.substring(0, modifiedFileName.indexOf("_"));

        // Locate the original file in the predefined directory based on the base file name
        File originalFile = findOriginalFile(baseFileName);

        if (originalFile != null) {
            // Proceed with the original file
            String originalFilePath = originalFile.getAbsolutePath();

            // Convert DOCX to XML using DocXmlApp.exe for both files
            runDocXmlApp(originalFilePath);
            runDocXmlApp(modifiedFilePath);

            // Process the generated XML files using PasteRef class
            String originalXmlFilePath = originalFilePath.replace(".docx", ".xml");
            String modifiedXmlFilePath = modifiedFilePath.replace(".docx", ".xml");

            // Call the processFiles method
            PasteRef.processFiles(originalXmlFilePath, modifiedXmlFilePath);

            // Move the updated XML file to the XML_SAVE_DIR
            String updatedXmlFilePath = modifiedXmlFilePath.replace("_processed.xml", "_Updated.xml");
            File updatedXmlFile = new File(updatedXmlFilePath);

            if (updatedXmlFile.exists()) {
                File destinationFile = new File(XML_SAVE_DIR + File.separator + updatedXmlFile.getName());
                int count = 1;
                while (destinationFile.exists()) {
                    String newFileName = updatedXmlFile.getName().replace(".xml", "") + "_" + count + ".xml";
                    destinationFile = new File(XML_SAVE_DIR + File.separator + newFileName);
                    count++;
                }
                //Files.move(updatedXmlFile.toPath(), destinationFile.toPath());
                Files.move(updatedXmlFile.toPath(), destinationFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                // Run the XmlDocApp.exe to convert XML to DOCX
                runXmlDocApp(destinationFile.getAbsolutePath());

                // Prepare the DOCX file for download
                String docxFilePath = destinationFile.getAbsolutePath().replace(".xml", ".docx");
                File docxFile = new File(docxFilePath);

                // Check if the DOCX file exists and download it
                if (docxFile.exists()) {
                    response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
                    response.setHeader("Content-Disposition", "attachment;filename=" + docxFile.getName());
                    Files.copy(docxFile.toPath(), response.getOutputStream());
                    response.getOutputStream().flush();
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Converted DOCX file not found.");
                }
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Updated XML file not found.");
            }
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Original file not found.");
        }
    }

    // Method to locate the original file in the predefined directory
    private File findOriginalFile(String baseFileName) {
        File originalDir = new File(ORIGINAL_FILE_DIR);
        File[] matchingFiles = originalDir.listFiles((dir, name) -> name.startsWith(baseFileName) && name.endsWith(".docx"));
        return (matchingFiles != null && matchingFiles.length > 0) ? matchingFiles[0] : null;
    }

    // Method to run the external DocXmlApp.exe application to convert DOCX to XML
    private void runDocXmlApp(String docxFilePath) {
        try {
            String command = "D:\\Sync\\SpiralShare_Folder\\CleanFolder1\\DocXmlApp.exe " + docxFilePath;
            Process process = Runtime.getRuntime().exec(command);
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to run the XmlDocApp.exe to convert XML to DOCX
    private void runXmlDocApp(String xmlFilePath) {
        try {
            String command = "D:\\Sync\\SpiralShare_Folder\\CleanFolder1\\XmlDocApp.exe " + xmlFilePath;
            Process process = Runtime.getRuntime().exec(command);
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
