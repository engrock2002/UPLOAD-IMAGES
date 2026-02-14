package com.monir;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/upload-param")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 50 * 1024 * 1024,      
    maxRequestSize = 100 * 1024 * 1024
)
public class UploadServlet_param extends HttpServlet {

    private static final String BASE_DIR =
        "/opt/tomcat/apache-tomcat-9.0.87/webapps/masarat_upload";

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String folderName = request.getParameter("folder");

        if (folderName == null || folderName.trim().isEmpty()) {
            folderName = "gold";
        }

        folderName = folderName.replaceAll("[^a-zA-Z0-9_-]", "");

        String uploadDirPath = BASE_DIR + "/" + folderName;

        Collection<Part> parts = request.getParts();
        List<String> paths = new ArrayList<>();

        File dir = new File(uploadDirPath);
        if (!dir.exists()) dir.mkdirs();

        for (Part part : parts) {

            if (!"files".equals(part.getName())) continue;
            if (part.getSize() == 0) continue;

            String submitted = part.getSubmittedFileName();
            if (submitted == null) continue;

            // استخراج الامتداد الحقيقي
            String ext = "";
            int dot = submitted.lastIndexOf(".");
            if (dot > -1) {
                ext = submitted.substring(dot).toLowerCase();
            }

            String fileName = UUID.randomUUID().toString() + ext;
            Path target = Paths.get(uploadDirPath, fileName);

            try (InputStream in = part.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }

           // paths.add("/i/images/" + folderName + "/" + fileName);
		   paths.add("/masarat_upload/" + folderName + "/" + fileName);

        }

        // JSON response
        StringBuilder json = new StringBuilder();
        json.append("{\"ok\":true,\"paths\":[");

        for (int i = 0; i < paths.size(); i++) {
            json.append("\"").append(paths.get(i)).append("\"");
            if (i < paths.size() - 1) json.append(",");
        }

        json.append("]}");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json.toString());
    }
}
