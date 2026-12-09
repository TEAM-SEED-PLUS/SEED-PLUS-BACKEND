package seed.seedplusbackend.payment.application;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import seed.seedplusbackend.global.error.ApplicationException;
import seed.seedplusbackend.global.error.ErrorCode;
import seed.seedplusbackend.payment.application.result.RefundAmountEstimate;
import seed.seedplusbackend.payment.domain.entity.Payment;
import seed.seedplusbackend.payment.domain.entity.PaymentProduct;
import seed.seedplusbackend.payment.domain.entity.PaymentProductCode;
import seed.seedplusbackend.payment.domain.repository.PaymentProductRepository;

@Component
@RequiredArgsConstructor
public class RefundAmountCalculator {

  private static final int PRO_WITHDRAWAL_DAYS = 7;
  private static final int DAYS_PER_MONTH = 30;
  private static final long SECONDS_PER_DAY = Duration.ofDays(1).getSeconds();

  private final PaymentProductRepository paymentProductRepository;

  public RefundAmountEstimate calculate(
      Payment payment, OffsetDateTime requestedAt, boolean reportGenerated) {
    PaymentProductCode productCode = payment.getPaymentOrder().getProduct().getCode();
    OffsetDateTime completedAt = payment.getCompletedAt();
    int usedDays = usedDays(completedAt, requestedAt);

    return switch (productCode) {
      case PRO_MONTHLY ->
          monthlyRefund(payment.getPaymentOrder().getAmount(), completedAt, requestedAt, usedDays);
      case PRO_YEARLY -> yearlyRefund(payment.getPaymentOrder().getAmount(), usedDays);
      case SURVIVAL_REPORT ->
          reportRefund(
              payment.getPaymentOrder().getAmount(), completedAt, requestedAt, reportGenerated);
    };
  }

  private RefundAmountEstimate monthlyRefund(
      long amount, OffsetDateTime completedAt, OffsetDateTime requestedAt, int usedDays) {
    if (requestedAt.isAfter(completedAt.plusDays(PRO_WITHDRAWAL_DAYS))) {
      return new RefundAmountEstimate(0L, usedDays);
    }
    return new RefundAmountEstimate(
        refundableAmount(amount, BigDecimal.valueOf(amount), usedDays), usedDays);
  }

  private RefundAmountEstimate yearlyRefund(long amount, int usedDays) {
    PaymentProduct monthlyProduct =
        paymentProductRepository
            .findByCodeAndActiveTrue(PaymentProductCode.PRO_MONTHLY)
            .orElseThrow(() -> new ApplicationException(ErrorCode.NOT_FOUND_PAYMENT_PRODUCT));
    return new RefundAmountEstimate(
        refundableAmount(amount, BigDecimal.valueOf(monthlyProduct.getAmount()), usedDays),
        usedDays);
  }

  private RefundAmountEstimate reportRefund(
      long amount,
      OffsetDateTime completedAt,
      OffsetDateTime requestedAt,
      boolean reportGenerated) {
    boolean withinWithdrawalPeriod =
        !requestedAt.isAfter(completedAt.plusDays(PRO_WITHDRAWAL_DAYS));
    return new RefundAmountEstimate(withinWithdrawalPeriod && !reportGenerated ? amount : 0L, 0);
  }

  private int usedDays(OffsetDateTime completedAt, OffsetDateTime requestedAt) {
    long elapsedSeconds = Duration.between(completedAt, requestedAt).getSeconds();
    if (elapsedSeconds <= 0) {
      return 0;
    }
    return (int) ((elapsedSeconds + SECONDS_PER_DAY - 1) / SECONDS_PER_DAY);
  }

  private long refundableAmount(long amount, BigDecimal monthlyAmount, int usedDays) {
    BigDecimal usedAmount =
        monthlyAmount
            .divide(BigDecimal.valueOf(DAYS_PER_MONTH), 10, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(usedDays))
            .setScale(0, RoundingMode.HALF_UP);
    return Math.max(0L, BigDecimal.valueOf(amount).subtract(usedAmount).longValue());
  }
}
