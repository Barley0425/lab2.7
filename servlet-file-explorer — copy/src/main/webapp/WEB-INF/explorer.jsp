<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Файловый менеджер</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 20px;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
        }
        th, td {
            padding: 8px;
            text-align: left;
            border-bottom: 1px solid #ddd;
        }
        th {
            background: #f5f5f5;
        }
        a {
            color: #0066cc;
            text-decoration: none;
        }
        a:hover {
            text-decoration: underline;
        }
        .path {
            background: #f5f5f5;
            padding: 10px;
            font-family: monospace;
        }
        .up {
            margin: 10px 0;
            display: inline-block;
        }
        .timestamp {
            color: #666;
            font-size: 12px;
        }
        button {
            background: none;
            border: none;
            color: #0066cc;
            cursor: pointer;
            font-size: inherit;
        }
        button:hover {
            text-decoration: underline;
        }
        .logout-btn {
            text-align: right;
            margin-bottom: 10px;
            padding: 10px;
            background: #f8f9fa;
            border-radius: 5px;
        }
        .logout-btn a {
            color: #e74c3c;
            margin-left: 15px;
        }
        h1 {
            margin-top: 0;
        }
    </style>
</head>
<body>
    <div class="logout-btn">
        <span>👤 ${currentUser}</span>
        <a href="?logout=true">🚪 Выйти</a>
    </div>

    <h1>Файловый менеджер</h1>
    <div class="timestamp">${currentTime}</div>

    <div class="path">📍 ${currentPath}</div>

    <c:if test="${not empty parentPath}">
        <div><a href="?path=${parentPath}" class="up">⬆ Вверх</a></div>
    </c:if>

    <table>
        <thead>
            <tr><th>Имя</th><th>Размер</th><th>Дата</th></tr>
        </thead>
        <tbody>
            <c:forEach var="item" items="${files}">
                <tr>
                    <td>
                        <c:choose>
                            <c:when test="${item.directory}">
                                <a href="?path=${item.path}">📁 ${item.name}</a>
                            </c:when>
                            <c:otherwise>
                                <form method="post" style="display:inline">
                                    <input type="hidden" name="download" value="${item.path}">
                                    <button type="submit">📄 ${item.name}</button>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td>${item.size}</td>
                    <td>${item.lastModified}</td>
                </tr>
            </c:forEach>
            <c:if test="${empty files}">
                <tr><td colspan="3">Папка пуста</td></tr>
            </c:if>
        </tbody>
    </table>
</body>
</html>