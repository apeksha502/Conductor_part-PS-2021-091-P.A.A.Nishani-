package com.example.demo.controller;

import com.example.demo.dto.ReservationDTO;
import com.example.demo.model.Bus;
import com.example.demo.model.Reservation;
import com.example.demo.service.ConductorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/conductor")
public class ConductorController {

    private final ConductorService conductorService;

    public ConductorController(ConductorService conductorService) {
        this.conductorService = conductorService;
    }

    @GetMapping("/{conductorId}/my-bus")
    public ResponseEntity<Bus> getMyBus(@PathVariable Long conductorId) {
        return ResponseEntity.ok(conductorService.getAssignedBus(conductorId));
    }

    @PutMapping("/{conductorId}/my-bus")
    public ResponseEntity<Bus> changeMyBus(@PathVariable Long conductorId, @RequestBody Map<String, Long> request) {
        Long busId = request.get("busId");
        return ResponseEntity.ok(conductorService.changeAssignedBus(conductorId, busId));
    }

    @GetMapping("/{conductorId}/my-reservations")
    public ResponseEntity<List<ReservationDTO>> getMyReservations(@PathVariable Long conductorId) {
        List<Reservation> reservations = conductorService.getReservationsForMyBus(conductorId);
        List<ReservationDTO> dtoList = reservations.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    private ReservationDTO toDto(Reservation r) {
        ReservationDTO dto = new ReservationDTO();
        // ...map fields from Reservation to ReservationDTO as in your existing mapper...
        dto.setId(r.getId());
        dto.setPassengerEmail(r.getPassengerEmail());
        dto.setSeatNumber(r.getSeatNumber());
        dto.setUsername(r.getUsername());
        // set other fields as needed
        return dto;
    }
}
