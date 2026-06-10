package com.gdg.sdg.domain.crop.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gdg.sdg.domain.crop.dto.CropResponse;
import com.gdg.sdg.domain.crop.service.CropService;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.global.jwt.JwtProvider;
import com.gdg.sdg.global.security.CustomUserDetailsService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CropController.class)
@WithMockUser
class CropControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockitoBean private CropService cropService;
  @MockitoBean private JwtProvider jwtProvider;
  @MockitoBean private CustomUserDetailsService userDetailsService;
  @MockitoBean private UserRepository userRepository;

  @Test
  void getAllCrops_returns200WithList() throws Exception {
    given(cropService.getAllCrops())
        .willReturn(List.of(new CropResponse(1, "고추"), new CropResponse(2, "토마토")));

    mockMvc
        .perform(get("/crops"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].name").value("고추"))
        .andExpect(jsonPath("$[1].id").value(2));
  }

  @Test
  void getAllCrops_returnsEmptyList() throws Exception {
    given(cropService.getAllCrops()).willReturn(List.of());

    mockMvc.perform(get("/crops")).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
  }
}
