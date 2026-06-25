import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';
import { OperatorsComponent } from './operators.component';
import { OperatorPort } from '../../../domain/ports/operator.port';

describe('OperatorsComponent', () => {
  let component: OperatorsComponent;
  let fixture: ComponentFixture<OperatorsComponent>;
  let operatorPortSpy: jasmine.SpyObj<OperatorPort>;

  beforeEach(async () => {
    operatorPortSpy = jasmine.createSpyObj('OperatorPort', ['getAll']);
    operatorPortSpy.getAll.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [OperatorsComponent, HttpClientTestingModule],
      providers: [
        { provide: OperatorPort, useValue: operatorPortSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(OperatorsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load operators on init', () => {
    expect(operatorPortSpy.getAll).toHaveBeenCalled();
  });

  it('should display operators list', () => {
    const mockOperators = [
      { id: 1, name: 'John Doe', email: 'john@example.com', phone: '123-456-7890' },
      { id: 2, name: 'Jane Smith', email: 'jane@example.com', phone: '098-765-4321' }
    ];
    operatorPortSpy.getAll.and.returnValue(of(mockOperators));

    component.ngOnInit();
    fixture.detectChanges();

    expect(component.operators().length).toBe(2);
  });

  it('should handle error when loading operators', () => {
    operatorPortSpy.getAll.and.returnValue(throwError(() => new Error('Error')));

    component.loadOperators();

    expect(component.error()).toBeTruthy();
  });

  it('should show loading state initially', () => {
    expect(component.isLoading()).toBeDefined();
  });

  it('should set isLoading to false after load', () => {
    operatorPortSpy.getAll.and.returnValue(of([]));
    component.loadOperators();
    expect(component.isLoading()).toBeFalse();
  });

  describe('getInitials', () => {
    it('should return initials from full name', () => {
      const initials = component.getInitials('John Doe');
      expect(initials).toBe('JD');
    });

    it('should return single initial for single name', () => {
      const initials = component.getInitials('John');
      expect(initials).toBe('J');
    });

    it('should limit to 2 characters', () => {
      const initials = component.getInitials('John Michael Doe');
      expect(initials.length).toBeLessThanOrEqual(2);
    });
  });
});
