package com.failproger.teleport.server

fun getHtmlPage(): String = $$"""
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=yes" />
  <title>Clipboard Bridge</title>
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css" />
  <style>
    /* ===== Variables ===== */
    :root {
      --bg-deep: #0B132B;
      --surface-glass: rgba(36, 42, 63, 0.55);
      --surface-glass-border: rgba(255, 255, 255, 0.06);
      --primary: #52709D;
      --primary-glow: rgba(82, 112, 157, 0.4);
      --secondary: #6CFFA0;
      --secondary-glow: rgba(108, 255, 160, 0.25);
      --text-primary: #F0F4FF;
      --text-secondary: rgba(240, 244, 255, 0.7);
      --text-muted: rgba(240, 244, 255, 0.4);
      --radius: 24px;
      --shadow-soft: 0 20px 60px rgba(0, 0, 0, 0.6);
      --shadow-glow: 0 0 40px rgba(82, 112, 157, 0.15);
      --font: -apple-system, BlinkMacSystemFont, "SF Pro Display", "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
    }

    /* ===== Reset & Base ===== */
    * {
      margin: 0;
      padding: 0;
      box-sizing: border-box;
    }

    html, body {
      height: 100%;
      font-family: var(--font);
      background: var(--bg-deep);
      color: var(--text-primary);
      overflow-x: hidden;
    }

    body {
      padding: 24px 16px;
      display: flex;
      justify-content: center;
      align-items: flex-start;
      min-height: 100vh;
      position: relative;
    }

    /* ===== Animated Background Waves ===== */
    .waves-container {
      position: fixed;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      pointer-events: none;
      z-index: 0;
      overflow: hidden;
    }
    .wave {
      position: absolute;
      border: 2px solid rgba(108, 255, 160, 0.10);
      border-radius: 50%;
      left: 50%;
      top: 5%;
      transform: translateX(-50%);
      animation: waveExpand 10s ease-in-out infinite;
    }
    .wave:nth-child(1) { animation-delay: 0s; width: 0; height: 0; }
    .wave:nth-child(2) { animation-delay: 1.6s; }
    .wave:nth-child(3) { animation-delay: 3.2s; }
    .wave:nth-child(4) { animation-delay: 4.8s; }
    .wave:nth-child(5) { animation-delay: 6.4s; }
    .wave:nth-child(6) { animation-delay: 8.0s; }

    @keyframes waveExpand {
      0% { width: 0; height: 0; opacity: 0.6; }
      100% { width: 120vw; height: 120vw; opacity: 0; }
    }

    /* ===== Glow orbs ===== */
    .bg-glow {
      position: fixed;
      border-radius: 50%;
      filter: blur(120px);
      opacity: 0.15;
      pointer-events: none;
      z-index: 0;
    }
    .bg-glow.g1 {
      width: 600px;
      height: 600px;
      background: var(--primary);
      top: -20%;
      right: -10%;
    }
    .bg-glow.g2 {
      width: 400px;
      height: 400px;
      background: var(--secondary);
      bottom: -20%;
      left: -10%;
      opacity: 0.08;
    }
    .bg-glow.g3 {
      width: 300px;
      height: 300px;
      background: #8B5CF6;
      top: 40%;
      left: 50%;
      transform: translateX(-50%);
      opacity: 0.06;
    }

    /* ===== Glass Card ===== */
    .glass {
      background: var(--surface-glass);
      backdrop-filter: blur(24px) saturate(1.2);
      -webkit-backdrop-filter: blur(24px) saturate(1.2);
      border: 1px solid var(--surface-glass-border);
      border-radius: var(--radius);
      box-shadow: var(--shadow-soft), var(--shadow-glow);
      padding: 28px 24px;
      margin-bottom: 24px;
      transition: transform 0.3s ease, box-shadow 0.3s ease;
    }
    .glass:hover {
      box-shadow: var(--shadow-soft), 0 0 60px rgba(82, 112, 157, 0.2);
    }

    /* ===== Main Container ===== */
    .app-container {
      position: relative;
      z-index: 1;
      max-width: 860px;
      width: 100%;
    }

    /* ===== Header ===== */
    .header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      flex-wrap: wrap;
      margin-bottom: 28px;
      gap: 12px;
    }
    .header h1 {
      font-size: clamp(2rem, 6vw, 3rem);
      font-weight: 700;
      letter-spacing: -0.02em;
      background: linear-gradient(135deg, var(--secondary), var(--primary));
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      display: flex;
      align-items: center;
      gap: 12px;
    }
    .header h1 i {
      background: none;
      -webkit-text-fill-color: initial;
      color: var(--secondary);
    }
    .status-badge {
      background: rgba(108, 255, 160, 0.12);
      padding: 6px 18px;
      border-radius: 60px;
      font-size: 0.9rem;
      color: var(--secondary);
      border: 1px solid rgba(108, 255, 160, 0.2);
      display: inline-flex;
      align-items: center;
      gap: 8px;
      white-space: nowrap;
    }
    .status-badge .dot {
      display: inline-block;
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: var(--secondary);
      animation: pulse 1.8s infinite;
    }
    @keyframes pulse {
      0% { opacity: 0.3; transform: scale(0.9); }
      50% { opacity: 1; transform: scale(1.2); }
      100% { opacity: 0.3; transform: scale(0.9); }
    }

    /* ===== Section Headers ===== */
    .section-title {
      font-size: 1.3rem;
      font-weight: 600;
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 18px;
      color: var(--text-primary);
    }
    .section-title .icon {
      font-size: 1.6rem;
      color: var(--secondary);
    }

    /* ===== Form Elements ===== */
    textarea, input[type="file"] {
      width: 100%;
      padding: 14px 18px;
      border-radius: 16px;
      border: 1px solid rgba(255,255,255,0.06);
      background: rgba(255,255,255,0.03);
      color: var(--text-primary);
      font-size: 1rem;
      font-family: inherit;
      transition: border 0.3s, box-shadow 0.3s;
      resize: vertical;
    }
    textarea:focus, input[type="file"]:focus {
      outline: none;
      border-color: var(--secondary);
      box-shadow: 0 0 0 3px rgba(108, 255, 160, 0.15);
    }
    textarea::placeholder {
      color: var(--text-muted);
    }
    textarea[readonly] {
      background: rgba(255,255,255,0.02);
      cursor: default;
      opacity: 0.8;
    }

    .file-input-wrapper {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
      align-items: center;
    }
    .file-input-wrapper input[type="file"] {
      flex: 1;
      padding: 10px 14px;
      border: 1px dashed var(--surface-glass-border);
      background: rgba(255,255,255,0.02);
    }
    .file-input-wrapper input[type="file"]::-webkit-file-upload-button {
      background: var(--primary);
      border: none;
      color: white;
      padding: 6px 20px;
      border-radius: 40px;
      font-weight: 500;
      cursor: pointer;
      transition: background 0.2s;
    }
    .file-input-wrapper input[type="file"]::-webkit-file-upload-button:hover {
      background: #3d5a7d;
    }

    /* ===== Buttons ===== */
    .btn {
      padding: 10px 28px;
      border: none;
      border-radius: 60px;
      font-weight: 600;
      font-size: 0.95rem;
      cursor: pointer;
      transition: all 0.25s ease;
      display: inline-flex;
      align-items: center;
      gap: 8px;
      background: var(--primary);
      color: white;
      border: 1px solid transparent;
      white-space: nowrap;
      text-decoration: none;
      justify-content: center;
    }
    .btn:hover {
      transform: translateY(-2px);
      filter: brightness(1.1);
      box-shadow: 0 8px 24px rgba(82, 112, 157, 0.25);
    }
    .btn:active {
      transform: scale(0.97);
    }
    .btn-secondary {
      background: transparent;
      border-color: rgba(255,255,255,0.08);
      color: var(--text-secondary);
    }
    .btn-secondary:hover {
      background: rgba(255,255,255,0.04);
      border-color: rgba(255,255,255,0.15);
      color: var(--text-primary);
    }
    .btn-accent {
      background: var(--secondary);
      color: var(--bg-deep);
    }
    .btn-accent:hover {
      background: #5ce894;
    }
    .btn-danger {
      background: #d32f2f;
      color: white;
    }
    .btn-danger:hover {
      background: #b71c1c;
    }
    .btn-sm {
      padding: 6px 16px;
      font-size: 0.8rem;
    }

    .btn-group {
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
      margin-top: 14px;
    }

    .status-text {
      margin-top: 10px;
      font-size: 0.9rem;
      color: var(--text-secondary);
      display: flex;
      align-items: center;
      gap: 8px;
    }
    .status-text .dot {
      display: inline-block;
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: var(--secondary);
      animation: pulse 1.8s infinite;
    }

    /* ===== QR Reader ===== */
    #qr-reader {
      width: 100%;
      max-width: 400px;
      margin: 0 auto 12px;
      border-radius: 16px;
      overflow: hidden;
      background: rgba(0,0,0,0.3);
      border: 1px solid var(--surface-glass-border);
    }
    #qr-reader video {
      width: 100%;
      height: auto;
      display: block;
    }
    .qr-result {
      margin-top: 14px;
      padding: 14px 18px;
      background: rgba(255,255,255,0.03);
      border-radius: 16px;
      border: 1px solid var(--surface-glass-border);
      word-break: break-all;
      font-size: 0.95rem;
      color: var(--text-primary);
      display: none;
    }
    .qr-result.show {
      display: block;
    }
    .qr-result .label {
      color: var(--text-secondary);
      font-size: 0.85rem;
      margin-bottom: 4px;
    }

    /* ===== File List ===== */
    .file-list {
      list-style: none;
      padding: 0;
      margin: 0;
      max-height: 320px;
      overflow-y: auto;
    }
    .file-list li {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px solid var(--surface-glass-border);
      flex-wrap: wrap;
      gap: 8px;
    }
    .file-list li:last-child {
      border-bottom: none;
    }
    .file-info {
      display: flex;
      align-items: center;
      gap: 12px;
      flex: 1;
      min-width: 120px;
    }
    .file-name {
      font-weight: 500;
      word-break: break-word;
    }
    .file-size {
      font-size: 0.85rem;
      color: var(--text-secondary);
      white-space: nowrap;
    }
    .file-actions {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
    }

    .empty-message {
      color: var(--text-muted);
      text-align: center;
      padding: 20px 0;
      font-style: italic;
    }

    /* ===== Scrollbar ===== */
    .file-list::-webkit-scrollbar {
      width: 5px;
    }
    .file-list::-webkit-scrollbar-track {
      background: rgba(255,255,255,0.03);
      border-radius: 10px;
    }
    .file-list::-webkit-scrollbar-thumb {
      background: var(--primary);
      border-radius: 10px;
    }

    /* ===== Responsive ===== */
    @media (max-width: 768px) {
      body { padding: 16px 12px; }
      .glass { padding: 20px 16px; }
      .header h1 { font-size: 1.8rem; }
      .section-title { font-size: 1.1rem; }
      .btn { font-size: 0.85rem; padding: 8px 20px; }
      .btn-group { flex-direction: column; }
      .btn-group .btn { width: 100%; justify-content: center; }
      .file-input-wrapper { flex-direction: column; }
      .file-input-wrapper input[type="file"] { width: 100%; }
      .file-list li { flex-direction: column; align-items: stretch; }
      .file-actions { justify-content: flex-end; }
      textarea { font-size: 0.9rem; padding: 12px 14px; }
      #qr-reader { max-width: 100%; }
      .status-text { font-size: 0.8rem; }
    }

    @media (max-width: 480px) {
      .glass { padding: 16px 12px; }
      .header h1 { font-size: 1.4rem; }
      .section-title { font-size: 1rem; }
    }
  </style>
</head>
<body>

  <!-- ===== Background ===== -->
  <div class="waves-container">
    <div class="wave"></div>
    <div class="wave"></div>
    <div class="wave"></div>
    <div class="wave"></div>
    <div class="wave"></div>
    <div class="wave"></div>
  </div>
  <div class="bg-glow g1"></div>
  <div class="bg-glow g2"></div>
  <div class="bg-glow g3"></div>

  <!-- ===== Main App ===== -->
  <div class="app-container">

    <!-- Header -->
    <div class="header">
      <h1><i class="fas fa-clipboard-list"></i> Clipboard Bridge</h1>
      <span class="status-badge"><span class="dot"></span> Активен</span>
    </div>

    <!-- ===== QR SCANNER ===== -->
    <div class="glass">
      <div class="section-title">
        <span class="icon"><i class="fas fa-qrcode"></i></span>
        Сканировать QR‑код
      </div>
      <div id="qr-reader"></div>
      <div class="btn-group" style="justify-content: center;">
        <button id="scanBtn" class="btn btn-accent"><i class="fas fa-play"></i> Сканировать</button>
        <button id="stopBtn" class="btn btn-secondary" style="display: none;"><i class="fas fa-stop"></i> Остановить</button>
      </div>
      <div id="qrResult" class="qr-result">
        <div class="label"><i class="fas fa-check-circle" style="color:var(--secondary);"></i> Распознано:</div>
        <div id="qrDecodedText"></div>
      </div>
      <div class="btn-group" style="justify-content: center; margin-top: 4px;">
        <button id="copyQrBtn" class="btn btn-secondary" style="display: none;"><i class="fas fa-copy"></i> Скопировать в буфер</button>
      </div>
      <div class="status-text" id="qrStatus"><span class="dot"></span> Нажмите «Сканировать» для запуска камеры</div>
    </div>

    <!-- ===== FROM PHONE TO PC ===== -->
    <div class="glass">
      <div class="section-title">
        <span class="icon"><i class="fas fa-phone-alt"></i></span>
        С телефона на ПК
      </div>
      <textarea id="fromPhone" rows="4" readonly placeholder="Здесь будет текст с телефона"></textarea>
      <div class="btn-group">
        <button class="btn btn-accent" onclick="copyToPc()"><i class="fas fa-copy"></i> Вставить в буфер ПК</button>
      </div>
      <div class="status-text" id="statusFromPhone"><span class="dot"></span> Автообновление</div>
    </div>

    <!-- ===== FROM PC TO PHONE ===== -->
    <div class="glass">
      <div class="section-title">
        <span class="icon"><i class="fas fa-desktop"></i></span>
        С ПК на телефон
      </div>
      <textarea id="toPhone" rows="3" placeholder="Введите текст для отправки на телефон"></textarea>
      <div class="btn-group">
        <button class="btn btn-primary" onclick="sendToPhone()"><i class="fas fa-paper-plane"></i> Отправить на телефон</button>
      </div>
      <div class="status-text" id="statusToPhone">Введите текст и нажмите кнопку.</div>
    </div>

    <!-- ===== FILES FROM PHONE ===== -->
    <div class="glass">
      <div class="section-title">
        <span class="icon"><i class="fas fa-folder-open"></i></span>
        Файлы с телефона
      </div>
      <div id="fileListContainer">
        <ul class="file-list" id="fileList"><li class="empty-message">Загрузка...</li></ul>
      </div>
      <div class="btn-group">
        <button class="btn btn-secondary" onclick="refreshFileList()"><i class="fas fa-sync"></i> Обновить список</button>
      </div>
      <div class="status-text" id="fileStatus"></div>
    </div>

    <!-- ===== UPLOAD FILE TO PHONE ===== -->
    <div class="glass">
      <div class="section-title">
        <span class="icon"><i class="fas fa-upload"></i></span>
        Загрузить файл на телефон
      </div>
      <div class="file-input-wrapper">
        <input type="file" id="fileInput">
        <button class="btn btn-primary" onclick="uploadFile()"><i class="fas fa-arrow-up"></i> Загрузить</button>
      </div>
      <div class="status-text" id="uploadStatus"></div>
    </div>

  </div>

  <!-- ===== QR Library ===== -->
  <script src="https://unpkg.com/html5-qrcode@2.3.8/html5-qrcode.min.js"></script>

  <script>
    // ================================================================
    //  QR SCANNER
    // ================================================================
    let html5QrCode = null;
    let isScanning = false;
    let lastDecodedText = '';

    const qrReader = document.getElementById('qr-reader');
    const scanBtn = document.getElementById('scanBtn');
    const stopBtn = document.getElementById('stopBtn');
    const qrResult = document.getElementById('qrResult');
    const qrDecodedText = document.getElementById('qrDecodedText');
    const copyQrBtn = document.getElementById('copyQrBtn');
    const qrStatus = document.getElementById('qrStatus');

    function startScanner() {
      if (isScanning) return;

      if (html5QrCode) {
        html5QrCode.stop().then(() => html5QrCode.clear()).catch(() => {});
        html5QrCode = null;
      }

      html5QrCode = new Html5Qrcode("qr-reader");
      const config = { fps: 10, qrbox: { width: 250, height: 250 }, aspectRatio: 1.0 };

      html5QrCode.start({ facingMode: "environment" }, config, onScanSuccess, onScanError)
        .then(() => {
          isScanning = true;
          scanBtn.style.display = 'none';
          stopBtn.style.display = 'inline-flex';
          qrStatus.innerHTML = '📷 Камера активна, сканирую...';
          qrResult.classList.remove('show');
          copyQrBtn.style.display = 'none';
        })
        .catch(err => {
          qrStatus.innerHTML = '❌ Ошибка доступа к камере: ' + err;
          scanBtn.style.display = 'inline-flex';
          stopBtn.style.display = 'none';
          isScanning = false;
        });
    }

    function stopScanner() {
      if (html5QrCode && isScanning) {
        html5QrCode.stop().then(() => {
          html5QrCode.clear();
          isScanning = false;
          scanBtn.style.display = 'inline-flex';
          stopBtn.style.display = 'none';
          qrStatus.innerHTML = '⏹ Сканирование остановлено';
        }).catch(() => {});
      } else {
        scanBtn.style.display = 'inline-flex';
        stopBtn.style.display = 'none';
        isScanning = false;
      }
    }

    function onScanSuccess(decodedText) {
      stopScanner();
      lastDecodedText = decodedText;
      qrDecodedText.textContent = decodedText;
      qrResult.classList.add('show');
      copyQrBtn.style.display = 'inline-flex';
      qrStatus.innerHTML = '✅ QR распознан!';
      copyQrBtn.onclick = () => copyToClipboardQr(decodedText);
    }

    function onScanError(error) { /* ignore */ }

    function copyToClipboardQr(text) {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text)
          .then(() => {
            qrStatus.innerHTML = '✅ Скопировано в буфер ПК!';
            copyQrBtn.textContent = '✅ Скопировано!';
            copyQrBtn.disabled = true;
          })
          .catch(() => fallbackCopyQr(text));
      } else {
        fallbackCopyQr(text);
      }
    }

    function fallbackCopyQr(text) {
      const ta = document.createElement('textarea');
      ta.value = text;
      ta.style.position = 'fixed';
      ta.style.opacity = '0';
      ta.style.left = '-9999px';
      ta.style.top = '-9999px';
      document.body.appendChild(ta);
      ta.focus();
      ta.select();
      try {
        if (document.execCommand('copy')) {
          qrStatus.innerHTML = '✅ Скопировано в буфер ПК!';
          copyQrBtn.textContent = '✅ Скопировано!';
          copyQrBtn.disabled = true;
        } else {
          qrStatus.innerHTML = '⚠️ Не удалось скопировать, скопируйте вручную';
        }
      } catch (e) {
        qrStatus.innerHTML = '❌ Ошибка копирования: ' + e.message;
      }
      document.body.removeChild(ta);
    }

    scanBtn.addEventListener('click', startScanner);
    stopBtn.addEventListener('click', stopScanner);

    // ================================================================
    //  CLIPBOARD SYNC
    // ================================================================
    async function fetchClipboard() {
      const ta = document.getElementById('fromPhone');
      try {
        const res = await fetch('/clipboard');
        if (!res.ok) throw new Error();
        ta.value = await res.text();
      } catch (e) { /* ignore */ }
    }
    setInterval(fetchClipboard, 2000);
    fetchClipboard();

    function copyToPc() {
      const text = document.getElementById('fromPhone').value;
      const status = document.getElementById('statusFromPhone');
      if (!text) { status.innerHTML = '⚠️ Нет текста для копирования'; return; }

      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text)
          .then(() => status.innerHTML = '✅ Скопировано в буфер ПК!')
          .catch(() => fallbackCopy(text, status));
      } else {
        fallbackCopy(text, status);
      }
    }

    function fallbackCopy(text, status) {
      const ta = document.createElement('textarea');
      ta.value = text;
      ta.style.position = 'fixed';
      ta.style.opacity = '0';
      ta.style.left = '-9999px';
      ta.style.top = '-9999px';
      document.body.appendChild(ta);
      ta.focus();
      ta.select();
      try {
        if (document.execCommand('copy')) {
          status.innerHTML = '✅ Скопировано в буфер ПК!';
        } else {
          status.innerHTML = '⚠️ Не удалось скопировать, скопируйте вручную';
        }
      } catch (e) {
        status.innerHTML = '❌ Ошибка копирования: ' + e.message;
      }
      document.body.removeChild(ta);
    }

    // ================================================================
    //  SEND TO PHONE
    // ================================================================
    async function sendToPhone() {
      const text = document.getElementById('toPhone').value;
      const status = document.getElementById('statusToPhone');
      if (!text.trim()) { status.innerHTML = '⚠️ Введите текст'; return; }
      status.innerHTML = '⏳ Отправка...';
      try {
        const res = await fetch('/clipboard', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ text })
        });
        if (!res.ok) throw new Error(await res.text());
        status.innerHTML = '✅ Отправлено на телефон!';
        document.getElementById('toPhone').value = '';
      } catch (e) {
        status.innerHTML = '❌ Ошибка: ' + e.message;
      }
    }

    // ================================================================
    //  FILES
    // ================================================================
    async function refreshFileList() {
      const list = document.getElementById('fileList');
      const status = document.getElementById('fileStatus');
      status.innerHTML = '⏳ Загрузка...';
      try {
        const res = await fetch('/files');
        if (!res.ok) throw new Error();
        const files = await res.json();
        if (files.length === 0) {
          list.innerHTML = '<li class="empty-message">Нет файлов</li>';
          status.innerHTML = '📭 Пусто';
          return;
        }
        let html = '';
        files.forEach(file => {
          const sizeKB = (file.size / 1024).toFixed(1);
          const name = escapeHtml(file.name);
          const uuid = file.uuid;
          html += `<li>
            <div class="file-info">
              <span class="file-name">${name}</span>
              <span class="file-size">${sizeKB} KB</span>
            </div>
            <div class="file-actions">
              <button class="btn btn-sm btn-secondary" data-uuid="${uuid}" data-filename="${escapeAttr(file.name)}" onclick="downloadFile(this)"><i class="fas fa-download"></i> Скачать</button>
              <button class="btn btn-sm btn-danger" onclick="deleteFile('${uuid}')"><i class="fas fa-trash-alt"></i> Удалить</button>
            </div>
          </li>`;
        });
        list.innerHTML = html;
        status.innerHTML = '✅ Обновлено ' + new Date().toLocaleTimeString();
      } catch (e) {
        status.innerHTML = '❌ Ошибка: ' + e.message;
      }
    }

    function escapeHtml(text) {
      const d = document.createElement('div');
      d.textContent = text;
      return d.innerHTML;
    }
    function escapeAttr(text) {
      return text.replace(/&/g, '&amp;').replace(/"/g, '&quot;').replace(/'/g, '&#39;');
    }

    async function downloadFile(btn) {
      const uuid = btn.dataset.uuid;
      const filename = btn.dataset.filename;
      const status = document.getElementById('fileStatus');
      status.innerHTML = '⏳ Скачивание...';
      try {
        const res = await fetch(`/file/${uuid}`);
        if (!res.ok) throw new Error();
        const blob = await res.blob();
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = filename || `file_${uuid}`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        URL.revokeObjectURL(url);
        status.innerHTML = '✅ Скачано!';
      } catch (e) {
        status.innerHTML = '❌ Ошибка: ' + e.message;
      }
    }

    async function deleteFile(uuid) {
      if (!confirm('Удалить файл?')) return;
      const status = document.getElementById('fileStatus');
      try {
        const res = await fetch(`/file/${uuid}`, { method: 'DELETE' });
        if (!res.ok) throw new Error();
        status.innerHTML = '✅ Удалено';
        refreshFileList();
      } catch (e) {
        status.innerHTML = '❌ Ошибка: ' + e.message;
      }
    }

    async function uploadFile() {
      const input = document.getElementById('fileInput');
      const status = document.getElementById('uploadStatus');
      const file = input.files[0];
      if (!file) { status.innerHTML = '⚠️ Выберите файл'; return; }

      const reader = new FileReader();
      reader.onload = async function(e) {
        const base64 = e.target.result.split(',')[1];
        status.innerHTML = '⏳ Загрузка...';
        try {
          const res = await fetch('/upload', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name: file.name, data: base64 })
          });
          if (!res.ok) throw new Error(await res.text());
          const result = await res.json();
          status.innerHTML = `✅ Загружено: ${escapeHtml(result.name)}`;
          refreshFileList();
          input.value = '';
        } catch (e) {
          status.innerHTML = '❌ Ошибка: ' + e.message;
        }
      };
      reader.onerror = () => status.innerHTML = '❌ Ошибка чтения файла';
      reader.readAsDataURL(file);
    }

    // ================================================================
    //  INIT
    // ================================================================
    window.onload = function() {
      refreshFileList();
      setInterval(refreshFileList, 10000);
    };
  </script>
</body>
</html>
"""