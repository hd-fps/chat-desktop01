package com.example.chatdesktop01.controller;

import com.example.chatdesktop01.bridge.JSBridge;
import com.example.chatdesktop01.model.ChatMessage;
import com.example.chatdesktop01.service.GroqService;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class ChatController implements JSBridge.Listener {


    @FXML
    private WebView webView;

    private final GroqService groqService = new GroqService();
    private final List<ChatMessage> historico = new ArrayList<>();

    @FXML
    public void initialize() {
        historico.add(new ChatMessage(
                "system",
                "Você é a Nébula, uma assistente de IA amigável, direta e prestativa. Responda em português do Brasil."
        ));

        WebEngine engine = webView.getEngine();
        engine.setJavaScriptEnabled(true);

        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaBridge", new JSBridge(this));
            } else if (newState == Worker.State.FAILED) {
                System.err.println("Falha ao carregar a página do chat no WebView.");
            }
        });

        engine.load(getClass().getResource("/com/example/chatdesktop01/web/index.html").toExternalForm());
    }

    @Override
    public void onUserMessage(String message) {
        historico.add(new ChatMessage("user", message));

        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        return groqService.enviarMensagem(historico);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .orTimeout(30, TimeUnit.SECONDS)
                .whenComplete((resposta, erro) -> Platform.runLater(() -> {
                    try {
                        if (erro != null) {
                            Throwable raiz = causaRaiz(erro);
                            raiz.printStackTrace();
                            String msg = raiz.getMessage() != null
                                    ? raiz.getMessage()
                                    : raiz.getClass().getSimpleName();
                            chamarJS("showError", "Erro: " + msg);
                        } else {
                            historico.add(new ChatMessage("assistant", resposta));
                            chamarJS("receiveBotMessage", resposta);
                        }
                    } catch (Exception e) {
                        // Isso aqui é o que provavelmente está sumindo hoje.
                        // Se o chamarJS falhar, agora você VAI ver o erro.
                        System.err.println("[Nébula] Falha ao repassar resposta pro JS:");
                        e.printStackTrace();
                    }
                }));
    }

    private Throwable causaRaiz(Throwable t) {
        Throwable atual = t;
        while (atual.getCause() != null && atual.getCause() != atual) {
            atual = atual.getCause();
        }
        return atual;
    }

    private void chamarJS(String funcao, String argumento) {
        JSObject window = (JSObject) webView.getEngine().executeScript("window");
        // Reforça a ligação — o WebView às vezes "esquece" esse membro
        window.setMember("javaBridge", new JSBridge(this));
        window.call(funcao, argumento);
    }
}