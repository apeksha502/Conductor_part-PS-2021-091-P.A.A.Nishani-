package com.example.demo.repository;

import com.example.demo.model.Schedule;
import com.example.demo.model.Bus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByBus(Bus bus);
}
