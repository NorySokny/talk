// package com.chat.talk;

// import java.util.HashMap;
// import java.util.Map;

// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.http.MediaType;
// import org.springframework.test.web.servlet.MockMvc;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// import com.fasterxml.jackson.databind.ObjectMapper;

// @SpringBootTest
// @AutoConfigureMockMvc
// public class AuthControllerTest {
//     @Autowired
//     private MockMvc mockMvc;

//     @Test
//     void testCreateUser() throws Exception {
//         Map<String, String> userMap = new HashMap<>();
//         userMap.put("username", "clientService");
//         userMap.put("email", "client.service@gmail.com");
//         userMap.put("password", "123");
//         userMap.put("phone", "098206144");
//         userMap.put("firstName", "Sokny");
//         userMap.put("lastName", "Nory");

//         ObjectMapper mapper = new ObjectMapper();
//         String json = mapper.writeValueAsString(userMap);

//         mockMvc.perform(post("/api/auth/signup")
//                 .contentType(MediaType.APPLICATION_JSON)
//                 .content(json))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.success").value(true))
//                .andExpect(jsonPath("$.message").value("Success"))
//                .andExpect(jsonPath("$.data").value("User registered successfully"));
//     }
// }
