package com.inptic.marketplace.repository;

import com.inptic.marketplace.entity.JournalAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalActionRepository extends JpaRepository<JournalAction, Long> {
    Page<JournalAction> findAllByOrderByDateActionDesc(Pageable pageable);
}
