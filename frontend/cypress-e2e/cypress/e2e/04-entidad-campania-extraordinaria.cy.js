import ids from '../fixtures/ids.json';

describe('Beneficiary entity: create an extraordinary campaign', () => {
  const FORM = '/entidad/mis-necesidades';

  beforeEach(() => {
    cy.loginAs('ENTIDAD_BENEFICIARIA', ids.entidad);
    cy.visit(FORM);
  });

  function completarNecesidad() {
    cy.fillField('categoria', 'Alimentos');
    cy.fillField('subcategoria', '5');
    cy.fillField('bien', '100'); // "Fideos secos", belongs to subcategory 5
    cy.fillField('cantidad', 20);
    cy.fillField('descripcion', 'Familias afectadas por la inundación');
    cy.fillField('tipo', 'EXTRAORDINARIA');
    cy.fillField('situacion', 'Inundación en el barrio');
    cy.submitForm(FORM);
  }

  it('publishes the need once and lists it as "Abierta"', () => {
    completarNecesidad();

    cy.contains('Necesidad registrada correctamente.').should('be.visible');
    cy.contains('No perecederos').should('be.visible');
    cy.contains('20 kg').should('be.visible');
    cy.contains('Abierta').should('be.visible');
    cy.contains('Extraordinaria').should('be.visible');

    cy.mockRequests().then((log) => {
      const post = log.find((r) => r.method === 'POST' && r.path === `/entidadesBeneficiarias/${ids.entidad}/necesidadesExtraordinarias`);
      expect(post, 'POST necesidadesExtraordinarias').to.exist;
      expect(post.body.necesidades).to.deep.eq([{ subcategoria: 5, cantidadNecesaria: 20 }]);
      expect(post.body.descripcion).to.eq('Fideos secos: Familias afectadas por la inundación');
      expect(post.body.situacionExcepcional).to.eq('Inundación en el barrio');
      // it is NOT a recurrent campaign
      expect(log.some((r) => r.path.endsWith('/necesidadesRecurrentes') && r.method === 'POST')).to.eq(false);
    });
  });

  it('shows an error and lists nothing when the donations service rejects the campaign', () => {
    cy.task('mock:flag', { key: 'necesidadFalla', value: true });
    completarNecesidad();

    cy.contains('No pudimos registrar la necesidad. Intentá de nuevo.').should('be.visible');
    cy.contains('Necesidad registrada correctamente.').should('not.exist');
    cy.contains('20 kg').should('not.exist');
  });
});
