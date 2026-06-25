import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { of, throwError } from 'rxjs';
import { ProductsComponent } from './products.component';
import { ProductPort } from '../../../domain/ports/product.port';
import { NotificationService } from '../../../infrastructure/services/notification.service';

describe('ProductsComponent', () => {
  let component: ProductsComponent;
  let fixture: ComponentFixture<ProductsComponent>;
  let productPortSpy: jasmine.SpyObj<ProductPort>;
  let notificationSpy: jasmine.SpyObj<NotificationService>;

  beforeEach(async () => {
    productPortSpy = jasmine.createSpyObj('ProductPort', ['getAll', 'create', 'delete']);
    notificationSpy = jasmine.createSpyObj('NotificationService', ['success', 'error']);
    productPortSpy.getAll.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [ProductsComponent, HttpClientTestingModule, ReactiveFormsModule],
      providers: [
        { provide: ProductPort, useValue: productPortSpy },
        { provide: NotificationService, useValue: notificationSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ProductsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load products on init', () => {
    expect(productPortSpy.getAll).toHaveBeenCalled();
  });

  it('should have productForm', () => {
    expect(component.productForm).toBeTruthy();
    expect(component.productForm.get('name')).toBeTruthy();
  });

  it('should have isModalOpen signal', () => {
    expect(component.isModalOpen()).toBeFalse();
  });

  it('should open modal', () => {
    component.openCreateModal();
    expect(component.isModalOpen()).toBeTrue();
  });

  it('should close modal', () => {
    component.openCreateModal();
    component.closeModal();
    expect(component.isModalOpen()).toBeFalse();
  });

  it('should create product and reload list', () => {
    const newProduct = { id: 1, name: 'New Product', createdAt: '2024-01-01' };
    productPortSpy.create.and.returnValue(of(newProduct));
    productPortSpy.getAll.and.returnValue(of([newProduct]));

    component.productForm.patchValue({ name: 'New Product' });
    component.createProduct();

    expect(productPortSpy.create).toHaveBeenCalledWith({ name: 'New Product' });
  });

  it('should not create product with invalid form', () => {
    component.createProduct();
    expect(productPortSpy.create).not.toHaveBeenCalled();
  });

  it('should open delete dialog', () => {
    const product = { id: 1, name: 'Test Product', createdAt: '2024-01-01' };
    component.openDeleteDialog(product);

    expect(component.isDeleteDialogOpen()).toBeTrue();
    expect(component.productToDelete()).toEqual(product);
  });

  it('should close delete dialog', () => {
    const product = { id: 1, name: 'Test Product', createdAt: '2024-01-01' };
    component.openDeleteDialog(product);
    component.closeDeleteDialog();

    expect(component.isDeleteDialogOpen()).toBeFalse();
    expect(component.productToDelete()).toBeNull();
  });

  it('should delete product when confirmed', () => {
    productPortSpy.delete.and.returnValue(of(undefined));
    productPortSpy.getAll.and.returnValue(of([]));

    const product = { id: 1, name: 'Test Product', createdAt: '2024-01-01' };
    component.openDeleteDialog(product);
    component.confirmDelete();

    expect(productPortSpy.delete).toHaveBeenCalledWith(1);
  });

  it('should call openDeleteDialog when deleteProduct is called', () => {
    const product = { id: 1, name: 'Test Product', createdAt: '2024-01-01' };
    spyOn(component, 'openDeleteDialog');
    
    component.deleteProduct(product);

    expect(component.openDeleteDialog).toHaveBeenCalledWith(product);
  });

  it('should have isCreating signal', () => {
    expect(component.isCreating()).toBeFalse();
  });

  it('should show success notification after creating product', () => {
    const newProduct = { id: 1, name: 'New Product', createdAt: '2024-01-01' };
    productPortSpy.create.and.returnValue(of(newProduct));
    productPortSpy.getAll.and.returnValue(of([newProduct]));

    component.productForm.patchValue({ name: 'New Product' });
    component.createProduct();

    expect(notificationSpy.success).toHaveBeenCalled();
  });

  it('should handle create product error', () => {
    productPortSpy.create.and.returnValue(throwError(() => new Error('Error')));

    component.productForm.patchValue({ name: 'New Product' });
    component.createProduct();

    expect(notificationSpy.error).toHaveBeenCalled();
  });

  it('should handle delete product error', () => {
    productPortSpy.delete.and.returnValue(throwError(() => new Error('Error')));

    const product = { id: 1, name: 'Test Product', createdAt: '2024-01-01' };
    component.openDeleteDialog(product);
    component.confirmDelete();

    expect(notificationSpy.error).toHaveBeenCalled();
  });

  it('should reset form after creating product', () => {
    const newProduct = { id: 1, name: 'New Product', createdAt: '2024-01-01' };
    productPortSpy.create.and.returnValue(of(newProduct));
    productPortSpy.getAll.and.returnValue(of([newProduct]));

    component.productForm.patchValue({ name: 'New Product' });
    component.createProduct();

    expect(component.productForm.get('name')?.value).toBeFalsy();
  });

  it('should have form controls getter', () => {
    expect(component.f).toBeDefined();
    expect(component.f['name']).toBeDefined();
  });

});
