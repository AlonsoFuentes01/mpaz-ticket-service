package cl.mpaz.mpaz_ticket_service;

import java.time.Duration;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/reservas")
class ReservasController {
    private final ReservasService servicio;
    private final QuejasService quejas;
    private final RestClient usuarios;

    ReservasController(ReservasService servicio, QuejasService quejas, @Value("${mpaz.usuarios.url:http://localhost:8081}") String url) {
        this.servicio = servicio;
        this.quejas = quejas;
        var fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(5));
        fabrica.setReadTimeout(Duration.ofSeconds(15));
        this.usuarios = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
    }

    @GetMapping("/espacios")
    List<ReservasService.Espacio> espacios(@RequestHeader(value = "Authorization", required = false) String token) {
        identidad(token);
        return servicio.espacios();
    }

    @GetMapping("/espacios/{id}/ocupados")
    List<ReservasService.Horario> ocupados(@RequestHeader(value = "Authorization", required = false) String token,
                                          @PathVariable("id") Long id,
                                          @RequestParam("fecha") @org.springframework.format.annotation.DateTimeFormat(
                                                  iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
                                          java.time.LocalDate fecha) {
        identidad(token);
        return servicio.ocupados(id, fecha);
    }

    @GetMapping
    List<ReservasService.Detalle> listar(@RequestHeader(value = "Authorization", required = false) String token) {
        Identidad identidad = identidad(token);
        return servicio.consultar(identidad.usuario(), "INSPECTOR".equals(identidad.rol()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ReservasService.Detalle solicitar(@RequestHeader(value = "Authorization", required = false) String token,
                                      @Valid @RequestBody ReservasService.Solicitud datos) {
        Identidad identidad = identidad(token);
        exigirPerfil(identidad, "SOLICITANTE");
        return servicio.solicitar(datos, identidad.usuario());
    }

    @PostMapping("/{id}/decision")
    ReservasService.Detalle resolver(@RequestHeader(value = "Authorization", required = false) String token,
                                     @PathVariable("id") Long id, @Valid @RequestBody ReservasService.Decision datos) {
        Identidad identidad = identidad(token);
        exigirPerfil(identidad, "INSPECTOR");
        return servicio.resolver(id, datos, identidad.usuario());
    }

    @GetMapping("/quejas")
    List<QuejasService.Detalle> listarQuejas(@RequestHeader(value = "Authorization", required = false) String token) {
        Identidad identidad = identidad(token);
        return quejas.listar(identidad.usuario(), "INSPECTOR".equals(identidad.rol()));
    }

    @PostMapping("/{id}/queja")
    @ResponseStatus(HttpStatus.CREATED)
    QuejasService.Detalle crearQueja(@RequestHeader(value = "Authorization", required = false) String token,
                                    @PathVariable("id") Long id, @Valid @RequestBody QuejasService.Mensaje datos) {
        Identidad identidad = identidad(token);
        exigirPerfil(identidad, "SOLICITANTE");
        return quejas.crear(id, datos, identidad.usuario());
    }

    @PostMapping("/{id}/queja/respuesta")
    QuejasService.Detalle responderQueja(@RequestHeader(value = "Authorization", required = false) String token,
                                        @PathVariable("id") Long id, @Valid @RequestBody QuejasService.Mensaje datos) {
        exigirPerfil(identidad(token), "INSPECTOR");
        return quejas.responder(id, datos);
    }

    private Identidad identidad(String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Inicia sesión");
        }
        try {
            Identidad identidad = usuarios.get().uri("/api/sesiones/actual")
                    .header("Authorization", token).retrieve().body(Identidad.class);
            if (identidad == null || identidad.usuario() == null ||
                    !List.of("SOLICITANTE", "INSPECTOR").contains(identidad.rol())) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida");
            }
            return identidad;
        } catch (HttpClientErrorException.Unauthorized error) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida o vencida");
        } catch (RestClientException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Servicio de usuarios no disponible");
        }
    }

    private void exigirPerfil(Identidad identidad, String rol) {
        if (!rol.equals(identidad.rol())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tu perfil no permite esta operación");
        }
    }

    record Identidad(String usuario, String rol) {}
}
