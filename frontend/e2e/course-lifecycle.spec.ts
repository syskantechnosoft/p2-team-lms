import { test, expect } from '@playwright/test';

test.describe('Course Lifecycle & Catalog', () => {
  test('should render homepage with hero CTA and features', async ({ page }) => {
    await page.goto('/');

    await expect(page.locator('h1')).toContainText('High-Performance Learning');
    const exploreBtn = page.locator('a:has-text("Explore Catalogue")');
    await expect(exploreBtn).toBeVisible();

    await exploreBtn.click();
    await expect(page).toHaveURL(/.*courses/);
  });

  test('should display course catalogue with search and category filters', async ({ page }) => {
    await page.goto('/courses');

    await expect(page.locator('h1')).toContainText('Course Catalogue');
    await expect(page.locator('[data-testid="course-search-input"]')).toBeVisible();

    // Verify category filter buttons
    const catAll = page.locator('[data-testid="category-filter-all"]');
    await expect(catAll).toBeVisible();

    const catSoftware = page.locator('[data-testid="category-filter-software-engineering"]');
    await expect(catSoftware).toBeVisible();

    // Click category filter
    await catSoftware.click();
  });
});
