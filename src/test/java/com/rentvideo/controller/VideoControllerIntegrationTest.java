package com.rentvideo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentvideo.dto.request.RegisterRequest;
import com.rentvideo.dto.request.VideoRequest;
import com.rentvideo.dto.response.AuthResponse;
import com.rentvideo.entity.Genre;
import com.rentvideo.entity.Role;
import com.rentvideo.repository.RentalRepository;
import com.rentvideo.repository.UserRepository;
import com.rentvideo.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VideoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private RentalRepository rentalRepository;

    private String customerToken;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        rentalRepository.deleteAll();
        videoRepository.deleteAll();
        userRepository.deleteAll();

        customerToken = registerAndGetToken("customer@test.com", "pass123", Role.CUSTOMER);
        adminToken = registerAndGetToken("admin@test.com", "pass123", Role.ADMIN);
    }

    private String registerAndGetToken(String email, String password, Role role) throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setEmail(email);
        request.setPassword(password);
        request.setFirstName("Test");
        request.setLastName("User");
        request.setRole(role);

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn();

        AuthResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                AuthResponse.class);
        return response.getToken();
    }

    private Long createVideo() throws Exception {
        VideoRequest request = new VideoRequest();
        request.setTitle("Test Movie");
        request.setDirector("Test Director");
        request.setGenre(Genre.ACTION);
        request.setAvailable(true);

        MvcResult result = mockMvc.perform(post("/api/videos")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void getAllVideos_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/videos")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk());
    }

    @Test
    void getAllVideos_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/videos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createVideo_ShouldReturn201_WhenAdmin() throws Exception {
        VideoRequest request = new VideoRequest();
        request.setTitle("New Movie");
        request.setDirector("Some Director");
        request.setGenre(Genre.DRAMA);
        request.setAvailable(true);

        mockMvc.perform(post("/api/videos")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Movie"))
                .andExpect(jsonPath("$.genre").value("DRAMA"));
    }

    @Test
    void createVideo_ShouldReturn403_WhenCustomer() throws Exception {
        VideoRequest request = new VideoRequest();
        request.setTitle("New Movie");
        request.setDirector("Some Director");
        request.setGenre(Genre.DRAMA);

        mockMvc.perform(post("/api/videos")
                .header("Authorization", "Bearer " + customerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void rentVideo_ShouldReturn201_WhenVideoAvailable() throws Exception {
        Long videoId = createVideo();

        mockMvc.perform(post("/api/videos/" + videoId + "/rent")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.videoTitle").value("Test Movie"));
    }

    @Test
    void rentVideo_ShouldReturn400_WhenExceedingRentalLimit() throws Exception {
        // Create 3 videos
        Long videoId1 = createVideo();

        VideoRequest req2 = new VideoRequest();
        req2.setTitle("Movie 2");
        req2.setDirector("Dir 2");
        req2.setGenre(Genre.COMEDY);
        req2.setAvailable(true);
        MvcResult r2 = mockMvc.perform(post("/api/videos").header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(req2)))
                .andReturn();
        Long videoId2 = objectMapper.readTree(r2.getResponse().getContentAsString()).get("id").asLong();

        VideoRequest req3 = new VideoRequest();
        req3.setTitle("Movie 3");
        req3.setDirector("Dir 3");
        req3.setGenre(Genre.HORROR);
        req3.setAvailable(true);
        MvcResult r3 = mockMvc.perform(post("/api/videos").header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(req3)))
                .andReturn();
        Long videoId3 = objectMapper.readTree(r3.getResponse().getContentAsString()).get("id").asLong();

        // Rent first two - should succeed
        mockMvc.perform(post("/api/videos/" + videoId1 + "/rent")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/videos/" + videoId2 + "/rent")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isCreated());

        // Rent third - should fail
        mockMvc.perform(post("/api/videos/" + videoId3 + "/rent")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("2")));
    }

    @Test
    void returnVideo_ShouldReturn200_WhenActiveRentalExists() throws Exception {
        Long videoId = createVideo();

        // Rent first
        mockMvc.perform(post("/api/videos/" + videoId + "/rent")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isCreated());

        // Then return
        mockMvc.perform(post("/api/videos/" + videoId + "/return")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.returnedAt").isNotEmpty());
    }

    @Test
    void deleteVideo_ShouldReturn204_WhenAdmin() throws Exception {
        Long videoId = createVideo();

        mockMvc.perform(delete("/api/videos/" + videoId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteVideo_ShouldReturn403_WhenCustomer() throws Exception {
        Long videoId = createVideo();

        mockMvc.perform(delete("/api/videos/" + videoId)
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
    }
}
