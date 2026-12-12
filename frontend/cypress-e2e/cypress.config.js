const { defineConfig } = require('cypress');
const mock = require('./cypress/mock/servers');
const fakeFront = require('./cypress/mock/fakeFront');

// Por defecto todo es simulado (servicios + front). Con E2E_FRONT=real se usa el front real en el puerto 8084.
const usarFrontReal = process.env.E2E_FRONT === 'real';

module.exports = defineConfig({
  e2e: {
    // Front: simulado por defecto (cypress/mock/fakeFront.js); real con E2E_FRONT=real
    baseUrl: 'http://127.0.0.1:8084',
    specPattern: 'cypress/e2e/**/*.cy.js',
    supportFile: 'cypress/support/e2e.js',
    video: false,
    defaultCommandTimeout: 8000,
    setupNodeEvents(on) {
      // "Plugin": starts the fake donaciones / incentivos / logistica / autenticacion / catbox
      // services and exposes them to the specs as cy.task(...)
      mock.start();
      if (!usarFrontReal) fakeFront.start();
      on('task', {
        'mock:reset': () => mock.reset(),
        'mock:requests': () => mock.requests(),
        'mock:flag': ({ key, value }) => mock.flag(key, value),
        'mock:set': ({ key, value }) => mock.set(key, value),
        'mock:award': () => mock.award(),
        'mock:startRoute': () => mock.startRoute(),
        log: (msg) => { console.log(msg); return null; },
        'mock:dump': (titulo) => {
          console.log(`\n--- Requests recibidas por los servicios falsos (fallo: ${titulo}) ---`);
          mock.requests().forEach((r) => console.log(`${r.service.padEnd(13)} ${r.method.padEnd(6)} ${r.path}  ${r.body ? JSON.stringify(r.body).slice(0, 160) : ''}`));
          console.log('--- fin ---\n');
          return null;
        },
      });
      on('after:run', () => { mock.stop(); fakeFront.stop(); });
    },
  },
});
