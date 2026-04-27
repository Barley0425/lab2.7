package com.example.db.dao;

import com.example.db.entity.UserEntity;
import com.example.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.util.logging.Logger;

public class UserDAO {
    private static final Logger LOGGER = Logger.getLogger(UserDAO.class.getName());
    private final SessionFactory sessionFactory;

    public UserDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Создание таблицы (Hibernate сделает это автоматически через hbm2ddl)
     */
    public void createTable() {
        LOGGER.info("Таблица users будет создана/обновлена автоматически Hibernate");
        // Метод оставлен для совместимости, ничего не делает
    }

    /**
     * Вставка нового пользователя
     */
    public void insertUser(String login, String password, String email) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            UserEntity user = new UserEntity(login, password, email);
            session.persist(user);
            transaction.commit();
            LOGGER.info("Пользователь вставлен: " + login);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            LOGGER.severe("Ошибка вставки пользователя: " + e.getMessage());
            throw new RuntimeException("Ошибка при вставке пользователя в БД", e);
        }
    }

    /**
     * Получение пользователя по логину
     */
    public User getByLogin(String login) {
        try (Session session = sessionFactory.openSession()) {
            String hql = "FROM UserEntity WHERE login = :login";
            Query<UserEntity> query = session.createQuery(hql, UserEntity.class);
            query.setParameter("login", login);
            UserEntity entity = query.uniqueResult();
            return entity != null ? convertToModel(entity) : null;
        } catch (Exception e) {
            LOGGER.severe("Ошибка получения пользователя: " + e.getMessage());
            throw new RuntimeException("Ошибка при получении пользователя из БД", e);
        }
    }

    /**
     * Аутентификация пользователя
     */
    public User authenticate(String login, String password) {
        try (Session session = sessionFactory.openSession()) {
            String hql = "FROM UserEntity WHERE login = :login AND password = :password";
            Query<UserEntity> query = session.createQuery(hql, UserEntity.class);
            query.setParameter("login", login);
            query.setParameter("password", password);
            UserEntity entity = query.uniqueResult();
            return entity != null ? convertToModel(entity) : null;
        } catch (Exception e) {
            LOGGER.severe("Ошибка аутентификации: " + e.getMessage());
            throw new RuntimeException("Ошибка при аутентификации", e);
        }
    }

    /**
     * Конвертация Entity в Model
     */
    private User convertToModel(UserEntity entity) {
        return new User(entity.getLogin(), entity.getPassword(), entity.getEmail());
    }
}