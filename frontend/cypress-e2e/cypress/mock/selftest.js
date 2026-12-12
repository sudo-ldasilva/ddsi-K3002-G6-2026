'use strict';
// Prueba rapida SIN Cypress ni navegador: ejecuta los 4 flujos contra el front simulado y los servicios falsos.
// Uso: npm run selftest
const mock = require('./servers');
const front = require('./fakeFront');
const ID = require('../fixtures/ids.json');
const BASE = 'http://127.0.0.1:8084';
let ok = 0, fail = 0;
const check = (name, cond) => { cond ? ok++ : fail++; console.log(`${cond ? 'PASS' : 'FAIL'}  ${name}`); };

async function login(rol, ref) {
  const r = await fetch(`${BASE}/dev/ingresar?rol=${rol}${ref ? '&referenciaId=' + ref : ''}`, { redirect: 'manual' });
  return /sid=[^;]+/.exec(r.headers.get('set-cookie'))[0];
}
const get = async (c, p) => (await fetch(BASE + p, { headers: { Cookie: c }, redirect: 'manual' })).text();
const post = (c, p, body) => fetch(BASE + p, { method: 'POST', headers: { Cookie: c }, body, redirect: 'manual' });
const urlenc = (o) => new URLSearchParams(o);
const foto = () => { const fd = new FormData(); fd.append('estado', 'ENTREGADA'); fd.append('foto', new Blob([Buffer.from('iVBORw0KGgo=', 'base64')], { type: 'image/png' }), 'foto.png'); return fd; };

(async () => {
  mock.start(); front.start(); await new Promise((r) => setTimeout(r, 300));
  const donante = { tipo: 'Persona humana', tipoDocumento: 'DNI', documento: '30111222', nombre: 'Ana', apellido: 'Pérez', edad: '34', email: 'ana.perez@example.com', telefono: '1144445555', calle: 'Av. X', altura: '10', provincia: '1', ciudad: '10' };

  mock.reset(); let c = await login('ADMIN');
  let h = await (await post(c, '/admin/donantes/nuevo', urlenc(donante))).text();
  check('1 admin: mensaje de exito', h.includes('Donante registrado correctamente.'));
  let log = mock.requests();
  check('1 admin: POST /donantes/humanos y usuario DONANTE', log.some((r) => r.path === '/donantes/humanos' && r.body.nombreYApellido === 'Ana Pérez') && log.some((r) => r.path === '/api/admin/usuarios' && r.body.rol === 'DONANTE'));
  mock.reset(); mock.flag('donanteDuplicado', true);
  h = await (await post(c, '/admin/donantes/nuevo', urlenc(donante))).text();
  check('1 admin: error 409 y sin usuario', h.includes('ya hay un donante activo con ese email.') && !mock.requests().some((r) => r.path === '/api/admin/usuarios'));

  mock.reset(); c = await login('CHOFER', ID.patente);
  h = await get(c, '/chofer/mis-rutas');
  check('2 chofer: ve la ruta y el boton de iniciar', h.includes('Comedor Los Pibes de Lugano') && h.includes('/iniciar'));
  await post(c, `/chofer/rutas/${ID.ruta}/iniciar`, '');
  h = await get(c, '/chofer/mis-rutas');
  check('2 chofer: recorrido iniciado', h.includes('Recorrido iniciado. Logística ya fue notificada.'));
  await post(c, `/chofer/entregas/${ID.entrega1}`, foto());
  h = await get(c, '/chofer/mis-rutas');
  check('2 chofer: 1ra entrega', h.includes('Entrega entregada. Seguí con la próxima.'));
  await post(c, `/chofer/entregas/${ID.entrega2}`, foto());
  h = await get(c, '/chofer/mis-rutas');
  check('2 chofer: ruta completada', h.includes('Ruta completada.'));
  log = mock.requests();
  check('2 chofer: link de Catbox a logistica', log.some((r) => r.method === 'PUT' && r.path === `/entregas/${ID.entrega1}/foto` && r.body === 'https://files.catbox.moe/e2e.jpg'));
  mock.reset(); mock.startRoute(); mock.flag('entregaFalla', true);
  await post(c, `/chofer/entregas/${ID.entrega1}`, foto());
  h = await get(c, '/chofer/mis-rutas');
  check('2 chofer: error si logistica falla', h.includes('No pudimos actualizar la entrega. Intentá de nuevo.') && !h.includes('Ruta completada.'));

  mock.reset(); c = await login('DONANTE', ID.donante);
  h = await get(c, '/donante/incentivos');
  check('3 donante: mision en curso, nada completado', h.includes('En curso') && !h.includes('Completada'));
  mock.award(); h = await get(c, '/donante/incentivos');
  check('3 donante: mision completada', h.includes('Completada') && h.includes('Completitud'));
  h = await get(c, '/donante/perfil');
  check('3 donante: insignia en el perfil', h.includes('Donaciones Exitosas'));
  mock.set('mostrarInsignias', false); h = await get(c, '/donante/perfil');
  check('3 donante: insignia oculta', h.includes('Martina Suárez') && !h.includes('Donaciones Exitosas'));
  mock.flag('incentivosCaido', true); h = await get(c, '/donante/incentivos');
  check('3 donante: aviso si incentivos cae', h.includes('No pudimos cargar tus incentivos en este momento.'));

  mock.reset(); c = await login('ENTIDAD_BENEFICIARIA', ID.entidad);
  const nec = { categoria: 'Alimentos', subcategoria: '5', bien: '100', cantidad: '20', descripcion: 'Familias afectadas por la inundación', tipo: 'EXTRAORDINARIA', situacion: 'Inundación en el barrio' };
  await post(c, '/entidad/mis-necesidades', urlenc(nec));
  h = await get(c, '/entidad/mis-necesidades');
  check('4 entidad: necesidad registrada y listada', h.includes('Necesidad registrada correctamente.') && h.includes('20 kg') && h.includes('Extraordinaria'));
  log = mock.requests().find((r) => r.method === 'POST' && r.path.endsWith('/necesidadesExtraordinarias'));
  check('4 entidad: body enviado', log && log.body.descripcion === 'Fideos secos: Familias afectadas por la inundación' && log.body.necesidades[0].cantidadNecesaria === 20);
  mock.reset(); mock.flag('necesidadFalla', true);
  await post(c, '/entidad/mis-necesidades', urlenc(nec));
  h = await get(c, '/entidad/mis-necesidades');
  check('4 entidad: error si el servicio falla', h.includes('No pudimos registrar la necesidad. Intentá de nuevo.') && !h.includes('20 kg'));

  console.log(`\n${ok} OK, ${fail} con fallo`);
  mock.stop(); front.stop(); process.exit(fail ? 1 : 0);
})();
