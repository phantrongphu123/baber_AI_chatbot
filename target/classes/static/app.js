document.addEventListener('DOMContentLoaded', () => {
    const chatForm = document.getElementById('chatForm');
    const messageInput = document.getElementById('messageInput');
    const clientIdInput = document.getElementById('clientId');
    const imageUrlInput = document.getElementById('imageUrl');
    const chatMessages = document.getElementById('chatMessages');
    const sendBtn = document.getElementById('sendBtn');
    const clearBtn = document.getElementById('clearBtn');

    // Create typing indicator element
    const typingIndicatorContainer = document.createElement('div');
    typingIndicatorContainer.className = 'message ai';
    typingIndicatorContainer.id = 'typingIndicator';
    typingIndicatorContainer.style.display = 'none';
    typingIndicatorContainer.innerHTML = `
        <div class="avatar"><i class="fa-solid fa-robot"></i></div>
        <div class="bubble" style="padding: 16px 20px;">
            <div class="typing-indicator" style="display: flex; gap: 6px;">
                <span></span><span></span><span></span>
            </div>
        </div>
    `;
    chatMessages.appendChild(typingIndicatorContainer);

    chatForm.addEventListener('submit', async (e) => {
        e.preventDefault();

        const message = messageInput.value.trim();
        const imageUrl = imageUrlInput.value.trim();
        const clientId = clientIdInput.value.trim();

        if (!message && !imageUrl) return;
        if (!clientId) {
            alert('Vui lòng nhập Client ID');
            clientIdInput.focus();
            return;
        }

        // Add user message to UI
        appendMessage('user', message, imageUrl);
        messageInput.value = '';
        imageUrlInput.value = ''; // Optionally clear image URL after send
        
        // Show typing indicator
        showTypingIndicator();
        sendBtn.disabled = true;

        try {
            let apiUrl = '/api/chat';
            // Tự động dùng domain tuyệt đối nếu đang mở file tĩnh hoặc dùng Live Server (không phải cổng 8080)
            if (window.location.protocol === 'file:' || ((window.location.hostname === '127.0.0.1' || window.location.hostname === 'localhost') && window.location.port !== '8080')) {
                apiUrl = 'http://localhost:8080/api/chat';
            }

            const response = await fetch(apiUrl, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'text/event-stream'
                },
                body: JSON.stringify({
                    clientId: clientId,
                    message: message,
                    imageUrl: imageUrl
                })
            });

            if (!response.ok) {
                const textResponse = await response.text();
                let errorMsg = textResponse;
                try {
                    const data = JSON.parse(textResponse);
                    errorMsg = data.message || data.error || textResponse;
                } catch (e) {}
                throw new Error(errorMsg || `HTTP ${response.status}`);
            }

            hideTypingIndicator();

            // Tạo bong bóng chat trống cho AI để hiển thị nội dung stream dần dần
            const aiMessageDiv = appendEmptyMessage('ai');
            const bubbleDiv = aiMessageDiv.querySelector('.bubble');
            let fullResponseText = "";

            const reader = response.body.getReader();
            const decoder = new TextDecoder("utf-8");
            let buffer = "";

            while (true) {
                const { value, done } = await reader.read();
                if (done) break;

                buffer += decoder.decode(value, { stream: true });
                let lines = buffer.split("\n");
                // Giữ lại phần dòng chưa hoàn chỉnh ở cuối
                buffer = lines.pop();

                for (const line of lines) {
                    const trimmed = line.trim();
                    if (!trimmed) continue;
                    if (trimmed.startsWith(":")) continue; // comment trong SSE

                    if (line.startsWith("data:")) {
                        let token = line.slice(5);
                        if (token.startsWith(" ")) {
                            token = token.slice(1);
                        }
                        
                        fullResponseText += token;
                        bubbleDiv.innerHTML = formatAiMessage(fullResponseText);
                        scrollToBottom();
                    }
                }
            }

            // Xử lý nốt phần dữ liệu còn lại trong buffer nếu có
            if (buffer) {
                if (buffer.startsWith("data:")) {
                    let token = buffer.slice(5);
                    if (token.startsWith(" ")) {
                        token = token.slice(1);
                    }
                    fullResponseText += token;
                    bubbleDiv.innerHTML = formatAiMessage(fullResponseText);
                    scrollToBottom();
                }
            }

            if (!fullResponseText) {
                bubbleDiv.innerHTML = 'Không có phản hồi từ AI.';
            }

        } catch (error) {
            hideTypingIndicator();
            appendMessage('ai', 'Lỗi: ' + error.message, null, true);
        } finally {
            sendBtn.disabled = false;
            messageInput.focus();
        }
    });

    function appendEmptyMessage(sender) {
        const messageDiv = document.createElement('div');
        messageDiv.className = `message ${sender}`;

        let avatarIcon = sender === 'user' ? 'fa-user' : 'fa-robot';

        messageDiv.innerHTML = `
            <div class="avatar"><i class="fa-solid ${avatarIcon}"></i></div>
            <div class="bubble"></div>
        `;

        chatMessages.insertBefore(messageDiv, typingIndicatorContainer);
        scrollToBottom();
        return messageDiv;
    }

    function formatAiMessage(text) {
        if (window.marked && typeof window.marked.parse === 'function') {
            return window.marked.parse(text);
        }
        return escapeHtml(text).replace(/\n/g, '<br>');
    }

    clearBtn.addEventListener('click', () => {
        // Xóa các message ngoại trừ message chào mừng đầu tiên và typing indicator
        const messages = Array.from(chatMessages.querySelectorAll('.message'));
        messages.forEach((msg, index) => {
            if (index > 0 && msg.id !== 'typingIndicator') {
                msg.remove();
            }
        });
        messageInput.focus();
    });

    function appendMessage(sender, text, imageUrl = null, isError = false) {
        const messageDiv = document.createElement('div');
        messageDiv.className = `message ${sender}`;

        let avatarIcon = sender === 'user' ? 'fa-user' : 'fa-robot';
        
        let contentHtml = '';
        if (imageUrl) {
            contentHtml += `<img src="${escapeHtml(imageUrl)}" class="image-preview" alt="Uploaded Image" onerror="this.style.display='none'"><br>`;
        }
        if (text) {
            // Convert newline chars to <br> for better formatting
            const formattedText = escapeHtml(text).replace(/\n/g, '<br>');
            contentHtml += `<span class="${isError ? 'error-text' : ''}">${formattedText}</span>`;
        }

        messageDiv.innerHTML = `
            <div class="avatar"><i class="fa-solid ${avatarIcon}"></i></div>
            <div class="bubble">${contentHtml}</div>
        `;

        chatMessages.insertBefore(messageDiv, typingIndicatorContainer);
        scrollToBottom();
    }

    function showTypingIndicator() {
        typingIndicatorContainer.style.display = 'flex';
        scrollToBottom();
    }

    function hideTypingIndicator() {
        typingIndicatorContainer.style.display = 'none';
    }

    function scrollToBottom() {
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    function escapeHtml(unsafe) {
        if (!unsafe) return '';
        return unsafe
             .replace(/&/g, "&amp;")
             .replace(/</g, "&lt;")
             .replace(/>/g, "&gt;")
             .replace(/"/g, "&quot;")
             .replace(/'/g, "&#039;");
    }
});
