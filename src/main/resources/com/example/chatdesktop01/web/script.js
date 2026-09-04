const chatWindow = document.getElementById('chat-window');
const messageInput = document.getElementById('message-input');
const sendButton = document.getElementById('send-button');
const typingIndicator = document.getElementById('typing-indicator');
const themeToggle = document.getElementById('theme-toggle');
const themeDarkLink = document.getElementById('theme-dark');
const themeLightLink = document.getElementById('theme-light');
const introBlock = document.querySelector('.intro');

let isDarkTheme = true;
let waitingForResponse = false;
let introDismissed = false;

function dismissIntro() {
    if (introDismissed || !introBlock) return;
    introDismissed = true;
    introBlock.style.transition = 'opacity 0.3s ease, max-height 0.3s ease, margin 0.3s ease';
    introBlock.style.opacity = '0';
    introBlock.style.maxHeight = '0';
    introBlock.style.margin = '0';
    introBlock.style.overflow = 'hidden';
    setTimeout(() => introBlock.remove(), 320);
}

function scrollToBottom() {
    chatWindow.scrollTop = chatWindow.scrollHeight;
}

function appendMessage(text, sender) {
    const message = document.createElement('div');
    message.className = 'message ' + sender;

    const avatar = document.createElement('div');
    avatar.className = 'avatar';
    avatar.textContent = sender === 'user' ? '🙂' : '✦';

    const bubble = document.createElement('div');
    bubble.className = 'bubble';
    bubble.textContent = text == null ? '' : String(text);

    message.appendChild(avatar);
    message.appendChild(bubble);
    chatWindow.appendChild(message);
    scrollToBottom();
}

function setWaiting(waiting) {
    waitingForResponse = waiting;
    sendButton.disabled = waiting;
    typingIndicator.classList.toggle('hidden', !waiting);
    if (waiting) scrollToBottom();
}

function sendMessage() {
    const text = messageInput.value.trim();
    if (!text || waitingForResponse) return;

    dismissIntro();
    appendMessage(text, 'user');
    messageInput.value = '';
    autoResize();
    setWaiting(true);

    if (window.javaBridge) {
        try {
            window.javaBridge.sendMessage(text);
        } catch (err) {
            console.error('Erro ao chamar javaBridge:', err);
            setWaiting(false);
            appendMessage('Erro ao enviar mensagem: ' + (err && err.message ? err.message : err), 'error');
        }
    } else {
        setWaiting(false);
        appendMessage('Erro: a ponte com o Java (javaBridge) não está disponível.', 'error');
    }
}

window.receiveBotMessage = function (text) {
    setWaiting(false);
    appendMessage(text, 'bot');
};

window.showError = function (text) {
    setWaiting(false);
    appendMessage(text, 'error');
};

function autoResize() {
    messageInput.style.height = 'auto';
    messageInput.style.height = Math.min(messageInput.scrollHeight, 120) + 'px';
}

sendButton.addEventListener('click', sendMessage);
messageInput.addEventListener('input', autoResize);

messageInput.addEventListener('keydown', (event) => {
    const isEnter = event.key === 'Enter' || event.keyCode === 13 || event.which === 13;
    if (isEnter && !event.shiftKey) {
        event.preventDefault();
        event.stopPropagation();
        sendMessage();
    }
});

themeToggle.addEventListener('click', () => {
    isDarkTheme = !isDarkTheme;
    themeDarkLink.disabled = !isDarkTheme;
    themeLightLink.disabled = isDarkTheme;
    themeToggle.textContent = isDarkTheme ? '🌙' : '☀️';
});

messageInput.focus();