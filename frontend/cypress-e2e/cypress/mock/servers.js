'use strict';
// Fake backend services for the frontend (it calls them server-side, so cy.intercept cannot stub them).
const http = require('http');
const ID = require('../fixtures/ids.json');

const PORTS = { donaciones: 8080, incentivos: 8082, logistica: 8083, autenticacion: 8085, catbox: 8090 };
let servers = [];

function fresh() {
  return {
    flags: {},            // failure switches, e.g. donanteDuplicado, entregaFalla
    awarded: false,       // donor already earned the first badge
    mostrarInsignias: true,
    donantesCreados: [],
    campanias: [],
    entregas: { [ID.entrega1]: 'PENDIENTE', [ID.entrega2]: 'PENDIENTE' },
    fotos: {},
    log: [],              // every request received: {service, method, path, body}
    seq: 0,
  };
}
let state = fresh();

const uuid = (prefix) => `${prefix.repeat(8)}-${prefix.repeat(4)}-4${prefix.repeat(3)}-8${prefix.repeat(3)}-${String(++state.seq).padStart(12, '0')}`;

// ---------- static data ----------
const CIUDAD = { id: 10, nombre: 'Lanús', provincia: { id: 1, nombre: 'Buenos Aires' } };
const CATEGORIA = { id: 1, nombre: 'Alimentos', esPerecedero: true, esUsable: false };
const SUBCAT = { id: 5, nombre: 'No perecederos', unidadDeConteo: 'Kilogramos', categoria: 1 };
const BIEN = { id: 100, descripcion: 'Fideos secos', foto: null, subcategoria: 5, peso: 1, volumen: 1 };
const ENTIDAD = { uuid: ID.entidad, razonSocial: 'Comedor Los Pibes de Lugano', tipo: 'Comedor', telefono: '1155550000', direccion: null, representantes: [] };
const DONANTE = { uuid: ID.donante, mail: 'martina@example.com', documento: { tipoDocumento: 'DNI', numeroDocumento: '31284691' }, tipo: 'Humana', nombreYApellido: 'Martina Suárez', direccion: null, donanteDesde: '2026-01-15' };
const M1 = { id: 1, nombre: 'Donaciones Exitosas', cantidadNecesaria: 1, unidadDeMedida: 'donación recibida' };
const M2 = { id: 2, nombre: 'Completitud', cantidadNecesaria: 2, unidadDeMedida: 'categorías' };
const DIR_ENTIDAD = (dir) => ({ uuid: ID.entidad, direccion: dir, ciudad: 'CABA', pais: 'Argentina', latitud: -34.68, longitud: -58.45 });
const DIR_DEPOSITO = { uuid: ID.ruta, direccion: 'Depósito Central 100', ciudad: 'CABA', pais: 'Argentina', latitud: -34.6, longitud: -58.4 };

function entrega(id) {
  const primera = id === ID.entrega1;
  return {
    uuid: id,
    razonSocial: primera ? 'Comedor Los Pibes de Lugano' : 'Merendero Rayito de Sol',
    fotoConfirmacion: state.fotos[id] || null,
    estado: state.entregas[id],
    donaciones: [{
      uuid: primera ? ID.don1 : ID.don2,
      razonSocial: primera ? 'Comedor Los Pibes de Lugano' : 'Merendero Rayito de Sol',
      uuidEntidad: ID.entidad,
      direccionEntidad: DIR_ENTIDAD(primera ? 'Av. Riestra 6120' : 'Av. Hipólito Yrigoyen 4785'),
      direccionDeposito: DIR_DEPOSITO,
    }],
    parada: null,
  };
}

