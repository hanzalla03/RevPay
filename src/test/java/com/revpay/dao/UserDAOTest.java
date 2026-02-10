package com.revpay.dao;

import com.revpay.model.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserDAOTest {

    UserDAO userDAO = new UserDAO();

    @Test
    void testUserRegisterAndLogin() {

        User user = new User();
        user.setFullName("JUnit User");
        user.setEmail("junit@test.com");
        user.setPhone("9999999999");
        user.setPassword("test123");
        user.setPin("1234");

        boolean registered = userDAO.register(user);

        assertTrue(registered);

        User loggedIn =
                userDAO.login("junit@test.com", "test123");

        assertNotNull(loggedIn);
        assertEquals("JUnit User", loggedIn.getFullName());
    }
}
