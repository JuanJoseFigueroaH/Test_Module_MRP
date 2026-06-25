import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ToastComponent } from './toast.component';
import { NotificationService } from '../../../infrastructure/services/notification.service';
import { signal } from '@angular/core';

describe('ToastComponent', () => {
  let component: ToastComponent;
  let fixture: ComponentFixture<ToastComponent>;
  let notificationServiceSpy: jasmine.SpyObj<NotificationService>;

  beforeEach(async () => {
    const notificationsSignal = signal<any[]>([]);
    notificationServiceSpy = jasmine.createSpyObj('NotificationService', ['remove'], {
      notifications: notificationsSignal
    });

    await TestBed.configureTestingModule({
      imports: [ToastComponent],
      providers: [
        { provide: NotificationService, useValue: notificationServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ToastComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should return correct classes for success type', () => {
    const classes = component.getToastClasses('success');
    expect(classes).toContain('bg-green-50');
    expect(classes).toContain('text-green-800');
  });

  it('should return correct classes for error type', () => {
    const classes = component.getToastClasses('error');
    expect(classes).toContain('bg-red-50');
    expect(classes).toContain('text-red-800');
  });

  it('should return correct classes for warning type', () => {
    const classes = component.getToastClasses('warning');
    expect(classes).toContain('bg-yellow-50');
    expect(classes).toContain('text-yellow-800');
  });

  it('should return correct classes for info type', () => {
    const classes = component.getToastClasses('info');
    expect(classes).toContain('bg-blue-50');
    expect(classes).toContain('text-blue-800');
  });

  it('should return info classes for unknown type', () => {
    const classes = component.getToastClasses('unknown');
    expect(classes).toContain('bg-blue-50');
  });

  it('should call notificationService.remove when dismiss is called', () => {
    component.dismiss(1);
    expect(notificationServiceSpy.remove).toHaveBeenCalledWith(1);
  });
});
