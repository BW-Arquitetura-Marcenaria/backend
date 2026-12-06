package br.com.bw.backend.controller;

import br.com.bw.backend.service.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(AdminChatController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AdminChatControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private ChatService chatService;

    @Test void contextLoads() { assertNotNull(mockMvc); }

    @Test
    void listConversations_returnsOk() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/v1/admin/chat/conversas"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk());
    }
}
