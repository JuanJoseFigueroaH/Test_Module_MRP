import { TestBed, fakeAsync, tick } from '@angular/core/testing';
import { NotificationService } from './notification.service';

describe('NotificationService', () => {
  let service: NotificationService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [NotificationService]
    });
    service = TestBed.inject(NotificationService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should have empty notifications initially', () => {
    expect(service.notifications().length).toBe(0);
  });

  describe('success', () => {
    it('should add success notification', () => {
      service.success('Success message');
      
      expect(service.notifications().length).toBe(1);
      expect(service.notifications()[0].type).toBe('success');
      expect(service.notifications()[0].message).toBe('Success message');
    });
  });

  describe('error', () => {
    it('should add error notification', () => {
      service.error('Error message');
      
      expect(service.notifications().length).toBe(1);
      expect(service.notifications()[0].type).toBe('error');
      expect(service.notifications()[0].message).toBe('Error message');
    });
  });

  describe('warning', () => {
    it('should add warning notification', () => {
      service.warning('Warning message');
      
      expect(service.notifications().length).toBe(1);
      expect(service.notifications()[0].type).toBe('warning');
      expect(service.notifications()[0].message).toBe('Warning message');
    });
  });

  describe('info', () => {
    it('should add info notification', () => {
      service.info('Info message');
      
      expect(service.notifications().length).toBe(1);
      expect(service.notifications()[0].type).toBe('info');
      expect(service.notifications()[0].message).toBe('Info message');
    });
  });

  describe('remove', () => {
    it('should remove notification by id', () => {
      service.success('Message 1');
      service.error('Message 2');
      
      const firstId = service.notifications()[0].id;
      service.remove(firstId);
      
      expect(service.notifications().length).toBe(1);
      expect(service.notifications()[0].type).toBe('error');
    });
  });

  describe('auto-remove', () => {
    it('should auto-remove notification after duration', fakeAsync(() => {
      service.success('Auto-remove message');
      
      expect(service.notifications().length).toBe(1);
      
      tick(5000);
      
      expect(service.notifications().length).toBe(0);
    }));
  });

  it('should handle multiple notifications', () => {
    service.success('Success');
    service.error('Error');
    service.warning('Warning');
    service.info('Info');
    
    expect(service.notifications().length).toBe(4);
  });

  it('should assign unique ids to notifications', () => {
    service.success('Message 1');
    service.success('Message 2');
    
    const ids = service.notifications().map(n => n.id);
    expect(ids[0]).not.toBe(ids[1]);
  });
});
