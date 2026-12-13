'use strict';
// Front simulado (puerto 8084): reproduce las pantallas y la logica de los controladores
// (AdminPanelController, ChoferPanelController, DonantePanelController, EntidadPanelController)
// y llama por HTTP a los servicios falsos, igual que el front real. Asi los specs corren sin Spring.
// OJO: el HTML es una aproximacion hecha desde los controladores, no las plantillas Thymeleaf reales.
const http = require('http');
const crypto = require('crypto');
const ID = require('../fixtures/ids.json');

const PORT = 8084;
const B = { don: 'http://127.0.0.1:8080', inc: 'http://127.0.0.1:8082', log: 'http://127.0.0.1:8083', aut: 'http://127.0.0.1:8085', cat: 'http://127.0.0.1:8090' };
const DESTINO = { ADMIN: '/admin/deposito', ENTIDAD_BENEFICIARIA: '/entidad/mis-necesidades', DONANTE: '/donante/mis-donaciones', CHOFER: '/chofer/mis-rutas' };
let server = null;
const sessions = new Map();

// ---------- helpers ----------
async function call(base, method, path, { json, text, form } = {}) {
  const opts = { method, headers: {} };
  if (json !== undefined) { opts.headers['Content-Type'] = 'application/json'; opts.body = JSON.stringify(json); }
  else if (text !== undefined) { opts.headers['Content-Type'] = 'text/plain'; opts.body = text; }
  else if (form) opts.body = form;
  const res = await fetch(base + path, opts);
  const raw = await res.text();
  if (!res.ok) { const e = new Error(`${method} ${path} -> ${res.status}`); e.status = res.status; e.body = raw; throw e; }
  return raw;
}
const getJson = async (base, path) => JSON.parse(await call(base, 'GET', path));
const esc = (s) => String(s == null ? '' : s).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const abreviar = (u) => { const x = String(u || '').trim().toLowerCase(); if (x.startsWith('kilo') || x === 'kg') return 'kg'; if (x.startsWith('litro') || x === 'l') return 'l'; return x; };

function page(title, body, msg) {
  const m = msg ? `<div class="mensaje ${msg.error ? 'error' : 'ok'}" role="status">${esc(msg.texto)}</div>` : '';
  return `<!doctype html><html lang="es"><head><meta charset="utf-8"><title>${esc(title)}</title></head><body>
<header><strong>DonaTrack (front simulado)</strong>
<form method="post" action="/cerrar-sesion"><button type="submit">Salir</button></form></header>
<main><h1>${esc(title)}</h1>${m}${body}</main></body></html>`;
}
const send = (res, status, body, type = 'text/html; charset=utf-8') => { res.writeHead(status, { 'Content-Type': type }); res.end(body); };
const redirect = (res, loc, cookie) => { const h = { Location: loc }; if (cookie) h['Set-Cookie'] = cookie; res.writeHead(302, h); res.end(); };
const getSession = (req) => { const m = /(?:^|; )sid=([^;]+)/.exec(req.headers.cookie || ''); return m ? sessions.get(m[1]) : null; };
const takeFlash = (s) => { const f = s.flash; s.flash = null; return f; };
const form = (buf) => Object.fromEntries(new URLSearchParams(buf.toString('utf8')));

function multipart(buf, contentType) {
  const m = /boundary=(.+)$/.exec(contentType || '');
  const fields = {}; const files = {};
  if (!m) return { fields, files };
  const parts = buf.toString('latin1').split('--' + m[1]).slice(1, -1);
  for (const part of parts) {
    const i = part.indexOf('\r\n\r\n'); if (i < 0) continue;
    const head = part.slice(0, i); let body = part.slice(i + 4); if (body.endsWith('\r\n')) body = body.slice(0, -2);
    const name = /name="([^"]+)"/.exec(head); const file = /filename="([^"]*)"/.exec(head);
    if (!name) continue;
    if (file) files[name[1]] = { filename: file[1], bytes: Buffer.from(body, 'latin1') };
    else fields[name[1]] = Buffer.from(body, 'latin1').toString('utf8');
  }
  return { fields, files };
}

