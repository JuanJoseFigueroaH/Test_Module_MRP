import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NotificationService } from '../../../infrastructure/services/notification.service';

@Component({
  selector: 'app-toast',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './toast.component.html',
  styleUrl: './toast.component.css'
})
export class ToastComponent {
  notificationService = inject(NotificationService);

  getToastClasses(type: string): string {
    const classes: Record<string, string> = {
      'success': 'bg-green-50 text-green-800 border border-green-200',
      'error': 'bg-red-50 text-red-800 border border-red-200',
      'warning': 'bg-yellow-50 text-yellow-800 border border-yellow-200',
      'info': 'bg-blue-50 text-blue-800 border border-blue-200'
    };
    return classes[type] || classes['info'];
  }

  dismiss(id: number): void {
    this.notificationService.remove(id);
  }
}
