package com.api.tresvetas.security.service;

import com.api.tresvetas.usuarios.dto.request.RecuperacionPasswordRequestDTO;
import com.api.tresvetas.usuarios.dto.request.RestablecimientoPasswordRequestDTO;
import com.api.tresvetas.usuarios.entity.Usuario;
import com.api.tresvetas.usuarios.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Describe el servicio de aplicación RecoveryServiceImpl del dominio security y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Service
public class RecoveryServiceImpl implements RecoveryService {

    private final SecureRandom secureRandom = new SecureRandom();

    private final ConcurrentHashMap<String, CodigoRecuperacion> codigos =
            new ConcurrentHashMap<>();

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;
    private final EntityManager entityManager;

    private final long codeExpiration;
    private final int maxAttempts;
    private final long resendCooldown;
    private final int maxResends;

    public RecoveryServiceImpl(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            MailService mailService,
            EntityManager entityManager,
            @Value("${app.security.password-reset.code-expiration}") long codeExpiration,
            @Value("${app.security.password-reset.max-attempts}") int maxAttempts,
            @Value("${app.security.password-reset.resend-cooldown}") long resendCooldown,
            @Value("${app.security.password-reset.max-resends}") int maxResends
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
        this.entityManager = entityManager;
        this.codeExpiration = codeExpiration;
        this.maxAttempts = maxAttempts;
        this.resendCooldown = resendCooldown;
        this.maxResends = maxResends;
    }

    @Override
    /**
     * Ejecuta la operación solicitarRecuperacion definida por este componente.
     * @param request parámetro de la operación
     */
    public void solicitarRecuperacion(
            RecuperacionPasswordRequestDTO request
    ) {
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .filter(u -> Boolean.TRUE.equals(u.getActivo()))
                .orElse(null);

        if (usuario == null) {
            return;
        }

        String email = usuario.getEmail();
        int versionCredenciales = usuario.getVersionCredenciales();

        Instant fechaLimpieza = Instant.now();

        codigos.entrySet().removeIf(
                entrada -> !fechaLimpieza.isBefore(
                        entrada.getValue().caducidad()
                )
        );

        codigos.compute(email, (clave, recuperacion) -> {

            Instant ahora = Instant.now();

            int intentos = 0;
            int reenvios = 0;

            if (recuperacion != null
                    && recuperacion.versionCredenciales() > versionCredenciales) {
                return recuperacion;
            }

            if (recuperacion != null
                    && recuperacion.versionCredenciales() == versionCredenciales
                    && ahora.isBefore(recuperacion.caducidad())) {

                if (recuperacion.intentos() >= maxAttempts
                        || recuperacion.reenvios() >= maxResends
                        || ahora.isBefore(
                                recuperacion.ultimoEnvio()
                                        .plusSeconds(resendCooldown)
                        )) {
                    return recuperacion;
                }

                intentos = recuperacion.intentos();
                reenvios = recuperacion.reenvios() + 1;
            }

            String codigo = generarCodigo();
            String hash = passwordEncoder.encode(codigo);

            mailService.enviarCorreo(
                    email,
                    "3VETAS - Recuperación de contraseña",
                    "Tu código de recuperación es: " + codigo
                            + "\n\nEl código caduca en "
                            + codeExpiration + " segundos."
                            + "\n\nSi no has solicitado recuperar tu contraseña, "
                            + "ignora este correo electrónico."
            );

            Instant fechaEnvio = Instant.now();

            return new CodigoRecuperacion(
                    hash,
                    fechaEnvio.plusSeconds(codeExpiration),
                    intentos,
                    fechaEnvio,
                    reenvios,
                    versionCredenciales
            );
        });
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación restablecerPassword definida por este componente.
     * @param request parámetro de la operación
     */
    public void restablecerPassword(
            RestablecimientoPasswordRequestDTO request
    ) {
        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña no puede superar los 72 bytes."
            );
        }

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(this::codigoNoValido);

        entityManager.refresh(usuario, LockModeType.PESSIMISTIC_WRITE);

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw codigoNoValido();
        }

        String email = usuario.getEmail();
        int versionCredenciales = usuario.getVersionCredenciales();

        CodigoRecuperacion recuperacion;

        do {
            recuperacion = codigos.get(email);

            if (recuperacion == null) {
                throw codigoNoValido();
            }

            if (recuperacion.versionCredenciales() != versionCredenciales) {

                if (recuperacion.versionCredenciales() < versionCredenciales) {

                    if (!codigos.remove(email, recuperacion)) {
                        continue;
                    }
                }

                throw codigoNoValido();
            }

            if (!Instant.now().isBefore(recuperacion.caducidad())) {

                if (!codigos.remove(email, recuperacion)) {
                    continue;
                }

                throw codigoNoValido();
            }

            if (recuperacion.intentos() >= maxAttempts) {
                throw codigoNoValido();
            }

            if (!passwordEncoder.matches(
                    request.getCodigo(),
                    recuperacion.hash()
            )) {
                CodigoRecuperacion actualizada = new CodigoRecuperacion(
                        recuperacion.hash(),
                        recuperacion.caducidad(),
                        recuperacion.intentos() + 1,
                        recuperacion.ultimoEnvio(),
                        recuperacion.reenvios(),
                        recuperacion.versionCredenciales()
                );

                if (!codigos.replace(email, recuperacion, actualizada)) {
                    continue;
                }

                throw codigoNoValido();
            }

            if (!Instant.now().isBefore(recuperacion.caducidad())) {

                if (!codigos.remove(email, recuperacion)) {
                    continue;
                }

                throw codigoNoValido();
            }

            if (codigos.remove(email, recuperacion)) {
                break;
            }

        } while (true);

        usuario.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        usuario.setVersionCredenciales(versionCredenciales + 1);

        usuarioRepository.saveAndFlush(usuario);
    }

    private String generarCodigo() {
        return String.format(
                Locale.ROOT,
                "%06d",
                secureRandom.nextInt(1_000_000)
        );
    }

    private ResponseStatusException codigoNoValido() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Código de recuperación no válido o caducado."
        );
    }

    private record CodigoRecuperacion(
            String hash,
            Instant caducidad,
            int intentos,
            Instant ultimoEnvio,
            int reenvios,
            int versionCredenciales
    ) {
    }
}