// ---------- Admin: registrar donante ----------
const motivoDonante = (e) => {
  const c = e.body || '';
  if (c.includes('DonanteYaExistente')) return 'ya hay un donante activo con ese email.';
  if (c.includes('DireccionNoUbicada')) return 'no encontramos la dirección en el mapa. Revisá la calle y la altura.';
  if (e.status === 409) return 'el email o el documento ya están registrados.';
  return 'revisá los datos (puede que el email o el documento ya existan).';
};

async function pantallaDonante(msg) {
  let provincias = [];
  try { provincias = await getJson(B.don, '/paises/1/provincias'); } catch (e) { /* queda vacio */ }
  const opt = (arr) => arr.map((p) => `<option value="${esc(p.id)}">${esc(p.nombre)}</option>`).join('');
  return page('Registrar donante', `
<form method="post" action="/admin/donantes/nuevo">
 <select name="tipo"><option>Persona humana</option><option>Persona jurídica</option></select>
 <select name="tipoDocumento"><option>DNI</option><option>CUIT</option></select>
 <input name="documento"> <input name="nombre"> <input name="apellido"> <input name="edad" type="number">
 <select name="genero"><option value="">Elegí</option><option>Femenino</option><option>Masculino</option><option>Otro</option></select>
 <input name="email" type="email"> <input name="telefono"> <input name="calle"> <input name="altura">
 <select name="provincia"><option value="">Elegí la provincia</option>${opt(provincias)}</select>
 <select name="ciudad"><option value="">Elegí la ciudad</option></select>
 <button type="submit">Registrar donante</button>
</form>
<script>
document.querySelector('[name=provincia]').addEventListener('change', function () {
  var c = document.querySelector('[name=ciudad]'); c.innerHTML = '<option value="">Elegí la ciudad</option>';
  if (!this.value) return;
  fetch('/ubicaciones/provincias/' + this.value + '/ciudades').then(function (r) { return r.json(); }).then(function (l) {
    l.forEach(function (x) { var o = document.createElement('option'); o.value = x.id; o.textContent = x.nombre; c.appendChild(o); });
  });
});
</script>`, msg);
}

async function altaDonante(f) {
  const humana = f.tipo === 'Persona humana';
  if (!humana && f.tipo !== 'Persona jurídica') return { error: true, texto: 'El tipo de donante tiene que ser persona humana o persona jurídica.' };
  if (humana && (!f.provincia || !f.ciudad)) return { error: true, texto: 'Elegí la provincia y la ciudad de la persona donante.' };
  const ciudadId = /^\d+$/.test(f.ciudad || '') ? Number(f.ciudad) : null;
  if (humana && ciudadId === null) return { error: true, texto: 'Elegí una ciudad de la lista.' };
  const nombre = humana ? `${f.nombre} ${f.apellido || ''}`.trim() : f.nombre;
  let creado;
  try {
    const json = humana
      ? { mail: f.email, documento: { tipoDocumento: f.tipoDocumento || 'DNI', numeroDocumento: f.documento }, nombreYApellido: nombre,
          edad: f.edad ? Number(f.edad) : null, genero: f.genero || null, tipo: 'Humana',
          direccion: { callePrincipal: f.calle || null, calleEntre1: null, calleEntre2: null, altura: f.altura || null, nroDepartamento: null, ciudadId } }
      : { mail: f.email, documento: { tipoDocumento: 'CUIT', numeroDocumento: f.documento }, razonSocial: nombre, tipoPersonaJuridica: 'EMPRESA',
          tipo: 'Juridica', rubro: f.rubro || 'Sin especificar', representantes: [{ contacto: { direccion: f.email, tipoContacto: 'MAIL' } }] };
    creado = JSON.parse(await call(B.don, 'POST', humana ? '/donantes/humanos' : '/donantes/juridicos', { json }));
  } catch (e) {
    return { error: true, texto: e.status ? 'No pudimos registrar al donante: ' + motivoDonante(e) : 'No pudimos conectarnos con el servicio de donaciones.' };
  }
  if (f.telefono && f.telefono.trim()) {
    try { await call(B.don, 'POST', `/donantes/${creado.uuid}/contactos`, { json: { direccion: f.telefono, tipoContacto: 'TELEFONO' } }); } catch (e) { /* solo se avisa en el log del front real */ }
  }
  try {
    await call(B.aut, 'POST', '/api/admin/usuarios', { json: { email: f.email, nombre, rol: 'DONANTE', referenciaId: creado.uuid } });
  } catch (e) {
    return { error: true, texto: 'El donante quedó registrado, pero no pudimos crear su usuario para ingresar con Google.' };
  }
  return { texto: 'Donante registrado correctamente.' };
}

