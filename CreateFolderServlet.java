package com.monir;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/create-folder")
@MultipartConfig   // 👈 السطر المهم
public class CreateFolderServlet extends HttpServlet {

    private static final String BASE_DIR =
         "/opt/tomcat/apache-tomcat-9.0.87/webapps/masarat_upload";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String folderName = request.getParameter("folderName");

        Map<String, String> result = new HashMap<>();

        if (folderName == null || folderName.trim().isEmpty()) {
            result.put("status", "error");
            result.put("message", "Folder name is required");
            response.getWriter().write(toJson(result));
            return;
        }

        folderName = folderName.replaceAll("[^a-zA-Z0-9_-]", "");

        File folder = new File(BASE_DIR, folderName);

        if (folder.exists()) {
            result.put("status", "exists");
       //     result.put("path", "/i/images/" + folderName);
       String publicUrl = "https://fbn-oman.com/masarat_upload/" + folderName;

result.put("path", publicUrl);
        } else {
            if (folder.mkdirs()) {
                result.put("status", "success");
             //   result.put("path", "/i/images/" + folderName);
             String publicUrl = "https://fbn-oman.com/masarat_upload/" + folderName;

result.put("path", publicUrl);
            } else {
                result.put("status", "error");
                result.put("message", "Failed to create folder");
            }
        }

        response.getWriter().write(toJson(result));
    }

    private String toJson(Map<String, String> map) {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, String> e : map.entrySet()) {
            sb.append("\"").append(e.getKey()).append("\":");
            sb.append("\"").append(e.getValue()).append("\"");
            if (i++ < map.size() - 1) sb.append(",");
        }
        sb.append("}");
        return sb.toString();
    }
}
