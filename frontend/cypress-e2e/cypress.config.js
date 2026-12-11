const { defineConfig } = require('cypress');
const mock = require('./cypress/mock/servers');

module.exports = defineConfig({
  e2e: {
    // Frontend started with: SPRING_PROFILES_ACTIVE=dev,e2e
    baseUrl: 'http://127.0.0.1:8084',
    specPattern: 'cypress/e2e/**/*.cy.js',
    supportFile: 'cypress/support/e2e.js',
    video: false,
    defaultCommandTimeout: 8000,
    setupNodeEvents(on) {
      // "Plugin": starts the fake donaciones / incentivos / logistica / autenticacion / catbox
      // services and exposes them to the specs as cy.task(...)
      mock.start();
      on('task', {
        'mock:reset': () => mock.reset(),
        'mock:requests': () => mock.requests(),
        'mock:flag': ({ key, value }) => mock.flag(key, value),
        'mock:set': ({ key, value }) => mock.set(key, value),
        'mock:award': () => mock.award(),
        'mock:startRoute': () => mock.startRoute(),
      });
      on('after:run', () => mock.stop());
    },
  },
});
