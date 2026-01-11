package com.example.demok8s.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Contrôleur REST qui expose l'endpoint /api/hello
 * 
 * Ce contrôleur peut utiliser une variable d'environnement APP_MESSAGE
 * qui peut être injectée depuis une ConfigMap Kubernetes.
 */
@RestController
public class HelloController {

    /**
     * Variable d'environnement injectée depuis Kubernetes ConfigMap
     * La valeur par défaut est utilisée si la variable n'est pas définie
     */
    @Value("${APP_MESSAGE:Hello from Spring Boot on Kubernetes}")
    private String appMessage;

    /**
     * Endpoint GET /api/hello qui retourne un message JSON
     * 
     * @return Map contenant le message et le statut
     */
    @GetMapping("/api/hello")
    public Map<String, String> hello() {
        return Map.of(
                "message", appMessage,
                "status", "OK"
        );
    }
}
