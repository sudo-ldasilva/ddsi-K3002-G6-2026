import ids from '../fixtures/ids.json';

describe('Chofer: update a delivery', () => {
  const formEntrega = (id) => `form[action$="/chofer/entregas/${id}"]`;

  beforeEach(() => {
    // for the chofer, referencia_id is the truck plate
    cy.loginAs('CHOFER', ids.patente);
    cy.visit('/chofer/mis-rutas');
  });

  it('starts the route, then marks both deliveries as delivered with a photo', () => {
    cy.contains('Comedor Los Pibes de Lugano').should('be.visible');

    cy.submitForm(`/chofer/rutas/${ids.ruta}/iniciar`);
    cy.contains('Recorrido iniciado. Logística ya fue notificada.').should('be.visible');

    // delivery 1
    cy.fillField('estado', 'ENTREGADA', formEntrega(ids.entrega1));
    cy.attachPhoto('foto', formEntrega(ids.entrega1));
    cy.submitForm(`/chofer/entregas/${ids.entrega1}`);
    cy.contains('Entrega entregada. Seguí con la próxima.').should('be.visible');

    // delivery 2 (the last one completes the route)
    cy.fillField('estado', 'ENTREGADA', formEntrega(ids.entrega2));
    cy.attachPhoto('foto', formEntrega(ids.entrega2));
    cy.submitForm(`/chofer/entregas/${ids.entrega2}`);
    cy.contains('Ruta completada.').should('be.visible');

    cy.mockRequests().then((log) => {
      const foto = log.find((r) => r.method === 'PUT' && r.path === `/entregas/${ids.entrega1}/foto`);
      expect(foto.body).to.eq('https://files.catbox.moe/e2e.jpg'); // the Catbox link is what logistics stores
      expect(log.some((r) => r.method === 'POST' && r.path === `/entregas/${ids.entrega1}/estado/entregada`)).to.eq(true);
      expect(log.some((r) => r.method === 'POST' && r.path === `/entregas/${ids.entrega2}/estado/entregada`)).to.eq(true);
    });
  });

  it('shows an error and keeps the delivery pending when logistics fails', () => {
    cy.task('mock:startRoute');
    cy.task('mock:flag', { key: 'entregaFalla', value: true });
    cy.visit('/chofer/mis-rutas');

    cy.fillField('estado', 'ENTREGADA', formEntrega(ids.entrega1));
    cy.attachPhoto('foto', formEntrega(ids.entrega1));
    cy.submitForm(`/chofer/entregas/${ids.entrega1}`);

    cy.contains('No pudimos actualizar la entrega. Intentá de nuevo.').should('be.visible');
    cy.contains('Ruta completada.').should('not.exist');
  });

  it('shows an error when the photo cannot be uploaded to Catbox', () => {
    cy.task('mock:startRoute');
    cy.task('mock:flag', { key: 'catboxFalla', value: true });
    cy.visit('/chofer/mis-rutas');

    cy.fillField('estado', 'ENTREGADA', formEntrega(ids.entrega1));
    cy.attachPhoto('foto', formEntrega(ids.entrega1));
    cy.submitForm(`/chofer/entregas/${ids.entrega1}`);

    cy.contains('No pudimos actualizar la entrega. Intentá de nuevo.').should('be.visible');
    cy.mockRequests().then((log) => {
      expect(log.some((r) => r.path.endsWith('/estado/entregada'))).to.eq(false);
    });
  });
});
