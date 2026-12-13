import './commands';

beforeEach(() => {
  cy.task('mock:reset'); // clean state and no failure switches for every test
});

// If a test fails, print what the frontend actually sent to the (fake) services
afterEach(function () {
  if (this.currentTest.state === 'failed') {
    cy.task('mock:dump', this.currentTest.title);
  }
});
