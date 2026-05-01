import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { AuthService } from '../core/auth.service';
import { CoursesService } from '../core/courses.service';
import { Category, CourseSummary } from '../core/models';

@Component({
  selector: 'app-courses-page',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <section class="page-intro frame-card">
      <div>
        <p class="section-label">Каталог курсов</p>
        <h1>Учебные программы с прозрачной структурой и понятной стоимостью.</h1>
        <p>
          На этой странице собраны все курсы платформы. Для каждого курса показаны изображение,
          краткое описание, длительность обучения и цена.
        </p>
      </div>
      <div class="catalog-summary">
        <article>
          <strong>{{ filteredCourses.length }}</strong>
          <span>найдено курсов</span>
        </article>
        <article>
          <strong>{{ categories.length }}</strong>
          <span>категорий</span>
        </article>
      </div>
    </section>

    <section class="frame-card filter-shell">
      <label>
        <span>Поиск</span>
        <input [(ngModel)]="searchTerm" type="text" placeholder="Например: Java, тестирование, Spring" />
      </label>

      <label>
        <span>Категория</span>
        <select [(ngModel)]="selectedCategoryId">
          <option [ngValue]="null">Все категории</option>
          @for (category of categories; track category.id) {
            <option [ngValue]="category.id">{{ category.name }}</option>
          }
        </select>
      </label>

      <button class="primary-button filter-button" type="button" (click)="applyFilters()">Применить</button>
    </section>

    @if (loading) {
      <section class="frame-card empty-state">Загружаем список курсов...</section>
    } @else if (errorMessage) {
      <section class="frame-card empty-state error-state">{{ errorMessage }}</section>
    } @else {
      <section class="courses-grid">
        @for (course of filteredCourses; track course.id) {
          <article class="course-tile frame-card">
            <a class="course-cover" [routerLink]="['/courses', course.id]">
              @if (course.thumbnailUrl) {
                <img [src]="course.thumbnailUrl" [alt]="course.title" />
              } @else {
                <div class="course-cover-placeholder">{{ getCourseInitials(course.title) }}</div>
              }
            </a>

            <div class="tile-head">
              <span class="badge">{{ course.category.name }}</span>
              <span class="level-tag">{{ formatLevel(course.level) }}</span>
            </div>

            <h2>{{ course.title }}</h2>
            <p class="tile-description">{{ course.shortDescription }}</p>

            <dl class="course-facts">
              <div>
                <dt>Время обучения</dt>
                <dd>{{ course.durationHours }} ч.</dd>
              </div>
              <div>
                <dt>Цена</dt>
                <dd>{{ formatPrice(course.price) }}</dd>
              </div>
              <div>
                <dt>Преподаватель</dt>
                <dd>{{ course.instructor.fullName }}</dd>
              </div>
            </dl>

            <div class="tile-actions">
              <a class="primary-button" [routerLink]="['/courses', course.id]">Подробнее</a>
              @if (!authService.isAuthenticated()) {
                <a class="secondary-button" routerLink="/auth">Войти</a>
              } @else {
                <a class="secondary-button" routerLink="/profile">Профиль</a>
              }
            </div>
          </article>
        } @empty {
          <section class="frame-card empty-state">По выбранным фильтрам курсы не найдены.</section>
        }
      </section>
    }
  `,
})
export class CoursesPageComponent implements OnInit {
  protected readonly authService = inject(AuthService);
  private readonly coursesService = inject(CoursesService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected categories: Category[] = [];
  protected courses: CourseSummary[] = [];
  protected loading = true;
  protected errorMessage = '';
  protected searchTerm = '';
  protected selectedCategoryId: number | null = null;

  ngOnInit(): void {
    this.route.queryParamMap.subscribe((params) => {
      this.searchTerm = params.get('q') ?? '';
      const category = params.get('categoryId');
      this.selectedCategoryId = category ? Number(category) : null;
    });

    forkJoin({
      categories: this.coursesService.getCategories(),
      courses: this.coursesService.getCourses(),
    }).subscribe({
      next: ({ categories, courses }) => {
        this.categories = categories;
        this.courses = courses;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Не удалось загрузить курсы. Проверь, что backend запущен на порту 8080.';
        this.loading = false;
      },
    });
  }

  get filteredCourses(): CourseSummary[] {
    return this.courses.filter((course) => {
      const query = this.searchTerm.trim().toLowerCase();
      const matchesSearch =
        !query ||
        course.title.toLowerCase().includes(query) ||
        course.shortDescription.toLowerCase().includes(query) ||
        course.category.name.toLowerCase().includes(query) ||
        course.instructor.fullName.toLowerCase().includes(query);

      const matchesCategory = this.selectedCategoryId ? course.category.id === this.selectedCategoryId : true;
      return matchesSearch && matchesCategory;
    });
  }

  protected applyFilters(): void {
    this.router.navigate(['/courses'], {
      queryParams: {
        q: this.searchTerm.trim() || null,
        categoryId: this.selectedCategoryId ?? null,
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
