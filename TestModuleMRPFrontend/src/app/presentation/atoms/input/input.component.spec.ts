import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { InputComponent } from './input.component';

describe('InputComponent', () => {
  let component: InputComponent;
  let fixture: ComponentFixture<InputComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InputComponent, FormsModule]
    }).compileComponents();

    fixture = TestBed.createComponent(InputComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have default type as text', () => {
    expect(component.type).toBe('text');
  });

  it('should not be disabled by default', () => {
    expect(component.disabled).toBeFalse();
  });

  it('should not be required by default', () => {
    expect(component.required).toBeFalse();
  });

  describe('ControlValueAccessor', () => {
    it('should write value', () => {
      component.writeValue('test value');
      expect(component.value).toBe('test value');
    });

    it('should register onChange', () => {
      const fn = jasmine.createSpy('onChange');
      component.registerOnChange(fn);
      component.onValueChange('new value');
      expect(fn).toHaveBeenCalledWith('new value');
    });

    it('should register onTouched', () => {
      const fn = jasmine.createSpy('onTouched');
      component.registerOnTouched(fn);
      component.onTouched();
      expect(fn).toHaveBeenCalled();
    });

    it('should set disabled state', () => {
      component.setDisabledState(true);
      expect(component.disabled).toBeTrue();
    });
  });

  describe('onValueChange', () => {
    it('should update value and call onChange', () => {
      const fn = jasmine.createSpy('onChange');
      component.registerOnChange(fn);
      
      component.onValueChange('updated');
      
      expect(component.value).toBe('updated');
      expect(fn).toHaveBeenCalledWith('updated');
    });
  });

  describe('getInputClasses', () => {
    it('should return base classes', () => {
      const classes = component.getInputClasses();
      expect(classes).toContain('w-full');
      expect(classes).toContain('px-4');
      expect(classes).toContain('py-2');
    });

    it('should return error classes when error exists', () => {
      component.error = 'Error message';
      const classes = component.getInputClasses();
      expect(classes).toContain('border-danger-500');
    });

    it('should return normal classes when no error', () => {
      component.error = '';
      const classes = component.getInputClasses();
      expect(classes).toContain('border-secondary-300');
    });

    it('should return disabled classes when disabled', () => {
      component.disabled = true;
      const classes = component.getInputClasses();
      expect(classes).toContain('bg-secondary-100');
      expect(classes).toContain('cursor-not-allowed');
    });
  });
});
