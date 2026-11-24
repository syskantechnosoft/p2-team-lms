import {
  AuthResponse,
  User,
  Course,
  CourseContent,
  CourseModule,
  Lesson,
  Enrolment,
  Assessment,
  Attempt,
  Review,
  CourseRatingSummary,
  Notification,
  AdminDashboardSummary,
} from '@/types';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080/api/v1';

class ApiClient {
  private getToken(): string | null {
    if (typeof window !== 'undefined') {
      return localStorage.getItem('lms_token');
    }
    return null;
  }

  private async request<T>(endpoint: string, options: RequestInit = {}): Promise<T> {
    const token = this.getToken();
    const headers: Record<string, string> = {
      'Content-Type': 'application/json',
      Accept: 'application/json',
      ...((options.headers as Record<string, string>) || {}),
    };

    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }

    const url = endpoint.startsWith('http') ? endpoint : `${API_BASE_URL}${endpoint}`;

    try {
      const response = await fetch(url, {
        ...options,
        headers,
      });

      const json = await response.json().catch(() => ({}));

      if (!response.ok) {
        const errorMsg = json.message || json.code || `HTTP error ${response.status}`;
        throw new Error(errorMsg);
      }

      return (json.data !== undefined ? json.data : json) as T;
    } catch (err: any) {
      console.error(`API Error on ${endpoint}:`, err.message);
      throw err;
    }
  }

  // Auth & Identity
  async register(data: any): Promise<AuthResponse> {
    return this.request<AuthResponse>('/auth/register', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  }

  async login(credentials: any): Promise<AuthResponse> {
    return this.request<AuthResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify(credentials),
    });
  }

  async getCurrentProfile(): Promise<User> {
    return this.request<User>('/users/me');
  }

  async updateProfile(data: { fullName: string }): Promise<User> {
    return this.request<User>('/users/me', {
      method: 'PUT',
      body: JSON.stringify(data),
    });
  }

  async getAllUsers(teamId?: string): Promise<User[]> {
    const query = teamId ? `?teamId=${teamId}` : '';
    return this.request<User[]>(`/users${query}`);
  }

  async assignRole(userId: number, role: string): Promise<User> {
    return this.request<User>(`/users/${userId}/roles`, {
      method: 'POST',
      body: JSON.stringify({ role }),
    });
  }

  async changeStatus(userId: number, status: string): Promise<User> {
    return this.request<User>(`/users/${userId}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    });
  }

  // Courses
  async getCourses(query?: string, category?: string, status?: string): Promise<Course[]> {
    const params = new URLSearchParams();
    if (query) params.append('query', query);
    if (category) params.append('category', category);
    if (status) params.append('status', status);
    const qs = params.toString() ? `?${params.toString()}` : '';
    return this.request<Course[]>(`/courses${qs}`);
  }

  async getCourseById(id: number): Promise<Course> {
    return this.request<Course>(`/courses/${id}`);
  }

  async createCourse(data: any): Promise<Course> {
    return this.request<Course>('/courses', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  }

  async updateCourse(id: number, data: any): Promise<Course> {
    return this.request<Course>(`/courses/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    });
  }

  async publishCourse(id: number): Promise<Course> {
    return this.request<Course>(`/courses/${id}/publish`, {
      method: 'PATCH',
    });
  }

  async archiveCourse(id: number): Promise<Course> {
    return this.request<Course>(`/courses/${id}/archive`, {
      method: 'PATCH',
    });
  }

  async getMyCourses(): Promise<Course[]> {
    return this.request<Course[]>('/courses/my-courses');
  }

  // Content
  async getCourseContent(courseId: number): Promise<CourseContent> {
    return this.request<CourseContent>(`/courses/${courseId}/content`);
  }

  async createModule(courseId: number, data: any): Promise<CourseModule> {
    return this.request<CourseModule>(`/courses/${courseId}/modules`, {
      method: 'POST',
      body: JSON.stringify(data),
    });
  }

  async addLesson(moduleId: number, data: any): Promise<Lesson> {
    return this.request<Lesson>(`/modules/${moduleId}/lessons`, {
      method: 'POST',
      body: JSON.stringify(data),
    });
  }

  async updateLessonProgress(lessonId: number, status: string = 'COMPLETED'): Promise<any> {
    return this.request(`/lessons/${lessonId}/progress`, {
      method: 'POST',
      body: JSON.stringify({ status }),
    });
  }

  // Enrolment & Assessment
  async enrolCourse(courseId: number, teamId?: string): Promise<Enrolment> {
    return this.request<Enrolment>(`/courses/${courseId}/enrolments`, {
      method: 'POST',
      body: JSON.stringify({ teamId }),
    });
  }

  async getMyEnrolments(): Promise<Enrolment[]> {
    return this.request<Enrolment[]>('/enrolments/my-enrolments');
  }

  async getCourseEnrolments(courseId: number): Promise<Enrolment[]> {
    return this.request<Enrolment[]>(`/courses/${courseId}/enrolments`);
  }

  async getAssessment(courseId: number): Promise<Assessment> {
    return this.request<Assessment>(`/courses/${courseId}/assessments`);
  }

  async createAssessment(courseId: number, data: any): Promise<Assessment> {
    return this.request<Assessment>(`/courses/${courseId}/assessments`, {
      method: 'POST',
      body: JSON.stringify(data),
    });
  }

  async submitAttempt(assessmentId: number, answers: Record<number, string>): Promise<Attempt> {
    return this.request<Attempt>(`/assessments/${assessmentId}/attempts`, {
      method: 'POST',
      body: JSON.stringify({ answers }),
    });
  }

  async getMyAttempts(assessmentId: number): Promise<Attempt[]> {
    return this.request<Attempt[]>(`/assessments/${assessmentId}/my-attempts`);
  }

  // Reviews
  async createReview(enrolmentId: number, data: { rating: number; comment: string }): Promise<Review> {
    return this.request<Review>(`/enrolments/${enrolmentId}/reviews`, {
      method: 'POST',
      body: JSON.stringify(data),
    });
  }

  async getCourseReviews(courseId: number): Promise<Review[]> {
    return this.request<Review[]>(`/courses/${courseId}/reviews`);
  }

  async getRatingSummary(courseId: number): Promise<CourseRatingSummary> {
    return this.request<CourseRatingSummary>(`/courses/${courseId}/rating-summary`);
  }

  async moderateReview(reviewId: number, status: string): Promise<Review> {
    return this.request<Review>(`/admin/reviews/${reviewId}/moderate`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    });
  }

  async getPendingReviews(): Promise<Review[]> {
    return this.request<Review[]>('/admin/reviews/pending');
  }

  // Notifications
  async getNotifications(): Promise<Notification[]> {
    return this.request<Notification[]>('/notifications');
  }

  async markNotificationRead(id: number): Promise<Notification> {
    return this.request<Notification>(`/notifications/${id}/read`, {
      method: 'PATCH',
    });
  }

  async markAllNotificationsRead(): Promise<void> {
    return this.request<void>('/notifications/read-all', {
      method: 'PATCH',
    });
  }

  async getUnreadNotificationCount(): Promise<{ unreadCount: number }> {
    return this.request<{ unreadCount: number }>('/notifications/unread-count');
  }

  // Admin Reports
  async getAdminDashboardSummary(teamId?: string): Promise<AdminDashboardSummary> {
    const query = teamId ? `?teamId=${teamId}` : '';
    return this.request<AdminDashboardSummary>(`/admin/reports/summary${query}`);
  }
}

export const api = new ApiClient();
