package com.LeaseManager.Controller.ClientPortal;

import com.LeaseManager.Dto.ClientPortal.Equipment.ClientEquipmentResponse;
import com.LeaseManager.Service.ClientPortal.Equipment.ClientEquipmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/client-portal")
public class ClientCabinetController {

    private final ClientEquipmentService clientEquipmentService;

    public ClientCabinetController(ClientEquipmentService clientEquipmentService) {
        this.clientEquipmentService = clientEquipmentService;
    }

    @GetMapping("/equipment")
    public ResponseEntity<List<ClientEquipmentResponse>> getClientEquipments(Authentication authentication)
    {
        return ResponseEntity.ok(clientEquipmentService.getAll(authentication));
    }

    @GetMapping("/equipment/{equipmentId}")
    public ResponseEntity<ClientEquipmentResponse> getClientEquipmentById(
            @PathVariable Long equipmentId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(clientEquipmentService.getClientEquipmentById(authentication, equipmentId));
    }

}
