import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { TaskService, Task } from '../../../services/task.service';

@Component({
  selector: 'app-task-detail',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="card" style="max-width: 800px; margin: 20px auto;">
      <div *ngIf="loading" style="text-align: center; padding: 20px;">Loading task...</div>
      <div *ngIf="errorMessage" class="alert alert-error">{{ errorMessage }}</div>
      
      <div *ngIf="!loading && task">
        <div style="display: flex; justify-content: space-between; align-items: start; margin-bottom: 20px;">
          <h1>{{ task.title }}</h1>
          <div>
            <button (click)="editTask()" class="btn" 
                    style="background-color: #ffc107; color: #000; margin-right: 5px;">Edit</button>
            <button (click)="deleteTask()" class="btn btn-danger">Delete</button>
          </div>
        </div>

        <div style="margin-bottom: 15px;">
          <strong>Status:</strong>
          <span [class]="task.completed ? 'badge-success' : 'badge-pending'" 
                style="margin-left: 10px; padding: 4px 8px; border-radius: 4px;">
            {{ task.completed ? 'Completed' : 'Pending' }}
          </span>
        </div>

        <div style="margin-bottom: 15px;" *ngIf="task.description">
          <strong>Description:</strong>
          <p style="margin-top: 5px; white-space: pre-wrap;">{{ task.description }}</p>
        </div>

        <div style="margin-bottom: 15px;" *ngIf="task.dueDate">
          <strong>Due Date:</strong>
          <span style="margin-left: 10px;">{{ task.dueDate | date:'fullDate' }}</span>
        </div>

        <div style="margin-bottom: 15px;" *ngIf="task.category">
          <strong>Category:</strong>
          <span style="margin-left: 10px;">{{ task.category }}</span>
        </div>

        <div style="margin-top: 30px;">
          <button (click)="toggleComplete()" class="btn" 
                  [class]="task.completed ? 'btn-warning' : 'btn-success'">
            {{ task.completed ? 'Mark as Pending' : 'Mark as Completed' }}
          </button>
          <button (click)="goBack()" class="btn" 
                  style="background-color: #6c757d; color: white; margin-left: 10px;">Back to Tasks</button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .badge-success {
      background-color: #28a745;
      color: white;
    }
    .badge-pending {
      background-color: #ffc107;
      color: #000;
    }
    .btn-warning {
      background-color: #ffc107;
      color: #000;
    }
  `]
})
export class TaskDetailComponent implements OnInit {
  task: Task | null = null;
  loading = false;
  errorMessage = '';

  constructor(
    private taskService: TaskService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const taskId = this.route.snapshot.paramMap.get('id');
    if (taskId) {
      this.loadTask(taskId);
    }
  }

  loadTask(id: string): void {
    this.loading = true;
    this.taskService.getTaskById(id).subscribe({
      next: (task) => {
        this.task = task;
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.error || 'Failed to load task';
        this.loading = false;
      }
    });
  }

  toggleComplete(): void {
    if (!this.task) return;

    const updatedTask = { ...this.task, completed: !this.task.completed };
    this.taskService.updateTask(this.task.id!, updatedTask).subscribe({
      next: (task) => {
        this.task = task;
      },
      error: (error) => {
        this.errorMessage = error.error?.error || 'Failed to update task';
      }
    });
  }

  editTask(): void {
    if (this.task?.id) {
      this.router.navigate(['/tasks', this.task.id, 'edit']);
    }
  }

  deleteTask(): void {
    if (!this.task?.id) return;

    if (confirm('Are you sure you want to delete this task?')) {
      this.taskService.deleteTask(this.task.id).subscribe({
        next: () => {
          this.router.navigate(['/tasks']);
        },
        error: (error) => {
          this.errorMessage = error.error?.error || 'Failed to delete task';
        }
      });
    }
  }

  goBack(): void {
    this.router.navigate(['/tasks']);
  }
}

