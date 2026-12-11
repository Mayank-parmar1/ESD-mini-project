package com.academic.erp.controller;

import com.academic.erp.dto.PlacementRequest;
import com.academic.erp.dto.PlacementResponse;
import com.academic.erp.service.PlacementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController @RequestMapping("/api/offers")
public class OfferController {
    private final PlacementService service;
    public OfferController(PlacementService service) { this.service = service; }
    @GetMapping public List<PlacementResponse> all() { return service.getAll(); }
    @GetMapping("/{id}") public PlacementResponse one(@PathVariable Long id) { return service.getById(id); }
    @PostMapping @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlacementResponse> create(@Valid @RequestBody PlacementRequest request) {
        PlacementResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/offers/" + created.id())).body(created);
    }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public PlacementResponse update(@PathVariable Long id, @Valid @RequestBody PlacementRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
