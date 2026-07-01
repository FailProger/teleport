package com.failproger.teleport

fun getHtmlPage(): String = """
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Clipboard Bridge</title>
    <style>
        body { font-family: sans-serif; max-width: 800px; margin: 2rem auto; padding: 0 1rem; }
        textarea { width: 100%; padding: 0.5rem; font-size: 1rem; }
        button { padding: 0.5rem 1rem; font-size: 1rem; margin-top: 0.5rem; cursor: pointer; }
        .section { margin-top: 2rem; border-top: 1px solid #ddd; padding-top: 1rem; }
        .status { margin-top: 0.5rem; color: #555; font-size: 0.9rem; }
        .flex { display: flex; gap: 1rem; align-items: center; flex-wrap: wrap; }
        .error { color: #d32f2f; }
        .success { color: #388e3c; }
    </style>
</head>
<body>
    <h1>📋 Clipboard Bridge</h1>

    <div class="section">
        <h2>📱 С телефона на ПК</h2>
        <textarea id="fromPhone" rows="4" placeholder="Здесь будет текст с телефона" readonly></textarea>
        <div class="flex">
            <button id="fetchBtn" onclick="fetchClipboard()">Получить текст сейчас</button>
            <button id="copyToPcBtn" onclick="copyToPc()">📋 Вставить в буфер ПК</button>
        </div>
        <div id="statusFromPhone" class="status">Автообновление каждые 2 сек. Нажмите кнопку для ручного обновления.</div>
    </div>

    <div class="section">
        <h2>💻 С ПК на телефон</h2>
        <textarea id="toPhone" rows="4" placeholder="Введите текст для отправки на телефон"></textarea>
        <button id="sendToPhoneBtn" onclick="sendToPhone()">Отправить на телефон</button>
        <div id="statusToPhone" class="status">Введите текст и нажмите кнопку.</div>
    </div>

    <script>
        // --- Автообновление ---
        let autoUpdateInterval = null;

        async function fetchClipboard() {
            const status = document.getElementById('statusFromPhone');
            const textArea = document.getElementById('fromPhone');
            status.textContent = 'Запрос...';
            try {
                const response = await fetch('/clipboard');
                if (!response.ok) throw new Error('Ошибка сервера');
                const text = await response.text();
                textArea.value = text;
                status.textContent = 'Обновлено ' + new Date().toLocaleTimeString();
            } catch (e) {
                status.textContent = 'Ошибка: ' + e.message;
            }
        }

        function startAutoUpdate() {
            if (autoUpdateInterval) clearInterval(autoUpdateInterval);
            autoUpdateInterval = setInterval(fetchClipboard, 2000);
            fetchClipboard();
        }

        async function copyToPc() {
            const text = document.getElementById('fromPhone').value;
            if (!text) {
                alert('Нет текста для копирования');
                return;
            }
            try {
                if (navigator.clipboard && navigator.clipboard.writeText) {
                    await navigator.clipboard.writeText(text);
                    document.getElementById('statusFromPhone').textContent = '✅ Скопировано в буфер ПК!';
                } else {
                    // Fallback через execCommand
                    const textArea = document.getElementById('fromPhone');
                    textArea.select();
                    textArea.setSelectionRange(0, 99999);
                    const success = document.execCommand('copy');
                    if (success) {
                        document.getElementById('statusFromPhone').textContent = '✅ Скопировано (через execCommand)';
                    } else {
                        document.getElementById('statusFromPhone').textContent = '⚠️ Выделите текст и нажмите Ctrl+C';
                    }
                }
            } catch (e) {
                document.getElementById('statusFromPhone').textContent = '⚠️ Ошибка: ' + e.message + '. Выделите текст и скопируйте вручную.';
            }
        }

        // --- Отправка на телефон ---
        async function sendToPhone() {
            const text = document.getElementById('toPhone').value;
            const status = document.getElementById('statusToPhone');
            if (!text.trim()) {
                status.textContent = '⚠️ Введите текст';
                return;
            }
            status.textContent = 'Отправка...';
            try {
                const response = await fetch('/clipboard', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ text: text })
                });
                if (!response.ok) {
                    const err = await response.text();
                    throw new Error(err);
                }
                status.textContent = '✅ Отправлено на телефон!';
                document.getElementById('toPhone').value = '';
            } catch (e) {
                status.textContent = '❌ Ошибка: ' + e.message;
            }
        }

        window.onload = startAutoUpdate;
    </script>
</body>
</html>
"""