package com.academic.erp.service;

import com.academic.erp.dto.LookupItem;
import com.academic.erp.repository.DomainRepository;
import com.academic.erp.repository.OrganisationRepository;
import com.academic.erp.repository.SpecialisationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class LookupService {
    private final OrganisationRepository organisations;
    private final DomainRepository domains;
    private final SpecialisationRepository specialisations;
    public LookupService(OrganisationRepository organisations, DomainRepository domains, SpecialisationRepository specialisations) {
        this.organisations = organisations; this.domains = domains; this.specialisations = specialisations;
    }
    @Transactional(readOnly = true)
    public List<LookupItem> organisations() {
        return organisations.findAll().stream().map(o -> new LookupItem(o.getId(), o.getName())).toList();
    }
    @Transactional(readOnly = true)
    public List<LookupItem> domains() {
        return domains.findAll().stream().map(d -> new LookupItem(d.getId(), d.getLabel())).toList();
    }
    @Transactional(readOnly = true)
    public List<LookupItem> specialisations() {
        return specialisations.findAll().stream().map(s -> new LookupItem(s.getId(), s.getName())).toList();
    }
}
