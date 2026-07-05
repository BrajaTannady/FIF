const API = 'http://localhost:8080';
let authToken = null;

function showTab(tabId) {
  document.querySelectorAll('.tab-content').forEach(t => t.classList.remove('active'));
  document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
  document.getElementById(tabId).classList.add('active');
  event.target.classList.add('active');
}

async function loginVulnerable() {
  const username = document.getElementById('vuln-username').value;
  const password = document.getElementById('vuln-password').value;
  const el = document.getElementById('vuln-response');
  el.textContent = '⏳ Mengirim request...';
  try {
    const res = await fetch(`${API}/api/auth/login/vulnerable`, { method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({username, password}) });
    const data = await res.json();
    if (data.token) { authToken = data.token; updateUserInfo(data.username + ' (VULNERABLE login)'); }
    el.textContent = `HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color = res.ok ? '#68d391' : '#fc8181';
    if (data.nik) showToast('⚠️ NIK terekspos! (A04 Cryptographic Failure)');
    if (res.ok && username.includes("'")) showToast('🚨 SQL INJECTION BERHASIL! Login tanpa password!');
  } catch(e) { el.textContent = `Error: ${e.message}\n\nPastikan backend jalan di port 8080`; el.style.color='#fc8181'; }
}

async function loginSecure() {
  const username = document.getElementById('secure-username').value;
  const password = document.getElementById('secure-password').value;
  const el = document.getElementById('secure-response');
  el.textContent = '⏳ Mengirim request...';
  try {
    const res = await fetch(`${API}/api/auth/login/secure`, { method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({username, password}) });
    const data = await res.json();
    if (data.token) { authToken = data.token; updateUserInfo(data.username + ' (logged in)'); showToast('✅ Login berhasil sebagai ' + data.username); }
    el.textContent = `HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color = res.ok ? '#68d391' : '#fc8181';
  } catch(e) { el.textContent = `Error: ${e.message}`; el.style.color='#fc8181'; }
}

function logout() { authToken=null; document.getElementById('userInfo').classList.add('hidden'); document.getElementById('logoutBtn').classList.add('hidden'); showToast('Logged out'); }
function updateUserInfo(text) { const el=document.getElementById('userInfo'); el.textContent='👤 '+text; el.classList.remove('hidden'); document.getElementById('logoutBtn').classList.remove('hidden'); }

