package com.failproger.teleport.server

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
        .file-list { list-style: none; padding: 0; }
        .file-item { display: flex; justify-content: space-between; padding: 0.5rem; border-bottom: 1px solid #eee; }
        .file-item button { margin-left: 1rem; }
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
        <div id="statusFromPhone" class="status">Автообновление каждые 2 сек.</div>
    </div>

    <div class="section">
        <h2>💻 С ПК на телефон</h2>
        <textarea id="toPhone" rows="4" placeholder="Введите текст для отправки на телефон"></textarea>
        <button id="sendToPhoneBtn" onclick="sendToPhone()">Отправить на телефон</button>
        <div id="statusToPhone" class="status">Введите текст и нажмите кнопку.</div>
    </div>

    <div class="section">
        <h2>📁 Файлы с телефона</h2>
        <div id="fileListContainer">
            <ul id="fileList" class="file-list"><li>Загрузка...</li></ul>
        </div>
        <button onclick="refreshFileList()">Обновить список</button>
        <div id="fileStatus" class="status"></div>
    </div>

    <div class="section">
        <h2>📤 Загрузить файл на телефон</h2>
        <input type="file" id="fileInput">
        <button onclick="uploadFile()">Загрузить на телефон</button>
        <div id="uploadStatus" class="status"></div>
    </div>

    <script>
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
            if (!text) { alert('Нет текста'); return; }
            try {
                await navigator.clipboard.writeText(text);
                document.getElementById('statusFromPhone').textContent = '✅ Скопировано!';
            } catch (e) {
                alert('Ошибка: ' + e.message);
            }
        }

        async function sendToPhone() {
            const text = document.getElementById('toPhone').value;
            const status = document.getElementById('statusToPhone');
            if (!text.trim()) { status.textContent = '⚠️ Введите текст'; return; }
            status.textContent = 'Отправка...';
            try {
                const response = await fetch('/clipboard', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ text: text })
                });
                if (!response.ok) throw new Error(await response.text());
                status.textContent = '✅ Отправлено!';
                document.getElementById('toPhone').value = '';
            } catch (e) {
                status.textContent = '❌ Ошибка: ' + e.message;
            }
        }

        async function refreshFileList() {
            const list = document.getElementById('fileList');
            const status = document.getElementById('fileStatus');
            try {
                const response = await fetch('/files');
                if (!response.ok) throw new Error('Ошибка');
                const files = await response.json();
                if (files.length === 0) { list.innerHTML = '<li>Нет файлов</li>'; return; }
                let html = '';
                files.forEach(file => {
                    html += `<li class="file-item">
                        <span>${'$'}{file.name} (${'$'}{(file.size / 1024).toFixed(1)} KB)</span>
                        <span>
                            <button onclick="downloadFile('${'$'}{file.uuid}')">Скачать</button>
                            <button onclick="deleteFile('${'$'}{file.uuid}')">Удалить</button>
                        </span>
                    </li>`;
                });
                list.innerHTML = html;
                status.textContent = 'Обновлено ' + new Date().toLocaleTimeString();
            } catch (e) {
                status.textContent = 'Ошибка: ' + e.message;
            }
        }

        async function downloadFile(uuid) {
            const status = document.getElementById('fileStatus');
            status.textContent = 'Скачивание...';
            try {
                const response = await fetch(`/file/${'$'}{uuid}`);
                if (!response.ok) throw new Error('Ошибка');
                const blob = await response.blob();
                const url = URL.createObjectURL(blob);
                const a = document.createElement('a');
                a.href = url;
                a.download = `file_${'$'}{uuid}`;
                document.body.appendChild(a);
                a.click();
                document.body.removeChild(a);
                URL.revokeObjectURL(url);
                status.textContent = '✅ Скачано!';
            } catch (e) {
                status.textContent = '❌ Ошибка: ' + e.message;
            }
        }

        async function deleteFile(uuid) {
            if (!confirm('Удалить?')) return;
            const status = document.getElementById('fileStatus');
            try {
                const response = await fetch(`/file/${'$'}{uuid}`, { method: 'DELETE' });
                if (!response.ok) throw new Error('Ошибка');
                status.textContent = '✅ Удалено';
                refreshFileList();
            } catch (e) {
                status.textContent = '❌ Ошибка: ' + e.message;
            }
        }

        async function uploadFile() {
            const input = document.getElementById('fileInput');
            const status = document.getElementById('uploadStatus');
            const file = input.files[0];
            if (!file) { status.textContent = '⚠️ Выберите файл'; return; }
            const formData = new FormData();
            formData.append('file', file);
            status.textContent = 'Загрузка...';
            try {
                const response = await fetch('/upload', {
                    method: 'POST',
                    body: formData
                });
                if (!response.ok) throw new Error(await response.text());
                const result = await response.json();
                status.textContent = `✅ Загружено: ${'$'}{result.name}`;
                refreshFileList();
                input.value = '';
            } catch (e) {
                status.textContent = '❌ Ошибка: ' + e.message;
            }
        }

        window.onload = function() {
            startAutoUpdate();
            refreshFileList();
            setInterval(refreshFileList, 10000);
        };
    </script>
</body>
</html>
"""