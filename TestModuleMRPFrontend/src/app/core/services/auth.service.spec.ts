import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { Router } from '@angular/router';
import { AuthService, AuthResponse, LoginRequest, RegisterRequest } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;
  let routerSpy: jasmine.SpyObj<Router>;

  beforeEach(() => {
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);
    
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        AuthService,
        { provide: Router, useValue: routerSpy }
      ]
    });

    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
    localStorage.clear();
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('login', () => {
    it('should login successfully and store user data', () => {
      const loginRequest: LoginRequest = { email: 'test@example.com', password: 'password123' };
      const mockResponse: AuthResponse = {
        token: 'jwt-token',
        email: 'test@example.com',
        name: 'Test User',
        role: 'USER'
      };

      service.login(loginRequest).subscribe(response => {
        expect(response).toEqual(mockResponse);
        expect(service.isAuthenticated()).toBeTrue();
      });

      const req = httpMock.expectOne('/api/auth/login');
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(loginRequest);
      expect(req.request.withCredentials).toBeTrue();
      req.flush(mockResponse);
    });

    it('should handle login error', () => {
      const loginRequest: LoginRequest = { email: 'test@example.com', password: 'wrong' };

      service.login(loginRequest).subscribe({
        error: (error) => {
          expect(error.status).toBe(401);
        }
      });

      const req = httpMock.expectOne('/api/auth/login');
      req.flush({ message: 'Invalid credentials' }, { status: 401, statusText: 'Unauthorized' });
    });
  });

  describe('register', () => {
    it('should register successfully and store user data', () => {
      const registerRequest: RegisterRequest = { 
        email: 'new@example.com', 
        password: 'password123', 
        name: 'New User' 
      };
      const mockResponse: AuthResponse = {
        token: 'jwt-token',
        email: 'new@example.com',
        name: 'New User',
        role: 'USER'
      };

      service.register(registerRequest).subscribe(response => {
        expect(response).toEqual(mockResponse);
        expect(service.isAuthenticated()).toBeTrue();
      });

      const req = httpMock.expectOne('/api/auth/register');
      expect(req.request.method).toBe('POST');
      expect(req.request.withCredentials).toBeTrue();
      req.flush(mockResponse);
    });

    it('should handle registration error when user exists', () => {
      const registerRequest: RegisterRequest = { 
        email: 'existing@example.com', 
        password: 'password123', 
        name: 'User' 
      };

      service.register(registerRequest).subscribe({
        error: (error) => {
          expect(error.status).toBe(409);
        }
      });

      const req = httpMock.expectOne('/api/auth/register');
      req.flush({ message: 'User already exists' }, { status: 409, statusText: 'Conflict' });
    });
  });

  describe('logout', () => {
    it('should clear user data and navigate to login', () => {
      localStorage.setItem('auth_user', JSON.stringify({ email: 'test@example.com', name: 'Test', role: 'USER', token: 'test' }));

      service.logout();

      const req = httpMock.expectOne('/api/auth/logout');
      expect(req.request.method).toBe('POST');
      expect(req.request.withCredentials).toBeTrue();
      req.flush({});

      expect(service.isAuthenticated()).toBeFalse();
      expect(routerSpy.navigate).toHaveBeenCalledWith(['/login']);
    });

    it('should handle logout error gracefully', () => {
      localStorage.setItem('auth_user', JSON.stringify({ email: 'test@example.com' }));

      service.logout();

      const req = httpMock.expectOne('/api/auth/logout');
      req.flush({}, { status: 500, statusText: 'Server Error' });

      expect(service.isAuthenticated()).toBeFalse();
      expect(routerSpy.navigate).toHaveBeenCalledWith(['/login']);
    });
  });

  describe('getToken', () => {
    it('should return httpOnly when user is authenticated', () => {
      const mockResponse = { token: 'jwt-token', email: 'test@example.com', name: 'Test', role: 'USER' };
      
      service.login({ email: 'test@example.com', password: 'password' }).subscribe();
      
      const req = httpMock.expectOne('/api/auth/login');
      req.flush(mockResponse);
      
      expect(service.getToken()).toBe('httpOnly');
    });

    it('should return null when no user', () => {
      expect(service.getToken()).toBeNull();
    });
  });

  describe('isAuthenticated', () => {
    it('should return true after successful login', () => {
      const mockResponse = { token: 'jwt-token', email: 'test@example.com', name: 'Test', role: 'USER' };
      
      service.login({ email: 'test@example.com', password: 'password' }).subscribe();
      
      const req = httpMock.expectOne('/api/auth/login');
      req.flush(mockResponse);
      
      expect(service.isAuthenticated()).toBeTrue();
    });

    it('should return false when no user', () => {
      expect(service.isAuthenticated()).toBeFalse();
    });
  });

  describe('user', () => {
    it('should return user data after login', () => {
      const mockResponse = { token: 'jwt-token', email: 'test@example.com', name: 'Test', role: 'USER' };
      
      service.login({ email: 'test@example.com', password: 'password' }).subscribe();
      
      const req = httpMock.expectOne('/api/auth/login');
      req.flush(mockResponse);
      
      expect(service.user()?.email).toBe('test@example.com');
    });

    it('should return null when not logged in', () => {
      expect(service.user()).toBeNull();
    });
  });
});
