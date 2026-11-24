export interface User {
  id: number;
  username: string;
  email: string;
  fullName: string;
  roles: string[];
  teamId: string;
  status: string;
}

export interface AuthResponse {
  token: string;
  type: string;
  id: number;
  username: string;
  email: string;
  fullName: string;
  teamId: string;
  roles: string[];
}

export interface Course {
  id: number;
  teamId: string;
  trainerId: number;
  trainerName: string;
  title: string;
  description: string;
  category: string;
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';
  prerequisites?: string;
  objectives?: string;
  totalModules?: number;
  totalLessons?: number;
  averageRating?: number;
  reviewCount?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface Lesson {
  id: number;
  moduleId: number;
  title: string;
  contentType: 'ARTICLE' | 'VIDEO' | 'QUIZ' | 'LINK';
  resourceUrl?: string;
  contentBody?: string;
  durationMinutes: number;
  orderIndex: number;
  mandatory: boolean;
  completed?: boolean;
}

export interface CourseModule {
  id: number;
  courseId: number;
  title: string;
  description?: string;
  orderIndex: number;
  lessons: Lesson[];
}

export interface CourseContent {
  courseId: number;
  courseTitle: string;
  totalModules: number;
  totalLessons: number;
  userProgressPercent: number;
  modules: CourseModule[];
}

export interface Enrolment {
  id: number;
  teamId: string;
  learnerId: number;
  learnerName: string;
  courseId: number;
  courseTitle: string;
  status: 'ACTIVE' | 'COMPLETED' | 'CANCELLED';
  progressPercent: number;
  enrolledAt: string;
  completedAt?: string;
}

export interface Question {
  id?: number;
  questionText: string;
  optionA: string;
  optionB: string;
  optionC: string;
  optionD: string;
  correctOption?: string;
  points: number;
}

export interface Assessment {
  id: number;
  courseId: number;
  title: string;
  description?: string;
  passingScore: number;
  durationMinutes: number;
  questions: Question[];
}

export interface Attempt {
  id: number;
  assessmentId: number;
  learnerId: number;
  score: number;
  maxScore: number;
  percentage: number;
  passed: boolean;
  status: string;
  attemptedAt: string;
}

export interface Review {
  id: number;
  teamId: string;
  enrolmentId: number;
  courseId: number;
  learnerId: number;
  learnerName: string;
  rating: number;
  comment: string;
  moderationStatus: 'PENDING' | 'APPROVED' | 'REJECTED';
  createdAt: string;
}

export interface CourseRatingSummary {
  courseId: number;
  averageRating: number;
  totalReviews: number;
  distribution: Record<number, number>;
}

export interface Notification {
  id: number;
  recipientId: number;
  title: string;
  message: string;
  type: string;
  read: boolean;
  createdAt: string;
}

export interface AdminDashboardSummary {
  totalUsers: number;
  totalCourses: number;
  publishedCourses: number;
  draftCourses: number;
  archivedCourses: number;
  totalEnrolments: number;
  completedEnrolments: number;
  activeEnrolments: number;
  totalReviews: number;
  pendingReviews: number;
  overallAverageRating: number;
  teamId: string;
  generatedAt?: string;
}
