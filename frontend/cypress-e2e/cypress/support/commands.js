// Logs in through the dev-only endpoint (profile "dev"), no Google/Keycloak needed.
Cypress.Commands.add('loginAs', (rol, referenciaId) => {
  const ref = referenciaId ? `&referenciaId=${referenciaId}` : '';
  cy.visit(`/dev/ingresar?rol=${rol}${ref}`);
});

// Fills a field by its name attribute (the @RequestParam / form property name of the controller),
// whatever the widget is: input, select, radio/checkbox or hidden input.
Cypress.Commands.add('fillField', (name, value, scope = 'body') => {
  cy.get(scope).find(`[name="${name}"]`).then(($els) => {
    const first = $els[0];
    const tag = first.tagName.toLowerCase();
    const type = (first.type || '').toLowerCase();
    if (tag === 'select') {
      cy.wrap($els.first()).select(String(value), { force: true });
    } else if (type === 'radio' || type === 'checkbox') {
      cy.wrap($els.filter(`[value="${value}"]`).first()).check({ force: true });
    } else if (type === 'hidden') {
      cy.wrap($els.first()).invoke('val', value);
    } else {
      cy.wrap($els.first()).clear({ force: true }).type(String(value), { force: true });
    }
  });
});

// Attaches a tiny in-memory PNG to <input type="file" name="...">
const PNG_1PX = 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==';
Cypress.Commands.add('attachPhoto', (name, scope = 'body') => {
  cy.get(scope).find(`input[type="file"][name="${name}"]`).selectFile(
    { contents: Cypress.Buffer.from(PNG_1PX, 'base64'), fileName: 'foto.png', mimeType: 'image/png' },
    { force: true }
  );
});

// Submits the form whose action ends with the given path. Reports (in the terminal) any invalid field
// that would make the browser block the submit, and fills empty required <select>s with their first option.
Cypress.Commands.add('submitForm', (actionEndsWith) => {
  const sel = `form[action$="${actionEndsWith}"]`;
  cy.get(sel).first().then(($form) => {
    $form.find(':invalid').toArray().forEach((el) => {
      if (el.tagName === 'SELECT' && !el.value) {
        const opt = Array.from(el.options).find((o) => o.value);
        if (opt) { el.value = opt.value; el.dispatchEvent(new Event('change', { bubbles: true })); }
      }
    });
    const pendientes = $form.find(':invalid').toArray().map((e) => e.name || e.id || e.tagName);
    cy.task('log', pendientes.length
      ? `[submitForm ${actionEndsWith}] campos invalidos que bloquean el envio: ${pendientes.join(', ')}`
      : `[submitForm ${actionEndsWith}] formulario valido, se envia`);
  });
  cy.get(sel).first().find('[type="submit"], button:not([type])').first().click({ force: true });
});

// Request log of the fake services: cy.mockRequests().then(log => ...)
Cypress.Commands.add('mockRequests', () => cy.task('mock:requests'));
