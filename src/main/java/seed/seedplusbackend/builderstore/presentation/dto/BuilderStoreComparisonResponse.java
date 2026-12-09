package seed.seedplusbackend.builderstore.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import seed.seedplusbackend.builderstore.application.result.BuilderStoreComparisonOutcome;
import seed.seedplusbackend.builderstore.application.result.BuilderStoreComparisonResult;
import seed.seedplusbackend.builderstore.domain.entity.BuilderStore;

@Schema(description = "PRO 상가 1대1 비교 결과")
public record BuilderStoreComparisonResponse(
    @Schema(description = "왼쪽 비교 상가") ComparisonStoreResponse leftStore,
    @Schema(description = "오른쪽 비교 상가") ComparisonStoreResponse rightStore,
    @Schema(description = "종합 비교 결과", example = "강남 샐러드 창업안이 역삼 카페 창업안보다 조건이 더 좋아요")
        String summary) {

  public static BuilderStoreComparisonResponse from(BuilderStoreComparisonResult result) {
    return new BuilderStoreComparisonResponse(
        ComparisonStoreResponse.from(
            result.leftStore(),
            result.expectedMonthlySales().leftOutcome(),
            result.investmentPaybackMonths().leftOutcome(),
            result.expectedProfitRate().leftOutcome()),
        ComparisonStoreResponse.from(
            result.rightStore(),
            result.expectedMonthlySales().rightOutcome(),
            result.investmentPaybackMonths().rightOutcome(),
            result.expectedProfitRate().rightOutcome()),
        summary(result));
  }

  private static String summary(BuilderStoreComparisonResult result) {
    return switch (result.winner()) {
      case LEFT ->
          result.leftStore().getName() + "이 " + result.rightStore().getName() + "보다 조건이 더 좋아요";
      case RIGHT ->
          result.rightStore().getName() + "이 " + result.leftStore().getName() + "보다 조건이 더 좋아요";
      case TIE -> "두 상가의 조건이 비슷해요";
    };
  }

  @Schema(description = "비교 상가와 수익률 계산 결과")
  public record ComparisonStoreResponse(
      @Schema(description = "가상 점포 ID", example = "1") Long builderStoreId,
      @Schema(description = "상가명", example = "강남 샐러드 창업안") String name,
      @Schema(description = "예상 월매출", example = "5600000") long expectedMonthlySales,
      @Schema(description = "예상 월매출 비교 결과", example = "BETTER")
          BuilderStoreComparisonOutcome expectedMonthlySalesOutcome,
      @Schema(description = "투자회수 기간(개월)", example = "36") int investmentPaybackMonths,
      @Schema(description = "투자회수 기간 비교 결과", example = "WORSE")
          BuilderStoreComparisonOutcome investmentPaybackMonthsOutcome,
      @Schema(description = "예상 순이익률", example = "12.50") BigDecimal expectedProfitRate,
      @Schema(description = "예상 순이익률 비교 결과", example = "BETTER")
          BuilderStoreComparisonOutcome expectedProfitRateOutcome) {

    private static ComparisonStoreResponse from(
        BuilderStore builderStore,
        BuilderStoreComparisonOutcome expectedMonthlySalesOutcome,
        BuilderStoreComparisonOutcome investmentPaybackMonthsOutcome,
        BuilderStoreComparisonOutcome expectedProfitRateOutcome) {
      return new ComparisonStoreResponse(
          builderStore.getId(),
          builderStore.getName(),
          builderStore.getExpectedMonthlySales(),
          expectedMonthlySalesOutcome,
          builderStore.getInvestmentPaybackMonths(),
          investmentPaybackMonthsOutcome,
          builderStore.getExpectedProfitRate(),
          expectedProfitRateOutcome);
    }
  }
}
