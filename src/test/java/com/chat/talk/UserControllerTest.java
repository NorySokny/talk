// package com.chat.talk;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.test.web.servlet.MockMvc;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @SpringBootTest
// @AutoConfigureMockMvc
// class UserControllerTest {

//     @Autowired
//     private MockMvc mockMvc;

//     @Test
//     void testGreetEndpoint() throws Exception {
//         mockMvc.perform(get("/api/users/Sokny"))
//                .andExpect(status().isOk())
//                .andExpect(content().string("Hello, Sokny"));
//     }
// }

// /**
//  * 
//  * 🧠 5. Tips for Effective Testing

// Use @DataJpaTest for testing repositories (loads JPA only).

// Use @WebMvcTest for testing controllers only.

// Use @MockBean to mock dependencies inside integration tests.

// Use Mockito for mocking dependencies in unit tests.
//  */