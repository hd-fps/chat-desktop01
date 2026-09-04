package com.example.chatdesktop01.service;

import com.example.chatdesktop01.config.GroqConfig;
import com.example.chatdesktop01.model.ChatMessage;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class GroqService {

    public String enviarMensagem(
            List<ChatMessage> historico
    ) throws Exception {

        // Verifica a chave da API
        if (GroqConfig.API_KEY == null ||
                GroqConfig.API_KEY.isBlank()) {

            throw new IllegalStateException(
                    "Variável de ambiente GROQ_API_KEY não foi definida."
            );
        }

        // Cria um HttpClient novo a cada chamada.
        // Isso evita travamentos causados por conexões "keep-alive"
        // que antivírus/proxy corporativo às vezes derrubam de forma
        // silenciosa entre uma requisição e outra.
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(
                        Duration.ofSeconds(GroqConfig.CONNECT_TIMEOUT_SECONDS)
                )
                .build();

        // Cria o array de mensagens
        JSONArray mensagens = new JSONArray();

        for (ChatMessage mensagem : historico) {
            JSONObject jsonMensagem = new JSONObject();
            jsonMensagem.put("role", mensagem.getRole());
            jsonMensagem.put("content", mensagem.getContent());
            mensagens.put(jsonMensagem);
        }

        // Corpo da requisição
        JSONObject body = new JSONObject();
        body.put("model", GroqConfig.MODEL);
        body.put("messages", mensagens);
        body.put("temperature", 0.7);

        // Cria requisição HTTP
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GroqConfig.API_URL))
                .timeout(Duration.ofSeconds(GroqConfig.REQUEST_TIMEOUT_SECONDS))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + GroqConfig.API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        System.out.println("Enviando requisição para Groq...");

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("Resposta recebida. Status: " + response.statusCode());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException(
                    "Erro na API Groq (status "
                            + response.statusCode()
                            + "): "
                            + response.body()
            );
        }

        JSONObject jsonResposta = new JSONObject(response.body());

        if (!jsonResposta.has("choices") ||
                jsonResposta.getJSONArray("choices").isEmpty()) {

            throw new RuntimeException(
                    "A Groq não retornou nenhuma resposta válida."
            );
        }

        String resposta = jsonResposta
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content");

        if (resposta == null || resposta.isBlank()) {
            throw new RuntimeException("A Groq retornou uma resposta vazia.");
        }

        return resposta;
    }
}