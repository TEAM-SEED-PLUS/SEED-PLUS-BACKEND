package seed.seedplusbackend.payment.domain.repository;

import java.util.Optional;
import seed.seedplusbackend.payment.domain.entity.ReportPurchaseEntitlement;

public interface ReportPurchaseEntitlementRepository {

  boolean existsByUser_IdAndReportId(Long userId, String reportId);

  <S extends ReportPurchaseEntitlement> S save(S entity);

  Optional<ReportPurchaseEntitlement> findByPaymentOrder_Id(Long paymentOrderId);

  boolean existsByUser_IdAndReportIdAndRevokedAtIsNull(Long userId, String reportId);
}
