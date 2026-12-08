package seed.seedplusbackend.payment.infrastructure.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import seed.seedplusbackend.payment.domain.entity.ReportPurchaseEntitlement;
import seed.seedplusbackend.payment.domain.repository.ReportPurchaseEntitlementRepository;

public interface ReportPurchaseEntitlementJpaRepository
    extends JpaRepository<ReportPurchaseEntitlement, Long>, ReportPurchaseEntitlementRepository {

  @Override
  boolean existsByUser_IdAndReportId(Long userId, String reportId);

  @Override
  <S extends ReportPurchaseEntitlement> S save(S entity);

  @Override
  Optional<ReportPurchaseEntitlement> findByPaymentOrder_Id(Long paymentOrderId);

  @Override
  boolean existsByUser_IdAndReportIdAndRevokedAtIsNull(Long userId, String reportId);
}
