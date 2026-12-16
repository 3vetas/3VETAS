# Gmail falso para probar en local. La API le manda los correos (por ejemplo el codigo del doble
# factor) y este servidor los escribe en su log en vez de enviarlos.
# Ver los correos: docker logs -f tresvetas-gmail-falso

import base64
import json
from email import message_from_bytes
from email.header import decode_header, make_header
from http.server import BaseHTTPRequestHandler, HTTPServer

PUERTO = 8025


class Manejador(BaseHTTPRequestHandler):
    def do_POST(self):
        cuerpo = self.leer_cuerpo()

        if self.path == "/token":
            self.responder({"access_token": "token-falso", "expires_in": 3600})
        elif self.path == "/gmail/v1/users/me/messages/send":
            datos = json.loads(cuerpo)
            self.mostrar_correo(datos["raw"])
            self.responder({"id": "correo-falso"})
        else:
            self.send_response(404)
            self.end_headers()

    # La API manda el cuerpo a trozos (Transfer-Encoding: chunked), sin Content-Length.
    def leer_cuerpo(self):
        if self.headers.get("Transfer-Encoding") != "chunked":
            longitud = int(self.headers.get("Content-Length", 0))
            return self.rfile.read(longitud)

        cuerpo = b""
        while True:
            linea = self.rfile.readline().strip()
            tamano = int(linea, 16)
            if tamano == 0:
                self.rfile.readline()
                break
            cuerpo = cuerpo + self.rfile.read(tamano)
            self.rfile.readline()
        return cuerpo

    def mostrar_correo(self, raw):
        relleno = "=" * (-len(raw) % 4)
        correo = message_from_bytes(base64.urlsafe_b64decode(raw + relleno))
        asunto = str(make_header(decode_header(correo["Subject"])))
        texto = correo.get_payload(decode=True).decode("utf-8")

        print("========== CORREO ==========")
        print("Para:   " + correo["To"])
        print("Asunto: " + asunto)
        print("")
        print(texto)
        print("============================", flush=True)

    def responder(self, datos):
        respuesta = json.dumps(datos).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(respuesta)))
        self.end_headers()
        self.wfile.write(respuesta)

    def log_message(self, formato, *args):
        pass


print("Gmail falso escuchando en el puerto " + str(PUERTO), flush=True)
HTTPServer(("0.0.0.0", PUERTO), Manejador).serve_forever()
