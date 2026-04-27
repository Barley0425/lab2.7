package com.example.servlet;

import com.example.db.DBException;
import com.example.model.User;
import com.example.service.UserService;
import java.io.*;
import java.net.URLEncoder;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/explorer")
public class FileExplorerServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() throws ServletException {
        try {
            userService = new UserService();
            System.out.println("FileExplorerServlet инициализирован");
        } catch (DBException e) {
            throw new ServletException("Не удалось инициализировать UserService", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Проверяем, залогинен ли пользователь
        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        // Если не залогинен - показываем страницу логина
        if (currentUser == null) {
            request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
            return;
        }

        // Обработка выхода
        String logout = request.getParameter("logout");
        if (logout != null) {
            session.invalidate();
            response.sendRedirect("explorer");
            return;
        }

        // Получаем путь из параметра (только внутри домашней папки)
        String pathParam = request.getParameter("path");
        Path userHome = userService.getUserHomeDirectory(currentUser.getLogin());
        Path currentPath;

        if (pathParam == null || pathParam.isEmpty()) {
            currentPath = userHome;
        } else {
            // Безопасная нормализация пути
            Path requestedPath = Paths.get(pathParam).normalize().toAbsolutePath();
            Path normalizedUserHome = userHome.normalize().toAbsolutePath();

            if (!requestedPath.startsWith(normalizedUserHome)) {
                currentPath = userHome; // Не даём выйти за пределы домашней папки
            } else {
                currentPath = requestedPath;
            }
        }

        File currentDir = currentPath.toFile();

        if (!currentDir.exists() || !currentDir.isDirectory()) {
            // Если папки нет - создаём
            Files.createDirectories(currentPath);
        }

        // Получаем список файлов и папок
        File[] files = currentDir.listFiles();
        List<FileItem> fileList = new ArrayList<>();

        if (files != null) {
            Arrays.sort(files, (f1, f2) -> {
                if (f1.isDirectory() && !f2.isDirectory()) return -1;
                if (!f1.isDirectory() && f2.isDirectory()) return 1;
                return f1.getName().compareToIgnoreCase(f2.getName());
            });

            for (File file : files) {
                FileItem item = new FileItem();
                item.setName(file.getName());
                item.setPath(file.getAbsolutePath());
                item.setDirectory(file.isDirectory());

                if (!file.isDirectory()) {
                    item.setSize(formatFileSize(file.length()));
                } else {
                    item.setSize("-");
                }

                item.setLastModified(formatDate(file.lastModified()));
                fileList.add(item);
            }
        }

        // Передаём данные в JSP
        request.setAttribute("currentUser", currentUser.getLogin());
        request.setAttribute("currentPath", currentPath.toString());
        request.setAttribute("parentPath", getParentPath(currentPath, userHome));
        request.setAttribute("files", fileList);
        request.setAttribute("currentTime", new SimpleDateFormat("dd.MM.yyyy HH:mm:ss").format(new Date()));

        request.getRequestDispatcher("/WEB-INF/explorer.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Проверка авторизации
        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        if (currentUser == null) {
            response.sendRedirect("explorer");
            return;
        }

        // Обработка скачивания файла
        String filePath = request.getParameter("download");

        if (filePath != null && !filePath.isEmpty()) {
            Path userHome = userService.getUserHomeDirectory(currentUser.getLogin());
            Path filePathObj = Paths.get(filePath).normalize().toAbsolutePath();
            Path normalizedUserHome = userHome.normalize().toAbsolutePath();

            // Проверка, что файл внутри домашней папки и существует
            if (Files.exists(filePathObj) && !Files.isDirectory(filePathObj) && filePathObj.startsWith(normalizedUserHome)) {
                File file = filePathObj.toFile();
                String mimeType = getContentType(file.getName());
                response.setContentType(mimeType != null ? mimeType : "application/octet-stream");

                // Исправленная кодировка имени файла
                String encodedFileName = URLEncoder.encode(file.getName(), "UTF-8")
                        .replaceAll("\\+", "%20");
                response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFileName);

                try (FileInputStream fis = new FileInputStream(file);
                     OutputStream os = response.getOutputStream()) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, bytesRead);
                    }
                }
            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
            }
        }
    }

    private String getParentPath(Path current, Path userHome) {
        Path parent = current.getParent();
        if (parent != null && parent.startsWith(userHome)) {
            return parent.toString();
        }
        return null;
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.1f MB", size / (1024.0 * 1024));
        return String.format("%.1f GB", size / (1024.0 * 1024 * 1024));
    }

    private String formatDate(long timestamp) {
        return new SimpleDateFormat("dd.MM.yyyy HH:mm:ss").format(new Date(timestamp));
    }

    private String getContentType(String fileName) {
        if (fileName.endsWith(".txt")) return "text/plain";
        if (fileName.endsWith(".pdf")) return "application/pdf";
        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) return "image/jpeg";
        if (fileName.endsWith(".png")) return "image/png";
        if (fileName.endsWith(".html") || fileName.endsWith(".htm")) return "text/html";
        if (fileName.endsWith(".css")) return "text/css";
        if (fileName.endsWith(".js")) return "application/javascript";
        return "application/octet-stream";
    }

    @Override
    public void destroy() {
        if (userService != null) {
            userService.shutdown();
        }
    }

    // Вспомогательный класс для JSP
    public static class FileItem {
        private String name;
        private String path;
        private boolean isDirectory;
        private String size;
        private String lastModified;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPath() { return path; }
        public void setPath(String path) { this.path = path; }
        public boolean isDirectory() { return isDirectory; }
        public void setDirectory(boolean directory) { isDirectory = directory; }
        public String getSize() { return size; }
        public void setSize(String size) { this.size = size; }
        public String getLastModified() { return lastModified; }
        public void setLastModified(String lastModified) { this.lastModified = lastModified; }
    }
}