package com.academic.erp.service;

import com.academic.erp.dto.PlacementRequest;
import com.academic.erp.dto.PlacementResponse;
import com.academic.erp.entity.*;
import com.academic.erp.exception.DuplicateResourceException;
import com.academic.erp.exception.InvalidRequestException;
import com.academic.erp.exception.ResourceNotFoundException;
import com.academic.erp.repository.*;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class PlacementService {
    @PersistenceContext private EntityManager entityManager;
    private final PlacementRepository placements;
    private final OrganisationRepository organisations;
    private final DomainRepository domains;
    private final SpecialisationRepository specialisations;
    public PlacementService(PlacementRepository placements, OrganisationRepository organisations,
                            DomainRepository domains, SpecialisationRepository specialisations) {
        this.placements = placements; this.organisations = organisations; this.domains = domains; this.specialisations = specialisations;
    }
    @Transactional(readOnly = true)
    public List<PlacementResponse> getAll() {
        return placements.findAllForView().stream().map(PlacementMapper::toResponse).toList();
    }
    @Transactional(readOnly = true)
    public PlacementResponse getById(Long id) {
        return PlacementMapper.toResponse(placements.findForView(id)
            .orElseThrow(() -> new ResourceNotFoundException("Placement offer " + id + " was not found")));
    }
    @Transactional
    public PlacementResponse create(PlacementRequest request) {
        Organisation organisation = findOrganisation(request.organisationId());
        ensureUnique(organisation.getId(), request.profile(), null);
        Placement placement = new Placement(organisation, request.profile().trim(), clean(request.description()), request.intake(), request.minimumGrade());
        applyFilters(placement, request.domainIds(), request.specialisationIds());
        return PlacementMapper.toResponse(placements.save(placement));
    }
    @Transactional
    public PlacementResponse update(Long id, PlacementRequest request) {
        Placement placement = placements.findForView(id)
            .orElseThrow(() -> new ResourceNotFoundException("Placement offer " + id + " was not found"));
        Organisation organisation = findOrganisation(request.organisationId());
        ensureUnique(organisation.getId(), request.profile(), id);
        placement.update(organisation, request.profile().trim(), clean(request.description()), request.intake(), request.minimumGrade());
        placement.clearFilters();
        entityManager.flush(); // delete old filter rows before inserting replacement selections
        applyFilters(placement, request.domainIds(), request.specialisationIds());
        return PlacementMapper.toResponse(placements.save(placement));
    }
    @Transactional
    public void delete(Long id) {
        Placement placement = placements.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Placement offer " + id + " was not found"));
        placements.delete(placement);
    }
    private Organisation findOrganisation(Long id) {
        return organisations.findById(id).orElseThrow(() -> new ResourceNotFoundException("Organisation " + id + " was not found"));
    }
    private void ensureUnique(Long organisationId, String profile, Long currentId) {
        boolean exists = currentId == null
            ? placements.existsByOrganisation_IdAndProfileIgnoreCase(organisationId, profile.trim())
            : placements.existsByOrganisation_IdAndProfileIgnoreCaseAndIdNot(organisationId, profile.trim(), currentId);
        if (exists) throw new DuplicateResourceException("This profile is already listed for the selected organisation");
    }
    private void applyFilters(Placement placement, List<Long> domainIds, List<Long> specialisationIds) {
        Set<Long> uniqueDomainIds = domainIds == null ? Set.of() : new LinkedHashSet<>(domainIds);
        Set<Long> uniqueSpecialisationIds = specialisationIds == null ? Set.of() : new LinkedHashSet<>(specialisationIds);
        List<Domain> foundDomains = domains.findAllById(uniqueDomainIds);
        if (foundDomains.size() != uniqueDomainIds.size()) {
            Set<Long> found = foundDomains.stream().map(Domain::getId).collect(java.util.stream.Collectors.toSet());
            Set<Long> missing = new LinkedHashSet<>(uniqueDomainIds); missing.removeAll(found);
            throw new InvalidRequestException("Unknown domain id(s): " + missing);
        }
        List<Specialisation> foundSpecialisations = specialisations.findAllById(uniqueSpecialisationIds);
        if (foundSpecialisations.size() != uniqueSpecialisationIds.size()) {
            Set<Long> found = foundSpecialisations.stream().map(Specialisation::getId).collect(java.util.stream.Collectors.toSet());
            Set<Long> missing = new LinkedHashSet<>(uniqueSpecialisationIds); missing.removeAll(found);
            throw new InvalidRequestException("Unknown specialisation id(s): " + missing);
        }
        foundDomains.forEach(domain -> placement.addFilter(new PlacementFilter(domain, null)));
        foundSpecialisations.forEach(spec -> placement.addFilter(new PlacementFilter(null, spec)));
    }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
