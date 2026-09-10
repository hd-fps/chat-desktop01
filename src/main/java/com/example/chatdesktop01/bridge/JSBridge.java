package com.example.chatdesktop01.bridge;

public class JSBridge {

    public interface Listener {
        void onUserMessage(String message);
        void onNewConversation();
    }

    private final Listener listener;

    public JSBridge(Listener listener) {
        this.listener = listener;
    }

    public void sendMessage(String message) {
        System.out.println("[Nébula] javaBridge.sendMessage() chamado pelo JS.");
        if (message == null || message.isBlank()) {
            return;
        }
        listener.onUserMessage(message);
    }

    public void newConversation() {
        System.out.println("[Nébula] javaBridge.newConversation() chamado pelo JS.");
        listener.onNewConversation();
    }
}