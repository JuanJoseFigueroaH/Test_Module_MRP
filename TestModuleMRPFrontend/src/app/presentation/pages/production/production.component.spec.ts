import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { of, throwError } from 'rxjs';
import { ProductionComponent } from './production.component';
import { ProductPort } from '../../../domain/ports/product.port';
import { ProductionPort } from '../../../domain/ports/production.port';
import { NotificationService } from '../../../infrastructure/services/notification.service';

describe('ProductionComponent', () => {
  let component: ProductionComponent;
  let fixture: ComponentFixture<ProductionComponent>;
  let productionPortSpy: jasmine.SpyObj<ProductionPort>;
  let productPortSpy: jasmine.SpyObj<ProductPort>;
  let notificationSpy: jasmine.SpyObj<NotificationService>;

  beforeEach(async () => {
    productionPortSpy = jasmine.createSpyObj('ProductionPort', ['calculate']);
    productPortSpy = jasmine.createSpyObj('ProductPort', ['getAll']);
    notificationSpy = jasmine.createSpyObj('NotificationService', ['success', 'error', 'warning']);

    productPortSpy.getAll.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [ProductionComponent, HttpClientTestingModule, ReactiveFormsModule],
      providers: [
        { provide: ProductionPort, useValue: productionPortSpy },
        { provide: ProductPort, useValue: productPortSpy },
        { provide: NotificationService, useValue: notificationSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ProductionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load products on init', () => {
    expect(productPortSpy.getAll).toHaveBeenCalled();
  });

  it('should have productionForm', () => {
    expect(component.productionForm).toBeTruthy();
    expect(component.productionForm.get('productId')).toBeTruthy();
    expect(component.productionForm.get('quantity')).toBeTruthy();
  });

  it('should have result signal', () => {
    expect(component.result()).toBeNull();
  });

  it('should have isCalculating signal', () => {
    expect(component.isCalculating()).toBeFalse();
  });

  it('should calculate production requirements with valid form', () => {
    const mockResult = {
      product: 'Test Product',
      quantity: 100,
      materials: [
        { material: 'Material 1', required: 500 }
      ]
    };
    productionPortSpy.calculate.and.returnValue(of(mockResult));

    component.productionForm.patchValue({ productId: 1, quantity: 100 });
    component.calculate();

    expect(productionPortSpy.calculate).toHaveBeenCalledWith(1, 100);
  });

  it('should not calculate with invalid form', () => {
    component.calculate();
    expect(productionPortSpy.calculate).not.toHaveBeenCalled();
  });

  it('should set result after successful calculation', () => {
    const mockResult = {
      product: 'Test Product',
      quantity: 100,
      materials: [{ material: 'Material 1', required: 500 }]
    };
    productionPortSpy.calculate.and.returnValue(of(mockResult));

    component.productionForm.patchValue({ productId: 1, quantity: 100 });
    component.calculate();

    expect(component.result()).toEqual(mockResult);
  });

  it('should handle calculation error', () => {
    productionPortSpy.calculate.and.returnValue(throwError(() => new Error('Error')));

    component.productionForm.patchValue({ productId: 1, quantity: 100 });
    component.calculate();

    expect(notificationSpy.error).toHaveBeenCalled();
  });

  it('should display products in dropdown', () => {
    const mockProducts = [
      { id: 1, name: 'Product 1', createdAt: '2024-01-01' },
      { id: 2, name: 'Product 2', createdAt: '2024-01-02' }
    ];
    productPortSpy.getAll.and.returnValue(of(mockProducts));

    component.ngOnInit();
    fixture.detectChanges();

    expect(component.products().length).toBe(2);
  });

  it('should have form controls getter', () => {
    expect(component.f).toBeDefined();
    expect(component.f['productId']).toBeDefined();
    expect(component.f['quantity']).toBeDefined();
  });
});
