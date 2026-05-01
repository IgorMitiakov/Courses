import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { CoursesService } from '../core/courses.service';
import { Category, CourseSummary, UserSummary } from '../core/models';

interface CourseFormModel {
  title: string;
  shortDescription: string;
  description: string;
  level: 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED';
  durationHours: number;
  price: number;
  thumbnailUrl: string;
  published: boolean;
  categoryId: number | null;
  instructorId: number | null;
}

@Component({
  selector: 'app-admin-page',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, DatePipe],
  styles: [`
    .admin-layout {
      display: grid;
      gap: 1.5rem;
    }

    .admin-banner {
      padding: 1.1rem 1.6rem;
      display: flex;
      align-items: center;
      min-height: 78px;
    }

    .admin-banner .section-label {
      margin: 0;
    }

    .admin-grid {
      display: grid;
      gap: 1.5rem;
      grid-template-columns: minmax(0, 1.15fr) minmax(360px, 0.85fr);
      align-items: start;
    }

    .admin-form,
    .admin-list,
    .admin-toolbar,
    .admin-card-list {
      display: grid;
      gap: 1rem;
      min-width: 0;
    }

    .admin-form {
      padding: 1rem;
    }

    .admin-form-grid {
      display: grid;
      gap: 1rem;
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .admin-form-grid .full-row {
      grid-column: 1 / -1;
    }

    .admin-form label,
    .toolbar-filters label {
      display: grid;
      gap: 0.45rem;
      font-weight: 600;
      min-width: 0;
    }

    .admin-form input,
    .admin-form textarea,
    .admin-form select,
    .toolbar-filters input,
    .toolbar-filters select {
      width: 100%;
      max-width: 100%;
      border: 1px solid rgba(25, 64, 130, 0.16);
      border-radius: 16px;
      padding: 0.85rem 1rem;
      font: inherit;
      background: rgba(255, 255, 255, 0.94);
      min-width: 0;
    }

    .admin-form textarea {
      min-height: 132px;
      resize: vertical;
    }

    .admin-form h2,
    .admin-toolbar h2,
    .course-admin-card h3,
    .admin-form span,
    .course-admin-meta span,
    .muted-text {
      overflow-wrap: anywhere;
      word-break: break-word;
    }

    .toolbar-filters {
      display: grid;
      gap: 1rem;
      grid-template-columns: minmax(0, 1fr) minmax(200px, 240px) minmax(120px, auto);
      align-items: end;
    }

    .checkbox-row {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      font-weight: 600;
      flex-wrap: wrap;
    }

    .checkbox-row input {
      width: 18px;
      height: 18px;
      flex: 0 0 auto;
    }

    .admin-actions,
    .card-actions {
      display: flex;
      flex-wrap: wrap;
      gap: 0.75rem;
    }

    .course-admin-card {
      display: grid;
      gap: 1rem;
      padding: 1.1rem 1rem;
      min-width: 0;
      overflow: hidden;
    }

    .course-admin-meta {
      display: flex;
      flex-wrap: wrap;
      gap: 0.75rem;
      color: rgba(15, 23, 42, 0.72);
      font-size: 0.95rem;
    }

    .course-admin-card .tile-head {
      min-width: 0;
      flex-wrap: wrap;
    }

    .course-admin-card .tile-head > div {
      min-width: 0;
    }

    .course-admin-card .badge,
    .status-chip {
      max-width: 100%;
    }

    .status-chip {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      padding: 0.35rem 0.7rem;
      border-radius: 999px;
      font-size: 0.78rem;
      font-weight: 700;
      letter-spacing: 0.04em;
      text-transform: uppercase;
      white-space: normal;
      text-align: center;
    }

    .status-chip.published {
      background: rgba(14, 116, 144, 0.12);
      color: #0f766e;
    }

    .status-chip.draft {
      background: rgba(148, 163, 184, 0.18);
      color: #334155;
    }

    .muted-text {
      color: rgba(15, 23, 42, 0.72);
      margin: 0;
    }

    @media (max-width: 1120px) {
      .admin-grid {
        grid-template-columns: 1fr;
      }
    }

    @media (max-width: 760px) {
      .admin-form-grid,
      .toolbar-filters {
        grid-template-columns: 1fr;
      }
    }
  `],
  template: `
    <section class="admin-layout">
      <section class="frame-card admin-banner">
        <p class="section-label">Административная панель</p>
      </section>

      @if (loading) {
        <section class="frame-card empty-state">Загружаем данные для админ-панели...</section>
      } @else if (errorMessage) {
        <section class="frame-card empty-state error-state">{{ errorMessage }}</section>
      } @else {
        <section class="admin-grid">
          <article class="frame-card admin-form">
            <div>
              <p class="section-label">{{ editingCourseId ? 'Редактирование курса' : 'Новый курс' }}</p>
              <h2>{{ editingCourseId ? 'Обновить выбранный курс' : 'Создать новый курс' }}</h2>
            </div>

            <form class="admin-form-grid" (ngSubmit)="saveCourse()">
              <label class="full-row">
                <span>Название</span>
                <input [(ngModel)]="form.title" name="title" required maxlength="180" />
              </label>

              <label class="full-row">
                <span>Краткое описание</span>
                <textarea [(ngModel)]="form.shortDescription" name="shortDescription" required maxlength="300"></textarea>
              </label>

              <label class="full-row">
                <span>Полное описание</span>
                <textarea [(ngModel)]="form.description" name="description" required></textarea>
              </label>

              <label>
                <span>Категория</span>
                <select [(ngModel)]="form.categoryId" name="categoryId" required>
                  <option [ngValue]="null">Выберите категорию</option>
                  @for (category of categories; track category.id) {
                    <option [ngValue]="category.id">{{ category.name }}</option>
                  }
                </select>
              </label>

              <label>
                <span>Преподаватель</span>
                <select [(ngModel)]="form.instructorId" name="instructorId" required>
                  <option [ngValue]="null">Выберите преподавателя</option>
                  @for (instructor of instructors; track instructor.id) {
                    <option [ngValue]="instructor.id">{{ instructor.fullName }} · {{ instructor.email }}</option>
                  }
                </select>
              </label>

              <label>
                <span>Уровень</span>
                <select [(ngModel)]="form.level" name="level" required>
                  <option value="BEGINNER">Начальный</option>
                  <option value="INTERMEDIATE">Средний</option>
                  <option value="ADVANCED">Продвинутый</option>
                </select>
              </label>

              <label>
                <span>Длительность, часов</span>
                <input [(ngModel)]="form.durationHours" name="durationHours" type="number" min="1" required />
              </label>

              <label>
                <span>Цена, ₽</span>
                <input [(ngModel)]="form.price" name="price" type="number" min="0" step="1" required />
              </label>

              <label class="full-row">
                <span>Ссылка на изображение</span>
                <input [(ngModel)]="form.thumbnailUrl" name="thumbnailUrl" maxlength="500" />
              </label>

              <label class="full-row checkbox-row">
                <input [(ngModel)]="form.published" name="published" type="checkbox" />
                <span>Курс опубликован и доступен студентам</span>
              </label>

              <div class="admin-actions full-row">
                <button class="primary-button" type="submit" [disabled]="saving">
                  {{ saving ? 'Сохраняем...' : editingCourseId ? 'Сохранить изменения' : 'Создать курс' }}
                </button>
                <button class="secondary-button" type="button" (click)="resetForm()">
                  Очистить форму
                </button>
              </div>
            </form>

            @if (successMessage) {
              <p class="helper-text">{{ successMessage }}</p>
            }

            @if (saveErrorMessage) {
              <p class="helper-text error-state">{{ saveErrorMessage }}</p>
            }
          </article>

          <section class="admin-list">
            <article class="frame-card admin-toolbar">
              <div>
                <p class="section-label">Список курсов</p>
                <h2>Быстрый доступ к редактированию</h2>
              </div>

              <div class="toolbar-filters">
                <label>
                  <span>Поиск</span>
                  <input [(ngModel)]="searchTerm" name="searchTerm" placeholder="Название, описание" />
                </label>

                <label>
                  <span>Категория</span>
                  <select [(ngModel)]="selectedCategoryId" name="selectedCategoryId">
                    <option [ngValue]="null">Все категории</option>
                    @for (category of categories; track category.id) {
                      <option [ngValue]="category.id">{{ category.name }}</option>
                    }
                  </select>
                </label>

                <button class="secondary-button" type="button" (click)="loadCourses()">Обновить</button>
              </div>
            </article>

            <section class="admin-card-list">
              @for (course of courses; track course.id) {
                <article class="frame-card course-admin-card">
                  <div class="tile-head">
                    <div>
                      <span class="badge">{{ course.category.name }}</span>
                      <h3>{{ course.title }}</h3>
                    </div>
                    <span class="status-chip" [class.published]="course.published" [class.draft]="!course.published">
                      {{ course.published ? 'Опубликован' : 'Черновик' }}
                    </span>
                  </div>

                  <p class="muted-text">{{ course.shortDescription }}</p>

                  <div class="course-admin-meta">
                    <span>{{ course.instructor.fullName }}</span>
                    <span>{{ formatLevel(course.level) }}</span>
                    <span>{{ course.durationHours }} ч.</span>
                    <span>{{ formatPrice(course.price) }}</span>
                    <span>{{ course.createdAt | date: 'dd.MM.yyyy HH:mm' }}</span>
                  </div>

                  <div class="card-actions">
                    <button class="primary-button" type="button" (click)="startEdit(course)">Редактировать</button>
                    <a class="secondary-button" [routerLink]="['/courses', course.id]">Открыть</a>
                    <button class="secondary-button" type="button" (click)="deleteCourse(course)" [disabled]="deletingCourseId === course.id">
                      {{ deletingCourseId === course.id ? 'Удаляем...' : 'Удалить' }}
                    </button>
                  </div>
                </article>
              } @empty {
                <section class="frame-card empty-state">Курсы по текущим фильтрам не найдены.</section>
              }
            </section>
          </section>
        </section>
      }
    </section>
  `,
})
export class AdminPageComponent implements OnInit {
  private readonly coursesService = inject(CoursesService);

