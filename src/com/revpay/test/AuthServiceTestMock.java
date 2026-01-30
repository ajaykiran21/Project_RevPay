package com.revpay.test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.revpay.dao.UserDAO;
import com.revpay.model.User;

public class AuthServiceTestMock {

    @Mock
    private UserDAO userDAO;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testLoginSuccess() {

        // Arrange
        User mockUser = new User(
            1,
            "Ajay",
            "ajay@gmail.com",
            "9999999999",
            "00000000",
            "PERSONAL",
            "red"
        );

        when(userDAO.login("ajay@gmail.com", "00000000"))
            .thenReturn(mockUser);

        // Act
        User result = userDAO.login("ajay@gmail.com", "00000000");

        // Assert
        assertNotNull(result);
        assertEquals("Ajay", result.getFullName());
    }

    @Test
    public void testLoginFailure() {

        // Arrange
        when(userDAO.login("ajay@gmail.com", "wrongpass"))
            .thenReturn(null);

        // Act
        User result = userDAO.login("ajay@gmail.com", "wrongpass");

        // Assert
        assertNull(result);
    }
}
