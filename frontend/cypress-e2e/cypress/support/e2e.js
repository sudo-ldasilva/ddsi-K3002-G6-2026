import './commands';

beforeEach(() => {
  cy.task('mock:reset'); // clean state and no failure switches for every test
});
