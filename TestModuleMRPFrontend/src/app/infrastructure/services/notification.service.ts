import { Injectable, signal } from '@angular/core';

export interface Notification {
  id: number;
  type: 'success' | 'error' | 'warning' | 'info';
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private counter = 0;
  private readonly duration = 5000;

  notifications = signal<Notification[]>([]);

  success(message: string): void {
    this.addNotification('success', message);
  }

  error(message: string): void {
    this.addNotification('error', message);
  }

  warning(message: string): void {
    this.addNotification('warning', message);
  }

  info(message: string): void {
    this.addNotification('info', message);
  }

  private addNotification(type: Notification['type'], message: string): void {
    const id = ++this.counter;
    const notification: Notification = { id, type, message };
    
    this.notifications.update(notifications => [...notifications, notification]);

    setTimeout(() => this.remove(id), this.duration);
  }

  remove(id: number): void {
    this.notifications.update(notifications => 
      notifications.filter(n => n.id !== id)
    );
  }
}
