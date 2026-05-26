package employee.management.system.controller;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import employee.management.system.dao.SiteRepository;
import employee.management.system.entity.Site;
import employee.management.system.exception.HrmsException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

@RestController
@RequestMapping("/api/sites")
@RequiredArgsConstructor
public class SiteController {

    private final SiteRepository siteRepository;
    public SiteController(SiteRepository siteRepository) {
		this.siteRepository = siteRepository;
	}

	@GetMapping
    public List<Site> getAll() { return siteRepository.findAll(); }

    @PostMapping
    public ResponseEntity<Site> create(@Valid @RequestBody SiteRequest req) {
        Site site = new Site();
        site.setSiteName(req.getSiteName());
        site.setLocation(req.getLocation());
        site.setActive(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(siteRepository.save(site));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Site> deactivate(@PathVariable Long id) {
        Site site = siteRepository.findById(id)
            .orElseThrow(() -> HrmsException.notFound("Site not found: " + id));
        site.setActive(false);
        return ResponseEntity.ok(siteRepository.save(site));
    }

    @Data
    public static class SiteRequest {
        @NotBlank private String siteName;
        @NotBlank private String location;
		public String getSiteName() {
			// TODO Auto-generated method stub
			return null;
		}
		public String getLocation() {
			// TODO Auto-generated method stub
			return null;
		}
    }
}
