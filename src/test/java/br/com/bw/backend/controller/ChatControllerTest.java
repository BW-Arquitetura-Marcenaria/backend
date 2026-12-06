package br.com.bw.backend.controller;

import br.com.bw.backend.service.ChatService;
import br.com.bw.backend.service.ChatRateLimitService;
import br.com.bw.backend.repository.MensagemChatRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(ChatController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ChatControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private ChatService chatService;
    @MockBean private ChatRateLimitService chatRateLimitService;
    @MockBean private MensagemChatRepository mensagemChatRepository;

    @Test void contextLoads() { assertNotNull(mockMvc); }

    @Test
    void getMessages_returnsOk() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/v1/chat/mensagens"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk());
    }
}
