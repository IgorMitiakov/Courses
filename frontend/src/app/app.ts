import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';

import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App implements OnInit {
  protected readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected searchTerm = '';

  ngOnInit(): void {
    this.syncSearchFromUrl();
    this.router.events
      .pipe(filter((event) => event instanceof NavigationEnd))
      .subscribe(() => this.syncSearchFromUrl());
  }

  protected submitSearch(): void {
    const q = this.searchTerm.trim();
    this.router.navigate(['/courses'], {
      queryParams: q ? { q } : {},
    });
  }

  protected profileRoute(): string {
    return this.authService.isAuthenticated() ? '/profile' : '/auth';
  }

  protected isAdmin(): boolean {
    return this.authService.isAdmin();
  }

  protected authButtonLabel(): string {
    return this.authService.isAuthenticated() ? 'Выйти' : 'Вход / регистрация';
  }

  protected handleAuthButton(): void {
    if (this.authService.isAuthenticated()) {
      this.authService.logout();
      this.router.navigateByUrl('/');
      return;
    }

    this.router.navigateByUrl('/auth');
  }

  private syncSearchFromUrl(): void {
    const query = this.router.routerState.snapshot.root.queryParamMap.get('q') ?? '';
    this.searchTerm = query;
  }
}
