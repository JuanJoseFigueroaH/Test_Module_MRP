import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { RegisterComponent } from './register.component';
import { AuthService } from '../../../core/services/auth.service';

describe('RegisterComponent', () => {
  let component: RegisterComponent;
  let fixture: ComponentFixture<RegisterComponent>;
  let authServiceSpy: jasmine.SpyObj<AuthService>;
  let router: Router;

  beforeEach(async () => {
    authServiceSpy = jasmine.createSpyObj('AuthService', ['register']);

    await TestBed.configureTestingModule({
      imports: [RegisterComponent, ReactiveFormsModule],
      providers: [
        { provide: AuthService, useValue: authServiceSpy },
        provideRouter([])
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(RegisterComponent);
    component = fixture.componentInstance;
    router = TestBed.inject(Router);
    spyOn(router, 'navigate');
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have registerForm', () => {
    expect(component.registerForm).toBeTruthy();
    expect(component.registerForm.get('name')).toBeTruthy();
    expect(component.registerForm.get('email')).toBeTruthy();
    expect(component.registerForm.get('password')).toBeTruthy();
    expect(component.registerForm.get('confirmPassword')).toBeTruthy();
  });

  it('should have isLoading signal', () => {
    expect(component.isLoading()).toBeFalse();
  });

  it('should have error signal', () => {
    expect(component.error()).toBeNull();
  });

  it('should mark form as invalid when empty', () => {
    expect(component.registerForm.valid).toBeFalse();
  });

  it('should mark form as valid with correct data', () => {
    component.registerForm.patchValue({
      name: 'Test User',
      email: 'test@example.com',
      password: 'password123',
      confirmPassword: 'password123'
    });
    expect(component.registerForm.valid).toBeTrue();
  });

  it('should call authService.register on submit with valid form', () => {
    const mockResponse = { token: 'jwt', email: 'test@example.com', name: 'Test User', role: 'USER' };
    authServiceSpy.register.and.returnValue(of(mockResponse));

    component.registerForm.patchValue({
      name: 'Test User',
      email: 'test@example.com',
      password: 'password123',
      confirmPassword: 'password123'
    });
    component.onSubmit();

    expect(authServiceSpy.register).toHaveBeenCalled();
  });

  it('should navigate to login on successful registration', () => {
    const mockResponse = { token: 'jwt', email: 'test@example.com', name: 'Test User', role: 'USER' };
    authServiceSpy.register.and.returnValue(of(mockResponse));

    component.registerForm.patchValue({
      name: 'Test User',
      email: 'test@example.com',
      password: 'Password123!',
      confirmPassword: 'Password123!'
    });
    component.onSubmit();

    expect(router.navigate).toHaveBeenCalledWith(['/login'], { queryParams: { registered: 'true' } });
  });

  it('should set error on registration failure', () => {
    authServiceSpy.register.and.returnValue(throwError(() => ({ error: { message: 'User exists' } })));

    component.registerForm.patchValue({
      name: 'Test User',
      email: 'existing@example.com',
      password: 'password123',
      confirmPassword: 'password123'
    });
    component.onSubmit();

    expect(component.error()).toBeTruthy();
  });

  it('should not call register if form is invalid', () => {
    component.onSubmit();
    expect(authServiceSpy.register).not.toHaveBeenCalled();
  });
});
