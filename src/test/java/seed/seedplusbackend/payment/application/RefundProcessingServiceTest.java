package seed.seedplusbackend.payment.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import seed.seedplusbackend.payment.application.port.GmpayPaymentCancellationPort;
import seed.seedplusbackend.payment.domain.entity.Payment;
import seed.seedplusbackend.payment.domain.entity.PaymentOrder;
import seed.seedplusbackend.payment.domain.entity.PaymentProvider;
import seed.seedplusbackend.payment.domain.entity.PaymentStatus;
import seed.seedplusbackend.payment.domain.entity.RefundRequest;
import seed.seedplusbackend.payment.domain.entity.RefundRequestStatus;
import seed.seedplusbackend.payment.domain.repository.RefundRequestRepository;
import seed.seedplusbackend.payment.domain.repository.ReportPurchaseEntitlementRepository;
import seed.seedplusbackend.payment.domain.repository.SubscriptionRepository;
import seed.seedplusbackend.user.domain.entity.User;

@ExtendWith(MockitoExtension.class)
@DisplayName("환불 처리 서비스")
class RefundProcessingServiceTest {

  @Mock private RefundRequestRepository refundRequestRepository;
  @Mock private SubscriptionRepository subscriptionRepository;
  @Mock private ReportPurchaseEntitlementRepository reportPurchaseEntitlementRepository;
  @Mock private GmpayPaymentCancellationPort gmpayPaymentCancellationPort;
  @Mock private PaymentOrder paymentOrder;
  @Mock private User user;

  @InjectMocks private RefundProcessingService refundProcessingService;

  @Test
  @DisplayName("결제 당일 승인된 환불은 GMPay 전체취소를 요청한다")
  void approve_requestsGmpayCancellationForSameDayPayment() {
    RefundRequest refundRequest = refundRequest(OffsetDateTime.now());
    refundRequest.startReview(OffsetDateTime.now());
    given(refundRequestRepository.findByIdForUpdate(1L)).willReturn(Optional.of(refundRequest));

    refundProcessingService.approve(1L);

    assertThat(refundRequest.getStatus()).isEqualTo(RefundRequestStatus.APPROVED);
    then(gmpayPaymentCancellationPort).should().cancelPayment("gmpay-order-1");
  }

  @Test
  @DisplayName("익일 이후 승인된 환불은 운영 처리 완료 시 결제 상태를 환불 완료로 변경한다")
  void completeManualRefund_marksPaymentAsRefunded() {
    RefundRequest refundRequest = refundRequest(OffsetDateTime.now().minusDays(1));
    refundRequest.startReview(OffsetDateTime.now());
    refundRequest.approve(OffsetDateTime.now());
    given(refundRequestRepository.findByIdForUpdate(1L)).willReturn(Optional.of(refundRequest));

    refundProcessingService.completeManualRefund(1L);

    assertThat(refundRequest.getStatus()).isEqualTo(RefundRequestStatus.COMPLETED);
    assertThat(refundRequest.getPayment().getStatus()).isEqualTo(PaymentStatus.REFUNDED);
    assertThat(refundRequest.getPayment().getRefundedAmount()).isEqualTo(5_703L);
  }

  private RefundRequest refundRequest(OffsetDateTime completedAt) {
    Payment payment =
        Payment.builder()
            .paymentOrder(paymentOrder)
            .provider(PaymentProvider.GMPAY)
            .providerOrderNo("gmpay-order-1")
            .status(PaymentStatus.COMPLETED)
            .completedAt(completedAt)
            .build();
    return RefundRequest.builder()
        .payment(payment)
        .user(user)
        .status(RefundRequestStatus.REQUESTED)
        .reason("환불 요청")
        .expectedRefundAmount(5_703L)
        .usedDays(1)
        .calculatedAt(OffsetDateTime.now())
        .build();
  }
}
