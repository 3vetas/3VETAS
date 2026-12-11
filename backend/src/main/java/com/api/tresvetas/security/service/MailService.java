package com.api.tresvetas.security.service;

/**
 * Describe el servicio de aplicación MailService del dominio security y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface MailService {

    void enviarCorreo(String destinatario, String asunto, String contenido);
}