async function getKreditVulnerable() {
  const id = document.getElementById('idor-vuln-id').value;
  const el = document.getElementById('idor-vuln-response');
  el.textContent='⏳ Loading...';
  try {
    const res = await fetch(`${API}/api/vulnerable/kredit/${id}`);
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color = res.ok ? '#fc8181' : '#a0aec0';
    if (res.ok) showToast(`⚠️ IDOR! Akses kredit ID ${id} tanpa cek kepemilikan!`);
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function getKreditSecure() {
  const id = document.getElementById('idor-secure-id').value;
  const el = document.getElementById('idor-secure-response');
  el.textContent='⏳ Loading...';
  try {
    const headers = authToken ? {'Authorization':'Bearer '+authToken} : {};
    const res = await fetch(`${API}/api/secure/kredit/${id}`, {headers});
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color = res.ok ? '#68d391' : '#fc8181';
    if (res.status===403) showToast('✅ 403 Forbidden! Akses ditolak.');
    if (res.status===401) showToast('ℹ️ Login dulu di tab Login Demo!');
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

function setIdAndGet(inputId, id, isVuln) {
  document.getElementById(inputId).value = id;
  if (isVuln) getKreditVulnerable(); else getKreditSecure();
}

async function searchVulnerable() {
  const username = document.getElementById('inj-vuln-input').value;
  const el = document.getElementById('inj-vuln-response');
  el.textContent='⏳ Loading...';
  try {
    const res = await fetch(`${API}/api/vulnerable/search?username=${encodeURIComponent(username)}`);
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color='#fc8181';
    if (data.results_count > 1) showToast('🚨 SQL INJECTION! Semua data terdump!');
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function searchSecure() {
  const username = document.getElementById('inj-secure-input').value;
  const el = document.getElementById('inj-secure-response');
  el.textContent='⏳ Loading...';
  try {
    const res = await fetch(`${API}/api/secure/search?username=${encodeURIComponent(username)}`);
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color='#68d391';
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

function setPayload(inputId, value) { document.getElementById(inputId).value = value; }

async function getDebugInfo() {
  const el = document.getElementById('misc-vuln-response'); el.textContent='⏳ Loading...';
  try {
    const res = await fetch(`${API}/api/vulnerable/debug`);
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color='#fc8181';
    showToast('⚠️ Info sistem terekspos! Hacker bisa exploit ini.');
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function getDebugSecure() {
  const el = document.getElementById('misc-secure-response'); el.textContent='⏳ Loading...';
  try {
    const res = await fetch(`${API}/api/secure/debug`);
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}\n\n✅ 404 — Debug endpoint dimatikan`;
    el.style.color='#68d391';
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function getProfileVulnerable() {
  const username = document.getElementById('crypto-username').value;
  const el = document.getElementById('crypto-vuln-resp'); el.textContent='⏳ Loading...';
  try {
    const res = await fetch(`${API}/api/vulnerable/user/profile?username=${username}`);
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color='#fc8181';
    if (data.nik||data.password) showToast('⚠️ NIK & password hash terekspos! (A04)');
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function getProfileSecure() {
  const el = document.getElementById('crypto-secure-resp');
  if (!authToken) { el.textContent='ℹ️ Login dulu di tab Login Demo!'; return; }
  el.textContent='⏳ Loading...';
  try {
    const res = await fetch(`${API}/api/secure/user/profile`, {headers:{'Authorization':'Bearer '+authToken}});
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}\n\n✅ NIK & password tidak dikembalikan`;
    el.style.color='#68d391';
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function resetPasswordVuln() {
  const email=document.getElementById('reset-email').value, otp=document.getElementById('reset-otp').value;
  const el=document.getElementById('reset-vuln-resp'); el.textContent='⏳ Loading...';
  try {
    const res = await fetch(`${API}/api/vulnerable/reset-password`, {method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email,otp})});
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color='#fc8181';
    if (data.new_password) showToast('⚠️ Password dikirim plaintext! No rate limit!');
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function resetPasswordSecure() {
  const email=document.getElementById('reset-email-s').value, otp=document.getElementById('reset-otp-s').value;
  const el=document.getElementById('reset-secure-resp'); el.textContent='⏳ Loading...';
  try {
    const res = await fetch(`${API}/api/secure/reset-password`, {method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email,otp})});
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color = res.status===429 ? '#f6ad55' : '#68d391';
    if (res.status===429) showToast('✅ Rate limit aktif! Akun terkunci setelah 5x.');
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function calculateVuln() {
  const amount=document.getElementById('calc-amount').value, divisor=document.getElementById('calc-divisor').value;
  const el=document.getElementById('calc-vuln-resp'); el.textContent='⏳ Loading...';
  try {
    const res = await fetch(`${API}/api/vulnerable/calculate?amount=${amount}&divisor=${divisor}`);
    const text = await res.text();
    let display; try { display=JSON.stringify(JSON.parse(text),null,2); } catch { display=text; }
    el.textContent=`HTTP ${res.status}\n\n${display}`;
    el.style.color = res.ok ? '#68d391' : '#fc8181';
    if (!res.ok) showToast('⚠️ Stack trace/error detail terekspos ke user!');
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function calculateSecure() {
  const amount=document.getElementById('calc-amount-s').value, divisor=document.getElementById('calc-divisor-s').value;
  const el=document.getElementById('calc-secure-resp'); el.textContent='⏳ Loading...';
  try {
    const res = await fetch(`${API}/api/secure/calculate?amount=${amount}&divisor=${divisor}`);
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}\n\n✅ Error ditangani, no stack trace`;
    el.style.color = res.ok ? '#68d391' : '#f6ad55';
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function uploadVulnerable() {
  const fileInput=document.getElementById('upload-vuln-file');
  const el=document.getElementById('upload-vuln-resp');
  if (!fileInput.files[0]) { el.textContent='Pilih file dulu!'; return; }
  const formData=new FormData(); formData.append('file',fileInput.files[0]);
  el.textContent='⏳ Uploading...';
  try {
    const res = await fetch(`${API}/api/vulnerable/upload`, {method:'POST',body:formData});
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color='#fc8181';
    showToast(`⚠️ File ${data.filename} diterima tanpa validasi!`);
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function uploadSecure() {
  const fileInput=document.getElementById('upload-secure-file');
  const el=document.getElementById('upload-secure-resp');
  if (!fileInput.files[0]) { el.textContent='Pilih file dulu!'; return; }
  const formData=new FormData(); formData.append('file',fileInput.files[0]);
  el.textContent='⏳ Uploading...';
  try {
    const res = await fetch(`${API}/api/secure/upload`, {method:'POST',body:formData});
    const data = await res.json();
    el.textContent=`HTTP ${res.status}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color = res.ok ? '#68d391' : '#fc8181';
    if (!res.ok) showToast(`✅ Upload ditolak: ${data.error}`);
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function triggerTrace() {
  const el=document.getElementById('trace-response'); el.textContent='⏳ Tracing...';
  try {
    const res = await fetch(`${API}/api/demo/trace-demo`);
    const data = await res.json();
    el.textContent=`✅ TRACE RESULT:\n\nTrace ID: ${data.traceId}\n\nSteps:\n${data.steps.join('\n')}\n\nBottleneck: ${data.bottleneck}\nTotal: ${data.totalTime}\n\n→ Lihat log di terminal!`;
    el.style.color='#68d391';
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function triggerMetrics() {
  const count=document.getElementById('metrics-count').value;
  const el=document.getElementById('metrics-response'); el.textContent=`⏳ Generating ${count} requests...`;
  try {
    const res = await fetch(`${API}/api/demo/trigger-metrics?count=${count}`, {method:'POST'});
    const data = await res.json();
    el.textContent=`✅ ${JSON.stringify(data, null, 2)}\n\n→ Buka Grafana (localhost:3000)!`;
    el.style.color='#68d391';
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function runSlowQuery() {
  const el=document.getElementById('perf-response'); el.textContent='⏳ Running slow query...';
  const start=Date.now();
  try {
    const res = await fetch(`${API}/api/demo/slow-query`);
    const data = await res.json();
    const clientTime=Date.now()-start;
    el.textContent=`Client time: ${clientTime}ms\nServer: ${data.duration}\n\n${JSON.stringify(data, null, 2)}`;
    el.style.color = clientTime>1000 ? '#fc8181' : '#68d391';
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

async function runPing() {
  const el=document.getElementById('perf-response');
  const start=Date.now();
  try {
    const res = await fetch(`${API}/api/demo/ping`);
    const data = await res.json();
    el.textContent=`Client time: ${Date.now()-start}ms\n\n${JSON.stringify(data, null, 2)}\n\n→ Bandingkan dengan slow-query!`;
    el.style.color='#68d391';
  } catch(e) { el.textContent=`Error: ${e.message}`; }
}

function showToast(msg) {
  const toast=document.getElementById('toast');
  toast.textContent=msg; toast.classList.remove('hidden');
  setTimeout(()=>toast.classList.add('hidden'), 4000);
}
