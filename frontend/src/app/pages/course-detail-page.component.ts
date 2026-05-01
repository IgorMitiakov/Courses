import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { AuthService } from '../core/auth.service';
import { CoursesService } from '../core/courses.service';
import { CourseDetails } from '../core/models';

@Component({
  selector: 'app-course-detail-page',
  standalone: true,
  imports: [CommonModule, DatePipe, RouterLink],
  template: `
    @if (loading) {
      <section class="frame-card empty-state">Загружаем курс...</section>
    } @else if (errorMessage) {
      <section class="frame-card empty-state error-state">{{ errorMessage }}</section>
    } @else if (details) {
      <section class="detail-layout">
        <article class="frame-card detail-main">
          <div class="detail-cover">
            @if (details.course.thumbnailUrl) {
              <img [src]="details.course.thumbnailUrl" [alt]="details.course.title" />
            } @else {
              <div class="course-cover-placeholder large">{{ getCourseInitials(details.course.title) }}</div>
            }
          </div>

          <div class="detail-copy">
            <p class="section-label">{{ details.course.category.name }}</p>
            <h1>{{ details.course.title }}</h1>
            <p class="hero-description">{{ details.course.shortDescription }}</p>
            <p class="detail-text">{{ details.course.title }} ориентирован на практическое обучение с уроками и заданиями внутри платформы.</p>
          </div>
        </article>

        <aside class="frame-card detail-sidebar">
          <div class="info-rows">
            <div><span>Уровень</span><strong>{{ formatLevel(details.course.level) }}</strong></div>
            <div><span>Длительность</span><strong>{{ details.course.durationHours }} ч.</strong></div>
            <div><span>Цена</span><strong>{{ formatPrice(details.course.price) }}</strong></div>
            <div><span>Преподаватель</span><strong>{{ details.course.instructor.fullName }}</strong></div>
          </div>

          <button class="primary-button full-width" type="button" (click)="enroll()">
            {{ authService.isAuthenticated() ? 'Записаться на курс' : 'Войти для записи' }}
          </button>
          <a class="secondary-button full-width" routerLink="/courses">Назад к курсам</a>

          @if (enrollMessage) {
            <p class="helper-text">{{ enrollMessage }}</p>
          }
        </aside>
      </section>

      <section class="content-section lesson-list">
        @for (lesson of details.lessons; track lesson.id) {
          <article class="frame-card lesson-item">
            <div class="lesson-top">
              <div>
                <span class="badge">Урок {{ lesson.position }}</span>
                <h2>{{ lesson.title }}</h2>
              </div>
              @if (lesson.videoUrl) {
                <a class="inline-link" [href]="lesson.videoUrl" target="_blank" rel="noopener">Видео</a>
              }
            </div>

            <p class="lesson-summary">{{ lesson.summary }}</p>
            <div class="lesson-content">{{ lesson.content }}</div>

            <div class="assignment-grid">
              @for (assignment of lesson.assignments; track assignment.id) {
                <article class="assignment-box">
                  <strong>{{ assignment.title }}</strong>
                  <p>{{ assignment.description }}</p>
                  <small>Срок: {{ assignment.dueDate ? (assignment.dueDate | date: 'dd.MM.yyyy') : 'без срока' }}</small>
                  <small>Макс. балл: {{ assignment.maxScore }}</small>
                </article>
              } @empty {
                <article class="assignment-box muted-box">Для этого урока пока нет заданий.</article>
              }
            </div>
          </article>
        } @empty {
          <section class="frame-card empty-state">В этом курсе пока нет уроков.</section>
        }
      </section>
    }
  `,
})
export class CourseDetailPageComponent implements OnInit {
  protected readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly coursesService = inject(CoursesService);

  protected details: CourseDetails | null = null;
  protected loading = true;
  protected errorMessage = '';
  protected enrollMessage = '';

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      const courseId = Number(params.get('id'));
      if (!courseId) {
        this.errorMessage = 'Некорректный идентификатор курса.';
        this.loading = false;
        return;
      }

      this.coursesService.getCourseDetails(courseId).subscribe({
        next: (details) => {
          this.details = details;
          this.loading = false;
        },
        error: () => {
          this.errorMessage = 'Не удалось загрузить курс.';
          this.loading = false;
        },
      });
    });
  }

  protected enroll(): void {
    if (!this.details) {
      return;
    }

    if (!this.authService.isAuthenticated()) {
      this.router.navigateByUrl('/auth');
      return;
    }

    this.coursesService.enroll(this.details.course.id).subscribe({
      next: () => {
        this.enrollMessage = 'Запись выполнена. Курс появился в вашем профиле.';
      },
      error: (error) => {
        this.enrollMessage = error.error?.message ?? 'Не удалось записаться на курс.';
      },
    });
  }

  protected formatPrice(price: number): string {
    return new Intl.NumberFormat('ru-RU', {
      style: 'currency',
      currency: 'RUB',
      maximumFractionDigits: 0,
    }).format(price);
  }

  protected formatLevel(level: string): string {
    switch (level) {
      case 'BEGINNER':
        return 'Начальный';
      case 'INTERMEDIATE':
        return 'Средний';
      case 'ADVANCED':
        return 'Продвинутый';
      default:
        return level;
    }
  }

  protected getCourseInitials(title: string): string {
    return title
      .split(' ')
      .filter(Boolean)
      .slice(0, 2)
      .map((part) => part[0]?.toUpperCase() ?? '')
      .join('');
  }
}
