export interface Category {
  id: number;
  name: string;
  description: string;
  slug: string;
}

export interface UserSummary {
  id: number;
  fullName: string;
  email: string;
  role: 'ADMIN' | 'INSTRUCTOR' | 'STUDENT';
}

export interface AuthResponse {
  token: string;
  expiresInMillis: number;
  user: UserSummary;
}

export interface CourseSummary {
  id: number;
  title: string;
  shortDescription: string;
  description: string;
  level: string;
  durationHours: number;
  price: number;
  thumbnailUrl: string;
  published: boolean;
  createdAt: string;
  category: Category;
  instructor: UserSummary;
}

export interface Assignment {
  id: number;
  title: string;
  description: string;
  dueDate: string | null;
  maxScore: number;
}

export interface Lesson {
  id: number;
  title: string;
  summary: string;
  content: string;
  videoUrl: string | null;
  position: number;
  assignments: Assignment[];
}

export interface CourseDetails {
  course: CourseSummary;
  lessons: Lesson[];
}

export interface Enrollment {
  id: number;
  courseId: number;
  courseTitle: string;
  categoryName: string;
  instructorName: string;
  status: 'ACTIVE' | 'COMPLETED' | 'CANCELLED';
  progressPercent: number;
  enrolledAt: string;
}

export interface UserProfile {
  id: number;
  fullName: string;
  email: string;
  role: 'ADMIN' | 'INSTRUCTOR' | 'STUDENT';
  createdAt: string;
  enrollments: Enrollment[];
}
