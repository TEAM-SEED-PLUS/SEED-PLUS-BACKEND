package seed.seedplusbackend.builderstore.application;

import java.time.OffsetDateTime;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import seed.seedplusbackend.builderstore.application.result.BuilderStoreComparisonMetricResult;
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
import seed.seedplusbackend.user.domain.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class BuilderStoreComparisonService {

  private final BuilderStoreRepository builderStoreRepository;
  private final BuilderStoreBookmarkRepository builderStoreBookmarkRepository;
  private final UserRepository userRepository;
  private final EntitlementQueryService entitlementQueryService;

  @Transactional(readOnly = true)
  public BuilderStoreComparisonResult compare(
      Long userId, Long leftBuilderStoreId, Long rightBuilderStoreId) {
    validateUserAndProPlan(userId);
    if (Objects.equals(leftBuilderStoreId, rightBuilderStoreId)) {
      throw new ApplicationException(ErrorCode.INVALID_BUILDER_STORE_COMPARISON);
    }

    BuilderStore leftStore = getComparableBuilderStore(userId, leftBuilderStoreId);
    BuilderStore rightStore = getComparableBuilderStore(userId, rightBuilderStoreId);

    BuilderStoreComparisonMetricResult expectedMonthlySales =
        compare(leftStore.getExpectedMonthlySales(), rightStore.getExpectedMonthlySales(), true);
    BuilderStoreComparisonMetricResult investmentPaybackMonths =
        compare(
            leftStore.getInvestmentPaybackMonths(), rightStore.getInvestmentPaybackMonths(), false);
    BuilderStoreComparisonMetricResult expectedProfitRate =
        compare(leftStore.getExpectedProfitRate(), rightStore.getExpectedProfitRate(), true);

    return new BuilderStoreComparisonResult(
        leftStore,
        rightStore,
        expectedMonthlySales,
        investmentPaybackMonths,
        expectedProfitRate,
        resolveWinner(expectedMonthlySales, investmentPaybackMonths, expectedProfitRate));
  }

  private void validateUserAndProPlan(Long userId) {
    if (!userRepository.existsById(userId)) {
      throw new ApplicationException(ErrorCode.NOT_FOUND_USER);
    }
    if (!entitlementQueryService.getEntitlements(userId, null, OffsetDateTime.now()).pro()) {
      throw new ApplicationException(ErrorCode.PRO_PLAN_REQUIRED);
    }
  }

  private BuilderStore getComparableBuilderStore(Long userId, Long builderStoreId) {
    BuilderStore builderStore =
        builderStoreRepository
            .findByIdAndVisibilityStatusNot(builderStoreId, BuilderStoreVisibilityStatus.DELETED)
            .orElseThrow(
                () -> new ApplicationException(ErrorCode.INVALID_BUILDER_STORE_COMPARISON));

    if (builderStore.isOwnedBy(userId)
        || builderStoreBookmarkRepository.existsByBuilderStore_IdAndUser_Id(
            builderStoreId, userId)) {
      return builderStore;
    }
    throw new ApplicationException(ErrorCode.INVALID_BUILDER_STORE_COMPARISON);
  }

  private <T extends Comparable<T>> BuilderStoreComparisonMetricResult compare(
      T leftValue, T rightValue, boolean higherIsBetter) {
    if (leftValue == null || rightValue == null) {
      return new BuilderStoreComparisonMetricResult(BuilderStoreComparisonOutcome.NEUTRAL);
    }

    int comparison = leftValue.compareTo(rightValue);
    if (comparison == 0) {
      return new BuilderStoreComparisonMetricResult(BuilderStoreComparisonOutcome.NEUTRAL);
    }

    boolean leftIsBetter = higherIsBetter ? comparison > 0 : comparison < 0;
    return new BuilderStoreComparisonMetricResult(
        leftIsBetter ? BuilderStoreComparisonOutcome.BETTER : BuilderStoreComparisonOutcome.WORSE);
  }

  private BuilderStoreComparisonWinner resolveWinner(
      BuilderStoreComparisonMetricResult expectedMonthlySales,
      BuilderStoreComparisonMetricResult investmentPaybackMonths,
      BuilderStoreComparisonMetricResult expectedProfitRate) {
    int leftWinCount =
        countWins(expectedMonthlySales, investmentPaybackMonths, expectedProfitRate, true);
    int rightWinCount =
        countWins(expectedMonthlySales, investmentPaybackMonths, expectedProfitRate, false);
    if (leftWinCount != rightWinCount) {
      return leftWinCount > rightWinCount
          ? BuilderStoreComparisonWinner.LEFT
          : BuilderStoreComparisonWinner.RIGHT;
    }

    BuilderStoreComparisonOutcome profitRateOutcome = expectedProfitRate.leftOutcome();
    if (profitRateOutcome != BuilderStoreComparisonOutcome.NEUTRAL) {
      return profitRateOutcome == BuilderStoreComparisonOutcome.BETTER
          ? BuilderStoreComparisonWinner.LEFT
          : BuilderStoreComparisonWinner.RIGHT;
    }

    BuilderStoreComparisonOutcome paybackOutcome = investmentPaybackMonths.leftOutcome();
    if (paybackOutcome != BuilderStoreComparisonOutcome.NEUTRAL) {
      return paybackOutcome == BuilderStoreComparisonOutcome.BETTER
          ? BuilderStoreComparisonWinner.LEFT
          : BuilderStoreComparisonWinner.RIGHT;
    }
    return BuilderStoreComparisonWinner.TIE;
  }

  private int countWins(
      BuilderStoreComparisonMetricResult expectedMonthlySales,
      BuilderStoreComparisonMetricResult investmentPaybackMonths,
      BuilderStoreComparisonMetricResult expectedProfitRate,
      boolean left) {
    return (isWinner(expectedMonthlySales, left) ? 1 : 0)
        + (isWinner(investmentPaybackMonths, left) ? 1 : 0)
        + (isWinner(expectedProfitRate, left) ? 1 : 0);
  }

  private boolean isWinner(BuilderStoreComparisonMetricResult metric, boolean left) {
    BuilderStoreComparisonOutcome outcome = left ? metric.leftOutcome() : metric.rightOutcome();
    return outcome == BuilderStoreComparisonOutcome.BETTER;
  }
}