// ---------- handlers: return send(...) (true) when the route is mocked ----------
function donaciones(m, p, url, b, send) {
  const f = state.flags;
  if (m === 'GET') {
    if (p === '/paises') return send(200, [{ id: 1, nombre: 'Argentina' }]);
    if (p === '/paises/1/provincias') return send(200, [{ id: 1, nombre: 'Buenos Aires' }]);
    if (p === '/provincias/1/ciudades') return send(200, [CIUDAD]);
    if (p === '/ciudades/10') return send(200, CIUDAD);
    if (p === '/categorias') return send(200, [CATEGORIA]);
    if (p === '/categorias/1/subcategorias') return send(200, [SUBCAT]);
    if (p === '/bienes') return send(200, [BIEN]);
    if (p === '/donantes') return send(200, [DONANTE, ...state.donantesCreados]);
    if (p === `/donantes/${ID.donante}`) return send(200, DONANTE);
    if (/^\/donantes\/[^/]+\/contactos$/.test(p)) return send(200, []);
    if (p === '/entidadesBeneficiarias') return send(200, [ENTIDAD]);
    if (p === `/entidadesBeneficiarias/${ID.entidad}`) return send(200, ENTIDAD);
    if (p === `/entidadesBeneficiarias/${ID.entidad}/donacionesAsignadas`) return send(200, { content: [] });
    if (p === `/entidadesBeneficiarias/${ID.entidad}/necesidades`) return send(200, state.campanias);
    if (p === `/entidadesBeneficiarias/${ID.entidad}/necesidadesRecurrentes`) return send(200, []);
    if (p === '/donaciones' || p.startsWith('/donaciones/independientes')) return send(200, []);
  }
  if (m === 'POST') {
    if (p === '/donantes/humanos' || p === '/donantes/juridicos') {
      if (f.donanteDuplicado) return send(409, { status: 409, message: 'DonanteYaExistente', date: new Date().toISOString() });
      const d = { uuid: uuid('a'), mail: b.mail, documento: b.documento, tipo: b.tipo, nombreYApellido: b.nombreYApellido, razonSocial: b.razonSocial };
      state.donantesCreados.push(d);
      return send(201, d);
    }
    if (/^\/donantes\/[^/]+\/contactos$/.test(p)) return send(201, {});
    if (p === `/entidadesBeneficiarias/${ID.entidad}/necesidadesExtraordinarias`) {
      if (f.necesidadFalla) return send(500, { status: 500, message: 'Error interno' });
      state.campanias.push({
        uuid: uuid('b'), tipo: 'Extraordinaria', descripcion: b.descripcion, fechaInicio: new Date().toISOString().slice(0, 10),
        situacionExcepcional: b.situacionExcepcional, entidadBeneficiaria: ID.entidad, campaniaRecurrente: null,
        necesidades: b.necesidades.map((n) => ({ uuid: uuid('c'), subcategoria: n.subcategoria, cantidadNecesaria: n.cantidadNecesaria, donaciones: [] })),
      });
      return send(201, {});
    }
  }
  return false;
}

function incentivos(m, p, url, b, send) {
  const premiado = state.awarded;
  if (state.flags.incentivosCaido) return send(500, { message: 'caido' });
  if (m === 'GET' && p === '/donantes') {
    return send(200, [{
      uuid: ID.donante,
      categoriaActual: { nombre: 'Colaborador', misionesACompletar: [M1, M2], categoriaSiguiente: null },
      indiceMisionActual: premiado ? 1 : 0,
      insignias: premiado ? [{ fechaCompletada: '2026-12-10', mision: M1 }] : [],
      mostrarInsignias: state.mostrarInsignias,
    }]);
  }
  if (m === 'GET' && p === `/donantes/${ID.donante}/mision`) return send(200, premiado ? M2 : M1);
  if (m === 'GET' && p === `/donantes/${ID.donante}/insignias`) return send(200, premiado ? [{ fechaCompletada: '2026-12-10', mision: M1 }] : []);
  if (m === 'GET' && p === `/donantes/${ID.donante}/metricas`) return send(200, '0', 'application/json');
  if (m === 'PATCH' && p === `/donantes/${ID.donante}/mostrarInsignias`) { state.mostrarInsignias = b === true || b === 'true'; return send(200, {}); }
  return false;
}

