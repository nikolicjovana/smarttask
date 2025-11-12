import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TaskService, Task } from '../../../services/task.service';

@Component({
  selector: 'app-task-list',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  template: `
    <div class="card">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
        <h1>My Tasks</h1>
        <button routerLink="/tasks/new" class="btn btn-primary">+ New Task</button>
      </div>

      <div style="margin-bottom: 20px; display: flex; gap: 10px; flex-wrap: wrap;">
        <select [(ngModel)]="filterStatus" (change)="loadTasks()" class="form-group" style="width: auto; margin: 0;">
          <option [ngValue]="null">All Tasks</option>
          <option [ngValue]="false">Pending</option>
          <option [ngValue]="true">Completed</option>
        </select>
        <input type="text" [(ngModel)]="searchQuery" (input)="loadTasks()" placeholder="Search by title or category" 
               style="padding: 8px 12px; border: 1px solid #ddd; border-radius: 4px; flex: 1; min-width: 200px;">
      </div>

      <div *ngIf="loading" style="text-align: center; padding: 20px;">Loading tasks...</div>
      <div *ngIf="errorMessage" class="alert alert-error">{{ errorMessage }}</div>

      <table class="table" *ngIf="!loading && tasks.length > 0">
        <thead>
          <tr>
            <th>Title</th>
            <th>Description</th>
            <th>Due Date</th>
            <th>Category</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let task of tasks" [class.completed]="task.completed">
            <td>{{ task.title }}</td>
            <td>{{ task.description || '-' }}</td>
            <td>{{ task.dueDate ? (task.dueDate | date:'shortDate') : '-' }}</td>
            <td>{{ task.category || '-' }}</td>
            <td>
              <span [class]="task.completed ? 'badge-success' : 'badge-pending'">
                {{ task.completed ? 'Completed' : 'Pending' }}
              </span>
            </td>
            <td>
              <button (click)="toggleComplete(task)" class="btn" 
                      [class]="task.completed ? 'btn-warning' : 'btn-success'"
                      style="margin-right: 5px; padding: 5px 10px; font-size: 12px;">
                {{ task.completed ? 'Mark Pending' : 'Mark Complete' }}
              </button>
              <button (click)="viewTask(task.id!)" class="btn btn-primary" 
                      style="margin-right: 5px; padding: 5px 10px; font-size: 12px;">View</button>
              <button (click)="editTask(task.id!)" class="btn" 
                      style="margin-right: 5px; padding: 5px 10px; font-size: 12px; background-color: #ffc107; color: #000;">Edit</button>
              <button (click)="deleteTask(task.id!)" class="btn btn-danger" 
                      style="padding: 5px 10px; font-size: 12px;">Delete</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div *ngIf="!loading && tasks.length === 0" class="card" style="text-align: center; padding: 40px;">
        <p>No tasks found. <a routerLink="/tasks/new">Create your first task!</a></p>
      </div>
    </div>
  `,
  styles: [`
    .completed {
      opacity: 0.7;
      text-decoration: line-through;
    }
    .badge-success {
      background-color: #28a745;
      color: white;
      padding: 4px 8px;
      border-radius: 4px;
      font-size: 12px;
    }
    .badge-pending {
      background-color: #ffc107;
      color: #000;
      padding: 4px 8px;
      border-radius: 4px;
      font-size: 12px;
    }
    .btn-warning {
      background-color: #ffc107;
      color: #000;
    }
  `]
})
export class TaskListComponent implements OnInit {
  tasks: Task[] = [];
  loading = false;
  errorMessage = '';
  filterStatus: boolean | null = null;
  searchQuery = '';

  constructor(
    private taskService: TaskService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadTasks();
  }

  loadTasks(): void {
    this.loading = true;
    this.errorMessage = '';

    const completed = this.filterStatus !== null ? this.filterStatus : undefined;
    const search = this.searchQuery.trim() || undefined;
    this.taskService.getAllTasks(completed, undefined, search).subscribe({
      next: (tasks) => {
        this.tasks = tasks;
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.error || 'Failed to load tasks';
        this.loading = false;
      }
    });
  }

  toggleComplete(task: Task): void {
    const updatedTask = { ...task, completed: !task.completed };
    this.taskService.updateTask(task.id!, updatedTask).subscribe({
      next: () => {
        this.loadTasks();
      },
      error: (error) => {
        this.errorMessage = error.error?.error || 'Failed to update task';
      }
    });
  }

  viewTask(id: string): void {
    this.router.navigate(['/tasks', id]);
  }

  editTask(id: string): void {
    this.router.navigate(['/tasks', id, 'edit']);
  }

  deleteTask(id: string): void {
    if (confirm('Are you sure you want to delete this task?')) {
      this.taskService.deleteTask(id).subscribe({
        next: () => {
          this.loadTasks();
        },
        error: (error) => {
          this.errorMessage = error.error?.error || 'Failed to delete task';
        }
      });
    }
  }
}

