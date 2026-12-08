package seed.seedplusbackend.payment.application;

import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import seed.seedplusbackend.global.error.ApplicationException;
import seed.seedplusbackend.global.error.ErrorCode;
import seed.seedplusbackend.payment.application.port.GmpayPaymentCancellationPort;
import seed.seedplusbackend.payment.domain.entity.Payment;
import seed.seedplusbackend.payment.domain.entity.PaymentStatus;
import seed.seedplusbackend.payment.domain.entity.RefundRequest;
import seed.seedplusbackend.payment.domain.entity.RefundRequestStatus;
import seed.seedplusbackend.payment.domain.repository.RefundRequestRepository;
import seed.seedplusbackend.payment.domain.repository.ReportPurchaseEntitlementRepository;
import seed.seedplusbackend.payment.domain.repository.SubscriptionRepository;

@Service
@RequiredArgsConstructor
public class RefundProcessingService {

  private final RefundRequestRepository refundRequestRepository;
  private final SubscriptionRepository subscriptionRepository;
  private final ReportPurchaseEntitlementRepository reportPurchaseEntitlementRepository;
  private final GmpayPaymentCancellationPort gmpayPaymentCancellationPort;

  @Transactional
  public void startReview(Long refundRequestId) {
    getRefundRequest(refundRequestId).startReview(OffsetDateTime.now());
  }

  @Transactional
  public void approve(Long refundRequestId) {
    RefundRequest refundRequest = getRefundRequest(refundRequestId);
    refundRequest.approve(OffsetDateTime.now());
    if (isSameDay(refundRequest.getPayment().getCompletedAt(), OffsetDateTime.now())) {
      gmpayPaymentCancellationPort.cancelPayment(refundRequest.getPayment().getProviderOrderNo());
    }
  }

  @Transactional
  public void reject(Long refundRequestId, String reason) {
    getRefundRequest(refundRequestId).reject(reason, OffsetDateTime.now());
  }

  @Transactional
  public void completeManualRefund(Long refundRequestId) {
    RefundRequest refundRequest = getRefundRequest(refundRequestId);
    complete(refundRequest, OffsetDateTime.now());
  }

  @Transactional
  public void completeFromGmpayCancellation(Payment payment, OffsetDateTime canceledAt) {
    refundRequestRepository
        .findByPayment_Id(payment.getId())
        .filter(refundRequest -> refundRequest.getStatus() == RefundRequestStatus.APPROVED)
        .ifPresent(refundRequest -> complete(refundRequest, canceledAt));
  }

  private RefundRequest getRefundRequest(Long refundRequestId) {
    return refundRequestRepository
        .findByIdForUpdate(refundRequestId)
        .orElseThrow(() -> new ApplicationException(ErrorCode.NOT_FOUND_REFUND_REQUEST));
  }

  private void complete(RefundRequest refundRequest, OffsetDateTime completedAt) {
    Payment payment = refundRequest.getPayment();
    if (payment.getStatus() == PaymentStatus.COMPLETED) {
      payment.refund(refundRequest.getExpectedRefundAmount(), completedAt);
    }
    subscriptionRepository
        .findByLastPayment_Id(payment.getId())
        .ifPresent(subscription -> subscription.refund(completedAt));
    reportPurchaseEntitlementRepository
        .findByPaymentOrder_Id(payment.getPaymentOrder().getId())
        .ifPresent(entitlement -> entitlement.revoke(completedAt));
    refundRequest.complete(completedAt);
  }

  private boolean isSameDay(OffsetDateTime completedAt, OffsetDateTime now) {
    return completedAt != null && completedAt.toLocalDate().equals(now.toLocalDate());
  }
}
