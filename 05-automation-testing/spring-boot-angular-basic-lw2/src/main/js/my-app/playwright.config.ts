import { defineConfig, devices } from '@playwright/test';

/**
 * End-to-End Tests für das Angular GUI.
 * Playwright startet vor den Tests das Spring Boot Backend (Port 8081) und das Angular Frontend (Port 4200),
 * falls sie nicht schon laufen.
 *
 * Ausführen:   npx playwright test
 * Mit Browser: npx playwright test --headed
 * UI Modus:    npx playwright test --ui
 * Report:      npx playwright show-report
 */
export default defineConfig({
  testDir: './e2e',
  fullyParallel: false,
  workers: 1,
  retries: 0,
  reporter: [['list'], ['html', { open: 'never' }]],
  use: {
    baseURL: 'http://localhost:4200',
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
    video: 'retain-on-failure',
  },
  projects: [
    { name: 'chromium', use: { ...devices['Desktop Chrome'] } },
  ],
  webServer: [
    {
      command: 'mvn -q spring-boot:run',
      cwd: '../../../..',
      url: 'http://localhost:8081/students',
      reuseExistingServer: true,
      timeout: 120_000,
    },
    {
      command: 'npm start',
      url: 'http://localhost:4200',
      reuseExistingServer: true,
      timeout: 120_000,
    },
  ],
});
