import ids from '../fixtures/ids.json';

describe('Donor: earns a badge', () => {
  beforeEach(() => {
    cy.loginAs('DONANTE', ids.donante);
  });

  it('first mission is in progress; after the incentives service awards it, it shows as completed with its badge', () => {
    cy.visit('/donante/incentivos');
    cy.contains('Donaciones Exitosas').should('be.visible');
    cy.contains('En curso').should('be.visible');
    cy.contains('Completada').should('not.exist');

    // The incentives service awards the badge (e.g. after a delivery is confirmed)
    cy.task('mock:award');
    cy.reload();

    cy.contains('Completada').should('be.visible');
    cy.contains('Donaciones Exitosas').should('be.visible');
    cy.contains('Completitud').should('be.visible'); // next mission is now the current one

    cy.visit('/donante/perfil');
    cy.contains('Donaciones Exitosas').should('be.visible'); // badge visible on the profile
  });

  it('does not show the badge on the profile when the donor chose to hide badges', () => {
    cy.task('mock:award');
    cy.task('mock:set', { key: 'mostrarInsignias', value: false });

    cy.visit('/donante/perfil');
    cy.contains('Martina Suárez').should('be.visible');
    cy.contains('Donaciones Exitosas').should('not.exist');
  });

  it('shows a notice when the incentives service is down', () => {
    cy.task('mock:flag', { key: 'incentivosCaido', value: true });
    cy.visit('/donante/incentivos');
    cy.contains('No pudimos cargar tus incentivos en este momento.').should('be.visible');
  });
});
