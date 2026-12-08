package seed.seedplusbackend.payment.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import seed.seedplusbackend.payment.application.result.RefundAmountEstimate;
import seed.seedplusbackend.payment.domain.entity.Payment;
import seed.seedplusbackend.payment.domain.entity.PaymentOrder;
import seed.seedplusbackend.payment.domain.entity.PaymentProduct;
import seed.seedplusbackend.payment.domain.entity.PaymentProductCode;
import seed.seedplusbackend.payment.domain.repository.PaymentProductRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("환불 금액 계산")
class RefundAmountCalculatorTest {

  @Mock private PaymentProductRepository paymentProductRepository;
  @Mock private Payment payment;
  @Mock private PaymentOrder paymentOrder;
  @Mock private PaymentProduct paymentProduct;

  @InjectMocks private RefundAmountCalculator refundAmountCalculator;

  @Test
  @DisplayName("월간 PRO는 결제 후 7일 이내 경과일을 차감해 환불액을 계산한다")
  void calculate_returnsMonthlyRefundAmountWithinWithdrawalPeriod() {
    OffsetDateTime completedAt = OffsetDateTime.parse("2026-12-01T10:00:00+09:00");
    givenPayment(PaymentProductCode.PRO_MONTHLY, 5_900L, completedAt);

    RefundAmountEstimate result =
        refundAmountCalculator.calculate(
            payment, OffsetDateTime.parse("2026-12-04T10:00:00+09:00"), false);

    assertThat(result.usedDays()).isEqualTo(3);
    assertThat(result.expectedRefundAmount()).isEqualTo(5_310L);
  }

  @Test
  @DisplayName("PRO 이용시간의 24시간 미만 잔여시간은 1일로 계산한다")
  void calculate_roundsUpRemainingHoursToOneDay() {
    OffsetDateTime completedAt = OffsetDateTime.parse("2026-12-01T10:00:00+09:00");
    givenPayment(PaymentProductCode.PRO_MONTHLY, 5_900L, completedAt);

    RefundAmountEstimate result =
        refundAmountCalculator.calculate(
            payment, OffsetDateTime.parse("2026-12-02T09:59:59+09:00"), false);

    assertThat(result.usedDays()).isEqualTo(1);
    assertThat(result.expectedRefundAmount()).isEqualTo(5_703L);
  }

  @Test
  @DisplayName("월간 PRO는 청약철회 기간이 지나면 환불 예상 금액이 없다")
  void calculate_returnsZeroAfterMonthlyWithdrawalPeriod() {
    OffsetDateTime completedAt = OffsetDateTime.parse("2026-12-01T10:00:00+09:00");
    givenPayment(PaymentProductCode.PRO_MONTHLY, 5_900L, completedAt);

    RefundAmountEstimate result =
        refundAmountCalculator.calculate(
            payment, OffsetDateTime.parse("2026-12-09T10:00:00+09:00"), false);

    assertThat(result.expectedRefundAmount()).isZero();
  }

  @Test
  @DisplayName("연간 PRO는 월간 요금 기준으로 경과일을 차감해 환불액을 계산한다")
  void calculate_returnsYearlyRefundAmount() {
    OffsetDateTime completedAt = OffsetDateTime.parse("2026-01-01T10:00:00+09:00");
    givenPayment(PaymentProductCode.PRO_YEARLY, 59_000L, completedAt);
    given(paymentProductRepository.findByCodeAndActiveTrue(PaymentProductCode.PRO_MONTHLY))
        .willReturn(java.util.Optional.of(paymentProduct));
    given(paymentProduct.getAmount()).willReturn(5_900L);

    RefundAmountEstimate result =
        refundAmountCalculator.calculate(
            payment, OffsetDateTime.parse("2026-04-01T10:00:00+09:00"), false);

    assertThat(result.usedDays()).isEqualTo(90);
    assertThat(result.expectedRefundAmount()).isEqualTo(41_300L);
  }

  @Test
  @DisplayName("생성되지 않은 단건 AI 생존율 리포트는 7일 이내 전액 환불한다")
  void calculate_returnsFullRefundForUngeneratedReport() {
    OffsetDateTime completedAt = OffsetDateTime.parse("2026-12-01T10:00:00+09:00");
    givenPayment(PaymentProductCode.SURVIVAL_REPORT, 9_000L, completedAt);

    RefundAmountEstimate result =
        refundAmountCalculator.calculate(
            payment, OffsetDateTime.parse("2026-12-03T10:00:00+09:00"), false);

    assertThat(result.expectedRefundAmount()).isEqualTo(9_000L);
  }

  @Test
  @DisplayName("생성된 단건 AI 생존율 리포트는 일반 청약철회 환불 대상이 아니다")
  void calculate_returnsZeroForGeneratedReport() {
    OffsetDateTime completedAt = OffsetDateTime.parse("2026-12-01T10:00:00+09:00");
    givenPayment(PaymentProductCode.SURVIVAL_REPORT, 9_000L, completedAt);

    RefundAmountEstimate result =
        refundAmountCalculator.calculate(
            payment, OffsetDateTime.parse("2026-12-03T10:00:00+09:00"), true);

    assertThat(result.expectedRefundAmount()).isZero();
  }

  private void givenPayment(
      PaymentProductCode productCode, long amount, OffsetDateTime completedAt) {
    given(payment.getPaymentOrder()).willReturn(paymentOrder);
    given(payment.getCompletedAt()).willReturn(completedAt);
    given(paymentOrder.getProduct()).willReturn(paymentProduct);
    given(paymentOrder.getAmount()).willReturn(amount);
    given(paymentProduct.getCode()).willReturn(productCode);
  }
}
