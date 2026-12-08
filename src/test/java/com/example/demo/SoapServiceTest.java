package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SoapServiceTest {
    @LocalServerPort
    private int port;

    @Test
    void publieLeWsdlEtCreeUnCompte() throws Exception {
        URI endpoint = URI.create("http://localhost:" + port + "/ws");
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest wsdl = HttpRequest.newBuilder(URI.create(endpoint + "?wsdl")).build();
        HttpResponse<String> contrat = client.send(wsdl, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, contrat.statusCode(), contrat.body());
        assertTrue(contrat.body().contains("BanqueWS"), contrat.body());

        String enveloppe = """
                <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"
                               xmlns:ws="http://ws.demo.example.com/">
                    <soap:Body>
                        <ws:createCompte>
                            <solde>125.5</solde>
                            <type>COURANT</type>
                        </ws:createCompte>
                    </soap:Body>
                </soap:Envelope>
                """;
        HttpRequest requete = HttpRequest.newBuilder(endpoint)
                .header("Content-Type", "text/xml; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(enveloppe))
                .build();
        HttpResponse<String> reponse = client.send(requete, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, reponse.statusCode(), reponse.body());
        assertTrue(reponse.body().contains("<solde>125.5</solde>"), reponse.body());
    }
}