  protected categories: Category[] = [];
  protected instructors: UserSummary[] = [];
  protected courses: CourseSummary[] = [];
  protected loading = true;
  protected saving = false;
  protected deletingCourseId: number | null = null;
  protected editingCourseId: number | null = null;
  protected errorMessage = '';
  protected saveErrorMessage = '';
  protected successMessage = '';
  protected searchTerm = '';
  protected selectedCategoryId: number | null = null;
  protected form: CourseFormModel = this.createEmptyForm();

  ngOnInit(): void {
    this.loadPage();
  }

  protected loadCourses(): void {
    this.coursesService.getAdminCourses(this.selectedCategoryId ?? undefined, this.searchTerm.trim() || undefined).subscribe({
      next: (courses) => {
        this.errorMessage = '';
        this.courses = courses;
      },
      error: () => {
        this.errorMessage = 'Не удалось загрузить список курсов для администратора.';
      },
    });
  }

  protected saveCourse(): void {
    const categoryId = this.form.categoryId;
    const instructorId = this.form.instructorId;
    if (!categoryId) {
      this.saveErrorMessage = 'Выберите категорию курса.';
      return;
    }

    if (!instructorId) {
      this.saveErrorMessage = 'Выберите преподавателя курса.';
      return;
    }

    this.saving = true;
    this.saveErrorMessage = '';
    this.successMessage = '';

    const request = {
      ...this.form,
      title: this.form.title.trim(),
      shortDescription: this.form.shortDescription.trim(),
      description: this.form.description.trim(),
      thumbnailUrl: this.form.thumbnailUrl.trim(),
      categoryId,
      instructorId,
    };

    const action = this.editingCourseId
      ? this.coursesService.updateCourse(this.editingCourseId, request)
      : this.coursesService.createCourse(request);

    action.subscribe({
      next: () => {
        this.saving = false;
        this.successMessage = this.editingCourseId ? 'Курс успешно обновлён.' : 'Курс успешно создан.';
        this.resetForm();
        this.loadCourses();
      },
      error: (error) => {
        this.saving = false;
        this.saveErrorMessage = error.error?.message ?? 'Не удалось сохранить курс.';
      },
    });
  }

