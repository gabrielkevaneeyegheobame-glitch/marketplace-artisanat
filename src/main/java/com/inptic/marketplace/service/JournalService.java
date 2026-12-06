package com.inptic.marketplace.service;

import com.inptic.marketplace.entity.JournalAction;
import com.inptic.marketplace.repository.JournalActionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/** Journalisation des actions importantes (exigence S8) : qui, quoi, quand. */
@Service
public class JournalService {

    private static final Logger log = LoggerFactory.getLogger(JournalService.class);

    private final JournalActionRepository repository;

    public JournalService(JournalActionRepository repository) {
        this.repository = repository;
    }

    public void log(String action) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String qui = (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName()))
                ? auth.getName() : "système";
        JournalAction j = new JournalAction();
        j.setUtilisateur(qui);
        j.setAction(action.length() > 500 ? action.substring(0, 500) : action);
        repository.save(j);
        log.info("[{}] {}", qui, action);
    }

    public Page<JournalAction> lister(int page) {
        return repository.findAllByOrderByDateActionDesc(PageRequest.of(Math.max(page, 0), 15));
    }
}
