package com.example.shinhandelivery.delivery.repository;

import com.example.shinhandelivery.delivery.entity.DeliveryRequest;
import com.example.shinhandelivery.delivery.entity.DeliveryStatus;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

/** DeliveryRequest 엔티티에 대한 JPA 저장소. */
public interface DeliveryRequestRepository extends JpaRepository<DeliveryRequest, Long> {

  /** 여러 차량이 동시에 같은 배송 요청을 수락(매칭)하려 할 때를 대비해 비관적 쓰기 락으로 조회한다. */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  // ADR-0006 - 잠금 대기 한도 3초. 없으면 DB 기본값(MariaDB 50초)만큼 요청이 멈춘 뒤 500으로 끝났다.
  // 동시 수락 200건에서도 가장 늦은 요청이 0.5초 안에 끝나, 정상 경합은 이 한도에 닿지 않는다.
  @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000"))
  @Query("select d from DeliveryRequest d where d.id = :id")
  Optional<DeliveryRequest> findByIdForUpdate(@Param("id") Long id);

  /** 주어진 상태의 배송 요청 목록을 DB 조회 시점에 필터링하여 가져온다. */
  List<DeliveryRequest> findAllByStatus(DeliveryStatus status);

  /** 주어진 상태이면서 무게·거리를 모두 그 값 이하로 감당 가능한 배송 요청 목록을 조회한다(차량의 콜 목록용). */
  List<DeliveryRequest> findByStatusAndWeightLessThanEqualAndDistanceLessThanEqual(
      DeliveryStatus status, double weight, double distance);

  /**
   * 로그인 회원 본인의 배송 요청을 최신순으로 페이징 조회한다(배송 내역 목록용). created_at이 동률(백필된 레거시 행 등)이어도 페이징이 흔들리지 않도록 id를
   * 2차 정렬 기준으로 사용한다.
   */
  Page<DeliveryRequest> findByMemberIdOrderByCreatedAtDescIdDesc(Long memberId, Pageable pageable);

  /** 로그인 회원 본인의 특정 상태 배송 요청만 최신순(id 2차 정렬 포함)으로 페이징 조회한다. */
  Page<DeliveryRequest> findByMemberIdAndStatusOrderByCreatedAtDescIdDesc(
      Long memberId, DeliveryStatus status, Pageable pageable);

  Optional<DeliveryRequest> findByMemberIdAndPaymentIdempotencyKey(
      Long memberId, String paymentIdempotencyKey);

  /** 설정된 배치 크기만큼 만료된 미배정 배송 요청 ID를 오래된 순서로 조회한다. */
  @Query(
      "select d.id from DeliveryRequest d "
          + "where d.status = :status and d.createdAt <= :cutoff "
          + "and (d.timeoutNextRetryAt is null or d.timeoutNextRetryAt <= :eligibleAt) "
          + "order by d.createdAt asc, d.id asc")
  List<Long> findTimedOutCandidateIds(
      @Param("status") DeliveryStatus status,
      @Param("cutoff") LocalDateTime cutoff,
      @Param("eligibleAt") LocalDateTime eligibleAt,
      Pageable pageable);
}
