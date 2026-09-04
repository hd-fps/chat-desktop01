package com.example.chatdesktop01.config;

public class GroqConfig {

    // A chave NÃO fica fixa no código.
    // Antes de rodar, defina a variável de ambiente GROQ_API_KEY:
    //   Windows (PowerShell): $env:GROQ_API_KEY="sua_chave_aqui"
    //   Windows (cmd):        set GROQ_API_KEY=sua_chave_aqui
    //   Linux/Mac:            export GROQ_API_KEY="sua_chave_aqui"
    //
    // Se estiver rodando pela IntelliJ, configure em:
    // Run > Edit Configurations > Environment variables > GROQ_API_KEY=sua_chave
    public static final String API_KEY = System.getenv("GROQ_API_KEY");

    public static final String API_URL =
            "https://api.groq.com/openai/v1/chat/completions";

    // llama-3.3-70b-versatile foi descontinuado pela Groq em 2026.
    // Modelo recomendado atual:
    public static final String MODEL =
            "openai/gpt-oss-120b";

    public static final int CONNECT_TIMEOUT_SECONDS = 15;
    public static final int REQUEST_TIMEOUT_SECONDS = 60;

    private GroqConfig() {
    }
}