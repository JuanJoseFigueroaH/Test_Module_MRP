import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { LayoutComponent } from './layout.component';
import { AuthService } from '../../../core/services/auth.service';
import { signal } from '@angular/core';

describe('LayoutComponent', () => {
  let component: LayoutComponent;
  let fixture: ComponentFixture<LayoutComponent>;

  beforeEach(async () => {
    const userSignal = signal({ email: 'test@example.com', name: 'Test User', role: 'USER', token: 'token' });
    const authServiceSpy = jasmine.createSpyObj('AuthService', ['logout'], {
      user: userSignal
    });

    await TestBed.configureTestingModule({
      imports: [LayoutComponent],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LayoutComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have isSidebarOpen signal', () => {
    expect(component.isSidebarOpen()).toBeDefined();
  });

  it('should toggle sidebar', () => {
    const initialState = component.isSidebarOpen();
    component.toggleSidebar();
    expect(component.isSidebarOpen()).toBe(!initialState);
  });

  it('should close sidebar', () => {
    component.isSidebarOpen.set(true);
    component.closeSidebar();
    expect(component.isSidebarOpen()).toBeFalse();
  });

  it('should start with sidebar closed on mobile', () => {
    expect(component.isSidebarOpen()).toBeFalse();
  });
});
