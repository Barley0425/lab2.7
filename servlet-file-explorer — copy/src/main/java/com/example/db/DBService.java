package com.example.db;

import com.example.db.dao.UserDAO;
import com.example.model.User;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import java.util.logging.Logger;

public class DBService {
    private static final Logger LOGGER = Logger.getLogger(DBService.class.getName());
    private final SessionFactory sessionFactory;
    private final UserDAO userDAO;

    public DBService() throws DBException {
        try {
            // Загружаем конфигурацию из hibernate.cfg.xml
            LOGGER.info("Инициализация Hibernate SessionFactory...");
            sessionFactory = new Configuration().configure().buildSessionFactory();
            userDAO = new UserDAO(sessionFactory);
            initializeDatabase();
            LOGGER.info("Hibernate DBService успешно инициализирован");
        } catch (Throwable ex) {
            LOGGER.severe("Ошибка инициализации DBService: " + ex.getMessage());
            throw new DBException(new Exception("Ошибка инициализации Hibernate: " + ex.getMessage(), ex));
        }
    }

    /**
     * Инициализация базы данных
     */
    private void initializeDatabase() throws DBException {
        try {
            // Hibernate сам создаст/обновит таблицу благодаря hbm2ddl.auto=update
            userDAO.createTable();
            LOGGER.info("База данных инициализирована через Hibernate");
        } catch (RuntimeException e) {
            throw new DBException(e);
        }
    }

    /**
     * Получение пользователя по логину
     */
    public User getUserByLogin(String login) throws DBException {
        try {
            return userDAO.getByLogin(login);
        } catch (RuntimeException e) {
            throw new DBException(e);
        }
    }

    /**
     * Добавление нового пользователя
     */
    public boolean addUser(String login, String password, String email) throws DBException {
        try {
            userDAO.insertUser(login, password, email);
            LOGGER.info("Пользователь добавлен в БД: " + login);
            return true;
        } catch (RuntimeException e) {
            throw new DBException(e);
        }
    }

    /**
     * Аутентификация пользователя
     */
    public User authenticate(String login, String password) throws DBException {
        try {
            return userDAO.authenticate(login, password);
        } catch (RuntimeException e) {
            throw new DBException(e);
        }
    }

    /**
     * Закрытие соединения с БД
     */
    public void close() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            LOGGER.info("SessionFactory закрыта");
        }
    }
}