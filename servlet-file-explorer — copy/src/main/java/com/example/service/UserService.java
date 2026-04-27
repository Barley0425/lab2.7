package com.example.service;

import com.example.db.DBException;
import com.example.db.DBService;
import com.example.model.User;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Logger;

public class UserService {
    private static final Logger LOGGER = Logger.getLogger(UserService.class.getName());
    private final DBService dbService;

    public UserService() throws DBException {
        this.dbService = new DBService();
        LOGGER.info("UserService инициализирован с Hibernate");
    }

    public boolean register(String login, String password, String email) {
        try {
            // Проверяем, существует ли пользователь
            User existing = dbService.getUserByLogin(login);
            if (existing != null) {
                LOGGER.warning("Попытка регистрации существующего логина: " + login);
                return false;
            }

            // Сохраняем в БД
            boolean success = dbService.addUser(login, password, email);
            if (success) {
                createUserHomeDirectory(login);
                LOGGER.info("Зарегистрирован новый пользователь: " + login);
            }
            return success;
        } catch (DBException e) {
            LOGGER.severe("Ошибка регистрации: " + e.getMessage());
            return false;
        }
    }

    public User authenticate(String login, String password) {
        try {
            User user = dbService.authenticate(login, password);
            if (user != null) {
                LOGGER.info("Успешный вход: " + login);
            } else {
                LOGGER.warning("Неудачная попытка входа: " + login);
            }
            return user;
        } catch (DBException e) {
            LOGGER.severe("Ошибка аутентификации: " + e.getMessage());
            return null;
        }
    }

    private void createUserHomeDirectory(String login) {
        Path userHome = getUserHomeDirectory(login);
        try {
            if (!Files.exists(userHome)) {
                Files.createDirectories(userHome);
                LOGGER.info("Создана домашняя папка: " + userHome);
            }
        } catch (IOException e) {
            LOGGER.severe("Ошибка создания домашней папки: " + e.getMessage());
        }
    }

    public Path getUserHomeDirectory(String login) {
        return Paths.get("C:\\filemanager", login);
    }

    public void shutdown() {
        if (dbService != null) {
            dbService.close();
            LOGGER.info("DBService закрыт");
        }
    }
}