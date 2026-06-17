package com.officesupply.repositories;

import com.officesupply.models.SupplyRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplyRequestRepository extends JpaRepository<SupplyRequest, Long> {

    Optional<SupplyRequest> findByRequestId(String requestId);

    List<SupplyRequest> findByUserEmailOrderBySubmittedAtDesc(String userEmail);

    List<SupplyRequest> findAllByOrderBySubmittedAtDesc();

    @Query("SELECT COUNT(r) FROM SupplyRequest r WHERE r.itemName = :itemName AND r.status = 'APPROVED'")
    Long countApprovedByItemName(@Param("itemName") String itemName);

    @Query("SELECT COALESCE(SUM(r.quantity), 0) FROM SupplyRequest r WHERE r.itemName = :itemName AND r.status = 'APPROVED'")
    Long sumApprovedQuantityByItemName(@Param("itemName") String itemName);
}
