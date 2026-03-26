package com.example.explorecalijpa.recommendation;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = RANDOM_PORT)
class RecommendationControllerTest {

  @Autowired
  private TestRestTemplate template;

  private TestRestTemplate userRestTemplate;
  private TestRestTemplate adminRestTemplate;

  @MockBean
  private RecommendationService service;

  @BeforeEach
  void setUp() {
    this.userRestTemplate = template.withBasicAuth("user", "password");
    this.adminRestTemplate = template.withBasicAuth("admin", "admin123");
  }

  @Test
  void top_validRequest_returns200AndExpectedJsonShape() {
    when(service.recommendTopN(5)).thenReturn(List.of(
        new TourRecommendation(42, "Sunset Kayak Adventure", 4.9, 152L)));

    ResponseEntity<String> response = userRestTemplate.getForEntity("/recommendations/top/5", String.class);

    assertThat(response.getStatusCode(), is(HttpStatus.OK));
    assertThat(response.getBody(), containsString("\"tourId\":42"));
    assertThat(response.getBody(), containsString("\"title\":\"Sunset Kayak Adventure\""));
    assertThat(response.getBody(), containsString("\"averageScore\":4.9"));
    assertThat(response.getBody(), containsString("\"reviewCount\":152"));
    verify(service).recommendTopN(5);
  }

  @Test
  void top_invalidLimit_returns400() {
    ResponseEntity<String> response = userRestTemplate.getForEntity("/recommendations/top/0", String.class);

    assertThat(response.getStatusCode(), is(HttpStatus.BAD_REQUEST));
    verifyNoInteractions(service);
  }

  @Test
  void customer_invalidCustomerId_returns400() {
    ResponseEntity<String> response = userRestTemplate.getForEntity("/recommendations/customer/0", String.class);

    assertThat(response.getStatusCode(), is(HttpStatus.BAD_REQUEST));
    verifyNoInteractions(service);
  }

  @Test
  void customer_defaultLimit_isFive() {
    when(service.recommendForCustomer(123, 5)).thenReturn(List.of(
        new TourRecommendation(18, "Coastal Bike Ride", 4.7, 44L)));

    ResponseEntity<String> response = userRestTemplate.getForEntity("/recommendations/customer/123", String.class);

    assertThat(response.getStatusCode(), is(HttpStatus.OK));
    assertThat(response.getBody(), containsString("\"tourId\":18"));
    verify(service).recommendForCustomer(123, 5);
  }

  @Test
  void clearCache_returns204() {
    ResponseEntity<Void> response = adminRestTemplate.exchange(
        "/recommendations/cache",
        HttpMethod.DELETE,
        HttpEntity.EMPTY,
        Void.class);

    assertThat(response.getStatusCode(), is(HttpStatus.NO_CONTENT));
    verify(service).evictAll();
  }
}
