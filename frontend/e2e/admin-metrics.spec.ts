import { test, expect } from '@playwright/test';

test.describe('Admin Control & System Metrics', () => {
  test('should redirect non-admin from admin dashboard', async ({ page }) => {
    // Mock standard learner user
    await page.addInitScript(() => {
      localStorage.setItem('lms_token', 'mock-token');
      localStorage.setItem(
        'lms_user',
        JSON.stringify({
          id: 3,
          username: 'learner1',
          roles: ['ROLE_LEARNER'],
          teamId: 'team-1',
          status: 'ACTIVE',
        })
      );
    });

    await page.goto('/dashboard/admin');
    await expect(page).toHaveURL(/.*dashboard\/learner/);
  });

  test('should allow admin to access dashboard and switch tabs', async ({ page }) => {
    // Mock admin user
    await page.addInitScript(() => {
      localStorage.setItem('lms_token', 'mock-admin-token');
      localStorage.setItem(
        'lms_user',
        JSON.stringify({
          id: 1,
          username: 'admin',
          roles: ['ROLE_ADMIN'],
          teamId: 'team-1',
          status: 'ACTIVE',
        })
      );
    });

    await page.goto('/dashboard/admin');
    await expect(page.locator('[data-testid="admin-panel-title"]')).toContainText('System Administration');

    // Switch to User Management tab
    const usersTab = page.locator('[data-testid="tab-users"]');
    await expect(usersTab).toBeVisible();
    await usersTab.click();

    // Switch to Review Moderation tab
    const reviewsTab = page.locator('[data-testid="tab-reviews"]');
    await expect(reviewsTab).toBeVisible();
    await reviewsTab.click();
  });
});
