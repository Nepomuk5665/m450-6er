import { expect, test } from '@playwright/test';

test.describe('Startseite', () => {
  test('zeigt Titel, Logo und Navigation', async ({ page }) => {
    await page.goto('/');

    await expect(page).toHaveTitle('TBZ Students');
    await expect(page.getByAltText('Responsive image')).toBeVisible();
    await expect(page.getByRole('link', { name: 'List Students' })).toBeVisible();
    await expect(page.getByRole('link', { name: 'Add Students' })).toBeVisible();
  });
});

test.describe('Studentenliste', () => {
  test('zeigt die Studenten vom Backend in der Tabelle', async ({ page }) => {
    await page.goto('/');
    await page.getByRole('link', { name: 'List Students' }).click();

    await expect(page).toHaveURL(/\/students$/);
    const table = page.getByRole('table');
    await expect(table.getByRole('columnheader')).toHaveText(['#', 'Name', 'Email']);
    for (const name of ['Jonas', 'Patrick', 'Yves', 'Peter', 'Ann']) {
      await expect(table.getByRole('cell', { name, exact: true })).toBeVisible();
    }
  });

  test('E-Mail ist ein mailto Link', async ({ page }) => {
    await page.goto('/students');

    await expect(page.getByRole('link', { name: 'jonas@tbz.ch' })).toHaveAttribute('href', 'mailto:jonas@tbz.ch');
  });
});

test.describe('Student hinzufügen', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/');
    await page.getByRole('link', { name: 'Add Students' }).click();
    await expect(page).toHaveURL(/\/addstudents$/);
  });

  test('leeres Formular: Submit ist gesperrt und Hinweise sind sichtbar', async ({ page }) => {
    await expect(page.getByRole('button', { name: 'Submit' })).toBeDisabled();
    await expect(page.getByText('Name is required')).toBeVisible();
    await expect(page.getByText('Email is required')).toBeVisible();
  });

  test('nur Name ausgefüllt: Submit bleibt gesperrt', async ({ page }) => {
    await page.getByLabel('Name').fill('Nur Name');

    await expect(page.getByText('Name is required')).toBeHidden();
    await expect(page.getByText('Email is required')).toBeVisible();
    await expect(page.getByRole('button', { name: 'Submit' })).toBeDisabled();
  });

  test('neuer Student wird gespeichert und in der Liste angezeigt', async ({ page }) => {
    const name = `E2E-${Date.now()}`;
    const email = `${name.toLowerCase()}@tbz.ch`;

    await page.getByLabel('Name').fill(name);
    await page.getByLabel('Email').fill(email);
    await expect(page.getByRole('button', { name: 'Submit' })).toBeEnabled();
    await page.getByRole('button', { name: 'Submit' }).click();

    // Nach dem Speichern leitet die App auf die Liste weiter
    await expect(page).toHaveURL(/\/students$/);
    const row = page.getByRole('row').filter({ hasText: name });
    await expect(row).toBeVisible();
    await expect(row.getByRole('link', { name: email })).toBeVisible();
  });

  test('gespeicherter Student ist auch nach dem Neuladen noch da', async ({ page }) => {
    const name = `Reload-${Date.now()}`;

    await page.getByLabel('Name').fill(name);
    await page.getByLabel('Email').fill('reload@tbz.ch');
    await page.getByRole('button', { name: 'Submit' }).click();
    await expect(page).toHaveURL(/\/students$/);

    await page.reload();

    await expect(page.getByRole('cell', { name, exact: true })).toBeVisible();
  });
});
