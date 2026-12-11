package com.academic.erp.controller;
import com.academic.erp.dto.LookupItem;
import com.academic.erp.service.LookupService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api")
public class LookupController {
    private final LookupService service;
    public LookupController(LookupService service) { this.service = service; }
    @GetMapping("/organisations") public List<LookupItem> organisations() { return service.organisations(); }
    @GetMapping("/domains") public List<LookupItem> domains() { return service.domains(); }
    @GetMapping("/specialisations") public List<LookupItem> specialisations() { return service.specialisations(); }
}
