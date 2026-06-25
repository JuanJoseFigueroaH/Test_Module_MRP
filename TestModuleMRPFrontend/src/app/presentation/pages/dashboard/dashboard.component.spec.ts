import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { DashboardComponent } from './dashboard.component';
import { ProductPort } from '../../../domain/ports/product.port';
import { OperatorPort } from '../../../domain/ports/operator.port';

describe('DashboardComponent', () => {
  let component: DashboardComponent;
  let fixture: ComponentFixture<DashboardComponent>;
  let productPortSpy: jasmine.SpyObj<ProductPort>;
  let operatorPortSpy: jasmine.SpyObj<OperatorPort>;

  beforeEach(async () => {
    productPortSpy = jasmine.createSpyObj('ProductPort', ['getAll']);
    operatorPortSpy = jasmine.createSpyObj('OperatorPort', ['getAll']);

    productPortSpy.getAll.and.returnValue(of([]));
    operatorPortSpy.getAll.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [DashboardComponent, HttpClientTestingModule],
      providers: [
        { provide: ProductPort, useValue: productPortSpy },
        { provide: OperatorPort, useValue: operatorPortSpy },
        provideRouter([])
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load products on init', () => {
    expect(productPortSpy.getAll).toHaveBeenCalled();
  });

  it('should load operators on init', () => {
    expect(operatorPortSpy.getAll).toHaveBeenCalled();
  });

  it('should display product count', () => {
    productPortSpy.getAll.and.returnValue(of([
      { id: 1, name: 'Product 1', createdAt: '2024-01-01' },
      { id: 2, name: 'Product 2', createdAt: '2024-01-02' }
    ]));

    component.ngOnInit();
    fixture.detectChanges();

    expect(component.productCount()).toBe(2);
  });

  it('should display operator count', () => {
    operatorPortSpy.getAll.and.returnValue(of([
      { id: 1, name: 'John', email: 'john@test.com', phone: '123' },
      { id: 2, name: 'Jane', email: 'jane@test.com', phone: '456' }
    ]));

    component.ngOnInit();
    fixture.detectChanges();

    expect(component.operatorCount()).toBe(2);
  });

  it('should compute total items', () => {
    productPortSpy.getAll.and.returnValue(of([{ id: 1, name: 'Product 1', createdAt: '2024-01-01' }]));
    operatorPortSpy.getAll.and.returnValue(of([{ id: 1, name: 'John', email: 'john@test.com', phone: '123' }]));

    component.ngOnInit();
    fixture.detectChanges();

    expect(component.totalItems()).toBe(2);
  });

  it('should handle product load error', () => {
    productPortSpy.getAll.and.returnValue(throwError(() => new Error('Error')));
    operatorPortSpy.getAll.and.returnValue(of([]));

    component.ngOnInit();
    fixture.detectChanges();

    expect(component.productCount()).toBe(0);
  });

  it('should handle operator load error', () => {
    productPortSpy.getAll.and.returnValue(of([]));
    operatorPortSpy.getAll.and.returnValue(throwError(() => new Error('Error')));

    component.ngOnInit();
    fixture.detectChanges();

    expect(component.operatorCount()).toBe(0);
  });
});
