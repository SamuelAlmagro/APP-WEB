const API = 'https://app-web-production-fc97.up.railway.app/api/tareas';
let filtroActual = 'all';

// ── GUARD: redirigir a login si no hay token ──────────────────────────────────
const jwt = localStorage.getItem('jwt');
if (!jwt) window.location.href = 'login.html';

// Mostrar nombre de usuario
document.getElementById('user-nombre').textContent =
    localStorage.getItem('nombre') || '';

// ── FETCH CON JWT ─────────────────────────────────────────────────────────────
async function apiFetch(path = '', options = {}) {
    const url = API + path;
    const defaults = {
        headers: {
            'Content-Type':  'application/json',
            'Authorization': `Bearer ${localStorage.getItem('jwt')}`
        }
    };

    // Mezclar headers
    const merged = {
        ...defaults,
        ...options,
        headers: { ...defaults.headers, ...(options.headers || {}) }
    };

    const res = await fetch(url, merged);

    // Token expirado o inválido → logout
    if (res.status === 401) {
        logout();
        return;
    }

    if (!res.ok) {
        const err = await res.text().catch(() => 'Error desconocido');
        throw new Error(`${res.status}: ${err}`);
    }

    return res.status === 204 ? null : res.json();
}

// ── LOGOUT ────────────────────────────────────────────────────────────────────
function logout() {
    localStorage.removeItem('jwt');
    localStorage.removeItem('nombre');
    localStorage.removeItem('email');
    window.location.href = 'login.html';
}

// ───────────────────────────────────────────────────────────────────────────────

async function cargarTareas() {
    mostrarLoader(true);
    try {
        const params = filtroActual !== 'all' ? `?completada=${filtroActual}` : '';
        const tareas = await apiFetch(params);
        const todas  = filtroActual !== 'all' ? await apiFetch('') : tareas;
        actualizarStats(todas);
        renderizarTareas(tareas);
    } catch (e) {
        mostrarError('No se pudo conectar con la API. ¿Está corriendo el servidor?');
        renderizarVacio('⚡ Sin conexión con el servidor');
    } finally {
        mostrarLoader(false);
    }
}

function renderizarTareas(tareas) {
    const lista = document.getElementById('task-list');
    lista.innerHTML = '';

    if (!tareas.length) {
        lista.innerHTML = `
      <div class="empty">
        <div class="empty-icon">◻</div>
        <p>${
            filtroActual === 'true'  ? 'No hay tareas completadas.'  :
                filtroActual === 'false' ? 'No hay tareas pendientes.'   :
                    'No hay tareas aún. ¡Crea la primera!'
        }</p>
      </div>`;
        return;
    }

    tareas.forEach(t => lista.appendChild(crearTarjetaTarea(t)));
}

function crearTarjetaTarea(t) {
    const card = document.createElement('div');
    card.className = `task-card${t.completada ? ' completed' : ''}`;
    card.dataset.id = t.id;

    const fecha = t.fechaCreacion
        ? new Date(t.fechaCreacion).toLocaleDateString('es-ES',
            { day: '2-digit', month: 'short', year: 'numeric' })
        : '—';

    card.innerHTML = `
    <div class="task-check" onclick="toggleCompletar(${t.id}, ${t.completada})"
         title="${t.completada ? 'Ya completada' : 'Marcar como completada'}">
      <svg width="12" height="10" viewBox="0 0 12 10" fill="none">
        <path d="M1 5L4.5 8.5L11 1.5" stroke="#000" stroke-width="2" stroke-linecap="round"/>
      </svg>
    </div>
    <div class="task-body">
      <div class="task-title">${escHtml(t.titulo)}</div>
      ${t.descripcion ? `<div class="task-desc">${escHtml(t.descripcion)}</div>` : ''}
      <div class="task-meta">
        <span class="id-badge">#${t.id}</span>
        ${fecha}
      </div>
      <div class="edit-form" id="edit-${t.id}">
        <input type="text" id="edit-titulo-${t.id}"
               value="${escAttr(t.titulo)}" maxlength="150" placeholder="Título" />
        <textarea id="edit-desc-${t.id}"
                  maxlength="500" placeholder="Descripción">${escHtml(t.descripcion || '')}</textarea>
        <div class="form-actions">
          <button class="btn btn-primary" onclick="guardarEdicion(${t.id}, ${t.completada})">Guardar</button>
          <button class="btn btn-ghost"   onclick="cerrarEdicion(${t.id})">Cancelar</button>
        </div>
      </div>
    </div>
    <div class="task-actions">
      ${!t.completada
        ? `<button class="btn-icon edit" onclick="abrirEdicion(${t.id})" title="Editar">✎</button>`
        : ''}
      <button class="btn-icon delete" onclick="eliminarTarea(${t.id})" title="Eliminar">✕</button>
    </div>`;

    return card;
}

