package com.api.tresvetas.security.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Describe el servicio de aplicación GestorVerificacionLogin del dominio security y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Component
public class GestorVerificacionLogin {

    private final SecureRandom secureRandom = new SecureRandom();

    private final ConcurrentHashMap<String, CodigoVerificacion> codigos =
            new ConcurrentHashMap<>();

    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    private final long codeExpiration;
    private final int maxAttempts;
    private final long resendCooldown;
    private final int maxResends;

    public GestorVerificacionLogin(
            PasswordEncoder passwordEncoder,
            MailService mailService,
            @Value("${app.security.two-factor.code-expiration}") long codeExpiration,
            @Value("${app.security.two-factor.max-attempts}") int maxAttempts,
            @Value("${app.security.two-factor.resend-cooldown}") long resendCooldown,
            @Value("${app.security.two-factor.max-resends}") int maxResends
    ) {
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
        this.codeExpiration = codeExpiration;
        this.maxAttempts = maxAttempts;
        this.resendCooldown = resendCooldown;
        this.maxResends = maxResends;
    }

    /**
     * Ejecuta la operación enviarCodigo definida por este componente.
     * @param email parámetro de la operación
     * @param versionCredenciales parámetro de la operación
     */
    public void enviarCodigo(String email, int versionCredenciales) {

        Instant fechaLimpieza = Instant.now();

        codigos.entrySet().removeIf(
                entrada -> !fechaLimpieza.isBefore(
                        entrada.getValue().caducidad()
                )
        );

        codigos.compute(email, (clave, verificacion) -> {

            Instant ahora = Instant.now();

            int intentos = 0;
            int reenvios = 0;

            if (verificacion != null
                    && verificacion.versionCredenciales() > versionCredenciales) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Las credenciales del usuario han cambiado."
                );
            }

            if (verificacion != null
                    && verificacion.versionCredenciales() == versionCredenciales
                    && ahora.isBefore(verificacion.caducidad())) {

                if (verificacion.intentos() >= maxAttempts) {
                    throw new ResponseStatusException(
                            HttpStatus.TOO_MANY_REQUESTS,
                            "Se ha superado el número máximo de intentos."
                    );
                }

                if (verificacion.reenvios() >= maxResends) {
                    throw new ResponseStatusException(
                            HttpStatus.TOO_MANY_REQUESTS,
                            "Se ha superado el número máximo de reenvíos."
                    );
                }

                if (ahora.isBefore(
                        verificacion.ultimoEnvio().plusSeconds(resendCooldown)
                )) {
                    throw new ResponseStatusException(
                            HttpStatus.TOO_MANY_REQUESTS,
                            "Debes esperar antes de solicitar otro código."
                    );
                }

                intentos = verificacion.intentos();
                reenvios = verificacion.reenvios() + 1;
            }

            String codigo = generarCodigo();
            String hash = passwordEncoder.encode(codigo);

            mailService.enviarCorreo(
                    email,
                    "3VETAS - Código de verificación",
                    "Tu código de verificación es: " + codigo
                            + "\n\nEl código caduca en "
                            + codeExpiration + " segundos."
                            + "\n\nSi no has solicitado este código, "
                            + "ignora este correo electrónico."
            );

            Instant fechaEnvio = Instant.now();

            return new CodigoVerificacion(
                    hash,
                    fechaEnvio.plusSeconds(codeExpiration),
                    intentos,
                    fechaEnvio,
                    reenvios,
                    versionCredenciales
            );
        });
    }

    /**
     * Ejecuta la operación verificarCodigo definida por este componente.
     * @param email parámetro de la operación
     * @param codigo parámetro de la operación
     * @param versionCredenciales parámetro de la operación
     */
    public int verificarCodigo(
            String email,
            String codigo,
            int versionCredenciales
    ) {
        CodigoVerificacion verificacion;

        do {
            verificacion = codigos.get(email);

            if (verificacion == null) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Código de verificación no válido."
                );
            }

            if (verificacion.versionCredenciales() != versionCredenciales) {

                if (verificacion.versionCredenciales() < versionCredenciales) {

                    if (!codigos.remove(email, verificacion)) {
                        continue;
                    }
                }

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Código de verificación no válido."
                );
            }

            if (!Instant.now().isBefore(verificacion.caducidad())) {

                if (!codigos.remove(email, verificacion)) {
                    continue;
                }

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "El código de verificación ha caducado."
                );
            }

            if (verificacion.intentos() >= maxAttempts) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Se ha superado el número máximo de intentos."
                );
            }

            if (!passwordEncoder.matches(codigo, verificacion.hash())) {

                CodigoVerificacion actualizada = new CodigoVerificacion(
                        verificacion.hash(),
                        verificacion.caducidad(),
                        verificacion.intentos() + 1,
                        verificacion.ultimoEnvio(),
                        verificacion.reenvios(),
                        verificacion.versionCredenciales()
                );

                if (!codigos.replace(email, verificacion, actualizada)) {
                    continue;
                }

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Código de verificación incorrecto."
                );
            }

            if (!Instant.now().isBefore(verificacion.caducidad())) {

                if (!codigos.remove(email, verificacion)) {
                    continue;
                }

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "El código de verificación ha caducado."
                );
            }

            if (codigos.remove(email, verificacion)) {
                return verificacion.versionCredenciales();
            }

        } while (true);
    }

    private String generarCodigo() {
        return String.format(
                Locale.ROOT,
                "%06d",
                secureRandom.nextInt(1_000_000)
        );
    }

    private record CodigoVerificacion(
            String hash,
            Instant caducidad,
            int intentos,
            Instant ultimoEnvio,
            int reenvios,
            int versionCredenciales
    ) {
    }
}