  protected startEdit(course: CourseSummary): void {
    this.editingCourseId = course.id;
    this.successMessage = '';
    this.saveErrorMessage = '';
    this.form = {
      title: course.title,
      shortDescription: course.shortDescription,
      description: course.description,
      level: this.normalizeLevel(course.level),
      durationHours: course.durationHours,
      price: Number(course.price),
      thumbnailUrl: course.thumbnailUrl ?? '',
      published: course.published,
      categoryId: course.category.id,
      instructorId: course.instructor.id,
    };
  }

  protected resetForm(): void {
    this.editingCourseId = null;
    this.form = this.createEmptyForm();
    this.saveErrorMessage = '';
  }

  protected deleteCourse(course: CourseSummary): void {
    const confirmed = window.confirm(`Удалить курс "${course.title}"?`);
    if (!confirmed) {
      return;
    }

    this.deletingCourseId = course.id;
    this.successMessage = '';
    this.saveErrorMessage = '';

    this.coursesService.deleteCourse(course.id).subscribe({
      next: () => {
        this.deletingCourseId = null;
        if (this.editingCourseId === course.id) {
          this.resetForm();
        }
        this.successMessage = 'Курс удалён.';
        this.loadCourses();
      },
      error: (error) => {
        this.deletingCourseId = null;
        this.saveErrorMessage = error.error?.message ?? 'Не удалось удалить курс.';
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

  private loadPage(): void {
    forkJoin({
      categories: this.coursesService.getCategories(),
      instructors: this.coursesService.getInstructors(),
      courses: this.coursesService.getAdminCourses(),
    }).subscribe({
      next: ({ categories, instructors, courses }) => {
        this.categories = categories;
        this.instructors = instructors;
        this.courses = courses;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Не удалось загрузить админ-панель. Проверь, что backend запущен и вход выполнен под админом.';
        this.loading = false;
      },
    });
  }

  private createEmptyForm(): CourseFormModel {
    return {
      title: '',
      shortDescription: '',
      description: '',
      level: 'BEGINNER',
      durationHours: 1,
      price: 0,
      thumbnailUrl: '',
      published: true,
      categoryId: null,
      instructorId: null,
    };
  }

  private normalizeLevel(level: string): CourseFormModel['level'] {
    if (level === 'INTERMEDIATE' || level === 'ADVANCED') {
      return level;
    }

    return 'BEGINNER';
  }
}