// ---------- Chofer ----------
const norm = (x) => String(x || '').replace(/ /g, '').toUpperCase();
async function rutasChofer(patente) {
  const rutas = await getJson(B.log, '/rutas/ruta_de_hoy');
  const out = [];
  for (const r of rutas) {
    if (!r.camion || norm(r.camion.patente) !== norm(patente)) continue;
    const entregas = []; let iniciada = false;
    for (const pa of r.paradas || []) for (const id of pa.entregas || []) {
      const e = await getJson(B.log, `/entregas/${id}`);
      const dir = (e.donaciones || []).map((d) => d.direccionEntidad).filter(Boolean).map((d) => d.direccion).filter(Boolean)[0];
      iniciada = iniciada || e.estado !== 'PENDIENTE';
      entregas.push({ id, entidad: e.razonSocial, direccion: dir || 'Dirección no informada',
        estado: e.estado === 'ENTREGADA' ? 'ENTREGADA' : e.estado === 'NO_RECIBIDA' ? 'FALLIDA' : 'PENDIENTE' });
    }
    out.push({ id: r.uuid, entregas, iniciada, completada: entregas.length > 0 && entregas.every((x) => x.estado !== 'PENDIENTE') });
  }
  return out;
}
const formEntrega = (id) => `
<form method="post" action="/chofer/entregas/${id}" enctype="multipart/form-data">
 <label><input type="radio" name="estado" value="ENTREGADA"> Entregada</label>
 <label><input type="radio" name="estado" value="FALLIDA"> Fallida</label>
 <textarea name="motivo"></textarea>
 <input type="file" name="foto" accept="image/*">
 <button type="submit">Actualizar entrega</button>
</form>`;
function pantallaChofer(rutas, patente, msg) {
  const ruta = rutas.find((r) => !r.completada); const hechas = rutas.filter((r) => r.completada);
  let b = `<p>Camión ${esc(patente)}</p>`;
  if (!ruta) b += '<p>No tenés ninguna ruta asignada.</p>';
  else {
    const sig = ruta.entregas.find((e) => e.estado === 'PENDIENTE');
    b += `<section><h2>Ruta ${esc(ruta.id.slice(0, 8))}</h2><ol>`;
    for (const e of ruta.entregas) {
      b += `<li><strong>${esc(e.entidad)}</strong> — ${esc(e.direccion)} <span>${e.estado === 'ENTREGADA' ? 'Entregada' : e.estado === 'FALLIDA' ? 'Fallida' : 'Pendiente'}</span>`;
      if (ruta.iniciada && sig && sig.id === e.id) b += formEntrega(e.id);
      b += '</li>';
    }
    b += '</ol>';
    if (!ruta.iniciada) b += `<form method="post" action="/chofer/rutas/${ruta.id}/iniciar"><button type="submit">Inicié mi recorrido</button></form>`;
    b += '</section>';
  }
  b += `<h2>Rutas realizadas</h2><p>${hechas.length}</p>`;
  return page('Mis rutas', b, msg);
}
async function actualizarEntrega(s, id, f, files) {
  const err = (t) => ({ error: true, texto: t });
  let rutas; try { rutas = await rutasChofer(s.ref || ''); } catch (e) { rutas = []; }
  const ruta = rutas.find((r) => !r.completada);
  if (!ruta) return err('No tenés ninguna ruta asignada.');
  if (!ruta.iniciada) return err('Primero marcá “Inicié mi recorrido”.');
  const sig = ruta.entregas.find((e) => e.estado === 'PENDIENTE');
  if (!sig || sig.id !== id) return err('Actualizá las entregas en orden: primero la de ' + (sig ? sig.direccion : 'la ruta') + '.');
  const entregada = f.estado === 'ENTREGADA';
  if (!entregada && f.estado !== 'FALLIDA') return err('Elegí si la entrega fue entregada o fallida.');
  const foto = files.foto;
  if (!foto || !foto.filename || !foto.bytes.length) return err('Cargá la foto de recepción para actualizar la entrega.');
  if (!entregada && !(f.motivo || '').trim()) return err('Contá por qué no se pudo entregar.');
  try {
    const fd = new FormData(); fd.append('reqtype', 'fileupload'); fd.append('fileToUpload', new Blob([foto.bytes]), 'foto.png');
    const link = (await call(B.cat, 'POST', '/user/api.php', { form: fd })).trim();
    if (!/^https?:\/\//.test(link)) throw new Error('Catbox no devolvió un link');
    await call(B.log, 'PUT', `/entregas/${id}/foto`, { text: link });
    if (entregada) await call(B.log, 'POST', `/entregas/${id}/estado/entregada`, {});
    else await call(B.log, 'POST', `/entregas/${id}/estado/no_entregada`, { text: f.motivo });
  } catch (e) { return err('No pudimos actualizar la entrega. Intentá de nuevo.'); }
  const quedan = ruta.entregas.filter((e) => e.estado === 'PENDIENTE').length - 1;
  return { texto: quedan === 0 ? 'Ruta completada.' : 'Entrega ' + (entregada ? 'entregada' : 'marcada como fallida') + '. Seguí con la próxima.' };
}

// ---------- Donante: incentivos ----------
async function incentivos(ref) {
  const lista = await getJson(B.inc, '/donantes');
  const d = lista.find((x) => x.uuid === ref);
  if (!d) throw new Error('El donante no está registrado en incentivos');
  const cat = d.categoriaActual;
  const obtenidas = await getJson(B.inc, `/donantes/${ref}/insignias`);
  const enCurso = await getJson(B.inc, `/donantes/${ref}/mision`);
  const misiones = []; const vistas = new Set();
  for (const i of obtenidas) {
    if (!i.mision || vistas.has(i.mision.id)) continue; vistas.add(i.mision.id);
    misiones.push({ nombre: i.mision.nombre, estado: 'Completada', unidad: i.mision.unidadDeMedida });
  }
  ((cat && cat.misionesACompletar) || []).forEach((m, idx) => {
    if (vistas.has(m.id)) return; vistas.add(m.id);
    const actual = idx === d.indiceMisionActual || (enCurso && enCurso.id === m.id);
    misiones.push({ nombre: m.nombre, estado: actual ? 'En curso' : (idx < d.indiceMisionActual ? 'Completada' : 'Bloqueada'), unidad: m.unidadDeMedida });
  });
  return { misiones, categoria: cat ? cat.nombre : 'Sin categoría', mostrarInsignias: d.mostrarInsignias };
}

// ---------- Entidad: necesidades ----------
async function pantallaNecesidades(ref, msg) {
  const cats = await getJson(B.don, '/categorias');
  const subs = {};
  for (const c of cats) for (const s of await getJson(B.don, `/categorias/${c.id}/subcategorias`)) subs[s.id] = s;
  const bienes = await getJson(B.don, '/bienes');
  const camps = await getJson(B.don, `/entidadesBeneficiarias/${ref}/necesidades`);
  const filas = []; const resumen = { Abierta: 0, 'Parcialmente cubierta': 0, Cubierta: 0 };
  for (const c of camps) for (const n of c.necesidades || []) {
    const s = subs[n.subcategoria] || {}; const cat = cats.find((x) => x.id === s.categoria) || {};
    resumen.Abierta++;
    filas.push(`<tr><td>${esc(s.nombre || 'Bien')}</td><td>${esc(cat.nombre || '')}</td><td>${n.cantidadNecesaria} ${esc(abreviar(s.unidadDeConteo))}</td>
<td>Abierta</td><td>${c.tipo === 'Periodo' ? 'Recurrente' : 'Extraordinaria'}</td><td>${esc(c.descripcion || '')}</td></tr>`);
  }
  const op = (arr, v, t) => arr.map((x) => `<option value="${esc(v(x))}">${esc(t(x))}</option>`).join('');
  return page('Mis necesidades', `
<p>Abiertas: ${resumen.Abierta} · Parciales: ${resumen['Parcialmente cubierta']} · Cubiertas: ${resumen.Cubierta}</p>
<table><thead><tr><th>Bien</th><th>Categoría</th><th>Cantidad</th><th>Estado</th><th>Tipo</th><th>Descripción</th></tr></thead><tbody>${filas.join('')}</tbody></table>
<form method="post" action="/entidad/mis-necesidades">
 <select name="categoria"><option value="">Categoría</option>${op(cats, (c) => c.nombre, (c) => c.nombre)}</select>
 <select name="subcategoria"><option value="">Subcategoría</option>${op(Object.values(subs), (s) => s.id, (s) => s.nombre)}</select>
 <select name="bien"><option value="">Bien</option>${op(bienes, (b) => b.id, (b) => b.descripcion)}</select>
 <input name="cantidad" type="number"> <input name="descripcion">
 <select name="tipo"><option value="EXTRAORDINARIA">Extraordinaria</option><option value="RECURRENTE">Recurrente</option></select>
 <input name="situacion">
 <button type="submit">Registrar necesidad</button>
</form>`, msg);
}
async function registrarNecesidad(ref, f) {
  const err = (t) => ({ error: true, texto: t });
  const cantidad = Number(f.cantidad);
  if (!(cantidad >= 1)) return err('La cantidad debe ser mayor a cero.');
  if (!/^\d+$/.test(f.subcategoria || '')) return err('Elegí la categoría y la subcategoría del bien.');
  const bienes = await getJson(B.don, '/bienes');
  const bien = bienes.find((b) => String(b.id) === f.bien && String(b.subcategoria) === f.subcategoria);
  if (!bien) return err('Elegí un bien de la lista que corresponda a la subcategoría.');
  if (f.tipo === 'RECURRENTE') return err('Este front simulado solo soporta necesidades extraordinarias.');
  const texto = `${bien.descripcion}: ${f.descripcion}`;
  const situacion = (f.situacion || '').trim() || texto;
  try {
    await call(B.don, 'POST', `/entidadesBeneficiarias/${ref}/necesidadesExtraordinarias`,
      { json: { necesidades: [{ subcategoria: Number(f.subcategoria), cantidadNecesaria: cantidad }], descripcion: texto, situacionExcepcional: situacion } });
  } catch (e) { return err('No pudimos registrar la necesidad. Intentá de nuevo.'); }
  return { texto: 'Necesidad registrada correctamente.' };
}

// ---------- router ----------
async function route(req, res, buf) {
  const url = new URL(req.url, 'http://x'); const p = url.pathname; const m = req.method;
  if (m === 'GET' && p === '/dev/ingresar') {
    const rol = (url.searchParams.get('rol') || '').trim().toUpperCase();
    if (!DESTINO[rol]) return redirect(res, '/acceso-denegado');
    const sid = crypto.randomUUID();
    sessions.set(sid, { rol, ref: url.searchParams.get('referenciaId') || null, flash: null });
    return redirect(res, DESTINO[rol], `sid=${sid}; Path=/; HttpOnly`);
  }
  if (p === '/iniciar-sesion') return send(res, 200, page('Iniciar sesión', '<p>Ingresá con tu cuenta.</p>'));
  if (p === '/acceso-denegado') return send(res, 200, page('Acceso denegado', '<p>No tenés permiso.</p>'));
  if (m === 'GET' && p === '/ubicaciones/provincias/1/ciudades') {
    const l = await getJson(B.don, '/provincias/1/ciudades');
    return send(res, 200, JSON.stringify(l.map((c) => ({ id: String(c.id), nombre: c.nombre }))), 'application/json');
  }
  const s = getSession(req);
  const need = (rol) => { if (!s) { redirect(res, '/iniciar-sesion'); return false; } if (s.rol !== rol) { redirect(res, '/acceso-denegado'); return false; } return true; };

  // Admin
  if (p === '/admin/donantes/nuevo') {
    if (!need('ADMIN')) return;
    if (m === 'GET') return send(res, 200, await pantallaDonante(null));
    return send(res, 200, await pantallaDonante(await altaDonante(form(buf))));
  }
  if (p === '/admin/deposito') { if (!need('ADMIN')) return; return send(res, 200, page('Depósito', '<p>Inventario</p>')); }

  // Chofer
  if (p === '/chofer/mis-rutas' && m === 'GET') {
    if (!need('CHOFER')) return;
    let msg = takeFlash(s);
    try { return send(res, 200, pantallaChofer(await rutasChofer(s.ref || ''), s.ref || '', msg)); }
    catch (e) { return send(res, 200, pantallaChofer([], s.ref || '', { error: true, texto: 'No pudimos cargar tus rutas en este momento.' })); }
  }
  let mm = /^\/chofer\/rutas\/([^/]+)\/iniciar$/.exec(p);
  if (mm && m === 'POST') {
    if (!need('CHOFER')) return;
    try { await call(B.log, 'POST', `/rutas/${mm[1]}/iniciar`, {}); s.flash = { texto: 'Recorrido iniciado. Logística ya fue notificada.' }; }
    catch (e) { s.flash = { error: true, texto: 'No pudimos avisar a logística que iniciaste el recorrido. Intentá de nuevo.' }; }
    return redirect(res, '/chofer/mis-rutas');
  }
  mm = /^\/chofer\/entregas\/([^/]+)$/.exec(p);
  if (mm && m === 'POST') {
    if (!need('CHOFER')) return;
    const { fields, files } = multipart(buf, req.headers['content-type']);
    s.flash = await actualizarEntrega(s, mm[1], fields, files);
    return redirect(res, '/chofer/mis-rutas');
  }

  // Donante
  if (p === '/donante/mis-donaciones') { if (!need('DONANTE')) return; return send(res, 200, page('Mis donaciones', '<p>Listado</p>')); }
  if (p === '/donante/incentivos') {
    if (!need('DONANTE')) return;
    try {
      const inc = await incentivos(s.ref);
      const items = inc.misiones.map((x) => `<li><strong>${esc(x.nombre)}</strong> — ${esc(x.estado)} (${esc(x.unidad)})</li>`).join('');
      return send(res, 200, page('Incentivos', `<p>Categoría: ${esc(inc.categoria)}</p><ul>${items}</ul>`));
    } catch (e) {
      return send(res, 200, page('Incentivos', '', { error: true, texto: 'No pudimos cargar tus incentivos en este momento.' }));
    }
  }
  if (p === '/donante/perfil') {
    if (!need('DONANTE')) return;
    let nombre = 'Donante';
    try { nombre = (await getJson(B.don, `/donantes/${s.ref}`)).nombreYApellido || nombre; } catch (e) { /* perfil basico */ }
    let insignias = '';
    try {
      const inc = await incentivos(s.ref);
      if (inc.mostrarInsignias) insignias = '<h2>Insignias</h2><ul>' + inc.misiones.filter((x) => x.estado === 'Completada').map((x) => `<li>${esc(x.nombre)}</li>`).join('') + '</ul>';
    } catch (e) { /* sin insignias */ }
    return send(res, 200, page('Mi perfil', `<p>${esc(nombre)}</p>${insignias}`));
  }

  // Entidad
  if (p === '/entidad/mis-necesidades') {
    if (!need('ENTIDAD_BENEFICIARIA')) return;
    try {
      if (m === 'GET') return send(res, 200, await pantallaNecesidades(s.ref, takeFlash(s)));
      s.flash = await registrarNecesidad(s.ref, form(buf));
      return redirect(res, '/entidad/mis-necesidades');
    } catch (e) {
      return send(res, 200, page('Mis necesidades', '', { error: true, texto: 'No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.' }));
    }
  }
  if (p === '/cerrar-sesion') return redirect(res, '/');
  if (p === '/') return send(res, 200, page('DonaTrack', '<p>Inicio</p>'));
  send(res, 404, page('No encontrado', `<p>${esc(p)}</p>`));
}

module.exports = {
  start() {
    if (server) return null;
    server = http.createServer((req, res) => {
      const chunks = []; req.on('data', (c) => chunks.push(c));
      req.on('end', async () => {
        try { await route(req, res, Buffer.concat(chunks)); }
        catch (e) { console.error('[front simulado]', e); send(res, 500, 'Error interno del front simulado: ' + e.message, 'text/plain'); }
      });
    });
    server.on('error', (e) => { console.error(`[front simulado] no pudo abrir el puerto ${PORT}: ${e.message} (si el front real ya corre ahi, se usa ese)`); server = null; });
    server.listen(PORT, '127.0.0.1');
    return null;
  },
  stop() { if (server) server.close(); server = null; sessions.clear(); return null; },
};
