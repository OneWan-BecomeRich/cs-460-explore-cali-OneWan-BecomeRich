package com.example.explorecalijpa.recommendation;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import com.example.explorecalijpa.repo.TourRatingRepository;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

  @Mock
  private TourRatingRepository repo;

  @InjectMocks
  private RecommendationService service;

  @Test
  void recommendTopN_mapsProjectionAndPreservesOrder() {
    when(repo.findTopTours(PageRequest.of(0, 2))).thenReturn(List.of(
        summary(2, "In the Steps of John Muir", 5.0, 10L),
        summary(1, "Big Sur Retreat", 4.9, 9L)));

    List<TourRecommendation> result = service.recommendTopN(2);

    assertThat(result.size(), is(2));
    assertThat(result.get(0), is(new TourRecommendation(2, "In the Steps of John Muir", 5.0, 10L)));
    assertThat(result.get(1), is(new TourRecommendation(1, "Big Sur Retreat", 4.9, 9L)));
    verify(repo).findTopTours(PageRequest.of(0, 2));
  }

  @Test
  void recommendTopN_emptyResult() {
    when(repo.findTopTours(PageRequest.of(0, 5))).thenReturn(List.of());

    List<TourRecommendation> result = service.recommendTopN(5);

    assertThat(result, is(empty()));
    verify(repo).findTopTours(PageRequest.of(0, 5));
  }

  @Test
  void recommendForCustomer_mapsProjectionAndUsesLimit() {
    when(repo.findRecommendedForCustomer(123, PageRequest.of(0, 3))).thenReturn(List.of(
        summary(7, "Redwood Hike", 4.8, 87L),
        summary(18, "Coastal Bike Ride", 4.7, 44L)));

    List<TourRecommendation> result = service.recommendForCustomer(123, 3);

    assertThat(result.size(), is(2));
    assertThat(result.stream().map(TourRecommendation::tourId).toList(), contains(7, 18));
    verify(repo).findRecommendedForCustomer(123, PageRequest.of(0, 3));
  }

  @Test
  void recommendForCustomer_emptyResult() {
    when(repo.findRecommendedForCustomer(999, PageRequest.of(0, 5))).thenReturn(List.of());

    List<TourRecommendation> result = service.recommendForCustomer(999, 5);

    assertThat(result, is(empty()));
    verify(repo).findRecommendedForCustomer(999, PageRequest.of(0, 5));
  }

  private TourSummary summary(Integer tourId, String title, Double avgScore, Long reviewCount) {
    return new TourSummary() {
      @Override
      public Integer getTourId() {
        return tourId;
      }

      @Override
      public String getTitle() {
        return title;
      }

      @Override
      public Double getAvgScore() {
        return avgScore;
      }

      @Override
      public Long getReviewCount() {
        return reviewCount;
      }
    };
  }
}
