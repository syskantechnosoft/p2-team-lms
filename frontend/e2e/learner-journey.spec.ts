import { test, expect } from '@playwright/test';

test.describe('Learner Journey & Interactive Player', () => {
  test('should redirect unauthenticated visitor attempting to access dashboard', async ({ page }) => {
    await page.goto('/dashboard/learner');
    // Expect redirection to login
    await expect(page).toHaveURL(/.*login/);
  });

  test('should display empty or populated view on learner dashboard when logged in', async ({ page }) => {
    // Mock user in localStorage before loading
    await page.addInitScript(() => {
      localStorage.setItem('lms_token', 'mock-jwt-token');
      localStorage.setItem(
        'lms_user',
        JSON.stringify({
          id: 3,
          username: 'learner1',
          email: 'learner1@example.com',
          fullName: 'Learner One',
          roles: ['ROLE_LEARNER'],
          teamId: 'team-1',
          status: 'ACTIVE',
        })
      );
    });

    await page.goto('/dashboard/learner');
    await expect(page.locator('[data-testid="learner-greeting"]')).toBeVisible();
    await expect(page.locator('text=Learner Headquarters')).toBeVisible();
  });
});