function renderizarVacio(msg) {
    document.getElementById('task-list').innerHTML =
        `<div class="empty"><div class="empty-icon">⚠</div><p>${msg}</p></div>`;
}

function actualizarStats(tareas) {
    const total = tareas.length;
    const done  = tareas.filter(t => t.completada).length;
    document.getElementById('stat-total').textContent   = total;
    document.getElementById('stat-done').textContent    = done;
    document.getElementById('stat-pending').textContent = total - done;
}

async function crearTarea() {
    const titulo      = document.getElementById('new-titulo').value.trim();
    const descripcion = document.getElementById('new-desc').value.trim();

    if (!titulo) { mostrarToast('El título no puede estar vacío.', true); return; }

    try {
        await apiFetch('', { method: 'POST', body: JSON.stringify({ titulo, descripcion }) });
        limpiarFormulario();
        mostrarToast('Tarea creada ✓');
        cargarTareas();
    } catch (e) {
        mostrarError('Error al crear la tarea: ' + e.message);
    }
}

function limpiarFormulario() {
    document.getElementById('new-titulo').value = '';
    document.getElementById('new-desc').value   = '';
}

function abrirEdicion(id) {
    document.querySelectorAll('.edit-form.open').forEach(f => f.classList.remove('open'));
    document.getElementById(`edit-${id}`).classList.add('open');
}

function cerrarEdicion(id) {
    document.getElementById(`edit-${id}`).classList.remove('open');
}

async function guardarEdicion(id, completada) {
    const titulo      = document.getElementById(`edit-titulo-${id}`).value.trim();
    const descripcion = document.getElementById(`edit-desc-${id}`).value.trim();

    if (!titulo) { mostrarToast('El título no puede estar vacío.', true); return; }

    try {
        await apiFetch(`/${id}`, {
            method: 'PUT',
            body: JSON.stringify({ titulo, descripcion, completada })
        });
        mostrarToast('Tarea actualizada ✓');
        cargarTareas();
    } catch (e) {
        mostrarError('Error al actualizar: ' + e.message);
    }
}

async function toggleCompletar(id, yaCompletada) {
    if (yaCompletada) return;
    try {
        await apiFetch(`/${id}/completar`, { method: 'PATCH' });
        mostrarToast('Tarea completada ✓');
        cargarTareas();
    } catch (e) {
        mostrarError('Error al completar: ' + e.message);
    }
}

async function eliminarTarea(id) {
    if (!confirm(`¿Eliminar la tarea #${id}?`)) return;
    try {
        await apiFetch(`/${id}`, { method: 'DELETE' });
        mostrarToast('Tarea eliminada');
        cargarTareas();
    } catch (e) {
        mostrarError('Error al eliminar: ' + e.message);
    }
}

function setFilter(f) {
    filtroActual = f;
    document.querySelectorAll('.filter-btn').forEach(b => {
        b.classList.toggle('active', b.dataset.filter === f);
    });
    cargarTareas();
}

function mostrarLoader(show) {
    document.getElementById('loader').classList.toggle('show', show);
}

let toastTimer;
function mostrarToast(msg, error = false) {
    const t = document.getElementById('toast');
    t.textContent = msg;
    t.className = error ? 'error' : '';
    t.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => t.classList.remove('show'), 2800);
}

function mostrarError(msg) { mostrarToast(msg, true); }

function escHtml(s = '') {
    return String(s)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}

function escAttr(s = '') { return escHtml(s); }

document.getElementById('new-titulo').addEventListener('keydown', e => {
    if (e.key === 'Enter') crearTarea();
});

cargarTareas();