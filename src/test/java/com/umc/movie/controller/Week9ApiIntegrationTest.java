package com.umc.movie.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.umc.movie.entity.Member;
import com.umc.movie.repository.MemberRepository;
import com.umc.movie.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class Week9ApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired MemberRepository members;
    @Autowired JwtUtil jwt;
    @Autowired ObjectMapper json;
    String token;

    @BeforeEach void createMember() {
        members.deleteAll();
        Member member = members.saveAndFlush(Member.builder().email("week9@test.com").password("hashed").nickname("week9").build());
        token = "Bearer " + jwt.createAccessToken(member.getMemberId(), member.getEmail());
    }

    @Test void withoutTokenRatingCreateReturns401() throws Exception {
        mvc.perform(post("/ratings").contentType(MediaType.APPLICATION_JSON).content("{\"movieId\":550,\"score\":5}"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("AUTH401_2"));
    }

    @Test void withTokenRatingCreateReturns201() throws Exception {
        mvc.perform(post("/ratings").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"movieId\":550,\"score\":5,\"comment\":\"좋았다\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.code").value("COMMON201"))
                .andExpect(jsonPath("$.result.movieId").value(550));
    }
}