function logistica(m, p, url, b, send) {
  const f = state.flags;
  if (m === 'GET' && p === '/rutas/ruta_de_hoy') {
    return send(200, [{
      uuid: ID.ruta, fecha: new Date().toISOString().slice(0, 10),
      camion: { patente: ID.patente, capacidadVolumen: 12, capacidadCarga: 1800, altura: 2.6, disponible: false },
      paradas: [
        { uuid: uuid('d'), entregas: [ID.entrega1], ruta: ID.ruta },
        { uuid: uuid('e'), entregas: [ID.entrega2], ruta: ID.ruta },
      ],
    }]);
  }
  if (m === 'GET' && p === `/rutas/${ID.ruta}/mapa`) return send(200, 'https://maps.google.com/?q=e2e');
  if (m === 'POST' && p === `/rutas/${ID.ruta}/iniciar`) { startRoute(); return send(200, {}); }
  if (m === 'GET' && p === '/entregas') return send(200, []);
  const mm = p.match(/^\/entregas\/([^/]+)(?:\/(.*))?$/);
  if (mm && state.entregas[mm[1]] !== undefined) {
    const [, id, rest] = mm;
    if (m === 'GET' && !rest) return send(200, entrega(id));
    if (m === 'PUT' && rest === 'foto') { state.fotos[id] = String(b); return send(200, {}); }
    if (m === 'POST' && rest === 'estado/entregada') {
      if (f.entregaFalla) return send(500, { message: 'logistica caida' });
      state.entregas[id] = 'ENTREGADA'; return send(200, {});
    }
    if (m === 'POST' && rest === 'estado/no_entregada') { state.entregas[id] = 'NO_RECIBIDA'; return send(200, {}); }
  }
  return false;
}

function autenticacion(m, p, url, b, send) {
  if (m === 'POST' && p === '/api/admin/usuarios') return send(201, {});
  return false;
}

function catbox(m, p, url, b, send) {
  if (m === 'POST') {
    if (state.flags.catboxFalla) return send(500, 'upload error');
    return send(200, 'https://files.catbox.moe/e2e.jpg');
  }
  return false;
}

// ---------- plumbing ----------
function serve(name, port, handler) {
  const server = http.createServer((req, res) => {
    const chunks = [];
    req.on('data', (c) => chunks.push(c));
    req.on('end', () => {
      const raw = Buffer.concat(chunks).toString('utf8');
      const url = new URL(req.url, 'http://mock');
      let body = null;
      if (raw) { try { body = JSON.parse(raw); } catch (e) { body = raw.length > 200 ? raw.slice(0, 200) : raw; } }
      state.log.push({ service: name, method: req.method, path: url.pathname, body });
      const send = (status, payload, type) => {
        const isText = typeof payload === 'string';
        res.writeHead(status, { 'Content-Type': type || (isText ? 'text/plain; charset=utf-8' : 'application/json; charset=utf-8') });
        res.end(isText ? payload : JSON.stringify(payload));
        return true;
      };
      if (!handler(req.method, url.pathname, url, body, send)) send(404, { message: `not mocked: ${req.method} ${url.pathname}` });
    });
  });
  server.on('error', (e) => console.error(`[mock ${name}] ${e.message}`));
  server.listen(port, '127.0.0.1');
  servers.push(server);
}

function startRoute() {
  Object.keys(state.entregas).forEach((id) => { if (state.entregas[id] === 'PENDIENTE') state.entregas[id] = 'EN_TRASLADO'; });
  return null;
}

module.exports = {
  start() {
    if (servers.length) return null; // Cypress may reload the config: do not bind twice
    serve('donaciones', PORTS.donaciones, donaciones);
    serve('incentivos', PORTS.incentivos, incentivos);
    serve('logistica', PORTS.logistica, logistica);
    serve('autenticacion', PORTS.autenticacion, autenticacion);
    serve('catbox', PORTS.catbox, catbox);
    return null;
  },
  stop() { servers.forEach((s) => s.close()); servers = []; return null; },
  reset() { state = fresh(); return null; },
  requests() { return state.log; },
  flag(key, value) { state.flags[key] = value; return null; },
  set(key, value) { state[key] = value; return null; },
  award() { state.awarded = true; return null; },
  startRoute,
};
