package seed.seedplusbackend.payment.infrastructure.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import seed.seedplusbackend.payment.domain.entity.RefundRequest;
import seed.seedplusbackend.payment.domain.repository.RefundRequestRepository;

public interface RefundRequestJpaRepository
    extends JpaRepository<RefundRequest, Long>, RefundRequestRepository {

  @Override
  boolean existsByPayment_Id(Long paymentId);

  @Override
  List<RefundRequest> findByUser_IdOrderByCreatedAtDesc(Long userId);

  @Override
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select r from RefundRequest r where r.id = :refundRequestId")
  Optional<RefundRequest> findByIdForUpdate(@Param("refundRequestId") Long refundRequestId);

  @Override
  Optional<RefundRequest> findByPayment_Id(Long paymentId);

  @Override
  <S extends RefundRequest> S save(S entity);
}
