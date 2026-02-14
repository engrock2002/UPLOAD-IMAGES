package com.monir;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet("/upload")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 10 * 1024 * 1024,
    maxRequestSize = 20 * 1024 * 1024
)
public class UploadServlet extends HttpServlet {

    private static final String BASE_DIR =
        "/opt/tomcat/apache-tomcat-9.0.87/webapps/masarat_upload";

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // فولدر رئيسي (رقم الطلب)
        String folderName = request.getParameter("folder");
        if (folderName == null || folderName.trim().isEmpty()) {
            folderName = "gold";
        }
        folderName = folderName.replaceAll("[^a-zA-Z0-9_-]", "");

        // فولدر المشروع/البروجكت (مثل bnsh)
        String projectName = request.getParameter("project");
        if (projectName == null || projectName.trim().isEmpty()) {
            projectName = "default";
        }
        projectName = projectName.replaceAll("[^a-zA-Z0-9_-]", "");

        // المسار النهائي لحفظ الصور
        String uploadDirPath = BASE_DIR + "/" + projectName + "/" + folderName;

        // Parameter من JS لتحديد اسم الملف
        String fileNameParam = request.getParameter("fileName");

        Collection<Part> parts = request.getParts();
        List<String> paths = new ArrayList<>();

        File dir = new File(uploadDirPath);
        if (!dir.exists()) dir.mkdirs();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");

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

            // تحقق من نوع الصورة (MIME + content)
            String mimeType = part.getContentType();
            if (!mimeType.startsWith("image/")) continue;

            try (InputStream in = part.getInputStream()) {
                BufferedImage img = ImageIO.read(in);
                if (img == null) continue; // مش صورة صالحة
            }

            // إنشاء اسم الملف النهائي مع الوقت لتجنب التكرار
            String baseName;
            if (fileNameParam != null && !fileNameParam.trim().isEmpty()) {
                baseName = fileNameParam.replaceAll("[^a-zA-Z0-9_-]", "");
            } else {
                baseName = submitted.replaceAll("[^a-zA-Z0-9_-]", "_");
            }
            String timestamp = sdf.format(new Date());
          //  String fileName = baseName + "_" + timestamp + ext;
 
            
            String fileName = UUID.randomUUID().toString()+ "_" + timestamp + ext;
            // إعادة فتح InputStream لأنه استخدمناه للتحقق
            try (InputStream in = part.getInputStream()) {
                Path target = Paths.get(uploadDirPath, fileName);
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }

            paths.add("/masarat_upload/" + projectName + "/" + folderName + "/" + fileName);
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
