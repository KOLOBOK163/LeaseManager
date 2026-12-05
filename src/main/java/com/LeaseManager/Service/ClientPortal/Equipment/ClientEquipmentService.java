package com.LeaseManager.Service.ClientPortal.Equipment;

import com.LeaseManager.Dto.ClientPortal.Equipment.ClientEquipmentResponse;
import com.LeaseManager.Entity.Contract;
import com.LeaseManager.Entity.Equipment;
import com.LeaseManager.Exception.EquipmentNotFoundException;
import com.LeaseManager.Repository.ContractRepository;
import com.LeaseManager.Repository.EquipmentRepository;
import com.LeaseManager.Security.UserDetailsImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientEquipmentService {

    private final ContractRepository contractRepository;

    private final EquipmentRepository equipmentRepository;

    public ClientEquipmentService(ContractRepository contractRepository, EquipmentRepository equipmentRepository) {
        this.contractRepository = contractRepository;
        this.equipmentRepository = equipmentRepository;
    }

    public List<ClientEquipmentResponse> getAll(Authentication authentication)
    {
        Long clientId = extractClientId(authentication);

        List<Contract> contracts = contractRepository.findContractsByClientIdWithEquipment(clientId);

        return contracts.stream()
                .map(contract -> toResponse(contract.getEquipment()))
                .distinct()
                .toList();
    }

    public ClientEquipmentResponse getClientEquipmentById(Authentication authentication, Long equipmentId)
    {
        Long clientId = extractClientId(authentication);

        Equipment equipment = equipmentRepository.findByIdAndClientId(equipmentId, clientId)
                .orElseThrow(() -> new EquipmentNotFoundException(
                    "Оборудование с id " + equipmentId + " не найдено или не принадлежит вам"
                ));

        return toResponse(equipment);
    }

    private Long extractClientId(Authentication authentication) {
        Object principal = authentication.getPrincipal();

        if (principal instanceof UserDetailsImpl userDetails && userDetails.getClientId() != null) {
            return userDetails.getClientId();
        }

        if (principal instanceof Jwt jwt && jwt.getClaim("clientId") instanceof Number clientId) {
            return clientId.longValue();
        }

        throw new IllegalStateException("Пользователь не привязан к клиенту");
    }

    private ClientEquipmentResponse toResponse(com.LeaseManager.Entity.Equipment equipment) {
        return ClientEquipmentResponse.builder()
                .id(equipment.getId())
                .name(equipment.getName())
                .categoryId(equipment.getCategory().getId())
                .categoryName(equipment.getCategory().getName())
                .model(equipment.getModel())
                .manufacturer(equipment.getManufacturer())
                .serialNumber(equipment.getSerialNumber())
                .yearOfManufacture(equipment.getYearOfManufacture())
                .description(equipment.getDescription())
                .build();
    }
}
