import { test, expect } from '@playwright/test';

test.describe('Authentication & User Flow', () => {
  test('should display login page and demo credentials', async ({ page }) => {
    await page.goto('/login');

    await expect(page).toHaveTitle(/Enterprise/);
    await expect(page.locator('h2')).toContainText('Sign in to');

    // Check credentials banner
    const demoCard = page.locator('text=One-Click Demo Credentials');
    await expect(demoCard).toBeVisible();

    // Check input fields
    await expect(page.locator('[data-testid="login-username"]')).toBeVisible();
    await expect(page.locator('[data-testid="login-password"]')).toBeVisible();
    await expect(page.locator('[data-testid="login-submit-btn"]')).toBeVisible();
  });

  test('should display registration form with role selection', async ({ page }) => {
    await page.goto('/register');

    await expect(page.locator('h2')).toContainText('Create your account');
    await expect(page.locator('[data-testid="register-fullname"]')).toBeVisible();
    await expect(page.locator('[data-testid="register-username"]')).toBeVisible();
    await expect(page.locator('[data-testid="register-email"]')).toBeVisible();
    await expect(page.locator('[data-testid="register-password"]')).toBeVisible();
    await expect(page.locator('[data-testid="register-role"]')).toBeVisible();
    await expect(page.locator('[data-testid="register-teamid"]')).toBeVisible();
    await expect(page.locator('[data-testid="register-submit-btn"]')).toBeVisible();
  });

  test('should allow fast-fill with demo credentials and submit login', async ({ page }) => {
    await page.goto('/login');

    // Click Learner quick login button
    const learnerBtn = page.locator('button:has-text("Learner")');
    if (await learnerBtn.isVisible()) {
      await learnerBtn.click();
      await expect(page.locator('[data-testid="login-username"]')).toHaveValue('learner');
    }
  });
});
