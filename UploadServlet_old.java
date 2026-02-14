package com.monir;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet("/upload_old")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 10 * 1024 * 1024,
    maxRequestSize = 20 * 1024 * 1024
)
public class UploadServlet_old extends HttpServlet {

    private static final String UPLOAD_DIR =
        "/opt/tomcat/apache-tomcat-9.0.87/webapps/i/images/gold";

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        Collection<Part> parts = request.getParts();
        List<String> paths = new ArrayList<>();

        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) dir.mkdirs();

        for (Part part : parts) {

            if (!"files".equals(part.getName())) continue;
            if (part.getSize() == 0) continue;

            if (part.getContentType() == null ||
                !part.getContentType().startsWith("image/")) {
                continue;
            }

            String ext = ".png";
            String submitted = part.getSubmittedFileName();
            if (submitted != null && submitted.contains(".")) {
                ext = submitted.substring(submitted.lastIndexOf("."))
                               .toLowerCase();
            }

            String fileName = UUID.randomUUID().toString() + ext;
            Path target = Paths.get(UPLOAD_DIR, fileName);

            try (InputStream in = part.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }

            paths.add("/i/images/gold/" + fileName);
        }

        // ===== JSON يدوي بدون Gson =====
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
