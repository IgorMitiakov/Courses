import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import {
  Category,
  CourseDetails,
  CourseSummary,
  Enrollment,
  UserSummary,
} from './models';

const API_URL = environment.apiUrl;

@Injectable({ providedIn: 'root' })
export class CoursesService {
  private readonly http = inject(HttpClient);

  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${API_URL}/categories`);
  }

  getInstructors(): Observable<UserSummary[]> {
    return this.http.get<UserSummary[]>(`${API_URL}/users/instructors`);
  }

  getCourses(categoryId?: number, search?: string): Observable<CourseSummary[]> {
    let params = new HttpParams();

    if (categoryId) {
      params = params.set('categoryId', String(categoryId));
    }

    if (search) {
      params = params.set('search', search);
    }

    return this.http.get<CourseSummary[]>(`${API_URL}/courses`, { params });
  }

  getCourseDetails(courseId: number): Observable<CourseDetails> {
    return this.http.get<CourseDetails>(`${API_URL}/courses/${courseId}`);
  }

  getAdminCourses(categoryId?: number, search?: string): Observable<CourseSummary[]> {
    let params = new HttpParams();

    if (categoryId) {
      params = params.set('categoryId', String(categoryId));
    }

    if (search) {
      params = params.set('search', search);
    }

    return this.http.get<CourseSummary[]>(`${API_URL}/courses/manage`, { params });
  }

  getAdminCourseDetails(courseId: number): Observable<CourseDetails> {
    return this.http.get<CourseDetails>(`${API_URL}/courses/manage/${courseId}`);
  }

  createCourse(payload: {
    title: string;
    shortDescription: string;
    description: string;
    level: string;
    durationHours: number;
    price: number;
    thumbnailUrl: string;
    published: boolean;
    categoryId: number;
    instructorId: number;
  }): Observable<CourseSummary> {
    return this.http.post<CourseSummary>(`${API_URL}/courses`, payload);
  }

  updateCourse(
    courseId: number,
    payload: {
      title: string;
      shortDescription: string;
      description: string;
      level: string;
      durationHours: number;
      price: number;
      thumbnailUrl: string;
      published: boolean;
      categoryId: number;
      instructorId: number;
    },
  ): Observable<CourseSummary> {
    return this.http.put<CourseSummary>(`${API_URL}/courses/${courseId}`, payload);
  }

  deleteCourse(courseId: number): Observable<void> {
    return this.http.delete<void>(`${API_URL}/courses/${courseId}`);
  }

  enroll(courseId: number): Observable<Enrollment> {
    return this.http.post<Enrollment>(`${API_URL}/courses/${courseId}/enrollments`, {});
  }

  getMyEnrollments(): Observable<Enrollment[]> {
    return this.http.get<Enrollment[]>(`${API_URL}/enrollments/me`);
  }

  updateProgress(enrollmentId: number, progressPercent: number): Observable<Enrollment> {
    return this.http.patch<Enrollment>(`${API_URL}/enrollments/${enrollmentId}`, {
      progressPercent,
    });
  }
}
