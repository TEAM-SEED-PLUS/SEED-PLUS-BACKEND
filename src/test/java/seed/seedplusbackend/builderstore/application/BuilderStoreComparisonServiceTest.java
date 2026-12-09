package seed.seedplusbackend.builderstore.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import seed.seedplusbackend.builderstore.application.result.BuilderStoreComparisonOutcome;
import seed.seedplusbackend.builderstore.application.result.BuilderStoreComparisonResult;
import seed.seedplusbackend.builderstore.application.result.BuilderStoreComparisonWinner;
import seed.seedplusbackend.builderstore.domain.entity.BuilderStore;
import seed.seedplusbackend.builderstore.domain.entity.BuilderStoreVisibilityStatus;
import seed.seedplusbackend.builderstore.domain.repository.BuilderStoreBookmarkRepository;
import seed.seedplusbackend.builderstore.domain.repository.BuilderStoreRepository;
import seed.seedplusbackend.global.error.ApplicationException;
import seed.seedplusbackend.global.error.ErrorCode;
import seed.seedplusbackend.payment.application.EntitlementQueryService;
import seed.seedplusbackend.payment.application.UserEntitlements;
import seed.seedplusbackend.payment.application.UserPlan;
import seed.seedplusbackend.support.fixture.BuilderStoreFixture;
import seed.seedplusbackend.support.fixture.CommercialAreaFixture;
import seed.seedplusbackend.support.fixture.IndustryFixture;
import seed.seedplusbackend.support.fixture.RegionFixture;
import seed.seedplusbackend.support.fixture.UserFixture;
import seed.seedplusbackend.user.domain.entity.User;
import seed.seedplusbackend.user.domain.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("PRO 상가 1대1 비교")
class BuilderStoreComparisonServiceTest {

  @Mock private BuilderStoreRepository builderStoreRepository;
  @Mock private BuilderStoreBookmarkRepository builderStoreBookmarkRepository;
  @Mock private UserRepository userRepository;
  @Mock private EntitlementQueryService entitlementQueryService;

  @InjectMocks private BuilderStoreComparisonService builderStoreComparisonService;

  @Test
  @DisplayName("PRO 사용자는 내가 만든 상가와 북마크 상가를 비교할 수 있다")
  void compare_returnsMetricOutcomesForOwnedAndBookmarkedStores() {
    BuilderStore leftStore = builderStore(1L, user(1L), "내 상가", 600L, 24, "10.00");
    BuilderStore rightStore = builderStore(2L, user(2L), "북마크 상가", 500L, 30, "8.00");
    givenProUser();
    givenComparableStores(leftStore, rightStore);
    given(builderStoreBookmarkRepository.existsByBuilderStore_IdAndUser_Id(2L, 1L))
        .willReturn(true);

    BuilderStoreComparisonResult result = builderStoreComparisonService.compare(1L, 1L, 2L);

    assertThat(result.expectedMonthlySales().leftOutcome())
        .isEqualTo(BuilderStoreComparisonOutcome.BETTER);
    assertThat(result.investmentPaybackMonths().leftOutcome())
        .isEqualTo(BuilderStoreComparisonOutcome.BETTER);
    assertThat(result.expectedProfitRate().leftOutcome())
        .isEqualTo(BuilderStoreComparisonOutcome.BETTER);
    assertThat(result.winner()).isEqualTo(BuilderStoreComparisonWinner.LEFT);
  }

  @Test
  @DisplayName("지표 우위가 동점이면 순이익률과 투자회수 기간 순으로 종합 결과를 결정한다")
  void compare_resolvesTieByProfitRateThenPaybackMonths() {
    BuilderStore leftStore = builderStore(1L, user(1L), "왼쪽 상가", 600L, 24, "8.00");
    BuilderStore rightStore = builderStore(2L, user(1L), "오른쪽 상가", 700L, 30, "8.00");
    givenProUser();
    givenComparableStores(leftStore, rightStore);

    BuilderStoreComparisonResult result = builderStoreComparisonService.compare(1L, 1L, 2L);

    assertThat(result.winner()).isEqualTo(BuilderStoreComparisonWinner.LEFT);
  }

