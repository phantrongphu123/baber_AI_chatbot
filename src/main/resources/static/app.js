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
                    'Accept': 'application/json'
                },
                body: JSON.stringify({
                    clientId: clientId,
                    message: message,
                    imageUrl: imageUrl
                })
            });

            const textResponse = await response.text();
            let data;
            try {
                data = JSON.parse(textResponse);
            } catch (e) {
                console.error("Lỗi parse JSON. HTML trả về:", textResponse);
                throw new Error("Server không trả về chuẩn JSON. Backend Spring Boot đã chạy ở port 8080 chưa?");
            }
            
            hideTypingIndicator();
            
            if (response.ok) {
                // Backend returns JSON: { "response": "..." }
                appendMessage('ai', data.response || 'Không có phản hồi từ AI.');
            } else {
                appendMessage('ai', 'Lỗi: ' + (data.message || data.error || 'Không thể kết nối đến server.'), null, true);
            }

        } catch (error) {
            hideTypingIndicator();
            appendMessage('ai', 'Lỗi kết nối: ' + error.message, null, true);
        } finally {
            sendBtn.disabled = false;
            messageInput.focus();
        }
    });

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
