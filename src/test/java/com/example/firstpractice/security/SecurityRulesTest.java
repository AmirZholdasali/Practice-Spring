package com.example.firstpractice.security;

import com.example.firstpractice.controller.BookController;
import com.example.firstpractice.mapper.BookMapper;
import com.example.firstpractice.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@Import({BookMapper.class, SecurityConfig.class})
class SecurityRulesTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    BookService service;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void anonymousDelete_is401() throws Exception {
        mvc.perform(delete("/books/1"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    @Test
    void studentDelete_is403() throws Exception {
        mvc.perform(delete("/books/1")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }

    @Test
    void adminDelete_is204() throws Exception {
        mvc.perform(delete("/books/1")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}