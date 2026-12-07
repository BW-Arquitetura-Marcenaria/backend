package br.com.bw.backend.controller;

import br.com.bw.backend.service.ChatService;
import br.com.bw.backend.service.ChatRateLimitService;
import br.com.bw.backend.repository.MensagemChatRepository;
import br.com.bw.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(ChatController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ChatControllerTest {
    @MockitoBean private JwtService jwtService;

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ChatService chatService;
    @MockitoBean private ChatRateLimitService chatRateLimitService;
    @MockitoBean private MensagemChatRepository mensagemChatRepository;

    @Test void contextLoads() { assertNotNull(mockMvc); }

    @Test
    void getMessages_returnsOk() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/v1/chat/mensagens"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk());
    }
}
