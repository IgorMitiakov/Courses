import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { AuthService } from '../core/auth.service';
import { CoursesService } from '../core/courses.service';
import { Category, CourseSummary } from '../core/models';

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <section class="hero-grid">
      <article class="frame-card hero-main">
        <p class="section-label">Главная страница</p>
        <h1>CourseLab - платформа, где сильные курсы выглядят так же убедительно, как и звучат.</h1>
        <p class="hero-description">
          CourseLab помогает быстро находить востребованные программы, учиться в удобном темпе
          и возвращаться к материалам тогда, когда это действительно нужно. Здесь обучение ощущается
          не как обязанность, а как шаг к заметному результату.
        </p>

        <div class="hero-actions">
          <a class="primary-button" routerLink="/courses">Открыть каталог курсов</a>
          @if (authService.isAdmin()) {
            <a class="secondary-button" routerLink="/admin">Перейти в админ-панель</a>
          } @else {
            <a class="secondary-button" routerLink="/auth">Войти или зарегистрироваться</a>
          }
        </div>

        <div class="stats-grid">
          <article>
            <strong>{{ courses.length }}</strong>
            <span>актуальных курсов</span>
          </article>
          <article>
            <strong>{{ categories.length }}</strong>
            <span>направлений развития</span>
          </article>
          <article>
            <strong>24/7</strong>
            <span>доступ к обучению</span>
          </article>
        </div>
      </article>

      <article class="frame-card hero-side info-panel">
        <p class="section-label">Почему выбирают нас</p>
        <ul class="feature-list compact">
          <li>Курсы собраны в понятный каталог, где легко сравнить темы, уровень и формат обучения.</li>
          <li>Каждая программа оформлена как законченный продукт: описание, уроки и структура видны заранее.</li>
          <li>Платформа одинаково удобна и для студентов, и для администратора, который управляет контентом.</li>
          <li>Обучение выглядит современно, аккуратно и вызывает доверие с первого экрана.</li>
        </ul>

        @if (authService.currentUser(); as user) {
          <div class="profile-spotlight">
            <span class="badge">Текущий пользователь</span>
            <strong>{{ user.fullName }}</strong>
            <small>{{ authService.roleLabel(user.role) }} · {{ user.email }}</small>
            <a class="inline-link" [routerLink]="authService.isAdmin() ? '/admin' : '/profile'">
              {{ authService.isAdmin() ? 'Открыть админ-панель' : 'Перейти в профиль' }}
            </a>
          </div>
        } @else {
          <div class="profile-spotlight">
            <span class="badge">Добро пожаловать</span>
            <strong>Начните с курса, который захочется пройти до конца</strong>
            <small>После входа можно сохранять прогресс, записываться на программы и возвращаться к обучению в любой момент.</small>
            <a class="inline-link" routerLink="/auth">Открыть вход и регистрацию</a>
          </div>
        }
      </article>
    </section>

    <section class="content-section section-grid three-columns">
      <article class="frame-card info-card">
        <p class="section-label">Позиционирование</p>
        <h2>Платформа, которой хочется доверять</h2>
        <p>
          CourseLab производит впечатление сильного образовательного пространства: аккуратная подача,
          ясная структура и ощущение, что каждый курс здесь действительно стоит внимания.
        </p>
      </article>

      <article class="frame-card info-card">
        <p class="section-label">Преимущество</p>
        <h2>Курсы, которые легко выбрать</h2>
        <p>
          Вместо перегруженного каталога здесь понятный выбор: ключевая информация видна сразу,
          а путь от интереса к записи на курс занимает минимум времени.
        </p>
      </article>

      <article class="frame-card info-card">
        <p class="section-label">Впечатление</p>
        <h2>Современная подача обучения</h2>
        <p>
          Платформа выглядит как качественный цифровой продукт, а не просто список материалов.
          Это усиливает ценность курсов и делает обучение более привлекательным для пользователей.
        </p>
      </article>
    </section>

    <section class="content-section section-grid two-columns">
      <article class="frame-card pathway-card">
        <p class="section-label">Что получает пользователь</p>
        <div class="timeline-list">
          <div>
            <span>01</span>
            <div>
              <strong>Быстрый старт</strong>
              <p>Пользователь сразу видит лучшие направления и может перейти к подходящему курсу без долгого поиска.</p>
            </div>
          </div>
          <div>
            <span>02</span>
            <div>
              <strong>Понятный выбор</strong>
              <p>Описание, длительность и уровень помогают быстро понять, какой курс действительно подходит именно сейчас.</p>
            </div>
          </div>
          <div>
            <span>03</span>
            <div>
              <strong>Ощутимый прогресс</strong>
              <p>После записи на курс обучение превращается в последовательный и понятный путь к результату.</p>
            </div>
          </div>
        </div>
      </article>

      <article class="frame-card preview-card">
        <p class="section-label">Популярные направления</p>
        <div class="preview-stack">
          @for (course of featuredCourses; track course.id) {
            <a class="preview-row" [routerLink]="['/courses', course.id]">
              <div class="preview-image">
                @if (course.thumbnailUrl) {
                  <img [src]="course.thumbnailUrl" [alt]="course.title" />
                } @else {
                  <span>{{ getCourseInitials(course.title) }}</span>
                }
              </div>
              <div>
                <strong>{{ course.title }}</strong>
                <small>{{ course.category.name }} · {{ course.durationHours }} ч.</small>
              </div>
            </a>
          } @empty {
            <div class="empty-state small">Курсы появятся здесь после загрузки данных.</div>
          }
        </div>
      </article>
    </section>
  `,
})
export class HomePageComponent implements OnInit {
  protected readonly authService = inject(AuthService);
  private readonly coursesService = inject(CoursesService);

  protected categories: Category[] = [];
  protected courses: CourseSummary[] = [];

  get featuredCourses(): CourseSummary[] {
    return this.courses.slice(0, 3);
  }

  ngOnInit(): void {
    forkJoin({
      categories: this.coursesService.getCategories(),
      courses: this.coursesService.getCourses(),
    }).subscribe({
      next: ({ categories, courses }) => {
        this.categories = categories;
        this.courses = courses;
      },
      error: () => {
        this.categories = [];
        this.courses = [];
      },
    });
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
