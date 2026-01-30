package com.revpay.test;

import static org.junit.Assert.*;

import org.junit.Test;
import com.revpay.dao.UserDAO;
import com.revpay.model.User;

public class AuthServiceTest {

    @Test
    public void testLoginSuccess() {

        UserDAO userDAO = new UserDAO();

        // 👇 must exist in DB
        String email = "ajay@gmail.com";
        String password = "00000000";

        User user = userDAO.login(email, password);

        assertNotNull("Login should succeed", user);
        assertEquals(email, user.getEmail());
    }
    @Test
    public void testLoginFailure() {

        UserDAO userDAO = new UserDAO();

        String email = "shakeel@gmail.com";
        String wrongPassword = "wrong123";

        User user = userDAO.login(email, wrongPassword);

        assertNull("Login should fail for wrong password", user);
    }
    
    @Test
    public void testUserRegistration() {

        UserDAO userDAO = new UserDAO();

        long time = System.currentTimeMillis();

        User user = new User(
            0,
            "JUnitUser",
            "junit" + time + "@gmail.com",
            "9" + time % 1000000000,
            "password123",
            "PERSONAL",
            "blue"
        );

        int userId = userDAO.registerUser(user);

        assertTrue("User ID should be generated", userId > 0);
    }



}
