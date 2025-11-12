import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { TaskService, Task } from '../../../services/task.service';

@Component({
  selector: 'app-task-form',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  template: `
    <div class="card" style="max-width: 600px; margin: 20px auto;">
      <h2>{{ isEditMode ? 'Edit Task' : 'Create New Task' }}</h2>
      <div *ngIf="errorMessage" class="alert alert-error">{{ errorMessage }}</div>
      <form (ngSubmit)="onSubmit()">
        <div class="form-group">
          <label for="title">Title *</label>
          <input type="text" id="title" [(ngModel)]="task.title" name="title" required>
        </div>
        <div class="form-group">
          <label for="description">Description</label>
          <textarea id="description" [(ngModel)]="task.description" name="description"></textarea>
        </div>
        <div class="form-group">
          <label for="dueDate">Due Date</label>
          <input type="date" id="dueDate" [(ngModel)]="task.dueDate" name="dueDate">
        </div>
        <div class="form-group">
          <label for="category">Category</label>
          <input type="text" id="category" [(ngModel)]="task.category" name="category" 
                 placeholder="e.g., Work, Personal, Shopping">
        </div>
        <div class="form-group">
          <label>
            <input type="checkbox" [(ngModel)]="task.completed" name="completed">
            Completed
          </label>
        </div>
        <div style="display: flex; gap: 10px;">
          <button type="submit" class="btn btn-primary" [disabled]="loading">
            {{ loading ? 'Saving...' : (isEditMode ? 'Update Task' : 'Create Task') }}
          </button>
          <button type="button" class="btn" (click)="cancel()" 
                  style="background-color: #6c757d; color: white;">Cancel</button>
        </div>
      </form>
    </div>
  `,
  styles: []
})
export class TaskFormComponent implements OnInit {
  task: Task = {
    title: '',
    description: '',
    dueDate: '',
    completed: false,
    category: ''
  };
  isEditMode = false;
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
      this.isEditMode = true;
      this.loadTask(taskId);
    }
  }

  loadTask(id: string): void {
    this.loading = true;
    this.errorMessage = '';
    this.taskService.getTaskById(id).subscribe({
      next: (task) => {
        if (task && task.id) {
          this.task = task;
          this.loading = false;
        } else {
          this.errorMessage = 'Task loaded but ID is missing';
          this.loading = false;
        }
      },
      error: (error) => {
        this.errorMessage = error.error?.error || 'Failed to load task';
        this.loading = false;
        console.error('Error loading task:', error);
      }
    });
  }

  onSubmit(): void {
    if (!this.task.title.trim()) {
      this.errorMessage = 'Title is required';
      return;
    }

    if (this.isEditMode && !this.task.id) {
      this.errorMessage = 'Task ID is missing. Cannot update task.';
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    const operation = this.isEditMode
      ? this.taskService.updateTask(this.task.id!, this.task)
      : this.taskService.createTask(this.task);

    operation.subscribe({
      next: () => {
        this.router.navigate(['/tasks']);
      },
      error: (error) => {
        this.errorMessage = error.error?.error || 'Failed to save task';
        this.loading = false;
        console.error('Error saving task:', error);
        if (this.isEditMode) {
          console.error('Task ID:', this.task.id);
        }
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/tasks']);
  }
}

