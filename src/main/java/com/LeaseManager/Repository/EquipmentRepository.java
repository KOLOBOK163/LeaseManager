package com.LeaseManager.Repository;

import com.LeaseManager.Entity.Equipment;
import com.LeaseManager.Entity.EquipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    List<Equipment> findByStatus(EquipmentStatus status);

    @Query("SELECT DISTINCT e FROM Equipment e " +
           "INNER JOIN Contract c ON c.equipment.id = e.id " +
           "WHERE e.id = :equipmentId AND c.client.id = :clientId")
    Optional<Equipment> findByIdAndClientId(
        @Param("equipmentId") Long equipmentId, 
        @Param("clientId") Long clientId
    );
}
