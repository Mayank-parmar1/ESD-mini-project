package com.academic.erp.service;

import com.academic.erp.dto.PlacementRequest;
import com.academic.erp.dto.PlacementResponse;
import com.academic.erp.entity.Domain;
import com.academic.erp.entity.Organisation;
import com.academic.erp.entity.Placement;
import com.academic.erp.entity.PlacementFilter;
import com.academic.erp.entity.Specialisation;
import com.academic.erp.exception.DuplicateResourceException;
import com.academic.erp.exception.InvalidRequestException;
import com.academic.erp.exception.ResourceNotFoundException;
import com.academic.erp.repository.DomainRepository;
import com.academic.erp.repository.OrganisationRepository;
import com.academic.erp.repository.PlacementRepository;
import com.academic.erp.repository.SpecialisationRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class PlacementServiceTest {
    @Mock PlacementRepository placements;
    @Mock OrganisationRepository organisations;
    @Mock DomainRepository domains;
    @Mock SpecialisationRepository specialisations;
    @Mock EntityManager entityManager;

    @InjectMocks PlacementService service;

    private Organisation google;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "entityManager", entityManager);
        google = mock(Organisation.class);
        lenient().when(google.getId()).thenReturn(1L);
        lenient().when(google.getName()).thenReturn("Google");
        lenient().when(organisations.findById(1L)).thenReturn(Optional.of(google));
        lenient().when(placements.save(any(Placement.class))).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(domains.findAllById(anyIterable())).thenReturn(List.of());
        lenient().when(specialisations.findAllById(anyIterable())).thenReturn(List.of());
    }

    private PlacementRequest request(List<Long> domainIds, List<Long> specialisationIds) {
        return new PlacementRequest(1L, "Software Engineer", "Backend role", 5,
            new BigDecimal("8.00"), domainIds, specialisationIds);
    }

    @Test
    void createWithNoEligibilityFiltersMeansOpenToAllAndNoImplicitFilters() {
        when(placements.existsByOrganisation_IdAndProfileIgnoreCase(1L, "Software Engineer")).thenReturn(false);

        PlacementRequest noConstraints = new PlacementRequest(1L, "Software Engineer", "Backend role", 5,
            null, List.of(), List.of());
        PlacementResponse response = service.create(noConstraints);

        assertEquals("Google", response.organisation());
        assertEquals("Software Engineer", response.profile());
        assertTrue(response.domains().isEmpty());
        assertTrue(response.specialisations().isEmpty());
        assertEquals(5, response.intake());
        assertNull(response.minimumGrade());
        verify(placements).save(any(Placement.class));
    }

    @Test
    void createSupportsMultipleDomainsAndSpecialisationsAndDeduplicatesIds() {
        when(placements.existsByOrganisation_IdAndProfileIgnoreCase(1L, "Software Engineer")).thenReturn(false);
        Domain cse = mock(Domain.class);
        when(cse.getId()).thenReturn(1L);
        when(cse.getLabel()).thenReturn("MTech CSE");
        Domain ece = mock(Domain.class);
        when(ece.getId()).thenReturn(2L);
        when(ece.getLabel()).thenReturn("iMTech ECE");
        Specialisation theory = mock(Specialisation.class);
        when(theory.getId()).thenReturn(1L);
        when(theory.getName()).thenReturn("Theory & Systems");
        Specialisation data = mock(Specialisation.class);
        when(data.getId()).thenReturn(2L);
        when(data.getName()).thenReturn("Data Science");
        when(domains.findAllById(anyIterable())).thenReturn(List.of(cse, ece));
        when(specialisations.findAllById(anyIterable())).thenReturn(List.of(theory, data));

        PlacementResponse response = service.create(request(List.of(1L, 1L, 2L), List.of(1L, 2L, 2L)));

        assertEquals(List.of("MTech CSE", "iMTech ECE"), response.domains().stream().map(x -> x.label()).toList());
        assertEquals(List.of("Theory & Systems", "Data Science"), response.specialisations().stream().map(x -> x.label()).toList());
        ArgumentCaptor<Placement> captor = ArgumentCaptor.forClass(Placement.class);
        verify(placements).save(captor.capture());
        assertEquals(4, captor.getValue().getFilters().size());
    }

    @Test
    void createRejectsUnknownOrganisation() {
        when(organisations.findById(99L)).thenReturn(Optional.empty());
        PlacementRequest invalid = new PlacementRequest(99L, "Engineer", null, 1, null, List.of(), List.of());
        assertThrows(ResourceNotFoundException.class, () -> service.create(invalid));
        verify(placements, never()).save(any());
    }

    @Test
    void createRejectsUnknownDomainIds() {
        when(placements.existsByOrganisation_IdAndProfileIgnoreCase(1L, "Software Engineer")).thenReturn(false);
        PlacementRequest invalid = request(List.of(77L), List.of());
        assertThrows(InvalidRequestException.class, () -> service.create(invalid));
        verify(placements, never()).save(any());
    }

    @Test
    void createRejectsUnknownSpecialisationIds() {
        when(placements.existsByOrganisation_IdAndProfileIgnoreCase(1L, "Software Engineer")).thenReturn(false);
        PlacementRequest invalid = request(List.of(), List.of(88L));
        assertThrows(InvalidRequestException.class, () -> service.create(invalid));
        verify(placements, never()).save(any());
    }

    @Test
    void createRejectsDuplicateOrganisationAndProfile() {
        when(placements.existsByOrganisation_IdAndProfileIgnoreCase(1L, "Software Engineer")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> service.create(request(List.of(), List.of())));
        verify(placements, never()).save(any());
    }

    @Test
    void updateReplacesOldFiltersAfterFlushingOrphanDeletes() {
        Placement existing = new Placement(google, "Old profile", "Old text", 3, null);
        Domain oldDomain = mock(Domain.class);
        existing.addFilter(new PlacementFilter(oldDomain, null));
        when(placements.findForView(9L)).thenReturn(Optional.of(existing));
        when(placements.existsByOrganisation_IdAndProfileIgnoreCaseAndIdNot(1L, "Software Engineer", 9L)).thenReturn(false);
        Domain cse = mock(Domain.class);
        when(cse.getId()).thenReturn(1L);
        when(cse.getLabel()).thenReturn("MTech CSE");
        when(domains.findAllById(anyIterable())).thenReturn(List.of(cse));

        PlacementResponse response = service.update(9L, request(List.of(1L), List.of()));

        verify(entityManager).flush();
        assertEquals("Software Engineer", response.profile());
        assertEquals(1, response.domains().size());
        assertEquals("MTech CSE", response.domains().get(0).label());
        assertTrue(response.specialisations().isEmpty());
    }

    @Test
    void deleteRejectsMissingOffer() {
        when(placements.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.delete(404L));
        verify(placements, never()).delete(any(Placement.class));
    }
}
