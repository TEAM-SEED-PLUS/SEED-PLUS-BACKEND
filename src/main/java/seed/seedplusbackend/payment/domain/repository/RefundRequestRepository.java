package seed.seedplusbackend.payment.domain.repository;

import java.util.List;
import java.util.Optional;
import seed.seedplusbackend.payment.domain.entity.RefundRequest;

public interface RefundRequestRepository {

  boolean existsByPayment_Id(Long paymentId);

  List<RefundRequest> findByUser_IdOrderByCreatedAtDesc(Long userId);

  Optional<RefundRequest> findByIdForUpdate(Long refundRequestId);

  Optional<RefundRequest> findByPayment_Id(Long paymentId);

  <S extends RefundRequest> S save(S entity);
}
