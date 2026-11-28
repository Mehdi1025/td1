package com.example.maintenance.securite;

import com.example.maintenance.commandes.CommandeService;
import com.example.maintenance.employes.EmployeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/*
 * Exemple de contrôleur protégé par @SecuredAPI (bonus Commandes 2024).
 *   sans header          → 401
 *   avec le bon token    → 200
 *   curl -H "Authorization: Bearer secret-token-123" http://localhost:8080/api/admin/stats
 */
@RestController
@SecuredAPI
@RequestMapping("/api/admin")
public class AdminApiController {

    private final EmployeService employeService;
    private final CommandeService commandeService;

    public AdminApiController(EmployeService employeService, CommandeService commandeService) {
        this.employeService = employeService;
        this.commandeService = commandeService;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return Map.of(
                "employes", employeService.listerTous().size(),
                "commandes", commandeService.listerCommandes().size(),
                "performanceMoyenne", employeService.performanceMoyenne());
    }
}
