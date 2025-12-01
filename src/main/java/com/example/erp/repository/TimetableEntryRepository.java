package com.example.erp.repository;

import com.example.erp.model.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, Long> {
    List<TimetableEntry> findByAcademicClassId(Long classId);
    List<TimetableEntry> findByAcademicClassIdAndDayOfWeek(Long classId, String dayOfWeek);
    void deleteByAcademicClassId(Long classId);
}




