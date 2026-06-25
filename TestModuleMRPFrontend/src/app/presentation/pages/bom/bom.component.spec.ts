import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { of, throwError } from 'rxjs';
import { BomComponent } from './bom.component';
import { BomPort } from '../../../domain/ports/bom.port';
import { ProductPort } from '../../../domain/ports/product.port';
import { NotificationService } from '../../../infrastructure/services/notification.service';

describe('BomComponent', () => {
  let component: BomComponent;
  let fixture: ComponentFixture<BomComponent>;
  let bomPortSpy: jasmine.SpyObj<BomPort>;
  let productPortSpy: jasmine.SpyObj<ProductPort>;
  let notificationSpy: jasmine.SpyObj<NotificationService>;

  beforeEach(async () => {
    bomPortSpy = jasmine.createSpyObj('BomPort', ['getByProductId', 'addMaterial', 'delete']);
    productPortSpy = jasmine.createSpyObj('ProductPort', ['getById']);
    notificationSpy = jasmine.createSpyObj('NotificationService', ['success', 'error']);

    bomPortSpy.getByProductId.and.returnValue(of([]));
    productPortSpy.getById.and.returnValue(of({ id: 1, name: 'Test Product', createdAt: '2024-01-01' }));

    await TestBed.configureTestingModule({
      imports: [BomComponent, HttpClientTestingModule, ReactiveFormsModule],
      providers: [
        { provide: BomPort, useValue: bomPortSpy },
        { provide: ProductPort, useValue: productPortSpy },
        { provide: NotificationService, useValue: notificationSpy },
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: { get: () => '1' } } } }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(BomComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load product on init', () => {
    expect(productPortSpy.getById).toHaveBeenCalled();
  });

  it('should load BOM items on init', () => {
    expect(bomPortSpy.getByProductId).toHaveBeenCalled();
  });

  it('should have materialForm', () => {
    expect(component.materialForm).toBeTruthy();
    expect(component.materialForm.get('material')).toBeTruthy();
    expect(component.materialForm.get('quantity')).toBeTruthy();
  });

  it('should have isModalOpen signal', () => {
    expect(component.isModalOpen()).toBeFalse();
  });

  it('should open modal', () => {
    component.openAddMaterialModal();
    expect(component.isModalOpen()).toBeTrue();
  });

  it('should close modal', () => {
    component.openAddMaterialModal();
    component.closeModal();
    expect(component.isModalOpen()).toBeFalse();
  });

  it('should add material with valid form', () => {
    const newItem = { id: 1, productId: 1, material: 'New Material', quantity: 15 };
    bomPortSpy.addMaterial.and.returnValue(of(newItem));
    bomPortSpy.getByProductId.and.returnValue(of([newItem]));

    component.materialForm.patchValue({ material: 'New Material', quantity: 15 });
    component.addMaterial();

    expect(bomPortSpy.addMaterial).toHaveBeenCalled();
  });

  it('should not add material with invalid form', () => {
    component.addMaterial();
    expect(bomPortSpy.addMaterial).not.toHaveBeenCalled();
  });

  it('should open delete dialog', () => {
    const item = { id: 1, productId: 1, material: 'Test Material', quantity: 10 };
    component.openDeleteDialog(item);

    expect(component.isDeleteDialogOpen()).toBeTrue();
    expect(component.itemToDelete()).toEqual(item);
  });

  it('should close delete dialog', () => {
    const item = { id: 1, productId: 1, material: 'Test Material', quantity: 10 };
    component.openDeleteDialog(item);
    component.closeDeleteDialog();

    expect(component.isDeleteDialogOpen()).toBeFalse();
    expect(component.itemToDelete()).toBeNull();
  });

  it('should delete BOM item when confirmed', () => {
    bomPortSpy.delete.and.returnValue(of(undefined));
    bomPortSpy.getByProductId.and.returnValue(of([]));

    const item = { id: 1, productId: 1, material: 'Test Material', quantity: 10 };
    component.openDeleteDialog(item);
    component.confirmDelete();

    expect(bomPortSpy.delete).toHaveBeenCalledWith(1, 1);
  });

  it('should call openDeleteDialog when deleteBomItem is called', () => {
    const item = { id: 1, productId: 1, material: 'Test Material', quantity: 10 };
    spyOn(component, 'openDeleteDialog');
    
    component.deleteBomItem(item);

    expect(component.openDeleteDialog).toHaveBeenCalledWith(item);
  });

  it('should have isAdding signal', () => {
    expect(component.isAdding()).toBeFalse();
  });

  it('should show success notification after adding material', () => {
    const newItem = { id: 1, productId: 1, material: 'New Material', quantity: 15 };
    bomPortSpy.addMaterial.and.returnValue(of(newItem));
    bomPortSpy.getByProductId.and.returnValue(of([newItem]));

    component.materialForm.patchValue({ material: 'New Material', quantity: 15 });
    component.addMaterial();

    expect(notificationSpy.success).toHaveBeenCalled();
  });

  it('should handle add material error', () => {
    bomPortSpy.addMaterial.and.returnValue(throwError(() => new Error('Error')));

    component.materialForm.patchValue({ material: 'New Material', quantity: 15 });
    component.addMaterial();

    expect(notificationSpy.error).toHaveBeenCalled();
  });

  it('should handle delete material error', () => {
    bomPortSpy.delete.and.returnValue(throwError(() => new Error('Error')));

    const item = { id: 1, productId: 1, material: 'Test Material', quantity: 10 };
    component.openDeleteDialog(item);
    component.confirmDelete();

    expect(notificationSpy.error).toHaveBeenCalled();
  });

  it('should reset form after adding material', () => {
    const newItem = { id: 1, productId: 1, material: 'New Material', quantity: 15 };
    bomPortSpy.addMaterial.and.returnValue(of(newItem));
    bomPortSpy.getByProductId.and.returnValue(of([newItem]));

    component.materialForm.patchValue({ material: 'New Material', quantity: 15 });
    component.addMaterial();

    expect(component.materialForm.get('material')?.value).toBeFalsy();
  });

  it('should have form controls getter', () => {
    expect(component.f).toBeDefined();
    expect(component.f['material']).toBeDefined();
    expect(component.f['quantity']).toBeDefined();
  });

  it('should display BOM items list', () => {
    const mockItems = [
      { id: 1, productId: 1, material: 'Material 1', quantity: 10 },
      { id: 2, productId: 1, material: 'Material 2', quantity: 20 }
    ];
    bomPortSpy.getByProductId.and.returnValue(of(mockItems));

    component.loadBomItems();
    fixture.detectChanges();

    expect(component.bomItems().length).toBe(2);
  });

  it('should close modal after adding material', () => {
    const newItem = { id: 1, productId: 1, material: 'New Material', quantity: 15 };
    bomPortSpy.addMaterial.and.returnValue(of(newItem));
    bomPortSpy.getByProductId.and.returnValue(of([newItem]));

    component.openAddMaterialModal();
    component.materialForm.patchValue({ material: 'New Material', quantity: 15 });
    component.addMaterial();

    expect(component.isModalOpen()).toBeFalse();
  });
});