  @Test
  @DisplayName("FREE 사용자는 상가 비교를 할 수 없다")
  void compare_throwsExceptionWhenUserIsFree() {
    given(userRepository.existsById(1L)).willReturn(true);
    given(entitlementQueryService.getEntitlements(eq(1L), isNull(), any()))
        .willReturn(new UserEntitlements(UserPlan.FREE, false, false));

    assertThatThrownBy(() -> builderStoreComparisonService.compare(1L, 1L, 2L))
        .isInstanceOf(ApplicationException.class)
        .extracting("errorCode")
        .isEqualTo(ErrorCode.PRO_PLAN_REQUIRED);

    verify(builderStoreRepository, never())
        .findByIdAndVisibilityStatusNot(any(), any(BuilderStoreVisibilityStatus.class));
  }

  @Test
  @DisplayName("같은 상가를 두 번 선택하면 비교할 수 없다")
  void compare_throwsExceptionWhenSameStoreIsSelected() {
    givenProUser();

    assertThatThrownBy(() -> builderStoreComparisonService.compare(1L, 1L, 1L))
        .isInstanceOf(ApplicationException.class)
        .extracting("errorCode")
        .isEqualTo(ErrorCode.INVALID_BUILDER_STORE_COMPARISON);
  }

  @Test
  @DisplayName("내 상가나 북마크 상가가 아니면 비교할 수 없다")
  void compare_throwsExceptionWhenStoreIsNotComparable() {
    BuilderStore store = builderStore(2L, user(2L), "다른 사용자 상가", 500L, 30, "8.00");
    givenProUser();
    given(
            builderStoreRepository.findByIdAndVisibilityStatusNot(
                2L, BuilderStoreVisibilityStatus.DELETED))
        .willReturn(Optional.of(store));
    given(builderStoreBookmarkRepository.existsByBuilderStore_IdAndUser_Id(2L, 1L))
        .willReturn(false);

    assertThatThrownBy(() -> builderStoreComparisonService.compare(1L, 2L, 3L))
        .isInstanceOf(ApplicationException.class)
        .extracting("errorCode")
        .isEqualTo(ErrorCode.INVALID_BUILDER_STORE_COMPARISON);
  }

  private void givenProUser() {
    given(userRepository.existsById(1L)).willReturn(true);
    given(entitlementQueryService.getEntitlements(eq(1L), isNull(), any()))
        .willReturn(new UserEntitlements(UserPlan.PRO, true, false));
  }

  private void givenComparableStores(BuilderStore leftStore, BuilderStore rightStore) {
    given(
            builderStoreRepository.findByIdAndVisibilityStatusNot(
                1L, BuilderStoreVisibilityStatus.DELETED))
        .willReturn(Optional.of(leftStore));
    given(
            builderStoreRepository.findByIdAndVisibilityStatusNot(
                2L, BuilderStoreVisibilityStatus.DELETED))
        .willReturn(Optional.of(rightStore));
  }

  private BuilderStore builderStore(
      Long id,
      User owner,
      String name,
      long expectedMonthlySales,
      int investmentPaybackMonths,
      String expectedProfitRate) {
    BuilderStore builderStore =
        BuilderStoreFixture.publicBuilderStore(
            owner,
            RegionFixture.seoulGangnamYeoksamLegalDong(),
            CommercialAreaFixture.developedActive("상권"),
            IndustryFixture.largeRoot("IND", "음식점업"));
    ReflectionTestUtils.setField(builderStore, "id", id);
    ReflectionTestUtils.setField(builderStore, "name", name);
    ReflectionTestUtils.setField(builderStore, "expectedMonthlySales", expectedMonthlySales);
    ReflectionTestUtils.setField(builderStore, "investmentPaybackMonths", investmentPaybackMonths);
    ReflectionTestUtils.setField(
        builderStore, "expectedProfitRate", new BigDecimal(expectedProfitRate));
    return builderStore;
  }

  private User user(Long id) {
    User user = UserFixture.generalActiveUser("01012345678");
    ReflectionTestUtils.setField(user, "id", id);
    return user;
  }
}
