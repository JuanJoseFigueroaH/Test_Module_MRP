import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ConfirmDialogComponent } from './confirm-dialog.component';

describe('ConfirmDialogComponent', () => {
  let component: ConfirmDialogComponent;
  let fixture: ComponentFixture<ConfirmDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConfirmDialogComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(ConfirmDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have default values', () => {
    expect(component.isOpen).toBeFalse();
    expect(component.title).toBe('Confirmar acción');
    expect(component.message).toBe('¿Estás seguro de que deseas continuar?');
    expect(component.confirmText).toBe('Confirmar');
    expect(component.cancelText).toBe('Cancelar');
    expect(component.type).toBe('danger');
  });

  it('should emit confirm event when onConfirm is called', () => {
    spyOn(component.confirm, 'emit');
    component.onConfirm();
    expect(component.confirm.emit).toHaveBeenCalled();
  });

  it('should emit cancel event when onCancel is called', () => {
    spyOn(component.cancel, 'emit');
    component.onCancel();
    expect(component.cancel.emit).toHaveBeenCalled();
  });

  it('should return correct icon classes for danger type', () => {
    component.type = 'danger';
    expect(component.iconClasses).toBe('bg-red-100 text-red-600');
  });

  it('should return correct icon classes for warning type', () => {
    component.type = 'warning';
    expect(component.iconClasses).toBe('bg-yellow-100 text-yellow-600');
  });

  it('should return correct icon classes for info type', () => {
    component.type = 'info';
    expect(component.iconClasses).toBe('bg-blue-100 text-blue-600');
  });

  it('should accept custom title', () => {
    component.title = 'Custom Title';
    expect(component.title).toBe('Custom Title');
  });

  it('should accept custom message', () => {
    component.message = 'Custom message';
    expect(component.message).toBe('Custom message');
  });
});
