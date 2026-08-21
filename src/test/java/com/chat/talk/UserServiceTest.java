package com.chat.talk;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.chat.talk.service.UserService;

class UserServiceTest {

    private final UserService userService = new UserService();

    @Test
    void testGetGreeting() {
        String input = "Sokny";
        String result = userService.getGreeting(input);
        assertEquals("Hello, " + input +"!", result);
    }
}