package com.example.demo.service;

import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.*;
import com.example.demo.repository.*;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConductorService {

    private final BusRepository busRepository;
    private final ConductorAssignmentRepository conductorAssignmentRepository;
    private final ScheduleRepository scheduleRepository;
    private final ReservationRepository reservationRepository;

    public ConductorService(BusRepository busRepository,
                            ConductorAssignmentRepository conductorAssignmentRepository,
                            ScheduleRepository scheduleRepository,
                            ReservationRepository reservationRepository) {
        this.busRepository = busRepository;
        this.conductorAssignmentRepository = conductorAssignmentRepository;
        this.scheduleRepository = scheduleRepository;
        this.reservationRepository = reservationRepository;
    }

    public Bus getAssignedBus(Long conductorId) {
        ConductorAssignment assignment = conductorAssignmentRepository.findByConductorId(conductorId)
                .orElseThrow(() -> new NotFoundException("Conductor has no bus assignment"));
        return assignment.getBus();
    }

    public Bus changeAssignedBus(Long conductorId, Long busId) {
        if (busId == null) {
            throw new BadRequestException("Bus ID is required");
        }

        Bus newBus = busRepository.findById(busId)
                .orElseThrow(() -> new NotFoundException("Bus not found"));

        ConductorAssignment assignment = conductorAssignmentRepository.findByConductorId(conductorId)
                .orElseGet(() -> {
                    ConductorAssignment newAssignment = new ConductorAssignment();
                    return newAssignment;
                });

        assignment.setBus(newBus);
        conductorAssignmentRepository.save(assignment);

        return newBus;
    }

    public List<Reservation> getReservationsForMyBus(Long conductorId) {
        ConductorAssignment assignment = conductorAssignmentRepository.findByConductorId(conductorId)
                .orElseThrow(() -> new NotFoundException("Conductor has no bus assignment"));

        List<Schedule> schedules = scheduleRepository.findByBus(assignment.getBus());
        if (schedules.isEmpty()) {
            return List.of();
        }
        List<Long> scheduleIds = schedules.stream().map(Schedule::getId).collect(Collectors.toList());
        return reservationRepository.findByScheduleIdIn(scheduleIds);
    }
}
