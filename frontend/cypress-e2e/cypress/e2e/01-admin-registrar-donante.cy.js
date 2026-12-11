import ids from '../fixtures/ids.json';

describe('Admin: register a donor', () => {
  beforeEach(() => {
    cy.loginAs('ADMIN');
    cy.visit('/admin/donantes/nuevo');
  });

  function completarFormulario() {
    cy.fillField('tipo', 'Persona humana');
    cy.fillField('tipoDocumento', 'DNI');
    cy.fillField('documento', '30111222');
    cy.fillField('nombre', 'Ana');
    cy.fillField('apellido', 'Pérez');
    cy.fillField('edad', 34);
    cy.fillField('email', 'ana.perez@example.com');
    cy.fillField('telefono', '1144445555');
    cy.fillField('calle', 'Av. Hipólito Yrigoyen');
    cy.fillField('altura', '4785');
    cy.fillField('provincia', '1');
    cy.fillField('ciudad', '10'); // loaded by JS from /ubicaciones/provincias/1/ciudades
    cy.submitForm('/admin/donantes/nuevo');
  }

  it('registers the donor and creates its login user (role DONANTE)', () => {
    completarFormulario();

    cy.contains('Donante registrado correctamente.').should('be.visible');

    cy.mockRequests().then((log) => {
      const alta = log.find((r) => r.service === 'donaciones' && r.method === 'POST' && r.path === '/donantes/humanos');
      expect(alta, 'POST /donantes/humanos').to.exist;
      expect(alta.body.mail).to.eq('ana.perez@example.com');
      expect(alta.body.nombreYApellido).to.eq('Ana Pérez');
      expect(alta.body.documento).to.deep.eq({ tipoDocumento: 'DNI', numeroDocumento: '30111222' });
      expect(alta.body.direccion.ciudadId).to.eq(10);

      const contacto = log.find((r) => r.path.endsWith('/contactos') && r.method === 'POST');
      expect(contacto.body).to.deep.eq({ direccion: '1144445555', tipoContacto: 'TELEFONO' });

      const usuario = log.find((r) => r.service === 'autenticacion' && r.path === '/api/admin/usuarios');
      expect(usuario, 'POST /api/admin/usuarios').to.exist;
      expect(usuario.body.rol).to.eq('DONANTE');
      expect(usuario.body.email).to.eq('ana.perez@example.com');
    });
  });

  it('shows an error and creates no user when the donor already exists (409)', () => {
    cy.task('mock:flag', { key: 'donanteDuplicado', value: true });
    completarFormulario();

    cy.contains('No pudimos registrar al donante: ya hay un donante activo con ese email.').should('be.visible');
    cy.mockRequests().then((log) => {
      expect(log.some((r) => r.path === '/api/admin/usuarios')).to.eq(false);
    });
  });

  it('asks for province and city when they are missing', () => {
    cy.fillField('tipo', 'Persona humana');
    cy.fillField('documento', '30111222');
    cy.fillField('nombre', 'Ana');
    cy.fillField('email', 'ana.perez@example.com');
    cy.submitForm('/admin/donantes/nuevo');

    // either the browser blocks the submit (required) or the server answers with this message
    cy.url().should('include', '/admin/donantes/nuevo');
    cy.mockRequests().then((log) => {
      expect(log.some((r) => r.path === '/donantes/humanos')).to.eq(false);
    });
  });
});
