import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <nav style="background-color: #007bff; color: white; padding: 1rem 0; margin-bottom: 2rem;">
      <div class="container" style="display: flex; justify-content: space-between; align-items: center;">
        <div>
          <a routerLink="/tasks" style="color: white; text-decoration: none; font-size: 1.5rem; font-weight: bold;">
            SmartTask Manager
          </a>
        </div>
        <div style="display: flex; gap: 1rem; align-items: center;">
          <ng-container *ngIf="isAuthenticated; else notAuthenticated">
            <span>Welcome, {{ username }}!</span>
            <a routerLink="/tasks" style="color: white; text-decoration: none;">Tasks</a>
            <a routerLink="/tasks/new" style="color: white; text-decoration: none;">New Task</a>
            <button (click)="logout()" class="btn" style="background-color: rgba(255,255,255,0.2); color: white; border: 1px solid white;">
              Logout
            </button>
          </ng-container>
          <ng-template #notAuthenticated>
            <a routerLink="/login" style="color: white; text-decoration: none;">Login</a>
            <a routerLink="/register" style="color: white; text-decoration: none;">Register</a>
          </ng-template>
        </div>
      </div>
    </nav>
  `,
  styles: []
})
export class NavbarComponent implements OnInit {
  isAuthenticated = false;
  username: string | null = null;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.authService.authStatus$.subscribe(status => {
      this.isAuthenticated = status;
      if (status) {
        const userData = this.authService.getUserData();
        this.username = userData?.username || null;
      } else {
        this.username = null;
      }
    });
  }

  logout(): void {
    this.authService.logout();
  }
}

