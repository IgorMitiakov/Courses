import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { AuthService } from '../core/auth.service';
import { CoursesService } from '../core/courses.service';
import { Enrollment, UserProfile } from '../core/models';

@Component({
  selector: 'app-dashboard-page',
  standalone: true,
  imports: [CommonModule, RouterLink, DatePipe],
  template: `
    @if (loading) {
      <section class="frame-card empty-state">Загружаем профиль...</section>
    } @else if (errorMessage) {
      <section class="frame-card empty-state error-state">{{ errorMessage }}</section>
    } @else if (profile) {
      <section class="profile-layout">
        <article class="frame-card profile-main">
          <p class="section-label">Профиль пользователя</p>
          <h1>{{ profile.fullName }}</h1>
          <p>{{ profile.email }} · {{ authService.roleLabel(profile.role) }}</p>

          <div class="profile-stats">
            <article>
              <strong>{{ profile.enrollments.length }}</strong>
              <span>активных записей</span>
            </article>
            <article>
              <strong>{{ completedCount }}</strong>
              <span>завершённых курсов</span>
            </article>
            <article>
              <strong>{{ averageProgress }}%</strong>
              <span>средний прогресс</span>
            </article>
          </div>
        </article>

        <article class="frame-card profile-side">
          <p class="section-label">Действия</p>
          <a class="primary-button full-width" routerLink="/courses">Перейти к курсам</a>
          <a class="secondary-button full-width" [routerLink]="['/courses']" [queryParams]="{ q: '' }">Открыть каталог</a>
          <p class="helper-text">Прогресс можно обновлять прямо из карточек ниже.</p>
        </article>
      </section>

      <section class="enrollment-grid content-section">
        @for (enrollment of profile.enrollments; track enrollment.id) {
          <article class="frame-card enrollment-tile">
            <div class="tile-head">
              <div>
                <span class="badge">{{ enrollment.categoryName }}</span>
                <h2>{{ enrollment.courseTitle }}</h2>
              </div>
              <span class="level-tag">{{ enrollment.status }}</span>
            </div>

            <p>Преподаватель: {{ enrollment.instructorName }}</p>
            <p>Дата записи: {{ enrollment.enrolledAt | date: 'dd.MM.yyyy HH:mm' }}</p>

            <div class="progress-track">
              <div class="progress-value" [style.width.%]="enrollment.progressPercent"></div>
            </div>
            <strong>{{ enrollment.progressPercent }}%</strong>

            <div class="progress-actions">
              @for (step of progressSteps; track step) {
                <button type="button" class="secondary-button small-button" (click)="updateProgress(enrollment, step)">
                  {{ step }}%
                </button>
              }
            </div>

            <a class="inline-link" [routerLink]="['/courses', enrollment.courseId]">Открыть курс</a>
          </article>
        } @empty {
          <section class="frame-card empty-state">Пока нет записей на курсы. Выбери программу в каталоге.</section>
        }
      </section>
    }
  `,
})
export class DashboardPageComponent implements OnInit {
  protected readonly authService = inject(AuthService);
  private readonly coursesService = inject(CoursesService);

  protected profile: UserProfile | null = null;
  protected loading = true;
  protected errorMessage = '';
  protected readonly progressSteps = [25, 50, 75, 100];

  ngOnInit(): void {
    this.authService.fetchProfile().subscribe({
      next: (profile) => {
        this.profile = profile;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Не удалось загрузить данные профиля.';
        this.loading = false;
      },
    });
  }

  get completedCount(): number {
    return this.profile?.enrollments.filter((item) => item.status === 'COMPLETED').length ?? 0;
  }

  get averageProgress(): number {
    const enrollments = this.profile?.enrollments ?? [];
    if (!enrollments.length) {
      return 0;
    }

    const sum = enrollments.reduce((accumulator, enrollment) => accumulator + enrollment.progressPercent, 0);
    return Math.round(sum / enrollments.length);
  }

  protected updateProgress(enrollment: Enrollment, progressPercent: number): void {
    this.coursesService.updateProgress(enrollment.id, progressPercent).subscribe({
      next: (updatedEnrollment) => {
        if (!this.profile) {
          return;
        }

        this.profile = {
          ...this.profile,
          enrollments: this.profile.enrollments.map((item) =>
            item.id === updatedEnrollment.id ? updatedEnrollment : item,
          ),
        };
      },
    });
  }
}
